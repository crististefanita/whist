# Independent check of the final Romanian Whist bid

## Overview

The Romanian rule forbids a final bid that would make the sum equal the hand size. The qualification compares the real game session with an independent expectation and a control that accepts any in-range bid.

## Evidence

| Bid on a four-card hand | Actual session and restored session |
| --- | --- |
| Final bid of 2 after 0, 1, 1 | Refused with the entire session state intact. The mock accepted this bid. |
| Final bid of 1 or 3 after 0, 1, 1 | Accepted and play began at a total of 3 or 5. |
| Third bid of 2 with a total of 4 | Accepted and the auction continued. |

The real session also accepted a legal retry of 1 after the forbidden bid. The claim that a new player understands the unavailable bid remains an assumption pending human observation.

The normal offline Gradle run passed all 23 selected tests for rules, session and checkpoints.

- [Qualification receipt](evidence/qualification.json)
- [Adaptation lessons](../../../docs/learning/ATF_GameTransfer.md#lessons-to-be-transferred)
