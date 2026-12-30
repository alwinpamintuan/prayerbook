# Verify on Android

## Inputs
- Working build receipt in `checks/02_build/check.md`.
- Reference acceptance boundary in `GOAL.md`.

## Process
1. Use a dedicated emulator, verify its serial and install the debug app and instrumentation APK.
2. Check a fresh launch in airplane mode, both languages and calendar modes, manual progress across restarts, the Hail Mary cue handoff, pace controls and background playback.
3. Use test-only links, recordings and album revisions. Check continuity when the app and content update.

## Outputs
Record checks and remaining limitations in check.md. Export representative emulator screens into the evidence folder.

## Check
A reviewer must distinguish exercised cases from release requirements still awaiting a physical device, real home Wi-Fi or editorial judgment.
