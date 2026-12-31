# Integrarea bibliotecilor și publicarea rezultatelor

## Pe scurt

Modulul verifică integrarea bibliotecilor comune, guvernanța proiectului și publicarea rezultatelor Whist. Consumatorul selectează înregistrările, păstrează comparațiile originale și confruntă rezultatul publicat cu intrarea capturată.

Biblioteca comună deține prezentarea HTML și se consumă prin API-ul configurat în [POM-ul părinte](../pom.xml). Contractele de publicare, selecțiile de date și acceptanța binară au verificări distincte.

## Flux și responsabilități

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    INPUT["Invocări capturate"] -->|alimentează| POLICY["Politică de<br/>selecție"]
    POLICY -->|transmite integral| DATA["Date pentru<br/>publicare"]
    DATA -->|publică prin API| HTML["Raport HTML"]
    AUDIT["Audit independent"] -->|confruntă cu intrarea| HTML
```

<details>
<summary><strong>Legendă: identitatea execuției precede prezentarea</strong></summary>

- O înregistrare descrie o invocare: identitate, parametri, intervale, comparații și verdict.
- Selecția păstrează invocări întregi și declară omisiunile; adaptorul pregătește datele, iar biblioteca comună construiește prezentarea.

</details>

## Organizare

| Mecanism | Responsabilitate |
|---|---|
| [Selecția](src/main/java/atf/tests/learning/EvidenceSelection.java) | Păstrează rezultatele diferite de PASS, colecțiile obligatorii, gărzile populației și exemplele selectate determinist. |
| [Compoziția](src/main/java/atf/tests/learning/LearningRunReport.java) | Verifică înregistrările și transmite comparațiile originale. |
| [Sesiunea publicării](src/main/java/atf/tests/reporting/GameReportSession.java) | Izolează configurația, contextul și fazele unei publicări. |
| [Auditul HTML](src/main/java/atf/tests/learning/LearningReportHtmlAudit.java) | Confruntă identitățile, rândurile, valorile și scopul publicat cu datele sursă. |
| [Descărcarea APK](src/main/java/atf/tests/distribution/GitHubApkDownload.java) | Verifică metadatele GitHub, fluxul complet, SHA-256 și CRC; suport în main, probe HTTP locale și acceptanță live în test. |

[Politica prezentării](../docs/testing/reporting/ATF_Presentation.md) deține regulile de volum și navigare. Codul reutilizabil este în `src/main/java`; intrările JUnit și probele negative sunt în `src/test/java`.

## Contracte importante

- Fiecare invocare selectată păstrează verdictul, cauza și comparațiile obligatorii.
- Inventarul omisiunilor arată ce a fost executat și ce nu este prezentat individual în HTML.
- Bugetul contextului opțional păstrează valorile așteptate, observate și verdictul; [GameEvidenceBodies](src/main/java/atf/tests/reporting/GameEvidenceBodies.java) refuză intrările indivizibile prea mari.
- Republicarea consumă date capturate și păstrează identitatea execuției originale; imaginile istorice ori sintetice au etichetă explicită.

## Verificare focalizată

Dintr-o copie temporară proprie, cu POM-ul părinte, modulele necesare, perechile fizice JAR/POM și un depozit Maven propriu:

```powershell
mvn -B -pl atf-tests -am '-Dtest=GameReportComponentSuite,LearningRunReportContractTest,EvidenceSelectionContractTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

Alegeți verificarea după contractul schimbat:

| Scop | Intrare JUnit |
|---|---|
| Politică, corpuri JSON/TEXT, redactare și publicare | [GameReportComponentSuite](src/test/java/atf/tests/reporting/GameReportComponentSuite.java). |
| Proprietatea valorilor și mutații deliberate ale datelor publicate | [LearningRunReportContractTest](src/test/java/atf/tests/learning/LearningRunReportContractTest.java). |
| Populație, praguri și selecție | [EvidenceSelectionContractTest](src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java). |
| Binare și compoziția modulelor | [CoreReportingConsumerContractTest](src/test/java/atf/tests/publishing/CoreReportingConsumerContractTest.java). |
| Capturi PNG prin API | [Conversia PNG pe Android](../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) păstrează numele și octeții originali. [Reluarea capturilor](src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java) verifică încorporarea în Extent. |
| Fragmentele ghidurilor pe JAR-urile fizice | [LibraryReadmeExamplesIntegrationTest](src/test/java/atf/libraries/LibraryReadmeExamplesIntegrationTest.java). |
| Linkul versiunii și refuzul unui APK incomplet | [Componentele distribuției](src/test/java/atf/tests/governance/documentation/release/download/ApkDownloadComponentTest.java), fără acces GitHub. |
| Descărcarea GitHub reală | [Acceptanța explicită](src/test/java/atf/tests/governance/documentation/release/download/PublishedApkDownloadAcceptanceTest.java), separată de suita offline prin tag. |

[LearningRunReportTest](src/test/java/atf/tests/learning/publication/LearningRunReportTest.java) publică o selecție explicită prin activarea sa dedicată. [DeepSuiteExtentReportTest](src/test/java/atf/tests/publishing/DeepSuiteExtentReportTest.java) compune o publicare agregată, cu precondiții și activare separate.

## Intervalele Android la republicare

[Contractul măsurării timpilor](../docs/testing/reporting/ATF_PhaseTiming.md) păstrează intervalele originale și asocierea lor cu acțiunile. Verificarea acestui contract pe jurnale capturate are un scop distinct de executarea unor interacțiuni Android noi.

## Guvernanță comună și politică locală

[Governance Kit](../lib/README.Governance.md) deține verificările portabile de documentație, sintaxă și publicare. Acest modul păstrează adaptoarele JUnit native, inventarele explicite și politica de produs pentru livrare, APK, terminologie, feedback și responsabilități.

| Responsabil | Contract |
|---|---|
| Biblioteca comună | Parsare Markdown, stil, structură, proză, legături, căi, diagrame, XML securizat, loturi Java, reguli pentru surse și grafuri de adnotări. |
| Fațada locală | Inventare obligatorii, ediție, politica surselor, clasificarea dovezilor și profilul de legendă `BULLET_ONLY`. |
| Adaptoare native | Identități originale de teste, exemple negative, indicații utile și descoperirea reală a suitei. |
| Politica aplicației | Identitatea livrării Whist, revizia sursei, dovezile Android și eligibilitatea publicării. |

[Verificările de adoptare](src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java) compară binarul încărcat cu proveniența fixată, refuză motoarele locale vechi și copiile redenumite, verifică delegarea fațadelor și folosesc un singur lot AST și cer descoperirea efectivă a porților native păstrate. [Ghidul de integrare](../docs/governance/ATF_Governance_Library.md) explică dependența binară și actualizarea.
## Niveluri și guvernanță

<details>
<summary><strong>Analiza surselor și task-urile unitare declarate</strong></summary>

- Identitățile native păstrează parametrii metodelor. Observațiile suplimentare de audit aparțin înregistrării aserțiunii existente.
- [Comparația parserului](src/test/java/atf/tests/governance/source/ParserCostProbe.java) capturează textul surselor o singură dată și compară loturi cu întregul inventar. Fiecare mod folosește un singur task de compilare per încercare.
- Două încălziri și șase încercări măsurate păstrează modurile independente cu căi configurate/implicite, hash-urile surselor și AST și bugetul original de trei minute. Timpii observați nu stabilesc un prag de viteză.
- Unitățile Gradle folosesc un set de surse izolat sau un task unitar selectat separat, cu responsabil unitar explicit în catalog. Task-ul de componentă trebuie să excludă aceeași clasă exactă.
- [Controalele responsabilității](src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java) refuză selecția lipsă, suprapusă sau cu alt responsabil. Verificarea declarațiilor nu înlocuiește execuția task-ului Gradle real.

</details>

Componentele verifică selecția, adaptoarele și publicarea; integrarea verifică binarele fizice, configurația și compoziția modulelor. [Matricea nivelurilor](../docs/testing/execution/ATF_Architecture.md) este confruntată cu declarațiile testelor.

[Suita de calitate](src/test/java/atf/tests/governance/AtfQualityGovernanceSuite.java) verifică sursele, documentația și contractele bibliotecilor. [Lansatorul guvernanței](../scripts/run-atf-governance.ps1) pregătește copia temporară și depozitul Maven propriu, păstrează rezultatele extern și detectează schimbările sursei pe durata verificării.

[Guvernanță](../docs/governance/README.md) · [Arhitectura publicării](../docs/testing/reporting/README.md) · [Indexul documentației](../docs/README.md)

[Analiza statică](../docs/governance/source/ATF_StaticAnalysis.md) separă observațiile Checkstyle, PMD/CPD și SpotBugs de testele executate. ArchUnit verifică limitele dependențelor Maven compilate; componentele politicii de calitate și rapoartelor native aparțin colecției primare foundation.

## Limite și calificare

Intrările mari sau predominant cu eșec păstrează valorile auditabile. [Profilurile consumatorului](../docs/testing/reporting/ATF_Presentation.md#consumer-resource-envelope) definesc calificarea resurselor. [Predarea rezultatelor](../docs/testing/reporting/ATF_Handoff.md) deține identitatea și refuzul provenienței contradictorii.

Pentru alt joc, [contractul transferului](../docs/learning/ATF_GameTransfer.md) separă semantica înregistrărilor de API-ul bibliotecii. Adaptorul nou păstrează comparațiile și proveniența; cerințele generice ale JAR-ului urmează [rutarea responsabilităților](../docs/feedback/README.md).

## Catalogul testelor

[Intrările și responsabilitățile testelor](src/test/README.md) explică selecțiile, precondițiile și interpretarea rezultatului, prin aceeași strategie comună pentru toate livrările.
