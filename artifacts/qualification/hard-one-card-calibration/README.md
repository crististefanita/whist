# Hard probability in one-card Whist

## Overview

The observation compares the active Hard estimate with the estimate from the same public position with bids ignored. It covers the opening one-card hand in four-seat Romanian Whist with turned trump.

## From auction to measured outcome

```mermaid
flowchart LR
    I["Same frozen deals"] -->|reveals| V["Public bid prefix and own card"]
    V -->|feeds| H["Hard estimate"]
    V -->|feeds| B["Estimate without bids"]
    I -->|separate replay| T["Winner from forced plays"]
    H -->|is scored| S["Paired Brier error"]
    B -->|is scored| S
    T -->|sets target| S
```

<details>
<summary><strong>Legend — one-card calibration</strong></summary>

- Each of the 256 deals runs under production Normal, an independent rank-and-trump bidding rule and production Hard self-play.
- The two estimates see the same seat view. A separate replay checks the real winner from the four forced card plays.
- Compare squared probability error on seats with preceding bids. Bootstrap whole deals to keep the observations from one deal together.

</details>

## Results

| Bidder policy | Hard | Baseline | Difference | 95% interval |
| --- | ---: | ---: | ---: | --- |
| Production Normal | 0.07567 | 0.07417 | +0.00150 | −0.00543 … +0.00872 |
| Independent rank and trump | 0.07325 | 0.07417 | −0.00093 | −0.00811 … +0.00663 |
| Production Hard self-play | 0.06031 | 0.07417 | −0.01386 | −0.01935 … −0.00838 |

- The estimates agreed before any bid. The intervals for the Normal and rank-and-trump policies span zero. Hard self-play improved the Brier score over 768 positions with preceding bids.
- An independent replay confirmed all 256 winners. Recorded play, other hand sizes and strategic strength remain open.

- [Normal and independent-policy receipt](evidence/qualification.json)
- [Two-card calibration](../hard-two-card-calibration/README.md)
- [Hard self-play calibration receipt](evidence/hard-self-play-calibration.json)
- [Decision model](../../../docs/ai/ATF_DecisionModel.md#hard-one-card-calibration)
- [Remaining AI acceptance](../../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits)
