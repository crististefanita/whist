# Rapoarte de calificare

## Pe scurt

[Identitatea APK](apk-identity.json) · [Semnarea](signing-compatibility.json) · [Planul de calificare](qualification-plan.json)

## Colecții de componente

| Colecție | Decizie | Preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 71 | 83 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 56 | 154 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 75 | 52 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 26 | 29 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 18 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 44 | 110 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | REUSE | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

[Selecție](selection.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Decizii din checkpointul publicat](diagnostics/published-invocation-plan.json) · [Timpi](component/timing.json)

## Fluxuri Android

La execuția Android s-au schimbat doar metadatele versiunii. Proba nativă are recipisă proprie.

## Observații native Android

| Probă | PASS | Observații pe APK-ul semnat |
| --- | ---: | --- |
| Masă compactă | 8/8 | 3–6 jucători, RO și EN, text la 130%. Locuri fixe, fără marcaj de tură rămas pe ecranul de punctaj și revenire la licitare manuală după AutoGame. |
| Numele din profil | 2/2 | RO și EN. Litere Unicode suplimentare, limita de intrare, selecția și păstrarea numelui după repornire. |

[Dovezi native și observații originale](diagnostics/native-android/receipt.json)

## Reluarea calificării și integrarea live

[Integrare verificată](diagnostics/live-reconciliation.json)

[Dovezi păstrate după întrerupere](diagnostics/component-resume/handoff.json)


[Invocările eșuate și intrările reluării](diagnostics/failed-invocation-retry/execution.json)

[Strategia de testare](../../../docs/testing/README.md)
- [Reluarea LangGraph după sigilare](diagnostics/rag/complete-recheck.json)
