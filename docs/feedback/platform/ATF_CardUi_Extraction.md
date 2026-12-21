# Common card game interface

## Overview

This register tracks the remaining native and consumer acceptance of the shared Android interface, including Unicode name input. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Geometry and drawing in consumers | With each game's pinned AAR, compare anchors, rounding and readability on the same screen profile. Record configuration, captured region and APK identity. |
| UIX03 | Keyboard, selection and focus in the remaining consumer scenarios | Qualify the remaining consumer dialogs, language profiles and name-length checks. [Whist length-limit proof](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) · [Rentz keyboard and cold restart](../../../release/rentz-native-name-acceptance/README.md) |
| UIX04 | Table positions and projections | See the [Whist evidence and deferred checks](ATF_Android.md#native-acceptance-of-proportions-and-order). Verify seat order and one legal move for the remaining consumer configurations. [Rentz seat order and legal play](../../../release/rentz-native-table-acceptance/README.md) |
| UIX05 | Adoption of common score and history widgets | Qualify native scrolling and focus, and verify restoration and game-specific columns for the remaining consumer configurations. [Rentz native row and reopen](../../../release/rentz-native-score-history/README.md) Confirm that captions, awards and row actions still come from the corresponding game adapter. [Widget contract](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Cost and acceptance of AAR consumers | Record the admitted AAR coordinate and native verdict for the header, checkboxes and notifications in each consumer. Measure cost on matching source and packaged inputs. [Packaging and consumption](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
- Check header placement in each AAR consumer. [Native acceptance](ATF_Android.md#native-acceptance-of-proportions-and-order)

[Display matrix](../../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../../atf-ui-browser/README.md#adapter-library)
