# Uneltele intrărilor pentru publicare

## Pe scurt

Aceste unelte Node.js aparțin consumatorului raportării și guvernanței livrării. Ele validează identitatea înregistrărilor capturate, selectează invocări întregi și înregistrează integritatea dosarului fixat, fără a recalcula rezultatul jocului.


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Source["Snapshot de surse"] -->|selectează| Plan["Plan de calificare"]
    Plan -->|declară verificări| Evaluate["Evaluator RAG"]
    Receipts["Candidat și<br/>recepții"] -->|reconciliază| Evaluate
    Evaluate -->|scrie| Verdict["READY / BLOCKED"]
```

<details>
<summary><strong>Legendă — responsabilitate și limita verificării</strong></summary>

- Selectorul determină verificările necesare din intrări identificate; evaluatorul reconciliază planul, sursa, candidatul și dovezile colectate.
- Scrie o decizie pentru revizuire, fără a executa un scenariu Android lipsă sau a acorda autoritate de publicare.
- Comenzile de mai jos păstrează locații separate pentru intrări și ieșire.

</details>

## Contract și verificare

[whist-report-input.mjs](whist-report-input.mjs) deține selecția și inventarul populației native. [Testele sale](whist-report-input.test.mjs) verifică identități duplicate, surse contradictorii, omisiuni și păstrarea eșecurilor declarate.

Din rădăcina proiectului:

```powershell
node --test atf-tests/tools/whist-report-input.test.mjs
```

Datele selectate rămân aceleași obiecte evaluate, în ordinea declarată. [Politica prezentării](../../docs/testing/reporting/ATF_Presentation.md) și [auditul publicării](../../docs/testing/reporting/ATF_Audit.md) definesc etapele ulterioare.

## Înregistrarea integrității livrării

[record-release-integrity.mjs](record-release-integrity.mjs) citește versiunea activă din index și înregistrează mărimea și SHA-256 pentru toate fișierele ei, fără manifestul autoreferențial. Refuză căile simbolice și schimbarea inventarului ori a manifestului în timpul pregătirii; scrierea folosește un fișier temporar și înlocuire atomică.

```powershell
node atf-tests/tools/record-release-integrity.mjs
```

`--project <root>` și `--version <version>` permit o rădăcină și o ediție explicite. Unealta nu execută teste și nu promovează calificarea; [verificatorul Java](../src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseIntegrity.java) confruntă separat octeții și rezultatele JUnit. [Componentele manifestului](../src/test/java/atf/tests/governance/documentation/release/integrity/ManifestIntegrityComponentTest.java) exercită și lansatorul real pe fișiere temporare, inclusiv pe căi cu spații și diacritice.

<a id="compact-report-store"></a>

## Stocarea compactă a rapoartelor

Folosiți [stocarea compactă](compact-report-store.mjs) pentru a păstra un candidat sigilat într-un dosar extern. Creați un director nou pentru pachet. Pachetul păstrează manifestul original și o singură copie pentru fiecare corp text Extent identic după SHA-256, în toate rapoartele HTML ale candidatului.

```powershell
node ./atf-tests/tools/compact-report-store.mjs pack --candidate $candidate --output $compact
```

[Lansatorul RAG](../../release-tools/scripts/README.md#compact-candidate-handoff) restaurează și verifică fișierele canonice înainte de admitere. [Testele stocării](compact-report-store.test.mjs)

<a id="published-report-store"></a>

## Stocarea rapoartelor publicate și auditul offline

| Pas | Rezultat verificat |
|---|---|
| `prepare-compact` | Proiecție externă a dosarului `PREPARED` cu manifestul asociat verdictului `READY_FOR_HUMAN_REVIEW`. Comanda rulează offline. |
| `pack-published` | Format compact pentru auditul de calificare sigilat sau ediția finală care intră în Git sub `artifacts/<version>/`. |
| `audit-retained-release` | Verificarea inventarului logic dintr-o referință Git fixată, cu sursa etichetată și, opțional, dovezile unui flux pe APK-ul semnat. |
| `restore-published` | Fișiere canonice într-un director extern nou. Manifestul, căile fișierelor și valorile SHA-256 coincid exact. |

Proiecția publicată păstrează `release-validation.json`, fișierele obișnuite și pagini HTML de orientare la linkurile către rapoarte. `reports/compact/` conține șabloanele, indexul și un singur fișier cu câte un exemplar per SHA-256 pentru fiecare corp de observație eligibil. Auditul Git reconstruiește octeții originali ai raportului înainte de verificarea manifestului. [Adaptorul de pregătire și livrare](../../release-tools/scripts/README.md#compact-publication) · [Testele publicării](compact-publication.test.mjs)

Rulați [înregistrarea integrității](record-release-integrity.mjs) pe dosarul canonic înainte de împachetare. După schimbarea stării de publicare sau a recipiselor, înregistrați integritatea canonică finală și împachetați ediția într-un director nou.

```powershell
node ./atf-tests/tools/compact-report-store.mjs pack-published --candidate $sealedDossier --output $compactEdition
node ./atf-tests/tools/audit-retained-release.mjs --repo . --ref origin/main --version $version --flow signed-release-smoke
node ./atf-tests/tools/compact-report-store.mjs restore-published --store ./artifacts/$version --output $restored
```

- Sigilați fișierele obișnuite. Împachetați sursele extrase și recipisele lor, copiați fișierele generate sub `reports/component/` și actualizați integritatea candidatului înainte de RAG.
- Indexul reutilizează octeții identici declarați deja în dosar și stochează un exemplar din fiecare corp rămas. Arhivele istorice rămân lizibile în dosarele lor originale. [Stocarea invocărilor](invocation-body-store.mjs)

```powershell
node ./atf-tests/tools/invocation-body-store.mjs pack --candidate $candidate --output $invocationStore `
    --originals $originals --originals-seal $originalsSeal
node ./atf-tests/tools/invocation-body-store.mjs restore --candidate $restored --output $restoredInvocations
```

Pentru dovezile moștenite, folosiți împreună `--inherited` și `--inherited-seal`. Restaurați membrii invocărilor din dosarul canonic într-un director extern nou.

## Evaluarea RAG a candidatului

[Selectorul](plan-release-tests.mjs) compară inventarul fixat cu ultima sursă publicată relevantă din catalog. Generează planul de selecție și grupurile E2E cerute înainte de build. [Evaluatorul](evaluate-release-rag.mjs) recalculează selecția și confruntă planul, manifestul, payload-ul și snapshot-ul APK. [Comanda de selecție](../../docs/testing/execution/ATF_ReleaseEvidence.md#selecția-testelor-din-diff)

- [Perimetrul suitei](component-evidence-scope.mjs) stabilește când se poate reutiliza o execuție. Pentru colecțiile Gradle, documentația și intrările exclusiv Maven ori Android E2E nu invalidează dovada aplicației; sursele, configurația de compilare, dependențele și căile necunoscute cer selecție nouă. [Pregătirea dovezilor](prepare-component-reuse.mjs) și evaluatorul folosesc aceleași verificări pentru receipt-uri și hash-uri. Lansatorul componentelor folosește această pregătire la cerere.
- Dovezile E2E native pot fi readmise după schimbări exclusiv de verificare numai dacă octeții APK-ului, intrările runtime Android și intrările scenariilor rămân identice. Lista permisă include surse de teste de guvernanță și cataloagele dependențelor componentelor și ale sigiliilor cititorilor; sursele aplicației și scenariile Android necesită E2E nou. Receipt-ul de execuție original, identitatea sursei și raportul rămân neschimbate.
- Politica pe versiuni stabilește grupurile Maven și Gradle obligatorii. Fiecare grup are propriul Extent și receipt.

```powershell
$ProjectRoot = (Get-Location).Path
node .\atf-tests\tools\evaluate-release-rag.mjs `
  --project-root $ProjectRoot `
  --candidate-dir $CandidateDir `
  --source-root $SourceSnapshotDir `
  --plan-file $QualificationPlan `
  --output $VerdictFile
```

Verdictul este JSON cu citări prin cale, SHA-256 și JSON Pointer/linie. Include bytes planului în Base64 UTF-8 la `qualificationPlan.contentBase64`; hash-ul păstrează identitatea planului și permite revizuirea fără o copie temporară externă. Singura scriere este `$VerdictFile`, în afara tuturor intrărilor.

- Codul `0` înseamnă `READY_FOR_HUMAN_REVIEW`; `2` înseamnă `BLOCKED`; `1` indică intrare sau invocare invalidă.
- Înaintea reviziei umane se cer receipt-uri legate prin hash pentru componente, build APK, identitate și semnare.
- Starea publicată cere și receipt pentru descărcarea în modul de acces declarat. Pentru GitHub se verifică și retenția celor două ediții, inclusiv tagurile și asset-urile. [Comanda de colectare](../../docs/testing/ATF_ReleaseQualification.md#retenția-pe-github-după-publicare)
- [Planul per flux](prepare-android-e2e.mjs) și evaluatorul folosesc aceleași verificări pentru HTML, PNG și chitanțe. [Importul](apply-android-e2e.mjs) aduce dovada nouă în candidatul fixat. [Contractul lansatorului](../../docs/testing/execution/ATF_QualificationExecution.md#rularea-și-reluarea-unui-flux-pe-apk-semnat)
- E2E neexecutat rămâne `NOT_RUN`; schimbarea unui flux utilizator cere grupuri E2E Extent trecute.

Evaluatorul confruntă inventarul complet al snapshot-ului cu manifestul. Revizia operatorului verifică indexul Git, arborele de promovare și publicarea. Contractul și oracolele sunt descrise în [calificarea release-ului](../../docs/testing/ATF_ReleaseQualification.md) și la [regresiile evaluatorului](../../docs/testing/ATF_ReleaseQualification.md#regresiile-evaluatorului).

[Modulul de integrare](../README.md) · [Laboratorul AI](../../whist-lab-app/ai-lab/README.md)

## Măsurare și reproducere

- [Cronologia](assemble-release-timeline.mjs) combină chitanțele proceselor și păstrează intervalele suprapuse. [Procedura de calificare](../../docs/testing/execution/ATF_QualificationExecution.md#cronologia-calificării)
- [Verificatorul Git](verify-release-git-snapshot.mjs) confruntă inventarul și octeții, inclusiv EOL, și verifică payload-ul publicat înainte de curățare. [Contractul de retenție](../../docs/platform/ATF_ReleaseRetention.md#curățarea-locală-după-livrare)

- Pentru un checkout separat, opțiunea `--local-release` sincronizează numai ediția curentă, după verificarea verdictului, tagului și payload-ului din Git. [Procedura de sincronizare](../../docs/platform/ATF_ReleaseRetention.md#sincronizarea-dosarului-local-cu-versiunea-curentă)
