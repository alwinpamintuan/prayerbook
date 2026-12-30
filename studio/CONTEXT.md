# Prayerbook Studio

The Windows editor publishes versioned family albums for [Prayerbook](../GOAL.md). See the [editor and transfer guide](README.md).

## Inputs

- Shared format and validation reference in `core/src/main/kotlin/prayerbook/pack/Album.kt` and `core/src/main/kotlin/prayerbook/pack/Packs.kt`.
- Paired transfer reference in `core/src/main/kotlin/prayerbook/pack/StudioClient.kt`.
- Bundled bilingual collections in `core/src/main/kotlin/prayerbook/devotions/`.
- Shared illustration and icon reference in `android/src/main/res/drawable/`.
- Build settings in `studio/build.gradle.kts` and editor code in `studio/src/main/kotlin/prayerbook/studio/`.

## Process

Begin with a new album, the original text of a starter collection or an existing publication. Preserve item IDs when revising a collection. Prepare the texts, order, cover, approved recordings and timing marks. Preview each language and review its sources. Publish an immutable local revision or export a file. Enable sharing only on the chosen home network.

## Outputs

The Windows launcher opens the editor. A `.prayerbook` album travels by manual import or paired Wi-Fi. Pairing credentials stay separate. Only the mobile app maintains personal additions and playback progress.

## Check

From the repository root, run `.\gradlew.bat :core:test :studio:test :studio:installDist` and `.\studio\PrayerbookStudio.cmd --check`. Inspect the rendered editor pages in `studio/build/reports/screens/`. Verify a real phone transfer before relying on a home network.
