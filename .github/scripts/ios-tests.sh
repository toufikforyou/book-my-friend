#!/usr/bin/env bash
set -euo pipefail

simulator=$(xcrun simctl list devices available --json | python3 -c '
import json, sys

phones = [
    (tuple(int(part) for part in runtime.split(".iOS-")[1].split("-")), device["udid"])
    for runtime, devices in json.load(sys.stdin)["devices"].items()
    if ".iOS-" in runtime
    for device in devices
    if device["name"].startswith("iPhone")
]
print(max(phones)[1])
')

xcrun simctl boot "$simulator" 2>/dev/null || true
xcrun simctl bootstatus "$simulator" -b
rm -rf build/ios-tests.xcresult
xcodebuild test \
  -project iosApp/BooksMyFriend.xcodeproj \
  -scheme BooksMyFriend \
  -destination "id=$simulator" \
  -derivedDataPath build/ios \
  -parallel-testing-enabled NO \
  -resultBundlePath build/ios-tests.xcresult \
  CODE_SIGNING_ALLOWED=NO
