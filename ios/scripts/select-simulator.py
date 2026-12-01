#!/usr/bin/env python3
"""Select an installed iPhone simulator without inventing a model or OS version."""

import json
import subprocess


def select_device(inventory, maximum_major=None):
    candidates = []
    for runtime, devices in inventory.get("devices", {}).items():
        if ".iOS-" not in runtime:
            continue
        version = tuple(int(part) for part in runtime.split(".iOS-", 1)[1].split("-"))
        if version[0] < 17 or maximum_major is not None and version[0] > maximum_major:
            continue
        for device in devices:
            if device.get("isAvailable") and device.get("name", "").startswith("iPhone"):
                candidates.append((version, device["name"], device["udid"]))
    if not candidates:
        raise RuntimeError("No available iPhone simulator. Install an iOS runtime in Xcode first.")
    return max(candidates)[2]


if __name__ == "__main__":
    result = subprocess.run(
        ["xcrun", "simctl", "list", "devices", "available", "--json"],
        check=True, capture_output=True, text=True,
    )
    sdk = subprocess.run(
        ["xcrun", "--sdk", "iphonesimulator", "--show-sdk-version"],
        check=True, capture_output=True, text=True,
    )
    print(select_device(json.loads(result.stdout), int(sdk.stdout.strip().split(".")[0])))
