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
| Astro showcase and GitHub Pages | [Website](site/CONTEXT.md) |
| Release evidence and next test | [Verify](checks/03_verify/CONTEXT.md) |

Use only the needed contracts. Keep personal exports, credentials and private audio takes out of source control. Check the selected device serial before installing test packages.

## Implementation and verification

- Read [architecture](ARCHITECTURE.md) for ownership. Search for existing implementations, callers, tests and resources first. Prefer the smallest coherent change. Add files only for a distinct responsibility in the owning module. Avoid parallel systems and unrelated refactoring.
- Keep shared rules in Core. Reuse Android design controls, theme tokens, catalog projections and storage APIs, and Studio widgets and Core validators. Update preferences from the current value inside the transaction. Check dynamic icon names and Studio resource packaging before removing assets.
- Use the Gradle wrapper, Kotlin, Compose, existing AndroidX libraries and project scripts. Justify new dependencies in assessment after checking current tools, compatibility, licensing and security. Get approval for stack changes, major upgrades, schema or protocol changes, destructive work and changes to intended behavior or design. Preserve applied migrations and stable IDs.
- Add regression coverage before changing important behavior. Run affected module tests and the [Windows verification commands](README.md) before completion. Include the relevant device or transfer checks and compare screens for UI work. Run the Maven audit after dependency changes. Report any checks you could not run.
- Keep docs synchronized. Put scratch output in ignored work directories. Leave no obsolete implementation or temporary files in the change. Confirm consumers and ownership before deletion.

## Git and releases

- Begin with `git status --short --branch` and the latest release tag. Preserve edits outside your assignment. Review the staged diff and run `git diff --cached --check` before committing.
- Commit each independently verified feature, fix or maintenance change before starting the next one. Use Conventional Commits, for example `fix(reader): preserve the bead across language changes`. The integrating agent owns commits when work runs in parallel.
- Stage explicit paths. Include required source, tests, schemas, licensed assets, build tooling and concise verification notes. Keep generated packages, design galleries, capture dumps and machine-specific files local. Review any new binary or ignore exception before adding it.
- For a release, update Android versionName and increment versionCode. Complete the assessment, build and verification checks in CONTEXT.md. Record results, limitations and upgrade evidence. Stop on failed required checks.
- From a clean tree, create an annotated `vMAJOR.MINOR.PATCH` tag on the verified release commit matching versionName. Never move published tags. Give corrections a new patch release.
- Before pushing, confirm the destination is the public GitHub repository `alwinpamintuan/prayerbook`. Push verified commits to the intended branch and the specific release tag together with `git push --atomic origin main refs/tags/vX.Y.Z` for releases on main. Verify remote branch and peeled tag IDs against local Git. Never force-push or mirror the workspace.
- Report commit IDs, tags, checks and push status. If authorization or network access blocks a push, retain the local commits and report the remaining step.
