# Whist Lab for iOS

## Overview

The iOS application embeds the shared Java engine through J2ObjC and presents it with SwiftUI. The game runs locally in the application, without a game server. The Android APK remains a separate Android artifact.


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Java["Java engine and<br/>bridge"] -->|translates| ObjC["J2ObjC"]
    ObjC -->|links into| Swift["SwiftUI"]
    JVM["JVM bridge checks"] -->|verifies Java contract| Java
```

<details>
<summary>Legend — ownership and verification boundary</summary>

Native engineering checks exercise the translated engine and the SwiftUI application. JVM bridge checks alone do not establish simulator execution. The release policy remains parked for iOS while this separate simulator path is qualified.

</details>

## Status

The native simulator path builds and exercises the local game. Release activation and full Android parity have separate acceptance criteria.

| Boundary | Scope |
|---|---|
| Rules and decisions | Bids, scoring, opponents and action validation stay in the shared Java engine. |
| Native adapter | Exposes public state and validated human actions, with a device-local checkpoint. |
| Active releases | This engineering path does not activate or change RAG or Android release behavior. |
| Native qualification | Toolchain and simulator values identify the exercised build; they are not a general support matrix. |
| Distribution | Active releases do not include physical-device installation, a signed IPA or an iOS distribution result. |
| Android/Web parity | Complete visual and feature equivalence remains a separate acceptance boundary. |

## Android parity boundary

The current SwiftUI screen is a basic native adapter, not the Android table renderer. Shared rules and a successful local hand do not establish equal menus, profiles, achievements, rankings, AutoGame, animation or card geometry. The [iOS parity register](../docs/feedback/ATF_iOS.md) defines the missing owners and shared test acceptance.

Human bid advice uses the same advanced evaluator as Android, independently of opponent difficulty. The JVM regression compares the actual Android advice owner against the iOS bridge; its native counterpart checks that the deterministic result survives translation. Both consume the same [conformance fixture](../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json).

## Structure

| Path | Role |
|---|---|
| `WhistLab/` | SwiftUI interface, screen model, local checkpoint and Objective-C bridge. |
| `WhistLabTests/` | Translated-engine checks and isolated native checkpoint components. |
| `WhistLabUITests/` | Native bid, play, score, termination, relaunch and next-hand journey. |
| `project.yml` | XcodeGen configuration, iOS identifier and deployment target. |
| `scripts/prepare-shared-core.sh` | Translate Java sources and check J2ObjC artifacts. |
| `scripts/stage-java-sources.py` | Copy shared sources into the iOS build tree and apply a guarded syntax adaptation for the pinned compiler. |
| `scripts/select-simulator.py` | Select an installed iPhone simulator compatible with the selected Xcode, or fail explicitly. |
| `../whist-lab-app/ios-bridge/` | iOS API and JVM tests for the bridge contract. |

## Development and verification

- **Requirements:** macOS on Apple silicon, Xcode with an installed iOS simulator, JDK 21, XcodeGen and
  J2ObjC 3.1 at the workflow's pinned full commit. Windows does not include Xcode.
- **Workflow:** the [standalone native check](../.github/workflows/ios.yml) records the
  installed Apple toolchain, builds the native engine, runs components and one UI
  journey, then compiles an unsigned device target. Its result does not qualify distribution.
- **Native dependencies:** the project links `libjre_emul` and `libiconv` for the
  J2ObjC runtime. See the [iOS guide](../docs/platform/ATF_iOSDelivery.md).

```sh
python3 -B -m unittest discover -s ios/scripts -p 'test_*.py' -v
export J2OBJC_HOME=/absolute/path/to/j2objc/dist
bash ios/scripts/prepare-shared-core.sh "$J2OBJC_HOME"
xcodegen generate --spec ios/project.yml --project ios
IOS_DEVICE=$(python3 ios/scripts/select-simulator.py)
xcodebuild test -project ios/WhistLab.xcodeproj -scheme WhistLab \
  -destination "platform=iOS Simulator,id=$IOS_DEVICE" \
  -parallel-testing-enabled NO -derivedDataPath /absolute/external/build \
  -resultBundlePath /absolute/external/results.xcresult CODE_SIGNING_ALLOWED=NO
```

To play interactively on the same local Mac after the build:

```sh
xcrun simctl install "$IOS_DEVICE" /absolute/external/build/Build/Products/Debug-iphonesimulator/WhistLab.app
xcrun simctl launch "$IOS_DEVICE" ro.whistlab.app.ios
open -a Simulator
```

The compiled application includes the engine and keeps its checkpoint on that
simulator. Playing does not require the Java tools, a game server or a network connection.

- A simulator build is not a signed IPA and does not install on an iPhone.
- The syntax-adaptation and simulator-selection contracts run on the host without
  an Apple device; they do not replace the native engine and UI checks.
- Screenshots and assertions are retained in the Xcode result bundle. Component
  cases cover public-state privacy, rejected commands, malformed saves, scored-hand
  persistence and the 17-card checkpoint in three-player Descending.
- The compiler cache is specific to its source revision, OS, architecture and Xcode.
  The simulator is selected from the installed inventory rather than an assumed model.
- J2ObjC 3.1 requires the zero-route budget's constructor switch expression to be
  evaluated through a local variable. Staging applies that equivalent rewrite only
  to the iOS copy, rejects unexpected source changes, and records original/staged
  SHA-256 values in `ios/build/java-source-provenance.json`.
- The pinned compiler also needs explicit canonical assignments for the reviewed
  compact record constructors. Staging preserves validation and parameter
  normalization, appends the equivalent field assignments, and rejects a changed
  constructor inventory. The original shared Java files are never rewritten.
- The iOS copy also declares nested value equality for `PlayedCard`; the pinned
  compiler otherwise compares its `Card` component by identity. This preserves
  strict checkpoint-history validation after deserialization rather than relaxing it.
- Publication via TestFlight or App Store requires Apple archiving and signing;
  iOS distribution steps remain separate from the Android APK.
