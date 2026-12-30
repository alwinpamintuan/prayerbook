# Technical assessment — expressive Android family preview

## Bloom website

The approved Astro site is independent of the Gradle modules. Node 24.22.3 and npm 12.2.0 support Astro 7.5.5 (MIT) for static pages and Playwright 1.66.1 (Apache-2.0) for browser checks. The site locks dependencies separately. Scoped overrides pick patched css-select and css-what for SVGO until its declared ranges include the fixes. Check SVG optimization and npm audit when changing these pins.

The public repository and site require reviewed media. The site uses sample screenshots and self-hosted fonts. Only the theme persists in browser storage. No new app API, identity, import path, database, release tag or download channel is needed.

## Release 0.12.1

Slide one highlight between stationary speaker passages with the litany motion curve. Keep the standalone Rosary in the existing Compose reader. A visit owns an in-memory speaking turn. A change of pace or of view must not reset that turn or persist an intention. Keep the stable group position in ReadingProgress. Existing DataStore names remain readable, with separate English and Filipino choices on subsequent writes. Timed reading replaces the legacy silent hands-free presentation. The Chaplet and booklet session keep their existing navigation and independent positions.

The offline English guide keeps its packaged cue boundaries. Filipino follows the text. No Room, pack, Studio, service, permission or asset change. Test the upgrade from version 24, interruptions and language conflicts on PrayerbookTest, and compare the same response bounds in both languages. Local tools are JBR 25, SDK 37.1 and Gradle 9.8.2.

## Release 0.12.0

Keep one DevotionPath position per prayer. The reader owns the current bead and any interruption. A foreground Media3 player can clip the packaged English Hail Mary at the recorded handoff and wait for an answer without changing the library player's history. The Filipino edition uses visible, timed text. Leave other prayers manual and never start a recording from a bookmark alone.

Use the existing DataStore for the guide options. Retain legacy silent timers, edition-specific progress, private in-memory intentions and independent booklet positions. Use the existing Material 3 dynamic palette and bundled art. No network requests, new libraries, permissions, database migrations or Studio format changes. Test both editions, all reader modes, voice handoff, pause and return, and local imports on the dedicated emulator.

## Release 0.11.1

Android owns this reader refinement. Preserve the persisted prayer group, booklet section and edition revision. Derive the resume destination from the active section, including the shortened Undas opening. Only an explicit restart or reopening should change a saved position. Keep participation and Focus within the open visit. Test the same Hail Mary across languages and use 200% text to check measured pagination.

Compare repeated Today and Angelus navigation on 0.11.0 and the upgrade, including the cost of decoding the bundled Rosary painting. Reuse bundled art within a bounded lifetime. Keep imported covers and revised Studio text edition-specific. No new dependencies, background work, storage schema, permissions or network calls.

## Release 0.11.0

Android owns the new presentations. The [design reference](../../design/system.md) uses existing Kotlin cues, twenty mystery reflections and the full Undas order. Keep eight Angelus bookmark positions by pairing the closing invitation and prayer on one page.

A live reader visit owns its optional intention. A booklet session owns its mode and temporary Rosary return point. Use the existing reading store and booklet store independently. Undas omits both signs of the cross, so derive positions from the actual section. Reuse the foreground timer, interruption handling and bead correction. No additional runtime dependency, service or migration.

## Release 0.10.1

Keep the calendar suggestion, saved prayer and manually completed days independent. Android derives all three from the selected date, available edition, revision-checked places and completion keys. Previewing an intention must leave both progress stores intact. A selected date supplies context for Undas without changing the booklet default. Use the installed translations and hide unavailable actions after a Studio update. Keep existing prayer IDs and database formats, the local import path and the existing dependencies. Verify fresh and returning profiles, 0.10 upgrades, multilingual navigation and large type against the six native screens.

## Ownership and data

| Layer | Identity and state | Critical invariant |
| --- | --- | --- |
| Kotlin core | Language, mystery, local date, seasonal preference, prayer ID, cue ID and occurrence index | Repeated words can share speech. The third and seventh Hail Mary have distinct occurrences. |
| Narration | One local audio track and N+1 millisecond boundaries per language and guide | Align playback from the current media time. Never move a bead on a wall timer. |
| Android | Room rows for favorites, personal imports and playback checkpoint. DataStore for pace, language, schedule and music. Local files for copied media and packs. | Restoring must resolve the saved edition. Imported content must survive an update to a Studio album. |
| Media3 | A media session service holds narration or video. The music player follows the primary player's play state. | Screen lock, pause, seek and speed changes must leave audio and visible guidance coherent. |
| Studio | Shared Kotlin serialization plus files in a versioned archive. A publisher-qualified ID and revision locate immutable content. | Stage and validate a whole pack before publishing it. Keep old revisions for active sessions. |
| Transport | A user-selected file or locally paired Studio. A YouTube item contains only an external URL. | Playback must never require the network. Sending an album does not send personal listening history. |

## Constraints and evidence

Use direct dependency injection and a single Android activity. Share domain code and format validation through a small Kotlin JVM library. Keep Android resources and system services out of the core. Pin Gradle dependencies, export Room schemas, and use standard Android file pickers. All narration is produced before install. Prefer reviewed recordings over device-dependent live speech for hands-free sessions.

Check the single English Hail Mary recording against its actual cue count. All other prayers use manual reading. Exercise date boundaries, corrupt files, duplicate deliveries, background playback, and an interrupted update. Compare English and Filipino at normal and large text sizes. The emulator can demonstrate flows and media position. A real listener must assess pronunciation, pacing and prayer wording. Test pairing on a home network and the final signing path before relying on this as a permanent installation.

## Evidence sources

[Media sessions](https://developer.android.com/media/media3/session/background-playback) · [Android app updates](https://developer.android.com/google/play/app-updates) · [Storage access framework](https://developer.android.com/training/data-storage/shared/documents-files) · [Android local network](https://developer.android.com/privacy-and-security/local-network-permission).
