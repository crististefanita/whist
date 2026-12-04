# Focused selection for learning

## Overview

Focused selection reduces the volume of analysis in games that bring distinct lessons about bidding and card play. The algorithm, criteria and validators belong to the project; the concrete selection and its results are external data.

## Mechanisms and stage

The selection of data for analysis has distinct mechanisms with explicit status:

| Mechanism | Execution and limit |
|---|---|
| Active corpus | [whist-active-corpus](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs): trace re-scoring, protected origins, rarity-weighted coverage and exchanges with strict progress in the declared budget. |
| Diagnostic examples | [whist-casebook](../../whist-lab-app/ai-lab/tools/corpus/whist-casebook.mjs): selects family gains and regressions, plus contract errors by hand size; the chosen games extract the first eligible observations of the actor by size and type of decision. |
| Sub-set by category | Extension contract without generic selection qualified in the project; requires a parent manifest, explicit criteria and [separate acceptance](../feedback/ATF_Ai.md). |

```mermaid
flowchart LR
    ARCH[Development games] -->|clean| ACTIVE[Active manifest]
    RUN[Development invocations] -->|select reasons| CASE[Casebook]
    ARCH -->|supplies games| CASE
    CASE -->|design| OBS[Public observations]
```

<details>
<summary><strong>Legend: data variety and fairness of decision</strong></summary>

- The curator produces the active corpus, and the casebook consumes separately declared claims and development games.
- Both preserve provenance; the categories and examples extracted are not code coverage and do not label an action as optimal.

</details>

## Diagnostic categories

- The role of policy, the size of the hand and the meaning of the difference between bid and tricks won.
- The position in bid, the table imbalance and individual needs.
- Honor counts, suit voids, sequences and legal actions.
- The consequences for the base points and configured streaks.
- The first observable difference between two policies on the same distribution and the same place.

## Process Invariants

- [Corpus](ATF_Corpus.md) holds the partition, identity, hashes and independent replay before analysis.
- [Atomic tool publication](ATF_Corpus.md#atomic-tool-publication) keeps partial selections private and refuses existing destinations without changing selection criteria.
- [AI components](../testing/components/ATF_AiComponents.md) holds the legal witness, the actor's projection and the justified expectation.
- [Protocol offline](README.md#the-improvement-cycle) holds the freezing, reserved lot and promotion.

The selection for learning and [selection for presentation](../testing/reporting/ATF_Presentation.md) have different purposes. The choice of examples in an HTML does not alter the executed population, active corpus or status of the reserved data.
