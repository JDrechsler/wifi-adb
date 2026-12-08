#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"

SDK="$HOME/Library/Android/sdk"
TOOLS="$SDK/build-tools/35.0.0"
ANDROID_JAR="$SDK/platforms/android-34/android.jar"
JDK="/Applications/Android Studio.app/Contents/jbr/Contents/Home/bin"

rm -rf build
mkdir -p build/classes build/dex build/gen

"$TOOLS/aapt2" compile --dir res -o build/res.zip
"$TOOLS/aapt2" link -o build/unsigned.apk -I "$ANDROID_JAR" --manifest AndroidManifest.xml \
  --min-sdk-version 30 --target-sdk-version 34 --java build/gen build/res.zip
"$JDK/javac" --release 11 -classpath "$ANDROID_JAR" -d build/classes $(find src build/gen -name '*.java')
"$TOOLS/d8" --lib "$ANDROID_JAR" --min-api 30 --output build/dex $(find build/classes -name '*.class')
(cd build/dex && zip -q ../unsigned.apk classes.dex)
"$TOOLS/zipalign" -f 4 build/unsigned.apk build/aligned.apk

if [ ! -f signing.keystore ]; then
  "$JDK/keytool" -genkeypair -keystore signing.keystore -storepass android -keypass android -alias adbswitch \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Wi-Fi ADB"
fi
"$TOOLS/apksigner" sign --ks signing.keystore --ks-pass pass:android --out build/wifi-adb.apk build/aligned.apk
echo "built build/wifi-adb.apk"
