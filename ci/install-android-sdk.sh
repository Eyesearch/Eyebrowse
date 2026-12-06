#!/usr/bin/env bash
# Single source of truth for CI and Gradle: android-components/.config.yml.
set -euo pipefail
cd "$(dirname "$0")/.."
config=android-components/.config.yml
value() {
  awk -v key="$1" '$1 == key ":" {gsub(/"/, "", $2); print $2; exit}' "$config"
}
major="$(value compileSdkVersion)"
minor="$(value compileSdkMinorVersion)"
tools="$(value buildToolsVersion)"
[[ "$major" =~ ^[0-9]+$ && "$minor" =~ ^[0-9]+$ && "$tools" =~ ^[0-9]+\.[0-9]+\.[0-9]+$ ]] || {
  echo "::error::Invalid shared Android SDK configuration"; exit 1;
}
platform="android-$major.$minor"
echo "Installing compile SDK $platform, build tools $tools"
sdkmanager --install "platforms;$platform" "build-tools;$tools"
test -s "$ANDROID_HOME/platforms/$platform/android.jar"
test -x "$ANDROID_HOME/build-tools/$tools/apksigner"
