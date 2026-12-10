# Whist 0.29.0 qualification reports

## Overview

The structural release qualification has a diff-selected offline scope. The signed APK passes package, version and certificate checks.

- Passing component collections 19
- Reused from the previous release 9 collections and 980 cases
- Recorded across candidate attempts 1423 completed invocations, including 1 selected from recovery checkpoints
- Reopened failures 5 and repeated passing identities 547 after comparing named attempt receipts
- Native flows selected 0 (NOT_RUN).

~~~mermaid
flowchart LR
    A["0.28.0 · 9 admitted groups"] -->|admits original proof| D["0.29.0 · 19 passing groups"]
    B["Earlier candidate · 9 admitted groups"] -->|carries accepted reports| D
    C["Final attempt · 1 executed groups"] -->|runs selected work| D
    D -->|qualifies| E["RAG · signed APK and original evidence"]
~~~

<details>
<summary><strong>Legend — Release qualification</strong></summary>

- The previous release and earlier attempts supply the accepted originals.
- The final attempt runs the remaining selection before RAG checks the complete dossier.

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

## Evidence and verification

- [Candidate worklist](component/qualification-worklist.json) · [Component reuse plan](component/component-reuse.json)
- [Qualification plan](qualification-plan.json) · [Diff selection](selection.json) · [APK source inventory](apk-inputs.json)
- [APK identity](diagnostics/apk-identity.json) · [Signing compatibility](diagnostics/signing-compatibility.json)
- [Shared testing strategy](../../../docs/testing/README.md)
- [Historical comparison and OPS-02 evidence](../../../docs/feedback/ATF_TestInfrastructure.md) · [Measured replay comparison](diagnostics/ops02-replay-comparison.json)
