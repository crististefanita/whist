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

### Latest verified component slices — 2026-11-29

- **AI-02:** paired-match output now records per-seat policy-search nanoseconds separately for control and zero-enabled play, with execution order counterbalanced by seed parity. A fresh natural 16-match component sample passed both schedules, 3–6 seats and streak bonuses on/off; it observed 0 exact-zero conversions in 72 seat outcomes. This validates the metric/order contract, not conversion rates, ranking impact or representative latency; warm-up and larger batches remain open.
- **WEB-11:** the shared card-face component now checks text-presentation output for all 52 rank/suit combinations in both hand and compact-table forms. The 17-card Android Chrome rendering check remains open.

These are verified advances within two existing priorities, not closed priorities. Keep their scores and open-gate count unchanged until the registered acceptance criteria pass.

- Select explicit IDs before an iteration and name them in the final audit and reply.
- A qualified subcriterion does not close its parent gate; remove only completed criteria and state the remaining boundary.
- The index prioritizes work from the thematic registers; its row count is not a count of completed iterations.
- This revision has three offline work packages and sixteen aggregate acceptance or research gates.

### Offline work packages

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| GOV-07 | P1 | 94 | Reconcile executable editions, including the Maven module inventory, while preserving explicit locale identities; run the affected controls in both editions. Localized prose parity does not qualify different code. [Register](ATF_Governance.md#gov-edition-code-parity--keep-language-editions-on-the-same-executable-contract) |
| RAG-36 | P2 | 84 | Batch admission now compares every receipt's control ID, base, commit and protected-diff digest with the exact reviewed plan, then rechecks the complete plan before promotion. Negative coverage rejects an identity change even when control IDs stay unchanged. Mixed per-control proof-bundle reuse remains open until production, test, runtime and shared-dependency closures can be admitted independently. [Register](ATF_Governance.md#qualification-of-claims-and-launchers) |
| LAB-02 | P2 | 82 | The production curator's generated-archive scale and hard-stop recovery remain qualified. A new composer component now stops the real paired-batch writer during staged invocation copy, refuses a concurrent writer, verifies the original claim and all 4 invocation/8 game hashes, then recovers 4 pairs. Qualification against a retained external historical archive remains open; fixtures are generated and temporary. [Register](ATF_Ai.md#autonomous-laboratory-verification) |

### Acceptance and research gates

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Qualify the bundled shared interface on iOS: table/card geometry, actor/collection, menus, profile, achievements, rankings and history markings. Implementation reuses the complete renderer; paired native visual and lifecycle acceptance remains open. [Register](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Run the shared checkpoint/action comparisons in the real WebKit Worker and retain native outcomes, then qualify a paired Android/iPhone rendering and local-resume sample. Host success does not replace native execution or equal suite coverage. [Register](ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Qualify the active actor, stable geometry and visible hand in bidding, play and AutoGame on the APK, for 3–6 players, RO/EN and enlarged text. [Register](ATF_Android.md) |
| AI-01 | P1 | 91 | Calibrate Hard inference at 2–8 cards on fresh lots; atomic sample admission and finite-model frequency oracles do not establish posterior calibration or playing-strength gains. [Register](ATF_Ai.md) |
| UI-04 | P1 | 90 | Qualify mounted Whist bindings, native font visibility and late-owner repaint on an identified renderer; controlled binding components remain separate from glyph acceptance. [Register](ATF_CardUi_Extraction.md#ui-three-module-plan) |
| ACH-01 | P1 | 90 | Common components now cover snapshot bounds, stable-key selection across rebuilt RO/EN rows, stale-key clearing and the activity-owner Bundle round trip. Remaining: native APK recreation/scroll acceptance and notification resumption before and after acknowledgement. [Register](ATF_Achievements.md) |
| RPT-03 | P1 | 90 | The consumer component now qualifies independent comparison, body, failure and inline-capture volumes plus a combined envelope under a fixed heap and artifact guard. It retains every deliberate failure, full body and declared capture. Isolated library render/navigation peaks, generic copy reduction and consumer-process recovery remain open. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | The screenshot-free continuity component checks successive 8-, 5- and 1-card deals for 3–6 seats, stable board/card anchors and one-unit drift; it also rejects AI-owned card deposits as authority to recenter the human hand. Native-calibrated sizing and same-device APK/browser acceptance remain open; score history is the sole vertical-scroll exception. [Register](ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37, navigation of the system, resumption, enlarged fonts and memory on an identified device. [Register](ATF_Android.md) |
| UI-01 | P1 | 86 | Qualify headers, player boxes and notifications on consumer APKs, including Unicode name entry. [Register](ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| UI-02 | P2 | 84 | Qualify shared command and supporting action roles and scrolling on the consumer APKs in RO/EN with enlarged text. [Register](ATF_CardUi_Extraction.md#result-action-acceptance) |
| RAG-21 | P2 | 84 | Existing components prove source-bound restart, exact invocation population and report/JUnit parity for the deterministic runner. No executable LangGraph coordinator or comparison run exists; graph parity and recovery/overhead thresholds remain open. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| AI-02 | P2 | 82 | The paired component now reports per-seat policy-search latency for both arms across 3–6 seats and both schedules, with arm order counterbalanced by seed parity. Still measure opportunities, conversions to 500, ranking impact and representative latency after warm-up on adequately sized batches; separate natural play from controlled prefixes. [Register](ATF_Ai.md#playing-for-zero) |
| WEB-07 | P2 | 79 | Qualify settings, resume, Play again and history in APK and Chrome on the same Android in RO/EN and with increased text. [Register](ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-11 | P2 | 78 | Shared component coverage checks text-presentation output for all rank/suit pairs in hand and compact-table forms. Still qualify the glyphs and access to all 17 cards with enlarged text in Android Chrome. [Register](ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-15 | P2 | 77 | Complete adoption qualification in remaining consumers, preserving matching runtime/test JAR hashes and game-specific adapters. [Register](ATF_UiBrowser.md#shared-package-adoption) |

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

Each criterion states required behavior, its source and verification level. Stable rules belong in the owning document; concrete results and investigation material stay in the external audit.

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
