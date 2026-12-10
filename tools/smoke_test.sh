#!/usr/bin/env bash
# Checks that a built Backtalk APK starts and stays running as an accessibility service, on the
# emulator or device that adb is connected to. Unit tests and lint don't run the APK, so they
# can't catch a build that crashes on startup, such as one where R8 removed code that is only
# reached by reflection. CI runs this before it publishes a development build.
#
# Usage: tools/smoke_test.sh path/to/backtalk.apk [app ID]
set -euo pipefail

apk=${1:?Usage: tools/smoke_test.sh path/to/backtalk.apk [app ID]}
package=${2:-fyi.quin.backtalk}
service="$package/com.google.android.marvin.talkback.TalkBackService"
# How long Backtalk has to stay up, in seconds. The startup update check and the first speech
# both happen within it.
watch_seconds=45

fail() {
  echo "FAILED: $1" >&2
  echo "--- crash log ---" >&2
  adb logcat -b crash -d >&2 || true
  echo "--- accessibility services ---" >&2
  adb shell dumpsys accessibility | grep -E 'services:' >&2 || true
  exit 1
}

pid() {
  adb shell pidof "$package" | tr -d '\r' || true
}

adb wait-for-device
adb install -r -g "$apk"
adb logcat -b crash -c
adb shell settings put secure enabled_accessibility_services "$service"
adb shell settings put secure accessibility_enabled 1

# Wait for Android to start the service's process.
first_pid=
for _ in $(seq 30); do
  first_pid=$(pid)
  [ -n "$first_pid" ] && break
  sleep 2
done
[ -n "$first_pid" ] || fail "Backtalk didn't start."

sleep "$watch_seconds"

if adb logcat -b crash -d | grep -q "$package"; then
  fail "Backtalk crashed."
fi
last_pid=$(pid)
[ -n "$last_pid" ] || fail "Backtalk stopped running."
[ "$last_pid" = "$first_pid" ] || fail "Backtalk restarted (process $first_pid became $last_pid)."
# Android takes a service that keeps crashing out of the enabled services.
enabled=$(adb shell settings get secure enabled_accessibility_services | tr -d '\r')
case "$enabled" in
  *"$service"*) ;;
  *) fail "Android turned the Backtalk service off." ;;
esac
adb shell dumpsys accessibility | grep -E 'Bound services:\{.*Service\[' > /dev/null \
  || fail "Android didn't bind the Backtalk service."

echo "Backtalk started and stayed running for $watch_seconds seconds."
