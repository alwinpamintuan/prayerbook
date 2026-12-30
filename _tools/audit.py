"""Query OSV with resolved public Maven names and versions. Use --list to preview locally."""
import argparse
import json
import os
from pathlib import Path
import re
import subprocess
import sys
from urllib.request import Request, urlopen

ROOT = Path(__file__).resolve().parents[1]
# Reject unfamiliar namespaces before sending any data. Review additions against public repositories.
PUBLIC_GROUPS = """
androidx com.android com.google com.googlecode.juniversalchardet com.intellij com.squareup
com.sun.istack com.sun.xml.fastinfoset commons-codec commons-io commons-logging
jakarta.activation jakarta.xml.bind javax.inject junit net.java.dev.jna net.sf.jopt-simple net.sf.kxml
org.apache.commons org.apache.groovy org.apache.httpcomponents org.bitbucket.b_c org.bouncycastle
org.checkerframework org.glassfish.jaxb org.hamcrest org.jdom org.jetbrains org.jspecify org.junit
org.jvnet.staxex org.opentest4j org.ow2.asm org.slf4j org.sonatype.oss org.tensorflow org.xerial
""".split()


def coordinates(offline: bool) -> list[str]:
    wrapper = ROOT / ("gradlew.bat" if os.name == "nt" else "gradlew")
    args = [wrapper, "--quiet", "--console=plain", "--no-configuration-cache",
            "--init-script", Path(__file__).with_name("audit.init.gradle.kts"), "prayerbookOsvCoordinates"]
    if offline:
        args.append("--offline")
    output = subprocess.check_output(args, cwd=ROOT, text=True, encoding="utf-8", errors="replace")
    modules = {line[4:] for line in output.splitlines() if line.startswith("OSV\t")}
    if not modules:
        raise ValueError("Gradle returned no Maven coordinates.")
    for module in modules:
        group = module.split(":", 1)[0]
        if not re.fullmatch(r"[\w.-]+:[\w.-]+:[\w.+-]+", module, re.ASCII):
            raise ValueError("Unexpected Maven coordinate. Check Gradle output locally.")
        if not any(group == prefix or group.startswith(prefix + ".") for prefix in PUBLIC_GROUPS):
            raise ValueError(f"Review unrecognized group {group} before querying OSV.")
    return sorted(modules)


def audit(modules: list[str]) -> int:
    matches = 0
    for i in range(0, len(modules), 500):
        batch = modules[i:i + 500]
        queries = []
        for module in batch:
            name, version = module.rsplit(":", 1)
            queries.append({"package": {"ecosystem": "Maven", "name": name}, "version": version})
        request = Request("https://api.osv.dev/v1/querybatch", json.dumps({"queries": queries}).encode(),
                          headers={"Content-Type": "application/json"})
        with urlopen(request, timeout=45) as response:
            results = json.load(response)["results"]
        for module, result in zip(batch, results, strict=True):
            for vuln in result.get("vulns", []):
                print(module, vuln["id"])
                matches += 1
            if result.get("next_page_token"):
                raise ValueError("Incomplete OSV response. Review paginated results before proceeding.")
    print(f"{len(modules)} public Maven versions checked, {matches} advisory matches")
    return int(matches > 0)


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--list", action="store_true", help="Print coordinates without contacting OSV")
    parser.add_argument("--gradle-offline", action="store_true", help="Resolve Gradle dependencies from cache only")
    options = parser.parse_args()
    try:
        resolved = coordinates(options.gradle_offline)
        if options.list:
            print(*resolved, sep="\n")
        else:
            sys.exit(audit(resolved))
    except (OSError, subprocess.CalledProcessError, ValueError, KeyError) as error:
        sys.exit(f"Audit incomplete: {error}")
