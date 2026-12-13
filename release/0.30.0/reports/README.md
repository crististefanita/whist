# Whist 0.30.0 qualification

[Testing strategy](../../../docs/testing/README.md) defines the release gates.

```mermaid
flowchart LR
  OLD[0.29.9 receipts] -->|compare seals| SCOPE{Diff and admission}
  SCOPE -->|original accepted| AI[AI report preserved]
  SCOPE -->|affected or invalid| COMP[Selected component execution]
  APK[Signed 0.30.0 APK] -->|runs on API 28| NATIVE[Android scenarios]
  AI -->|cites original results| RAG[Release verdict]
  COMP -->|cites selected results| RAG
  NATIVE -->|cites signed flows| RAG
```

<details>
<summary><strong>Legend — published receipts</strong></summary>

- Reuse retains the original AI report. Component execution supplies the affected results.
- The signed APK binds the Android evidence used for the verdict.

</details>

| Proof | Receipt |
| --- | --- |
| Signed APK and version | [Identity](apk-identity.json) |
| Upgrade signing | [Certificate continuity](signing-compatibility.json) |
| Build and editorial source delta | [Build](build.log) · [Input comparison](apk-build-source-admission.json) |
| Scope and original component receipts | [Diff](selection.json) · [Admission](component/component-reuse.json) · [Invocation archive](component/invocation-originals.json) |
| Recreation on API 28 | [Measured viewport](viewport-native-observation.json) |
| Reconstruction from Git | [Byte recipe](diagnostics/source-reconstruction.json) |
| Readmission after editorial changes | [Seven native receipts](diagnostics/android-editorial-readmission.json) |
| Timing by stage | [Initial attempt](diagnostics/component-initial-timing.json) · [Resumed attempt](component/timing.json) · [Largest measured invocations](diagnostics/invocation-timing.json) |
| Controlled Android checks | [Native receipts](diagnostics/controlled-android/index.json) |

MATCH keeps a passing checkpoint from this edition. REUSE admits an original from an earlier edition. RUN executes the scheduled group.

| Component | Decision | Invocations | Receipt |
| --- | --- | ---: | --- |
| atf-validation | MATCH | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | MATCH | 318 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | MATCH | 154 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | MATCH | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | MATCH | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 108 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | RUN | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | MATCH | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | MATCH | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | RUN | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | RUN | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | MATCH | 20 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | MATCH | 210 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | MATCH | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | MATCH | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | MATCH | 35 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | MATCH | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | MATCH | 85 | [Extent](component/atf-tests-reporting/component-report.html) |

| Signed Android scenario | Verdict |
| --- | --- |
| history-release-sanity | PASS |
| responsive-ui-sanity | PASS |
| signed-release-achievements | PASS |
| signed-release-auto-game | PASS |
| signed-release-bidding | PASS |
| signed-release-home-profile | PASS |
| signed-release-smoke | PASS |
