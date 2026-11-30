param([switch]$ConDispositivo, [switch]$ConCrudReal)
$ErrorActionPreference = 'Stop'
if ($ConCrudReal -and (-not $ConDispositivo -or -not $env:MUSEO_DEMO_PASSWORD)) {
    throw 'El CRUD real requiere -ConDispositivo, backend activo y MUSEO_DEMO_PASSWORD.'
}
Push-Location (Join-Path $PSScriptRoot '..')
try {
    $wrapper = if ($env:OS -eq 'Windows_NT') { '.\gradlew.bat' } else { './gradlew' }
    $tareas = @(':app:verificarCoberturaLogica', ':app:assembleDebugAndroidTest')
    if ($ConDispositivo) { $tareas += ':app:connectedDebugAndroidTest' }
    if ($ConCrudReal) {
        $tareas += "-Pandroid.testInstrumentationRunnerArguments.museoDemoPassword=$env:MUSEO_DEMO_PASSWORD"
    }
    & $wrapper @tareas
    if ($LASTEXITCODE -ne 0) { throw 'Gradle reportó un fallo. Revisa la salida y los informes.' }
    Write-Host 'JaCoCo: app/build/reports/jacoco/reporteCoberturaLogica/html/index.html'
    Write-Host 'JUnit: app/build/reports/tests/testDebugUnitTest/index.html'
    if ($ConDispositivo) {
        Write-Host 'Compose: app/build/reports/androidTests/connected/debug/index.html'
    } else {
        Write-Host 'APK de instrumentación compilado. Usa -ConDispositivo para ejecutar Compose.'
    }
} finally {
    Pop-Location
}
