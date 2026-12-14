# Qualification reports

## Overview

The dossier binds the signed APK to its source, selected tests and original evidence.

## Qualification

| Stage | Result | Evidence |
| --- | --- | --- |
| APK | PASS | [Identity](apk-identity.json) · [Signing](signing-compatibility.json) · [APK entries](diagnostics/apk-entry-diff.json) |
| Selection | MAINTENANCE | [Diff](selection.json) · [Plan](qualification-plan.json) |
| Documentation | 172 reused, 38 selected | [Method review](diagnostics/documentation-method-review.json) · [Invocation decisions](component/atf-tests-documentation/attempts/source-repair.json) |
| Isolated reseal | Six groups reusable | [Routes](diagnostics/reseal-selection-proof.json) · [Compiler inputs](diagnostics/reseal-compiler-proof.json) |
| Android application flows | NOT_RUN | [Plan](qualification-plan.json) |

## Component collections

| Collection | Decision | PASS | Evidence |
| --- | --- | --- | --- |
| atf-validation | REUSE | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 154 | [Extent](component/atf-tests/component-report.html) |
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
| atf-tests-provenance | RUN | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RESUMED | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 35 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 85 | [Extent](component/atf-tests-reporting/component-report.html) |

[Original checkpoints](component/invocation-originals.json) · [Reuse decisions](component/component-reuse.json) · [Timings](component/timing.json)

[Testing strategy](../../../docs/testing/README.md)
