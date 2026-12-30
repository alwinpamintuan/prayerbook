# Prayerbook architecture

Prayerbook works offline. The Android reader and Windows editor each depend on the Kotlin/JVM library in `:core`. They exchange published albums. Personal reading history, recordings and favorites stay on the phone. There is no hosted application API.

## Where changes belong

| Owner | Responsibility |
| --- | --- |
| [Core](core/CONTEXT.md) | Under `core/src/main/kotlin/prayerbook/`, `core/` owns reading order and calendar rules, `devotions/` owns bundled collections and `pack/` owns the archive, cues and paired client. Keep this module free of Android and Compose APIs. |
| [Android](android/CONTEXT.md) | Under `android/src/main/kotlin/app/prayerbook/`, `model/` projects content and state, `ui/` renders screens, `design/` provides controls and tokens, `data/` handles private storage and `playback/` owns audio. |
| [Studio](studio/README.md) | Under `studio/src/main/kotlin/prayerbook/studio/`, Compose Desktop edits drafts, prepares files and offers local sharing. Reuse Core validation for both preview and publication. |
| [Design](design/system.md) | Studio compiles the seal in `design/src/main/kotlin/`. Its Gradle resource task also consumes Android's `book.webp`, `ic_*.xml` and Lucide license. Check runtime icon lookups before renaming files. |
| [Narration](narration/CONTEXT.md) | Core exports ordered guides to `.work/guides/`. The Python compiler and FFmpeg check reviewed audio and timings. Treat cue order, repeated text and IDs as compatibility constraints. |
| [Website](site/CONTEXT.md) | Astro builds two static pages from `site/`. The browser runs a silent reader preview and a bead counter using sample content. GitHub Pages serves the result independently of Kotlin builds, user data and application releases. |

## Reader and playback

1. `MainActivity` hosts Compose. `PrayerbookApp` supplies the process-wide catalog, library and playback state. `PrayerModel` owns the page stack and combines the selected language, built-in catalog and installed albums into shelves.
2. Screens render those projections and send actions back to the model. Keep temporary sheet state local. Reuse `PrayerSearch` logic for matching and ranking. Preserve stable IDs across language changes, bookmarks and album revisions.
3. `PrayerService` owns the Media3 session for background listening. `Playback` maintains listening state and orders checkpoint writes. The reader's foreground `BeadPlayer` plays short clips or silence without replacing the library queue or its checkpoint. Interruption and restart must leave the guide paused.

## Android persistence

| Store | Ownership and compatibility |
| --- | --- |
| Room `library.db` | `LibraryDatabase` v1 stores `personal_items`, `favorites` and `playback`. Preserve exported schemas in `android/schemas/`. Future changes need a tested migration. |
| Preferences DataStore `prayerbook` | `LibrarySettings` maps stored keys to typed preferences, including the pairing value. Apply changes to the current value inside `edit` so overlapping updates preserve unrelated fields. Keep credentials out of logs and exports. |
| Private SharedPreferences | `manual-reading`, `routines` and `booklets` retain their own positions. `today` selects which kind to prioritize. These formats are part of upgrade compatibility. |
| App-private files | `Library` owns personal media in `noBackupFilesDir/recordings`. `AlbumStore` owns imported content in `noBackupFilesDir/albums`. Database transactions cannot roll back physical file operations. Test failure paths before changing cleanup behavior. |

## Studio and transfers

Studio edits a draft in memory. An asynchronous open must preserve edits made while it was loading. Export writes a `.prayerbook` archive. Publication adds an immutable local revision. Preserve album and entry IDs when revising existing content.

For manual imports Android inspects a content URI, then reopens it and checks the expected album on installation. For paired sync the user supplies a separate pairing code or file. Core's `StudioClient` verifies the pinned Studio identity over TLS. Both routes use `Packs` to validate and stage content before committing a revision. Keep personal data outside this flow and test both clients when changing a shared rule.

## Verification and delivery

Use the [Windows build and device instructions](README.md) and [release contract](CONTEXT.md). Scripts in `_tools/` handle verification, dependency review, emulator checks and local packaging. CI checks source and builds. Signing, family distribution and release tags remain separate manual decisions.
