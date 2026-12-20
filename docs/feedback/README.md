# Feedback Whist Lab

## Overview

Open priorities and closure criteria. [Current release dossier](../../artifacts/README.md)

## Active registers

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Hard inference, empirical calibration, playing strength and transfer to a second adapter. |
| [Platforms and shared interface](platform/README.md) | Android and browser qualification, with criteria for shared components. |
| [Reporting](ATF_Reporting.md) | Render and navigation memory on representative production profiles. |
| [Governance](ATF_Governance.md) | LangGraph adoption and release acceptance. |
| [Whist Achievements](ATF_Achievements.md) | Calibration with human players. |

## Prioritized ToDos

The table tracks remaining acceptance in score order. The iOS criteria are deferred and return to triage when iOS work resumes.

### Acceptance and research gates

| ID | Priority | Score | Closure criterion |
|---|---:|---:|---|
| WEB-07 | P1 | 92 | Compare the last card, collection and adjusted history from a shared APK–Chrome checkpoint. Verify settings, Achievements, Play again and reopening in RO/EN at normal and enlarged text. [Register](platform/ATF_UiBrowser.md#qualification-on-the-same-device) |
| AI-01 | P1 | 91 | Calibrate Hard estimates on independently observed positions and evaluate playing-strength gains separately. [Register](ATF_Ai.md#levels-and-qualification-limits) |
| RPT-03 | P1 | 90 | Qualify fewer full-document writes in supported library workflows and verify their memory impact on representative production profiles. [Register](ATF_Reporting.md#rpt-bounded-report-heap---safe-completion-for-large-suites) |
| WEB-16 | P1 | 90 | Qualify native-calibrated sizing and APK/Chrome continuity on the same Android device, with visible widget diagnostics. [Register](platform/ATF_UiBrowser.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](platform/ATF_Android.md#native-acceptance-on-android-17) |
| UI-01 | P1 | 86 | Qualify remaining headers, player boxes, notifications and Unicode name input in consumer APKs. [Register](platform/ATF_CardUi_Extraction.md#priorities-and-closing-conditions) |
| RAG-21 | P2 | 84 | Qualify the remaining interruption points across representative hosts and verify adoption cost thresholds. [Register](ATF_Governance.md#langgraph-shadow-pilot) |
| WEB-15 | P2 | 77 | Finish Whist Web acceptance, including measured-frame opt-in, before qualifying identical runtime/test JARs and game-specific adapters at the remaining consumers. [Register](platform/ATF_UiBrowser.md#shared-package-adoption) |
| IOS-01 | P2 | 1 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](platform/ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](platform/ATF_iOS.md#ios-conformance-parity) |

## Change ownership

[Feedback and closure rules](../governance/ATF_Documentation.md#feedback-and-closure) guide triage, publication of stable contracts and proof retention.

Record source-bound test proposals in the [governance register](../governance/ATF_TestChangeProposals.md).
