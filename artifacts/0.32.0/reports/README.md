# Rapoarte de calificare

## Pe scurt

[Identitatea APK](apk-identity.json) · [Semnarea](signing-compatibility.json) · [Planul de calificare](qualification-plan.json)

## Colecții de componente

| Colecție | Decizie | Preluate | Executate | Dovezi |
| --- | --- | ---: | ---: | --- |
| atf-validation | RUN | 0 | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | REUSE | 319 | 0 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | RUN | 67 | 87 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | RUN | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | RUN | 0 | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | RUN | 0 | 108 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | RUN | 0 | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | RUN | 0 | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | RUN | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | RUN | 0 | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | RUN | 0 | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | RUN | 0 | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | REUSE | 21 | 0 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | RUN | 50 | 160 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | RUN | 0 | 127 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | RUN | 11 | 44 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | RUN | 17 | 18 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | RUN | 32 | 122 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | RUN | 0 | 86 | [Extent](component/atf-tests-reporting/component-report.html) |

[Selecție](selection.json) · [Decizii pe invocare](diagnostics/selection-totals.json) · [Auditul reluărilor](diagnostics/draft-repeat-observation-0320.json) · [Timpi](component/timing.json)

## Fluxuri Android

- [history-release-sanity](e2e/history-release-sanity/report.html)
- [signed-release-achievements](e2e/signed-release-achievements/report.html)
- [signed-release-auto-game](e2e/signed-release-auto-game/report.html)
- [signed-release-bidding](e2e/signed-release-bidding/report.html)

## Layout în browser

[Trasarea HTTP de referință](diagnostics/web16-baseline.log) · [Proba candidatului în Edge](diagnostics/web16-candidate.log)

APK-ul și Chrome reiau aceeași salvare pe Android 9. Chrome rămâne la licitația botului. WEB-07 și acceptanța nativă WEB-16 rămân deschise. [Diagnostic reluare](diagnostics/web07-paired-resume-diagnostic.json)

## Integrare în live

Reporting j35 a intrat pe ambele ramuri live în timpul calificării. Ediția semnată păstrează commitul sursă. Integrarea live păstrează ambele istorii și verifică separat controlul pentru consumul Reporting. [Integrare verificată](diagnostics/live-reconciliation.json) · [Dovada de consum](diagnostics/reporting-j35/result.json)

[Strategia de testare](../../../docs/testing/README.md)
