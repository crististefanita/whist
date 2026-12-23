# Offline learning and evaluation

## Overview

Each candidate is an identified change to bidding or card selection. Before execution, the protocol fixes the evaluated role, sources, opponent families, scoring profile and deals.

[AI lab](../../whist-lab-app/ai-lab/README.md) owns the experimental tools and sources. [Shared launchers](../../scripts/README.md) select configuration and resources for an isolated run.

## Choose a guide

| Question | Guide | Result |
|---|---|---|
| How do I improve a policy? | [Policy evolution](ATF_PolicyEvolution.md) | A focused regression and a candidate with explicit parameter changes. Recalculating hand context preserves accepted parameters. |
| Which games and entries can I use? | [Corpus](ATF_Corpus.md) | A defined partition and verified entry integrity. |
| Which observations are worth keeping? | [Selection](ATF_Selection.md) | Distinct lessons for focused analysis. |
| How do I compare two policies? | [Arena](ATF_Arena.md) | Results paired by deal and seat. |
| Which evaluation ranges have already been exposed? | [Evaluation registry](ATF_EvaluationRegistry.md) | A range check against recorded exposure. |
| What evidence and data should I retain? | [Retention](ATF_Retention.md) | External data with a recorded purpose and origin. |
| What can I transfer to another game? | [Game transfer](ATF_GameTransfer.md) | Reusable contracts and acceptance criteria for the first adapter. |

## Qualification steps

| Step | What to check |
|---|---|
| Diagnostic | A public observation is drawn from a development match. A counterexample must be justified independently of the result recorded. |
| Component | Verify legal moves, remaining contract need, the returned card and counterexamples where the conclusion stops holding. |
| Development | Each pair uses identical deals and seats. Separate results by role, opponent family and hand size. |
| Held-out evaluation | Freeze sources before opening the range; the external registry retains used ranges. |
| Decision | The declared thresholds and the requirement for strict progress shall apply. Neutral and negative results remain available. |

## Interpretation

- The frozen JVM comparison of production Hard and Normal used 64 complete game pairs and seed-clustered uncertainty. It records scores and exact bids separately from probability interpretation. [Scoped strategic evidence](../../artifacts/qualification/hard-normal-strategy-pairs/README.md)
- The additional production JVM comparison covered 48 paired games against a contract-aware opponent, using frozen development schedules and all four seats. [Contract-aware cohort](../../artifacts/qualification/ai-hard-contract-aware-cohort/README.md)

- A seed with rotated seats gives several correlated games.
- Read exact contracts, points and tie-split wins separately.
- Enumerated feasible worlds bound the proof’s domain. A probability additionally requires a distribution model.
- A different choice can change the bids and scores of subsequent hands. The first divergence shall be identified before attributing a gain.

## Reproduction

[Collections Launcher](../../scripts/run-whist-collection.ps1) selects the tournament from the protocol schema and verifies frozen sources. [Command guide](../testing/execution/ATF_Collections.md#frozen-experiments-and-sources) holds the parameters, overlapping modes and actual preconditions.

- Identify an executed copy by its captured source and configuration; a live change does not requalify it retrospectively.
- Reproduction of an old evaluation uses its retained sources and does not create a fresh held-out evaluation.
- [Shared registry](ATF_EvaluationRegistry.md) checks ranges and historical exposure independently of the corpus. Development can replay distributions and the continuation retains identity; neither creates a fresh unexposed evaluation set.

## Stable rules and experimental data

[Rules and configuration of AI](../ai/ATF_RulesConfiguration.md) holds the inventory of the manifests and their executable effect. The code, scheme and parameters are identified; games, concrete selections and results belong to the external repository.

[Corpus contract](ATF_Corpus.md) defines the format and partitions, and [retention](ATF_Retention.md) defines the preservation of origin. Renaming or relocating a selection does not make exposed data unexposed again.

## The improvement cycle

[The procedure for evolution](ATF_PolicyEvolution.md) holds the steps and exit criteria. This map guides the reading; the arena, components and collections have specialized contracts.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    DIAG["Development<br/>Diagnosis"] -->|formulate| RULE["General rule"]
    RULE -->|checks| TEST["Independent<br/>component"]
    TEST -->|qualifies| FREEZE["Frozen candidate"]
    FREEZE -->|compare| HELD["Reserved evaluation<br/>set"]
    HELD -->|Inform| REVIEW["Promotion review"]
```

<details>
<summary><strong>Legend: protocol precedes evaluation</strong></summary>

- The roles, opponents, score, distributions, budgets and criteria are declared before the reserved lot.
- The result informs promotion without retrospectively changing the candidate or thresholds.

</details>

For first improvement, follow [focused diagnosis and regression](ATF_PolicyEvolution.md#from-a-game-to-a-focused-question), then [comparison of games](ATF_PolicyEvolution.md#how-do-we-compare-games) and [promotion](ATF_PolicyEvolution.md#when-we-promote). The protocol shall be established prior to the reserved assessment.

A defeat locates analysis without demonstrating a mistake on its own. Full hands are admitted to post-game audit, while policy remains limited to [permitted observation](../ai/ATF_DecisionModel.md#contract-of-a-decision).

[Arena](ATF_Arena.md) · [Components AI](../testing/components/ATF_AiComponents.md) · [Commands](../testing/execution/ATF_Collections.md)
