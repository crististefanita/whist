# Hard probability in four- and five-card Whist

## Overview

The evaluation reuses recorded simulations of four-seat Romanian Standard Whist. At each recorded bid, it scores the estimated probability that the bid equals the final trick count. It covers hands 7 and 18 at four cards and hands 8 and 17 at five cards.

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

- Sample. The two hand sizes use 40 traces over the same eight previously exposed seed schedules, with 16 distinct deals per size.
- Replay. The rules oracle checked 60,416 recorded legal actions in 128 matches, and the JVM reproduced the Normal decisions and full scores.
- Negative controls. Altered trick labels, public bid prefixes and effective support failed the evidence checks.

### Four-card hands

| Positions with earlier bids | Forecast pairs | Hard Brier | Neutral Brier | Difference | 95% descriptive interval |
|---|---:|---:|---:|---:|---|
| Four production Normal policies | 48 | 0.19874 | 0.20836 | −0.00961 | [−0.01729, −0.00150] |
| One Normal and three public greedy policies, four seat rotations | 192 | 0.19692 | 0.20598 | −0.00905 | [−0.01459, −0.00193] |

- All 80 forecasts before the first bid matched the neutral control.

Both hand-7 intervals and the mixed table’s Normal bidder interval include zero. Median sample counts were 64 for Hard and 32 for the neutral procedure. The comparison includes the realized effect of early stopping.

[Four-card calibration receipt](evidence/qualification.json)

<a id="five-card-calibration"></a>

### Five-card hands

| Positions with earlier bids | Forecast pairs | Hard Brier | Neutral Brier | Difference | 95% descriptive interval |
|---|---:|---:|---:|---:|---|
| Four production Normal policies | 48 | 0.20641 | 0.21248 | −0.00607 | [−0.01431, +0.00109] |
| One Normal and three public greedy policies, four seat rotations | 192 | 0.22037 | 0.22520 | −0.00483 | [−0.00997, +0.00023] |

- Both intervals include zero. All 80 pairs before the first bid matched.
- Median sample counts were 64 for Hard and 48 for the neutral procedure on both tables, with production early stopping.

[Five-card calibration receipt](evidence/five-card-qualification.json)

### Remaining evidence

Independent recorded play, hands of six to eight cards, the remaining policies and strategic strength on reserved deals are tracked in the [AI register](../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits).
