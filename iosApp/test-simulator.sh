#!/bin/sh
set -eu
cd "$(dirname "$0")/.."

# A device name can appear in several runtimes. Prefer the newest installed iOS.
device=${IOS_SIMULATOR_UDID:-}
if [ -z "$device" ]; then
    device=$(xcrun simctl list devices available --json | python3 -c '
import json, sys
phones = []
for runtime, devices in json.load(sys.stdin)["devices"].items():
    if ".iOS-" not in runtime:
        continue
    version = tuple(map(int, runtime.split(".iOS-")[-1].split("-")))
    if version < (17,):
        continue
    for device in devices:
        if device["name"].startswith("iPhone"):
            phones.append((version, device["state"] == "Booted", device["udid"]))
if not phones:
    sys.exit("No available iPhone with iOS 17 or newer. Check Xcode > Settings > Components.")
print(max(phones)[2])
')
fi

xcrun simctl bootstatus "$device" -b
exec xcodebuild -project iosApp/iosApp.xcodeproj -scheme iosApp \
    -destination "platform=iOS Simulator,id=$device" -destination-timeout 300 \
    -parallel-testing-enabled NO "$@" test
