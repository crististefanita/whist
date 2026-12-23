# Hard and Normal on paired Whist games

## Overview

The production JVM engine played 128 complete four-seat Romanian Whist matches, arranged in 64 pairs with the same deals in each pair. The plan froze eight independently drawn deal seeds, all four focal seats, two opponent policies, streak awards of +10 and −10, and zero-game disabled.

## Evidence

| Outcome | Observed result |
| --- | --- |
| Final points | Hard gained 37.28 points per match on average. The descriptive 95% interval by deal seed ran from 31.05 to 44.23 points. |
| Opponent families | The mean gain was 44.38 points against Normal and 30.19 against the fixed greedy policy. |
| Sole first place | Hard finished first without a tie in 53 of 64 matches. Normal finished first without a tie in 22. |
| Independent audit | The recorded deals, legality and score were checked across 3,072 hands and 60,416 actions. The audit rejected an illegal last bid and a duplicated played card. |

The retained offline Gradle build had matching production inputs in both editions. The comparison measures playing strength within the frozen JVM profile. Probability calibration, generalization to other profiles and device cost have separate evidence requirements.

- [Qualification receipt](evidence/qualification.json)
- [Offline evaluation interpretation](../../../docs/learning/README.md#interpretation)
