. (Join-Path $PSScriptRoot 'backend-comun.ps1')
if (-not $env:MUSEO_DEMO_PASSWORD) {
    throw 'Define MUSEO_DEMO_PASSWORD con la contraseña del investigador de demostración.'
}

$gateway = "http://127.0.0.1:$($ServiciosMuseo['api-gateway'])"
$json = 'application/json; charset=utf-8'
$credenciales = @{
    email = 'investigador@demo.cl'
    password = $env:MUSEO_DEMO_PASSWORD
    role = 'INVESTIGADOR'
}
$sesion = Invoke-RestMethod "$gateway/api/auth/login" -Method Post -ContentType $json -Body ($credenciales | ConvertTo-Json) -TimeoutSec 10
$headers = @{ Authorization = "Bearer $($sesion.token)" }
$museo = @{
    name = "Prueba XAMPP $([guid]::NewGuid())"
    country = 'Chile'
    city = 'Santiago'
    description = 'Registro temporal de la prueba de integración.'
    project = 'Laboratorio'
    lat = -33.4489
    lon = -70.6693
    virtualUrl = 'https://example.org/demo'
    featured = $false
}
$ruta = $null

try {
    $alta = Invoke-WebRequest "$gateway/api/museums" -UseBasicParsing -Method Post -Headers $headers -ContentType $json -Body ($museo | ConvertTo-Json) -TimeoutSec 10
    $id = ($alta.Content | ConvertFrom-Json).id
    if (-not $id) { throw 'El alta no devolvió un ID de museo.' }
    $ruta = "$gateway/api/museums/$id"
    $creado = Invoke-RestMethod $ruta -TimeoutSec 10
    if ($alta.StatusCode -ne 201 -or $creado.name -ne $museo.name) { throw 'No se confirmó el alta y su lectura.' }
    Write-Host "POST 201 y GET 200 para el museo temporal $id"

    $museo.city = 'Valparaíso'
    $edicion = Invoke-WebRequest $ruta -UseBasicParsing -Method Put -Headers $headers -ContentType $json -Body ($museo | ConvertTo-Json) -TimeoutSec 10
    $editado = Invoke-RestMethod $ruta -TimeoutSec 10
    if ($edicion.StatusCode -ne 200 -or $editado.city -ne $museo.city) { throw 'No se confirmó la edición y su lectura.' }
    Write-Host "PUT 200 y GET 200 con la ciudad $($editado.city)"

    $baja = Invoke-WebRequest $ruta -UseBasicParsing -Method Delete -Headers $headers -TimeoutSec 10
    if ($baja.StatusCode -ne 204) { throw 'La baja no devolvió HTTP 204.' }
    $rutaEliminada = $ruta
    $ruta = $null
    try {
        Invoke-RestMethod $rutaEliminada -TimeoutSec 10 | Out-Null
        throw 'El museo sigue disponible después de la baja.'
    } catch {
        if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) { throw }
    }
    Write-Host 'DELETE 204 y GET 404. CRUD completado.'
} finally {
    if ($ruta) {
        try {
            Invoke-RestMethod $ruta -Method Delete -Headers $headers -TimeoutSec 10 | Out-Null
        } catch {
            if (-not $_.Exception.Response -or [int]$_.Exception.Response.StatusCode -ne 404) {
                Write-Warning "No se pudo retirar la ficha temporal $id."
            }
        }
    }
}
