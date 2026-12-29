#!/usr/bin/env python3
"""Quick checks that need no game: working links, valid JSON, every mixin listed, the same version everywhere, nothing private or built in the repository."""
import json
import re
import subprocess
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
problems = []
read = lambda p: p.read_text(encoding="utf-8")
files = [ROOT / f for f in subprocess.run(["git", "ls-files", "-co", "--exclude-standard"], cwd=ROOT, capture_output=True, text=True, check=True).stdout.splitlines()]

for doc in files:
    if doc.suffix != ".md":
        continue
    for a, b in re.findall(r'\]\(([^)#\s]+)|(?:src|srcset)="([^"]+)"', read(doc)):
        link = a or b
        if not link.startswith(("http", "mailto:")) and not (doc.parent / link).exists():
            problems.append(f"{doc.relative_to(ROOT)}: {link} does not exist")

for f in files:
    if f.suffix in (".json", ".mcmeta"):
        try:
            json.loads(read(f))
        except ValueError as e:
            problems.append(f"{f.name}: {e}")
    if f.suffix == ".py":
        compile(read(f), str(f), "exec")
    if f.suffix in (".jar", ".zip", ".class"):
        problems.append(f"{f.name}: built files belong in Releases")
    # built from pieces, so that this file does not find itself
    if f.suffix in (".py", ".java", ".json", ".md", ".yml", ".svg") and re.search("[A-Za-z]:[/\\\\]+" + "Users|/ho" + "me/|/Us" + "ers/", read(f)):
        problems.append(f"{f.relative_to(ROOT)}: holds a path from somebody's computer")

mod = json.loads(read(ROOT / "mod/res/fabric.mod.json"))
listed = set(json.loads(read(ROOT / "mod/res/vitrum.mixins.json"))["client"])
there = {p.stem for p in (ROOT / "mod/src/vitrum/mixin").glob("*.java")}
if listed != there:
    problems.append(f"vitrum.mixins.json and the mixin folder differ: {sorted(listed ^ there)}")
for name in ("README.md", "CHANGELOG.md", "mod/build.py", "docs/TROUBLESHOOTING.md"):
    if mod["version"] not in read(ROOT / name):
        problems.append(f"{name}: does not mention version {mod['version']}")

for p in problems:
    print(p)
print("problems:", len(problems))
sys.exit(bool(problems))
