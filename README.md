<img src="docs/icon.png" width="76" alt="">

# HaptiTrigger

**Bluetooth DualSense Tester for Android 12 and later**

Feel resistance build under your finger, try a two-stage pull or draw your own vibration curve. HaptiTrigger sends adaptive trigger effects directly to a PS5 DualSense over Bluetooth. Watch the live L2 and R2 markers to see exactly where each effect starts.

![HaptiTrigger showing button checks, trigger effects and stick readings](docs/preview.png)

*Screens shown with simulated input.*

## Try it

1. [Download HaptiTrigger 3.2.1](https://github.com/theboss46/HaptiTrigger/raw/refs/heads/main/downloads/HaptiTrigger-3.2.1.zip), extract the ZIP and open the APK.
2. Hold **Create + PS** until the lights flash. Select the controller in Android's Bluetooth settings.
3. Open HaptiTrigger. Choose **Inputs** for a live test, **Effects** for trigger feedback, or **Sticks** for calibration.

| Screen | What to try |
| --- | --- |
| Inputs | Tap the counter to check all 18 inputs. Mute is excluded. Mint means held and blue means detected. The reset arrow clears the checklist and peak readings. |
| Effects | Tap the preset name to browse 21 options. Try one trigger at a time, draw a custom curve or feel both grip motors. Run and Stop stay visible while you scroll. |
| Sticks | Centre the sticks, rotate each around its rim and compare the raw and adjusted readings. Calibration applies to this session in HaptiTrigger only. |

## Updating from PadLab

HaptiTrigger 3.2 is the new name for PadLab. The signed release keeps the same Android application ID and signing certificate. Install it over your existing copy to keep your saved curves and earliest zone setting. See the [release notes](docs/release-3.2.1.md) for details.

## Trigger compatibility

Adaptive trigger effects start at zone 3 or later by default. On controllers that ignore earlier starts, this gives the same adjustment as moving the start slider to zone 3. Choose **Effects → Earliest zone** to change the limit. The input meters still show the full range.

## Compatibility

Use one DualSense at a time. Grant Nearby devices access for Bluetooth effects. Android may reserve system buttons or touchpad clicks. Bluetooth output uses a non-SDK Android interface and may vary by phone. A successful send means Android accepted the command. If an effect persists after pressing Stop, switch the controller off.

HaptiTrigger works locally and requests no internet access. This is an independent project with no affiliation to Sony.

## Reporting a problem

Include your phone model, Android version, controller model, effect name and start zone. Describe what you felt when you squeezed L2 or R2 and what the travel meter showed. Leave out personal details and Bluetooth addresses.

## Build and test

The build script uses JDK 17, Android SDK platform 35, build tools 35.0.0, Bash, zip and unzip on Linux. Set JAVA_HOME and ANDROID_HOME to your local installations.

```bash
export BUILD_TOOLS="$ANDROID_HOME/build-tools/35.0.0"
export ANDROID_JAR="$ANDROID_HOME/platforms/android-35/android.jar"
bash build.sh
```

The build creates a disposable local test key and writes `out/HaptiTrigger-3.2.1-test.apk`. A test build uses a different signing certificate from the distributed app. Keep signing keys out of Git.

To check the Bluetooth reports without a controller, run the following from the repository root with Java and Python 3 on your path.

```bash
javac -d out/check Check.java Report.java
java -ea -cp out/check uk.padlab.sense.Check | python3 check.py
```

## Third-party components

- [AndroidHiddenApiBypass](https://github.com/LSPosed/AndroidHiddenApiBypass) 6.2 is included as `hid.aar` from Maven Central under the [Apache License 2.0](HiddenApiBypass-LICENSE.txt).
- [Manrope](https://github.com/googlefonts/manrope) is included under the [SIL Open Font License 1.1](assets/OFL.txt).
