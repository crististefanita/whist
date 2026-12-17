# Common card game interface

## Overview

Whist integrates the shared Android module. This register tracks native and consumer acceptance, Unicode name limits and extensions that need a shared contract. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Geometry and drawing in consumers | With each game's pinned AAR, compare anchors, rounding and readability on the same screen profile. Record configuration, captured region and APK identity. |
| UIX03 | Keyboard, selection and focus in the other consumers | Whist verified the native dialog in RO/EN. It saved ten supplementary-plane letters, rejected the eleventh and preserved the name after restarting. Repeat the probe in the other consumers. [Receipt](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| UIX04 | Table positions and projections | Complete the Whist [Android matrix](ATF_Android.md#native-acceptance-of-proportions-and-order). Each consumer verifies its own seat order and applies a legal move exactly once. |
| UIX05 | Adoption of common score and history widgets | `score` now owns neutral content, Android rendering, measured columns and synchronized panes. Keep Whist and Rentz captions, awards and row actions in their adapters. Qualify native scrolling, focus, restoration and unchanged game-specific columns in each consumer before closing parity. [Widget contract](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Cost and acceptance of AAR consumers | Compare the source build with the AAR on the same inputs. Run native samples on the admitted version and retain its identity. [Packaging and consumption](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. Rebuilding the header preserves the game-provided value, and one tap produces one intent. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
- Keep the active control stoppable while an AI response is pending. A controlled executor delivers that response after stopping; the revision and command journal must remain unchanged.
- Verify the ticker during bidding, score stops, pause and replay in Whist. Separately check header placement in each AAR consumer. [Native acceptance](ATF_Android.md#native-acceptance-of-proportions-and-order)

For UIX06, record each consumer's AAR coordinate and native verdict for the header, checkboxes and notifications. [Adapter documentation](../../../atf-ui-browser/README.md#adapter-library) owns Web JAR packaging and qualification.

## Regression and delivery

For UIX06, retain the exact AAR or JAR and its manifest for each consumer. Compare source-build and packaged behavior on the same inputs and attach the consumer’s native result. [Packaging contract](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) · [Display matrix](../../testing/components/ATF_DisplayComponents.md)

<details>
<summary><strong>Test-change declarations bound to reviewed baselines</strong></summary>

```yaml
testChanges:
  - id: UI04-FIRST-DRAW-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: UI04-FIRST-DRAW-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

</details>
