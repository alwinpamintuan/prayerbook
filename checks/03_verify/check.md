pass

## Bloom website

Compared the static build with the approved Bloom desktop and phone layouts. Chromium exercised English and Filipino at 11 widths from 320 to 1920 pixels in both themes and at seven widths with 200% text. No horizontal overflow was observed. Desktop and emulated touch tests covered theme persistence, tour screenshots, the tenth bead, switching language, silent playback and reduced motion. Verified both platform notices show 1.0 without download links. These checks cover the website only.

# Family preview 0.12.1 verification

[Before and after](screens/v121-en.png) · [Filipino in dark mode](screens/v121-fil.png) · [Build receipt](../02_build/check.md)

The English comparison uses the 0.12.0 Android review captures and the new 0.12.1 captures. Screens are from PrayerbookTest at 412 × 892 dp. The old mode picker shows bead one and the new picker shows bead five. The Filipino board includes a physical Rosary screen from the integration run before the final settings spacing change.

- Installed 0.12.1 (25) over 0.12.0 (24) on API 37 emulator-5594 in airplane mode. The saved fifth bead of the Glorious Mysteries and the choice to say the response survived the update. The pause and restart smoke check passed on the saved fixture. Restart preserves the bead. The exact speaking turn lasts only for an open visit.
- The Annunciation on bead five kept identical text bounds at the handoff. On the 1030 × 2230 display, the two English passages stayed at y=795–1095 and 1235–1460 px. In Filipino the corresponding bounds were 730–1105 and 1225–1525 px. Recorded the native slide locally. English follows the bundled audio. Filipino uses timed text.
- Checked Read, Pray along and My rosary, inline expansion, settings cancellation, additional response time, waiting for a tap and continuing to bead six. Observed a paused seven-second response through a speed change, meditation, silence, mode changes and switching language. Tested the one-minute timer and the enlarged Filipino manual phrases with Read more at 360 × 780 dp and 200% text.
- Passed 42 Android instrumentation tests plus the paired Studio transfer over ADB. Physical audio, TalkBack, haptics, home Wi-Fi, the family trial and production signing still need separate verification.

# Maintenance verification after 0.12.0

Local cleanup from `11733c6` through `a75cc94`. Android stays at 0.12.0 (24). The tagged family preview receipt below remains unchanged.

- A clean Windows checkout passed [verification](../../_tools/verify.ps1) offline using the installed SDK, JBR 25 and cached dependencies. All 147 Gradle tasks ran. Core passed 72 tests, Android debug 191 and Studio 17. Android has no separate release unit-test task. Both variants assembled and passed lint with warnings. The release APK is unsigned.
- PrayerbookTest on emulator-5596 passed 42 instrumentation checks and the paired Studio transfer over ADB. Installed the debug update over 0.12.0 and checked the **Lead me** bead-five pause and restart. Switched languages, exercised Angelus reading modes and returned from November 2 with the bookmark intact. A Hail Mary favorite and paused listening position survived a restart.
- Eight Android comparisons covered Today, the reader and playback settings, including Filipino, dark mode and 200% text. Excluding the top status area, differences were confined to the system gesture bar. All 16 Studio renders matched the baseline byte for byte.
- OSV reported zero matches across 331 resolved Maven versions. Verified both review package hashes, the debug APK signature and the launcher in the extracted ZIP. Keep generated evidence local. Hosted CI, physical audio and accessibility, home Wi-Fi and release signing remain unverified.

# Family preview 0.12.0 verification

[English](screens/v120-en.png) · [Filipino](screens/v120-fil.png) · [Build receipt](../02_build/check.md)

The boards show native Android captures from the 0.12 integration run, in light and dark device colors at 412 × 892 dp. Labels are outside the screens. The final build includes a countdown rounding fix, small spacing and inset refinements and a shared recording lookup.

- On PrayerbookTest, API 37, emulator-5594, installed over the existing 0.11.0 test app with airplane mode enabled. The saved Creed and the independent Undas fourth-bead summary were present. All 41 instrumentation tests passed on the final build, including packaged guide matching, device colors, storage, bookmarks and Studio transfer.
- In English, observed the speaker highlight change, switched to Lead me, paused the answer on bead five, resumed and verified automatic advance to six. The sound sheet paused playback. Reflection and language switching kept the same bead. The Filipino text flow supported a timed response, a changed pace and a stop at Glory Be after bead ten.
- Expanded the physical Hail Mary inline. Checked a saved physical bead entering its full prayer and returning. Entered untimed silence, started the one-minute timer and returned through meditation. Inspected Filipino at 360 × 780 dp and 200% type.
- Reopened the saved English Rosary in the signed debug build at bead six. Opening settings during playback left it paused. Switching to the silent timer and back kept the same bead. At 200% type the silence controls scrolled clear of the status bar.
- The guide is foreground-only. English speech covers the Hail Mary. Filipino uses timing without speech. A user must start each decade's repeated prayers and advance the other texts. Test speaker balance, Bluetooth, audio interruptions, haptics and TalkBack on the family phone. The headless emulator ran without audible output. The instrumentation transfer test does not establish home Wi-Fi reliability.

# Family preview 0.11.1 verification

[English before and after](screens/v111-en.png) · [Filipino before and after](screens/v111-fil.png) · [Build receipt](../02_build/check.md)

The six pairs compare 0.11.0 review captures with 0.11.1 integration captures on the dedicated PrayerbookTest API 37 emulator (emulator-5594). English uses the light device palette and Filipino the dark palette at 412 × 892 dp. The labels are outside the Android captures. The Undas example now has an active fourth bead.

- Installed over the previous tagged APK in airplane mode. The standalone Glorious Rosary reopened at the Creed. Undas reopened separately at the Resurrection, bead four. A cold launch retained the two places. Checked both weekly and seasonal settings, previewed December 24 and returned to Today.
- Chose Start over on the Sorrowful Mysteries. From Before prayer, previewed the saved Glorious Mysteries and continued at the Creed. Canceling a Filipino preview left the saved entry intact.
- Opened Reflect from the fourth bead in Undas and returned to the same bead in both languages. The litany return shortcut named the mystery and bead. Repeated the reflection and Focus entry from reading options on the packaged build. Focus stayed through bead ten, Glory Be and the Fatima Prayer.
- On the Angelus Hail Mary, English Responses became Mga tugon. At 200% type the Filipino Together version fit in two stops at 412 dp. At 360 × 780 dp an extra stop can still be needed to keep the reply intact. Verified a 360 dp Rosary with a compact mode icon, visible bead count and no split mode word.
- Finished the Joyful Rosary with a family intention. Back from silence returned to Amen. Back from Amen left the prayer complete. Verified the explicit reopening prompt.
- The local Hail Mary sample highlighted both voices. Android reported background playback at 0.9× and the player was returned to 1×. The final APK passed 39 instrumentation tests and one local Studio transfer and revision test over an ADB tunnel.

## Performance observations

Three runs per build, each with three Today → Angelus → Back trips after two warmups. Same Today content, debug builds, software-rendered emulator and Android gfxinfo. The median of the three reported p50 values remained 36 ms. The median p90 went from 113 to 121 ms. The aggregate janky frame counts went from 88/240 to 82/230. These noisy samples do not establish an overall frame-time improvement.

The Android cache test verified reuse, eviction, vector fallback and a Glorious Mysteries thumbnail allocation at most 1/16 of the full painting. The activity's bundled print cache is bounded at 12 MiB. Reader clipping now reuses measured bounds while stationary. Check frame pacing, haptics, TalkBack, wording, long sessions and home Wi-Fi on real hardware with the family.

# Family preview 0.11.0 verification

| Native Android captures | Six across | Three across |
| --- | --- | --- |
| English, light | [Board](screens/v11-en.png) | [Larger view](screens/v11-en-spread.png) |
| Filipino, dark | [Board](screens/v11-fil.png) | [Larger view](screens/v11-fil-spread.png) |

[Design reference](../../design/system.md) · [Build receipt](../02_build/check.md)

Captured during 0.11 integration on the dedicated PrayerbookTest emulator, API 37, emulator-5594, 412 × 892 dp, in airplane mode. The boards use scaled device screenshots with labels outside the screens. The blue accent is the system palette. Android 12 and later can use device colors. Older Android versions retain the fallback palette.

- Installed over 0.10.1. A saved Pasiyam day and a Joyful Rosary bead remained accessible. Checked fresh entry, an optional family intention, silence, the closing prayer and Amen, and reopening after completion. A new session no longer restores the previous Amen.
- Opened the Annunciation, followed the Our Father and tapped through Hail Marys in Focus. Checked correction via the strand. Switched from Filipino to English during the Creed. Tested Personal, Together and Responses on the Angelus, including a Filipino response at 200% system type.
- Opened part six in full Undas, reflected on the Resurrection, counted three beads, visited the litany and returned to bead three. Changed the booklet language and checked the saved place after restart. Hands-free advanced from bead three to four, then paused on opening the contents.
- On the final build the standalone Glorious Rosary kept its Creed while the Undas Rosary held bead four. Reopening the Hail Mary row still showed bead four. The existing local Hail Mary recording continued at 1× in the background. Its highlighted cue changed from the leader to the response.
- The final package passed 37 Android instrumentation tests plus one Studio transfer test over the local ADB tunnel. The tests include the device palette, typography, a restored Rosary inside Undas and separate booklet bookmarks.

Still due on the family phone are tactile feedback, long-session comfort, home Wi-Fi pairing and devotional wording review. No new audio was recorded.

# Family preview 0.10.1 verification

[English comparison](screens/v101-en.png) · [Filipino comparison](screens/v101-fil.png) · [Build receipt](../02_build/check.md)

The comparisons pair the 0.10.0 audit captures with native 0.10.1 on the disposable PrayerbookTest emulator, API 37, emulator-5594, in airplane mode. The six matched views use a 412 × 892 dp display, an October 21, 2026 morning in Manila, device colors, two test completions and three chosen shortcuts. Filipino shows a saved place in Saint Jude. The test data and clock are external to the app.

- A 0.10.0 to 0.10.1 upgrade retained the two completions and custom pins. A fresh start on the final package let us preview Day 3, offered Day 1 as the personal start, and returned to Morning Prayer without creating a bookmark.
- Saving a place covers the previous failure. On the new build we went to Day 3 part 2, opened the October 22 preview, dismissed it, and checked that Today, Novenas and All days still pointed to Day 3. A package reinstall and cold start returned to the same part.
- Undas appeared first after November 1. The calendar icon focused November 2, the marked list showed both celebrations, and the chooser distinguished the booklet default from the selected date’s Rosary.
- October devotions displayed and reopened the Creed. San Pedro opened invocation 38 in both languages. The Filipino contents shortcut opened invocation 1. At 200% system text the feast action remained visible at 360 × 780 dp.
- Deliberate start covers Day 1 for a fresh profile and an intentional switch from Day 3 to Day 4 on another profile. Saved places showed both and reopened Day 3.
- Hail Mary showed both spoken cues. Android reported background playback at 1.25× with all 19,338 ms buffered. The emulator had audio output disabled.
- All 36 device tests passed. The Studio loopback transfer and rollback passed with the emulator clock restored to host time. The deliberately simulated October date was earlier than the temporary certificate’s validity window. Certificate verification remained enabled.

Physical-device upgrade timing, haptics, TalkBack, home Wi-Fi and external editorial review remain separate. An isolated 0.10.0 launch timeout in the earlier audit did not recur in the 0.10.1 checks.
