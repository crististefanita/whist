# Rapoarte de calificare

## Pe scurt

Dosarul leagă APK-ul semnat de sursă, testele selectate și dovezile originale.

## Calificare

| Etapă | Rezultat | Dovezi |
| --- | --- | --- |
| APK | PASS | [Identitate](apk-identity.json) · [Semnare](signing-compatibility.json) · [Intrări APK](diagnostics/apk-entry-diff.json) · [Intrări APK calificate](diagnostics/apk-qualified-inputs.json) |
| Selecție | MAINTENANCE | [Diff](selection.json) · [Plan](qualification-plan.json) |
| Documentație | 194 preluate, 16 selectate | [Revizia corecției](diagnostics/handoff-draft-review.json) · [Decizii pe invocare](component/atf-tests-documentation/attempts/source-repair.json) |
| Alte colecții ATF | 211 preluate, 312 selectate | [Revizie pe colecție](diagnostics/handoff-draft-review.json) |
| Corecție verificată | PASS | [Probă țintită](diagnostics/draft-correction-proof.json) |
| Fluxuri Android ale aplicației | NOT_RUN | [Plan](qualification-plan.json) |

## Colecții de componente

| Colecție | Decizie | PASS | Dovezi |
| --- | --- | --- | --- |
| atf-validation | REUSE | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | SELECTED | 154 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | REUSE | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | REUSE | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | REUSE | 108 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | REUSE | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | REUSE | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | REUSE | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | REUSE | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | REUSE | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | REUSE | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 20 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | SELECTED | 210 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | SELECTED | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | SELECTED | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | SELECTED | 35 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | SELECTED | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | REUSE | 85 | [Extent](component/atf-tests-reporting/component-report.html) |

[Checkpointuri originale](component/invocation-originals.json) · [Decizii de reutilizare](component/component-reuse.json) · [Timpi](component/timing.json)

[Strategia de testare](../../../docs/testing/README.md)
