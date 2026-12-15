# Rapoarte de calificare

## Pe scurt

Dosarul leagă APK-ul semnat de sursă, testele selectate și dovezile originale.

## Calificare

| Etapă | Rezultat | Dovezi |
| --- | --- | --- |
| APK | PASS | [Identitate](apk-identity.json) · [Semnare](signing-compatibility.json) · [Intrări calificate](diagnostics/apk-qualified-inputs.json) |
| Selecție | MAINTENANCE | [Diferențe](selection.json) · [Plan de calificare](qualification-plan.json) |
| Android | NOT_RUN | [Plan de calificare](qualification-plan.json) |

## Colecții de componente

| Colecție | Decizie | Invocări preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | REUSE | 19 | 0 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 40 | 182 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | 0 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | 0 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | 0 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | 0 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | 0 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | 0 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | 0 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | 0 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | 0 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | RUN | 0 | 21 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 52 | 169 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 73 | 66 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 17 | 59 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 36 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 28 | 186 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 85 | 170 | [Extent](component/atf-tests-reporting/component-report.html) |

**Legendă.** `REUSE` preia colecția originală în instantaneul curent. `RUN` înregistrează invocări noi pe acest instantaneu.

[Checkpointuri originale](component/invocation-originals.json) · [Originale preluate și instantaneele lor de sursă](component/invocation-inherited.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Auditul preluării din checkpoint](diagnostics/checkpoint-replay-audit.json) · [Timpi](component/timing.json)

[Strategia de testare](../../../docs/testing/README.md)
