# Qualification reports

## Overview

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualification plan](qualification-plan.json)

## Component collections

| Collection | Decision | Carried | Executed | Evidence |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 71 | 83 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 56 | 154 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 75 | 52 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 26 | 29 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 18 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 44 | 110 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | REUSE | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

[Selection](selection.json) · [Invocation decisions](diagnostics/selection-totals.json) · [Published checkpoint decisions](diagnostics/published-invocation-plan.json) · [Timings](component/timing.json)

## Android flows

Android runtime inputs changed only in version metadata. The scoped native observation has its own receipt.

## Native Android observations

| Scope | PASS | Observed on the signed APK |
| --- | ---: | --- |
| Compact table | 8/8 | 3–6 players, RO and EN, 130% text. Stable seats, no stale actor markers at score and manual bidding after AutoGame. |
| Profile name | 2/2 | RO and EN. Supplementary-plane letters, input limit, selection and persistence after restarting. |

[Native evidence and original observations](diagnostics/native-android/receipt.json)

## Recovery and live integration

[Reconciliation](diagnostics/live-reconciliation.json)

[Evidence retained after interruption](diagnostics/component-resume/handoff.json)


[Original failed invocations and retry inputs](diagnostics/failed-invocation-retry/execution.json)

[Testing strategy](../../../docs/testing/README.md)
- [Completed LangGraph replay](diagnostics/rag/complete-recheck.json)
