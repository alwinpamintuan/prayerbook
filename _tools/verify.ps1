# PowerShell 7. Local checks never install an APK or start a sharing session.
param([switch]$Offline)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Push-Location $root
try {
    $tasks = @(
        ':core:test', ':core:exportGuides',
        ':android:assembleDebug', ':android:assembleDebugAndroidTest',
        ':android:testDebugUnitTest', ':android:lintDebug',
        ':android:assembleRelease', ':android:lintRelease',
        ':studio:test', ':studio:installDist'
    )
    if ($Offline) { $tasks += '--offline' }
    & .\gradlew.bat @tasks
    if ($LASTEXITCODE) { throw 'Gradle verification failed.' }
    & .\studio\PrayerbookStudio.cmd --check
    if ($LASTEXITCODE) { throw 'Studio launcher check failed.' }
    python -I narration/compile.py --check
    if ($LASTEXITCODE) { throw 'Narration verification failed.' }
    python -I _tools/links.py --skip build
    if ($LASTEXITCODE) { throw 'Documentation verification failed.' }
} finally {
    Pop-Location
}
