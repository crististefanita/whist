# Qualification reports

## Overview

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualification plan](qualification-plan.json) · [Selection](selection.json)

```mermaid
flowchart LR
    S["Pinned source"] -->|builds| A["Signed APK"]
    S -->|selects| C["Component collections"]
    A -->|binds| E["Signed Android flows"]
    C -->|supports| Q["Release qualification"]
    E -->|supports| Q
```

<details>
<summary><strong>Legend — release evidence</strong></summary>

- Component results identify their source and original execution.
- Android results bind the APK and the original captures to a disposable-user receipt.

</details>

## Component collections

| Collection | Executed | Resumed | Admitted | Evidence |
| --- | ---: | ---: | ---: | --- |
| atf-validation | 0 | 0 | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | 0 | 0 | 325 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | 0 | 158 | 0 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | 0 | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | 0 | 0 | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | 112 | 0 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | 0 | 0 | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | 0 | 0 | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | 0 | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | 0 | 0 | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | 0 | 0 | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | 0 | 0 | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | 0 | 0 | 24 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | 208 | 7 | 0 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | 127 | 0 | 0 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | 55 | 0 | 0 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | 37 | 0 | 0 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | 157 | 0 | 0 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | 48 | 0 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

Resumed invocations were observed before a restart on the same pinned source. Admitted invocations retain passing evidence from an earlier compatible snapshot.

## Signed Android flows

| Flow | Evidence | Receipt |
| --- | --- | --- |
| history-release-sanity | [Extent](e2e/history-release-sanity/report.html) | [Execution](e2e/history-release-sanity/execution.json) |
| responsive-ui-sanity | [Extent](e2e/responsive-ui-sanity/report.html) | [Execution](e2e/responsive-ui-sanity/execution.json) |
| signed-release-achievements | [Extent](e2e/signed-release-achievements/report.html) | [Execution](e2e/signed-release-achievements/execution.json) |
| signed-release-auto-game | [Extent](e2e/signed-release-auto-game/report.html) | [Execution](e2e/signed-release-auto-game/execution.json) |
| signed-release-bidding | [Extent](e2e/signed-release-bidding/report.html) | [Execution](e2e/signed-release-bidding/execution.json) |
| signed-release-home-profile | [Extent](e2e/signed-release-home-profile/report.html) | [Execution](e2e/signed-release-home-profile/execution.json) |
| signed-release-smoke | [Extent](e2e/signed-release-smoke/report.html) | [Execution](e2e/signed-release-smoke/execution.json) |

[Testing strategy](../../../docs/testing/README.md)
