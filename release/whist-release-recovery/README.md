# Release recovery parity on Windows

## Overview

The evidence uses a genuine ready dossier and a controlled blocked variant of Whist 0.34.0. It covers recovery parity, uninterrupted cost, SDK loading and the wait before dispatch.

## Evidence

Each coordinator resumes after the sealed evaluation and runs final Java verification once. A repeated completed run preserves the admitted receipts and dispatches no stages. The receipt binds the inputs, the two verdicts, the accepted report and JUnit identities, and the observed timings.

- [Recovery parity receipt](evidence/qualification.json)
- [Recovery contract and adoption criteria](../../docs/testing/execution/ATF_QualificationExecution.md#adoption-criteria)

<a id="uninterrupted-cost"></a>

## Uninterrupted cost on Windows

One Windows host ran each sealed dossier end to end through both coordinators. Both modes executed the same three stages once and agreed on the verdict.

| Dossier | Deterministic | LangGraph | Change vs. deterministic | Within 5% |
| --- | ---: | ---: | ---: | --- |
| Ready for review | 647.7 s | 749.8 s | +15.8% | No |
| Blocked (`DIFF_SCOPE`) | 167.0 s | 405.0 s | +142.5% | No |

- The table uses monotonic elapsed time. The receipt also records input admission, each stage and the separately observed UTC sequence.
- The first run included cold filesystem access and a verifier diagnostic.
- Adoption still requires representative hosts and recovery timing.

- [Uninterrupted run receipt](evidence/uninterrupted-adoption-observation.json)

<a id="verified-sdk-startup-cost"></a>

## Cost after overlapping SDK startup

The pilot verifies its files against the clean checkout before it starts loading LangGraph alongside inventory hashing. Both coordinators then run the same three commands on each sealed dossier.

| Dossier | Order | Deterministic | LangGraph | Change | SDK wait at dispatch |
| --- | --- | ---: | ---: | ---: | ---: |
| Ready for review | D → L | 232.3 s | 103.4 s | -55.5% | 0.01 ms |
| Ready for review | L → D | 93.0 s | 47.9 s | -48.5% | 0.01 ms |
| Blocked | L → D | 90.4 s | 449.3 s | +397.2% | 0.02 ms |
| Blocked | D → L | 52.7 s | 112.2 s | +112.7% | 0.01 ms |

- D is deterministic and L is LangGraph. Each pair uses fresh run roots. The percentage uses monotonic elapsed time from process launch to exit.
- The SDK column measures the wait when the graph can dispatch. The receipt also records full SDK loading time, input admission and command durations.
- Both modes agreed on the verdicts. The Node suite passed 16 tests, including pilot mismatch refusal and receipt parity.

- The slowest evaluation spent 237.4 s checking the source snapshot and 78.9 s checking payload integrity. Both checks are shared.
- 2 of 4 pairs stayed within 5% on this host. Representative hosts and recovery timing remain open.

- [Verified startup and cost receipt](evidence/verified-sdk-startup-cost.json)

<a id="blocked-common-checks"></a>

## Common checks on BLOCKED

Two fresh pairs used the same sealed BLOCKED dossier in opposite coordinator order. The expected blocker was `DIFF_SCOPE`.

```mermaid
flowchart LR
    D["Deterministic"] -->|dispatches| E["Common evaluator"]
    L["LangGraph"] -->|dispatches| E
    E -->|checks| P["Payload path, size and SHA-256"]
    P -->|then verifies| S["Source path, SHA-256 and inventory"]
    S -->|feeds| V["Remaining checks and verdict"]
```

<details>
<summary><strong>Legend — common evaluator</strong></summary>

- Payload and source verification admit at most four concurrent file checks per phase. Paths are validated before reads.
- Payload keeps the earliest failure in manifest order. Source collects the file diagnostics in that order. The independent inventory checks remain part of the evaluator.
- The 5% limit uses the full elapsed time of each pair. The individual check timings in the receipt show what happened inside the common evaluator.

</details>

| Coordinator order | Deterministic | LangGraph | Difference | Within 5% |
| --- | ---: | ---: | ---: | --- |
| D → L | 143.8 s | 148.2 s | +3.1% | Yes |
| L → D | 48.1 s | 81.8 s | +70.2% | No |

| Pair and mode | Payload integrity | Source snapshot |
| --- | ---: | ---: |
| 1 · Deterministic | 4.2 s | 15.6 s |
| 1 · LangGraph | 2.4 s | 12.2 s |
| 2 · Deterministic | 0.6 s | 2.9 s |
| 2 · LangGraph | 1.9 s | 6.4 s |

- The reversed pair’s common evaluation took 38.9 s under LangGraph and 19.8 s under the deterministic coordinator. The earlier evidence-admission stage took 17.8 s and 10.3 s, respectively.
- 1 of 2 pairs stayed within 5% on this host. Representative hosts and median recovery cost remain open.

- [BLOCKED common-checks receipt](evidence/blocked-common-checks.json)
