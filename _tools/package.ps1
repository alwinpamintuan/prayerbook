# Package only built, public-facing artifacts. Run after the Gradle checks.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$destination = New-Item -ItemType Directory -Force -Path "$root/build/review"
$apk = "$root/android/build/outputs/apk/debug/android-debug.apk"
$studio = "$root/studio/build/install/PrayerbookStudio"
if (!(Test-Path -LiteralPath "$studio/lib/studio.jar") -or !(Test-Path -LiteralPath $apk)) {
    throw 'Run :android:assembleDebug :studio:installDist first.'
}
$copy = Join-Path $destination 'Prayerbook-debug.apk'
Copy-Item -LiteralPath $apk -Destination $copy
if ((Get-FileHash -LiteralPath $apk).Hash -ne (Get-FileHash -LiteralPath $copy).Hash) {
    throw 'The APK did not copy correctly.'
}
$archive = Join-Path $destination 'Prayerbook-Studio-Windows.zip'

$staging = Join-Path $destination ('Studio-' + [Guid]::NewGuid() + '.tmp')
$zip = [IO.Compression.ZipFile]::Open($staging, 'Create')
try {
    foreach ($file in Get-ChildItem -Path "$studio/lib" -File -Filter '*.jar') {
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $file.FullName,
            "build/install/PrayerbookStudio/lib/$($file.Name)", [IO.Compression.CompressionLevel]::NoCompression)
    }
    foreach ($file in 'PrayerbookStudio.cmd','README.md') {
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$root/studio/$file", $file)
    }
} finally {
    $zip.Dispose()
}
$verify = [IO.Compression.ZipFile]::OpenRead($staging)
try {
    foreach ($file in 'PrayerbookStudio.cmd','build/install/PrayerbookStudio/lib/studio.jar') {
        if (!$verify.GetEntry($file)) { throw "Missing $file in Studio distribution." }
    }
} finally {
    $verify.Dispose()
}
[IO.File]::Move($staging, $archive, $true)
Get-FileHash -LiteralPath $copy,$archive | Select-Object Path,Hash
