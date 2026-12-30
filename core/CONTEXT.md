# Shared Kotlin core

## Inputs
- Reference in [content sources](CONTENT.md) and [assessment](../checks/01_assess/assessment.md).
- Working sources in `src/main/kotlin/prayerbook/core/` or `src/main/kotlin/prayerbook/pack/`.

## Process
1. Update the relevant model, rule or importer and its tests. Keep Android and desktop dependencies outside this module.
2. Treat changes to IDs, repeated cues or a pack schema as compatibility changes. Coordinate narration checks with script changes.

## Outputs
A JVM library consumed by Android and Studio. The guide exporter writes ignored TSVs under .work/guides.

## Check
Run `./gradlew :core:test :core:exportGuides` and inspect the tests for sequence, schedule and pack boundaries.
