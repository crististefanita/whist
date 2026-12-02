# Feedback Whist Lab

## Overview

This register groups the gaps, research limits and qualifications still required.
Stable contracts belong to thematic guidelines; each criterion remains open until the required level is verified.

## Active registers

[Active release dossier](../../release/README.md) holds the qualified APK and evidence. Intermediate candidates stay in external staging; [release qualification](../testing/ATF_ReleaseQualification.md) controls replacement of the active dossier.

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Inference, estimates, policy qualification on new data, and remaining laboratory volume/recovery limits. |
| [iOS](ATF_iOS.md) | Local native adapter, Android feature/display parity and shared conformance acceptance. |
| [Android](ATF_Android.md) | Full history, persistence, geometry, location and accessibility. |
| [Shared interface](ATF_CardUi_Extraction.md) | Boundaries between reusable presentation and the Whist adapter: menu, profile, table, history and animation. |
| [Browser](ATF_UiBrowser.md) | Responsive viewport, menu typography and parity with APKs for the shared Edge and Chrome adapter. |
| [Reporting](ATF_Reporting.md) | Autonomy, original comparisons, renderer allocation and cost beyond the admitted consumer-input profiles. |
| [Governance](ATF_Governance.md) | Reusable API, explicit perimeter and code cohesion. |
| [Local infrastructure](ATF_TestInfrastructure.md) | Kit concurrency, configuration isolation and API-validation cost. |
| [Whist Achievements](ATF_Achievements.md) | Restoring the status of the Android screen and calibration with human players. |

## Prioritized ToDos

- The 1–100 score expresses priority within each track, not quality or completion percentage.
- Offline work packages have bounded component/governance criteria; acceptance and research gates retain their device, consumer, library or fresh-data requirements.
- Each ID is unique across tracks and links to its owning register.

- Select explicit IDs before an iteration and name them in the final audit and reply.
- A qualified subcriterion does not close its parent gate; remove only completed criteria and state the remaining boundary.
- The index prioritizes work from the thematic registers; its row count is not a count of completed iterations.
- The tables define the active inventory; a passing structural check does not close a device acceptance or research gate.

### Offline work packages

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| RAG-36 | P2 | 84 | Admit mixed per-control proof bundles independently by production, test, runtime and shared-dependency closure. [Register](ATF_Governance.md#qualification-of-claims-and-launchers) |
| LAB-02 | P2 | 82 | Qualify complete corpus validation, copy, publication and recovery on an independently chosen archive at a declared size and resource budget. [Register](ATF_Ai.md#autonomous-laboratory-verification) |

### Acceptance and research gates

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Qualify active-actor visibility, fixed geometry and accessible hands through bidding, play and AutoGame for 3–6 players, both languages and enlarged text. [Register](ATF_Android.md) |
| AI-01 | P1 | 91 | Calibrate Hard inference at 2–8 cards on independent fresh lots; qualify posterior interpretation and playing-strength gains separately. [Register](ATF_Ai.md) |
| UI-04 | P1 | 90 | Qualify mounted Whist bindings, native font visibility and late-owner repaint on an identified renderer. [Register](ATF_CardUi_Extraction.md#ui-three-module-plan) |
| ACH-01 | P1 | 90 | Qualify APK recreation, scroll restoration and notification resumption before and after acknowledgement. [Register](ATF_Achievements.md) |
| RPT-03 | P1 | 90 | Qualify isolated library render/navigation peaks, generic copy reduction and consumer-process recovery beyond the bounded consumer-input profile. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | Qualify native-calibrated sizing and same-device APK/browser continuity; score history remains the sole vertical-scroll exception. [Register](ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](ATF_Android.md) |
| UI-01 | P1 | 86 | Qualify consumer APK headers, player boxes, notifications and Unicode name entry. [Register](ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| UI-02 | P2 | 84 | Qualify shared result-action roles and consumer APK scrolling in both languages with enlarged text. [Register](ATF_CardUi_Extraction.md#result-action-acceptance) |
| RAG-21 | P2 | 84 | Implement an optional LangGraph shadow pilot and compare graph parity, idempotent recovery and coordination overhead with the deterministic runner. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| AI-02 | P2 | 82 | Measure zero-target opportunities, conversions to 500, ranking impact and warmed-up per-seat latency on independent natural and controlled batches. [Register](ATF_Ai.md#playing-for-zero) |
| WEB-07 | P2 | 79 | Qualify settings, resume, Play again and history in APK and Chrome on the same Android, both languages and enlarged text. [Register](ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-11 | P2 | 78 | Qualify all rank/suit glyphs and access to all 17 cards in Android Chrome with enlarged text. [Register](ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-15 | P2 | 77 | Complete remaining consumer adoption checks with identical runtime/test JAR hashes and game-specific adapters. [Register](ATF_UiBrowser.md#shared-package-adoption) |

## Change ownership

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    ISSUE["Locked gap"] -->|assigns| OWNER["Owner"]
    OWNER -->|define| CRITERION["Criterion and level"]
    CRITERION -->|checks| CHECK["Reproducible result"]
    CHECK -->|promote the rule in| CONTRACT["Owning document"]
```

<details>
<summary>Legend: Closure of criteria</summary>

- Each criterion states required behavior, its source and verification level.
- Stable rules belong in the owning document; concrete results and investigation material stay in the external audit.

</details>

Core, Reporting, Console and Mock are consumed as pinned JAR/POM pairs. This project verifies the contracts it uses, pair provenance, local integration and observed limits; coordinates and hashes define binary identity.
[Whist editorial guide](../governance/ATF_Documentation.md) defines documentation rules and local verification.

## Closure and promotion

- Distinguish demonstrated defects, missing qualification and research hypotheses.
- Check the nominal case, relevant rejection cases and source identity before closure.
- Move stable rules into their owning guide and remove only demonstrated closure criteria.
- Each open item has one owning register; READMEs explain the mechanism and link to that criterion.
- Keep the technical checks active until their explicit reconciliation.
- Update references after consolidation; moving a directory does not prove a behavior fix.

## Joint contract of autonomy

Reports must remain readable and auditable without a runner, additional JARs or auxiliary files. HTML retains context, comparisons and inline captures; consumers verify this contract through [reporting feedback](ATF_Reporting.md).

## Common test support

The Kit is consumed as a pinned JAR/POM pair. Local tests verify integration, lifecycle, concurrency and invocation propagation; library results do not replace Android-adapter or product-suite qualification.
