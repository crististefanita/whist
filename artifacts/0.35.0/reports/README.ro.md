# Rapoarte de calificare

## Pe scurt

[Identitatea APK](apk-identity.json) · [Semnare](signing-compatibility.json) · [Plan de calificare](qualification-plan.json) · [Selecție](selection.json)

```mermaid
flowchart LR
    S["Instantaneul sursă"] -->|produce| A["APK semnat"]
    S -->|selectează| C["Colecții de componente"]
    A -->|leagă| E["Fluxuri Android pe APK-ul semnat"]
    C -->|susține| Q["Calificarea versiunii"]
    E -->|susține| Q
```

<details>
<summary><strong>Legendă — dovezile versiunii</strong></summary>

- Colecțiile de componente rulează pe instantaneul sursă fixat.
- Fluxurile Android verifică APK-ul semnat construit din același instantaneu. Ambele trasee de dovezi susțin calificarea versiunii.

</details>

## Colecții de componente

| Colecție | Executate | Admise | Dovadă |
| --- | ---: | ---: | --- |
| atf-validation | 0 | 19 | [Extent](component/atf-validation/component-report.html) |
| atf-test-android | 0 | 325 | [Extent](component/atf-test-android/component-report.html) |
| atf-tests | 0 | 158 | [Extent](component/atf-tests/component-report.html) |
| whist-lab-app-bidding | 0 | 255 | [Extent](component/whist-lab-app-bidding/component-report.html) |
| whist-lab-app-commands | 0 | 128 | [Extent](component/whist-lab-app-commands/component-report.html) |
| whist-lab-app-display | 0 | 112 | [Extent](component/whist-lab-app-display/component-report.html) |
| whist-lab-app-history | 0 | 71 | [Extent](component/whist-lab-app-history/component-report.html) |
| whist-lab-app-achievements | 0 | 28 | [Extent](component/whist-lab-app-achievements/component-report.html) |
| whist-lab-app-atf-card-table-ui | 0 | 10 | [Extent](component/whist-lab-app-atf-card-table-ui/component-report.html) |
| whist-lab-app-ai | 0 | 1 | [Extent](component/whist-lab-app-ai/component-report.html) |
| whist-lab-app-rules | 0 | 40 | [Extent](component/whist-lab-app-rules/component-report.html) |
| whist-lab-app-card-table-core | 0 | 48 | [Extent](component/whist-lab-app-card-table-core/component-report.html) |
| release-tools | 0 | 24 | [Extent](component/release-tools/component-report.html) |
| atf-tests-documentation | 0 | 211 | [Extent](component/atf-tests-documentation/component-report.html) |
| atf-tests-provenance | 0 | 127 | [Extent](component/atf-tests-provenance/component-report.html) |
| atf-tests-android | 0 | 55 | [Extent](component/atf-tests-android/component-report.html) |
| atf-tests-github | 0 | 37 | [Extent](component/atf-tests-github/component-report.html) |
| atf-tests-orchestration | 0 | 157 | [Extent](component/atf-tests-orchestration/component-report.html) |
| atf-tests-reporting | 0 | 86 | [Extent](component/atf-tests-reporting/component-report.html) |

Executate numără invocările observate în această rulare. Admise numără invocările cu dovezi păstrate și compatibile.

## Fluxuri Android pe APK-ul semnat

| Flux | Dovadă | Fișă |
| --- | --- | --- |
| history-release-sanity | [Extent](e2e/history-release-sanity/report.html) | [Execuție](e2e/history-release-sanity/execution.json) |
| responsive-ui-sanity | [Extent](e2e/responsive-ui-sanity/report.html) | [Execuție](e2e/responsive-ui-sanity/execution.json) |
| signed-release-achievements | [Extent](e2e/signed-release-achievements/report.html) | [Execuție](e2e/signed-release-achievements/execution.json) |
| signed-release-auto-game | [Extent](e2e/signed-release-auto-game/report.html) | [Execuție](e2e/signed-release-auto-game/execution.json) |
| signed-release-bidding | [Extent](e2e/signed-release-bidding/report.html) | [Execuție](e2e/signed-release-bidding/execution.json) |
| signed-release-home-profile | [Extent](e2e/signed-release-home-profile/report.html) | [Execuție](e2e/signed-release-home-profile/execution.json) |
| signed-release-smoke | [Extent](e2e/signed-release-smoke/report.html) | [Execuție](e2e/signed-release-smoke/execution.json) |

[Strategia de testare](../../../docs/testing/README.md)
