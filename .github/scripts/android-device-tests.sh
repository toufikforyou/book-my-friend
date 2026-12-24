#!/usr/bin/env bash
set -euo pipefail

package=com.toufikhasan.bmf
results=device-results
mkdir -p "$results"

adb shell wm dismiss-keyguard || true
adb shell am broadcast -a android.intent.action.CLOSE_SYSTEM_DIALOGS || true

tests=passed
./gradlew :androidApp:connectedDebugAndroidTest -Pandroid.injected.androidTest.leaveApksInstalledAfterRun=true || tests=failed
python3 .github/scripts/print-test-failures.py androidApp/build/outputs/androidTest-results
adb pull "/sdcard/Android/data/$package/files/screenshots" "$results" || true
adb uninstall "$package" || true

tools=$(ls -d "$ANDROID_HOME"/build-tools/* | sort -V | tail -1)
"$tools/zipalign" -f -p 4 androidApp/build/outputs/apk/release/androidApp-release-unsigned.apk "$results/aligned.apk"
"$tools/apksigner" sign --ks "$HOME/.android/debug.keystore" --ks-pass pass:android \
  --out "$results/release.apk" "$results/aligned.apk"
adb install -r "$results/release.apk"
adb shell am start -W -n "$package/.MainActivity"
sleep 5
adb exec-out screencap -p > "$results/release.png"
adb shell pidof "$package"

test "$tests" = passed
