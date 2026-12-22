# Hard probability in four-card Whist

## Overview

The evaluation reuses recorded simulations of four-seat Romanian Standard Whist. It scores whether the submitted bid at each recorded public prefix matches the final trick count, for four-card hands 7 and 18.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    TRACE["Recorded play"] -->|replay| ORACLE["Rules oracle"]
    ORACLE -->|bind| PREFIX["Public prefix"]
    PREFIX -->|forecast| PAIR["Paired estimates"]
    PAIR -->|score| BRIER["Brier score"]
```

<details>
<summary><strong>Legend — evidence and paired forecasts</strong></summary>

- The rules oracle independently validates the recorded actions and final trick counts. The forecast receives the actor’s cards and the public prefix at the bid.
- Both forecasts retain the production sampler and stop rule. The neutral control gives every hypothetical prior bid a weight of 1.
- Brier score averages squared probability error for exact bid fulfillment. Lower is better. The interval groups the differences by seed.

</details>

## Results

| Positions with earlier bids | Forecast pairs | Hard Brier | Neutral Brier | Difference | 95% descriptive interval |
|---|---:|---:|---:|---:|---|
| Four production Normal policies | 48 | 0.19874 | 0.20836 | −0.00961 | [−0.01729, −0.00150] |
| One Normal and three public greedy policies, four seat rotations | 192 | 0.19692 | 0.20598 | −0.00905 | [−0.01459, −0.00193] |

- All 80 forecasts before the first bid matched the neutral control.
- The oracle checked 60,416 recorded legal actions in 128 matches. Scoring used 40 traces over eight previously exposed seed schedules and 16 distinct deals.
- The JVM reproduced the recorded Normal decisions and complete scores. Rejecting altered trick outcomes, public bid prefixes and effective support verified the evidence checks.

Both hand-7 intervals and the mixed table’s Normal bidder interval include zero. Median sample counts were 64 for Hard and 32 for the neutral procedure. The comparison includes the realized effect of early stopping.

Independently recorded play, the remaining hand sizes and policies, and strength on reserved deals remain open.

- [Four-card calibration receipt](evidence/qualification.json)
- [Three-card calibration](../hard-three-card-calibration/README.md)
- [Remaining AI criteria](../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits)
