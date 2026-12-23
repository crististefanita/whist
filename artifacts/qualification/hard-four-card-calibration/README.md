# Hard probability by hand size in Whist

<a id="hard-probability-in-four--and-five-card-whist"></a>
<a id="hard-probability-in-four--to-six-card-whist"></a>

## Overview

The evaluation scores the estimated probability that a recorded bid equals the final trick count. It reuses recorded simulations of four-seat Romanian Standard Whist.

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

- Each run uses 40 recorded traces over the same eight previously exposed seed schedules. The runs use 16 distinct deals per size through seven cards and 32 at eight cards.
- The rules oracle checked 60,416 legal actions in 128 matches. The JVM reproduced the Normal decisions and full scores.
- Negative controls rejected altered trick labels, public bid prefixes and effective support.

The table covers positions with earlier bids. Normal uses four production Normal policies. Mixed uses one Normal and three greedy policies that act on public information, with four seat rotations.

| Hand size and receipt | Table | Forecast pairs | Hard Brier | Neutral Brier | Difference | 95% descriptive interval |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| <a id="four-card-hands"></a><a id="four-card-calibration"></a>[Four cards, hands 7 and 18](evidence/qualification.json) | Normal | 48 | 0.19874 | 0.20836 | −0.00961 | [−0.01729, −0.00150] |
| Four cards | Mixed | 192 | 0.19692 | 0.20598 | −0.00905 | [−0.01459, −0.00193] |
| <a id="five-card-hands"></a><a id="five-card-calibration"></a>[Five cards, hands 8 and 17](evidence/five-card-qualification.json) | Normal | 48 | 0.20641 | 0.21248 | −0.00607 | [−0.01431, +0.00109] |
| Five cards | Mixed | 192 | 0.22037 | 0.22520 | −0.00483 | [−0.00997, +0.00023] |
| <a id="six-card-calibration"></a>[Six cards, hands 9 and 16](evidence/six-card-qualification.json) | Normal | 48 | 0.17148 | 0.16499 | +0.00649 | [+0.00241, +0.01127] |
| Six cards | Mixed | 192 | 0.21194 | 0.21150 | +0.00044 | [−0.00510, +0.00721] |
| <a id="seven-card-calibration"></a>[Seven cards, hands 10 and 15](evidence/seven-card-qualification.json) | Normal | 48 | 0.22425 | 0.22795 | −0.00371 | [−0.00904, +0.00140] |
| Seven cards | Mixed | 192 | 0.23637 | 0.23936 | −0.00299 | [−0.00763, +0.00121] |
| <a id="eight-card-calibration"></a>[Eight cards, hands 11–14](evidence/eight-card-qualification.json) | Normal | 96 | 0.20370 | 0.21023 | −0.00653 | [−0.0124443, +0.0000016] |
| Eight cards | Mixed | 384 | 0.26424 | 0.26557 | −0.00133 | [−0.00407, +0.00140] |

- Before the first bid, all forecast pairs matched the neutral control. The comparison used 80 pairs per size through seven cards and 160 at eight cards.
- Four cards. Both hand-7 intervals and the mixed table’s Normal bidder interval include zero. Median sample counts were 64 for Hard and 32 for the neutral control, with production early stopping.
- Five cards. Both intervals include zero. Median sample counts were 64 for Hard and 48 for the neutral control on both tables, with production early stopping.
- Six cards. Hard scored worse than the neutral control at the all-Normal table. The mixed table interval includes zero. Both results describe the reused development sample.
- Seven cards. Hard had lower observed Brier scores on both tables. Both descriptive intervals include zero.
- Eight cards. The 640 pairs cover all four eight-card hands. Hard had lower observed Brier scores on both tables, and both descriptive intervals include zero.

### Remaining evidence

[Open calibration and playing-strength criteria](../../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits) are maintained in the AI feedback register.

[Recorded-game admission](../../../docs/learning/ATF_Corpus.md#independently-recorded-games) documents the source, exposure and replay checks.

<a id="recorded-play-admission"></a>

### Recorded-play admission check

- A retained Normal development game replayed 24 hands. The probe reconciled all 96 auction observations, keeping later bids and the outcome outside the actor’s observation.
- Six controls were refused. The overlap check also identified a relabelled copy by the unchanged deal schedule.
- The check admitted zero independent games. Calibration requires a sourced, replayable cohort with verified exposure history.

[Recorded-play admission receipt](evidence/recorded-play-admission.json)
