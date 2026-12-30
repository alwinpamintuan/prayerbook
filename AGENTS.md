# Prayerbook

An ICM development pipeline for a native Android app, a shared Kotlin library and a Windows album editor.

Start at [the persistent goal](GOAL.md) for current release scope and evidence. [The workspace contract](CONTEXT.md) routes releases.

| For this change | Open |
| --- | --- |
| New requirement or dependency | [Assess](checks/01_assess/CONTEXT.md) |
| Code and shared data models | [Build](checks/02_build/CONTEXT.md) |
| Prayer wording or local calendar | [Core](core/CONTEXT.md) |
| Pack validation or paired transfers | [Core](core/CONTEXT.md) and [Studio](studio/CONTEXT.md) |
| Android reader, player, personal data | [Android](android/CONTEXT.md) |
| Typography, layout, interaction or artwork | [Design](design/CONTEXT.md) |
| Recorded speech and timing | [Narration](narration/CONTEXT.md) |
| Windows album editing | [Studio](studio/CONTEXT.md) |
| Release evidence and next test | [Verify](checks/03_verify/CONTEXT.md) |

Use only the needed contracts. Keep personal exports, credentials and private audio takes out of source control. Check the selected device serial before installing test packages.
