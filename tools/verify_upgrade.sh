#!/usr/bin/env bash
# Validate a proposed in-place APK upgrade before distribution.
set -euo pipefail
if [[ $# != 2 ]]; then
    echo "Usage: $0 OLD_INSTALLED_VERSION.apk NEW_VERSION.apk" >&2
    exit 2
fi
if [[ -n "${ANDROID_HOME:-}" && -x "$ANDROID_HOME/build-tools/35.0.0/aapt" ]]; then
    PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
fi
for tool in apksigner aapt; do command -v "$tool" >/dev/null || { echo "Missing Android SDK tool: $tool" >&2; exit 2; }; done
badging() { aapt dump badging "$1" | sed -n '1p'; }
package_id() { badging "$1" | sed -n "s/^package: name='\([^']*\)'.*/\1/p"; }
version_code() { badging "$1" | sed -n "s/.*versionCode='\([0-9]*\)'.*/\1/p"; }
cert_sha() { apksigner verify --print-certs "$1" | sed -n 's/^Signer #[0-9]* certificate SHA-256 digest: //p' | sort; }
old_pkg=$(package_id "$1"); new_pkg=$(package_id "$2")
old_ver=$(version_code "$1"); new_ver=$(version_code "$2")
old_cert=$(cert_sha "$1"); new_cert=$(cert_sha "$2")
[[ -n "$old_pkg" && -n "$new_pkg" && -n "$old_cert" && -n "$new_cert" && -n "$old_ver" && -n "$new_ver" ]] ||
    { echo "Invalid APK metadata or signature." >&2; exit 1; }
[[ "$old_pkg" == "$new_pkg" ]] || { echo "Cannot update: different application IDs ($old_pkg vs $new_pkg)." >&2; exit 1; }
[[ "$old_cert" == "$new_cert" ]] || { echo "Cannot update: signing certificates differ." >&2; exit 1; }
((new_ver > old_ver)) || { echo "Cannot update: new version code must increase." >&2; exit 1; }
echo "Verified update identity: $new_pkg, version code $old_ver -> $new_ver, matching signing certificate."
