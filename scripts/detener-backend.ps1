. (Join-Path $PSScriptRoot 'backend-comun.ps1')

$lista = @(Get-MuseoProcesos)
[array]::Reverse($lista)
foreach ($registro in $lista) {
    $actual = Get-MuseoProceso $registro
    if ($actual) {
        Stop-Process -Id $actual.Id
        Wait-Process -Id $actual.Id -Timeout 15 -ErrorAction SilentlyContinue
        Write-Host "$($registro.Nombre) detenido"
    }
}
if (Test-Path $PidsMuseo) { Remove-Item $PidsMuseo }
