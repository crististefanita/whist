# Calificarea unui release

## Pe scurt

Dosarul candidat grupează planul, rezultatele și rapoartele pentru un APK identificat. Pregătește-l în afara copiei de lucru. Dosarul activ se schimbă după calificare, conform [politicii de retenție](../platform/ATF_ReleaseRetention.md).

Ramura oficială a proiectului este `main`. Publică acolo sursa calificată și fixează tagul versiunii pe commitul verificat.

## Harta mecanismelor

| Decizie | Responsabil | Ce stabilește |
|---|---|---|
| Ce verificări se aplică? | [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md) | Planul derivat din diff-ul protejat și inventarul rezultatelor admisibile. |
| Cum continuă lucrul după o oprire? | [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md) | Runnerul verifică pregătirea izolată, preflight-ul și checkpointurile înainte de a relua lucrul rămas. |
| E dosarul gata de revizie? | [Politica de dovezi pe platforme](../../release-tools/config/release-platform-rag-policy.json) | Evaluatorul consultativ verifică proveniența dovezilor și emite verdictul. |
| Cine publică? | [Fluxul de livrare Android](../platform/ATF_AndroidDelivery.md#android-release-flow) | Operatorul revizuiește dosarul calificat, îl publică și verifică accesul. |

## Ordinea verificărilor

```mermaid
flowchart LR
    SOURCE["Intrări fixate"] -->|compară| DIFF["Diff protejat"]
    DIFF -->|selectează| JVM["Componente"]
    SOURCE -->|alimentează| BUILD["Build Gradle"]
    BUILD -->|produce| APK["APK identificat"]
    APK -->|fixează identitatea pentru| NATIVE["Verificări Android cerute"]
    DIFF -->|selectează| NATIVE
    JVM -->|furnizează| EVIDENCE["Admiterea dovezilor"]
    NATIVE -->|furnizează| EVIDENCE
    EVIDENCE -->|informează| REVIEW["Revizie umană"]
```

<details>
<summary><strong>Legendă — calificare și revizie</strong></summary>

- Raportul de componentă verifică intrările și comparațiile JVM selectate.
- Verificările Android cerute observă interacțiunile cu APK-ul identificat.
- Admiterea verifică proveniența și rezultatul fiecărei dovezi cerute. Operatorul decide publicarea.

</details>

| Pas | Selecție și rezultat necesar |
|---|---|
| 1. Diferență | Fixați în TMP inventarul complet al surselor și bibliotecilor copiate. [Selectorul](execution/ATF_ReleaseEvidence.md#selecția-testelor-din-diff) identifică baza, căile schimbate și probele cerute de fluxurile afectate. |
| 2. Componente | Executați oracolele schimbate și refuzurile relevante. [Componentele Gradle](components/ATF_GradleComponents.md) și [suita istoricului](components/ATF_DisplayComponents.md#raportarea-componentelor-istoricului) capturează contextul și comparațiile. Fiecare selecție Gradle are HTML Extent și receipt proprii, publicate prin `atf-reporting`; JUnit-ul temporar se confruntă cu HTML-ul înaintea eliminării copiilor finale. |
| 3. Publicare | Confruntați exact identitățile și rezultatele JUnit–HTML pe fiecare selecție; inspectați fallback-ul numai dacă a fost selectat și calificat. Verificați cauza originală, abort-ul, lipsa capturii și imaginile inline Base64. XML-ul rămâne oracol temporar, nu raport duplicat în dosarul final. FAIL-urile controlate califică publicatorul și sunt delimitate de testele produsului. |
| 4. HTML | Aplicați [revizia interactivă minimă](reporting/ATF_Audit.md#revizia-interactivă-minimă) pe HTML-ul identificat prin hash; păstrați proprietarii, controalele și limitele probei. |
| 5. APK | Reutilizați candidatul semnat când intrările de build, binarul și verificarea originală corespund. Altfel, construiți snapshot-ul extern fixat și verificați versiunea, SDK-urile, octeții, SHA-256, CRC, semnătura și alinierea. Păstrați identități distincte pentru Debug și Release. |
| 6. Android | Folosiți [dispozitivul Android deja conectat](../platform/ATF_AndroidDelivery.md#android-existing-api28) și rezervarea sa exclusivă. Rulați fluxurile selectate fără dovezi valide. Verificați eliminarea utilizatorului temporar și păstrarea utilizatorului original. E2E joacă cel mult două mâini și ajunge la ecranele de final dintr-un checkpoint legal. |
| 7. Predare | Confruntați sursele live, rapoartele, populația testelor, linkurile și guvernanța relevantă. Arhivați precedentul verificat înaintea înlocuirii dosarului activ și APK-ului. |

<a id="qualified-catalog-context"></a>

## Contextul catalogului calificat

Înaintea execuției, receipt-urile moderne fixează `qualificationContext` în proveniență, checkpoint și rularea rădăcină. Identitatea se reconstruiește din SHA-256 al manifestului sursei, SHA-256 al inventarului complet al release-ului și hash-ul înregistrat pentru `artifacts/index.json`. Reluarea refuză un context lipsă sau străin înaintea reutilizării rezultatelor.

Sigilați manifestul candidatului, notele ediției și commitul imuabil de audit înaintea avansării ramurii publicate. Evaluați mai întâi contextul original al calificării; după publicare, observați separat catalogul live și descărcările. Reconstruiți sursa calificată din Git și repetați verificarea din rețeta salvată înaintea ștergerii datelor intermediare.

| Moment | Contract |
|---|---|
| Calificare | Inventarele copiate și live coincid cu snapshot-ul fixat; modificările reale sau fișierele corupte blochează admiterea. |
| Reutilizare | Rapoartele și receipt-urile păstrează contextul original; noul plan nu le rescrie. |
| Promovare și publicare | Contextul original nu devine o verificare a catalogului curent; retenția GitHub, legăturile și hash-urile descărcate se verifică separat. |
| Dovezi istorice | Rămân explicit fără context modern; nu se inventează retrospectiv o identitate de calificare. |

```mermaid
flowchart LR
    SNAP[Snapshot sursă și catalog] -->|fixează| CONTEXT[Identitate calificată]
    CONTEXT -->|leagă| REPORT[Rapoarte originale]
    CONTEXT -->|verifică aceeași identitate| RESUME[Reluare]
    REPORT -->|păstrează observația originală| DELIVERY[Publicare]
    DELIVERY -->|observă separat| LIVE[Catalog, legături și descărcări live]
```

<details>
<summary><strong>Legendă: calificarea și livrarea au observații separate</strong></summary>

- Un rezultat explică sursa și catalogul văzute la execuție.
- Publicarea poate adăuga rapoarte; probele anterioare nu sunt reetichetate drept observații curente.

</details>

## Organizarea dosarului candidat

| Intrare | Conținut canonic |
|---|---|
| `README.md` | Pașii în ordine, selecțiile efective, starea fiecăreia și legăturile către rezultate. |
| `qualification.json` | Inventarul selecțiilor, comenzi, surse, hash-uri și limite; un pas neexecutat rămâne `PENDING`, fără total dedus. |
| `component/` | HTML-ul auditat al suitei și fallback-ul calificat, cu inputuri și comparații capturate în timpul testului. |
| `e2e/` | HTML-ul execuției Android identificată; republicarea istorică își păstrează proveniența. |
| `diagnostics/` | Numai dovezi distincte justificate: rezultat JUnit nemigrat, semnătură, crash ori control al randării. |

Nu copiați PNG/XML/JSON deja incluse integral în HTML după confruntarea octeților și a accesului offline. Păstrați încă dovezile unice necesare și declarați excepția; [predarea compactă](reporting/ATF_Handoff.md#livrabil-compact-și-excepții) deține criteriul complet.

## Contractul rapoartelor pe suite

Fiecare selecție primară de componentă sau E2E executată deține un raport Extent canonic și o recipisă de execuție. Selecțiile unitare păstrează rezultatele JUnit.

- Căile sunt unice: componenta folosește `reports/component/{group}/component-report.html`; E2E folosește `reports/e2e/{suite}/report.html` și `execution.json` alături.
- Rapoartele E2E scurte încorporează capturile PNG în Base64. Rapoartele de componentă păstrează intrările și comparațiile așteptat/observat fără poze.
- Rapoartele de componentă și E2E au proprietari diferiți și nu se reunesc într-o populație comună.
- Numărați separat invocările unice unitare/de componentă și fluxurile pe APK-ul semnat. Totalurile E2E nu intră în recensământul invocărilor de componentă.

| Selecție | Receipt-ul minim | Legătura verificată |
|---|---|---|
| Componentă Maven sau Gradle | `execution.json` per grup și receipt-urile comune de sursă | Hash-ul HTML-ului, numărul și rezultatele, proveniența și inventarul sursei corespund manifestului calificat. |
| E2E Android | `execution.json` alături de HTML-ul suitei | APK-ul instalat, versiunea, commitul și amprenta sursei, protocolul, rezultatele, hash-ul Extent și numărul imaginilor PNG inline corespund manifestului și raportului. |

- Manifestul de release hash-ează separat HTML-ul și receipt-ul.
- Evaluatorul blochează căile lipsă, duplicate sau necanonice, receipt-urile absente și nepotrivirile de rezultate, hash sau proveniență.
- Câmpul `executionReceipt` leagă grupul E2E de receipt-ul alăturat raportului.
- JUnit XML rămâne oracol temporar independent; dosarul final nu păstrează un al doilea raport.
- Dosarul versiunii păstrează capturile raportului încorporate în Base64.

## README-ul dosarului

Prima parte oferă raportul principal și starea calificării. Detaliile rămân schematice, cu o singură sursă pentru fiecare rezultat; README-ul trimite la inventar și la [strategia comună](README.md), fără a copia regulile generale.

| Secțiune | Informație necesară |
|---|---|
| Scop și stare | Proprietatea verificată, baza comparației și starea reală: pregătire, execuție încheiată ori calificare acceptată. |
| Identitate | APK și hash când există, surse/biblioteci și momentul identificării; o amprentă observată ulterior nu este prezentată drept captură inițială. |
| Deschidere | Link direct la HTML-ul canonic și ordinea scurtă de citire: context, invocare, input/acțiune, comparație și captură. |
| Selecții | Selectorul sau comanda și rezultatul fiecărei selecții, cu unitatea numărată, erori și omiteri. |
| Suprapuneri | Relația clasă–suită, parametrizări, checkpoint-uri și aceeași selecție în două renderere; totalurile nu se adună automat. |
| Revizie | Hash-ul HTML-ului, verificarea statică și interactivă efectuată, browserul și proprietarii verificați. |
| Dovezi separate | Pentru fiecare fișier: motiv concret, consumator ori întrebare diagnostică și identitate; JUnit fără comparații capturate își păstrează limita. |
| Limite și pas următor | Cazuri neexecutate, surse schimbate după rulare și criteriul rămas înaintea build-ului sau promovării. |

## Suprafața README-ului public

[Catalogul din `artifacts/`](../../artifacts/README.md) este singura rădăcină de livrare și dovezi a repository-ului. Păstrați snapshoturile de sursă, rezultatele de build și rulările în curs în directorul extern de pregătire.

- **README public.** Pagina principală oferă versiunea curentă și descărcarea directă. RAG verifică identitatea binarului indicat de link pe baza manifestului și a dovezilor.
- **Candidat.** `artifacts/index.json` păstrează edițiile publicate și poate declara `candidateVersion`. Verificați concordanța dintre README și `artifacts/candidate.json` în starea `PREPARED`. Folosiți [canalul de test din ramură](../platform/ATF_AndroidDelivery.md#distribuția-prin-github) pentru acces înainte de calificare.
- **Promovare.** Așezați manifestul și dovezile calificate în `artifacts/<version>/`, actualizați `currentVersion` și `versions`, apoi eliminați `candidateVersion`. Modificarea ulterioară a linkului din README schimbă amprenta surselor și cere reevaluarea.
- **Verificări păstrate.** Păstrați recipisele de calificare independente în [artifacts/qualification](../../artifacts/qualification/README.md), cu identitatea execuției originale. Dovezile candidatului rămân în dosarul lui.
- **Stări:** `PENDING` exprimă un pas neexecutat; `SKIP`/abort exprimă rezultatul invocării. Un rezultat `FAIL` sau o eroare de publicare se păstrează, împreună cu impactul asupra calificării.
- **Istoric:** o probă anterioară poate fi reper explicit, cu binarul și scopul ei. Mutarea documentelor sau actualizarea README-ului nu califică un APK nou.
- **Retratare:** la corecția documentelor, păstrați sursa rezultatelor și descrieți selecția reverificată; o compoziție de rezultate trecute nu devine o singură rulare integrală nouă.

## Comenzi și limite

### Verdictul RAG read-only

Lansatorul evaluează candidatul sigilat față de sursele fixate și planul JSON. [Pilotul opțional Windows](execution/ATF_QualificationExecution.md#rag-verdict-recovery) execută aceleași trei etape.

```mermaid
flowchart LR
    INPUT["Candidat sigilat și plan"] -->|alimentează| ADMIT["Poartă Java pentru dovezi"]
    ADMIT -->|admite intrările| EVAL["Evaluator Node"]
    EVAL -->|scrie octeții verdictului| VERIFY["Poartă Java pentru verdict"]
    VERIFY -->|returnează starea| REVIEW["Responsabilul de livrare"]
```

<details>
<summary><strong>Legendă — dovezi, verdict și decizie</strong></summary>

- Poarta de dovezi verifică manifestul dosarului și inventarul fișierelor.
- Node verifică sursele fixate și dovezile selectate. Fiecare verificare indică sursa, SHA-256 și un JSON Pointer sau o linie.
- Java confruntă verdictul cu dosarul candidatului și sursele. Responsabilul de livrare controlează promovarea.

</details>

| Rezultat | Semnificație |
| --- | --- |
| `0` · `READY_FOR_HUMAN_REVIEW` | Java a admis verdictul după trecerea verificărilor obligatorii. |
| `2` · `BLOCKED` | Java a admis verdictul care identifică verificările eșuate. Păstrați verdictul și dovezile citate. |
| Eroare de lansare sau de admitere | Diagnosticați etapa din ieșirea ei. Un fișier de ieșire devine verdict admis după verificarea Java. |

Scrieți verdictul în afara checkout-ului, a candidatului și a copiei surselor. Verdictul include planul exact în UTF-8 Base64 în `qualificationPlan.contentBase64`.

Înaintea publicării, [admiterea auditului](../../atf-tests/tools/publication-audit.mjs) citește prin Git commitul exact al dosarului. Un snapshot `QUALIFIED`, legat de sursă, păstrează dovezile trecute fără să declare livrarea; sursa lipsă, alt APK, raportul modificat și indexul indirect opresc fluxul înaintea oricărei modificări GitHub.

1. Sigilați hash-urile APK-ului și rapoartelor canonice în manifest înaintea commitului Git de audit calificat.
2. Creați commitul imuabil de audit și folosiți URL-ul lui în notele publicării.
3. Sigilați notele și prezentarea finale, evaluați RAG în același context fixat și publicați prin identitatea jurnalului.

Planul fixează versiunea, canalul (`LOCAL`, `TEST` sau `PRODUCTION`), riscul, platformele, grupurile componente, schimbarea fluxului utilizatorului și decizia E2E cu motiv.

Politica activă ține iOS în așteptare (`platforms.ios.status = PARKED`, `activeReleaseGate = false`). Planurile release-urilor califică doar Android până când o modificare revizuită a politicii activează o cale nativă calificată separat.

### Admiterea schemei de raportare

- Versiunile 1 și 2 ale schemei de calificare pot omite `qualification.reportSchema` numai dacă toate căile declarate pentru rapoartele de componente și E2E sunt HTML.
- Versiunea 3 și cele ulterioare trebuie să declare `ATF_EXTENT_HTML_INLINE_BASE64_V1`.
- `JUNIT_XML_ONLY`, o valoare necunoscută, o declarație modernă absentă sau orice cale de raport non-HTML blochează verdictul.
- JUnit XML este o dovadă temporară independentă; nu poate înlocui Extent HTML canonic.

Contractul de componentă este în [ReleaseRagProvenanceComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java); forma politicii este protejată de [ReleaseRagPlatformGovernanceTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java). Manifestele release-urilor existente nu sunt rescrise pentru a adăuga noul câmp.

### Orchestrare și poarta de adoptare LangGraph

- [Reluați calificarea canonică](execution/ATF_QualificationExecution.md#reluarea-unei-calificări) cu verificările de admitere durabilă ale lansatorului.
- [Auditați rutele înregistrate ale componentelor](execution/ATF_QualificationExecution.md#rularea-pilotului-opțional-pentru-rutele-componentelor) cu pilotul opțional LangGraph.
- [Reluați verdictul consultativ pe Windows](execution/ATF_QualificationExecution.md#rag-verdict-recovery) cu pilotul opțional de recuperare a etapelor.

### Regresiile evaluatorului

Probele Node folosesc același executor cu termen limitat ca verificările Git. Citirea ieșirii începe odată cu procesul, iar diagnosticul copilului se păstrează la eșec. [Probe de componentă](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java)

Suita de componente rulează evaluatorul pe dosare de test locale. Fiecare clasă deține un contract și folosește același lansator al procesului Node.

| Contract | Test de componentă | Ce verifică |
|---|---|---|
| Proveniență | [ReleaseRagProvenanceComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java) | Snapshot, integritatea payload-ului, citarea planului și reutilizarea dovezilor de componentă. |
| Android | [ReleaseRagAndroidComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagAndroidComponentTest.java) | Semnarea, legarea dovezii E2E de APK și sursă, izolarea datelor și selecția fluxului. |
| GitHub | [ReleaseRagGithubComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java) | Modul de acces, identitatea descărcării și retenția GitHub pe inventare simulate. |

La mutarea unui caz, confruntați chitanțele din Extent după metodă, indicele invocării parametrizate și rezultat. Verificați că diferența de identitate se explică prin clasa nouă și că numărul comparațiilor auditate corespunde pentru fiecare invocare.

## Ciclul candidatului

```mermaid
flowchart LR
    PINNED["Sursă fixată"] -->|construiește și verifică| DOSSIER["Dosar pregătit"]
    DOSSIER -->|verificare eșuată| BLOCKED["Blocat"]
    BLOCKED -->|recalifică remedierea| PINNED
    DOSSIER -->|dovezi admise| READY["Gata pentru revizie umană"]
    READY -->|operatorul revizuiește| APPROVED["Aprobat pentru publicare"]
    APPROVED -->|publică și verifică descărcarea| PUBLISHED["Publicat și verificat"]
```

<details>
<summary><strong>Legendă — starea candidatului și responsabilul deciziei</strong></summary>

- Snapshotul sursei APK-ului este reperul pentru compararea intrărilor suitelor.
- RAG verifică dovezile selectate, recipisele, hash-urile și proveniența.
- Operatorul revizuiește `READY_FOR_HUMAN_REVIEW` înainte de promovare. Publicarea păstrează URL-ul verificat al descărcării și hash-ul.

</details>

| Grup Android | Dovadă necesară |
| --- | --- |
| `atf-validation`, `atf-test-android` și [colecțiile ATF responsabile](execution/ATF_CollectionExecution.md#responsabili-independenți-pentru-componentele-atf) | Fiecare suită Maven primară are HTML Extent canonic și rezultate fără FAIL/ERROR/SKIP. |
| `whist-lab-app-commands`, `whist-lab-app-bidding`, `whist-lab-app-history`, `whist-lab-app-display` | Colecțiile Android de bază au fiecare HTML Extent și receipt proprii. Modificările în sursele compilate împreună cer o rulare nouă. |
| `whist-lab-app-achievements` | Colecție introdusă prin `introducedComponentGroupsByPlatform`; `sinceReleaseVersion` o face obligatorie de la pragul declarat. Raportul este separat, iar JUnit XML singur nu satisface poarta. |
| `whist-lab-app-atf-card-table-ui` | Suită JVM distinctă pentru contractele bibliotecii grafice comune; introdusă la `0.20.2`, cu Extent și receipt separat. |
| Fiecare grup selectat | Receipt propriu și intrări identice în perimetrul suitei. `source-provenance.json` păstrează legătura dintre inventarul original, execuție și raport. |

### Limitele pregătirii Maven

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#limitele-pregătirii-maven).

### Snapshot și preflight înainte de Maven

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#snapshot-și-preflight-înainte-de-maven).

<a id="early-release-metadata"></a>

#### Metadatele preliminare ale release-ului

Vezi [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#metadatele-preliminare-ale-release-ului).

### Selecția testelor din diff

Consultă documentul responsabil: [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#selecția-testelor-din-diff).

#### Ownership-ul componentelor și reutilizarea dovezilor

Vezi [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#ownership-ul-componentelor-și-reutilizarea-dovezilor).

### Contracte vizuale și fluxuri obligatorii

| Contract | Modificare permisă | Responsabili de componentă obligatorii | Verificare nativă obligatorie |
|---|---|---|---|
| Tipografia antetului de joc | Inițializatori numerici pentru `TITLE_SP`, `PROGRESS_SP`, `BID_SUMMARY_SP` | `whist-lab-app-display` | `responsive-ui-sanity`, `signed-release-smoke` |
| Tipografia rangurilor cărților | Inițializatori numerici pentru `INDEX_SIZE_SP`, `RANK_SCALE`, `INVERTED_SIZE_DP` | `whist-lab-app-display`, `whist-lab-app-atf-card-table-ui`, `whist-lab-app-card-table-core` | `responsive-ui-sanity`, `signed-release-auto-game`, `signed-release-smoke` |

Vezi [dovada surselor și admiterea dovezilor](execution/ATF_ReleaseEvidence.md#contracte-vizuale-și-fluxuri-obligatorii) pentru selecție și revenirea la verificările implicite.

### Reutilizarea dovezilor de componentă

Consultă documentul responsabil: [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#reutilizarea-dovezilor-de-componentă).

### Proveniența execuției native și a validatorului

Consultă documentul responsabil: [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#proveniența-execuției-native-și-a-validatorului).

### Probe native și porți Android

Consultă documentul responsabil: [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#probe-native-și-porți-android).

### Cronologia calificării

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#cronologia-calificării).

### Promovarea, push-ul și linkul public

Verdictul read-only nu comite, nu împinge și nu publică artefacte. După `READY_FOR_HUMAN_REVIEW`, responsabilul release-ului închide separat fiecare pas:

1. Compară inventarul candidatului cu snapshot-ul calificat, inclusiv fișiere noi și excluderi; confirmă același fingerprint și un arbore Git curat care conține exact sursele calificate.
2. Comite sursele, împinge commit-ul pe `main` și creează tag-ul versiunii numai pe commit-ul verificat. Build-ul și manifestul trebuie să identifice acel commit și același APK calificat.
3. Publică APK-ul și checksum-ul pe canalul declarat. Pentru GitHub folosește [publicarea reluabilă](../platform/ATF_AndroidDelivery.md#publicarea-reluabilă-pe-github) și păstrează jurnalul în directorul rulării. Actualizează `artifacts/index.json`, catalogul și README-ul principal astfel încât versiunea curentă și linkul direct să indice același artefact.
4. După push, citește README-ul din repository, extrage linkul afișat efectiv și descarcă URL-ul în modul declarat de `publication.accessMode`. Pentru `AUTHENTICATED`, folosește contul GitHub care are acces și păstrează în receipt numai faptul autentificării, URL-ul, HTTP 200, numărul de octeți, SHA-256 și CRC; tokenul și antetele nu se salvează. Pentru `ANONYMOUS`, descarcă fără cookie-uri sau autorizare și păstrează separat confirmarea paginii și a checksum-ului.
5. Înregistrează probele de publicare și descărcare în dosarul versiunii, comite și împinge dovezile, apoi repetă citirea README-ului și descărcarea folosind exact acel link și același mod de acces declarat.

Instrucțiunile executabile și formatul chitanței de distribuție sunt în [ghidul livrării Android](../platform/ATF_AndroidDelivery.md#commit-ul-surselor-și-commit-ul-dovezilor). Dacă un pas nu poate fi verificat, starea rămâne `PENDING` sau `BLOCKED`; nu se promovează dintr-o verificare locală.

Din orice director, cu proiectul selectat explicit și planul/candidatul păstrate în afara checkout-ului:

<details>
<summary><strong>Rulează RAG înainte de promovare</strong></summary>

```powershell
pwsh -NoProfile -File .\release-tools\scripts\Invoke-ReleaseRag.ps1 `
  -ProjectRoot $ProjectRoot `
  -CandidateDirectory $CandidateDir `
  -SourceDirectory $SourceSnapshotDir `
  -PlanFile $QualificationPlan `
  -VerdictFile $VerdictFile
```

</details>

Adaptorul apelează evaluatorul Node existent și apoi poarta Java independentă `RagAdvisoryGate`. Acceptă numai `READY_FOR_HUMAN_REVIEW` sau `BLOCKED`; calificarea, semnarea, promovarea și publicarea rămân operații separate. Adaptorul este consultativ și nu primește autoritate de semnare sau publicare.
- Variabilele indică dosarul candidatului, rădăcina completă a surselor fixate, planul JSON și destinația verdictului; creează destinația separat, în afara tuturor intrărilor.
- `READY_FOR_HUMAN_REVIEW` confirmă numai probele citite care au trecut verificările implementate.
- Evaluatorul nu inspectează indexul Git. Compară inventarul complet din directorul fixat cu manifestul, iar operatorul confruntă commitul și arborele înainte de promovare.
- Verdictul include `DIFF_SCOPE`, cu identitatea bazei și a candidatului, regulile aplicate pe căi și grupurile rezultate.
- `BLOCKED` arată verificările eșuate și hash-urile dovezilor, fără să aplice o corecție automată.

### Retenția pe GitHub după publicare

Înainte de retragere, verificați [descărcările și edițiile păstrate](../platform/ATF_ReleaseRetention.md#verificarea-descărcării-înaintea-rotației).

- Finalizați modificările payload-ului și publicați catalogul și manifestele finale înainte de colectare. Colectorul sigilează octeții lor față de `origin/main` local, cere același commit la distanță și reverifică sigiliul după observare.
- Folosiți `GH_TOKEN` sau `GITHUB_TOKEN` cu acces la ciorne. Colectorul inventariază toate paginile de release-uri, inclusiv ciornele, toate tagurile și toate asset-urile.

<details>
<summary><strong>Colectează dovada de retenție din GitHub</strong></summary>

```powershell
node .\atf-tests\tools\collect-github-release-retention.mjs $ProjectRoot $GithubRetentionFile
```

</details>

- Evaluatorul post-publicare primește aceeași observație prin `--github-retention-file $GithubRetentionFile`. Poarta `GITHUB_RETENTION` cere exact cele două versiuni din `artifacts/index.json`, cu tagurile la commiturile sursă declarate. Fiecare release trebuie să aibă exact APK-ul și checksum-ul, cu numele, URL-ul, dimensiunea și SHA-256 confruntate inclusiv după descărcare.
- Colectorul scrie inventarul într-un fișier extern nou și semnalează abaterile prin `BLOCKED`. Dacă accesul sau colectarea eșuează, diagnosticul identifică pasul, iar evaluatorul cere o observație completă.
- După retragerea autorizată, colectați o observație nouă și repetați evaluarea directă. Pentru pilotul Windows, urmați [regula pentru o rulare nouă](execution/ATF_QualificationExecution.md#rag-verdict-recovery). [Procesul de retenție](../platform/ATF_ReleaseRetention.md#resetarea-github)

### Edițiile documentației

Verificarea release-ului cere documentația în engleză pe `main` și ediția corespunzătoare în română pe `main_RO`. Citește commitul candidatului în engleză și commitul românesc publicat.

- Actualizați ambele ediții când se schimbă un contract. Păstrați căile, nivelurile titlurilor, tabelele, topologia diagramelor, exemplele executabile și destinațiile linkurilor.
- Pentru release-urile arhivate, păstrați fișierele din manifestul de integritate. Folosiți, unde este nevoie, copii `.en.md` sau `.ro.md` pentru cealaltă limbă.
- Faceți commit pentru ambele ediții, actualizați referința `main_RO` și rulați comparația de mai jos. După revizia editorială, înregistrați obiectul `review` în `config/documentation-editions.json`.
- Controlul `DOCUMENTATION_EDITIONS` blochează calificarea când lipsește o traducere sau inventarele diferă de amprentele revizuite. Confruntați schimbările de sens cu sursa sau testul care deține contractul.

<details>
<summary><strong>Inspectează și verifică edițiile documentației</strong></summary>

```powershell
git fetch origin main_RO
node atf-tests/tools/documentation-editions.mjs inspect . HEAD origin/main_RO
node atf-tests/tools/documentation-editions.mjs verify . HEAD
```

</details>

### Valabilitatea dovezilor

Consultă documentul responsabil: [Selectarea și admiterea dovezilor de livrare](execution/ATF_ReleaseEvidence.md#valabilitatea-dovezilor).

### Preflight Android

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#preflight-android).

### Recuperarea utilizatorului temporar

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar).

### Reluarea unei calificări

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#reluarea-unei-calificări).

### Rularea și reluarea unui flux pe APK semnat

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#rularea-și-reluarea-unui-flux-pe-apk-semnat).

### Acceptanța APK-ului semnat

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#acceptanța-apk-ului-semnat).

## Profiluri de lucru pentru reluare

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#profiluri-de-lucru-pentru-reluare).

### Limitele reutilizării și curățării

Vezi [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#limitele-reutilizării-și-curățării).

### Snapshot Git și proiecția locală

Vezi [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#snapshot-git-și-proiecția-locală).

### Reluarea etapelor validate

Vezi [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#reluarea-etapelor-validate).

<a id="qualification-journal-failures"></a>

## Eșecurile jurnalului de calificare

Consultă documentul responsabil: [Execuția și recuperarea calificării](execution/ATF_QualificationExecution.md#eșecurile-jurnalului-de-calificare).
