#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Release checklist RC-06: store texts and images in fastlane/metadata/android, for every language.
# Texts: title <= 50 characters, short description <= 80 without a final full stop, full description
# <= 4000, changelogs/<versionCode>.txt <= 500 (versionCode read from app/build.gradle.kts).
# Images: at least 5 PNG phone screenshots per language; images/icon.png in en-US, PNG, 512 x 512.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I - <<'PY'
import pathlib, re, struct, sys

root = pathlib.Path("fastlane/metadata/android")
code = re.search(r"versionCode\s*=\s*(\d+)", pathlib.Path("app/build.gradle.kts").read_text()).group(1)
failures = []

def text(path):
    return path.read_text(encoding="utf-8").rstrip("\n")

def png_size(path):
    data = path.read_bytes()[:24]
    if data[:8] != b"\x89PNG\r\n\x1a\n":
        return None
    return struct.unpack(">II", data[16:24])

def check(ok, message):
    print(("PASS " if ok else "FAIL ") + message)
    if not ok:
        failures.append(message)

for lang in sorted(p for p in root.iterdir() if p.is_dir()):
    limits = {"title.txt": 50, "short_description.txt": 80, "full_description.txt": 4000, f"changelogs/{code}.txt": 500}
    for name, limit in limits.items():
        f = lang / name
        if not f.exists():
            check(False, f"{lang.name}/{name}: missing")
            continue
        n = len(text(f))
        check(0 < n <= limit, f"{lang.name}/{name}: {n} of {limit} characters")
    short = lang / "short_description.txt"
    if short.exists():
        check(not text(short).endswith("."), f"{lang.name}/short_description.txt: no final full stop")
    shots = sorted((lang / "images" / "phoneScreenshots").glob("*"))
    sizes = [png_size(s) for s in shots]
    check(len(shots) >= 5 and all(sizes), f"{lang.name}: {len(shots)} phone screenshots, all PNG: {all(sizes) if shots else False}")

icon = root / "en-US" / "images" / "icon.png"
check(icon.exists() and png_size(icon) == (512, 512), f"en-US/images/icon.png: PNG 512 x 512 ({png_size(icon) if icon.exists() else 'missing'})")
sys.exit(1 if failures else 0)
PY
