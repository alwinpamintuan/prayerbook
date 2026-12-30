"""Exercise the English guide on a disposable PrayerbookTest AVD at normal font size.

Use a fresh debug install or the Pray along / I’ll respond bead-five fixture left by a previous run.
This changes the test bookmark and guide mode. It never resets application data.
"""

import argparse
import os
from pathlib import Path
import re
import shutil
import subprocess
import tempfile
import time
import xml.etree.ElementTree as ET


APP = "app.prayerbook.debug"
BEAD = r".*Bead 5 of 10"
OUTPUT = Path(__file__).resolve().parents[1] / ".work" / "rosary-smoke"


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--serial", required=True)
    serial = parser.parse_args().serial
    if not re.fullmatch(r"emulator-[0-9]+", serial):
        parser.error("Specify an emulator serial.")
    sdk = Path(os.environ.get("ANDROID_HOME", Path.home() / "AppData/Local/Android/Sdk"))
    local = sdk / "platform-tools/adb.exe"
    adb = local if local.is_file() else shutil.which("adb")
    if not adb:
        raise SystemExit("Set ANDROID_HOME or add adb to PATH.")

    def run(*args):
        return subprocess.check_output([adb, "-s", serial, *args], stderr=subprocess.PIPE, timeout=35)

    def shell(*args):
        return run("shell", *args).strip()

    if run("emu", "avd", "name").strip().splitlines()[:1] != [b"PrayerbookTest"]:
        raise SystemExit("Expected the dedicated PrayerbookTest emulator.")
    if not shell("pm", "path", APP).startswith(b"package:"):
        raise SystemExit("Install the debug APK first.")
    shell("run-as", APP, "id")

    OUTPUT.mkdir(parents=True, exist_ok=True)
    folder = Path(tempfile.mkdtemp(dir=OUTPUT))
    dump = shell("mktemp", "/data/local/tmp/rosary-XXXXXXXX").decode("ascii")
    if not re.fullmatch(r"/data/local/tmp/rosary-[A-Za-z0-9]+", dump):
        raise SystemExit("Could not reserve a temporary UI dump.")

    def screen(*patterns):
        # Match every requested control in a single frame. Never log the UI hierarchy.
        for _ in range(5):
            time.sleep(0.5)
            if b"dumped to" not in shell("uiautomator", "dump", dump):
                continue
            nodes = {}
            for node in ET.fromstring(shell("cat", dump)).iter("node"):
                if node.get("package") != APP or node.get("enabled") != "true":
                    continue
                for label in (node.get("text"), node.get("content-desc")):
                    if label:
                        nodes[label] = node.get("bounds", "")
            matches = [next((label for label in nodes if re.fullmatch(p, label, re.I | re.S)), None)
                       for p in patterns]
            if all(matches):
                return [(label, nodes[label]) for label in matches]
        raise SystemExit("Expected controls missing: " + ", ".join(patterns))

    def tap(pattern, *also):
        label, bounds = screen(pattern, *also)[0]
        left, top, right, bottom = map(int, re.findall(r"-?\d+", bounds))
        if not (0 <= left < right and 0 <= top < bottom):
            raise SystemExit("Control is outside the visible window.")
        shell("input", "tap", str((left + right) // 2), str((top + bottom) // 2))
        return label

    def launch():
        shell("am", "force-stop", APP)
        shell("am", "start", "-W", "-n", APP + "/app.prayerbook.MainActivity")

    def paused(name):
        screen("Pray along", "Your response", BEAD, "Play")
        image = run("exec-out", "screencap", "-p")
        if not image.startswith(b"\x89PNG\r\n\x1a\n"):
            raise SystemExit("Expected a PNG screenshot.")
        (folder / (name + ".png")).write_bytes(image)

    try:
        launch()
        if tap("Resume Rosary|Pray Rosary") == "Pray Rosary":
            tap("Both voices")
            tap("I’ll respond")
            tap("Apply")
            tap("Begin the Rosary")
            tap("Go to a bead")
            tap("First mystery")
            time.sleep(1)  # Let the expanding section settle before tapping a bead.
            tap(r"First mystery, .*Bead 5")
        paused("before")
        tap("Play")
        tap("Prayer settings", "Pause", BEAD)
        screen("Apply", "Narration speed")
        shell("input", "keyevent", "BACK")
        paused("after-settings")
        launch()
        tap("Resume Rosary")
        paused("after-restart")
    finally:
        shell("rm", dump)
    print("Passed guide pause and restart. Captures in", folder.relative_to(OUTPUT.parents[1]))


if __name__ == "__main__":
    try:
        main()
    except (OSError, ValueError, ET.ParseError, subprocess.SubprocessError):
        raise SystemExit("Smoke check failed. Check adb and the unlocked English test fixture.") from None
