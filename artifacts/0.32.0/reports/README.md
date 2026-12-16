# Qualification reports

## Overview

[APK identity](apk-identity.json) · [Signing](signing-compatibility.json) · [Qualification plan](qualification-plan.json)

## Component collections

| Collection | Decision | Carried | Executed | Evidence |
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

[Selection](selection.json) · [Invocation decisions](diagnostics/selection-totals.json) · [Repeat audit](diagnostics/draft-repeat-observation-0320.json) · [Timings](component/timing.json)

## Android flows

- [history-release-sanity](e2e/history-release-sanity/report.html)
- [signed-release-achievements](e2e/signed-release-achievements/report.html)
- [signed-release-auto-game](e2e/signed-release-auto-game/report.html)
- [signed-release-bidding](e2e/signed-release-bidding/report.html)

## Browser layout

[Baseline HTTP trace](diagnostics/web16-baseline.log) · [Candidate Edge run](diagnostics/web16-candidate.log)

APK and Chrome resume from the same save on Android 9. Chrome waits for a pending bot bid. WEB-07 and native WEB-16 acceptance remain open. [Resume diagnostic](diagnostics/web07-paired-resume-diagnostic.json)

## Live integration

Reporting j35 advanced on both live branches during qualification. The signed release retains its source commit. The live merge preserves both histories and verifies the separate Reporting consumer control. [Reconciliation](diagnostics/live-reconciliation.json) · [Consumer proof](diagnostics/reporting-j35/result.json)

[Testing strategy](../../../docs/testing/README.md)
