#!/usr/bin/env bash
# SPDX-License-Identifier: GPL-3.0-or-later
# Release checklist RC-01: signs the unsigned release APK with the release key.
# Run by the PO in their own terminal. apksigner asks for the passwords; nothing stores them.
# apksigner from build-tools 34: later versions change the APK's alignment and break
# F-Droid's signature copying (docs/research/release_2026-11-19.md, Q2).
# Usage: scripts/sign_release.sh <keystore.p12 outside the repository> [unsigned.apk]
set -euo pipefail
cd "$(dirname "$0")/.."
keystore="${1:?usage: scripts/sign_release.sh <keystore.p12> [unsigned.apk]}"
in="${2:-app/build/outputs/apk/release/app-release-unsigned.apk}"
out="${in%-unsigned.apk}.apk"
sdk="${ANDROID_HOME:-${ANDROID_SDK_ROOT:-$HOME/Android/Sdk}}"
apksigner="$sdk/build-tools/34.0.0/apksigner"

[ -x "$apksigner" ] || { echo "FAIL: apksigner 34.0.0 not found at $apksigner" >&2; exit 1; }
[ -f "$keystore" ] || { echo "FAIL: no keystore at $keystore" >&2; exit 1; }
case "$(realpath "$keystore")/" in
    "$(realpath .)"/*) echo "FAIL: the keystore must be outside the repository folder" >&2; exit 1 ;;
esac
[ -f "$in" ] || { echo "FAIL: no unsigned APK at $in" >&2; exit 1; }

"$apksigner" sign --ks "$keystore" --ks-key-alias glosa --in "$in" --out "$out"
"$apksigner" verify -v --print-certs "$out" | grep -E "Verified using|Signer #1 certificate SHA-256|Signer #1 key (algorithm|size)"
sha256sum "$out"
