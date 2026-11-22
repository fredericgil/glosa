#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Release checklist RC-09: every public document matches the fingerprint of its latest review.
# Public documents: tracked Markdown files, store texts and store images (fastlane). Not source code
# or standard licence texts. In CLAUDE.md only the project section counts (up to the line that starts
# "The rest of this file is the unmodified SDD template"); in docs/fixtures/perf_40k.md only the
# header lines its review row names. Fingerprint: the first 12 hex characters of the SHA-256.
# The review log, docs/verification/document_reviews.md, is a private file kept on the maintainer's PC.
set -euo pipefail
cd "$(dirname "$0")/.."
python3 -I - <<'PY'
import hashlib, pathlib, re, subprocess, sys

LOG = pathlib.Path("docs/verification/document_reviews.md")
FASTLANE = "fastlane/metadata/android/"
SECTION_END = "The rest of this file is the unmodified SDD template"
if not LOG.exists():
    print(f"FAIL review log not found: {LOG} (a private file on the maintainer's PC)")
    sys.exit(2)

def fp(data):
    return hashlib.sha256(data).hexdigest()[:12]

def first_lines(path, n):
    return b"".join(path.read_bytes().splitlines(keepends=True)[:n])

def section(path):
    lines = path.read_bytes().splitlines(keepends=True)
    for i, line in enumerate(lines):
        if line.decode("utf-8").startswith(SECTION_END):
            return b"".join(lines[: i + 1])
    raise SystemExit(f"FAIL {path}: project section end not found")

latest = {}   # path -> (fingerprint, header line count or None)
for row in LOG.read_text(encoding="utf-8").splitlines():
    if not re.match(r"\| \d{4}-\d{2}-\d{2} \|", row):
        continue
    cells = [c.strip() for c in row.split("|")[1:]]
    file_cell, fp_cell = cells[1], cells[2]
    pairs = re.findall(r"`([^`]+\.[a-z0-9]+)` `([0-9a-f]{12})`", fp_cell)
    if pairs:
        for rel, value in pairs:
            latest[FASTLANE + rel] = (value, None)
        continue
    value = re.fullmatch(r"`([0-9a-f]{12})`", fp_cell)
    path = re.match(r"`([^`]+)`", file_cell)
    if not value or not path:
        print(f"FAIL row not understood: {row[:100]}")
        sys.exit(1)
    header = re.search(r"header: lines 1 to (\d+)", file_cell)
    latest[path.group(1)] = (value.group(1), int(header.group(1)) if header else None)

tracked = subprocess.run(["git", "ls-files", "-z"], capture_output=True, check=True).stdout.decode().split("\0")
public = sorted(p for p in tracked if p.endswith(".md")
                or (p.startswith(FASTLANE) and p.endswith((".txt", ".png"))))

failures = 0
for name in public:
    path = pathlib.Path(name)
    if name not in latest:
        print(f"FAIL {name}: no review row")
        failures += 1
        continue
    reviewed, header = latest[name]
    if name == "CLAUDE.md":
        data = section(path)
    elif header:
        data = first_lines(path, header)
    else:
        data = path.read_bytes()
    now = fp(data)
    if now != reviewed:
        print(f"FAIL {name}: {now} now, {reviewed} reviewed")
        failures += 1
    else:
        print(f"PASS {name} {now}")
print(f"{len(public)} public documents, {failures} not matching their latest review")
sys.exit(1 if failures else 0)
PY
