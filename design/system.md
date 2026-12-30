# Prayerbook design language

## The Rosary in 0.12.1

[English on Android](../checks/03_verify/screens/v121-en.png) · [Filipino on Android](../checks/03_verify/screens/v121-fil.png)

Use three choices throughout the standalone Rosary. Read offers a timer or manual turns. Pray along lets the reader choose who responds. My rosary opens a compact order of prayer. Show the current settings first and keep Apply reachable when more options expand.

Give both speakers the same prayer type. Reserve the answer controls and timer space on both turns. Slide a single device-colored highlight between the measured text blocks using the litany’s 305 ms easing. Keep text, bead strand and transport stationary. With animations disabled, change the selection immediately. At large type, use manual phrases with a visible count and let the reader finish a long line before advancing.

## Rosary companion in 0.12.0

[English on Android](../checks/03_verify/screens/v120-en.png) · [Filipino on Android](../checks/03_verify/screens/v120-fil.png)

Use the device palette for the selection, speaker highlight, drawn rosary and controls. Keep the chapel, painting and candle in their original colors. The two speaking roles share a position and transport. Move emphasis to the next speaker without moving the buttons. In Lead me the response gets a larger reading style and a countdown. At large font scales stack choices, make the whole settings list scrollable and keep all prayer text reachable.

Keep the same bead when opening a reflection. An untimed pause is the default. Finishing a timed pause still leaves the choice to return with the reader. Playback preferences apply on Done. The guide and library player use separate clocks and speeds.

## Reader refinements in 0.11.1

[English comparison](../checks/03_verify/screens/v111-en.png) · [Filipino comparison](../checks/03_verify/screens/v111-fil.png)

Use the 16 sp strong title for primary reader actions. Keep disabled navigation in place with a quieter surface. Use the existing focus prayer style for the italic meditation question. Keep five mystery markers separate from the bead count. At enlarged type, collapse repeated context and decorative artwork before taking space from the words.

Keep Focus available through the entire spoken decade. Show the saved bead below the repeated prayer and the mystery on the return shortcut. Keep speaker selection across translations within a shared Angelus visit. System Back leaves Amen without restoring progress. Reopening the closing prayer is an explicit action.

## Native Android 0.11

[English screens](../checks/03_verify/screens/v11-en-spread.png) · [Filipino screens](../checks/03_verify/screens/v11-fil-spread.png)

1. Offer a quiet beginning with a chapel, a single optional intention and a direct start. Keep the intention within the open visit.
2. On each mystery, place Scripture and reflection above the decision to pause or pray. The prayer can scroll while the action stays anchored.
3. In Focus, keep the prayer still on repeated beads. Move only the marker. Use the primary color for the response, a large target for turning and the strand for correcting the count.
4. Keep personal, shared and response-only emphasis at the same level in the Angelus. At large type the selector collapses into one control and each turn can scroll.
5. Use the booklet illustration and part number to orient physical-bead prayer. The ten Hail Marys share one row that can reopen the current bead.
6. Close with the dove, thanksgiving and the chosen intention. Leave the length of the final silence up to the reader.

Use the current Material scheme for interactive colors. Keep the painted colors of the chapel and cemetery illustrations across palettes. Prayer sizes follow the user's reading preference and Android font scale.

## Native Android 0.10

The calendar study puts the Rosary and the most immediate return to prayer above the calendar on Today. The seasonal and feast rows share the same edge, seal footprint and surface hierarchy as the reading lists. Keep short shortcuts on colored paper. Longer titles and large type use the full-width list. Put the time-of-day routine below these shortcuts when a saved prayer takes priority.

Use the system primary color for the selected date and action, an outline for a different current date, and dots for featured days. TalkBack receives a complete date and celebration, including the year. Keep the month selection while inside a prayer. Leave date-browsing separate from progress. The novena strip pairs a passive segmented indicator with a written completion count and a separate All days action. Never use calendar-style numbered targets to represent passive progress. Keep the primary action tied to the saved prayer. Label the cover destination even at large type. Use a short transition on selected content while month controls stay in place.

The saint page connects a short biography and a reflection to the installed litany. Locate the prayer in the current edition. Preserve the response across languages when the two editions have matching structure. Keep the previous and next controls still while invocations move.

## Native Android 0.9.5


Place the latest compatible booklet on Today and the latest in each collection near its cover. Where there are several, use the list action for saved places. A direct resume goes straight to the prayer. When another entry point might replace a saved place, show one clear destination and a separate choice to start again. Previewing the order leaves the saved place alone.

Show selection, bookmark and completion as distinct states on the nine-day grid. Give each a spoken equivalent. Keep the chosen visit or day in the pinned action when the optional illustration disappears at larger text sizes. Pair brief answers with their role on the next page when the pair can fit. Use the same touch target to reveal the rest of a long reading before advancing.

Use a numbered station mark and a short title for orientation. Identify the opening and closing by name. In Group reading, distinguish the leader, common reply and personal prayer. Keep each timed pause independent. Freeze the remaining time when leaving that passage until the reader resumes it. Closing a booklet ends its clocks.

## Native Android 0.9.4


Use the same collection and outline components for shrine and Eucharistic booklets. Number only the fourteen Stations. Give the opening and closing a cross seal. The recurring exchange sits in a low tonal panel, with the meditation and personal prayer below. Keep the response treatment when the reader uses clear type. Measure all text before allocating space for artwork. Keep the meter, toolbar and navigation outside the turning page.

Present the Holy Hour as four named meditations and a closing. Inside the reader, make the four pauses individually accessible in the order. Each silence has a separate timer with stable buttons, tabular digits and a plain-language remaining time for accessibility. Elapsed time accounts for screen sleep. Finishing a countdown never advances the prayer.

## Native Android 0.9.3


Keep the shrine booklet cover, numbered order and single bottom action on one scrollable page with the action pinned. Measure the actual title. Use the large headline when it fits on one line. Otherwise use a balanced medium headline, stepping down to small only when it saves a line. Preserve system scaling. Let the weekly response use the family panel and leave the controls outside the turning page.

Show all nine day numbers in fixed positions. Distinguish a selection by shape and color and a completed day by a check. Missing Studio days keep their position and are disabled. Stack three rows on narrow phones. Use a silent countdown with tabular numerals only where the order suggests a duration. Never end a prayer automatically.

## Native Android 0.9.2


Use the landscape to identify the collection and the three candles to introduce the choice of visit. Keep the primary action reachable below the scroll area. In a reading, fit the candle, lily, cross or dove into the room remaining after measuring the words. A family response gets a full tonal panel. Repeated Rosary responses use a lighter italic treatment and the existing moving bead. Text takes priority over decoration, especially at large scales.

Keep navigation outside the moving passage. Within a litany, move a single column between measured centers in 305 ms, reverse on Previous and resize the center highlight to fit each pair. Anchor the edge mask to the viewport. Fall back to a scrollable reading when one invocation needs the space. Honor disabled system animations and suppress the edge effect in high contrast.

## Native Android 0.9.1


Use one bookmark for the current prayer. Keep earlier rows neutral even after a jump. Name the saved prayer on Today and the routine cover. Include decade and bead together. Let translated text determine how much room the landscape has. Crop the illustration proportionally. Identify routines sharing a time of day with their opening prayer.

Keep Aa, Contents and the bottom controls in place. Offer the bead chooser through both Contents and the strand. Keep hands-free pacing opt-in and pause it when the reader is interrupted. Offer the reflection at the mystery announcement. Let the cross and candle yield space to the words. Use medium italic for responses and stronger emphasis for the clear face or largest preset. Reveal remaining lines before offering the next prayer.

Name the routine above the intention. After a selection, let Clear undo the choice. Protect a live dedication when the window loses focus. The candle pause is optional and untimed. At Amen, Back restores the previous prayer, Repeat routine begins at the intention, and Return to Today ends the sitting.

## Native Android 0.9.0


Use a single ordered routine list from Today and My library. Keep the daily Rosary and a separate routine suggestion on Today. Name the Divine Mercy Novena in full to distinguish it from the Divine Mercy routine.

The three time-of-day covers are native drawings. Their paired ink and sky colors belong to the illustration. Use the device palette for selected tiles, the lily, dove, candle, bead strand, responses and controls. Let ornamental space contract before shrinking text or touch targets. At large font settings, stack labels above the horizon and show a single column of intentions.

Keep the header and actions outside passage motion. An identical repeated prayer only advances the bead. A change of phase fades between the intention, reading, optional pause and ending. Neither the candle nor the ending starts a timer. A returning reader bypasses the intention screen.

## Native Android 0.8.1

- Keep the toolbar, navigation buttons and position indicators for the Angelus, Stations and litanies outside the turning page. Use a vertical shift for a litany and a quiet fade for reflection. With system motion off, replace the passage directly.
- Give repeated titles enough context. Show the answer under each invocation in Contents, break long lists into groups of ten, and let the whole label wrap. Give a station one number. Use the intention and prayer status to identify a day.
- Preview the active text in reading options. Personal and Group share the same spoken passages. In Personal, remove speaker labels and response emphasis. Preserve the choice across readings.
- Use three focal points of the Annunciation and a distinct illustration per Station. At large type, retain the spoken exchange and a compact position label.
- Keep a private prayer quiet through its closing. A single action leaves the untimed pause. Offer a next intention and Undo after marking a day, including a day that was completed out of sequence.

## Native Android 0.8.0


Keep the title, reading options and bottom controls in place. Reserve the previous button’s space on the first page of a sequence. A new passage turns within the reading area. A repeated bead updates the strand. A new invocation fades into the center. When the response extends beyond the viewport, the primary action reveals the remaining lines before moving on.

Use the radiant cross for familiar prayers, an illustration for Angelus verses, a centered response for litanies, a cross on the fourteen-stop path, explicit checks for completed days and a candle for private reflection. Let readers hide the speaker labels for a quiet reading. Leave private passages out of saved state, history, favorites and daily shortcuts.

Prayer modes · App navigation · [Visual evidence](../checks/03_verify/check.md) · [Artwork and credits](artwork.md)

Use a single uninterrupted near-black or near-white page. Bold Manrope locates the current screen and its actions. Lora sets the prayer text and the Rosary title. Device accents identify the action, active bead, spoken text and current tab. Preserve the colors of the paintings and album symbols across palette changes.

### Praying with the phone

The mode name and chevron open a single-choice sheet. Keep that same control on reflection, silent and final novena pages. Show the saved position above the choices. Keep reading options and the chapter list at the trailing edge. Put the favorite action in the chapter list. A mode switch preserves the exact group, including the response.

- **Guided** uses the existing moving rosette and a steady page for identical prayers. Keep the optional English Hail Mary sample below the response. Highlight the spoken verse in place and reserve full-screen playback for a separate action. Page by complete lines with one line of overlap where space allows. Name the next prayer at a transition and distinguish the three Holy God repetitions.
- **Contemplative** shows one decade with an illustration, a short meditation or Mercy response, and expandable prayers. The ten repetitions share one row. Opening the words does not count a bead. On entry from a mystery, open the Our Father. Reveal only as much as needed and pin a small reference when the heading scrolls away. The mode sheet distinguishes the last confirmed place on the phone from a draft bead. Apply the correction when the user chooses a mode.
- **Hands-free** uses the outer ten stops for count and the inner ring for elapsed time. On a small page let the indicator become a compact progress bar. Use the distance type roles for the two short Chaplet lines. Pause on loss of focus or opening a sheet. Preserve the remaining seconds across a canceled choice. Offer restarting this bead. Show one dominant value and keep Stop in reach during practice. At the tenth deadline give one optional confirmation and wait for a deliberate action. A fresh launch requires Start. Count only trades the words for a larger count, independently for each devotion.
- **Reflection** keeps a Gospel scene and its untimed pause on the same announcement. The text has priority over illustration height. Back from silence returns to the scene. The Our Father is directly available from either page.
- **Divine Mercy** keeps the nine-day strip in the petition and completion. A linked Chaplet has a separate bookmark. Preview it on the petition and keep the day visible in the reader. Its last button names the day. The Amen uses the display medium size in the prayer typeface.

### Roles and controls

| Owner | Responsibility |
| --- | --- |
| [Theme](../android/src/main/kotlin/app/prayerbook/design/Theme.kt) | Compose Material Expressive theme, motion, typography, spacing, shapes, language and enlarged type. Manrope for the interface, Lora for the prayer and cover, and Atkinson Hyperlegible Next for Clear type. |
| [Palette](../android/src/main/kotlin/app/prayerbook/design/Palette.kt) | Read system light or dark colors on API 31+. Keep the page neutral, validate accent pairs and use local lilac when disabled, unavailable or unreadable. Higher contrast strengthens prayer text and buttons. |
| [Controls](../android/src/main/kotlin/app/prayerbook/design/Controls.kt) | Press feedback, 48 dp touch bounds, action buttons, headings, options and grouped rows. |
| [Page motion](../android/src/main/kotlin/app/prayerbook/design/PageMotion.kt) | Give screens, tabs, transport and reading pages a shared transition vocabulary and a direct replacement path for reduced motion. |
| [Settings](../android/src/main/kotlin/app/prayerbook/ui/Settings.kt) | Group preferences by purpose. Use a sheet for a single choice and a focused page for a family of controls. |
| [Shell](../android/src/main/kotlin/app/prayerbook/ui/Prayerbook.kt) | Adapt system icons and reserve layout space for navigation and a compact transport. Maintain a single playback session. |
| [Illustrations](../android/src/main/kotlin/app/prayerbook/design/Illustrations.kt) | Map stable Studio symbols to the Android edition’s seventeen illustrated prints. A personal cover still takes priority. |
| [Reader](../android/src/main/kotlin/app/prayerbook/ui/Reader.kt) | Place the current step in context and keep the prayer still during repetitions. A numbered bead and a text label accompany the color. Advance through unseen text before changing the bead. |
| [Guided player](../android/src/main/kotlin/app/prayerbook/ui/PlayerPage.kt) | Let Media3 drive the active phrase. A marker distinguishes the current speaker. Manual scrolling suspends automatic following. Keep a Material slider under the wavy track for seeking and accessibility. |

### Reading and discovery

- Use [the same prayer row](../android/src/main/kotlin/app/prayerbook/ui/PrayerRows.kt) in collections, search, the A–Z list and favorites. A row opens the words. Put playback in a separate action when words and media are both available. Pure recordings and links retain their native actions. Use the collection seal for recognition, a small check for completed days and a heart for saving.
- Label [reader navigation](../android/src/main/kotlin/app/prayerbook/ui/PrayerIndex.kt) for the task. Expand the active decade and identify its mystery and bead. A change of bead keeps repeated words still. Use light feedback between beads, confirmation at the end of a decade and a quiet completion screen for the Rosary, Chaplet and newly completed days.
- Keep listening controls in reach on return from the player. Animate a [shared cover](../android/src/main/kotlin/app/prayerbook/design/ArtworkMotion.kt) only when both screens have a matching image. Respect disabled animations.
- Reserve time-specific suggestions on Today beside an unfinished prayer. Use meaningful section headings for occasions. Keep a series together in search and allow direct access to a specific day.

### Typography and motion

Use the [Compose Material 3 type scale](https://developer.android.com/reference/kotlin/androidx/compose/material3/Typography) with the local variable font family on all 15 standard and 15 emphasized roles. Select roles in the theme so list rows, form controls and dialogues do not pick separate sizes. English and Filipino use Latin script. Verify line breaks with both languages and the largest text settings when changing the fonts.

| Use | Role | Size / line height in sp |
| --- | --- | --- |
| Main tabs and expanded settings titles | Headline Large emphasized | 32 / 40 |
| Prayer, track and collection titles | Headline Small emphasized | 24 / 32 |
| Sections and sheet headings | Title Large emphasized | 22 / 28 |
| App bars and list rows | Title Medium | 16 / 24 |
| Instructions and supporting details | Body Large and Medium | 16 / 24 and 14 / 20 |
| Controls, settings groups and active actions | Label Large and emphasized counterpart | 14 / 20 |
| Bottom navigation | Label Medium with emphasis on the selected tab | 12 / 16 |

Use 20 sp with 1.5 line spacing as Standard in the reader, player and live preview. Compact uses the 16 sp Body Large size. Large and Extra large keep the previous 27 and 32 sp settings. The cover retains its two-line italic title. Numerals in progress and timing labels use tabular figures. Keep body text on one left edge, with 20 dp margins. Align icon ink with that edge while keeping the full tap area.

The Rosary marker travels on a stationary chain. A system segment tick acknowledges the change on supported devices. With Android animations disabled, marker and counter update in the same frame. Give player entry a vertical transition and detail pages a horizontal one. Tab changes leave the bottom controls in place. Navigation and control changes follow Android animation scaling.

Move to the next prayer from the right and reverse that direction when going back. Keep the current header and footer in place for changes within a prayer sequence. Clamp movement to the reading viewport. Group consecutive identical bead texts by their full call and response. If Android disables animation, render only the target page so two text layers never occupy the same frame.

### Extending Settings

Use one short summary for each destination. A tap opens a choice sheet for language or schedule. A group of related options lives on a page with the same back action, gutters, insets and collapsible heading. A compact header protects space at larger type sizes. Add rows to the relevant group using `Setting`. [Material 3 list shapes](https://developer.android.com/reference/kotlin/androidx/compose/material3/ListItemDefaults) follow the actual length and position in each group. Add a `Page.Preference` entry and its title and content for a new group of controls. Keep each choice in the shared preferences model and use the same controls in the reader and player.

Show only the active device palette and appearance choices available on that Android version. Switch from visual previews to radio rows when space is tight. Flow choice grids to fewer columns as the font grows. Below 360 dp of width at standard type, use two filters per row and show daily prayer shortcuts as rows. At larger text sizes use the same thresholds adjusted by font scale. Let the page scroll with the filters. Share `PageHeading` across main tabs. Keep the outer gutter with the scrolling grid, list or toolbar to avoid double insets.

### Review checks

Every Android pre-build runs `:android:checkScreenTokens`. The check scans Kotlin screens under `app/prayerbook/ui` for inline sp sizes, specific text overrides and numeric tween durations. Move reusable typography to Theme and transitions to the design package. This small source check complements the device tests. Impeccable’s Codex hooks inspect supported web files separately. They require user trust in `/hooks`. Verify Android layouts on the emulator even when the automated checks pass.

Check Today, Prayers, My library, collection detail, search, reading, the bead and step selectors, player and options in both modes. Test an upgrade with an existing reading and a saved recording. Check the Filipino response at 200% system font scale, portrait and short windows, and accessibility focus order. A physical device review remains necessary for touch comfort, TalkBack, listening quality and performance.

Use [Android’s accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps) for interaction and contrast. The [token tests](../android/src/test/kotlin/app/prayerbook/design/ReadabilityTest.kt) check primary controls at 4.5 to 1 in regular mode and 7 to 1 with higher contrast. The [device tests](../android/src/androidTest/kotlin/app/prayerbook/design/DevicePaletteTest.kt) compare the system palette against the applied roles. Inspect the composed screen separately for artwork and overlays.

## Historical decisions for 0.3

The archived 0.3 review documents the earlier version and its drawbacks. This release retired the previous artwork-dependent theme and glass layers. The [Expressive research](https://design.google/library/expressive-material-design-google-research) continues to inform the action hierarchy and shape choices.

## Pray by Occasion

The 0.6 study guides the native screens. Today keeps the Rosary first with the saved decade and bead. Up next initially shows two readings. The daily shortcuts keep a three-column layout until long names or larger type need full rows. My library gives the active recording one transport above favorites and personal media. The other tabs use the mini player.

Prayers switches among Collections, Occasions and All prayers in place, keeping search and navigation still. A choice sheet replaces the connected buttons when the labels need more space. The 12 intentions use vector symbols with six muted background tints. Text inherits the surface foreground. Higher contrast uses the theme surface and foreground for the entire choice. Equal-height pairs share a top optical edge. At large system sizes or below 340 dp the choices become single rows. Wider screens can use three columns.

Results reference the current reading, with one row per series. The first occasion selected in Studio gets priority. The reader distinguishes the leader and response with words and color, keeps both on the same page, and lets long steps scroll above the fixed controls. Private pages state that progress is not saved and omit the heart. Their companion prayer opens in a sheet.

The five additional [collection symbols](../core/src/main/kotlin/prayerbook/pack/Seal.kt) have matching Android cover motifs and Studio previews. New family collections can reuse any symbol without an image file. Older automatic choices retain the same mapping.
