# Qualification reports

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [RAG plan](qualification-plan.json) · [Selection](selection.json)

## Component collections

**19/19 collections · 1,806 invocations**

| Collection | Invocations | Evidence |
| --- | ---: | --- |
| atf-validation | 19 | [Extent](component/atf-validation/component-report.html) · [Execution](component/atf-validation/execution.json) |
| atf-test-android | 326 | [Extent](component/atf-test-android/component-report.html) · [Execution](component/atf-test-android/execution.json) |
| atf-tests | 158 | [Extent](component/atf-tests/component-report.html) · [Execution](component/atf-tests/execution.json) |
| whist-lab-app-bidding | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) · [Execution](component/whist-lab-app-bidding/execution.json) |
| whist-lab-app-commands | 128 | [Extent](component/whist-lab-app-commands/component-report.html) · [Execution](component/whist-lab-app-commands/execution.json) |
| whist-lab-app-display | 87 | [Extent](component/whist-lab-app-display/component-report.html) · [Execution](component/whist-lab-app-display/execution.json) |
| whist-lab-app-history | 71 | [Extent](component/whist-lab-app-history/component-report.html) · [Execution](component/whist-lab-app-history/execution.json) |
| whist-lab-app-achievements | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) · [Execution](component/whist-lab-app-achievements/execution.json) |
| whist-lab-app-atf-card-table-ui | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) · [Execution](component/whist-lab-app-atf-card-table-ui/execution.json) |
| whist-lab-app-ai | 1 | [Extent](component/whist-lab-app-ai/component-report.html) · [Execution](component/whist-lab-app-ai/execution.json) |
| whist-lab-app-rules | 40 | [Extent](component/whist-lab-app-rules/component-report.html) · [Execution](component/whist-lab-app-rules/execution.json) |
| whist-lab-app-card-table-core | 44 | [Extent](component/whist-lab-app-card-table-core/component-report.html) · [Execution](component/whist-lab-app-card-table-core/execution.json) |
| release-tools | 24 | [Extent](component/release-tools/component-report.html) · [Execution](component/release-tools/execution.json) |
| atf-tests-documentation | 215 | [Extent](component/atf-tests-documentation/component-report.html) · [Execution](component/atf-tests-documentation/execution.json) |
| atf-tests-provenance | 127 | [Extent](component/atf-tests-provenance/component-report.html) · [Execution](component/atf-tests-provenance/execution.json) |
| atf-tests-android | 55 | [Extent](component/atf-tests-android/component-report.html) · [Execution](component/atf-tests-android/execution.json) |
| atf-tests-github | 37 | [Extent](component/atf-tests-github/component-report.html) · [Execution](component/atf-tests-github/execution.json) |
| atf-tests-orchestration | 157 | [Extent](component/atf-tests-orchestration/component-report.html) · [Execution](component/atf-tests-orchestration/execution.json) |
| atf-tests-reporting | 24 | [Extent](component/atf-tests-reporting/component-report.html) · [Execution](component/atf-tests-reporting/execution.json) |

Readmitted reports retain the provenance and digests of the original executions.

## Signed Android flows

Android API 28. The two compact bidding checks used 720×1280 at 360 dpi and the default text size.

| Flow | Evidence |
| --- | --- |
| responsive-ui-sanity | [Extent](e2e/responsive-ui-sanity/report.html) · [Execution](e2e/responsive-ui-sanity/execution.json) |
| signed-release-auto-game | [Extent](e2e/signed-release-auto-game/report.html) · [Execution](e2e/signed-release-auto-game/execution.json) |
| signed-release-bidding | [Extent](e2e/signed-release-bidding/report.html) · [Execution](e2e/signed-release-bidding/execution.json) |

### Compact bidding

- [Android receipt](ui02-signed-qa.json) binds 29 PNG+XML pairs to the signed APK for five seats with ten cards and three seats with seventeen.

[Compact report restoration](../../../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence) · [Testing strategy](../../../docs/testing/README.md)
