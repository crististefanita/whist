# Local iOS application

## Overview

The iOS application hosts the complete shared Whist interface in WKWebView. Its bundled TeaVM engine uses the existing Java rules and presentation, while native code owns asset admission, loopback delivery, safe areas, text adaptation, frame scheduling and WebKit lifecycle. Playing does not load the public website or require a game backend.

## Architecture

```mermaid
flowchart LR
    Java["Shared Java rules and presentation"] -->|compiles| UI["Admitted local UI bundle"]
    UI -->|renders through| Browser["Browser adapter"]
    UI -->|renders through| IOS["WKWebView adapter"]
    Reference["J2ObjC reference engine"] -->|compares with| Tests["Native conformance tests"]
    UI -->|exercises| Tests
```

<details>
<summary><strong>Legend — runtime and verification ownership</strong></summary>

- The production application contains the shared renderer, fonts, cards and engine.
- The earlier Java-to-native bridge and GameStore are confined to the reference test target; they are not a second production runtime.
- RAG remains parked for iOS while this local adapter is qualified.

</details>

## Source-bound interface

| Owner | Contract |
|---|---|
| [Bundle staging](scripts/Build-SharedInterface.ps1) | Reuse an admitted Pages artifact only when its production input fingerprint matches; otherwise build the same interface from source. |
| [Manifest admission](scripts/shared-interface.mjs) | Seal and verify every asset, its bytes and source inputs. Editorial/native-shell changes do not invalidate unchanged renderer inputs. |
| [Native admission](WhistLab/SharedInterfaceBundle.swift) | Refuse missing, changed, escaping or unlisted bundle contents before WebKit loads. |
| [Local asset host](WhistLab/LocalAssetHost.swift) | Serve only admitted files on IPv4 loopback; a fixed origin preserves local storage across launches. A port conflict is an error, never a new profile origin. |
| [WebKit controller](WhistLab/WebGameController.swift) | Keep one WebKit surface, persistent website storage and local navigation. Adapt native text size and scene inactivity through the shared renderer and AutoGame control; game commands execute in the real Worker. |

Staging excludes only validated Pages deployment metadata and records the exclusion in provenance. Missing, changed or empty runtime assets remain errors.

The existing interface owns menus, explicit RO/EN selection, profile validation, achievements, notices, rankings, AutoGame, scoring and history. Table geometry, typography, card faces, lifting and collection stay in the shared adapter; native iOS does not redefine their constants.

## Local build and verification

A Mac with Xcode and an installed iPhone simulator runs the native app. The standalone workflow stages the common interface on Windows, verifies its fingerprint again on macOS and runs components, one two-hand UI journey and a short matched-rendering probe.

Before the Mac commands, obtain `SharedInterface` from the native workflow or stage it on Windows with PowerShell 7, Java 21, Maven and the Gradle wrapper. Set `$WorkRoot` to an external staging directory:

```powershell
.\ios\scripts\Build-SharedInterface.ps1 -WorkRoot $WorkRoot -TryPagesReuse
```

Copy the admitted `SharedInterface` directory, including `bundle-provenance.json`, into `ios/build/SharedInterface` on a Mac checkout of the same source commit. The verification below rejects a bundle from different production inputs. Xcode and XcodeGen must be installed before project generation; the generated project and staging directory are disposable.

```sh
node ios/scripts/shared-interface.mjs verify "$PWD" "$PWD/ios/build/SharedInterface"
export WHIST_SHARED_INPUT=$(node -p "JSON.parse(require('fs').readFileSync('ios/build/SharedInterface/bundle-provenance.json')).inputFingerprint")
xcodegen generate --spec ios/project.yml --project ios
IOS_DEVICE=$(python3 ios/scripts/select-simulator.py)
xcodebuild build -project ios/WhistLab.xcodeproj -scheme WhistLab \
  -destination "platform=iOS Simulator,id=$IOS_DEVICE" \
  -derivedDataPath /absolute/external/build WHIST_SHARED_INPUT="$WHIST_SHARED_INPUT" CODE_SIGNING_ALLOWED=NO
xcrun simctl boot "$IOS_DEVICE" || true
xcrun simctl bootstatus "$IOS_DEVICE" -b
xcrun simctl install "$IOS_DEVICE" /absolute/external/build/Build/Products/Debug-iphonesimulator/WhistLab.app
xcrun simctl launch "$IOS_DEVICE" ro.whistlab.app.ios
open -a Simulator
```

For the full reference test target, prepare the pinned J2ObjC distribution and run [reference staging](scripts/prepare-shared-core.sh) before project generation. The app-only target does not need the reference engine. The workflow retains native results, component comparisons, captures and the simulator application.

- Select `test_scope=complete` for the whole bundled native collection. `ui-only` runs both native UI cases, `journey-only` runs the functional journey, and `renderer-only` runs bundle/runtime components plus matched rendering. After the public Pages deployment succeeds, select `safari-only` for one public-site hand and profile/score restoration after Safari restarts; it does not qualify the bundled app or Apple distribution.
- Public Safari uses one XCTest session: the host opens the initial HTTPS URL through `simctl`, then trusted XCTest termination/launch checks persistence. `UIApplication.shared.open` from the UI runner is not trusted for cross-app URL requests. The public origin and the bundled loopback origin retain separate local data.
- Partial qualification requires separately admitted results for omitted owners, with unchanged protected production/test inputs and toolchain. A selected scope never claims that omitted cases ran again.
- Accessibility initialization may recover once before any UI case starts, preserving the failed log and result bundle; the wrapper never replays started cases or assertion failures, and per-test deadlines stay unchanged. Xcode's own execution and recovery outcomes remain in the original result bundle.

## Native adaptation and matched preconditions

- UIKit preferred text size maps to the shared renderer's logical text scale, using the same input at document admission and subsequent refreshes. Scene inactivity deselects AutoGame through its existing control; an accepted command stays committed, and returning does not restart automatic human decisions.
- The native adapter bounds display-frame waits while draining accepted playback. Late frame callbacks cannot duplicate a step; ordinary browsers retain their own frame clock. Card faces request monochrome suit text while trump preserves the approved Android presentation role; neither changes card identity or accessible names.
- Center an overflowing bid strip only after its view is committed and measured. Keep the advised value unchanged, ignore detached controls after late callbacks and preserve subsequent manual scrolling.
- Retain raw computed CSS text sizes and declare a subpixel serialization bound in measurement assertions. Negative cases must reject real scale drift; the bound does not redefine application size.
- Debug-only launch fixtures admit one bounded, versioned profile record and an explicit locale. An invocation ID prevents reloads from applying the fixture twice; production builds omit this launch port.
- The same legal checkpoints are consumed by host/native Worker components and paired Android/iPhone observations. Native viewport bounds and system insets remain separate from portable coordinates; captures do not replace the geometry components.
- Compare the same observation role: Android accessibility may expose the complete card slot, including lift clearance, while WebKit exposes the painted face. Normalize slot and face bounds explicitly before comparing; different container semantics are not a card-size regression.

## Test boundaries

| Layer | Responsibility |
|---|---|
| Host units | Production-input selection, byte/inventory admission, safe artifact extraction and simulator selection. |
| Shared components | The same legal checkpoints and executable comparisons cover advice, manual choice, Unicode names, score, history, replay, achievements and rankings. |
| Native components | Exercise the actual WebKit Worker, bundle restrictions, local origin, storage, mounted menus and the human-to-AI playback path. Combinations stay primarily in the shared geometry suites. |
| Native E2E | One readable four-player journey for profile, manual/AutoGame play, score/history and reopening; one matched-checkpoint acceptance case for normal/enlarged RO/EN rendering, including horizontal access to a long hand. Each case keeps at most four normal captures. |
| Reference components | The translated engine and prototype checkpoint format remain independently checked, without standing in for the production renderer. |

Implementation and qualification are distinct. [IOS-01 and IOS-02](../docs/feedback/platform/ATF_iOS.md) remain open for missing or unmeasured Android–iOS acceptance; a shared bundle alone does not establish equal painted geometry on every device.

[Platform scope](../docs/platform/ATF_iOSDelivery.md) · [Shared test strategy](../docs/testing/ATF_TestingGuide.md) · [WKWebView](https://developer.apple.com/documentation/webkit/wkwebview)
