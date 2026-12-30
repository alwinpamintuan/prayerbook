# Prayerbook

[English website](https://alwinpamintuan.github.io/prayerbook/) · [Sa Filipino](https://alwinpamintuan.github.io/prayerbook/fil/) · [Try the Rosary demo](https://alwinpamintuan.github.io/prayerbook/#demo)

An offline Catholic prayer companion for Android, in English and Filipino. Follow the Rosary one bead at a time, pray with family, or return to a saved place in a booklet. Prayerbook Studio lets you prepare collections on Windows and send them to a phone by file or paired local Wi-Fi.

**Family preview 0.12.1** · Android 8.0+ · [English screens](checks/03_verify/screens/v121-en.png) · [Filipino screens](checks/03_verify/screens/v121-fil.png) · [Verification](checks/03_verify/check.md)

[![Prayerbook’s guided Rosary against the chapel at dawn](site/public/preview.jpg)](https://alwinpamintuan.github.io/prayerbook/)

Public downloads for Android and Windows are planned for **1.0**. You can [explore both apps](https://alwinpamintuan.github.io/prayerbook/#tour) in your browser today.

## Try it in airplane mode

1. Start a new Rosary. Choose **Read** for your own pace or timed beads, **Pray along** for a guide, or **My rosary** for physical beads. Read the opening prayers and tap Play at the first Hail Mary in a decade. English has recorded speech. Filipino uses timed text. Large print waits for you to advance each phrase.
2. In **Pray along**, choose **Both voices** or **I’ll respond**. Follow the moving highlight. Add five seconds to this answer or wait until you tap. Tap the mystery to reflect, **Aa** to change language, or the strand to correct the count. Tap the mode name to switch without losing the bead.
3. Open **The Angelus** and try Personal, Together and Responses. The English Hail Mary still has the synchronized narration sample.
4. Open the calendar and choose November 2 to explore Undas. Previewing another date keeps your personal progress intact.

The bundled prayers work without an account. YouTube bookmarks need a connection to play. The [Philippine calendar](core/CALENDAR.md) highlights selected observances. Check local parish schedules for services.

## Project map

| Area | Responsibility |
| --- | --- |
| [Android](android/CONTEXT.md) | Compose UI, reading, playback and personal library |
| [Core](core/CONTEXT.md) | Bilingual content, calendar, reading order and album validation |
| [Studio](studio/README.md) | Windows editor, export and local delivery |
| [Design](design/system.md) | Shared visual language and accessible reading controls |
| [Narration](narration/CONTEXT.md) | Reviewed audio inputs and synchronization checks |
| [Website](site/CONTEXT.md) | Bilingual Astro showcase, interactive demo, browser tests and GitHub Pages |

## Build on Windows

Open a checkout in PowerShell 7 on Windows x64. Install Android Studio with its bundled JDK (tested on JBR 25), Android SDK Platform 37.1, Build Tools 36.0.0 and Platform Tools. Install Python 3.10+ and place FFmpeg on PATH or set `FFMPEG` to the executable. The Gradle wrapper downloads the build tools and dependencies on first use. No backend or credentials are needed.

The Kotlin modules target JVM 17 bytecode. See [architecture and data flow](ARCHITECTURE.md) for the Compose, Media3, Room and DataStore boundaries.

```powershell
$env:JAVA_HOME = "$env:ProgramFiles/Android/Android Studio/jbr"
$env:ANDROID_HOME = "$env:USERPROFILE/AppData/Local/Android/Sdk"
.\_tools\verify.ps1
```

For development, open the root project in Android Studio and run the Android debug variant on a test emulator, or use `.\gradlew.bat :studio:run` for the editor. For a quick JVM check run `.\gradlew.bat :core:test :android:testDebugUnitTest :studio:test`.

The [verification script](_tools/verify.ps1) compiles the apps and Android instrumentation, runs JVM tests, checks screen tokens, runs debug and release lint, exports guides, checks audio and links, and verifies the Studio launcher. Use `-Offline` once the wrapper and dependencies are cached. Rebuild the installed editor with `:studio:installDist` after source edits.

| Gradle task | Output |
| --- | --- |
| `:android:assembleDebug` | `android/build/outputs/apk/debug/android-debug.apk` |
| `:android:assembleRelease` | `android/build/outputs/apk/release/android-release-unsigned.apk` |
| `:studio:installDist` | `studio/build/install/PrayerbookStudio/` |

The [Windows workflow](.github/workflows/verify.yml) runs on pull requests or manual dispatch. It also scans the checkout with Gitleaks and checks resolved Maven dependencies against OSV. To preview the coordinates locally run `python -I _tools/audit.py --list --gradle-offline`. Run `python -I _tools/audit.py` to send the validated public names and versions to OSV. The `--gradle-offline` flag controls Gradle resolution only. With Gitleaks installed, use `gitleaks git --redact --no-banner .` for a local history scan.

## Device verification

Use a dedicated Android emulator named PrayerbookTest. Confirm the serial before installing. The example uses emulator-5594. The optional transfer test uses a temporary loopback server and an ADB reverse tunnel, with no personal files.

```powershell
$adb = "$env:ANDROID_HOME/platform-tools/adb.exe"
$serial = "emulator-5594"
if ((& $adb -s $serial emu avd name | Select-Object -First 1) -ne 'PrayerbookTest') { throw 'Check the test emulator serial.' }
& $adb -s $serial install -r android/build/outputs/apk/debug/android-debug.apk
& $adb -s $serial install -r android/build/outputs/apk/androidTest/debug/android-debug-androidTest.apk
& $adb -s $serial shell am instrument -w -e notClass app.prayerbook.pack.StudioTransferTest app.prayerbook.debug.test/androidx.test.runner.AndroidJUnitRunner
.\_tools\studio-transfer.ps1 -Serial $serial
```

On an unlocked, disposable English fixture with normal text size, run `python -I _tools/rosary-smoke.py --serial $serial`. Start with fresh debug data or the **Pray along** / **I’ll respond**, first mystery, bead-five bookmark left by the check. It changes test progress, checks pause and restart, and saves captures under `.work/rosary-smoke/`. See [device and release checks](checks/03_verify/CONTEXT.md) for manual coverage.

The [roadmap](GOAL.md) tracks the remaining family review and public release work. Website deployments run separately from application signing and distribution.

## Review packages

After verification run `.\_tools\package.ps1`. Use the returned `manifest.json` in `build/review/Prayerbook-<version>-<code>-<UTC>/` to identify the matching debug APK and Windows Studio ZIP and verify their SHA-256 hashes with `Get-FileHash`. Older loose files may be stale. Extract the complete ZIP before opening PrayerbookStudio.cmd. The Windows package uses your installed Java runtime or Android Studio JBR. Pair with a code or file from Studio. Signing and distribution are separate release steps.

## Contributing

Read the [workspace guide](AGENTS.md) and [roadmap](GOAL.md). Use [the release checks](CONTEXT.md) before tagging a build. Keep family data, signing material and private recordings out of Git.
