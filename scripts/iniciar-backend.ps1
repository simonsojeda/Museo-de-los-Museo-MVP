param([switch]$SinCompilar, [ValidateSet('mariadb','mysql')][string]$Base = 'mariadb')
. (Join-Path $PSScriptRoot 'backend-comun.ps1')

$java = if ($env:JAVA_HOME) {
    $bin = if ($env:OS -eq 'Windows_NT') { 'bin/java.exe' } else { 'bin/java' }
    Join-Path $env:JAVA_HOME $bin
} else {
    (Get-Command java -ErrorAction Stop).Source
}
$javac = Join-Path (Split-Path $java) $(if ($env:OS -eq 'Windows_NT') { 'javac.exe' } else { 'javac' })
if (-not (Test-Path $javac)) { throw 'JAVA_HOME debe apuntar a un JDK completo.' }
if ((& $javac -version) -notmatch '^javac 17\b') {
    throw 'Configura JAVA_HOME con JDK 17.'
}
$mysql = $env:MUSEO_SQL_CLIENT
if (-not $mysql) {
    $commandNames = if ($Base -eq 'mariadb') { @('mariadb', 'mysql') } else { @('mysql') }
    $sqlCommand = Get-Command -Name $commandNames -ErrorAction SilentlyContinue | Select-Object -First 1
    if ($sqlCommand) { $mysql = $sqlCommand.Source }
    if (-not $mysql -and $env:OS -eq 'Windows_NT') {
        $mysql = if ($Base -eq 'mariadb') {
            Join-Path ($env:SystemDrive + '\') 'xampp/mysql/bin/mysql.exe'
        } else {
            Join-Path $env:ProgramFiles 'MySQL/MySQL Server 8.4/bin/mysql.exe'
        }
    }
}
if (-not $mysql -or -not (Test-Path -LiteralPath $mysql)) {
    throw 'Agrega el cliente SQL a PATH o define MUSEO_SQL_CLIENT con su ruta. Consulta INSTALACION.md.'
}


if (-not $env:MYSQL_PASSWORD -or [Text.Encoding]::UTF8.GetByteCount([string]$env:MUSEO_JWT_SECRET) -lt 32) {
    throw 'Define MYSQL_PASSWORD y MUSEO_JWT_SECRET (mínimo 32 bytes). Consulta INSTALACION.md.'
}
if ($env:MUSEO_DEMO_PASSWORD) {
    $bytesDemo = [Text.Encoding]::UTF8.GetByteCount($env:MUSEO_DEMO_PASSWORD)
    if ($env:MUSEO_DEMO_PASSWORD.Length -lt 8 -or $bytesDemo -gt 72) {
        throw 'MUSEO_DEMO_PASSWORD requiere mínimo 8 caracteres y máximo 72 bytes.'
    }
}
$mysqlHost = if ($env:MYSQL_HOST) { $env:MYSQL_HOST } else { '127.0.0.1' }
$mysqlPort = if ($env:MYSQL_PORT) { $env:MYSQL_PORT } else { '3306' }
$mysqlUser = if ($env:MYSQL_USER) { $env:MYSQL_USER } else { 'museo_app' }
$prevPwd = $env:MYSQL_PWD
try {
    $env:MYSQL_PWD = $env:MYSQL_PASSWORD
    foreach ($db in @('museo_usuarios', 'museo_catalogo', 'museo_productos')) {
        & $mysql --protocol=TCP --connect-timeout=5 --host=$mysqlHost --port=$mysqlPort --user=$mysqlUser --database=$db --batch --skip-column-names --execute='SELECT 1' | Out-Null
        if ($LASTEXITCODE -ne 0) { throw "No hay acceso a $db. Revisa el servidor y el script de permisos indicado en INSTALACION.md." }
    }
} finally {
    $env:MYSQL_PWD = $prevPwd
}

New-Item -ItemType Directory -Force $EstadoMuseo | Out-Null
foreach ($registro in @(Get-MuseoProcesos)) {
    if (Get-MuseoProceso $registro) { throw 'El backend está iniciado. Usa detener-backend.ps1 antes de reiniciar.' }
}
foreach ($nombre in $ServiciosMuseo.Keys) {
    if (Test-MuseoPuerto $ServiciosMuseo[$nombre]) { throw "Puerto ocupado para $nombre ($($ServiciosMuseo[$nombre]))." }
}
if (Test-Path $PidsMuseo) { Remove-Item $PidsMuseo }

$backend = Join-Path $RaizMuseo 'backend'
$jars = @{}
foreach ($nombre in $ServiciosMuseo.Keys) {
    $proyecto = Join-Path $backend $nombre
    if (-not $SinCompilar) {
        Push-Location $proyecto
        try {
            if ($env:OS -eq 'Windows_NT') { & .\mvnw.cmd -B package }
            else { & ./mvnw -B package }
            if ($LASTEXITCODE -ne 0) { throw "Falló Maven en $nombre." }
        } finally {
            Pop-Location
        }
    }
    $jars[$nombre] = Join-Path $proyecto "target/$nombre-1.0.0.jar"
    if (-not (Test-Path $jars[$nombre])) { throw "Falta el JAR de $nombre." }
}

$iniciados = @()
$perfilAnterior = $env:SPRING_PROFILES_ACTIVE
$eurekaAnterior = $env:EUREKA_URL
if ($OffsetMuseo) {
    $env:EUREKA_URL = "http://localhost:$($ServiciosMuseo['eureka-server'])/eureka/"
}
if ($Base -eq 'mariadb') {
    $env:SPRING_PROFILES_ACTIVE = (@($perfilAnterior -split ',' | Where-Object { $_ -and $_ -ne 'mariadb' }) + 'mariadb') -join ','
} else {
    $env:SPRING_PROFILES_ACTIVE = (@($perfilAnterior -split ',' | Where-Object { $_ -and $_ -ne 'mariadb' })) -join ','
}
try {
    foreach ($nombre in $ServiciosMuseo.Keys) {
        $puerto = $ServiciosMuseo[$nombre]
        $proceso = Start-Process -FilePath $java -ArgumentList @('-jar', ('"{0}"' -f $jars[$nombre]), "--server.port=$puerto") -PassThru -WorkingDirectory $RaizMuseo -RedirectStandardOutput (Join-Path $EstadoMuseo "$nombre.log") -RedirectStandardError (Join-Path $EstadoMuseo "$nombre-error.log")
        $iniciados += [pscustomobject]@{ Nombre = $nombre; Id = $proceso.Id; InicioUtc = [string]$proceso.StartTime.ToUniversalTime().Ticks }
        ConvertTo-Json -InputObject $iniciados | Set-Content $PidsMuseo -Encoding UTF8
        Wait-MuseoServicio $nombre $puerto $proceso
        Write-Host "$nombre listo en el puerto $puerto"
    }
    & (Join-Path $PSScriptRoot 'verificar-backend.ps1') -EsperarSegundos 90
} catch {
    & (Join-Path $PSScriptRoot 'detener-backend.ps1')
    throw
} finally {
    $env:SPRING_PROFILES_ACTIVE = $perfilAnterior
    $env:EUREKA_URL = $eurekaAnterior
}
