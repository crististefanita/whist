# Focused selection for learning

## Overview

Focused selection reduces the volume of analysis in games that bring distinct lessons about bidding and card play. The algorithm, criteria and validators belong to the project; the concrete selection and its results are external data.

## Mechanisms and stage

| Mechanism | Role |
| --- | --- |
| [Active corpus](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) | Deduplicates traces, preserves protected origins and prioritizes rare lessons within the corpus budget. |
| [Casebook](../../whist-lab-app/ai-lab/tools/corpus/whist-casebook.mjs) | Selects gains, regressions and large bidding errors to illustrate decisions by hand size. |
| [Focused selector](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus-focus.mjs) | Derives a subset of a sealed active corpus that meets the declared lesson minima. |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":36,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    GAMES["Development<br/>games"] -->|feeds curator| ACTIVE["Sealed active<br/>manifest"]
    ACTIVE -->|anchors| FOCUS{"Focused<br/>selector"}
    RULES["Criteria and<br/>registry"] -->|sets bounds for| FOCUS
    FOCUS -->|publishes| SUBSET["Subset and<br/>coverage"]
    FOCUS -->|rejects| REFUSAL["Publication<br/>blocked"]
    GAMES -->|supplies games to| CASE["Casebook"]
    RUNS["Development<br/>runs"] -->|supplies results to| CASE
    CASE -->|extracts| OBS["Public<br/>observations"]
```

<details>
<summary><strong>Legend — data paths and publication</strong></summary>

- The casebook pairs completed development runs with their games and keeps the actor’s public observations for review.
- The criteria set lesson minima. The registry admits development seeds, and the selector publishes only after meeting every minimum.
- The outputs preserve source identity. A case enters the regression suite after its expectation has been verified independently.

</details>

## Select a subset by category

The selector uses the four-player Romanian Whist seed namespace.

| Argument | Contract |
| --- | --- |
| `<active-folder>` | The active development corpus with its sealed `manifest.json`. |
| `<manifest-sha256>` | The SHA-256 of that parent manifest. |
| `criteria.json` | Distinct `lesson` tokens and a positive integer `minimumGames` for each one. |
| `<fresh-output>` | A directory path that does not exist. |

```text
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs focus <active-folder> <manifest-sha256> <criteria.json> <fresh-output>
```

<details>
<summary>Example criterion for one eligible deal</summary>

```json
{
  "schemaVersion": 1,
  "criteria": [{ "lesson": "independent/2/exact/zero/void", "minimumGames": 1 }]
}
```

</details>

### Admission and publication

- Check the parent hash and game bytes. The parent records each seed and player count. Regenerate older manifests with the [active corpus curator](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs).
- Use the evaluation registry to exclude reserved seeds. Count distinct seeds and traces per lesson. Insufficient coverage stops publication.
- Publish the original bytes of the selected games with coverage and the parent, criteria and registry hashes.

[Focus selector qualification](../../artifacts/qualification/whist-focus-selection/README.md)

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
