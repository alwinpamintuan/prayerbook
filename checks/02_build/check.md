pass

# Build receipt for 0.10.1

Version code 21. Offline Gradle passed guide export, the design token gate, Android app and instrumentation assembly, lint, Studio distribution and 254 JVM tests. Reports show 72 core, 169 Android and 13 Studio tests with no failures, errors or skips. Lint has no errors and retains the target API and recording storage warnings. Gradle still reports deprecated features.

The Studio launcher check passed. The bundled English Hail Mary passed audio and timing checks with two cues in 19,338 ms. Build Tools verified the v2 signature on `build/review/Prayerbook-0.10.1-debug.apk` (27,314,800 bytes). The installed APK matched SHA-256 `e8426897f7b6f3a7dfb822ebc47c28a1843b0d3d11fafdf3df77a1c9f92b239f`. [Device checks](../03_verify/check.md)
