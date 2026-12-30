pass

## Bloom website

A clean copy of the website built both static routes with Node 24 and npm ci. The six Playwright cases passed. npm audit reported no vulnerabilities. Windows verification passed for the unchanged app modules and the Maven audit found no matches across 331 versions.

# Build receipt for 0.12.1

Android version code 25. The offline verification script passed with 147 Gradle tasks (41 executed and 106 up to date), including screen tokens, both APK variants, Android test APK, guide export, lint and Studio. All 290 JVM tests passed without skips (72 core, 201 Android, 17 Studio). Lint found no errors and reported 11 debug and 7 release warnings about dependency updates, target API and available storage. Gradle and the JBR also emit deprecation and native-access notices.

Checked the Studio launcher and the English Hail Mary audio and cue times (19,338 ms, two cues). Verified the debug APK v2 signature and both review package hashes. Installed and packaged debug APK SHA-256 `151151de02a3864e6160515ce9f4d97a2fc9e9adfb0a49b4806f575211c70eb8`. The release APK is unsigned. [Android checks](../03_verify/check.md)

# Build receipt for 0.12.0

Android version code 24. The offline Gradle run completed 98 tasks, including the screen token gate, guide export, both APKs, lint and Studio distribution. All 269 JVM tests passed without skips (72 core, 184 Android, 13 Studio). Lint found zero errors and two existing warnings for target API and available recording storage. Gradle and JBR still issue deprecation or restricted-access warnings.

Verified the Studio launcher and the packaged English Hail Mary (two cues, 19,338 ms). Build Tools verified the debug v2 signature. The installed and assembled APKs shared SHA-256 `7d7ef74cb015744b6c394657bf93f1926d26069f7bfb351b92eecacf0be3d2a3`. [Android checks](../03_verify/check.md)

# Build receipt for 0.11.1

Android version code 23. The offline Gradle suite passed all 98 tasks including the design token gate, guide export, debug and instrumentation assemblies, lint and Studio distribution. All 262 JVM tests passed without skips (72 core, 177 Android, 13 Studio). Lint reported zero errors and the existing target API and recording storage warnings. Gradle still reports deprecated features.

The Studio launcher, package checks and the existing 19,338 ms Hail Mary with two cues passed. Build Tools verified the APK v2 signature. The installed and packaged debug APK shared SHA-256 `cb4443b72a5e76d8cbd7f5f087a85abdaf26b8d9ba0aa4b97ccce3ebb4549155`. [Device verification](../03_verify/check.md)

# Build receipt for 0.11.0

Android version code 22. Offline Gradle completed the design token check, guide export, app and instrumentation assembly, lint and Studio distribution. All 257 JVM tests passed with no skips (72 core, 172 Android, 13 Studio). Android lint reports zero errors and the two existing warnings for the target API and recording import space. Gradle still reports deprecated features.

Studio launcher and packaging checks passed. The existing Hail Mary sample has two verified cues in 19,338 ms. The debug APK is 27,291,605 bytes. Build Tools verified its v2 signature. The packaged and installed APK shared SHA-256 `1543a97e085881142646fab2ef3c878c1e023763c6e6657889d41088fd834512`. [Device verification](../03_verify/check.md)

# Build receipt for 0.10.1

Version code 21. Offline Gradle passed guide export, the design token gate, Android app and instrumentation assembly, lint, Studio distribution and 254 JVM tests. Reports show 72 core, 169 Android and 13 Studio tests with no failures, errors or skips. Lint has no errors and retains the target API and recording storage warnings. Gradle still reports deprecated features.

The Studio launcher check passed. The bundled English Hail Mary passed audio and timing checks with two cues in 19,338 ms. Build Tools verified the v2 signature on `build/review/Prayerbook-0.10.1-debug.apk` (27,314,800 bytes). The installed APK matched SHA-256 `e8426897f7b6f3a7dfb822ebc47c28a1843b0d3d11fafdf3df77a1c9f92b239f`. [Device checks](../03_verify/check.md)
