#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# NFR-01: compares the permissions an APK declares with config/permissions_allowlist.txt.
# Usage: scripts/check_permissions.sh [path/to/app.apk]   (default: the release APK)
set -euo pipefail
cd "$(dirname "$0")/.."
apk="${1:-app/build/outputs/apk/release/app-release.apk}"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
analyzer="$sdk/cmdline-tools/latest/bin/apkanalyzer"
declared=$("$analyzer" manifest permissions "$apk" | sort -u)
allowed=$(grep -v '^\s*#' config/permissions_allowlist.txt | grep -v '^\s*$' | sort -u)
extra=$(comm -23 <(echo "$declared") <(echo "$allowed"))
if [ -n "$extra" ]; then
    echo "FAIL: permissions not on the allow-list:" >&2
    echo "$extra" >&2
    exit 1
fi
echo "OK: $(echo "$declared" | grep -c .) permission(s), all on the allow-list."
