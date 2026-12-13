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

În 0.30.0, AI a păstrat recipisa și raportul Extent originale, cu zero lansări ale suitei AI. Inventarul edițiilor a invalidat recipisa grupei de documentație. Au rulat toate cele 210 invocări, iar originalele sunt disponibile pentru următoarea admitere la nivel de metodă. [Deciziile de admitere](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/component/component-reuse.json) · [Originalele individuale](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/component/invocation-originals.json)

- **Șabloane JUnit finalizate.** Reluarea ediției 0.29.9 a preluat șapte din zece rezultate PASS salvate. A reexecutat trei cazuri ale unei metode parametrizate deja încheiate. Checkpointul înregistrează acum finalizarea cu succes a metodei. [Reluarea înregistrată](https://github.com/crististefanita/whist/blob/e8dd51a73d8dd1697e3007dac4b3ecbe65f28b10/release/0.29.9/reports/diagnostics/interrupted-reporting-continuation.json)
- Proba cu JVM întrerupt păstrează cele trei capturi PASS. Execută metoda rămasă și cele două cazuri redescoperite. [Contractul de reluare](../testing/execution/ATF_CollectionExecution.md#invocation-recovery)
- **AI independent după o modificare în activitate.** Reluarea candidatului 0.30.0 pe baza ediției 0.29.9 a admis rezultatul PASS original pentru AI și raportul Extent cu aceiași octeți. Cele patru grupuri verificate au preluat 246 de cazuri. Selecția Android păstrează toate cele șapte fluxuri. [Controlul selecției](../../atf-tests/tools/release-test-scope.test.mjs)

- **Dependențele metodelor din 0.29.8.** Rotația anterioară a lăsat 36 de metode de documentație fără revizie. Profilul leagă declarațiile și fișierele observate înainte de execuție. Dosarul următor arată dependențele afectate și observațiile PASS preluate. [Revizia metodelor](../testing/execution/ATF_CollectionExecution.md#review-the-unresolved-methods-before-junit)

- **Rotația catalogului.** Dosarul 0.29.7 conține originalele celor 210 observații. Candidatul verifică checkpointul și profilul sursei și catalogului înainte de execuție. [Selecția pe invocare](../testing/execution/ATF_CollectionExecution.md#reuse-published-documentation-observations)

- **Revizuirea dependențelor catalogului.** Dintre cele 75 PASS statice sau parametrizate rămase, 63 pot păstra comparațiile originale. Unsprezece citesc catalogul modificat, iar una verifică revizia Git live. Cazul eșuat se execută. [Domeniul verificat al catalogului](../testing/execution/ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)

- **Continuare după corecția catalogului.** În 0.29.4, legătura lipsă către strategie a selectat din nou documentația. Cele 209 PASS și un FAIL arată unde contează selecția pe test. Corecția verifică indexul activ și propria intrare din inventar. [Corecția de catalog](../testing/execution/ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)

- **Continuare la nivel de invocare.** În 0.29.3, corecția surselor a selectat 514 invocări din trei colecții. Patru eșuaseră și 510 trecuseră.
- O repornire ulterioară pe snapshotul corectat a executat zero invocări. Pe inventarele și ID-urile JUnit originale, noua selecție indică 39 pentru reutilizare, 370 pentru execuție fără domeniu de dependențe verificat, 101 pentru descoperire dinamică și patru pentru eșec.
- Comparația istorică folosește recipisele publicate. Păstrarea comparațiilor într-o rulare cere și capturile originale. [Regulile pe invocări](../testing/execution/ATF_CollectionExecution.md#select-invocations-after-a-reviewed-source-repair)

**Închis · P1 · prioritate 94/100.**

O continuare cu selecție restrânsă preia fiecare original admis din dosarul indicat. Doar grupurile selectate pot rula. Un original lipsă invalidează grupul aferent și rămâne vizibil în plan.

| Dovezi Whist 0.28.0 | Cost observat |
|---|---|
| Încercarea editorială | A reutilizat 15 grupuri și 1.338 de teste. Lotul Gradle din continuarea precedentă a durat 25 min 39 s. |
| Încercarea editorială și rularea OPS-02 | S-au repetat 498 de invocări reușite în 3 grupuri. Pentru 490, clasa care declară testul avea aceiași octeți. Intrările comune decid dacă dovada se poate reutiliza. |
| Cazul de scor independent în orchestrare | Patru invocări în încercări distincte au însumat 15 min 11 s. Două au trecut, iar două au depășit limita de timp. |
| Continuarea finală pe aceeași sursă | A reutilizat 17 grupuri și 152 de cazuri din grupul rămas. A reluat cele două cazuri eșuate în 4 min 35 s. Verificarea agregată a trecut. |

Măsurătorile istorice provin din recipisele originale și cronometrarea calificării 0.28.0. Compară separat execuția grupurilor, admiterea dovezilor și lansările Gradle.

```mermaid
flowchart LR
    OLD["Recipisă originală + Extent"] -->|sigiliu și perimetru| PLAN["Plan de reutilizare"]
    PLAN -->|admis| KEEP["Preia originalul"]
    PLAN -->|lipsă sau afectat| SELECT["Rulează grupul selectat"]
    SELECT -->|responsabil AI| GRADLE["Gradle · :ai-lab:test"]
    GRADLE -->|un selector| REPORT["HTML original și amprentă"]
```

<details>
<summary><strong>Legendă — Perimetru și dovezi</strong></summary>

- O schimbare editorială cu dovada AI admisă păstrează raportul și pornește zero lansări AI.
- Intrările schimbate din AI, lansator sau raportare selectează cazul de scor independent.
- O recipisă lipsă produce `INVALID` cu calea relativă. Celelalte grupuri admise își păstrează octeții originali.

</details>

| Criteriu de închidere | Verificare |
|---|---|
| Predare completă | Planul leagă raportul Extent, recipisa și originea fiecărui grup admis. Selecția decide ce rulează. Toate grupurile admise rămân disponibile continuării. |
| Selecție AI exactă | `whist-lab-app-ai` selectează un caz prin `:ai-lab:test`. Auditul Gradle compară JUnit cu Extent și emite formatul de recipisă folosit de celelalte grupuri Gradle. |
| Împachetare versionată | Componenta de scor consumă perechea JAR/POM după verificarea versiunii derivate din sursă și a hash-urilor celor două fișiere și ale raportului original al producătorului. Măsoară separat producerea, compilarea consumatorului și admiterea dovezilor. |

| Verificare măsurată | Rezultat |
|---|---|
| Lansator cu selecție restrânsă | Lipsa recipisei AI a selectat un caz și o lansare Gradle. S-au preluat nouă grupuri originale. Lotul Gradle a durat 63,89 s. |
| Continuare editorială | S-a schimbat un fișier Markdown. Zece grupuri admise au păstrat 981 de cazuri, inclusiv raportul, recipisa și proveniența AI, identice octet cu octet. Admiterea a durat 2,19 s. Zero lansări Gradle și zero invocări ale testului AI. |
| JAR versionat | Cu cache-ul de task-uri ocolit, publicarea a durat 93,59 s. Consumatorul binar a rulat același test în 81,72 s. Pasul de compilare a codului principal AI a scăzut de la 6,11 s cu compilare la 0,24 s fără compilare. |

[Lansator și utilizare](../../scripts/README.md#ops-02) · [Implementarea reutilizării](../../atf-tests/tools/prepare-component-reuse.mjs)

- **OPS-02 · resigilarea catalogului.** Profilul rămâne în inventarul brut și reutilizează compilarea numai când rețeta Maven verificată îi exclude calea. [Regula de selecție](../testing/execution/ATF_CollectionExecution.md#resigilarea-profilului-catalogului)

- **OPS-02 · proveniența colecției.** Două execuții pot avea aceleași intrări și recipise diferite. Arhiva 0.30.2 păstrează recipisa fiecărei colecții lângă checkpoint și raport. Reluarea îi verifică hash-ul. [Regula de reluare](../testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction)

## Documentația executabilă a produsului

<a id="spec-01"></a>

[Dovezi pentru funcțiile jocului](../testing/ATF_TestingGuide.md#capability-evidence).

<a id="spec-03"></a>

### SPEC-03 Calificarea regulilor publicate în română

**Închis · P2 · prioritate 85/100.** Verificarea edițiilor din RAG citește ghidul românesc de la commitul Git revizuit, îl compară cu fișierul de test calificat pentru ajutorul aplicației și consemnează cele două amprente și liniile diferite. [Verificarea edițiilor](../../atf-tests/tools/documentation-editions.mjs) · [Componenta de ajutor](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/documentation/HelpMarkdownComponentTest.java)

- Modificările Git controlate ale obligației de a pune atu și ale premiului de 500 de puncte produc fiecare un eșec al comparației, iar fișierul de test își păstrează amprenta originală.
- [Documentul de punctaj](../game/README.md) selectează responsabilii pentru reguli și documentație. O editare controlată a punctajului a invalidat `releaseRulesComponents` și a făcut să eșueze testul tabelului. Rularea cu intrări identice a reutilizat ieșirile taskului.

<a id="spec-04"></a>

### SPEC-04 Legarea verdictelor de execuțiile observate

Validatorul Web leagă acum publicarea de recipisa care califică rularea în browser. Dosarul Web păstrat rămâne `OPEN` pentru comparația APK/Chrome. [Contractul dovezilor Web](../testing/execution/ATF_ReleaseEvidence.md#web-verdict-evidence)

| Criteriu | Stare |
| --- | --- |
| Publicare, mediu și execuție originală | Controalele au respins recipisele absente, commiturile înlocuite, rapoartele schimbate și pașii originali eșuați. |
| Acțiune cu timp depășit | Proba Web controlată păstrează pasul eșuat, ultima stare disponibilă din browser și cauza originală. Pasul rămâne `FAIL` în Extent. [Proba fluxului scurt](../../atf-ui-browser/tests/sanity-plan.test.mjs) |
| Rezultatele raportului opțional de reguli | Proba XML mixtă păstrează `PASS`, `SKIP`, `FAIL` și `ERROR` împreună cu diagnosticele originale. Publicatorul respinge totalurile declarate care diferă de cazuri. [Generatorul de reguli](../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java) |
| Profilul opțional de reguli | Configurația înregistrată și totalurile meciului furnizează profilul și amprenta SHA-256 a trasei. Publicarea componentei respinge intrările lipsă și totalurile incoerente. [Generatorul de reguli](../../atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java) |

<details>
<summary><strong>Revizuirea curentă a dovezilor pentru funcții</strong></summary>

```yaml
testChanges:
  - id: RELEASE-0300-VERSION-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Bind the 0.30.0 versionName and versionCode edit to the signed candidate and published baseline.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: RELEASE-0300-VERSION-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Bind the 0.30.0 versionName and versionCode edit to the signed candidate and published baseline.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: AND-NATIVE-HOME-WINDOW-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Bind signed home selection to an observed locale and preserve the original Android ANR title.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiDriverComponentTest$Waiting -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
  - id: AND-NATIVE-HOME-WINDOW-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Bind signed home selection to an observed locale and preserve the original Android ANR title.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiDriverComponentTest$Waiting -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
  - id: OPS02-ACTIVITY-AI-SCOPE-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Preserve independent AI evidence after an Android activity edit while retaining native flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-reader-seals.json
  - id: OPS02-ACTIVITY-AI-SCOPE-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Preserve independent AI evidence after an Android activity edit while retaining native flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-reader-seals.json
  - id: RAG21-PINNED-ADMISSION-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Resolve component dependencies from the pinned candidate during evidence admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
  - id: RAG21-PINNED-ADMISSION-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Resolve component dependencies from the pinned candidate during evidence admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#activityReuseAndPinnedDependencyAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
  - id: SPEC04-WEB-TIMEOUT-EN
    status: ACTIVE
    base: 78339e7791d572533f55929e64aeee0232cbaa3e
    expires: 2027-01-12
    reason: Preserve the failed browser step and original action deadline evidence.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest#orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/sanity-plan.test.mjs'
    paths:
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/sanity-plan.mjs
      - atf-ui-browser/tests/sanity-plan.test.mjs
      - config/atf-component-reader-seals.json
  - id: SPEC04-WEB-TIMEOUT-RO
    status: ACTIVE
    base: 8d417e59ae46ec60b21467a6cc508f9f1e0f63bf
    expires: 2027-01-12
    reason: Preserve the failed browser step and original action deadline evidence.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest#orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/sanity-plan.test.mjs'
    paths:
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/sanity-plan.mjs
      - atf-ui-browser/tests/sanity-plan.test.mjs
      - config/atf-component-reader-seals.json
  - id: SPEC04-RULE-PROFILE-EN
    status: ACTIVE
    base: 78339e7791d572533f55929e64aeee0232cbaa3e
    expires: 2027-01-12
    reason: Bind the optional rules profile to the original game configuration and measured totals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#publishesTheRecordedRuleProfileAndRejectsAnUnboundTrace -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
  - id: SPEC04-RULE-PROFILE-RO
    status: ACTIVE
    base: 8d417e59ae46ec60b21467a6cc508f9f1e0f63bf
    expires: 2027-01-12
    reason: Bind the optional rules profile to the original game configuration and measured totals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#publishesTheRecordedRuleProfileAndRejectsAnUnboundTrace -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
  - id: OPS02-COMPLETED-TEMPLATE-EN
    status: ACTIVE
    base: e8dd51a73d8dd1697e3007dac4b3ecbe65f28b10
    expires: 2027-01-12
    reason: Reuse the sealed children of completed JUnit templates after an interrupted suite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - config/atf-component-reader-seals.json
  - id: OPS02-COMPLETED-TEMPLATE-RO
    status: ACTIVE
    base: 48a854b43c8ba868e20021a976afc01280487fbd
    expires: 2027-01-12
    reason: Reuse the sealed children of completed JUnit templates after an interrupted suite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - config/atf-component-reader-seals.json
  - id: SPEC04-RULE-XML-OUTCOMES-EN
    status: ACTIVE
    base: e8dd51a73d8dd1697e3007dac4b3ecbe65f28b10
    expires: 2027-01-12
    reason: Preserve original JUnit outcomes and reconcile the rules report suite counters.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#mixedXmlPreservesSkippedCasesAndRefusesMismatchedTotals -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
  - id: SPEC04-RULE-XML-OUTCOMES-RO
    status: ACTIVE
    base: 48a854b43c8ba868e20021a976afc01280487fbd
    expires: 2027-01-12
    reason: Preserve original JUnit outcomes and reconcile the rules report suite counters.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=RuleComponentExtentReportTest#mixedXmlPreservesSkippedCasesAndRefusesMismatchedTotals -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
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
  - id: OPS-02-HANDOFF-EN
    status: ACTIVE
    base: 713341eabb1800f564031d41923e91f29b083ada
    expires: 2027-03-10
    reason: Păstrează originalele admise și califică selecția AI exactă separat de documentație și orchestrare.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ReleaseRagPlatformGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - scripts/AtfComponentSelection.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/ai-lab/build.gradle
      - whist-lab-app/ai-lab/score-artifact.gradle
  - id: RAG-RESUME-RELEASE-EN
    status: ACTIVE
    base: cae48f0066938c380650195c3520ee4801522fa9
    expires: 2027-03-10
    reason: Admite release-ul anterior pentru grupurile absente, păstrează eșecurile candidatului și verifică regulile românești revizuite față de ajutorul aplicației.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords,InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/game-core/build.gradle
  - id: WHIST-029-RULE-INPUTS-EN
    status: ACTIVE
    base: cae48f0066938c380650195c3520ee4801522fa9
    expires: 2027-03-10
    reason: Fixează release-ul 0.29.0 și dovedește că diferența din taskul de reguli schimbă doar intrările declarate ale testului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/tools/release-test-scope.mjs
      - whist-lab-app/app/build.gradle
  - id: WHIST-029-RULE-INPUTS-RO
    status: ACTIVE
    base: 34b222625d7343c65525736f599ecba3ed32ed30
    expires: 2027-03-10
    reason: Fixează release-ul 0.29.0 și dovedește că diferența din taskul de reguli schimbă doar intrările declarate ale testului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/tools/release-test-scope.mjs
      - whist-lab-app/app/build.gradle
  - id: RAG-RESUME-RELEASE-RO
    status: ACTIVE
    base: 34b222625d7343c65525736f599ecba3ed32ed30
    expires: 2027-03-10
    reason: Admite release-ul anterior pentru grupurile absente, păstrează eșecurile candidatului și verifică regulile românești revizuite față de ajutorul aplicației.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords,InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/game-core/build.gradle
  - id: OPS-02-HANDOFF-RO
    status: ACTIVE
    base: c04468dae934bf91ad1bd2c7ae4f7e74d12dbcb6
    expires: 2027-03-10
    reason: Păstrează originalele admise și califică selecția AI exactă separat de documentație și orchestrare.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ReleaseRagPlatformGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - scripts/AtfComponentSelection.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/ai-lab/build.gradle
      - whist-lab-app/ai-lab/score-artifact.gradle
```

</details>
