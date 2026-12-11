# Whist 0.29.5 qualification reports

## Overview

| Route | Collections | Invocations |
| --- | ---: | ---: |
| Carried from 0.29.4 | 12 | 1041 |
| Qualified against this diff | 7 | 816 |
| Qualified total | 19 | 1857 |

The maintenance diff selected zero native flows.

~~~mermaid
flowchart LR
    DIFF["Pinned source diff"] -->|selects| NEW["Affected components"]
    PRIOR["Published 0.29.4"] -->|carries exact evidence| DOSSIER["Signed APK and dossier"]
    NEW -->|adds fresh receipts| DOSSIER
    DOSSIER -->|validates graph stages| RAG["LangGraph RAG"]
~~~

<details>
<summary><strong>Legend — catalog repair evidence</strong></summary>

- The historical comparison identifies 134 reusable PASS, 75 unreviewed PASS and one observed FAIL for the 0.29.4 catalog correction.
- The execution control carries 18 original comparisons, including 10 parameterized identities, and runs the single failing observer.
- The audit commit remains reachable through the history of the published main branch.

</details>

## Component collections

- [atf-validation](component/atf-validation/component-report.html) · [Execution receipt](component/atf-validation/execution.json)
- [atf-test-android](component/atf-test-android/component-report.html) · [Execution receipt](component/atf-test-android/execution.json)
- [atf-tests](component/atf-tests/component-report.html) · [Execution receipt](component/atf-tests/execution.json)
- [whist-lab-app-bidding](component/whist-lab-app-bidding/component-report.html) · [Execution receipt](component/whist-lab-app-bidding/execution.json)
- [whist-lab-app-commands](component/whist-lab-app-commands/component-report.html) · [Execution receipt](component/whist-lab-app-commands/execution.json)
- [whist-lab-app-display](component/whist-lab-app-display/component-report.html) · [Execution receipt](component/whist-lab-app-display/execution.json)
- [whist-lab-app-history](component/whist-lab-app-history/component-report.html) · [Execution receipt](component/whist-lab-app-history/execution.json)
- [whist-lab-app-achievements](component/whist-lab-app-achievements/component-report.html) · [Execution receipt](component/whist-lab-app-achievements/execution.json)
- [whist-lab-app-atf-card-table-ui](component/whist-lab-app-atf-card-table-ui/component-report.html) · [Execution receipt](component/whist-lab-app-atf-card-table-ui/execution.json)
- [whist-lab-app-ai](component/whist-lab-app-ai/component-report.html) · [Execution receipt](component/whist-lab-app-ai/execution.json)
- [whist-lab-app-rules](component/whist-lab-app-rules/component-report.html) · [Execution receipt](component/whist-lab-app-rules/execution.json)
- [whist-lab-app-card-table-core](component/whist-lab-app-card-table-core/component-report.html) · [Execution receipt](component/whist-lab-app-card-table-core/execution.json)
- [release-tools](component/release-tools/component-report.html) · [Execution receipt](component/release-tools/execution.json)
- [atf-tests-documentation](component/atf-tests-documentation/component-report.html) · [Execution receipt](component/atf-tests-documentation/execution.json)
- [atf-tests-provenance](component/atf-tests-provenance/component-report.html) · [Execution receipt](component/atf-tests-provenance/execution.json)
- [atf-tests-android](component/atf-tests-android/component-report.html) · [Execution receipt](component/atf-tests-android/execution.json)
- [atf-tests-github](component/atf-tests-github/component-report.html) · [Execution receipt](component/atf-tests-github/execution.json)
- [atf-tests-orchestration](component/atf-tests-orchestration/component-report.html) · [Execution receipt](component/atf-tests-orchestration/execution.json)
- [atf-tests-reporting](component/atf-tests-reporting/component-report.html) · [Execution receipt](component/atf-tests-reporting/execution.json)

## Evidence

- [Worklist](component/qualification-worklist.json) · [Diff selection](selection.json) · [RAG plan](qualification-plan.json)
- [APK inputs](apk-inputs.json) · [APK identity](diagnostics/apk-identity.json) · [Signing compatibility](diagnostics/signing-compatibility.json) · [Runtime comparison](diagnostics/runtime-comparison.json)
- [Source reconstruction](diagnostics/source-reconstruction.json) · [Historical selection](diagnostics/historical-catalog-selection.json) · [Control dossier](diagnostics/catalog-repair-control/README.md)
- [Branch reachability](diagnostics/branch-retention.json) · [Navigation preflight](diagnostics/navigation-preflight-proof.json) · [Qualification execution](../../../docs/testing/execution/ATF_QualificationExecution.md)
- [Shared testing strategy](../../../docs/testing/README.md)
