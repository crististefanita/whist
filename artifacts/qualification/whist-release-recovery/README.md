# Release recovery parity on Windows

## Overview

The evidence uses a genuine ready dossier and a controlled blocked variant of Whist 0.34.0. It covers recovery parity, uninterrupted cost, SDK loading and the wait before dispatch.

## Evidence

Each coordinator resumes after the sealed evaluation and runs final Java verification once. A repeated completed run preserves the admitted receipts and dispatches no stages. The receipt binds the inputs, the two verdicts, the accepted report and JUnit identities, and the observed timings.

- [Recovery parity receipt](evidence/qualification.json)
- [Recovery contract and adoption criteria](../../../docs/testing/execution/ATF_QualificationExecution.md#adoption-criteria)
- [Separate-process baseline](#post-evaluation-process-recovery)
- [Final Java verification](#final-java-verification)
- [SDK-overlap study](#resume-sdk-overlap)

<a id="final-java-verification"></a>

## Final Java verification

The release launcher sends the requested plan to the Java verifier. The verifier compares its bytes with the plan sealed in the advisory verdict and rechecks the candidate manifest and verdict boundary.

```mermaid
flowchart LR
    P["Requested plan"] -->|matches sealed bytes| G["Java final verifier"]
    D["Candidate manifest"] -->|binds the candidate| G
    V["Advisory verdict and sealed plan"] -->|supplies the recorded result| G
    G -->|emits verified READY or BLOCKED| H["Advisory receipt"]
    G -->|refuses an altered input| X["Verification stops"]
```

<details>
<summary><strong>Legend — final verification</strong></summary>

- Both valid verdict statuses produce a read-only receipt. The release owner retains authority to promote, sign or publish.
- An equivalent plan copy matches by bytes. A different plan or a changed lifecycle effect is refused.
- The original verdicts and dossier are preserved alongside the fresh verifier outputs.

</details>

- [Final verifier receipt](evidence/final-plan-verification.json)

The earlier studies below retain their original comparison thresholds and timings. Their measurements document the conditions of each experiment.

<a id="uninterrupted-cost"></a>

## Uninterrupted cost on Windows

One Windows host ran each sealed dossier end to end through both coordinators. Both modes executed the same three stages once and agreed on the verdict.

| Dossier | Deterministic | LangGraph | Change vs. deterministic | Within 5% |
| --- | ---: | ---: | ---: | --- |
| Ready for review | 647.7 s | 749.8 s | +15.8% | No |
| Blocked (`DIFF_SCOPE`) | 167.0 s | 405.0 s | +142.5% | No |

- The table uses monotonic elapsed time. The receipt also records input admission, each stage and the separately observed UTC sequence.
- The first run included cold filesystem access and a verifier diagnostic.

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
- 2 of 4 pairs stayed within 5% on this host.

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
- 1 of 2 pairs stayed within 5% on this host.

- [BLOCKED common-checks receipt](evidence/blocked-common-checks.json)

<a id="blocked-admission-evaluation"></a>

## BLOCKED admission and evaluation

A complete BLOCKED run warmed the sealed dossier before two measured pairs. The measured order alternated the coordinators, with a fresh run directory each time.

```mermaid
flowchart LR
    M["Sealed dossier"] -->|declares| J["Java admission"]
    J -->|seals| A["Admitted evidence"]
    A -->|feeds| E["Node evaluation"]
    E -->|produces| V["Advisory verdict"]
    V -->|submits| C["Canonical Java verification"]
```

<details>
<summary><strong>Legend — admission and evaluation</strong></summary>

- Admission streams declared files through up to four readers. It validates paths, counts bytes, checks SHA-256 and reports failures in manifest order.
- Evaluation reads independent component receipts concurrently and preserves every source binding and citation used by the verdict.
- The 5% limit compares elapsed time across the complete measured flows. The warm-up and individual stages have their own records.

</details>

| Coordinator order | Deterministic | LangGraph | Difference | Within 5% |
| --- | ---: | ---: | ---: | --- |
| D → L | 430.5 s | 143.2 s | -66.74% | Yes |
| L → D | 79.4 s | 118.7 s | +49.52% | No |

| Pair and mode | Evidence admission | Evaluation | Verdict verification |
| --- | ---: | ---: | ---: |
| 1 · Deterministic | 44.5 s | 242.9 s | 22.7 s |
| 1 · LangGraph | 26.4 s | 57.5 s | 13.7 s |
| 2 · Deterministic | 12.5 s | 38.2 s | 10.9 s |
| 2 · LangGraph | 17.3 s | 56.6 s | 21.7 s |

One pair stayed within 5%.

- [Admission and evaluation receipt](evidence/blocked-admission-evaluation.json)

<a id="blocked-reverse-order-cost"></a>

## Reverse-order cost on BLOCKED

The sealed BLOCKED dossier completed one warm-up per mode before the reverse pair and forward control on one Windows host.

```mermaid
flowchart LR
    D["Deterministic"] -->|dispatches| A["Evidence admission"]
    L["LangGraph"] -->|dispatches| A
    A -->|passes bound inputs| E["Node evaluation"]
    E -->|submits verdict| V["Java verdict verification"]
```

<details>
<summary><strong>Legend — coordinator order and shared stages</strong></summary>

- D is the deterministic coordinator and L is LangGraph. Each timed run executes the three stages in a new run directory.
- Evaluation batches pinned Git objects by edition. Java parses and hashes the same bytes for the verdict and candidate manifest.
- The 5% limit uses the full elapsed time of each pair. The per-stage differences explain the result and the two warm-ups are recorded separately.

</details>

| Order | Deterministic | LangGraph | Difference | Within 5% |
| --- | ---: | ---: | ---: | --- |
| L → D | 55.4 s | 89.1 s | +60.77% | No |
| D → L | 39.0 s | 41.5 s | +6.44% | No |

Stage differences use LangGraph elapsed time minus deterministic elapsed time.

| Order | Input binding | Evidence admission | Evaluation | Verdict verification | Remaining time |
| --- | ---: | ---: | ---: | ---: | ---: |
| L → D | +3.1 s | +3.8 s | +25.8 s | +2.4 s | -1.5 s |
| D → L | +2.1 s | -0.0 s | +0.8 s | -0.4 s | +0.1 s |

0 of 2 pairs stayed within 5%. The verdict remained BLOCKED with DIFF_SCOPE.

- [Reverse-order cost and stage receipts](evidence/blocked-reverse-order-cost.json)

<a id="blocked-common-evaluator-variation"></a>

## Common evaluator variation on BLOCKED

A complete warm-up per mode preceded reverse, forward and reverse-repeat runs against the same sealed BLOCKED dossier on one Windows host.

```mermaid
flowchart LR
    D["Deterministic"] -->|dispatches| E["Node evaluator"]
    L["LangGraph"] -->|dispatches| E
    E -->|binds evidence| B["Component source binding"]
    B -->|verifies current catalog| C["Governance catalog"]
```

<details>
<summary><strong>Legend — whole flow and nested catalog check</strong></summary>

- The catalog is inventoried independently. Up to four readers validate paths and stream SHA-256. The earliest failure follows receipt order.
- Catalog timing is part of component source binding. The elapsed time of the entire flow decides the 5% threshold.
- Adjacent runs in the same mode show variation on this host. The measurement retains both coordinator orders and both reverse pairs.

</details>

| Coordinator order | Deterministic | LangGraph | Difference | Catalog D / L | Within 5% |
| --- | ---: | ---: | ---: | ---: | --- |
| L → D | 192.8 s | 282.9 s | +46.72% | 22.2 s / 15.2 s | No |
| D → L | 136.7 s | 193.2 s | +41.34% | 12.0 s / 6.6 s | No |
| L → D again | 115.5 s | 119.0 s | +3.04% | 4.0 s / 2.8 s | Yes |

Same-mode differences compare the later run with the preceding run.

| Adjacent mode | Full elapsed change | Evaluation change | Catalog change |
| --- | ---: | ---: | ---: |
| Deterministic | -56.1 s | -60.0 s | -10.2 s |
| LangGraph | -74.2 s | -3.2 s | -3.7 s |

1 of 3 pairs stayed within 5%. The verdict remained BLOCKED with DIFF_SCOPE.

- [Common evaluator variation and full-flow receipt](evidence/blocked-common-evaluator-variation.json)

<a id="blocked-repeated-source-evaluation"></a>

## Repeated source evaluation on BLOCKED

Reverse, forward and reverse-repeat pairs used the same sealed dossier after a complete warm-up in each mode on one Windows host.

```mermaid
flowchart LR
    D["Deterministic"] -->|binds| I["Input binding"]
    L["LangGraph"] -->|binds| I
    I -->|supplies the dossier| E["Common evaluator"]
    E -->|verifies source| S["Source snapshot"]
    S -->|supplies the verified snapshot| C["Diff classification"]
```

<details>
<summary><strong>Legend — source binding and evaluation</strong></summary>

- D is the deterministic mode and L is LangGraph. Input binding hashes candidate and source separately with 256 KiB read blocks.
- The snapshot records separate manifest, file validation and independent inventory intervals. Classification reuses one computation for the same source pair within a diff and preserves each group decision.
- The 5% limit uses the complete elapsed time. The shared phases and same-mode comparisons explain variation within this series.

</details>

| Order | Full D | Full L | Difference | Evaluator D / L | Within 5% |
| --- | ---: | ---: | ---: | ---: | --- |
| L → D | 131.0 s | 264.6 s | +102.02% | 57.4 s / 103.8 s | No |
| D → L | 105.6 s | 97.7 s | -7.50% | 45.7 s / 40.5 s | Yes |
| L → D again | 79.1 s | 68.5 s | -13.40% | 38.9 s / 31.0 s | Yes |

| First reverse pair | Deterministic | LangGraph |
| --- | ---: | ---: |
| Source manifest | 0.0 s | 0.0 s |
| Source files | 19.2 s | 21.5 s |
| Independent inventory | 0.5 s | 4.0 s |
| Diff scope | 6.1 s | 12.6 s |

Each adjacent change subtracts the preceding run from the later run in the same mode.

| Consecutive mode | Full elapsed change | Evaluator change | Source snapshot change |
| --- | ---: | ---: | ---: |
| Deterministic | -25.3 s | -11.7 s | -8.1 s |
| LangGraph | -29.2 s | -9.5 s | -2.7 s |

2 of 3 pairs stayed within 5%. All runs returned BLOCKED with DIFF_SCOPE.

Android profile cleanup and an anonymous browser check overlapped the first reverse pair. The timings reflect the observed activity on this host.

- [Full elapsed time, shared check timings and verification receipt](evidence/blocked-repeated-source-evaluation.json)

<a id="blocked-input-binding-exclusive"></a>

## Input binding in a reserved window

One Windows host ran the sealed BLOCKED dossier. A complete warm-up in each mode preceded the two reverse pairs and the forward control.

```mermaid
flowchart LR
    D["Deterministic"] -->|binds| B["Input inventories"]
    L["LangGraph"] -->|binds| B
    B -->|reads independently| P["Dossier"]
    B -->|reads independently| S["Source"]
    P -->|supplies file identity| G["Three real stages"]
    S -->|supplies source identity| G
    G -->|completes full timing| W["Pairwise 5% cutoff"]
```

<details>
<summary><strong>Legend — binding and measurement</strong></summary>

- D is deterministic and L is LangGraph. Each inventory has eight readers. Each reader reuses a 256 KiB buffer across files and hashes only the bytes read.
- A single monotonic clock orders the two warm-ups and six measured invocations. Scheduled project activity ended before the sequence. Boundary inventories retain observed background processes.
- Each pair uses the complete time from process launch to exit. Input binding has a separate duration for diagnosis. Every run reached BLOCKED with DIFF_SCOPE.

</details>

| Order | Full D | Full L | Overhead | Input binding D / L |
| --- | ---: | ---: | ---: | ---: |
| L → D | 66.74 s | 73.46 s | +10.07% | 4.35 s / 8.29 s |
| D → L | 53.88 s | 74.28 s | +37.86% | 6.61 s / 4.56 s |
| L → D again | 38.16 s | 39.83 s | +4.38% | 2.69 s / 6.07 s |

- The forward pair had −2.05 s in input binding and +23.47 s in the evaluator.
- Between adjacent LangGraph runs, the evaluator changed by −33.06 s and its source-snapshot phase by −36.32 s.

1 of 3 pairs met the 5% cutoff.

- [Timing receipt and monotonic intervals](evidence/blocked-input-binding-exclusive.json)

<a id="blocked-source-snapshot-exclusive"></a>

## Source snapshot in a reserved window

The same sealed BLOCKED dossier exercises 208 payload files and 1,759 source inputs. One complete warm-up in each mode preceded the two reverse pairs and the forward control on a Windows host.

```mermaid
flowchart LR
    D["Deterministic"] -->|runs the evaluator| M["Source manifest"]
    L["LangGraph"] -->|runs the evaluator| M
    M -->|lists paths and hashes| V["File validation"]
    V -->|precedes separate traversal| I["Independent inventory"]
    I -->|completes source check| S["Source verdict"]
```

<details>
<summary><strong>Legend — source snapshot</strong></summary>

- D is deterministic and L is LangGraph. Native path checks validate every segment, file type and resolved boundary. Four asynchronous readers hash the complete file contents.
- The inventory independently checks coverage. All measured executions run the three real stages and retain BLOCKED with DIFF_SCOPE.
- The full process duration sets the 5% cutoff. A shared monotonic clock records serial execution. Other scheduled project work finished before warm-up.

</details>

| Order | Full D / L | Overhead | File validation D / L | Inventory D / L | Within 5% |
| --- | ---: | ---: | ---: | ---: | ---: |
| L → D | 35.40 s / 79.86 s | +125.62% | 1.56 s / 3.50 s | 0.30 s / 0.43 s | No |
| D → L | 34.90 s / 35.52 s | +1.77% | 1.58 s / 1.57 s | 0.36 s / 0.31 s | Yes |
| L → D again | 34.11 s / 37.39 s | +9.63% | 1.31 s / 1.49 s | 0.28 s / 0.28 s | No |

In the first reverse pair, input binding differed by +12.56 s and the evaluator by +17.50 s. Source file validation contributed +1.93 s within the evaluator.

1 of 3 pairs met the cutoff.

- [Timing receipt and monotonic intervals](evidence/blocked-source-snapshot-exclusive.json)

<a id="blocked-input-binding-recheck"></a>

## Input binding in the repeated reverse run

A single Windows host ran the same sealed BLOCKED dossier. One complete warm-up in each mode preceded the two reverse pairs and the forward control.

```mermaid
flowchart LR
    D["Deterministic"] -->|binds| B["Local project and pilot"]
    L["LangGraph"] -->|binds| B
    B -->|admits separately| P["Dossier inventory"]
    B -->|admits separately| S["Source inventory"]
    P -->|supplies content identity| G["Three real stages"]
    S -->|supplies content identity| G
```

<details>
<summary><strong>Legend — ordered binding and complete timing</strong></summary>

- D is deterministic and L is LangGraph. Each inventory enumerates up to four directories at a time and checks the public snapshot boundary. It reads complete file bytes and preserves the established digest order.
- The quoted 5% cutoff uses the full process duration. Binding and evaluator durations are diagnostic. Parallel spans can overlap within one process.
- A common monotonic clock orders invocations. Other scheduled project work ends before warm-up. The three executable stages preserve BLOCKED with DIFF_SCOPE.

</details>

| Order | Full D / L | Overhead | Input binding D / L | Overhead ≤5% |
| --- | ---: | ---: | ---: | ---: |
| L → D | 41.80 s / 39.48 s | −5.55% | 2.62 s / 4.30 s | Yes |
| D → L | 41.42 s / 38.75 s | −6.44% | 2.58 s / 3.39 s | Yes |
| L → D again | 42.78 s / 36.40 s | −14.92% | 2.39 s / 3.99 s | Yes |

In the first reverse pair, input binding differed by +1.67 s and evaluation by −2.12 s. In the repeated pair, verdict verification differed by −8.98 s.

3 of 3 pairs met the cutoff.

- [Timing receipt and monotonic intervals](evidence/blocked-input-binding-recheck.json)

<a id="post-evaluation-process-recovery"></a>

## Post-evaluation recovery in separate processes

One Windows VM ran three pairs per dossier in alternating coordinator order. The sealed Whist 0.34.0 READY and BLOCKED dossiers retained their original report and JUnit identities.

```mermaid
flowchart LR
    P["First process"] -->|seals admission and evaluation| J["Journal checkpoints 01 and 02"]
    P -->|exits with 75| F["Fresh resume process"]
    J -->|provides the accepted prefix| F
    F -->|dispatches only| V["03 · Java verdict verification"]
    V -->|seals completion| R["Optional replay with zero dispatches"]
```

<details>
<summary><strong>Legend — recovery boundary and clock</strong></summary>

- The first process pauses after evaluation. Its successor reuses both accepted stage receipts, their logs and the original verdict bytes with the same run ID.
- The clock measures the fresh `--resume` process from launch to exit. Warmups, checkpoint creation and completed replays are outside the measured pairs.
- This series compared the deterministic and LangGraph medians for each dossier on the same host and checkpoint boundary. The study used a 20% gain threshold.

</details>

| Dossier | Deterministic median | LangGraph median | Gain | Gain ≥20% |
| --- | ---: | ---: | ---: | --- |
| Ready for review | 13.13 s | 16.14 s | −22.88% | No |
| Blocked (DIFF_SCOPE) | 13.15 s | 15.39 s | −17.02% | No |

Every accepted stage was reused without another dispatch. Four completed replays dispatched zero stages and retained the entire journal.

Measured LangGraph resumes waited 1.41–1.96 s for the SDK before final verification. Completed replays left the SDK unloaded.

- [Paired measurement and sealed journal reference](evidence/paired-process-resume-qualified.json)
- [Paired resume and completion proof](../rag-completion-handoff-recovery/README.md#rag-paired-prefix-and-completion)

<a id="resume-sdk-overlap"></a>

## SDK overlap on a pending resume

After the pilot matches the checkout, a coherent journal with pending work allows LangGraph to load during input inventory. Full input identity and accepted receipts are verified before the next stage can run. A completed replay leaves the SDK unloaded.

```mermaid
flowchart LR
    P["Pilot matched to clean checkout"] -->|opens startup check| J["Journal prefix and pending stage"]
    P -->|starts inventory| I["Candidate and source hashes"]
    J -->|allows speculative import| S["LangGraph SDK"]
    I -->|admit complete input identity| V["Revalidate accepted receipts, logs and verdict"]
    V -->|authorizes pending stage| X["Final verification"]
    S -->|supplies graph after verification| X
```

<details>
<summary><strong>Legend — startup and dispatch</strong></summary>

- The early journal check can start an import. Only the complete bound recovery check can dispatch a command.
- Deterministic runs use the same release commands and the same sealed inputs. Completed replays dispatch zero commands.
- This study used a 20% threshold on the full new process. SDK wait is a separate diagnostic.

</details>

| Dossier | Deterministic median | LangGraph median | Gain | Gain ≥20% |
| --- | ---: | ---: | ---: | --- |
| Ready for review | 11.97 s | 14.33 s | −19.72% | No |
| Blocked (DIFF_SCOPE) | 11.44 s | 15.59 s | −36.24% | No |

SDK wait at dispatch was 0.010–0.012 ms. The previous session recorded 1.41–1.96 s with the same sealed inputs.

The shared final verification had deterministic and LangGraph medians of 8.23 s and 9.29 s on READY, and 7.59 s and 9.54 s on BLOCKED.

The local VM used three pairs per dossier and retained all four zero-dispatch controls. The original reports and JUnit identities were preserved.

- [Paired startup-overlap receipt](evidence/resume-sdk-overlap.json)
- [Separate-process baseline](#post-evaluation-process-recovery)

<a id="sealed-pause-replay"></a>

## Sealed pause replay

The 0.34.0 receipt records the resume stage and the sealed prefix at the time of qualification. [Historical receipt](https://github.com/crististefanita/whist/blob/3643840fc6e3bd0800ef25f89e3ae29500758c78/artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
