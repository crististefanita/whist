# Feedback Whist Lab

## Overview

Use this index to find open work and its acceptance evidence. [Current release dossier](../../artifacts/README.md)

## Active registers

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Inference, estimates, policy qualification on new data, and remaining laboratory volume/recovery limits. |
| [iOS](platform/ATF_iOS.md) | Local native adapter, Android feature/display parity and shared conformance acceptance. |
| [Android](platform/ATF_Android.md) | History, persistence, geometry and accessibility. |
| [Shared interface](platform/ATF_CardUi_Extraction.md) | Boundaries between reusable presentation and the Whist adapter: menu, profile, table, history and animation. |
| [Browser](platform/ATF_UiBrowser.md) | Responsive viewport, menu typography and parity with APKs for the shared Edge and Chrome adapter. |
| [Reporting](ATF_Reporting.md) | Autonomy, original comparisons, renderer allocation and cost beyond the admitted consumer-input profiles. |
| [Governance](ATF_Governance.md) | LangGraph adoption and release acceptance. |
| [Local infrastructure](ATF_TestInfrastructure.md) | Invocation selection, evidence reuse and local infrastructure. |
| [Whist Achievements](ATF_Achievements.md) | Calibration with human players. |

## Prioritized ToDos

Scores from 1–100 express priority. Each row links to the register that holds its closure criterion.

### Acceptance and research gates

| ID | Priority | Score | ToDo remaining and short closing criterion |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Qualify active-actor visibility, fixed geometry and accessible hands through bidding, play and AutoGame for 3–6 players, both languages and enlarged text. [Register](platform/ATF_Android.md#native-acceptance-of-proportions-and-order) |
| WEB-07 | P1 | 92 | Qualify settings, resume, Play again and history in APK and Chrome on the same Android, both languages and enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| AI-01 | P1 | 91 | Calibrate Hard inference at 2–8 cards on independent fresh lots; qualify posterior interpretation and playing-strength gains separately. [Register](ATF_Ai.md#levels-and-qualification-limits) |
| RPT-03 | P1 | 90 | Qualify isolated library render/navigation peaks, generic copy reduction and consumer-process recovery beyond the bounded consumer-input profile. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | Qualify native-calibrated sizing and same-device APK/browser continuity; score history remains the sole vertical-scroll exception. [Register](platform/ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](platform/ATF_Android.md#native-acceptance-on-android-17) |
| UI-01 | P1 | 86 | Qualify consumer APK headers, player boxes, notifications and Unicode name entry. [Register](platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| UI-02 | P2 | 84 | Qualify shared result-action roles and consumer APK scrolling in both languages with enlarged text. [Register](platform/ATF_CardUi_Extraction.md#result-action-acceptance) |
| RAG-21 | P2 | 84 | Extend qualification beyond the Windows verdict pilot and verify production recovery thresholds on paired runs across representative hosts. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| AI-02 | P2 | 82 | Measure zero-target opportunities, conversions to 500, ranking impact and warmed-up per-seat latency on independent natural and controlled batches. [Register](ATF_Ai.md#playing-for-zero) |
| WEB-11 | P2 | 78 | Qualify all rank/suit glyphs and access to all 17 cards in Android Chrome with enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| WEB-15 | P2 | 77 | Complete remaining consumer adoption checks with identical runtime/test JAR hashes and game-specific adapters. [Register](platform/ATF_UiBrowser.md#shared-package-adoption) |

## Verified progress in 0.31.1

| Evidence | Result |
| --- | --- |
| Invocation replay | 312 PASS observations carried from the checkpoint. [Published plan](../../artifacts/0.31.1/reports/diagnostics/published-invocation-plan.json) |
| Documentation | 52 observations carried, 169 invocations executed. [Selection](../../artifacts/0.31.1/reports/diagnostics/selection-totals.json) |
| After the layout correction | 199 PASS carried, 10 affected invocations and 1 failures replayed. [Receipt](../../artifacts/0.31.1/reports/diagnostics/continuation-invocations.json) |
| Interrupted execution | 81 PASS from the interrupted run. 45 invocations required execution. [Both origins](../../artifacts/0.31.1/reports/diagnostics/orchestration-restart-admission.json) |
| Dependency inventory | The ADB reader test selects three consumer collections and preserves the other four reports. [Evidence](../../artifacts/0.31.1/reports/diagnostics/topology-reader-scope-proof.json) |
| Android | Signed APK. The maintenance plan selects no native flows. [Qualification](../../artifacts/0.31.1/reports/qualification-plan.json) |
| RAG-21 | 3 receipts carried with zero stage commands on completed replay. [Replay](../../artifacts/0.31.1/reports/diagnostics/rag/complete-recheck.json) |

Of 693 tracked PASS observations from 0.31.0, 210 were carried and 483 were selected for changed inputs. [Checkpoint audit](../../artifacts/0.31.1/reports/diagnostics/checkpoint-replay-audit.json)


[Qualification dossier](../../artifacts/0.31.1/reports/README.md)


[Evidence from 0.31.0](../../artifacts/0.31.0/reports/README.md)


## Change ownership

[Feedback and closure rules](../governance/ATF_Documentation.md#feedback-and-closure) guide triage, publication of stable contracts and proof retention.
