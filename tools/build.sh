#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_JAR:?Set ANDROID_JAR to Android 36 android.jar}"
: "${XPOSED_JAR:?Set XPOSED_JAR to the Xposed API 82 jar}"
A=app/src/main
D=$(mktemp -d)
trap 'rm -rf -- "$D"' EXIT
mkdir -p "$D/classes" build
aapt2 compile --dir "$A/res" -o "$D/res.zip"
aapt2 link -I "$ANDROID_JAR" --manifest "$A/AndroidManifest.xml" -A "$A/assets" -o "$D/base.apk" "$D/res.zip"
javac -proc:none --release 11 -cp "$ANDROID_JAR:$XPOSED_JAR" -d "$D/classes" $(find "$A/java" -name '*.java')
jar cf "$D/code.jar" -C "$D/classes" .
if [[ -n "${R8_JAR:-}" ]]; then
  dex=(java -cp "$R8_JAR" com.android.tools.r8.D8)
else
  dex=(d8)
fi
"${dex[@]}" --lib "$ANDROID_JAR" --classpath "$XPOSED_JAR" --min-api 34 --output "$D" "$D/code.jar"
jar uf "$D/base.apk" -C "$D" classes.dex
cp "$D/base.apk" build/unsigned.apk
