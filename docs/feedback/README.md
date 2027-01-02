# Feedback Whist Lab

## Overview

Open priorities and closure criteria. [Current release dossier](../../artifacts/README.md)

[Published Whist Lab 0.38.0 and qualification evidence](../../artifacts/0.38.0/README.md) · [Local qualification before publication](../../artifacts/qualification/release-rag-0380.json)

## Active registers

| Area | Ownership and criteria |
|---|---|
| [AI players](ATF_Ai.md) | Hard inference, empirical calibration, playing strength and transfer to a second adapter. |
| [Android and Web](ATF_Platform.md) | Native score history and navigation, shared table presentation and APK–Chrome comparisons. [Offline audit of Web originals](../../artifacts/qualification/whist-web-acceptance/README.md) |

## Prioritized ToDos

The table tracks remaining acceptance in score order. The iOS criteria are deferred and return to triage when iOS work resumes.

### Acceptance and research gates

| ID | Priority | Score | Closure criterion |
|---|---:|---:|---|
| UI-02 | P1 | 95 | Complete device acceptance for 5 seats / 10 cards and 3 seats / 17 cards. Qualify the fixed grid on the next signed APK at default text size. Verify all bid choices, centered confirmation below the grid and horizontal scrolling confined to the hand. [Register](ATF_Platform.md#compact-bidding-controls) |
| WEB-07 | P1 | 92 | Compare settings, Achievements, Play again and reopening in the APK and Chrome on the same Android device at the default text size in EN and RO. [Register and desktop evidence](ATF_Platform.md#qualification-on-the-same-device) |
| WEB-16 | P1 | 90 | Check contrast for the active Achievements paging outline, the settled score summary and the column headings. [Register and paired evidence](ATF_Platform.md#web-16-responsive-game-surface-and-menu-typography) |
| AND-03 | P1 | 89 | Qualify API 37 system navigation, resumption and memory on an identified device. [Register](ATF_Platform.md#native-acceptance-on-android-17) |
| UI-01 | P1 | 86 | Check anchors, rounding and readability, and requalify hand-only scrolling on the published Oh Hell APK. Verify the AutoGame target and spacing on the compact APK at the default text size. [Register and desktop evidence](ATF_Platform.md#shared-card-interface) · [Hand coverage](../../artifacts/qualification/web-compact-android/README.md#dense-hand-test-coverage) · [Signed Android 0.38.0 Whist and Oh Hell](../../artifacts/qualification/web-compact-android/README.md#signed-0380-local-android) · [Full Oh Hell bidding hand on signed 0.38.0](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed) |
| AI-01 | P1 | 50 | Calibrate Hard on independently recorded play and qualify the remaining opponent policies. Confirm strategic strength on reserved independent deals with representative opponents. [Two-card Hard development evidence](../../artifacts/qualification/hard-two-card-calibration/README.md#hard-self-play) · [Register](ATF_Ai.md#levels-and-qualification-limits) |
| IOS-01 | P2 | 1 | Qualify remaining paired surfaces, intermediate animation and the initial viewport of dense hands on iOS and Android. [Register](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Qualify the remaining functional and rendering pairs, preserving named observation roles and the provenance of reused evidence. [Register](ATF_iOS.md#ios-conformance-parity) |

<a id="achievements-human-calibration"></a>

### P2 · Achievement order and thresholds

Validate the order and thresholds with human players in RO and EN. [Calibration protocol](../game/ATF_Achievements.md#human-calibration)

## Change ownership

[Feedback and closure rules](../governance/ATF_Documentation.md#feedback-and-closure) guide triage, publication of stable contracts and proof retention.

Record source-bound test proposals in the [governance register](../governance/ATF_TestChangeProposals.md).
