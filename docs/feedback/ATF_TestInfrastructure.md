# Calificarea infrastructurii locale de testare

## Pe scurt

Consumatorul deține validarea API, procesele și adopția locală; [registrul responsabilităților](README.md#suportul-comun-al-testelor) rutează primitivele Kit. Contractele implementate rămân în README-urile modulelor; biblioteca binară și acceptanța Android au verificări separate.

<a id="ops-01-live-release-identity"></a>

## OPS-01 Identitatea versiunii în checkout-ul live

**Închis · P1 · 93/100.**

Checkout-ul live și `origin/main` au coincis la `0d1b41ec`. Linkul din README, declarația Android, catalogul și metadatele APK au indicat `0.27.0` cu `versionCode 55`. Verificarea artefactelor a trecut în live, iar descărcarea publicată a avut SHA-256 din dosar.

[Commitul verificat](https://github.com/crististefanita/whist/commit/0d1b41ec53465c6f6be2b137abf67ac942534210) · [Verificarea recurentă în live](../platform/ATF_ReleaseRetention.md#sincronizarea-dosarului-local-cu-versiunea-curentă)

## Concurența Kitului

[Suportul comun](README.md#suportul-comun-al-testelor) deține primitivele și probele generice. Consumatorul păstrează acceptanța adaptorului Android; transferul nu califică paralelismul și nu închide criteriul.

## Costul validării API

[Contractul validării](../../atf-validation/README.md#cost-și-limite) deține limitele structurale și bugetul comun al prevalidării/evaluării. Unitățile acoperă limitele exacte; componentele contractului public păstrează căile, politica și izolarea evaluărilor. Alocarea parserului și durata regex Java rămân explicit în afara acestui buget.

## Stabilitatea verificării proceselor

### Pregătirea profilului Android temporar

Deținerea persistentă și recuperarea aparțin [contractului de calificare](../testing/execution/ATF_QualificationExecution.md#recuperarea-utilizatorului-temporar). Componentele controlate califică întreruperea și verificările de identitate; acceptanța profilului nativ rămâne separată.

[Componenta ADB simulată](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java) separă pregătirea fixture-ului de verdictul transportului. Un port controlat al procesului de producție verifică ordinea și cauzele originale fără așteptări artificiale; proba limitată a lansatorului cere intrarea observată în fixture înainte de a atribui un timeout transportului ADB.

[Kitul testelor](../../lib/README.TestKit.md#scope-și-integrare) · [Validarea API](../../atf-validation/README.md) · [Guvernanță](ATF_Governance.md)

## Compoziția acțiunilor driverului

[Contractul acțiunilor Android](../../atf-test-android/src/test/README.md#action-dispatch-and-ownership) separă selecția ierarhiei, execuția comenzilor și fazele deținute de apelant. Componentele controlate califică ordinea, duratele, anularea și cauzele originale; acceptanța nativă rămâne în registrul Android.

## Calificarea costului RAG

| Etapă | Criteriu rămas |
|---|---|
| Android | Măsurați separat așteptarea rezervării, pregătirea profilului, transportul și fluxul. Confruntați fereastra activă pentru a atribui corect întreruperile terțe. [Acceptanța Android](platform/ATF_Android.md) |
| Rapoarte | Calificați costul colectării și predării separat de execuție, la același inventar de invocări. [Registrul raportării](ATF_Reporting.md) |

- **Checkpoint-uri.** Păstrați duratele măsurate în dosarul execuției. [Contractul de reluare RAG](../testing/execution/ATF_QualificationExecution.md#reluarea-etapelor-validate)
- **Reutilizare.** Verificați topologia și sigiliile cititorilor. O verificare eșuată selectează toate colecțiile ATF.
- **Limite.** Inventar și lansator 3 min · lot 5 min · JVM de probă sau reluare și Gradle independent 10 min. Verificați codurile de ieșire, reluările și rapoartele originale.

<a id="ops-02-component-evidence-continuation"></a>

## OPS-02 Păstrează dovezile componentelor între continuări

**Deschis · P1 · prioritate 94/100.**

Următoarea rulare poate primi un sumar de continuare reușită, cu două grupuri selectate care încă au nevoie de dovezi admisibile. Afișează verdictul de admitere pentru fiecare grup la predarea dosarului, înainte ca operatorul să atribuie sumarului întreaga selecție. [Implementarea reutilizării](../../atf-tests/tools/prepare-component-reuse.mjs) · [Contractul execuției](../testing/execution/ATF_ReleaseEvidence.md#reutilizarea-dovezilor-de-componentă)

| Observație Whist 0.28.0 | Consecință |
|---|---|
| Planul `components-editorial` a reutilizat 15 grupuri și 1.338 de teste, inclusiv ambele grupuri ale bibliotecii mesei. | Reutilizarea economisește deja timp pentru grupurile cu intrări identice și originale admisibile. |
| Din `components-continuation` lipseau originalele pentru documentație și orchestrare. În rapoartele `components-repaired` existau un eșec, respectiv zece. | Ambele grupuri au primit `INVALID` în plan. Au nevoie de o calificare nouă cu rezultat PASS. |
| Decizia pentru `atf-tests` a identificat cinci intrări afectate, inclusiv testul de scor independent, două teste de recuperare, o fixtură comună și sigiliile cititorilor. | Grupul a rulat 11 min 25 s. Atribuie costul intrărilor consemnate în decizie. |
| Continuarea precedentă a consumat 25 min 39 s în lotul Gradle și 11 min 19 s la validarea reluării. | Măsoară separat admiterea și execuția când compari următoarea continuare. |

Dovezile sunt în dosarul extern, la `components-editorial/component-reuse.json`, `components-editorial/timing.json` și `components-continuation/timing.json`.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    SUITE["Suita de orchestrare"] -->|selectează| CASE["Testul de scor independent"]
    CASE -->|pornește| GRADLE["Gradle · :ai-lab:test"]
    GRADLE -->|produce| REPORT["HTML original și amprentă"]
```

<details>
<summary><strong>Legendă — Costul din interiorul unei suite</strong></summary>

- Testul rulează un selector AI exact prin lansatorul Gradle real cu `--offline --no-daemon`.
- Execuția produce HTML-ul original. Testul părinte verifică verdictul procesului copil și consemnează identitatea raportului. [Testul de integrare](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java)

</details>

| Închide punctul când | Dovada cerută |
|---|---|
| Continuarea predă dovezile complete pentru fiecare grup preluat | Două rulări comparate păstrează originalele `execution.json` și `component-report.html`, proveniența și artefactele de recuperare declarate, cu aceleași amprente. Planul indică originea admisă. |
| Lipsa unui original are un efect delimitat | Elimină o recipisă într-o fixtură controlată. Planul afișează `INVALID` pentru grupul respectiv, indică fișierul lipsă și preia rezultatele admisibile ale grupurilor independente. Păstrează eșecurile anterioare în audit. |
| Integrarea costisitoare are intrări explicite | Verifică AI, lansatorul Gradle și contractul de raportare într-o selecție declarată. O pereche de revizii cu schimbări exclusiv editoriale și originale admise pornește zero invocări copil `:ai-lab:test`. Schimbarea unei intrări din acest contract pornește selecția exactă și produce raportul original. |

Evaluează separat împachetarea. Pentru o pereche JAR/POM sau un AAR cu versiune fixă, păstrează dovada PASS și amprenta producătorului și verifică binarul consumat de Whist. Compară între rularea la rece și cea cu reutilizare timpul de compilare, timpul de admitere și numărul de lansări copil. [Bibliotecile împachetate existente](../../lib/README.md)

## Documentația executabilă a produsului

<a id="spec-01"></a>

[Dovezi pentru funcțiile jocului](../testing/ATF_TestingGuide.md#capability-evidence).

<a id="spec-03"></a>

### SPEC-03 Executarea regulilor publicate în română

Testul de ajutor citește ghidul englezesc din checkout și textul românesc din datele de test. O modificare viitoare a ediției românești poate trece calificarea dacă lasă neschimbat fișierul de test. [Componenta de ajutor](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/documentation/HelpMarkdownComponentTest.java)

- Compară ediția RO publicată de la revizia Git admisă cu același contract al regulilor și al ajutorului în aplicație. Păstrează ediția și selectorul în dovadă.
- Modifică într-un caz controlat regula publicată a atuului sau criteriul celor 500 de puncte și verifică eșecul cu fișierul de test neschimbat. Când selecția de release atinge codul responsabil de reguli, înregistrează în selecția calificată cazul independent afectat pentru reguli sau modelul sesiunii.
- Declară [documentul de punctaj](../game/README.md) ca intrare a taskului de reguli pentru release. Demonstrează că editarea tabelului său de punctaj invalidează un rezultat Gradle anterior marcat la zi.

<a id="spec-04"></a>

### SPEC-04 Legarea verdictelor de execuțiile observate

Dosarul Web verifică integritatea fișierelor. Validatorul acceptă și o înregistrare de publicare absentă, o identitate a mediului de execuție absentă sau înlocuirea commitului publicat. Poate accepta `BROWSER_QUALIFIED` după eliminarea identității mediului de execuție. [Validatorul dosarului](../../atf-tests/tools/web-release-dossier.mjs) · [Indexul Web](../../release/WEB/README.md)

Raportul opțional de reguli marchează individual drept PASS cazurile XML omise și folosește o descriere fixă a politicii seriilor. [Generatorul opțional al raportului de reguli](../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java)

- Cere înregistrarea originală a execuției, identitatea sursei, mediul și rezultatul pentru fiecare rol calificat. Leagă-le de octeții raportului și de publicarea calificată. Distinge în index sursa curentă, publicarea verificată și dovada reutilizată.
- Adaugă controale de componentă pentru înregistrare absentă, commit înlocuit și calificare fără identitatea mediului de execuție. La depășirea timpului unei acțiuni, păstrează în audit pasul eșuat, ultima stare observată și cauza originală.
- Păstrează verdictul original al invocării, inclusiv SKIP, în raportul opțional de reguli. Descrie profilul de reguli din rulare și demonstrează că rezultatele mixte PASS și SKIP se reconciliază cu totalurile suitei.

<details>
<summary><strong>Revizuirea curentă a dovezilor pentru funcții</strong></summary>

```yaml
testChanges:
  - id: SPEC-01-CAPABILITY-EVIDENCE-EN
    status: ACTIVE
    base: d4f7925542458de5f2851417ace89b199a1294b2
    expires: 2027-01-03
    reason: Bind the capability evidence map to the Gradle sources, test levels and collection declarations.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: SPEC-01-CAPABILITY-EVIDENCE-RO
    status: ACTIVE
    base: 32df99b441cf311578eea17a0870d2b5c6f1877d
    expires: 2027-01-03
    reason: Bind the capability evidence map to the Gradle sources, test levels and collection declarations.
    proof: mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: HISTORY-SETTLEMENT-COMPONENT-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Verifică la nivel de componentă rândurile duplicate sau invalide ale primei mâini și celulele românești repetate înainte de calificarea APK-ului semnat.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=RecordsFixturesComponentTest#firstHandHistoryRequiresAnUnambiguousSettlementAndOneCellAfterResume -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
  - id: HISTORY-SETTLEMENT-COMPONENT-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Verifică la nivel de componentă rândurile duplicate sau invalide ale primei mâini și celulele românești repetate înainte de calificarea APK-ului semnat.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=RecordsFixturesComponentTest#firstHandHistoryRequiresAnUnambiguousSettlementAndOneCellAfterResume -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
  - id: SCOPE-LAUNCHER-CAPABILITY-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Păstrează proba capabilităților lansatorului la nivel de componentă și selecția Android pentru scripturi fără clasificare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: SCOPE-LAUNCHER-CAPABILITY-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Păstrează proba capabilităților lansatorului la nivel de componentă și selecția Android pentru scripturi fără clasificare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: ANDROID-028-VERSION-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Actualizează doar valorile versiunii APK pentru 0.28.0 și verifică reconstrucția exactă a intrării Gradle anterioare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: ANDROID-028-VERSION-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Actualizează doar valorile versiunii APK pentru 0.28.0 și verifică reconstrucția exactă a intrării Gradle anterioare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: ATF-DEPENDENCY-READERS-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Sigilează graful ATF și conținutul cititorilor pentru ca reutilizarea să păstreze exact colecțiile admise.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: ATF-DEPENDENCY-READERS-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Sigilează graful ATF și conținutul cititorilor pentru ca reutilizarea să păstreze exact colecțiile admise.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: ATF-FIXTURE-DEADLINES-EN
    status: ACTIVE
    base: 0d1b41ec53465c6f6be2b137abf67ac942534210
    expires: 2027-01-03
    reason: >-
      Limitează reluarea probelor și testele lansatorului pe Windows. Pragul de 60 de secunde expira în admiterea JDK din procesul copil.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StaticProofRecoveryComponentTest,TestChangeBatchRecoveryComponentTest,InvocationRecoveryComponentTest,LauncherSourceInventoryComponentTest,QualificationLauncherComponentTest,CorpusPublicationComponentTest#independentPlayerPreservesEquivalentScoreContextsThroughItsGradleComponent -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
  - id: ATF-FIXTURE-DEADLINES-RO
    status: ACTIVE
    base: ac937a14a5a6f32a603f30deaff5ffc034c028f7
    expires: 2027-01-03
    reason: >-
      Limitează reluarea probelor și testele lansatorului pe Windows. Pragul de 60 de secunde expira în admiterea JDK din procesul copil.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StaticProofRecoveryComponentTest,TestChangeBatchRecoveryComponentTest,InvocationRecoveryComponentTest,LauncherSourceInventoryComponentTest,QualificationLauncherComponentTest,CorpusPublicationComponentTest#independentPlayerPreservesEquivalentScoreContextsThroughItsGradleComponent -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
```

</details>
