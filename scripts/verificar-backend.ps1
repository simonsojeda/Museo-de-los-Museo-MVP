param([int]$EsperarSegundos = 30, [switch]$ConSesionDemo)
. (Join-Path $PSScriptRoot 'backend-comun.ps1')

$base = "http://127.0.0.1:$($ServiciosMuseo['api-gateway'])"
$eureka = "http://127.0.0.1:$($ServiciosMuseo['eureka-server'])"
$limite = (Get-Date).AddSeconds($EsperarSegundos)
do {
    try {
        foreach ($nombre in $ServiciosMuseo.Keys) {
            $puerto = $ServiciosMuseo[$nombre]
            $salud = Invoke-RestMethod "http://127.0.0.1:$puerto/actuator/health" -TimeoutSec 5
            if ($salud.status -ne 'UP') { throw "$nombre no está UP." }
        }

        $registro = Invoke-RestMethod "$eureka/eureka/apps" -Headers @{ Accept = 'application/json' } -TimeoutSec 5
        foreach ($nombre in @('API-GATEWAY', 'MS-USUARIOS', 'MS-CATALOGO', 'MS-PRODUCTOS')) {
            $instancias = $registro.applications.application | Where-Object { $_.name -eq $nombre } | ForEach-Object { $_.instance }
            if (-not ($instancias | Where-Object { $_.status -eq 'UP' })) { throw "$nombre aún no figura UP en Eureka." }
        }

        $fichas = Invoke-RestMethod "$base/api/museums" -TimeoutSec 8
        $agregado = Invoke-RestMethod "$base/api/catalog" -TimeoutSec 8
        $articulos = Invoke-RestMethod "$base/api/products" -TimeoutSec 8
        $jsonCatalogo = ConvertTo-Json -InputObject @($agregado) -Compress
        $jsonProductos = ConvertTo-Json -InputObject @($articulos) -Compress
        if ($jsonCatalogo -ne $jsonProductos) {
            throw 'El catálogo de Feign difiere de la lista publicada por productos.'
        }

        foreach ($servicio in @('ms-usuarios', 'ms-catalogo', 'ms-productos')) {
            $puerto = $ServiciosMuseo[$servicio]
            $openapi = Invoke-RestMethod "http://127.0.0.1:$puerto/v3/api-docs" -TimeoutSec 8
            if (-not $openapi.openapi) { throw "Swagger no respondió en $puerto." }
        }
        break
    } catch {
        if ((Get-Date) -ge $limite) { throw }
        Start-Sleep -Seconds 2
    }
} while ($true)

Write-Host 'Eureka y los cinco procesos responden. Los cuatro clientes figuran UP.'
Write-Host "Gateway: $($fichas.Count) museos y $($articulos.Count) artículos publicados."
Write-Host 'Feign: GET /api/catalog coincide con GET /api/products.'
Write-Host 'Swagger/OpenAPI disponible en los tres servicios de negocio.'

if ($ConSesionDemo) {
    if (-not $env:MUSEO_DEMO_PASSWORD) { throw 'Define MUSEO_DEMO_PASSWORD para verificar las tres sesiones.' }
    foreach ($rol in @('CLIENTE', 'ADMIN', 'INVESTIGADOR', 'CURADOR')) {
        $email = switch ($rol) {
            'CLIENTE' { 'cliente@demo.cl' }
            'ADMIN' { 'admin@demo.cl' }
            'INVESTIGADOR' { 'investigador@demo.cl' }
            'CURADOR' { 'curador@demo.cl' }
        }
        $body = @{ email = $email; role = $rol; password = $env:MUSEO_DEMO_PASSWORD } | ConvertTo-Json -Compress
        $sesion = Invoke-RestMethod "$base/api/auth/login" -Method Post -ContentType 'application/json' -Body $body
        $perfil = Invoke-RestMethod "$base/api/profile" -Headers @{ Authorization = "Bearer $($sesion.token)" }
        if ($perfil.role -ne $rol) { throw "Perfil incorrecto para $rol." }
        Write-Host "Gateway: sesión verificada para $rol"
    }
}
