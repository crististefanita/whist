# Rapoarte de calificare

## Pe scurt

[Identitatea APK](apk-identity.json) · [Semnarea](signing-compatibility.json) · [Planul de calificare](qualification-plan.json)

## Colecții de componente

| Colecție | Decizie | Preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 99 | 55 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 0 | 110 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 168 | 42 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 127 | 0 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 41 | 14 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 35 | 0 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 124 | 30 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legendă.** REUSE admite o recipisă anterioară completă. RUN compune recipisa pentru sursa curentă. Coloanele numără invocări unice. Reluările după FAIL apar separat.

[Selecție](selection.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Decizii din checkpointul publicat](diagnostics/published-invocation-plan.json) · [Timpi](component/timing.json)

## Calificare Android

Aplicația își actualizează metadatele versiunii. APK-ul semnat și certificatul de semnare sunt verificate.


## Reluarea calificării și integrarea live

[Integrare verificată](diagnostics/live-reconciliation.json)

[Observația Android pe profil compact](diagnostics/and-02/receipt.json).

[Reluări Android](diagnostics/android-retries.json).

[Probă de browser întreruptă](diagnostics/browser-worker-recovery.json).

[Comparația intrărilor compilatorului](diagnostics/compiler-input-diff.json).

[Cele 58 de invocări din runda anterioară](diagnostics/prior-58-carry-forward.json). Comparația păstrează ID-urile exacte și decizia fiecărei invocări.
- [Admiterea colecțiilor întregi](diagnostics/whole-collection-admission.json)
- [Selecția și controalele release-tools](diagnostics/release-tools-selection.json)
- [Tranziția de versiune și candidatul anterior blocat](diagnostics/version-transition.json)
- [Finalurile de linie ale sursei](diagnostics/candidate-source-endings.json)
- [Controale protejate și capturi păstrate](diagnostics/protected-controls/proof.json)
- [Controale de finalizare LangGraph preluate](diagnostics/langgraph-controls-carried.json)

[Dovezi păstrate după întrerupere](diagnostics/automatic-resume.json)
- [Timpii încercării inițiale](diagnostics/initial-attempt-timing.json)

[Invocările eșuate și dovezile recuperării](diagnostics/retry-attempts.json)

[Strategia de testare](../../../docs/testing/README.md)
- [Reluarea LangGraph după sigilare](diagnostics/rag/complete-recheck.json)
- [Repetarea publicării recipisei LangGraph](diagnostics/rag/complete-repeat.json)
- [Reluarea pauzei sigilate LangGraph](diagnostics/rag/pause-replay.json)
