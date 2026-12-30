pass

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
