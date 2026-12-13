# Calificarea Whist 0.30.0

[Strategia de testare](../../../docs/testing/README.md) definește porțile de release.

```mermaid
flowchart LR
  OLD[Recipise 0.29.9] -->|compară sigiliile| SCOPE{Selecție și admitere}
  SCOPE -->|original admis| AI[Raportul AI păstrat]
  SCOPE -->|afectat sau invalid| COMP[Componente selectate]
  APK[APK 0.30.0 semnat] -->|rulează pe API 28| NATIVE[Scenarii Android]
  AI -->|citează rezultatele originale| RAG[Verdict de release]
  COMP -->|citează rezultatele selectate| RAG
  NATIVE -->|citează fluxurile semnate| RAG
```

<details>
<summary><strong>Legendă — recipise publicate</strong></summary>

- Reutilizarea păstrează raportul AI original. Execuția componentelor aduce rezultatele afectate.
- APK-ul semnat leagă dovezile Android folosite pentru verdict.

</details>

| Dovadă | Recipisă |
| --- | --- |
| APK semnat și versiune | [Identity](apk-identity.json) |
| Semnare pentru actualizare | [Certificate continuity](signing-compatibility.json) |
| Build și diff editorial | [Build](build.log) · [Input comparison](apk-build-source-admission.json) |
| Selecție și recipise originale | [Diff](selection.json) · [Admission](component/component-reuse.json) · [Invocation archive](component/invocation-originals.json) |
| Recreare pe API 28 | [Measured viewport](viewport-native-observation.json) |
| Reconstrucție din Git | [Byte recipe](diagnostics/source-reconstruction.json) |
| Readmitere după modificări editoriale | [Seven native receipts](diagnostics/android-editorial-readmission.json) |
| Timpi pe etape | [Initial attempt](diagnostics/component-initial-timing.json) · [Resumed attempt](component/timing.json) · [Largest measured invocations](diagnostics/invocation-timing.json) |
| Probe Android controlate | [Native receipts](diagnostics/controlled-android/index.json) |

MATCH păstrează checkpointul cu PASS din această ediție. REUSE admite dovada originală a unei ediții anterioare. RUN execută grupa programată.

| Componentă | Decizie | Invocări | Recipisă |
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

| Scenariu Android semnat | Verdict |
| --- | --- |
| history-release-sanity | PASS |
| responsive-ui-sanity | PASS |
| signed-release-achievements | PASS |
| signed-release-auto-game | PASS |
| signed-release-bidding | PASS |
| signed-release-home-profile | PASS |
| signed-release-smoke | PASS |
