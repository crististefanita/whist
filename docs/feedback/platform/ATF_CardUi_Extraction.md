# Common card game interface

## Overview

This register tracks the remaining native and consumer acceptance of the shared Android interface, including Unicode name input. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Geometry and drawing in consumers | With each game's pinned AAR, compare anchors, rounding and readability on the same screen profile. Record configuration, captured region and APK identity. |
| UIX03 | Keyboard, selection and focus in the remaining consumer scenarios | Qualify the remaining consumer dialogs, language profiles and name-length checks. [Whist length-limit proof](https://github.com/crististefanita/whist/blob/2543abe89e7cdbc39923e7f771ff6b708c66dd7b/artifacts/0.32.3/reports/diagnostics/native-android/receipt.json) · [Rentz keyboard and cold restart](../../../release/rentz-native-name-acceptance/README.md) |
| UIX04 | Table positions and projections | See the [Whist evidence and deferred checks](ATF_Android.md#native-acceptance-of-proportions-and-order). Verify seat order and one legal move for the remaining consumer configurations. [Rentz seat order and legal play](../../../release/rentz-native-table-acceptance/README.md) |
| UIX05 | Adoption of common score and history widgets | Qualify vertical scrolling and accessibility-service focus. Verify restoration, game-specific columns and adapter-owned captions, awards and row actions for the remaining consumers. [Rentz scrolling and focus](../../../release/rentz-native-score-history/README.md#rentz-native-history-scroll-focus) · [Widget contract](../../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md) |
| UIX06 | Source, cost and native acceptance of AAR consumers | Resolve the three source reconstruction mismatches in the shared 0.3 package. Qualify the remaining headers, checkboxes and notifications, including manual AutoGame unchecking in Rentz RO. Measure source and package build costs on matching inputs. [Package review](../../../release/card-table-consumer-adoption/README.md) · [Rentz header and AutoGame](../../../release/rentz-native-table-acceptance/README.md#rentz-native-header-autogame) · [Packaging and consumption](../../../whist-lab-app/atf-card-table-ui/README.md#packaging-and-consumption) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)
- Check header placement in each AAR consumer. [Native acceptance](ATF_Android.md#native-acceptance-of-proportions-and-order)

[Display matrix](../../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../../atf-ui-browser/README.md#adapter-library)
