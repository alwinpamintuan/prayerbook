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

## Git and releases

- Begin with `git status --short --branch` and the latest release tag. Preserve edits outside your assignment. Review the staged diff and run `git diff --cached --check` before committing.
- Commit each independently verified feature, fix or maintenance change before starting the next one. Use Conventional Commits, for example `fix(reader): preserve the bead across language changes`. The integrating agent owns commits when work runs in parallel.
- Stage explicit paths. Include required source, tests, schemas, licensed assets, build tooling and concise verification notes. Keep generated packages, design galleries, capture dumps and machine-specific files local. Review any new binary or ignore exception before adding it.
- For a release, update Android versionName and increment versionCode. Complete the assessment, build and verification checks in CONTEXT.md. Record results, limitations and upgrade evidence. Stop on failed required checks.
- From a clean tree, create an annotated `vMAJOR.MINOR.PATCH` tag on the verified release commit matching versionName. Never move published tags. Give corrections a new patch release.
- Before pushing, confirm the destination is the private GitHub repository `alwinpamintuan/prayerbook`. Push verified commits to the intended branch and the specific release tag together with `git push --atomic origin main refs/tags/vX.Y.Z` for releases on main. Verify remote branch and peeled tag IDs against local Git. Never force-push or mirror the workspace.
- Report commit IDs, tags, checks and push status. If authorization or network access blocks a push, retain the local commits and report the remaining step.
