# Whist Lab test strategy

<!-- atf-testing-strategy-owner -->

## Overview

Start with the behavior that can fail. The [module × test level matrix](ATF_TestingGuide.md#detailed-module--test-level-matrix) identifies its owner and the lowest level that can prove it. Use the [collection guide](execution/ATF_Collections.md) to select the cases and prerequisites.

## Choice of verification

### Contracts and test levels

| Question | Guide |
|---|---|
| Which module owns the test, and which level is declared? | [Testing guide and detailed matrix](ATF_TestingGuide.md) |
| Which boundary belongs at unit, component, integration or E2E level? | [Test architecture](ATF_Architecture.md) |
| What selection do I run for my change? | [Collections and commands](execution/ATF_Collections.md) |
| How do I justify an AI decision without opponents’ actual hands? | [Components and oracles](components/ATF_AiComponents.md) |
| How do I transfer lessons to another game or a new product? | [Lessons, mocks and adapters](../learning/ATF_PolicyEvolution.md#lessons-to-other-games-and-products) |
| How do I check the rules and score of a game? | [Game verification](components/ATF_Gameplay.md) |

### Execution and qualification

| Question | Guide |
|---|---|
| How do I prepare and control the device? | [Android testing](ATF_Android.md) |
| In what order are release checks and evidence prepared? | [Qualification workflow](ATF_ReleaseQualification.md) |
| How do I stage, compile, resume and reuse a collection? | [Collection execution](execution/ATF_CollectionExecution.md) |
| Which evidence remains valid for a changed release? | [Evidence selection and admission](execution/ATF_ReleaseEvidence.md) |
| Who owns qualification checkpoints and recovery? | [Qualification execution](execution/ATF_QualificationExecution.md) |

### Presentation and evidence

| Question | Guide |
|---|---|
| How do I check geometry, scrolling and captures? | [Screen profiles](reporting/ATF_Display.md) |
| Where do shared presentation and adapter tests belong? | [Core and detailed module × level matrix](ATF_TestingGuide.md#gradle-and-browser-boundaries) |
| What can I check about the display without the emulator? | [Display components](components/ATF_DisplayComponents.md) |
| How do I check the game, geometry and gestures in the browser? | [Adapter and Playwright Components](../platform/ATF_BrowserPresentation.md#verification) |
| How do APK and Web reuse every-seat phase assertions? | [Shared table continuity](components/ATF_TableContinuity.md) |
| How do I audit Gradle components without parallel reports? | [Gradle capture and collections](components/ATF_GradleComponents.md) |

## From property to result

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    CONTRACT["Property"] -->|bounds| LEVEL["Minimum level"]
    LEVEL -->|selects| SUITE["Cases and resources"]
    SUITE -->|checks through| ORACLE["Independent oracle"]
    ORACLE -->|justifies| RESULT["Result and limits"]
```

<details>
<summary><strong>Legend: expectations precede presentation</strong></summary>

- The test derives expectations from a rule, invariant or independent implementation.
- Publication preserves captured results without rerunning the game or oracle.

</details>

A policy change adds [reserved assessment](../learning/README.md) after domain regressions. A change of publication requires [results audit](reporting/ATF_Audit.md), and reorganisation shall be verified by [Governance](../governance/README.md).

For another game, [admission of domain](../learning/ATF_GameTransfer.md) requires confirmed rules, permitted observation and oracle before the first components. The Whist collections and their mock retain the domain for which they were built; the new adapter qualifies for its own states and transitions.

## Common strategy

This guide owns the common test strategy. Area guides explain its application and test READMEs define selections and prerequisites; releases use the same strategy.

| Change | Main verification | Required completion |
|---|---|---|
| Rule, score or persistence | Unit checks for deterministic rules and calculations. Component checks for interactions and negative cases. | Use the smallest reproducible position or checkpoint, including one just before final scoring. |
| Geometry and display | Components for boundaries, intersections, centers and extreme populations. | Native sanity on distinct risk profiles: minimum/maximum hand, table seats and bidding. |
| Navigation or interaction | Component checks with fixtures and shared adapters for state and screen matrices. | One existing short E2E where the real platform transition matters. |
| Serialization and publication | Format contracts, negative evidence and offline replica. | The result identity, the Extent rendering and the availability of fallback shall be qualified separately. |
| Documentation and archiving | Governance, local links and integrity of the evidence moved. | Separately check the published version address and presentation snapshots. |

Components use an oracle independent of the calculation under test. Replay reads an existing trace and preserves its identity; republishing is not a new Android execution.

The selection follows the observable risk. [Display matrix](reporting/ATF_Display.md#minimum-matrix-by-risk) keeps geometric variations in the components and adds Android for font, gestures and actual composition; a new combination is added when it can distinguish a defect.

- **Isolation:** build in TMP and keep intermediate runs in the configured external store; native scenarios require exclusive reservation, an explicit initial state and data restoration.
- **Audit:** bind each verdict to sources, dependencies and executed binaries; checkpoints retain actions, expected/observed values, assertions and captures appropriate to the test level.
- **Rendering:** compare steps, disclosures and images with the trace; distinguish static inspection from actual browser interaction.
- **Limits:** an omitted test, incomplete diagnosis or publication failure remains explicit in the result file; it is not converted into functional PASS.

### Transfer of checks

- Identify the property and inputs that can falsify it.
- Run the matrix on the actual component implementation. Add a negative check for every refusal you transfer.
- Keep the minimal representative transition that genuinely crosses the platform boundary. Play up to two hands and use a legal prepared checkpoint for closing scores, final standings and Play again. [Transfer matrix](ATF_Architecture.md#moving-the-checks-from-e2e-to-components)

## What does it mean checked

| Verdict | Evidence | Limit |
|---|---|---|
| Execution | Actual cases evaluated the contract and relevant refusals, preserving the original cause and cleanup. | A green test does not prove that all its comparisons have been published. |
| Published data | Captured invocations and comparisons remain with their correct owner, including the inputs and observations needed to understand them. | The presence in HTML does not prove that the data are accessible in the report interface. |
| Rendering | HTML identified by hash is checked detached: folding sections, last row, navigation and full image when there is. | The report review does not reexecute the application or the oracle. |

The [audit contract](reporting/ATF_Audit.md) owns these checks. Each run verdict declares its scope; static inspection or a probe of one owner does not qualify the entire interactive tree.

- **Population:** class, method and parameterized invocation identify a case; assertions, checkpoints and played hands are distinct units.
- **Overlap:** running a class individually and through a suite, or publishing the same selection in Extent and fallback, does not add unique cases.
- **Reporting:** component selections and E2E publish aggregate Extent reports on the suite or stated purpose, with comparisons captured during the test. JUnit results and captures are part of the selection audit without replacing the comparison data; unit tests remain a separate category.
- **Closure:** reconcile executed and requested selections; a missing case, an abort or a relevant omission is explained prior to the qualification.

## Results on versions

| Entry point | Responsibility |
|---|---|
| Strategy and matrix | Minimum level, risk selection, owner and acceptance conditions. |
| Test README | Selected classes or suites, prerequisites, controls and interpretation of the result. |
| [Published Android release](../../release/README.md#reading-the-audit) | Candidate APK, qualified component selections, real Android flows and original or reused execution receipts. |
| [Web dossier](../../release/WEB/README.md) | Browser components, short delivery observations and the separate status of platform parity. |
| Live-source run | Results for the tested commit, fixture and adapter. The run receipt identifies its scope independently of the published release. |

A canonical report is an identified selection. Focused suites are declared subsets of primary selection; the same invocation executed through multiple entries is counted once in the single population.

- **Navigation:** component and E2E have distinct entries to canonical HTMLs of the selections.
- **Content:** unit results use JUnit. Component Extent keeps inputs and expected/observed values without screenshots. Short E2E uses inline Base64 captures for the selected observation points. Audit data retains its identity and provenance.
- **Retention:** remove separate copies after data reconciliation and detached-HTML verification. Unique unmigrated data blocks final acceptance and remains explicitly identified.

- **Version:** [Release catalog](../../release/README.md) links results, captures and limits; this guide keeps the generic strategy. History follows [retention policy](../platform/ATF_ReleaseRetention.md).

- **Process:** [delivery index](../../release/index.json) selects the active dossier. The [delivery contract](../platform/ATF_AndroidDelivery.md#folder-of-a-version) owns its structure and publication.

## Shared presentation and test ownership

`card-table-core` carries portable contracts and the bulk of display component combinations. Android and Web adapters own rendering and platform observations; Whist owns legal cases and public projections.

`unitTest` uses JUnit without Extent. Components capture preconditions, fixtures, negative controls and evaluated expected/actual assertions in Extent without continuity pictures. E2E keeps only essential navigation and interaction at one readable viewport, at most two hands, with few inline captures.

[Module map](../../README.md#module-map) · [Executable module × level matrix](ATF_TestingGuide.md#detailed-module--test-level-matrix)
