# Common card game interface

## Overview

This register tracks the remaining native and consumer acceptance of the shared Android interface, including Unicode name input. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Geometry and drawing in consumers | With each game's pinned AAR, compare anchors, rounding and readability on the same screen profile. Record configuration, captured region and APK identity. |
| UIX03 | Keyboard, selection and focus in the other consumers | Whist verified the native dialog in RO/EN. It saved ten supplementary-plane letters, rejected the eleventh and preserved the name after restarting. Repeat the probe in the other consumers. [Receipt](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) |
| UIX04 | Table positions and projections | See the [Whist evidence and deferred checks](ATF_Android.md#native-acceptance-of-proportions-and-order). Each consumer verifies its own seat order and applies a legal move exactly once. |
| UIX05 | Adoption of common score and history widgets | Qualify native scrolling, focus, restoration and unchanged game-specific columns in each consumer. Confirm that captions, awards and row actions still come from the corresponding game adapter. [Widget contract](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Cost and acceptance of AAR consumers | Record the admitted AAR coordinate and native verdict for the header, checkboxes and notifications in each consumer. Measure cost on matching source and packaged inputs. [Packaging and consumption](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. Rebuilding the header preserves the game-provided value, and one tap produces one intent. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
- Keep the active control stoppable while an AI response is pending. A controlled executor delivers that response after stopping; the revision and command journal must remain unchanged.
- Verify the ticker during bidding, score stops, pause and replay in Whist. Separately check header placement in each AAR consumer. [Native acceptance](ATF_Android.md#native-acceptance-of-proportions-and-order)

[Display matrix](../../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../../atf-ui-browser/README.md#adapter-library)
