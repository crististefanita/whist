# Calificarea livrării 0.26.0

## Rezumatul rezultatelor

- APK candidat: WhistLab-0.26.0.apk
- SHA-256 APK: `ba4fad67af1fcd9758fffdd67bddad0ef5113120ed9c571bab636d2d876cb692`
- Colecții de componente: 18; 16 reutilizate, 1 recuperată după un timeout limitat și 1 grup de raportare reîmprospătat după verificarea legării sursei în RAG.
- Invocări unice de componentă: 1746; zero eșecuri, erori sau cazuri omise.
- E2E Android: 7/7 PASS, reutilizate pentru APK-ul semnat cu SHA-256 identic octet cu octet. Nu a fost necesară o nouă rulare pe emulator.
- Capturile Extent sunt inline în Base64; nu este inclus un director separat pentru imagini.
- Descărcarea APK-ului publicat: răspuns GitHub autentificat 200, octeți și SHA-256 exacți, cu CRC-urile tuturor intrărilor ZIP verificate în [receipt-ul distribuției](distribution-verification.json).

## Rapoarte de componentă

- [atf-test-android](./component/atf-test-android/component-report.html) · [receipt-ul execuției](./component/atf-test-android/execution.json)
- [atf-tests](./component/atf-tests/component-report.html) · [receipt-ul execuției](./component/atf-tests/execution.json)
- [atf-tests-android](./component/atf-tests-android/component-report.html) · [receipt-ul execuției](./component/atf-tests-android/execution.json)
- [atf-tests-documentation](./component/atf-tests-documentation/component-report.html) · [receipt-ul execuției](./component/atf-tests-documentation/execution.json)
- [atf-tests-github](./component/atf-tests-github/component-report.html) · [receipt-ul execuției](./component/atf-tests-github/execution.json)
- [atf-tests-orchestration](./component/atf-tests-orchestration/component-report.html) · [receipt-ul execuției](./component/atf-tests-orchestration/execution.json)
- [atf-tests-provenance](./component/atf-tests-provenance/component-report.html) · [receipt-ul execuției](./component/atf-tests-provenance/execution.json)
- [atf-tests-reporting](./component/atf-tests-reporting/component-report.html) · [receipt-ul execuției](./component/atf-tests-reporting/execution.json)
- [atf-validation](./component/atf-validation/component-report.html) · [receipt-ul execuției](./component/atf-validation/execution.json)
- [release-tools](./component/release-tools/component-report.html) · [receipt-ul execuției](./component/release-tools/execution.json)
- [whist-lab-app-achievements](./component/whist-lab-app-achievements/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-achievements/execution.json)
- [whist-lab-app-atf-card-table-ui](./component/whist-lab-app-atf-card-table-ui/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-atf-card-table-ui/execution.json)
- [whist-lab-app-bidding](./component/whist-lab-app-bidding/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-bidding/execution.json)
- [whist-lab-app-card-table-core](./component/whist-lab-app-card-table-core/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-card-table-core/execution.json)
- [whist-lab-app-commands](./component/whist-lab-app-commands/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-commands/execution.json)
- [whist-lab-app-display](./component/whist-lab-app-display/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-display/execution.json)
- [whist-lab-app-history](./component/whist-lab-app-history/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-history/execution.json)
- [whist-lab-app-rules](./component/whist-lab-app-rules/component-report.html) · [receipt-ul execuției](./component/whist-lab-app-rules/execution.json)

## Rapoarte E2E Android

- [history-release-sanity](./e2e/history-release-sanity/report.html) · [receipt-ul execuției](./e2e/history-release-sanity/execution.json)
- [responsive-ui-sanity](./e2e/responsive-ui-sanity/report.html) · [receipt-ul execuției](./e2e/responsive-ui-sanity/execution.json)
- [signed-release-achievements](./e2e/signed-release-achievements/report.html) · [receipt-ul execuției](./e2e/signed-release-achievements/execution.json)
- [signed-release-auto-game](./e2e/signed-release-auto-game/report.html) · [receipt-ul execuției](./e2e/signed-release-auto-game/execution.json)
- [signed-release-bidding](./e2e/signed-release-bidding/report.html) · [receipt-ul execuției](./e2e/signed-release-bidding/execution.json)
- [signed-release-home-profile](./e2e/signed-release-home-profile/report.html) · [receipt-ul execuției](./e2e/signed-release-home-profile/execution.json)
- [signed-release-smoke](./e2e/signed-release-smoke/report.html) · [receipt-ul execuției](./e2e/signed-release-smoke/execution.json)

## Urma de audit

- [Planul RAG](./qualification-plan.json) leagă commitul sursei, selecția determinată de diff, selecțiile de componente și fluxurile E2E obligatorii.
- [Manifestul intrărilor sursei](./apk-inputs.json) fixează 1619 fișiere la commitul `6f36b0d6785acde9611209a8f1a09eee5879aa9f`.
- [Harta reutilizării componentelor](./component/component-reuse.json) și instantaneele per origine păstrează filiația dovezilor. Suita de proveniență recuperată include încercările inițiale și reluate.
- [Diagnosticele build-ului și semnatarului](./diagnostics/) leagă identitatea APK-ului semnat.
- Extent canonic: [raportul principal de componentă ATF](component/atf-tests/component-report.html).

## Strategia comună de testare

Raportul urmează [strategia de testare ATF](../../../docs/testing/README.md), inclusiv selecția determinată de diff și matricea module × nivel de testare.
