# Wi-Fi ADB

A tiny Android app that turns on wireless debugging with one tap.

- **Launcher icon "Wi-Fi ADB"**: tap it and wireless debugging turns on. No screen opens.
- **Home screen widget "Wireless debugging"** (1×1): a green icon when it is on, a grey crossed-out icon when it is off. Tap to switch.
- **Quick Settings tile "Wireless debugging"**: same switch from the pull-down shade.

To turn it off you can also tap Android's own "Wireless debugging connected" notification.

## Setup (once)

Android only lets apps change this setting with a permission granted over adb:

```bash
./build.sh
adb install -r build/wifi-adb.apk
adb shell pm grant local.adbswitch android.permission.WRITE_SECURE_SETTINGS
```

The grant survives reinstalls with `adb install -r`. A fresh install needs it again.

Wireless debugging only turns on while the phone is on a Wi-Fi network it already trusts for debugging. Android 11 or newer.

## Build

No Gradle: `build.sh` uses aapt2, javac (Android Studio's JBR) and d8 from the Android SDK, and signs with a local `signing.keystore` it creates on first run (gitignored).
