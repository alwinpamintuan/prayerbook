# Design system

## Inputs
- Reference principles in [Design language](system.md) and [artwork inventory](artwork.md).
- Working tokens and components in `android/src/main/kotlin/app/prayerbook/design/`.

## Process
1. Choose an existing color, type style and spacing role. Reuse a control or extract a shared primitive.
2. Apply style changes at their owner. Use native scrolling and system animation scaling.
3. Inspect real rendered screens, including a Filipino title and enlarged system text.

## Outputs
Kotlin theme and controls, Android resources and any intentional updates to the reference.

## Check
Compare the Today, reading and playback screens against the visual review in system.md, including text contrast, touch size and clipping.
