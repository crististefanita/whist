# Hard probability in three-card Whist

## Overview

The first three-card hand in four-seat Romanian Standard Whist was evaluated on 256 frozen development schedules. Both estimates score whether a submitted Normal bid matches the bidder's final trick count.

| Population | Hard Brier | Neutral Brier | Difference | 95% deal-cluster interval |
| --- | ---: | ---: | ---: | --- |
| 768 decisions with earlier bids | 0.18101 | 0.18161 | −0.00060 | −0.00291 … +0.00175 |

- The paired interval includes zero. The 256 decisions without earlier bids matched the control.
- Independent replay verified 3,072 legal moves and 768 trick winners and rejected three injected defects.
- Recorded play, other hand sizes and opponent policies, and strength on reserved independent deals remain open.

- [Three-card calibration receipt](evidence/qualification.json)
- [Two-card method and neutral-weight control](../hard-two-card-calibration/README.md)
- [Remaining AI criteria](../../../docs/feedback/ATF_Ai.md#levels-and-qualification-limits)
