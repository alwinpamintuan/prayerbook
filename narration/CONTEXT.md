# Offline narration

One English Hail Mary demonstrates synchronized playback. The master WAVs are
edited, dry AI speech from OpenAI Sound. The lead uses the Grace study voice.
The answering voice uses a second catalog speaker. The response was slowed
slightly and an omitted “at” was restored using a short syllable from another
take of the same speaker. Both clips were trimmed and level-matched. Human
review of wording, pronunciation and rights remains necessary before public release.

## Inputs

- Reference script source in [FamiliarReadings.kt](../core/src/main/kotlin/prayerbook/core/FamiliarReadings.kt).
- Approved script fingerprints in `scripts.json` and clean mono WAV files in `masters/en/`.
- Run `./gradlew :core:exportGuides` from the repository root to export cue IDs, speakers and text for verification.

## Process

Use Python 3.10+ and FFmpeg on PATH, or set the FFMPEG environment variable
to the executable. Run `python -I narration/compile.py` only when rebuilding
the shipped audio. The script reads the exported UTF-8 TSV, validates its SHA-256
after normalizing line breaks to LF, joins the WAVs in script order, and derives
each cue boundary from cumulative PCM samples. Only editions in scripts.json
are compiled. A script change requires listening to the revised master and
reviewing the updated fingerprint before building again.

## Outputs

[AAC recording](../android/src/main/assets/voices/en/hail-mary.m4a) and
[cue boundaries](../android/src/main/assets/voices/en/hail-mary.json).
Timing uses integer milliseconds from zero through the end of the recording.
Each interval includes its start and excludes its end. Keep original takes
and private Sound continuation data outside version control in the ignored cache.

## Check

After exporting scripts, run `python -I narration/compile.py --check`.
The check decodes the packaged audio and verifies the script, cue order, intervals,
duration and presence of sound. Listen across the voice transition and verify
each line against the text. See [check.md](check.md) for this edition.
