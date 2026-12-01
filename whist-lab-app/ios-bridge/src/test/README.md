# iOS bridge tests

## Overview

This directory verifies the reference adaptation between the shared engine and its Java-to-native bridge. The tests run on the JVM; they do not qualify an Xcode build, simulator rendering or device distribution.

## Verified contract

- The public state projection keeps the hands of the opponents hidden and only exposes the legal actions of the player.
- Translation between common models and bridge representation shall preserve rules, bids and scores.
- Rejected bids preserve the active state; an invalid checkpoint clears the partial session.
- Human bid advice is compared with the Android advice owner for the same seed and Normal/Hard opponents; recommendations never submit a bid.

The [shared advice fixture](resources/android-ios-parity.json) supplies identical case IDs, settings and expected bids to the JVM component and the native XCTest component. Mounted-input checkpoints are also replayed through the original JVM engine, with independently verified score expectations. The JVM side evaluates the real Android advice owner; a matching fixture alone does not establish display or feature parity.

## Running tests

From directory `whist-lab-app`, run:

```powershell
./gradlew :ios-bridge:test --no-daemon
```

The [native workflow](../../../../.github/workflows/ios.yml) separately exercises the translated reference engine, the bundled interface in a real WebKit Worker and one short iPhone journey. Its native regression retains the Android advice fixture; full feature/display parity and signed distribution remain outside this bridge suite.

[Common test strategy](../../../../docs/testing/README.md)
