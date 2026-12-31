# Qualification reports

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [RAG plan](qualification-plan.json) · [Selection](selection.json)

```mermaid
flowchart LR
    S["Pinned source"] -->|selects| C["Component collections"]
    S -->|builds| A["Signed APK"]
    A -->|binds| E["Android smoke"]
    C -->|supports| Q["RAG qualification"]
    E -->|supports| Q
```

<details>
<summary><strong>Legend: qualification evidence</strong></summary>

- Component collections verify the selected scope and retain Extent results.
- The Android probe binds the signed APK to the device result.

</details>

<a id="component-collections"></a>

## Component collections

**19/19 collections** · **1837 invocations**

| Collection | Executed | Resumed | Reused | Evidence |
| --- | ---: | ---: | ---: | --- |
| atf-validation | 0 | 0 | 19 | [Extent](component/atf-validation/component-report.html) · [Execution](component/atf-validation/execution.json) |
| atf-test-android | 0 | 0 | 323 | [Extent](component/atf-test-android/component-report.html) · [Execution](component/atf-test-android/execution.json) |
| atf-tests | 0 | 0 | 158 | [Extent](component/atf-tests/component-report.html) · [Execution](component/atf-tests/execution.json) |
| whist-lab-app-bidding | 0 | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) · [Execution](component/whist-lab-app-bidding/execution.json) |
| whist-lab-app-commands | 0 | 0 | 128 | [Extent](component/whist-lab-app-commands/component-report.html) · [Execution](component/whist-lab-app-commands/execution.json) |
| whist-lab-app-display | 0 | 0 | 112 | [Extent](component/whist-lab-app-display/component-report.html) · [Execution](component/whist-lab-app-display/execution.json) |
| whist-lab-app-history | 0 | 0 | 71 | [Extent](component/whist-lab-app-history/component-report.html) · [Execution](component/whist-lab-app-history/execution.json) |
| whist-lab-app-achievements | 0 | 0 | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) · [Execution](component/whist-lab-app-achievements/execution.json) |
| whist-lab-app-atf-card-table-ui | 0 | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) · [Execution](component/whist-lab-app-atf-card-table-ui/execution.json) |
| whist-lab-app-ai | 0 | 0 | 1 | [Extent](component/whist-lab-app-ai/component-report.html) · [Execution](component/whist-lab-app-ai/execution.json) |
| whist-lab-app-rules | 0 | 0 | 40 | [Extent](component/whist-lab-app-rules/component-report.html) · [Execution](component/whist-lab-app-rules/execution.json) |
| whist-lab-app-card-table-core | 0 | 0 | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) · [Execution](component/whist-lab-app-card-table-core/execution.json) |
| release-tools | 0 | 0 | 24 | [Extent](component/release-tools/component-report.html) · [Execution](component/release-tools/execution.json) |
| atf-tests-documentation | 0 | 0 | 215 | [Extent](component/atf-tests-documentation/component-report.html) · [Execution](component/atf-tests-documentation/execution.json) |
| atf-tests-provenance | 0 | 0 | 127 | [Extent](component/atf-tests-provenance/component-report.html) · [Execution](component/atf-tests-provenance/execution.json) |
| atf-tests-android | 0 | 0 | 55 | [Extent](component/atf-tests-android/component-report.html) · [Execution](component/atf-tests-android/execution.json) |
| atf-tests-github | 0 | 0 | 37 | [Extent](component/atf-tests-github/component-report.html) · [Execution](component/atf-tests-github/execution.json) |
| atf-tests-orchestration | 44 | 113 | 0 | [Extent](component/atf-tests-orchestration/component-report.html) · [Execution](component/atf-tests-orchestration/execution.json) |
| atf-tests-reporting | 29 | 0 | 0 | [Extent](component/atf-tests-reporting/component-report.html) · [Execution](component/atf-tests-reporting/execution.json) |

Resumed invocations retain passing results from an interrupted attempt. Reused results retain the original qualified source receipt.

<a id="signed-android-flows"></a>

## Signed Android smoke

API 28 · 1080x1920@440

[Extent](e2e/signed-release-smoke/report.html) · [Execution](e2e/signed-release-smoke/execution.json) · [Testing strategy](../../../docs/testing/README.md)
