# Qualification reports

## Overview

This dossier binds the signed APK to the source, diff, test decisions and original evidence.

## Qualification

| Stage | Result | Evidence |
| --- | --- | --- |
| APK | PASS | [Identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Version metadata](diagnostics/apk-entry-diff.json) |
| Selection | MAINTENANCE | [Diff](selection.json) · [Plan](qualification-plan.json) |
| Documentation | 175 reused, 35 selected | [Per-method review](diagnostics/documentation-method-review.json) · [Decisions](component/atf-tests-documentation/attempts/source-repair.json) |
| Native interruption | RECOVERED | [Original attempt](diagnostics/android-recovery/original-attempt.json) · [Recovery](diagnostics/android-recovery/recovery.json) |
| Android application flows | NOT_RUN | [Diff and prerequisites](qualification-plan.json) |
| Continuation | PASS | [Component timing](component/timing.json) · [Single failed case recovered](diagnostics/orchestration-timeout-recovery.json) |
| LangGraph | Replayed | [Review](diagnostics/langgraph-component-resume.json) |

The controlled interruption used the signed 0.30.0 APK. It verifies the runner and Android user recovery.

## Component collections

REUSE keeps a qualified collection. SELECTED retains admitted PASS and runs affected JUnit IDs. RUN follows the collection dependency policy.

| Collection | Decision | PASS | Evidence |
| --- | --- | --- | --- |
| atf-validation | REUSE | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | MATCH | 154 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 20 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | SELECTED | 210 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | MATCH | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | MATCH | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | MATCH | 35 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RESUMED | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | MATCH | 85 | [Extent](component/atf-tests-reporting/component-report.html) |

[Original checkpoints](component/invocation-originals.json) · [Reuse decisions](component/component-reuse.json) · [Repeated invocations](diagnostics/repetition-census.json) · [Testing strategy](../../../docs/testing/README.md)
