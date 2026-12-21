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

Multi-row scrolling, focus traversal and other consumer configurations remain open.

- [Native score history receipt](evidence/qualification.json)
- [Score and history widget contract](../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md#rentz-native-history)
- [Remaining consumer acceptance](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions)
