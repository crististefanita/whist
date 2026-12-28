# Whist Lab documentation

## Overview

The documentation connects the rules of Whist, the AI policies and the evidence used to verify changes. Each area README leads to the guide that owns the contract.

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

- Find the area that owns the changed behavior.
- Follow its guide to the code, test level and evidence.

</details>

## Documentation areas

| Area | Main question |
|---|---|
| [Game](game/README.md) | What are the rules, variants, difficulty levels and scoring data? |
| [AI players](ai/README.md) | How do players turn the information they are allowed to see into a decision? |
| [Offline learning](learning/README.md) | How do we use the corpus, comparisons and holdout evaluation? |
| [Testing](testing/README.md) | Which test layer, collection and oracle verify the change? [Module × level matrix](testing/ATF_TestingStrategy.md#detailed-module--test-level-matrix). |
| [Reporting](testing/reporting/README.md) | How do we retain results and verify that they were published? |
| [Platform](platform/README.md) | How do we integrate binary libraries, deliver Android and verify the local iOS adapter? |
| [Governance](governance/README.md) | How do we maintain the quality of code, documentation and changes? |
| [Feedback](feedback/README.md) | Which gaps or qualifications remain open, and who owns them? |

## Common workflows

| What changed | Start with | What to verify |
|---|---|---|
| A game rule | [Rules and variants](game/README.md) | Check the variant profile, engine, independent test and bilingual help. [Capability evidence](testing/ATF_TestingStrategy.md#capability-evidence) |
| An AI policy | [Policy evolution](learning/ATF_PolicyEvolution.md) | Check the allowed observation, decision model, local regression and evaluation protocol. |
| A game adapter | [Game transfer](learning/ATF_GameTransfer.md) | Verify the domain contract, adapter and independent oracle before training. |
| An Android flow | [Android verification](testing/ATF_Android.md) | Identify the APK and compare component and device evidence on the same game state. |
| A release candidate | [Release qualification](testing/ATF_ReleaseQualification.md) | Check the pinned inputs, evidence and verdict. [LangGraph recovery pilot](testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery) |
| A documentation change | [Documentation governance](governance/ATF_Documentation.md) | Confirm the owner, links and both language editions. |

## Sources and boundaries

| Document | Owns | Reading path |
|---|---|---|
| [Project README](../README.md) | Product access, architecture and module responsibilities | Start here; follow the module or area link. |
| Area README | The area boundary and its guide map | Choose the mechanism that owns the question. |
| Mechanism guide | Contracts, configuration, verification and explicit limits | Follow links to current code and tests. |
| [Feedback index](feedback/README.md) | Open gaps and observable closure criteria | Promote completed rules into the owning guide. |

[Documentation practices](governance/ATF_Documentation.md) govern this hierarchy and schematic legends. Execution results and editorial scores belong to the audit, with delivered evidence indexed under `artifacts/`.
