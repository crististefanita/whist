# Cost of AI qualification

## Overview

The opt-in JVM collection measures the cost of a bidding or card-play decision. Android latency and strategic performance have separate qualification procedures. [Collection `cost`](../testing/execution/ATF_Collections.md)

| Boundary | Declared input |
|---|---|
| Coverage | Normal, Hard and the independent player at four seats with 2–8 cards. |
| Observation | A real session and legal commands generate each position. The policy receives its own hand and public facts. The complete deal stays in the test fixture. |
| Measurement profile | Fix seeds, warm-up calls, repetitions and limits for work, thread CPU time and wall-clock time before execution. [Profile](../../config/whist-ai-cost-profile.json) |

| Owner | Responsibility |
|---|---|
| `CostProfile` | Validate the profile once and pin its SHA-256. Reject incomplete domains, implicit conversions, numeric overflow and nonpositive limits. [Profile source](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostProfile.java) · [Profile components](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostProfileTest.java) |
| `CostPlayer` | Adapt both decision APIs and retain work diagnostics when execution stops. |
| `CostChecks` | Verify legal actions and structural limits. |
| `AiCostQualificationTest` | Measure the decision and write the external result. Attach a publication failure to the original calculation failure when both occur. |

## Measurement flow

```mermaid
flowchart LR
    PROFILE[Copied profile] -->|sets bounds| FIXTURE[Generated legal position]
    FIXTURE -->|projects| PUBLIC[Own hand and public facts]
    PUBLIC -->|warms up the JVM| WARMUP[Reference decision]
    WARMUP -->|repeats with measurement| MEASURE[Measured decision]
    MEASURE -->|checks| CHECK[Legality, identity and limits]
    CHECK -->|records externally| RESULT[Result and environment]
```

<details>
<summary><strong>Legend — measurement boundaries</strong></summary>

- Setup, JVM warm-up and publication take place outside the measured interval.
- Measurements cover the observation projection, decision call and counter capture.
- The measured action must match the uninstrumented warm-up decision. The game rules independently determine legality.
- The result records only the permitted observation.

</details>

Fixtures cover the first and last bid, leading and following a trick, and late play. For a two-card hand, late play coincides with the lead and is skipped. The fixture prepares positions with deterministic legal play, independently of AI policies and the external corpus.

## Units and limits

| Measure | Meaning and limit |
|---|---|
| `workUnits` | Cooperative checkpoints counted by the implementation. |
| `SAMPLE` / `WORLD` | Sampling calls and feasible worlds assessed. Enumeration can find feasible worlds independently of sampling. |
| `MATCHING` | Feasible assignment steps in the engine, bounded by remaining slots and unknown cards. |
| `REJECTION` / `FEASIBILITY` | Rejection attempts and feasibility checks in the independent player. |
| `ENUMERATION` | Finite enumeration steps, including preparation of evidence. |
| `ROLLOUT` | Cards played by the continuation model. The limit depends on worlds, alternatives and remaining cards. |
| `ENDGAME` | Search nodes within one hypothetical world. The result applies to that world. |
| `PROOF` | Proof nodes expanded within the allowed finite domain and declared budget. |
| Thread CPU time | CPU time of the decision thread. Qualification requires the `ThreadMXBean` clock. |
| Wall-clock time | Observed duration, including time waiting for the scheduler, with a separate safeguard. |

The qualification test checks structural limits and the measured profile independently. Per-thread counters preserve the random seed and utility function. The work limit applies when the decision runs in an explicit measurement scope. [Qualification test](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/AiCostQualificationTest.java) · [SearchWork](../../whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/simulation/SearchWork.java) · [PlannerControl](../../whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/PlannerControl.java)

## Cancellation, exhaustion and reserve

| Situation | Required behaviour |
|---|---|
| Proof budget exhausted | Keep the legal fallback with `certified=false`. |
| Work limit reached | Throw `LimitExceeded` with reason `WORK_LIMIT` and preserve the original failure. |
| Decision thread interrupted | Throw `CancellationException` and preserve the interrupt flag and reason `INTERRUPTED`. |
| Measurement scope closed | Freeze the counters and clear the thread-local limit before the next call. |

`NONE` is the measurement control’s neutral reason. A passing result requires a completed legal decision that matches the reference and stays within all limits. Nested scopes and closure from another thread are rejected.

## Interpretation and governance

The result records the profile, Java version, VM, system, architecture, processors, heap and each measurement. The source inventory links observations to the code that ran. A failed or interrupted run keeps its status, diagnostics and original limits.

- **JVM.** The declared positions and environment define the scope of the measured cost.
- **Android.** Qualify latency, battery use and thread responsiveness on the target device.
- **Strategy.** Use frozen sources and criteria by role, opponent and seat. [Held-out evaluation](../learning/README.md)

[Components AI](../testing/components/ATF_AiComponents.md) · [Collections](../testing/execution/ATF_Collections.md) · [Criteria open](../feedback/ATF_Ai.md)
## Paired measurement of the zero rule

```mermaid
flowchart LR
    W["Warm both policies on a separate seed"] -->|starts| N["Natural deals"]
    W -->|starts| C["Controlled legal adverse prefix"]
    N -->|pairs| P["Same deal with zero disabled and enabled"]
    C -->|pairs| P
    P -->|records| J["One JSON per pair"]
    J -->|aggregates| S["Cohort and difficulty summaries"]
```

<details>
<summary><strong>Legend: two cohorts and the same deal within each pair</strong></summary>

- Warm-up and the controlled prefix precede measurement.
- The report keeps separate denominators for natural deals and controlled focal seats.

</details>

| Reading | Meaning |
|---|---|
| Opportunity | An eligible policy decision. A selection records the desired trick count. Consecutive selections for the same seat and hand reveal changes of target. |
| Conversion | A raw score of zero becomes 500 in the enabled arm. The disabled arm records how often the same deals end at raw zero. |
| Ranking | Compare the finishing rank of the same seat in both arms. |
| Latency | JVM policy-search nanoseconds per seat divided by its measured decisions. Keep paired deltas and individual multi-target timings. Warm-up and the controlled prefix are outside the timed sample. |

- Use the [paired evaluator](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPairedMatchTest.java) with four deals per cell. A cell is a Romanian schedule and a player count from three to six. Both arm orders run with series on and off in each cell. The controlled focal seat alternates Hard and Normal. Keep its outcomes separate from other controlled seats and all natural deals.

- Run `:game-core:zeroMatchPairedTest` twice, with distinct seed ranges and empty output directories. Pass `whist.zero.firstSeed`, `whist.zero.repeats=4`, `whist.zero.output` and `whist.zero.pressure=false|true` as Gradle project properties. Keep the paired JSON files and passing test report beside the evaluated source identity. The [summary tool](../../whist-lab-app/ai-lab/tools/qualification/zero-match-summary.mjs) accepts the natural directory and seed, the controlled directory and seed, then a new JSON output path. It checks the matrix and records input hashes.

- Interpret results within the admitted seed ranges and JVM profile. A controlled conversion measures behavior after intervention. Native device latency and a playing-strength claim require their own qualification.

- The qualification used 32 natural and 32 controlled pairs. The counts below are seats with an opportunity over seats observed, followed by conversions to 500. The controlled rows include only the focal seats. [Source hashes, cohorts and latency distributions](../../whist-lab-app/ai-lab/evidence/zero-match-20261215.json)

| Cohort and difficulty | Opportunities | Conversions | Rank improved / unchanged / worsened |
|---|---:|---:|---:|
| Natural · Normal | 3/112 | 3 | 3 / 104 / 5 |
| Natural · Hard | 0/32 | 0 | 0 / 29 / 3 |
| Controlled focal · Normal | 9/16 | 6 | 6 / 9 / 1 |
| Controlled focal · Hard | 5/16 | 2 | 2 / 14 / 0 |

The natural cohort recorded six searches over multiple targets. The controlled focal seats recorded 45. The summary retains each grouping's measured decision count and paired p50/p95 latency.
