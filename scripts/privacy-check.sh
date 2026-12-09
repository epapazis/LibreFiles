#!/usr/bin/env bash
# Fails when a build requests network permissions or pulls in advertising, analytics or telemetry libraries.
#
#   scripts/privacy-check.sh <permissions.txt> <dependencies.txt>
#
# permissions.txt  output of: aapt2 dump permissions <apk>
# dependencies.txt output of: ./gradlew :app:dependencies --configuration releaseRuntimeClasspath
#
# Phase 1 policy is "no network permission at all". When the optional network module is added, change
# FORBIDDEN_PERMISSIONS in a reviewed commit rather than bypassing this script.
set -euo pipefail

if [ "$#" -ne 2 ]; then
    echo "usage: $0 <permissions.txt> <dependencies.txt>" >&2
    exit 2
fi
permissions_file="$1"
dependencies_file="$2"
for f in "$permissions_file" "$dependencies_file"; do
    if [ ! -s "$f" ]; then
        echo "privacy-check: '$f' is missing or empty, so nothing was verified" >&2
        exit 2
    fi
done

FORBIDDEN_PERMISSIONS='android\.permission\.(INTERNET|ACCESS_NETWORK_STATE|ACCESS_WIFI_STATE|CHANGE_NETWORK_STATE|CHANGE_WIFI_STATE)|permission\.AD_ID|ACCESS_ADSERVICES'
FORBIDDEN_LIBRARIES='firebase|crashlytics|play-services-(ads|analytics|measurement|appset)|facebook|appsflyer|adjust\.sdk|com\.adjust|mixpanel|amplitude|sentry|bugsnag|flurry|appcenter|datadog|onesignal|applovin|ironsource|unity3d\.ads|admob|segment\.analytics|posthog|matomo'

status=0

echo "== Permissions requested by the APK"
grep -E "uses-permission|permission:" "$permissions_file" || echo "(none)"
if grep -Eq "$FORBIDDEN_PERMISSIONS" "$permissions_file"; then
    echo "FAIL: the APK requests a network or advertising permission:" >&2
    grep -E "$FORBIDDEN_PERMISSIONS" "$permissions_file" >&2
    status=1
else
    echo "OK: no network or advertising permission."
fi

echo
echo "== Dependency scan"
if grep -Eiq "$FORBIDDEN_LIBRARIES" "$dependencies_file"; then
    echo "FAIL: the dependency tree contains an advertising, analytics or telemetry library:" >&2
    grep -Ei "$FORBIDDEN_LIBRARIES" "$dependencies_file" | sort -u >&2
    status=1
else
    echo "OK: no known advertising, analytics or telemetry library ($(grep -c -- '---' "$dependencies_file") dependency lines scanned)."
fi

exit "$status"
