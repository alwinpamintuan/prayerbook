# Prayerbook

An offline Catholic prayer companion for Android, in English and Filipino. Follow the Rosary one bead at a time, pray with family, or return to a saved place in a booklet. Prayerbook Studio lets you prepare collections on Windows and send them to a phone by file or paired local Wi-Fi.

**Family preview 0.12.0** · Android 8.0+ · [English screens](checks/03_verify/screens/v120-en.png) · [Filipino screens](checks/03_verify/screens/v120-fil.png) · [Verification](checks/03_verify/check.md)

## Try it in airplane mode

1. Start a new Rosary. Choose **Pray with me** for both voices, **Lead me** to say the response yourself, or **Silent** for a timer. Tap play at the first Hail Mary in a decade. The English Hail Mary has audio. Filipino has timed text. The opening, transitions and closing prayers advance by hand.
2. Tap the mystery above the prayer for reflection, **Aa** for language, or the strand to correct the count. **Use my own rosary** opens the first decade with its prayers folded into rows. Switch to **Guided** for manual reading and Focus.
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

## Build on Windows

Use Android Studio's bundled JDK, Android SDK Platform 37.1, Build Tools 36.0.0, Python 3.10+ and FFmpeg for the audio checks. The code targets JVM 17 bytecode. The verified host has JBR 25. The wrapper resolves dependencies on the first build.

```powershell
$env:JAVA_HOME = "$env:ProgramFiles/Android/Android Studio/jbr"
$env:ANDROID_HOME = "$env:USERPROFILE/AppData/Local/Android/Sdk"
.\gradlew.bat :core:test :core:exportGuides :android:assembleDebug :android:assembleDebugAndroidTest :android:testDebugUnitTest :android:lintDebug :studio:test :studio:installDist
.\studio\PrayerbookStudio.cmd --check
python -I narration/compile.py --check
python -I _tools/links.py --skip build
```

Android produces `android/build/outputs/apk/debug/android-debug.apk`. The desktop distribution is under `studio/build/install/PrayerbookStudio/`. The launcher builds it if missing. Rebuild with `:studio:installDist` after source edits. [Design system](design/system.md) · [Verification instructions](checks/03_verify/CONTEXT.md)

## Device verification

Use a dedicated Android emulator named PrayerbookTest. Confirm the serial before installing. The example uses emulator-5594. The optional transfer test uses a temporary loopback server and an ADB reverse tunnel, with no personal files.

```powershell
$adb = "$env:ANDROID_HOME/platform-tools/adb.exe"
$serial = "emulator-5594"
& $adb -s $serial emu avd name
& $adb -s $serial install -r android/build/outputs/apk/debug/android-debug.apk
& $adb -s $serial install -r android/build/outputs/apk/androidTest/debug/android-debug-androidTest.apk
& $adb -s $serial shell am instrument -w -e notClass app.prayerbook.pack.StudioTransferTest app.prayerbook.debug.test/androidx.test.runner.AndroidJUnitRunner
.\_tools\studio-transfer.ps1 -Serial $serial
```

The [roadmap](GOAL.md) tracks the remaining family review and public release work. No public release, account service or automatic upload is configured.

## Review packages

After the build, run `./_tools/package.ps1` in PowerShell 7 to write the APK and Windows Studio ZIP under `build/review/`. Extract the complete archive before opening PrayerbookStudio.cmd. The Windows package uses your installed Java runtime or Android Studio JBR. Pair with a code or file from Studio.


## Contributing

Read the [workspace guide](AGENTS.md) and [roadmap](GOAL.md). Use [the release checks](CONTEXT.md) before tagging a build. Keep family data, signing material and private recordings out of Git.
