# Rentz · Android table order and one legal play

## Overview

The published, signed Rentz 0.36.6 APK ran the opening Tricks hand at a four-seat table. The witness used the standard Android API 28 profile at 1080 × 1920 and 440 dpi, with the English interface and Auto play unchecked.

## Clockwise seat order

```mermaid
flowchart LR
    Y["You · Bottom"] -->|precedes| I["Ion · Left"]
    I -->|precedes| L["Luca · Top"]
    L -->|precedes| R["Lia · Right"]
    R -->|returns to| Y
```

<details>
<summary><strong>Legend — table anchors and turn</strong></summary>

- The arrows follow the observed physical order clockwise from the human seat at the bottom.
- Starting the trick moved the PLAYING marker from You to Ion while the four named anchors held their positions.
- The proof binds the before and after PNGs to the single touchscreen tap and a later frame without further human input.

</details>

## Legal move

| Observation | Before the tap | Immediately after |
| --- | --- | --- |
| Human hand | 8 cards, including 9♠ | 7 cards, with 9♠ removed |
| Trick | Empty | 9♠ is the only card on the table |
| Active seat | You at the bottom | Ion at the left |

- The later frame retained the same seats and seven human cards.
- The stock hierarchy tool reported a missing root node. During setup, the System UI responded after the standard Wait action.
- The device returned to its original Owner profile after the temporary user was removed.

- [Native table evidence](evidence/qualification.json)
- [Shared UI verification requirements](../../whist-lab-app/atf-card-table-ui/README.md#native-table-verification)
- [Remaining consumer acceptance](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
