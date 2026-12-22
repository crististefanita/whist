# Common card game interface

## Overview

This register tracks the remaining native and consumer acceptance of the shared Android interface, including Unicode name input. [Library contract](../../../whist-lab-app/atf-card-table-ui/README.md)

## Priorities and closing conditions

| ID | What remains | Closure criterion |
|---|---|---|
| UIX01 · UIX02 | Remaining supported native layouts at normal scale | Compare anchors, rounding and card readability on each consumer’s pinned AAR. Use the [qualified four-seat Hold’em and Rentz profile](../../../release/card-table-consumer-adoption/README.md#native-table-geometry) as the reference for evidence and APK identity. |
| UIX03 | Name dialog and focus on remaining standard consumer builds | Repeat keyboard, selection and Unicode readback on the Hold’em build pinned to AAR 0.3. Use the [qualified signed Hold’em EN and Whist RO paths](../../../release/card-table-consumer-adoption/README.md#native-unicode-name-editor) and the [Rentz keyboard and cold restart](../../../release/rentz-native-name-acceptance/README.md). |
| UIX04 | Installed APK seat order and one legal move on the remaining consumer configurations | Verify the standard native profile. The five- and six-seat Hold’em JVM projection and staged Web run have their own proof. [Hold’em preflight](../../../release/card-table-consumer-adoption/README.md#holdem-five-six-seat-preflight) · [Rentz native legal play](../../../release/rentz-native-table-acceptance/README.md) |

## Shared AutoGame control

- Check touch targets and control spacing on compact APKs and with enlarged text in both languages. [Header contract](../../../whist-lab-app/atf-card-table-ui/README.md#table-header)

[Display matrix](../../testing/components/ATF_DisplayComponents.md) · [Web package qualification](../../../atf-ui-browser/README.md#adapter-library)
