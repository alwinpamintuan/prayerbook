# Build a fresh, self-contained review set. Run the full verification checks first.
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
$sdk = if ($env:ANDROID_HOME) { $env:ANDROID_HOME } else { "$env:USERPROFILE/AppData/Local/Android/Sdk" }
$aapt = "$sdk/build-tools/36.0.0/aapt2.exe"
if (!(Test-Path -LiteralPath $aapt)) { throw 'Set ANDROID_HOME and install Android Build Tools 36.0.0.' }

# Let Gradle check all source inputs, including changes within the same version.
& "$root/gradlew.bat" -p $root --offline --quiet :android:assembleDebug :studio:installDist
if ($LASTEXITCODE -ne 0) { throw 'Review build failed.' }

$output = "$root/android/build/outputs/apk/debug"
$metadata = Get-Content -Raw -LiteralPath "$output/output-metadata.json" | ConvertFrom-Json
$apk = $metadata.elements[0]
$version = $apk.versionName
$code = $apk.versionCode
if ($metadata.applicationId -cne 'app.prayerbook.debug' -or $metadata.variantName -cne 'debug' -or
    $metadata.elements.Count -ne 1 -or $apk.outputFile -cne 'android-debug.apk' -or
    $version -notmatch '^\d+\.\d+\.\d+$' -or $code -le 0) {
    throw 'Unexpected debug APK metadata.'
}
$source = Join-Path $output $apk.outputFile
$badging = & $aapt dump badging $source
$identity = "package: name='$($metadata.applicationId)' versionCode='$code' versionName='$version'"
if ($LASTEXITCODE -ne 0 -or !$badging[0].StartsWith($identity, [StringComparison]::Ordinal)) {
    throw 'The built APK does not match its application ID and version metadata.'
}

# Studio resolves icons by name at runtime, including resources shared with Android.
$lib = "$root/studio/build/install/PrayerbookStudio/lib"
$jar = [IO.Compression.ZipFile]::OpenRead("$lib/studio.jar")
try {
    $icons = Get-ChildItem -LiteralPath "$root/android/src/main/res/drawable","$root/studio/src/main/resources" -File -Filter 'ic_*.xml'
    foreach ($name in @('book.webp','Lucide.txt') + $icons.Name) {
        if (!$jar.GetEntry($name)) { throw "Missing Studio resource $name." }
    }
} finally {
    $jar.Dispose()
}

# Publish the complete set together. Repeated builds keep earlier review packages.
$review = New-Item -ItemType Directory -Force -Path "$root/build/review"
$stamp = [DateTime]::UtcNow.ToString('yyyyMMddTHHmmssfffZ')
$destination = Join-Path $review "Prayerbook-$version-$code-$stamp"
$staging = New-Item -ItemType Directory -Path "$destination.tmp"
$copy = Join-Path $staging "Prayerbook-$version-debug.apk"
$archive = Join-Path $staging "Prayerbook-Studio-$version-Windows.zip"
Copy-Item -LiteralPath $source -Destination $copy
if ((Get-FileHash -LiteralPath $source).Hash -ne (Get-FileHash -LiteralPath $copy).Hash) {
    throw 'The APK did not copy correctly.'
}

$zip = [IO.Compression.ZipFile]::Open($archive, 'Create')
try {
    foreach ($file in Get-ChildItem -LiteralPath $lib -File -Filter '*.jar') {
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, $file.FullName,
            "build/install/PrayerbookStudio/lib/$($file.Name)", [IO.Compression.CompressionLevel]::NoCompression)
    }
    foreach ($file in 'PrayerbookStudio.cmd','README.md') {
        [void][IO.Compression.ZipFileExtensions]::CreateEntryFromFile($zip, "$root/studio/$file", $file)
    }
} finally {
    $zip.Dispose()
}
$verify = [IO.Compression.ZipFile]::OpenRead($archive)
try {
    foreach ($file in 'PrayerbookStudio.cmd','README.md','build/install/PrayerbookStudio/lib/studio.jar') {
        if (!$verify.GetEntry($file)) { throw "Missing $file in Studio distribution." }
    }
} finally {
    $verify.Dispose()
}

$hashes = [ordered]@{}
foreach ($item in Get-FileHash -LiteralPath $copy,$archive -Algorithm SHA256) {
    $hashes[[IO.Path]::GetFileName($item.Path)] = $item.Hash
}
[ordered]@{
    applicationId = $metadata.applicationId
    versionName = $version
    versionCode = $code
    sha256 = $hashes
} | ConvertTo-Json | Set-Content -LiteralPath "$staging/manifest.json" -Encoding utf8NoBOM
[IO.Directory]::Move($staging.FullName, $destination)
Get-Item -LiteralPath "$destination/manifest.json"
