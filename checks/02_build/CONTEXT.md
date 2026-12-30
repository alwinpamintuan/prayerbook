# Build independent modules

## Inputs
- Working scope in `checks/01_assess/assessment.md` after `checks/01_assess/check.md` passes.
- Reference module routes in `AGENTS.md` and `settings.gradle.kts`.

## Process
1. Open only the affected module contracts. Keep Kotlin domain tests independent of Android.
2. Run the [project checks](../../README.md) from the root. Serialize builds sharing a KSP output directory.
3. Verify the packaged narration and editor independently of the app UI.

## Outputs
The Android debug package, Studio distribution and test reports are produced in each module's build directory.

## Check
Confirm the build exit status and inspect the test reports before updating check.md with a pass or failure.
