**Archived proposal for Android.** See the [0.4 design system](system.md) and the [native screen captures](../checks/03_verify/check.md) for the implemented design. This proposal removes glass throughout and lets Android supply the color scheme. The clearest visual cue on each screen should answer one question, “Where do I pick up my prayer?”

Today and Collections in a light mint scheme beside the Rosary reader and guided player in a dark jade scheme

The full-size concept shows both brightness modes for comparison. All four screens would share the same mode on the phone. Mint is an example. The illustration, colors and spacing are mockups, with no measurements from a device.

## Patterns worth adopting

| Screen | Look at | How it would work in Prayerbook |
| --- | --- | --- |
| Today | [Google Clock’s active alarm and editing sheet](https://9to5google.com/2025/08/27/google-clock-material-3-expressive-redesign/) and [its return to a solid alarm surface](https://9to5google.com/2025/11/13/google-clock-8-3/) | Give **Resume Rosary** the only filled action. Place the mystery and saved bead immediately above it. Keep the date clear of Mary’s face, use the sunrise mark once and put other mysteries in a sheet. With no saved place, offer **Start Rosary**. |
| Collections | [Google Phone’s favorites and recent calls](https://9to5google.com/2025/08/21/google-phone-material-3-expressive-redesign/) | Keep the Rosary and Divine Mercy visible together. Follow with compact labeled rows for the remaining collections. Reuse the existing vector symbols across languages. No generated cover is needed for a new album. Let long titles and large type switch the pair to full-width rows. |
| Rosary reader | [Androidify’s shaped capture control](https://github.com/android/androidify/blob/main/feature/camera/src/main/java/com/android/developers/androidify/camera/CameraCaptureButton.kt) | Give the current bead a scalloped outline and a number. Pair it with “Hail Mary · 2 of 10” and a spoken position. Keep the other beads quiet. Animate just the change of bead, leaving the repeated prayer still. |
| Guided player | [PixelPlayer’s transport controls](https://github.com/PixelPlayerHQ/PixelPlayer/blob/master/assets/screenshot2.jpeg) and [synchronized lyrics](https://github.com/PixelPlayerHQ/PixelPlayer/blob/master/app/src/main/java/com/pixel/player/presentation/components/player/EmbeddedLyricsPane.kt) | Keep the reader’s line breaks, text size and response weight. A short vertical rule marks the phrase currently spoken. Give Pause the largest target. Suspend automatic scrolling during manual reading and offer **Follow audio** to rejoin. Show music controls only for recordings that support them. |

The common principle comes from [Google’s Expressive research](https://design.google/library/expressive-material-design-google-research). Use shape and contrast to make the main action easy to find. Keep the rest of the page predictable.

## Color behavior

Follow the [Now in Android settings pattern](https://github.com/android/nowinandroid/blob/main/feature/settings/impl/src/main/kotlin/com/google/samples/apps/nowinandroid/feature/settings/impl/SettingsDialog.kt) with independent choices for **Colors** and **Appearance**. [Rhythm’s Compose theme](https://github.com/cromaguy/Rhythm/blob/main/app/src/main/java/chromahub/rhythm/app/shared/presentation/theme/Theme.kt) is a useful example of Expressive motion alongside Android dynamic schemes.

- **Colors** defaults to Use device colors on Android 12 and later. Read the [system-provided Compose scheme](https://developer.android.com/develop/ui/compose/designsystems/material3#dynamic_color_schemes). A proposed plum and lavender Prayerbook pair covers Android 8–11 and people who opt out. No wallpaper access or network request is needed.
- **Appearance** defaults to Follow system, with Light and Dark available. Carry the same scheme through Today, the reader, playback, sheets, navigation and system bars. Opening a collection or changing recordings should never change the palette.
- **Higher contrast** takes precedence. Where a response accent is too faint, use the main text color and keep the weight and position marker. Use a tested solid fallback pair for any text that still falls short.

| Material roles | Assignment |
| --- | --- |
| `surface` / `onSurface` | Opaque reading page and prayer text |
| `surfaceContainer` / `onSurface` | Grouped rows, navigation and a single reserved mini-player area |
| `primary` / `onPrimary` | Resume, Next bead, Pause and the numbered current bead |
| `primaryContainer` / `onPrimaryContainer` | Rosary tile |
| `tertiaryContainer` / `onTertiaryContainer` | Divine Mercy tile |
| `secondaryContainer` / `onSecondaryContainer` | Selected navigation destination |

Apply the palette to vector backgrounds, symbols and selected accents in commissioned artwork. Preserve natural skin tones, the gold halo and personal photographs. Keep the written labels and distinct symbols even when Android supplies a nearly monochrome scheme.

## What the current project can reuse

The [Android module](../android/build.gradle.kts) already includes Compose Material 3 and the [theme](../android/src/main/kotlin/app/prayerbook/design/Theme.kt) already uses Expressive motion. No new UI library is needed for these screens. The linked apps are design references only.

- Replace fixed foreground and background pairs at the theme level. Retire Haze, glass outlines, artwork-driven control tints and the second floating dock together. Reserve space for navigation and playback so the final list row can scroll completely into view.
- Retain the [collection symbol keys](src/main/kotlin/prayerbook/design/CollectionSeal.kt) used by Studio. Resolve their colors in Android. Use [Material list shapes](https://developer.android.com/reference/kotlin/androidx/compose/material3/ListItemDefaults) and [connected button shapes](https://developer.android.com/reference/kotlin/androidx/compose/material3/ButtonGroupDefaults) for the reader’s two ordinary actions. Previous and Next are commands, so neither should behave like a selected toggle.
- Preserve the [interactive Material slider](../android/src/main/kotlin/app/prayerbook/design/FineSlider.kt) for seeking. A wave can decorate its played portion if scrubbing and accessibility still work. A progress indicator alone cannot replace the slider.

## Review before shipping

1. Compare all four screens in light and dark with muted, vivid and grayscale device schemes, then the offline fallback. Check system bar icons and open sheets. Measure text against rendered surfaces using [Android’s accessibility guidance](https://developer.android.com/guide/topics/ui/accessibility/apps). Aim for 7:1 for prayer text and at least 48 dp for interactive targets.
2. Read the same decade in English and Filipino at 100%, 150% and 200% text size. When a response extends below the viewport, the forward action should reveal the rest before advancing to the next bead. Announce the bead as one position, without ten tiny touch targets.
3. Pause mid-response, enlarge the text, seek backwards and resume. Check that the current line stays visible, the text does not shift when emphasis changes and the player never hides the final line. Repeat with TalkBack and animations disabled.
