# Qualification reports

## Overview

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualification plan](qualification-plan.json)

## Component collections

| Collection | Decision | Carried | Executed | Evidence |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 68 | 86 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | RUN | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 0 | 109 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | RUN | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 57 | 153 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 75 | 52 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 11 | 44 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 18 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 42 | 112 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legend.** REUSE admits a complete previous receipt. RUN assembles a receipt for the current source. Carried and executed count unique invocations. Retries after FAIL are recorded separately.

[Selection](selection.json) · [Invocation decisions](diagnostics/selection-totals.json) · [Published checkpoint decisions](diagnostics/published-invocation-plan.json) · [Timings](component/timing.json)

## Android flows

Responsive layout and AutoGame are selected by the native hand change.

- [responsive-ui-sanity](e2e/responsive-ui-sanity/report.html)
- [signed-release-auto-game](e2e/signed-release-auto-game/report.html)

## Native Android observations

| Scope | PASS | Observed on the signed APK |
| --- | ---: | --- |
| Tall thirteen-card hand | 2/2 | 4 players, RO and EN, 130% text. All indices and the last full card fit at first display. One legal tap leaves 12 cards. |

[Native evidence and original observations](diagnostics/native-android/receipt.json)

## Recovery and live integration

[Reconciliation](diagnostics/live-reconciliation.json)

[Reader preflight and prior repeated invocations](diagnostics/reader-preflight.json)
- [Protected controls and preserved captures](diagnostics/protected-controls/proof.json)
- [Android restart and selected retry](diagnostics/android-restart.json)

[Evidence retained after interruption](diagnostics/automatic-resume.json)

[Failed attempts and browser used for recovery](diagnostics/retry-attempts.json)

[Testing strategy](../../../docs/testing/README.md)
- [Completed LangGraph replay](diagnostics/rag/complete-recheck.json)
