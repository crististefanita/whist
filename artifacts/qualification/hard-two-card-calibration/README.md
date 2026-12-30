# Hard probability in two-card Whist

## Overview

This calibration covers the first two-card hand in four-seat Romanian Standard Whist. Both estimates score whether a submitted Normal bid matches the bidder’s final trick count.

```mermaid
flowchart LR
    D["256 frozen development deals"] -->|replays production Normal play| N["Public position and submitted bid"]
    N -->|scores with Hard bid weights| H["Conditioned estimate"]
    N -->|scores with unit bid weights| U["Neutral-weight control"]
    D -->|independently replays moves| T["Actual tricks per seat"]
    H -->|contributes probability| B["Paired Brier error"]
    U -->|contributes probability| B
    T -->|determines exact-contract outcome| B
```

<details>
<summary><strong>Legend — two-card calibration</strong></summary>

- The control sets the sampler’s bid weight to one. Each profile keeps the production stopping rule, so its sample count may differ.
- The independent replay checked 2,048 legal moves and 512 trick winners. It also rejected three injected defects.
- Brier error uses the 768 decisions with earlier bids. Resampling keeps the observations from one deal together.

</details>

| Hard bid weights | Neutral weights | Difference | 95% deal-cluster interval |
| ---: | ---: | ---: | --- |
| 0.14099 | 0.14369 | −0.00270 | −0.00473 … −0.00068 |

The 256 estimates without earlier bids matched the control. Independent recorded play, other hand sizes and opponent policies, and playing strength on reserved independent deals remain open.

- [Two-card calibration receipt](evidence/qualification.json)
- [One-card calibration](../hard-one-card-calibration/README.md)
- [Remaining AI criteria](../../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits)

<a id="hard-self-play"></a>

## Hard self-play on development deals

Production Hard bid and played at all four seats in the first two-card hand on 32 synthetic development schedules. The neutral control evaluated the same public positions and submitted bids.

| Bid context | Positions | Hard bid weights | Neutral weights | Brier error difference |
| --- | ---: | ---: | ---: | --- |
| Earlier bids | 96 | 0.14565 | 0.15335 | −0.00769, 95% deal-cluster interval −0.01416 … −0.00226 |
| Before the first bid | 32 | 0.16778 | 0.16778 | 0 |

Independent replay verified 128 bids, 256 plays and 64 trick winners and rejected four injected faults. The [Hard self-play qualification receipt](evidence/hard-self-play-calibration.json) records the hashes of the raw traces and rerun tools retained in the external evidence store.

Independent recorded play, additional opponent policies and strategic strength on reserved independent deals remain open.
