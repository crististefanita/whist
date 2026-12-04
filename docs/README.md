# Whist Lab documentation

## Overview

The documentation explains the rules, the architecture of the AI players and how we develop and verify them.
Each area has one introductory README and supporting guides with explicit owners and sources.


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Question["Question or change"] -->|routes| Game["Game and engine"]
    Question -->|routes| AI["AI and learning"]
    Question -->|routes| Platform["Platform and<br/>release"]
    Game -->|verify through| Proof["Tests and reporting"]
    AI -->|verify through| Proof
    Platform -->|verify through| Proof
```

<details>
<summary><strong>Legend — ownership and verification boundary</strong></summary>

- This is a reading map, not a build graph.
- Choose the area that owns the contract, inspect its code and use the test and evidence layer that observes the change; governance and feedback maintain the resulting contract and remaining gaps.

</details>

## Documentation areas

| Area | Main question |
|---|---|
| [Game](game/README.md) | What are the rules, variants, difficulty levels and scoring data? |
| [AI players](ai/README.md) | How do players turn the information they are allowed to see into a decision? |
| [Offline learning](learning/README.md) | How do we use the corpus, comparisons and holdout evaluation? |
| [Testing](testing/README.md) | Which test layer, collection and oracle verify the change? [Module × level matrix](testing/ATF_TestingGuide.md#detailed-module--test-level-matrix). |
| [Reporting](testing/reporting/README.md) | How do we retain results and verify that they were published? |
| [Platform](platform/README.md) | How do we integrate binary libraries, deliver Android and verify the local iOS adapter? |
| [Governance](governance/README.md) | How do we maintain the quality of code, documentation and changes? |
| [Feedback](feedback/README.md) | Which gaps or qualifications remain open, and who owns them? |

## Common workflows

- For a game rule, check the variant profile, the engine, the independent component test and the bilingual help.
- For an AI policy, check [how it is built and improved](learning/ATF_PolicyEvolution.md), the allowed observation, the decision model, the local regression and the evaluation protocol.
- For another game, check the [transfer inventory and domain acceptance](learning/ATF_GameTransfer.md), the independent oracle, the adapter and the components before training.
- For an Android change, identify the app and check the components, the on-device scenario and the captures of the same state.
- For a reorganization, check the document owner, the references in code and documentation, and then governance.

## Sources and boundaries

| Document | Owns | Reading path |
|---|---|---|
| [Project README](../README.md) | Product access, architecture and module responsibilities | Start here; follow the module or area link. |
| Area README | The area boundary and its guide map | Choose the mechanism that owns the question. |
| Mechanism guide | Contracts, configuration, verification and explicit limits | Follow links to current code and tests. |
| [Feedback index](feedback/README.md) | Open gaps and observable closure criteria | Promote completed rules into the owning guide. |

[Documentation practices](governance/ATF_Documentation.md) govern this hierarchy and schematic legends. Execution results and editorial scores belong to the audit, with delivered evidence indexed under `release/`.
