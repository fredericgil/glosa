#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# NFR-06: finds string literals with letters passed to Compose text and label parameters.
# UI text must come from string resources (Android Lint does not check Compose literals).
set -euo pipefail
cd "$(dirname "$0")/.."
pattern='(Text|stringResource)?\(\s*"[^"]*[[:alpha:]][^"]*"|(text|label|title|contentDescription|placeholder)\s*=\s*"[^"]*[[:alpha:]]'
hits=$(grep -rnE "$pattern" app/src/main/kotlin --include=*.kt \
    | grep -E '\bText\(\s*"|(text|label|title|contentDescription|placeholder)\s*=\s*"' \
    | grep -v '// ui-literal-ok' || true)
if [ -n "$hits" ]; then
    echo "FAIL: UI string literals (move them to res/values*/strings.xml):" >&2
    echo "$hits" >&2
    exit 1
fi
echo "OK: no UI string literals in app/src/main/kotlin."
