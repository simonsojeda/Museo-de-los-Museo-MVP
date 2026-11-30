$ErrorActionPreference = 'Stop'
$RaizMuseo = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$EstadoMuseo = Join-Path $RaizMuseo '.backend-run'
$PidsMuseo = Join-Path $EstadoMuseo 'procesos.json'
$ServiciosMuseo = [ordered]@{
    'eureka-server' = 8761
    'ms-usuarios'   = 8081
    'ms-catalogo'   = 8082
    'ms-productos'  = 8083
    'api-gateway'   = 8080
}

$OffsetMuseo = 0
if ($env:MUSEO_PORT_OFFSET) {
    if (-not [int]::TryParse($env:MUSEO_PORT_OFFSET, [ref]$OffsetMuseo) -or $OffsetMuseo -lt 0 -or $OffsetMuseo -gt 56774) {
        throw 'MUSEO_PORT_OFFSET debe ser un entero entre 0 y 56774.'
    }
    foreach ($servicio in @($ServiciosMuseo.Keys)) {
        $ServiciosMuseo[$servicio] += $OffsetMuseo
    }
}

function Get-MuseoProceso {
    param($Registro)
    $actual = Get-Process -Id $Registro.Id -ErrorAction SilentlyContinue
    if ($actual -and $actual.ProcessName -eq 'java') {
        $desfase = [Math]::Abs($actual.StartTime.ToUniversalTime().Ticks - [long]$Registro.InicioUtc)
        if ($desfase -lt [TimeSpan]::FromSeconds(2).Ticks) { return $actual }
    }
}

function Get-MuseoProcesos {
    if (Test-Path $PidsMuseo) {
        $registros = Get-Content $PidsMuseo -Raw | ConvertFrom-Json
        # Windows PowerShell puede devolver el arreglo JSON como un solo objeto.
        foreach ($registro in $registros) {
            $registro
        }
    }
}

function Test-MuseoPuerto {
    param([int]$Puerto)
    $socket = New-Object Net.Sockets.TcpClient
    try {
        $conexion = $socket.ConnectAsync('127.0.0.1', $Puerto)
        return ($conexion.Wait(500) -and $socket.Connected)
    } catch {
        return $false
    } finally {
        $socket.Dispose()
    }
}

function Wait-MuseoServicio {
    param([string]$Nombre, [int]$Puerto, $Proceso)
    $limite = (Get-Date).AddSeconds(120)
    do {
        if ($Proceso.HasExited) { throw "$Nombre terminó. Revisa los registros en .backend-run." }
        try {
            $salud = Invoke-RestMethod "http://127.0.0.1:$Puerto/actuator/health" -TimeoutSec 3
            if ($salud.status -eq 'UP') { return }
        } catch {
            # Mientras arranca, el puerto puede no responder.
        }
        Start-Sleep -Seconds 2
    } while ((Get-Date) -lt $limite)
    throw "$Nombre no alcanzó UP. Revisa los registros en .backend-run."
}
