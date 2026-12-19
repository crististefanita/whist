# Qualification reports

## Overview

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualification plan](qualification-plan.json)

## Component collections

| Collection | Decision | Carried | Executed | Evidence |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 99 | 55 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 0 | 110 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 168 | 42 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 127 | 0 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 41 | 14 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 35 | 0 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 124 | 30 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legend.** REUSE admits a complete previous receipt. RUN assembles a receipt for the current source. Carried and executed count unique invocations. Retries after FAIL are recorded separately.

[Selection](selection.json) · [Invocation decisions](diagnostics/selection-totals.json) · [Published checkpoint decisions](diagnostics/published-invocation-plan.json) · [Timings](component/timing.json)

## Android qualification

The application advances its version metadata. The signed APK and signing certificate are verified.


## Recovery and live integration

[Reconciliation](diagnostics/live-reconciliation.json)

[Compact Android observation](diagnostics/and-02/receipt.json).

[Android retries](diagnostics/android-retries.json).

[Interrupted browser probe](diagnostics/browser-worker-recovery.json).

[Compiler input comparison](diagnostics/compiler-input-diff.json).

[Previous 58 invocations](diagnostics/prior-58-carry-forward.json). Carry-forward lists the exact IDs and their current decisions.
- [Whole-collection admission](diagnostics/whole-collection-admission.json)
- [Release-tools selection and controls](diagnostics/release-tools-selection.json)
- [Version transition and previous blocked candidate](diagnostics/version-transition.json)
- [Source line endings](diagnostics/candidate-source-endings.json)
- [Protected controls and preserved captures](diagnostics/protected-controls/proof.json)
- [Carried LangGraph completion controls](diagnostics/langgraph-controls-carried.json)

[Evidence retained after interruption](diagnostics/automatic-resume.json)
- [Initial attempt timing](diagnostics/initial-attempt-timing.json)

[Failed invocations and recovery evidence](diagnostics/retry-attempts.json)

[Testing strategy](../../../docs/testing/README.md)
- [Completed LangGraph replay](diagnostics/rag/complete-recheck.json)
- [Repeated LangGraph completion](diagnostics/rag/complete-repeat.json)
- [LangGraph sealed pause replay](diagnostics/rag/pause-replay.json)
