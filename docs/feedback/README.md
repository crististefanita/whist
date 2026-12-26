# Feedback Whist Lab

## Overview

Open priorities and closure criteria. [Current release dossier](../../artifacts/README.md)

## Active registers

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Hard inference, empirical calibration, playing strength and transfer to a second adapter. |
| [Platforms and shared interface](ATF_Platform.md) | Android and browser qualification, with criteria for shared components. |
| [Governance](ATF_Governance.md) | Release evidence, browser verification and native distribution. |

## Prioritized ToDos

The table tracks remaining acceptance in score order. The iOS criteria are deferred and return to triage when iOS work resumes.

### Acceptance and research gates

| ID | Priority | Score | Closure criterion |
|---|---:|---:|---|
| RPT-04 | P1 | 96 | Run pure reporting checks as unit tests in normal qualification. Keep component evidence for Android, files and publication, then measure the reduction on a rebuilt signed APK. [Register](ATF_Governance.md#release-evidence-footprint) |
| WEB-07 | P1 | 92 | Extend settings, Achievements, Play again and reopening checks to enlarged text in RO/EN on the same APK–Chrome device. [Register](ATF_Platform.md#qualification-on-the-same-device) |
| WEB-16 | P1 | 90 | Extend the same-device APK–Chrome comparison and its widget diagnostics to compact and enlarged-text profiles. [Register](ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption, enlarged text and memory on an identified device. [Register](ATF_Android.md#native-acceptance-on-android-17) |
| UI-01 | P1 | 86 | Qualify the remaining standard layouts of the shared card interface in Whist, including anchors, rounding and card readability. [Register](ATF_Platform.md#shared-card-interface) |
| AI-01 | P1 | 50 | Calibrate Hard on independently recorded play and qualify the remaining opponent policies. Confirm strategic strength on reserved independent deals with representative opponents. [Register](ATF_Ai.md#levels-and-qualification-limits) |
| IOS-01 | P2 | 1 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](ATF_iOS.md#ios-conformance-parity) |

<a id="achievements-human-calibration"></a>

### P2 · Achievement order and thresholds

Validate the order and thresholds with human players in RO and EN. [Calibration protocol](../game/ATF_Achievements.md#human-calibration)

## Change ownership

[Feedback and closure rules](../governance/ATF_Documentation.md#feedback-and-closure) guide triage, publication of stable contracts and proof retention.

Record source-bound test proposals in the [governance register](../governance/ATF_TestChangeProposals.md).
