# Qualification reports

## Overview

The dossier ties the signed APK to the source, selected tests and original evidence.

## Qualification

| Stage | Result | Evidence |
| --- | --- | --- |
| APK | PASS | [Identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualified inputs](diagnostics/apk-qualified-inputs.json) |
| Selection | USER_FLOW | [Diff](selection.json) · [Qualification plan](qualification-plan.json) |
| Corpus | 8 reviewed methods | [Observed inputs and decisions](diagnostics/corpus-invocation-review.json) · [Selector probe](diagnostics/corpus-selector-proof.json) |
| Android | PASS | [Qualification plan](qualification-plan.json) · [Scope reasons](diagnostics/native-scope-reasons.json) |

## Component collections

| Collection | Decision | Carried invocations | Executed | Evidence |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 0 | 154 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 20 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 0 | 210 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 0 | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 54 | 1 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | REUSE | 35 | 0 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 0 | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | REUSE | 85 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legend.** `REUSE` carries the original collection into this snapshot. `RUN` records fresh invocations on this snapshot.

[Original checkpoints](component/invocation-originals.json) · [Invocation decisions](diagnostics/selection-totals.json) · [Repeated execution audit](diagnostics/repeat-execution-audit.json) · [Timings](component/timing.json)

[Inherited originals and their source snapshots](component/invocation-inherited.json)

[Packaged Reporting and compiler reuse](diagnostics/packaged-reporting-observation.json)

[Testing strategy](../../../docs/testing/README.md)
