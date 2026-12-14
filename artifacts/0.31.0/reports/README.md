# Rapoarte de calificare

## Pe scurt

Dosarul leagă APK-ul semnat de sursă, testele selectate și dovezile originale.

## Calificare

| Etapă | Rezultat | Dovezi |
| --- | --- | --- |
| APK | PASS | [Identitate](apk-identity.json) · [Semnare](signing-compatibility.json) · [Intrări calificate](diagnostics/apk-qualified-inputs.json) |
| Selecție | USER_FLOW | [Diferențe](selection.json) · [Plan de calificare](qualification-plan.json) |
| Corpus | 8 metode revizuite | [Intrări și decizii observate](diagnostics/corpus-invocation-review.json) · [Proba selectorului](diagnostics/corpus-selector-proof.json) |
| Android | PASS | [Plan de calificare](qualification-plan.json) · [Motivele selecției](diagnostics/native-scope-reasons.json) |

## Colecții de componente

| Colecție | Decizie | Invocări preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 0 | 154 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 20 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 0 | 210 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 0 | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 54 | 1 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | REUSE | 35 | 0 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 0 | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | REUSE | 85 | 0 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legendă.** `REUSE` preia colecția originală în instantaneul curent. `RUN` înregistrează invocări noi pe acest instantaneu.

[Checkpointuri originale](component/invocation-originals.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Auditul relansărilor](diagnostics/repeat-execution-audit.json) · [Timpi](component/timing.json)

[Originale preluate și instantaneele lor de sursă](component/invocation-inherited.json)

[Pachetul Reporting și reutilizarea compilării](diagnostics/packaged-reporting-observation.json)

[Strategia de testare](../../../docs/testing/README.md)
