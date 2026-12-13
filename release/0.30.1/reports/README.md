# Rapoarte de calificare

## Pe scurt

Dosarul leagă APK-ul semnat de sursă, diff, deciziile de test și dovezile originale.

## Calificare

| Etapă | Rezultat | Dovezi |
| --- | --- | --- |
| APK | PASS | [Identitate](apk-identity.json) · [Semnare](signing-compatibility.json) · [Metadatele versiunii](diagnostics/apk-entry-diff.json) |
| Selecție | MAINTENANCE | [Diff](selection.json) · [Plan](qualification-plan.json) |
| Documentație | 175 reutilizate, 35 selectate | [Revizie pe metodă](diagnostics/documentation-method-review.json) · [Decizii](component/atf-tests-documentation/attempts/source-repair.json) |
| Întrerupere nativă | RECOVERED | [Încercarea inițială](diagnostics/android-recovery/original-attempt.json) · [Recuperare](diagnostics/android-recovery/recovery.json) |
| Fluxuri Android ale aplicației | NOT_RUN | [Diff și criterii](qualification-plan.json) |
| Continuare | PASS | [Timpii componentelor](component/timing.json) · [Singurul caz eșuat, recuperat](diagnostics/orchestration-timeout-recovery.json) |
| LangGraph | Reluat | [Verificare](diagnostics/langgraph-component-resume.json) |

Întreruperea controlată a folosit APK-ul 0.30.0 semnat. Dovada verifică lansatorul și recuperarea utilizatorului Android.

## Colecții de componente

REUSE păstrează o colecție calificată. SELECTED păstrează PASS admise și rulează ID-urile JUnit afectate. RUN urmează politica de dependențe a colecției.

| Colecție | Decizie | PASS | Dovezi |
| --- | --- | --- | --- |
| atf-validation | REUSE | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 318 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | MATCH | 154 | [Extent](component/atf-tests/component-report.html) |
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
| atf-tests-provenance | MATCH | 125 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | MATCH | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | MATCH | 35 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RESUMED | 154 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | MATCH | 85 | [Extent](component/atf-tests-reporting/component-report.html) |

[Checkpointuri originale](component/invocation-originals.json) · [Decizii de reutilizare](component/component-reuse.json) · [Invocări repetate](diagnostics/repetition-census.json) · [Strategia de testare](../../../docs/testing/README.md)
