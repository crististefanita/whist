# Research and qualification of players

## Overview

Whist policy manager holds these research and qualification criteria. The rules already implemented are described in [decision model](../ai/ATF_DecisionModel.md), promotion follows [protocol offline](../learning/README.md).

## Levels and qualification limits

| Priority | subject | Closure status and criterion |
|---|---|---|
| P1 | Bidding inference at 2–8 cards | Qualify richer joint inference about opponent behavior using identified patterns, legal support, regularization and independent lots. The rules configuration documents the bounded public-bid weights already in use. [Behavior inference](../ai/ATF_RulesConfiguration.md#behavior-inference) |
| P1 | Probability interpretation | Calibrate on independently recorded play and extend development checks to five–eight cards and remaining opponent policies. [Sample admission](../ai/ATF_DecisionModel.md#reproducibility-and-limits) · [One-card calibration across three simulated policies](../../release/hard-one-card-calibration/README.md) · [Two-card calibration](../../release/hard-two-card-calibration/README.md) · [Three-card calibration](../../release/hard-three-card-calibration/README.md) · [Four-card calibration on retained simulations](../../release/hard-four-card-calibration/README.md) |
| P1 | Cost on the target device | Measure latency and resource use on an identified Android profile. [JVM measurements and budgets](../ai/ATF_CostQualification.md) |
| P1 | Strategic strength | Confirm strategic strength on admitted reserved deals and representative opponent policies, with results by seat and role. [Offline evaluation](../learning/README.md#interpretation) |

## Re-use of mechanisms

[Adapter contracts and transfer criteria](../learning/ATF_GameTransfer.md#adapter-contracts)

| Priority | Responsible and border | Closure criterion |
|---|---|---|
| P2 | Laboratory: source identity and evaluation admission combine reusable contracts with game namespace. | A second adapter shall retain provenance, refusal of overlap and recovery; the migration of the register shall not reset the exposure or change the old identity by default. |
| P2 | Engine and laboratory: The comparison of policies depends on the score and the observation of Whist. | A joint contract separates observation, action, metrics and oracle; two real adapters demonstrate parity and maintain actions independent of hidden data. |
