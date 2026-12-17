# Rapoarte de calificare

## Pe scurt

[Identitatea APK](apk-identity.json) · [Semnarea](signing-compatibility.json) · [Planul de calificare](qualification-plan.json)

## Colecții de componente

| Colecție | Decizie | Preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 68 | 86 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | RUN | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 0 | 109 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | RUN | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 57 | 153 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 75 | 52 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 11 | 44 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 18 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 42 | 112 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 86 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legendă.** REUSE admite o recipisă anterioară completă. RUN compune recipisa pentru sursa curentă. Coloanele numără invocări unice. Reluările după FAIL apar separat.

[Selecție](selection.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Decizii din checkpointul publicat](diagnostics/published-invocation-plan.json) · [Timpi](component/timing.json)

## Fluxuri Android

Schimbarea mâinii native selectează afișarea și AutoGame.

- [responsive-ui-sanity](e2e/responsive-ui-sanity/report.html)
- [signed-release-auto-game](e2e/signed-release-auto-game/report.html)

## Observații native Android

| Probă | PASS | Observații pe APK-ul semnat |
| --- | ---: | --- |
| Mână de 13 cărți pe profil înalt | 2/2 | 4 jucători, RO și EN, text la 130%. Primul ecran arată toate rangurile și ultima carte integral. O atingere legală lasă 12 cărți. |

[Dovezi native și observații originale](diagnostics/native-android/receipt.json)

## Reluarea calificării și integrarea live

[Integrare verificată](diagnostics/live-reconciliation.json)

[Preflight pentru cititori și invocări reluate anterior](diagnostics/reader-preflight.json)
- [Controale protejate și capturi păstrate](diagnostics/protected-controls/proof.json)
- [Restartul Android și fluxul reluat](diagnostics/android-restart.json)

[Dovezi păstrate după întrerupere](diagnostics/automatic-resume.json)

[Încercările eșuate și browserul folosit la reluare](diagnostics/retry-attempts.json)

[Strategia de testare](../../../docs/testing/README.md)
- [Reluarea LangGraph după sigilare](diagnostics/rag/complete-recheck.json)
