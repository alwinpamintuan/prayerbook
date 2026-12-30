"""Build a continuous local guide and its millisecond cue boundaries from edited WAVs."""

import argparse
import hashlib
import json
import os
import re
import subprocess
import tempfile
import wave
from pathlib import Path


HERE = Path(__file__).resolve().parent
SCRIPTS = HERE.parent / ".work/guides"
ASSETS = HERE.parent / "android/src/main/assets/voices"
RATE = 24_000
BYTES_PER_MS = 2 * RATE // 1000
FFMPEG = os.environ.get("FFMPEG", "ffmpeg")


def script_ids(script: Path, digest: str) -> list[str]:
    source = script.read_text(encoding="utf-8")
    if hashlib.sha256(source.encode()).hexdigest() != digest:
        raise ValueError(f"Text, speaker or cue order changed. Review the audio for {script}.")
    ids = []
    for line in source.splitlines():
        key, voice, text = line.split("\t")
        if not re.fullmatch(r"[a-z0-9-]+", key) or voice not in {"LEAD", "RESPONSE"} or not text:
            raise ValueError(f"Invalid cue in {script}")
        ids.append(key)
    if not ids:
        raise ValueError(f"No cues in {script}")
    return ids


def read_pcm(path: Path) -> bytes:
    with wave.open(str(path), "rb") as audio:
        if (audio.getnchannels(), audio.getsampwidth(), audio.getframerate()) != (1, 2, RATE):
            raise ValueError(f"Expected 24 kHz mono PCM16 in {path}")
        samples = audio.readframes(audio.getnframes())
        if len(samples) != audio.getnframes() * 2 or not any(samples):
            raise ValueError(f"Silent or truncated take in {path}")
        return samples


def render(keys: list[str], masters: Path, output: Path) -> list[int]:
    boundaries = [0]
    with wave.open(str(output), "wb") as mix:
        mix.setparams((1, 2, RATE, 0, "NONE", "PCM"))
        for key in keys:
            mix.writeframes(read_pcm(masters / f"{key}.wav"))
            # Round elapsed samples only once per cue, avoiding cumulative drift.
            boundaries.append(round(mix.getnframes() * 1000 / RATE))
    if any(a >= b for a, b in zip(boundaries, boundaries[1:])):
        raise ValueError("Zero-length cue")
    return boundaries


def verify(folder: Path, title: str, expected: list[int]) -> None:
    marks = json.loads((folder / f"{title}.json").read_text(encoding="utf-8"))
    if marks != expected or any(type(t) is not int for t in marks):
        raise ValueError(f"Wrong cue boundaries for {title}")
    pcm = subprocess.check_output([
        FFMPEG, "-v", "error", "-xerror", "-i", folder / f"{title}.m4a",
        "-ac", "1", "-ar", str(RATE), "-f", "s16le", "-",
    ])
    # A decoder can expose up to one trailing AAC frame of padding.
    if abs(len(pcm) // 2 - marks[-1] * RATE / 1000) > 1024 + RATE / 2000:
        raise ValueError(f"Wrong duration for {title}")
    for start, end in zip(marks, marks[1:]):
        if not any(pcm[start * BYTES_PER_MS:end * BYTES_PER_MS]):
            raise ValueError(f"Silent cue at {start} ms")


def build(edition: str, digest: str, check: bool) -> None:
    if not re.fullmatch(r"[a-z]{2,3}/[a-z0-9-]+", edition):
        raise ValueError(f"Invalid edition {edition}")
    lang, title = edition.split("/")
    ids = script_ids(SCRIPTS / f"{edition}.tsv", digest)
    target = ASSETS / lang
    with tempfile.TemporaryDirectory(dir=HERE, prefix=".build-") as folder:
        staging = Path(folder)
        wave_file = staging / "master.wav"
        marks = render(ids, HERE / "masters" / lang, wave_file)
        if check:
            verify(target, title, marks)
        else:
            subprocess.run([
                FFMPEG, "-v", "error", "-xerror", "-i", wave_file,
                "-c:a", "aac", "-b:a", "64k", "-movflags", "+faststart",
                staging / f"{title}.m4a",
            ], check=True)
            (staging / f"{title}.json").write_text(json.dumps(marks) + "\n", encoding="utf-8")
            verify(staging, title, marks)
            target.mkdir(parents=True, exist_ok=True)
            for ext in ("m4a", "json"):
                (staging / f"{title}.{ext}").replace(target / f"{title}.{ext}")
        print(f"{edition}: {len(ids)} cues, {marks[-1]} ms, audio and timing verified")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Verify shipped files without replacing them")
    options = parser.parse_args()
    editions = json.loads((HERE / "scripts.json").read_text(encoding="utf-8"))
    for name, checksum in editions.items():
        build(name, checksum, options.check)
