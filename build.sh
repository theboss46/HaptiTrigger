#!/bin/bash
set -eu
cd "$(dirname "$0")"
export PATH="$JAVA_HOME/bin:$BUILD_TOOLS:$PATH"
mkdir -p out/classes out/dex
rm -f out/classes/uk/padlab/sense/*.class
unzip -p hid.aar classes.jar > out/hid.jar
aapt2 compile --dir res -o out/resources.zip
aapt2 link -I "$ANDROID_JAR" --manifest AndroidManifest.xml --version-code 6 --version-name 3.2.1 -A assets -o out/base.apk out/resources.zip
javac --release 8 -cp "$ANDROID_JAR:out/hid.jar" -d out/classes Main.java Report.java Art.java Shell.java
d8 --lib "$ANDROID_JAR" --min-api 31 --output out/dex out/classes/uk/padlab/sense/*.class out/hid.jar
zip -qj out/base.apk out/dex/classes.dex HiddenApiBypass-LICENSE.txt
zipalign -f 4 out/base.apk out/aligned.apk
if [ ! -f out/test.jks ]; then keytool -genkeypair -alias local -keystore out/test.jks -storepass android -keypass android -keyalg RSA -keysize 3072 -validity 9000 -dname CN=HaptiTrigger-local-test; fi
apksigner sign --ks out/test.jks --ks-pass pass:android --out out/HaptiTrigger-3.2.1-test.apk out/aligned.apk
apksigner verify --verbose out/HaptiTrigger-3.2.1-test.apk
