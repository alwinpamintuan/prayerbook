# Native Android app

## Inputs
- Reference in [architecture](../checks/01_assess/assessment.md) and [design system](../design/system.md).
- Working feature sources in `src/main/kotlin/app/prayerbook/` and resources in `src/main/res/`.

## Process
1. Start at MainActivity and PrayerModel for navigation and state. Use the catalog for playback and reading projections.
2. Put screen components in ui, reusable controls in design, private persistence in data and background audio in playback.
3. Keep versions of Room schemas in source control. Add a tested migration when changing the database.

## Outputs
An APK, JVM test reports and an Android instrumentation package under build.

## Check
Run `./gradlew :android:testDebugUnitTest :android:assembleDebug :android:assembleDebugAndroidTest`. Use the [device checks](../checks/03_verify/CONTEXT.md).
