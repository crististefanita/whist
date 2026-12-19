# Feedback Whist Lab

## Overview

Open priorities and closure criteria. [Current release dossier](../../artifacts/README.md)

## Verified progress

**0.34.0** · [18 of 58 reruns avoided](../../artifacts/0.34.0/reports/diagnostics/prior-58-carry-forward.json).

| ID | Result | Evidence |
|---|---|---|
| AND-02 | On the compact profile at five seats, the full 142×261 px card face is visible when the first manual turn opens and after a vertical swipe, in EN/RO at 130% text. A separate three-seat scenario reaches all 17 cards on both portrait profiles. | [Compact receipt](../../artifacts/0.34.0/reports/diagnostics/and-02/receipt.json) · [17-card scenario](../../artifacts/0.34.0/reports/e2e/responsive-ui-sanity/execution.json) |
| RAG-21 | Replay after evidence admission and after verdict evaluation returned the original receipts and dispatched zero stages. | [Receipt](../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json) |

On the Android TEST candidate at five seats, EN and 100% text, the seats stayed fixed between bidding and play. The bid diagnostic and the normal play hierarchy confirmed that manual actions were unavailable during AutoGame. Full paired visual coverage remains open. [Native evidence](../../release/and-02/README.md#compact-seat-and-autogame-fix)

[Android Display](platform/ATF_Android.md#display-launcher-staging) closed after the standard launcher compiled `PlayerNames` and passed the JVM component matrix in both editions.

## Active registers

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Inference, estimates, policy qualification on new data, and remaining laboratory volume/recovery limits. |
| [Platforms and shared interface](platform/README.md) | Native qualification, browser, parity and shared components. |
| [Reporting](ATF_Reporting.md) | Autonomy, original comparisons, renderer allocation and cost beyond the admitted consumer-input profiles. |
| [Governance](ATF_Governance.md) | LangGraph adoption and release acceptance. |
| [Whist Achievements](ATF_Achievements.md) | Calibration with human players. |

## Prioritized ToDos

The table lists remaining criteria in score order. The current delivery record above links to the verified progress.

### Acceptance and research gates

| ID | Priority | Score | Closure criterion |
|---|---:|---:|---|
| IOS-01 | P1 | 96 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P1 | 95 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](platform/ATF_iOS.md#ios-conformance-parity) |
| AND-02 | P1 | 92 | Complete the tall actor samples and qualify the compact AutoGame matrix, including seat positions across bidding and play. [Register](platform/ATF_Android.md#native-acceptance-of-proportions-and-order) |
| WEB-07 | P1 | 92 | Compare collection, history, settings and Play again on the same Android in RO/EN at normal and enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| AI-01 | P1 | 91 | Calibrate Hard inference at 2–8 cards on independent fresh lots; qualify posterior interpretation and playing-strength gains separately. [Register](ATF_Ai.md#levels-and-qualification-limits) |
| RPT-03 | P1 | 90 | Qualify isolated library render/navigation peaks, generic copy reduction and consumer-process recovery beyond the bounded consumer-input profile. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | Qualify native-calibrated sizing and APK/Chrome continuity on the same Android device, with visible widget diagnostics. [Register](platform/ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](platform/ATF_Android.md#native-acceptance-on-android-17) |
| UI-01 | P1 | 86 | Qualify remaining headers, player boxes, notifications and Unicode name input in consumer APKs. [Register](platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| RAG-21 | P2 | 84 | Compare LangGraph recovery with deterministic recovery for ready and blocked dossiers on representative hosts. Verify the adoption thresholds. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| WEB-15 | P2 | 77 | Complete remaining consumer adoption checks with identical runtime/test JAR hashes and game-specific adapters. [Register](platform/ATF_UiBrowser.md#shared-package-adoption) |

## Change ownership

[Feedback and closure rules](../governance/ATF_Documentation.md#feedback-and-closure) guide triage, publication of stable contracts and proof retention.

Record source-bound test proposals in the [governance register](../governance/ATF_TestChangeProposals.md).
