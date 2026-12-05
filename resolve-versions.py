#!/usr/bin/env python3
"""
Hands-off version resolution for CI. Source of truth = Fabric's OFFICIAL example mod for this Minecraft version
(github.com/FabricMC/fabric-example-mod, the branch for minecraft_version), because the Fabric maintainers keep
Loom, Gradle, Yarn, Loader and Fabric API mutually compatible there. Every value is then verified to exist in the
official metadata (scripts/verify-deps.py). Nothing is guessed and nothing is dynamic.

Order:  1) take the official template's set  -> verify  -> write into gradle.properties (CI workspace only)
        2) if the template is unreachable    -> verify the pins already in gradle.properties
        3) otherwise fail with a precise message.
Changes are made in the CI workspace only; the resolved files are uploaded as the artifact 'resolved-build-config'.
"""
import json, os, re, subprocess, sys, urllib.request, urllib.error, xml.etree.ElementTree as ET

REPO = "FabricMC/fabric-example-mod"

def get(url, token=None):
    h = {"User-Agent": "kai-resolve/1"}
    if token and "api.github.com" in url: h["Authorization"] = "Bearer " + token
    with urllib.request.urlopen(urllib.request.Request(url, headers=h), timeout=30) as r:
        return r.read().decode("utf-8")

def props(text):
    out = {}
    for line in text.splitlines():
        line = line.strip()
        if line and not line.startswith("#") and "=" in line:
            k, v = line.split("=", 1); out[k.strip()] = v.strip()
    return out

def vkey(v): return [int(x) if x.isdigit() else 0 for x in re.split(r"[.+\-]", v)]

def parse_template(props_text, build_text, wrapper_text, loom_releases):
    """Pure function (unit-tested). Returns dict of resolved values or raises ValueError with a clear reason."""
    p = props(props_text)
    for need in ("minecraft_version", "loader_version"):
        if need not in p: raise ValueError(f"template gradle.properties has no {need}")
    if "yarn_mappings" not in p:
        raise ValueError("template uses official (Mojang) mappings, not Yarn; this project's sources are written against Yarn")
    fabric = p.get("fabric_version") or p.get("fabric_api_version")
    if not fabric: raise ValueError("template gradle.properties has no fabric_version")
    m = re.search(r"""id\s+['"]([^'"]*loom[^'"]*)['"]\s+version\s+['"]([^'"]+)['"]""", build_text)
    if not m: raise ValueError("could not find the Loom plugin line in the template build.gradle")
    plugin_id, loom = m.group(1), m.group(2)
    ref = re.fullmatch(r"\$\{(?:project\.)?(\w+)\}", loom)
    if ref:
        if ref.group(1) not in p: raise ValueError(f"Loom version refers to {ref.group(1)} which is not in gradle.properties")
        loom = p[ref.group(1)]
    if loom.endswith("-SNAPSHOT"):                      # a snapshot is a moving target: pin the newest release of that line instead
        line = loom[:-len("-SNAPSHOT")]
        cands = [v for v in loom_releases if v == line or re.fullmatch(re.escape(line) + r"\.\d+", v)]
        if not cands: raise ValueError(f"template Loom {loom} has no matching release on maven.fabricmc.net")
        loom = max(cands, key=vkey)
    g = re.search(r"gradle-(\d+(?:\.\d+)*)-(?:bin|all)\.zip", wrapper_text)
    if not g: raise ValueError("could not read the Gradle version from the template wrapper properties")
    return {"minecraft_version": p["minecraft_version"], "yarn_mappings": p["yarn_mappings"], "loader_version": p["loader_version"],
            "fabric_version": fabric, "loom_version": loom, "gradle_version": g.group(1), "_plugin_id": plugin_id}

def set_props(path, values):
    lines = open(path, encoding="utf-8").read().splitlines(); seen = set()
    for i, line in enumerate(lines):
        k = line.split("=", 1)[0].strip()
        if "=" in line and not line.lstrip().startswith("#") and k in values:
            lines[i] = f"{k}={values[k]}"; seen.add(k)
    for k in values:
        if k not in seen: lines.append(f"{k}={values[k]}")
    open(path, "w", encoding="utf-8").write("\n".join(lines) + "\n")

def summary(md):
    print(md)
    f = os.environ.get("GITHUB_STEP_SUMMARY")
    if f: open(f, "a", encoding="utf-8").write(md + "\n")

def verify():
    return subprocess.call([sys.executable, "scripts/verify-deps.py"])

def main():
    token = os.environ.get("GITHUB_TOKEN")
    mc = props(open("gradle.properties", encoding="utf-8").read())["minecraft_version"]
    try:
        loom_releases = [v.text for v in ET.fromstring(get("https://maven.fabricmc.net/net/fabricmc/fabric-loom/maven-metadata.xml")).iter("version")]
        branch = None
        try: get(f"https://raw.githubusercontent.com/{REPO}/{mc}/gradle.properties"); branch = mc
        except urllib.error.HTTPError:
            names = [b["name"] for b in json.loads(get(f"https://api.github.com/repos/{REPO}/branches?per_page=100", token))]
            branch = next((n for n in names if n == mc), None) or next((n for n in sorted(names) if n.startswith(mc)), None)
        if not branch: raise ValueError(f"no branch for Minecraft {mc} in {REPO}")
        raw = lambda path: get(f"https://raw.githubusercontent.com/{REPO}/{branch}/{path}")
        r = parse_template(raw("gradle.properties"), raw("build.gradle"), raw("gradle/wrapper/gradle-wrapper.properties"), loom_releases)
        if r["minecraft_version"] != mc: raise ValueError(f"template targets Minecraft {r['minecraft_version']}, not {mc}")
        plugin = r.pop("_plugin_id")
        backup = open("gradle.properties", encoding="utf-8").read()
        set_props("gradle.properties", r)
        w = open("gradle/wrapper/gradle-wrapper.properties", encoding="utf-8").read()
        w = re.sub(r"gradle-[\d.]+-bin\.zip", f"gradle-{r['gradle_version']}-bin.zip", w)
        open("gradle/wrapper/gradle-wrapper.properties", "w", encoding="utf-8").write(w)
        b = open("build.gradle", encoding="utf-8").read()
        b2 = re.sub(r"id\s+'[^']*loom[^']*'\s+version", f"id '{plugin}' version", b, count=1)
        if b2 != b: open("build.gradle", "w", encoding="utf-8").write(b2)
        if verify() == 0:
            summary(f"### Versions resolved from the official FabricMC example mod (branch `{branch}`)\n" + "\n".join(f"- `{k}` = `{v}`" for k, v in r.items()) + f"\n- Loom plugin id: `{plugin}`\n")
            return 0
        open("gradle.properties", "w", encoding="utf-8").write(backup)   # template set did not verify: restore pins
        print("Template versions failed verification; falling back to the pinned versions.")
    except Exception as e:
        print(f"Official template unavailable or unusable ({type(e).__name__}: {e}); falling back to the pinned versions.")
    if verify() == 0:
        summary("### Using the versions pinned in gradle.properties (verified against official metadata)")
        return 0
    summary("### Version resolution FAILED\nNeither the official FabricMC template nor the pins in gradle.properties could be verified. See the log above.")
    return 1

if __name__ == "__main__": sys.exit(main())
