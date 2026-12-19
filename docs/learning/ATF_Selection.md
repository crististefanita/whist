# Focused selection for learning

## Overview

Focused selection reduces the volume of analysis in games that bring distinct lessons about bidding and card play. The algorithm, criteria and validators belong to the project; the concrete selection and its results are external data.

## Mechanisms and stage

The selection of data for analysis has distinct mechanisms with explicit status:

| Mechanism | Execution and limit |
|---|---|
| Active corpus | [whist-active-corpus](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs): trace re-scoring, protected origins, rarity-weighted coverage and exchanges with strict progress in the declared budget. |
| Diagnostic examples | [whist-casebook](../../whist-lab-app/ai-lab/tools/corpus/whist-casebook.mjs): selects family gains and regressions, plus contract errors by hand size; the chosen games extract the first eligible observations of the actor by size and type of decision. |
| Sub-set by category | The [focus selector](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus-focus.mjs) verifies a subset of a declared development manifest, enforces minimum coverage per lesson and checks it against the evaluation registry. |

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

## Select a subset by category

Supply the SHA-256 of the parent `manifest.json`, the JSON criteria and a fresh output directory. The selector uses the four-player Romanian Whist seed namespace. Each criterion sets `lesson` and `minimumGames`, counted by distinct deal seeds and deduplicated traces.

```text
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs focus <active-folder> <manifest-sha256> <criteria.json> <fresh-output>
```

For example, `{"schemaVersion":1,"criteria":[{"lesson":"independent/2/exact/zero/void","minimumGames":1}]}` asks for one eligible deal matching that lesson.

The selector reads the seed and player count from the sealed parent before opening any game. Regenerate older manifests that lack these fields with the [active corpus curator](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs).

The selector verifies the development inventory and game bytes against the parent. It checks the shared evaluation registry and refuses reserved lots or insufficient coverage before publication. The output preserves selected game bytes and records the parent, criteria and registry hashes and the observed coverage.

[Focus selector qualification](../../release/whist-focus-selection/README.md)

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
