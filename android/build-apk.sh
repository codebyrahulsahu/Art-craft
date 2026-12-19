#!/usr/bin/env sh
set -eu
cd "$(dirname "$0")"
cp ../index.html app/src/main/assets/index.html
cp ../manifest.webmanifest ../icon.svg app/src/main/assets/
./gradlew --no-daemon assembleDebug
printf '\nDebug APK ready: %s\n' "$PWD/app/build/outputs/apk/debug/app-debug.apk"
