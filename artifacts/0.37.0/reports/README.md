# Qualification reports

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [RAG plan](qualification-plan.json) · [Selection](selection.json)

```mermaid
flowchart LR
    S["Pinned source"] -->|selects| C["Component collections"]
    S -->|builds| A["Signed APK"]
    A -->|binds| E["Android flows"]
    C -->|supports| Q["RAG qualification"]
    E -->|confirms| Q
```

<details>
<summary>Legend · Release qualification</summary>

- The component collections verify the declared contracts for the pinned source.
- The Android flows bind on-device observations to the signed APK.
- RAG checks both kinds of evidence against the selection.

</details>

<a id="component-collections"></a>

## Component collections

**19/19 collections** · **1835 invocations**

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
| atf-tests-orchestration | 0 | 0 | 157 | [Extent](component/atf-tests-orchestration/component-report.html) · [Execution](component/atf-tests-orchestration/execution.json) |
| atf-tests-reporting | 0 | 0 | 27 | [Extent](component/atf-tests-reporting/component-report.html) · [Execution](component/atf-tests-reporting/execution.json) |

Resumed invocations retain passing results from an interrupted attempt. Reused results retain the original qualified source receipt.

<a id="signed-android-flows"></a>

## Signed Android flows

API 28 · 1080x1920@440

| Flow | Evidence |
| --- | --- |
| history-release-sanity | [Extent](e2e/history-release-sanity/report.html) · [Execution](e2e/history-release-sanity/execution.json) |
| responsive-ui-sanity | [Extent](e2e/responsive-ui-sanity/report.html) · [Execution](e2e/responsive-ui-sanity/execution.json) |
| signed-release-achievements | [Extent](e2e/signed-release-achievements/report.html) · [Execution](e2e/signed-release-achievements/execution.json) |
| signed-release-auto-game | [Extent](e2e/signed-release-auto-game/report.html) · [Execution](e2e/signed-release-auto-game/execution.json) |
| signed-release-bidding | [Extent](e2e/signed-release-bidding/report.html) · [Execution](e2e/signed-release-bidding/execution.json) |
| signed-release-home-profile | [Extent](e2e/signed-release-home-profile/report.html) · [Execution](e2e/signed-release-home-profile/execution.json) |
| signed-release-smoke | [Extent](e2e/signed-release-smoke/report.html) · [Execution](e2e/signed-release-smoke/execution.json) |

[Compact APK–Chrome comparison](diagnostics/web16-compact-home.json) · [Source binding](diagnostics/web16-source-binding.json) · [Testing strategy](../../../docs/testing/README.md)
