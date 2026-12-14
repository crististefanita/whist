# Calificarea infrastructurii locale de testare

## Pe scurt

Registrul urmărește infrastructura locală și dovezile componentelor. [Contractul Kitului de testare](../../lib/README.TestKit.md) deține primitivele reutilizabile.

<a id="ops-01-live-release-identity"></a>

## OPS-01 Identitatea versiunii în checkout-ul live

Închis. Ambele ramuri live și APK-ul 0.30.3 descărcat coincid cu identitatea din catalog și suma verificată. [Dovada descărcării](../../artifacts/0.30.3/reports/distribution-verification.json) · [Verificarea recurentă](../platform/ATF_ReleaseRetention.md)

## Concurența Kitului

[Suportul comun](../../lib/README.TestKit.md#scope-și-integrare) deține primitivele și probele generice. Consumatorul păstrează acceptanța adaptorului Android; transferul nu califică paralelismul și nu închide criteriul.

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

**Închis.** Revizia de orchestrare leagă checkpointul original, raportul HTML și proveniența de cele opt metode ale corpusului. Dosarul de calificare consemnează decizia pentru fiecare invocare.

| Observație în 0.30.3 | Dovadă |
|---|---|
| Dovezi publicate | 13 colecții preluate din 0.30.2. Arhiva păstrează checkpointul, raportul și proveniența fiecăreia dintre cele șase colecții selectate. [Originalele](../../artifacts/0.30.3/reports/component/invocation-originals.json) |
| Reluare | 405 rezultate individuale preluate. Au rulat 328 de invocări, inclusiv două FAIL anterioare. Încercarea incompletă înlocuită a dus separat la repetarea a 99 de PASS. [Selecția](../../artifacts/0.30.3/reports/diagnostics/selection-totals.json) · [Încercarea întreruptă](../../artifacts/0.30.3/reports/diagnostics/superseded-draft.json) |
| Arie rămasă | Cititorul larg din orchestrare a selectat proba corpusului la modificarea uneltelor de recuperare. [Intrările revizuite](../../artifacts/0.30.3/reports/diagnostics/handoff-draft-review.json) |

[Revizia invocărilor corpusului](../testing/execution/ATF_CollectionExecution.md#corpus-invocation-review) leagă cele opt metode de intrările executate. Un diff independent din recuperare păstrează cele opt rezultate PASS eligibile. O schimbare a profilului de lucru selectează metoda lui.

O schimbare în JAR-ul sau POM-ul Reporting afectează toate metodele, fiindcă toate folosesc aserțiunile auditate comune. O schimbare în ghidul bibliotecii lasă toate cele opt metode eligibile pentru reutilizare.

[Regulile de reluare](../testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction) · [Investigațiile istorice](https://github.com/crististefanita/whist/blob/7a9b3cbad790acd135e428d9f04ff19e274fea2e/docs/feedback/ATF_TestInfrastructure.md#ops-02-component-evidence-continuation)

## Documentația executabilă a produsului

<a id="spec-01"></a>

[Verificarea capabilităților](../testing/ATF_TestingGuide.md#capability-evidence) definește nivelurile de testare cerute.

<a id="spec-03"></a>

### SPEC-03 Calificarea regulilor publicate în română

Închis. [Verificarea edițiilor](../../atf-tests/tools/documentation-editions.mjs) compară ghidul românesc revizuit cu ajutorul calificat al aplicației și consemnează hash-urile și liniile diferite.

<a id="spec-04"></a>

### SPEC-04 Legarea verdictelor de execuțiile observate

Închis pentru publicare, execuția originală, depășirea timpului și datele opționale de raportare a regulilor. [Contractul dovezilor Web](../testing/execution/ATF_ReleaseEvidence.md#web-verdict-evidence) deține verificările. [Comparația nativă APK și Chrome](platform/ATF_UiBrowser.md) rămâne deschisă.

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
