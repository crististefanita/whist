# Rentz · Native score history after settlement

## Overview

The signed Rentz 0.36.6 Android APK recorded the first Tricks hand at a standard four-seat table. The English score history showed the Rentz Δ and Σ values through the shared native widget.

## From settlement to reopened history

```mermaid
flowchart LR
    H["Settled Tricks hand"] -->|opens history| G["Native ScoreHistoryView"]
    G -->|opens row details| D["Hand details"]
    D -->|returns to grid| G
    G -->|closes to game| R["Same settled checkpoint"]
    R -->|reopens history| G
```

<details>
<summary><strong>Legend — confirmed row and navigation</strong></summary>

- RentzHistoryGrid extends ScoreHistoryView and receives rows from the game adapter in the exact published source.
- Hand details show the same points as the history row. Closing and reopening history preserves the settled row and player order.
- The two Android hierarchy captures are byte-identical and include the accessible Δ and Σ values.

</details>

## Observed first row

| Player | Δ | Σ |
| --- | ---: | ---: |
| You | −10 | −10 |
| Radu | −10 | −10 |
| Vlad | −60 | −60 |
| Dinu | 0 | 0 |

[Six-seat scrolling and keyboard focus](#rentz-native-history-scroll-focus) continues the native coverage.

- [Native score history receipt](evidence/qualification.json)
- [Score and history widget contract](../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md#rentz-native-history)
- [Remaining consumer acceptance](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)

<a id="rentz-native-history-scroll-focus"></a>

## Horizontal scrolling and keyboard focus at six seats

The signed Rentz 0.36.6 APK settled two hands at a six-seat English table on the standard Android profile.

```mermaid
flowchart LR
    H["Two settled history rows"] -->|swipe score body| S["Nora and Paul visible"]
    S -->|swipe header back| H
    H -->|Tab| T["Focus on Tricks row"]
    T -->|D-pad Down| W["Focus on Whist row"]
    W -->|D-pad Right| C["Focus on You’s Δ/Σ 30/30"]
```

<details>
<summary><strong>Legend — synchronized scrolling and keyboard focus</strong></summary>

- Two body swipes moved the Alex and Lia headings and their score cells by the same 331 px while both hand labels stayed pinned. A header swipe returned the columns to their initial bounds.
- Tab and D-pad navigation selected the first row, the second row and then the second-row cell with the accessible pair 30/30.
- Closing returned to the Hand 2 checkpoint and reopening kept both settled rows. Vertical overflow, accessibility-service focus and the remaining consumer configurations are still open.

</details>

- [Horizontal scrolling and keyboard focus receipt](evidence/scroll-focus.json)
