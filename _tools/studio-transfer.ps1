# Run with the debug APK and its instrumentation APK already installed.
# Build :studio:testClasses :studio:installDist :android:assembleDebugAndroidTest first.
param([Parameter(Mandatory)][ValidatePattern('^emulator-[0-9]+$')][string]$Serial)
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$temp = New-Item -ItemType Directory -Path (Join-Path $root '.work') -Force
$port = 'tcp:45796'
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:LOCALAPPDATA\Android\Sdk" }
$jdk = if ($env:JAVA_HOME) { $env:JAVA_HOME } else { "$env:ProgramFiles\Android\Android Studio\jbr" }
$adb = Join-Path $sdk 'platform-tools/adb.exe'
$java = Join-Path $jdk 'bin/java.exe'
$classes = Join-Path $root 'studio/build/classes/kotlin/test'
$lib = Join-Path $root 'studio/build/install/PrayerbookStudio/lib'
if (!(Test-Path -LiteralPath "$classes/prayerbook/studio/PairedFixtureKt.class") -or
    !(Test-Path -LiteralPath "$lib/studio.jar")) { throw 'Build the standalone Studio fixture first.' }
if ((& $adb -s $serial get-state) -ne 'device') { throw 'The designated emulator is unavailable.' }
if ((& $adb -s $Serial emu avd name | Select-Object -First 1) -ne 'PrayerbookTest') { throw 'Expected the dedicated PrayerbookTest AVD.' }
$installed = & $adb -s $serial shell pm list instrumentation
if (!($installed -match 'app\.prayerbook\.debug\.test/androidx\.test\.runner\.AndroidJUnitRunner')) {
    throw 'Install the Prayerbook debug APK and Android test APK first.'
}
$name = 'studio-test-' + [Guid]::NewGuid().ToString('N')
$folder = (New-Item -ItemType Directory -Path (Join-Path $temp.FullName $name)).FullName
$pair = Join-Path $folder 'test.prayerpair'
$bridged = $false
$server = $null
try {
    $arguments = '-cp "' + $classes + ';' + $lib + '/*" prayerbook.studio.PairedFixtureKt "' + $folder + '"'
    $server = Start-Process -WindowStyle Hidden -FilePath $java -ArgumentList $arguments -PassThru `
        -RedirectStandardError "$($temp.FullName)/studio-fixture.err.log" -RedirectStandardOutput "$($temp.FullName)/studio-fixture.log"
    for ($i = 0; $i -lt 100; $i++) {
        if ($server.HasExited) { throw 'Studio fixture exited early. Check .work/studio-fixture.err.log.' }
        if (Test-Path -LiteralPath $pair) { break }
        Start-Sleep -Milliseconds 200
    }
    if (!(Test-Path -LiteralPath $pair)) { throw 'Studio fixture did not start.' }
    & $adb -s $serial reverse --no-rebind $port $port
    if ($LASTEXITCODE -ne 0) { throw 'Could not reserve the dedicated adb reverse port.' }
    $bridged = $true
    # Feed only the disposable fixture's pairing code on stdin. It is never an argument.
    Get-Content -LiteralPath $pair -Raw | & $adb -s $serial shell -T "run-as app.prayerbook.debug sh -c 'mkdir -p cache && cat > cache/$name'"
    if ($LASTEXITCODE -ne 0) { throw 'Could not create the private test file.' }
    $results = & $adb -s $serial shell am instrument -w -r -e studioFixture $name -e class `
        app.prayerbook.pack.StudioTransferTest app.prayerbook.debug.test/androidx.test.runner.AndroidJUnitRunner
    $results
    if ($LASTEXITCODE -ne 0 -or !($results -match 'OK \(1 test\)') -or ($results -match 'INSTRUMENTATION_STATUS_CODE: -')) {
        throw 'Android Studio transfer test did not pass.'
    }
} finally {
    if ($bridged) { & $adb -s $serial reverse --remove $port }
    $stop = Join-Path $folder 'stop'
    if ($null -ne $server -and !$server.HasExited) {
        New-Item -ItemType File -Path $stop | Out-Null
        if (!$server.WaitForExit(6000)) { Write-Warning 'Fixture will expire automatically after 120 seconds.' }
    }
    if (Test-Path -LiteralPath $stop) { Remove-Item -LiteralPath $stop }
    if (!(Get-ChildItem -LiteralPath $folder -Force)) { Remove-Item -LiteralPath $folder }
}
