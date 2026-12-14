# Feedback Whist Lab

## Overview

This register groups the gaps, research limits and qualifications still required.
Stable contracts belong to thematic guidelines; each criterion remains open until the required level is verified.

## Active registers

[Active release dossier](../../release/README.md) holds the qualified APK and evidence. Intermediate candidates stay in external staging; [release qualification](../testing/ATF_ReleaseQualification.md) controls replacement of the active dossier.

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Inference, estimates, policy qualification on new data, and remaining laboratory volume/recovery limits. |
| [iOS](platform/ATF_iOS.md) | Local native adapter, Android feature/display parity and shared conformance acceptance. |
| [Android](platform/ATF_Android.md) | Full history, persistence, geometry, location and accessibility. |
| [Shared interface](platform/ATF_CardUi_Extraction.md) | Boundaries between reusable presentation and the Whist adapter: menu, profile, table, history and animation. |
| [Browser](platform/ATF_UiBrowser.md) | Responsive viewport, menu typography and parity with APKs for the shared Edge and Chrome adapter. |
| [Reporting](ATF_Reporting.md) | Autonomy, original comparisons, renderer allocation and cost beyond the admitted consumer-input profiles. |
| [Governance](ATF_Governance.md) | Reusable API, explicit perimeter and code cohesion. |
| [Local infrastructure](ATF_TestInfrastructure.md) | Kit concurrency, API-validation cost and executable product documentation. |
| [Whist Achievements](ATF_Achievements.md) | Restoring the status of the Android screen and calibration with human players. |

## Prioritized ToDos

- Scores from 1–100 express priority, not quality or completion percentage.
- Offline work packages and acceptance/research gates keep their own owner, verification level and closure criterion.
- Select named IDs before work; remove only criteria demonstrated at their required level, preserving original evidence.
- IDs are unique across tracks. The linked registers hold the gaps; these tables prioritize them rather than counting iterations.

### Acceptance and research gates

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Qualify active-actor visibility, fixed geometry and accessible hands through bidding, play and AutoGame for 3–6 players, both languages and enlarged text. [Register](platform/ATF_Android.md) |
| WEB-07 | P1 | 92 | Qualify settings, resume, Play again and history in APK and Chrome on the same Android, both languages and enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| AI-01 | P1 | 91 | Calibrate Hard inference at 2–8 cards on independent fresh lots; qualify posterior interpretation and playing-strength gains separately. [Register](ATF_Ai.md) |
| RPT-03 | P1 | 90 | Qualify isolated library render/navigation peaks, generic copy reduction and consumer-process recovery beyond the bounded consumer-input profile. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | Qualify native-calibrated sizing and same-device APK/browser continuity; score history remains the sole vertical-scroll exception. [Register](platform/ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](platform/ATF_Android.md) |
| UI-01 | P1 | 86 | Qualify consumer APK headers, player boxes, notifications and Unicode name entry. [Register](platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| UI-02 | P2 | 84 | Qualify shared result-action roles and consumer APK scrolling in both languages with enlarged text. [Register](platform/ATF_CardUi_Extraction.md#result-action-acceptance) |
| RAG-21 | P2 | 84 | Extend qualification beyond the Windows verdict pilot and verify production recovery thresholds on paired runs across representative hosts. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| AI-02 | P2 | 82 | Measure zero-target opportunities, conversions to 500, ranking impact and warmed-up per-seat latency on independent natural and controlled batches. [Register](ATF_Ai.md#playing-for-zero) |
| WEB-11 | P2 | 78 | Qualify all rank/suit glyphs and access to all 17 cards in Android Chrome with enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-15 | P2 | 77 | Complete remaining consumer adoption checks with identical runtime/test JAR hashes and game-specific adapters. [Register](platform/ATF_UiBrowser.md#shared-package-adoption) |

## Verified progress in 0.30.3

| Criterion | Progress |
|---|---|
| RAG-21 | A correction review binds the checkpoint, original report and corrected inventory. Selection covers the corrected method, affected readers and outcomes other than PASS. [Recovery rule](../testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction) |
| OPS-02 | The 0.30.2 archive binds provenance per collection. Recovery checks the collection receipt against its checkpoint. [Infrastructure](ATF_TestInfrastructure.md#ops-02-preserve-component-evidence-across-continuation) |

Documentation carried 174 invocations from 0.30.2 and executed 36. After the correction it retained 194 results and executed 16. The qualification carried 13 complete collections from 0.30.2. [Evidence](../../release/0.30.3/reports/README.md)

The CRLF correction stopped an incomplete attempt. Qualification executed 99 PASS invocations from that attempt again. [Attempt comparison](../../release/0.30.3/reports/diagnostics/superseded-draft.json)

OPS-02 remains open for readers with broad input scopes. The orchestration corpus check was selected by recovery changes. Its fixture inputs can be declared directly. [Observed scope](../../release/0.30.3/reports/diagnostics/handoff-draft-review.json)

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
<summary><strong>Legend: Closure of criteria</strong></summary>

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
