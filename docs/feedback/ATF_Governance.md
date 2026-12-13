# Feedback pentru guvernanță

## Pe scurt

Aici sunt lacunele deschise de guvernanță și integrare a livrării. Mecanismele stabile aparțin ghidurilor responsabile; controalele test-change păstrate rămân intrări tehnice explicite.

<a id="source-language-governance"></a>

<a id="doc-01-hosted-editions"></a>

## DOC-01 Verificarea edițiilor în GitHub Actions

**Închis · P1 · 91/100.**

GitHub Actions a trecut verificarea edițiilor curente pentru engleză la `0d1b41ec` și română la `ac937a14`. Workflow-ul citește ambele ramuri publicate și verifică perechea de documentație sigilată. [Verificarea locală](../../atf-tests/tools/check-current-documentation-editions.mjs) folosește aceeași poartă.

[Rularea GitHub Actions trecută](https://github.com/crististefanita/whist/actions/runs/48273632093) · [Workflow](../../.github/workflows/whist-documentation-editions.yml)

<details>
<summary><strong>Admiterea schimbării testelor pentru workflow-ul de documentație</strong></summary>

```yaml
testChanges:
  - id: WHIST-0310-METADATA-EN
    status: ACTIVE
    base: e6c3e7d9fb9aafe0a89e2a40430da27d55da2b51
    expires: 2027-01-13
    reason: Change the candidate APK version metadata and qualify the exact signed bytes.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0310-METADATA-RO
    status: ACTIVE
    base: b4dd3b941ae8353cc09e235d3da5400ff6fc91e4
    expires: 2027-01-13
    reason: Change the candidate APK version metadata and qualify the exact signed bytes.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: DOC-01-CURRENT-EDITIONS-EN
    status: ACTIVE
    base: 8cfafc7d3979dae6c5a61628a5817c63e7b6eca3
    expires: 2027-01-03
    reason: Califică revizia bilingvă curentă pe ambele ramuri publicate. Acceptă perechea identică și respinge modificarea prozei în engleză sau română și înregistrările de revizie diferite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - .github/workflows/whist-documentation-editions.yml
      - atf-tests/tools/check-current-documentation-editions.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
  - id: DOC-01-CURRENT-EDITIONS-RO
    status: ACTIVE
    base: 36c63a9331b323c4e1b6c93519310bbb4874519b
    expires: 2027-01-03
    reason: Califică revizia bilingvă curentă pe ambele ramuri publicate. Acceptă perechea identică și respinge modificarea prozei în engleză sau română și înregistrările de revizie diferite.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - .github/workflows/whist-documentation-editions.yml
      - atf-tests/tools/check-current-documentation-editions.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
```

</details>

## Guvernanța limbii surselor

[Contractul limbii implementării](../governance/source/ATF_SourceLanguage.md) deține inventarul surselor, controalele lexicale revizuite, limitele datelor localizate și revizia semantică obligatorie.

## Analiza statică nativă

[Ghidul analizei statice](../governance/source/ATF_StaticAnalysis.md) deține Checkstyle, PMD/CPD, SpotBugs, ArchUnit și distincția dintre execuția completă a producătorului și calitatea revizuită a codului. Politica fixată, controalele negative și ieșirea nativă originală rămân roluri distincte ale dovezilor.

## Coeziunea și evoluția pachetelor

[Responsabilitățile pachetelor](../governance/source/ATF_Packages.md), [guvernanța calității](../governance/README.md) și [practicile documentare](../governance/ATF_Documentation.md) dețin contractele implementate. [Spațierea declarațiilor](../governance/source/ATF_Packages.md#spațierea-declarațiilor) este impusă prin inventarul JVM și CLI-ul comune; este o regulă menținută, nu un TODO deschis. [Limitele testelor de browser](../../atf-ui-browser/tests/README.md#granițele-runnerului-de-diagnostic) separă componentele controlate de traseele randate.

## Calificarea afirmațiilor și lansatoarelor

[Admiterea probelor](../governance/ATF_TestChanges.md#domenii-independente-ale-probelor), [executarea colecțiilor](../testing/execution/ATF_CollectionExecution.md) și [selectarea dovezilor](../testing/execution/ATF_ReleaseEvidence.md) dețin regulile stabile.

- [Reluarea unui control](../governance/ATF_TestChanges.md#reluarea-unui-control-static-al-probei) acoperă întreruperea înaintea creării directorului controlului, reutilizarea compilării calificate și admiterea dovezilor originale.
- [Recuperarea lotului](../governance/ATF_TestChanges.md#reluarea-unui-lot-de-probe) acoperă reutilizarea pe control, dovezile originale și reluarea conservatoare după schimbarea sursei.
- [Controlul bazei cititorilor](../governance/ATF_TestChangesBaseline.md#rag-reader-baseline-proof) acoperă admiterea topologiei curente, reutilizarea limitată la consumatori și selecția conservatoare la schimbarea politicii.

- **Închis — diferență Git reală pentru un cititor.** Calificarea pleacă de la dosarul publicat 0.29.0, sub aceeași topologie. Registrul noii ediții arată responsabilii atinși de diff și hash-urile recipiselor și rapoartelor preluate. [Dovezi și selecție](../../release/README.md)
- **Închis — căile lansatorului pe Windows.** Checkpointul reîncearcă aceeași înlocuire atomică la o blocare tranzitorie. Blocarea persistentă păstrează ultimul checkpoint. Rularea din rădăcina Windows compactă verifică hash-ul fixture-ului original, raportul și identitățile reluate. [Dovezile candidatului](../../release/README.md)

- **Închis — PASS statice după întreruperea descoperirii.** Un JVM copil se oprește după șapte PASS statice, înainte de descoperirea cazurilor parametrizate. Reluarea păstrează cele șapte capturi și execută cazurile eșuate, întrerupte și nou descoperite. [Contractul de reluare](../testing/execution/ATF_CollectionExecution.md#invocation-recovery)

- **Reluarea înainte de execuție.** Primul checkpoint asociat reține colecțiile admise chiar dacă pregătirea sau execuția încă nu a început. Comparația LangGraph citește încercări încheiate. Lansatorul de componente deține acest checkpoint timpuriu. [Limita rulării](../testing/execution/ATF_QualificationExecution.md#legarea-reutilizării-componentelor-de-o-încercare)

## Proprietatea uneltelor de release și semnarea locală

[Uneltele de livrare](../../release-tools/README.md) dețin politica de livrare, semnarea și adaptoarele de publicare. [Executarea calificării](../testing/execution/ATF_QualificationExecution.md) deține pregătirea izolată, preflight-ul și erorile jurnalului; acestea sunt contracte implementate, nu lucrări deschise.

Declarația RAG-37 de mai jos rămâne acoperire de regresie întreținută; rezultatele specifice candidatului aparțin dosarului livrării.

- **Închis — RAG-42.** [Proveniența componentelor după publicare](../testing/execution/ATF_ReleaseEvidence.md#post-publication-component-provenance) și [sigiliul dosarului publicat](../platform/ATF_ReleaseRetention.md#sigilarea-publicării-înaintea-inventarului) definesc verificările menținute pentru reutilizare și conținutul publicat.
- **Închis — întreruperea push-ului atomic.** Proba cu server Git simulat acoperă răspunsul pierdut, reluarea cu referințe neschimbate și conflictul. [Procedura de publicare](../platform/ATF_ReleaseRetention.md#reconcile-interrupted-push)
- **Închis — predarea evaluării Windows din RAG-21.** Reluarea păstrează verdictul scris înaintea recipisei 02, preia recipisa 01 și execută doar evaluarea și verificarea. [Contractul de reluare](../testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
- **Închis — inițializarea încercării RAG-21.** Lipsa fișierului `run.json` oprește reluarea înaintea oricărei etape. A doua inițializare păstrează lanțul existent de recipise. [Contractul de reluare](../testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)

- **Închis — RAG-21, decizii pe invocare.** Revizia catalogului pornește din checkpointul 0.30.0. RAG confruntă deciziile cu ID-urile și rezultatele JUnit originale și cu revizia sigilată. [Selecția publicată](../testing/execution/ATF_CollectionExecution.md#reuse-published-documentation-observations)
- **Închis — corecții ale catalogului.** Totalul 0.30.0 confruntă acum cele 1.864 de invocări de componentă cu rapoartele păstrate. Diagrama calificării are săgeți etichetate și o legendă pliabilă. Rulează [verificarea editorială](../../scripts/run-documentation-governance.ps1) pe catalogul activ înainte de Maven.
- **Închis — aria profilului din RAG-21.** Resigilarea validă păstrează șase colecții și cheia compilării. Documentația folosește checkpointul 0.30.1 pentru selecția pe invocare. [Dovezi](../../release/0.30.2/reports/README.md)
- **RAG-21 · terminații de linie.** Catalogul recunoaște formele LF și CRLF ale acelorași octeți de ownership. Reconstrucția sursei și admiterea dovezilor verifică hashurile originale. [Contractul de reluare](../testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)

<details>
<summary><strong>Admiterea schimbărilor pentru aceste controale</strong></summary>

```yaml
testChanges:
  - id: WHIST-OWNERSHIP-METHOD-REVIEW-EN
    status: ACTIVE
    base: 20296bc64f664ab128fedbacde7b379f13a20597
    expires: 2027-01-12
    reason: Preserve ownership through LF and CRLF and review documentation methods before execution.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/atf-component-ownership.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-OWNERSHIP-METHOD-REVIEW-RO
    status: ACTIVE
    base: a8eb857b648cf2f15a0e524f3296de2a32de7161
    expires: 2027-01-12
    reason: Preserve ownership through LF and CRLF and review documentation methods before execution.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/atf-component-ownership.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-PUBLISHED-DOCS-RECOVERY-EN
    status: ACTIVE
    base: 969fd83152aaf5eac858bd457f2480790f769130
    expires: 2027-01-12
    reason: Admit published invocation originals and independently verify the reviewed rotation decisions.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-PUBLISHED-DOCS-RECOVERY-RO
    status: ACTIVE
    base: f82a43261072cecc0fe30c4d3abe1a1711898197
    expires: 2027-01-12
    reason: Admit published invocation originals and independently verify the reviewed rotation decisions.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-RAG-RESTORE-WEB-EN
    status: ACTIVE
    base: 49434073e5247614b3041a735bf10d716fdc3c00
    expires: 2027-01-12
    reason: Reconstruiți intrările RAG octet cu octet din sursa publicată și cereți dovezi originale pentru verdictul Web.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest#unqualifiedLocalTagsStopBeforeSourceReconstruction,WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/git-snapshot-blobs.mjs
      - atf-tests/tools/release-git-snapshot.test.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
      - atf-tests/tools/web-release-dossier.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-RAG-RESTORE-WEB-RO
    status: ACTIVE
    base: 003f8f9ee3b89d2cf8e538ff1d82501bd69ed32e
    expires: 2027-01-12
    reason: Reconstruiți intrările RAG octet cu octet din sursa publicată și cereți dovezi originale pentru verdictul Web.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest#unqualifiedLocalTagsStopBeforeSourceReconstruction,WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/git-snapshot-blobs.mjs
      - atf-tests/tools/release-git-snapshot.test.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
      - atf-tests/tools/web-release-dossier.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0296-CATALOG-DECISIONS-EN
    status: ACTIVE
    base: eb3e203b203b68c6c929ba237b516747c96f4b2d
    expires: 2027-01-03
    reason: Leagă selecția extinsă a catalogului de intrările verificate și verifică independent fiecare decizie.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0296-CATALOG-DECISIONS-RO
    status: ACTIVE
    base: 35f52fe8ae23802e6630f8c3ff9248f9574be531
    expires: 2027-01-03
    reason: Leagă selecția extinsă a catalogului de intrările verificate și verifică independent fiecare decizie.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0295-CATALOG-REPAIR-EN
    status: ACTIVE
    base: 63405649a06d59f7c15fb961b3c0391d661597ab
    expires: 2027-01-03
    reason: Leagă corecția de catalog de comparațiile JUnit originale și verifică navigarea înainte de execuție.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/check-release-artifacts.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-report-navigation.mjs
      - atf-tests/tools/release-report-navigation.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0295-CATALOG-REPAIR-RO
    status: ACTIVE
    base: bc6296c65c2aaf3e8f4b058e3897b35e10470c56
    expires: 2027-01-03
    reason: Leagă corecția de catalog de comparațiile JUnit originale și verifică navigarea înainte de execuție.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/check-release-artifacts.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-report-navigation.mjs
      - atf-tests/tools/release-report-navigation.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0294-DIFF-INVOCATIONS-EN
    status: ACTIVE
    base: 8171791374d924e929b2a9e6e6700e5a7ce81aac
    expires: 2027-01-03
    reason: Păstrează comparațiile originale și leagă încercarea înaintea execuției.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#sourceRepairSelectsExactPassesAndRetainsDiffAndFailedCases -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/app/build.gradle
  - id: WHIST-0294-DIFF-INVOCATIONS-RO
    status: ACTIVE
    base: 45a46bf64859438265f194ac349e32dfeda7f16f
    expires: 2027-01-03
    reason: Păstrează comparațiile originale și leagă încercarea înaintea execuției.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#sourceRepairSelectsExactPassesAndRetainsDiffAndFailedCases -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/SourceRepairSelection.java
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/app/build.gradle
  - id: WHIST-0293-PARTIAL-DISCOVERY-EN
    status: ACTIVE
    base: 07fb324f81ccda594ead21cd3c489cd7ea22331f
    expires: 2027-01-03
    reason: Reuse the seven sealed static successes and run only failed, interrupted and newly discovered cases after a JVM halt.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#partialDiscoveryKeepsSevenPassingBodiesAndRunsOnlyUnresolvedCases -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentExecutionListener.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0293-ATTEMPT-IDENTITY-EN
    status: ACTIVE
    base: 07fb324f81ccda594ead21cd3c489cd7ea22331f
    expires: 2027-01-03
    reason: Refuse implicit initialization during resume and duplicate initialization after partial RAG admission.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#resumeRequiresAnExistingAttemptAndInitCannotRestartIt -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
  - id: WHIST-0293-PARTIAL-DISCOVERY-RO
    status: ACTIVE
    base: 1ec90abd04f4d1e8ffbc4b87fc772bf815277172
    expires: 2027-01-03
    reason: Reuse the seven sealed static successes and run only failed, interrupted and newly discovered cases after a JVM halt.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#partialDiscoveryKeepsSevenPassingBodiesAndRunsOnlyUnresolvedCases -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentExecutionListener.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0293-ATTEMPT-IDENTITY-RO
    status: ACTIVE
    base: 1ec90abd04f4d1e8ffbc4b87fc772bf815277172
    expires: 2027-01-03
    reason: Refuse implicit initialization during resume and duplicate initialization after partial RAG admission.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#resumeRequiresAnExistingAttemptAndInitCannotRestartIt -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
  - id: WHIST-0291-READER-EN
    status: ACTIVE
    base: 5a17bef5d36d620098bc2d26aef98097010f0427
    expires: 2027-03-10
    reason: Qualify inherited Android evidence with exact published bindings and the real changed readers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0291-PUSH-EN
    status: ACTIVE
    base: 5a17bef5d36d620098bc2d26aef98097010f0427
    expires: 2027-03-10
    reason: Verify the exact remote refs after interruption and bound retries to the original atomic update.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/publish-github-release.mjs
      - atf-tests/tools/publish-github-release.test.mjs
  - id: WHIST-0291-READER-RO
    status: ACTIVE
    base: b8275c8a32ad47eaa1a5562c838d749277bd78f1
    expires: 2027-03-10
    reason: Qualify inherited Android evidence with exact published bindings and the real changed readers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0291-PUSH-RO
    status: ACTIVE
    base: b8275c8a32ad47eaa1a5562c838d749277bd78f1
    expires: 2027-03-10
    reason: Verify the exact remote refs after interruption and bound retries to the original atomic update.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/publish-github-release.mjs
      - atf-tests/tools/publish-github-release.test.mjs
  - id: WHIST-0292-WINDOWS-CHECKPOINT-EN
    status: ACTIVE
    base: 582e3e5cdebcfaae83838a9e8257d8991f06500b
    expires: 2027-03-10
    reason: Retry the same atomic checkpoint replacement after a transient Windows lock.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#transientCheckpointLockRetriesTheSameAtomicReplacement -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0292-RAG-21-HANDOFF-EN
    status: ACTIVE
    base: 582e3e5cdebcfaae83838a9e8257d8991f06500b
    expires: 2027-03-10
    reason: Keep unfinished evaluator output and resume only stages without accepted receipts.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#preservesAnUnadmittedVerdictAndResumesAtEvaluation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
  - id: WHIST-0292-WINDOWS-CHECKPOINT-RO
    status: ACTIVE
    base: 69bd64181c9186d449d342adc50ea540e8deb764
    expires: 2027-03-10
    reason: Retry the same atomic checkpoint replacement after a transient Windows lock.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#transientCheckpointLockRetriesTheSameAtomicReplacement -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0292-RAG-21-HANDOFF-RO
    status: ACTIVE
    base: 69bd64181c9186d449d342adc50ea540e8deb764
    expires: 2027-03-10
    reason: Keep unfinished evaluator output and resume only stages without accepted receipts.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#preservesAnUnadmittedVerdictAndResumesAtEvaluation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
```

</details>


## Descărcarea prin browser

[Contractul distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) separă proba API, descărcarea efectivă din browser și accesul anonim. Verificarea browserului și hash-ul fișierului primit se consemnează în [dosarul versiunii active](../../release/README.md).

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba din browserul autentificat depinde de operator și de sesiunea GitHub disponibilă. | După publicare, verificați URL-ul versiunii, fișierul primit și SHA-256, apoi deschideți auditul de pe commitul din note. Înregistrați separat răspunsurile anonime și eventualele refuzuri locale ale browserului. |

Proba de transfer prin Android DownloadManager și verificarea certificatului aparțin dosarului versiunii efectiv testate. [Contractul transferului Android](../platform/ATF_AndroidDelivery.md#separarea-accesului-de-transferul-android) descrie datele necesare, iar [accesul anonim pe ruta publică](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) are propriul criteriu de închidere.

## Acceptanța nativă a distribuției

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba nativă este păstrată cu sursele în Extent, dar lansarea ei este încă o operație TMP a operatorului. | Adaptor opt-in versionat: citește identitatea candidatului, folosește permisiuni Android proprii și separă accesul de transfer. Componentele injectează 404, fișier scurt, hash/CRC greșit, certificat absent ori diferit și timeout; nu salvează redirectul semnat. Raportul păstrează comparațiile, eroarea și durata originale, iar cleanup-ul elimină doar resursele deținute. Un singur transfer Android califică livrarea; nu se multiplică pe rezoluțiile UI. |

## Limitele calificării release-ului

Separarea sursei native de validator aparține [contractului de calificare](../testing/execution/ATF_ReleaseEvidence.md#proveniența-execuției-native-și-a-validatorului). Reutilizarea cere în continuare motor, scenariu, APK și dovezi originale neschimbate.

## Bugetul de execuție al componentelor de browser

[Runnerul de diagnostic](../../atf-ui-browser/tests/README.md#granițele-runnerului-de-diagnostic) deține bugetele de execuție și diagnosticele resurselor. Controlul RAG-39 rămâne în [baza test-change](../governance/ATF_TestChangesBaseline.md); investigațiile de timp finalizate nu sunt feedback deschis.

## Pilot LangGraph în umbră

**RAG-21 · P2 · 84/100.** Acoperirea gazdelor, recuperarea altor etape de livrare și măsurarea performanței rămân deschise. [Fluxurile de execuție](../testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph)

| Pentru închidere | Dovezi de acceptare |
| --- | --- |
| Acoperire | Rulați în pereche lansatorul determinist și graful pe gazde și în puncte de întrerupere reprezentative, cu aceleași dovezi pentru dosare gata de revizie și dosare blocate. |
| Identitate și paritate | Reutilizați etapele admise, păstrați identitățile originale ale rapoartelor și ale rezultatelor JUnit, obțineți același verdict și detectați repetarea efectelor secundare. |
| Performanță | Atingeți [pragurile de adoptare](../testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare). |

<details>
<summary><strong>Controale verificate — aria actuală</strong></summary>

- Lansatorul determinist: [recuperarea probelor statice](../../atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java) și [recuperarea invocărilor](../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java).
- Pilotul de rutare: [legarea încercării](../governance/ATF_TestChangesBaseline.md#rag-21-attempt-proof) și [reluarea din checkpointul nativ](../testing/execution/ATF_QualificationExecution.md#oprirea-și-reluarea-pilotului).
- Admiterea componentelor citește politica și proprietarii dependențelor din instantaneul candidatului. Proba modifică proprietarii din copia pregătită și înregistrează refuzul înainte de a copia dovezile. [Controlul admiterii](../../atf-tests/tools/prepare-component-reuse.test.mjs)
- Pilotul de verdict Windows: [recuperarea etapelor](../governance/ATF_TestChangesBaseline.md#rag-21-verdict-recovery-proof) și [recuperarea după oprirea forțată](../governance/ATF_TestChangesBaseline.md#rag-21-hard-stop-proof).
- Reluare după publicare în Windows. Reconstruiți sursa verificată din Git și admiteți dosarul păstrat. Reluați aceeași observație pentru a executa etapele de verdict rămase. [Contractul de recuperare](../testing/execution/ATF_QualificationExecution.md#restore-qualified-source-for-rag)

</details>

<a id="testchanges-admission-before-collection-preparation"></a>

## Admiterea testChanges înainte de pregătirea colecției

[Admiterea timpurie a probelor](../governance/ATF_TestChanges.md#admiterea-timpurie-a-controlului-sursei) și [metadatele timpurii ale livrării](../testing/execution/ATF_QualificationExecution.md#early-release-metadata) dețin verificările legate de sursă înainte de pregătire sau Maven. Reutilizarea nu ocolește acele verificări.

<a id="framework-selection-boundaries"></a>

## Limitele selecției ATF

[Responsabilii independenți](../testing/execution/ATF_CollectionExecution.md#responsabili-independenți-pentru-componentele-atf) dețin populațiile suitelor și identitățile dovezilor. [Selecția dependențelor](../testing/execution/ATF_CollectionExecution.md#selecția-după-dependențe-executabile) deține invalidarea, iar [fixture-urile lansatoarelor](../testing/execution/ATF_CollectionExecution.md#launcher-fixtures) dețin izolarea diagnosticului și costul; aceste contracte nu stabilesc o accelerare nemăsurată a livrării.

## Admiterea schemei de raportare

[Admiterea schemei de raportare](../testing/ATF_ReleaseQualification.md#admiterea-schemei-de-raportare) deține combinațiile acceptate de schemă/raport și păstrarea manifestelor istorice. Registrul nu repetă această politică implementată.

## Control activ: RAG-37 release-tools

Controlul de revizie acoperă granița modulului, mutarea metadatelor publice de semnare, clasificarea căilor protejate, proprietatea spațiului temporar extern și intrările executabile de calificare. Octeții keystore-ului local sunt excluși și protejați separat de filtrarea sursei și verificarea continuității certificatului.

<details>
<summary><strong>Controlul RAG-37 întreținut — declarație tehnică</strong></summary>

```yaml
testChanges:
  - id: RAG-37-RELEASE-TOOLS
    status: ACTIVE
    reason: >-
      Modulul Maven deține politica, porțile și adaptoarele de release; lansatoarele comune, motoarele de dovezi, infrastructura Android și raportarea rămân la proprietarii ATF existenți. Admiterea sursei protejează căile modulului, directoarele temporare Maven și ale suitelor rămân externe, dosarele release-urilor înregistrate rămân identice la nivel de octet, iar octeții cheii locale sunt excluși cu continuitatea certificatului verificată. Calificarea lansatorului a scos la iveală trei contracte depășite în fixture-uri (mock `.ps1` în loc de shim de comandă, politica modulului lipsă, text vechi pentru selector) și un defect real de ordine: rădăcina temp era respinsă după probele de capabilitate Java/Maven. Fixture-urile reflectă acum interfețele reale, iar ambele lansatoare verifică rădăcinile fizice înaintea oricărei probe de capabilitate, a directorului de execuție sau a stagingului. Colecția de componente release-tools trece 11/11; suita de guvernanță RAG trece 116/116 pe un snapshot stabil, cu un singur Extent al suitei. Calificarea candidatului, continuitatea artefactului semnat, publicarea și descărcarea sunt rezultate specifice dosarului release-ului; controlul pe sursă rămâne activ pentru schimbările viitoare. O rădăcină Windows scurtă este doar igienă pentru căi.
    base: 3c76c3b7f92da8b4c8c210777840364aa07cd0b8
    expires: 2026-12-27
    proof: "mvn -o -pl atf-tests -am -Dtest=DocumentedModuleMapGovernanceTest,ReleaseRagPlatformGovernanceTest,ReleaseRagAndroidComponentTest,LauncherSourceInventoryComponentTest,QualificationLauncherComponentTest,SigningSourceIsolationComponentTest,TestChangeReviewComponentTest,TestLayerGovernanceTest,ComponentJvmLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test; node --test --test-concurrency=1 atf-tests/tools/prepare-component-reuse.test.mjs"
    checks:
      positive:
        - atf.tests.governance.AtfRagGovernanceSuiteContractTest#theTargetedEntryPointSelectsOnlyOfflineReleaseGovernance
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#rootMapMatchesTheBuildDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#releaseToolsIsIncludedAsAnExecutableMavenOwner
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#candidateLifecycleKeepsBuildAndPublicationOutsideRagAndRequiresAnExactMainSnapshot
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#releaseToolsKeepAssessmentSigningPublicationAndSinglePolicyOwnershipSeparate
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#gitReconstructionMatchesACheckoutContainingALocalKey
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#signingMetadataMovesRequireReviewAtBothOldAndNewOwners
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#requiredToolsResolveBeforeVersionProbesAndBeforeLauncherPreparation
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#scopeBelongsToTheSuiteAndChildBytesStreamsAndExitRemainOriginal
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#componentRunnerOwnsTemporaryFilesUnderItsExternalWorkspace
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#releasePackageNamesRemainProtectedWhileTheRootReleasePayloadIsGenerated
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theComponentJvmProfileCannotChangeWithoutAReviewedControl
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideCannotHideMissingDuplicateOrIncorrectLevels
        - atf.tests.governance.source.language.SourceLanguageGovernanceTest#implementationCommentsAndDiagnosticsUseEnglish
        - atf.tests.governance.source.language.SourceLanguageComponentTest#excludesTrackedDeletionsWithoutDroppingTheRemainingInventory
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#aPinnedComponentCandidateProducesCitedHumanReviewWithoutChangingInputsOrCallingE2e
        - atf.tests.governance.documentation.release.rag.ReleaseRagAndroidComponentTest#disposableAndroidUserRequiresHashBoundPreparationAndCleanupReceipts
        - atf.tests.governance.support.LauncherSourceInventoryComponentTest#outputBoundariesKeepLegalPackagesAndDetectSourceChanges
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#aMissingConfiguredEvidenceRootIsReadyBeforeTheMavenChildStarts
      negative:
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#anUnscopedCandidateCannotReachHumanReview
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#aForgedManifestCannotCopyPrivateMaterialOrPartiallyExportPublicFiles
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#currentDayIsInclusiveButExpiredClosedAndWrongBaseCannotCoverAGate
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#relativeTemporaryDirectoryIsRejectedBeforeLaunchingTheSuite
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#componentSelectionsCannotReuseOneCanonicalExtentForTwoSuites
        - atf.tests.governance.documentation.release.rag.ReleaseRagAndroidComponentTest#disposableAndroidUserCannotPassWithoutCleanupReceipt
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#invalidTestChangeProofStopsBothLaunchersBeforeCopyOrMaven
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
    paths:
      - 'README.md'
      - 'atf-tests/src/test/java/atf/tests/governance/support/LauncherCapabilitiesComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/AtfRagGovernanceSuite.java'
      - 'atf-tests/src/test/java/atf/tests/governance/AtfRagGovernanceSuiteContractTest.java'
      - 'atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmLauncherComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmFixture.java'
      - 'atf-tests/src/test/resources/toolchain/launcher-capabilities-contract.ps1'
      - 'release-tools/.atf-signing/.gitignore'
      - 'release-tools/.atf-signing/README.md'
      - 'release-tools/.atf-signing/whist-android-test.fingerprint'
      - 'release-tools/.atf-signing/whist-android-test.pem'
      - 'release-tools/config/README.md'
      - 'release-tools/config/release-platform-rag-policy.json'
      - 'release-tools/pom.xml'
      - 'release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java'
      - 'release-tools/src/main/java/atf/release/tools/ReleaseEvidenceGate.java'
      - 'release-tools/src/main/java/atf/release/tools/ReleaseProjectRoot.java'
      - 'release-tools/src/main/java/atf/release/tools/ReleaseToolsCli.java'
      - 'release-tools/src/main/java/atf/release/tools/SigningIdentityGate.java'
      - 'release-tools/scripts/Build-SignedReleaseApk.ps1'
      - 'release-tools/scripts/Invoke-ReleaseRag.ps1'
      - 'release-tools/scripts/Invoke-ReleaseToolsJavaGate.ps1'
      - 'release-tools/scripts/Publish-GithubRelease.ps1'
      - 'release-tools/scripts/README.md'
      - 'release-tools/scripts/Resolve-ReleaseToolsProject.ps1'
      - 'release-tools/scripts/Sync-LocalRelease.ps1'
      - 'release-tools/scripts/Verify-GithubReleaseDownload.ps1'
      - 'release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java'
      - 'release-tools/src/test/java/atf/release/tools/ReleaseEvidenceGateComponentTest.java'
      - 'release-tools/src/test/java/atf/release/tools/ReleaseProjectRootComponentTest.java'
      - 'release-tools/src/test/java/atf/release/tools/ReleaseToolsComponentSuite.java'
      - 'release-tools/src/test/java/atf/release/tools/ReleaseToolsScriptBoundaryComponentTest.java'
      - 'release-tools/src/test/java/atf/release/tools/SigningIdentityGateComponentTest.java'
      - '.atf-signing/.gitignore'
      - '.atf-signing/README.md'
      - '.atf-signing/whist-android-test.fingerprint'
      - '.atf-signing/whist-android-test.pem'
      - 'atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java'
      - 'atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMapGovernanceTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseCatalogPresentation.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagCandidateFixture.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/versioning/ReleaseVersionComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageComponentTest.java'
      - 'atf-tests/tools/source-language.mjs'
      - 'atf-tests/tools/source-language-admission.test.mjs'
      - 'atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneRules.java'
      - 'atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java'
      - 'atf-tests/tools/atf-component-ownership.test.mjs'
      - 'atf-tests/tools/component-evidence-scope.mjs'
      - 'atf-tests/tools/evaluate-release-rag.mjs'
      - 'atf-tests/tools/release-evidence-freshness.mjs'
      - 'atf-tests/tools/release-test-scope.mjs'
      - 'atf-tests/tools/release-test-scope.test.mjs'
      - 'atf-tests/tools/android-e2e-runtime-scope.test.mjs'
      - 'atf-tests/tools/android-user-ownership.test.mjs'
      - 'atf-tests/tools/component-proof-compiler-reuse.test.mjs'
      - 'atf-tests/tools/visual-contracts.test.mjs'
      - 'atf-tests/tools/snapshot-io.test.mjs'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagComponentEvidenceFixture.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagAndroidComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java'
      - 'atf-tests/tools/prepare-component-reuse.test.mjs'
      - 'config/atf-component-dependencies.json'
      - 'config/atf-component-reader-seals.json'
      - 'config/atf-governance-policy.json'
      - 'config/atf-test-suites.json'
      - 'config/documentation-editions.json'
      - 'config/release-platform-rag-policy.json'
      - 'docs/feedback/ATF_Governance.md'
      - 'docs/feedback/README.md'
      - 'docs/platform/ATF_AndroidDelivery.md'
      - 'docs/platform/ATF_ReleaseRetention.md'
      - 'docs/testing/ATF_ReleaseQualification.md'
      - 'docs/testing/ATF_TestingGuide.md'
      - 'release-tools/README.md'
      - 'release-tools/src/test/README.md'
      - 'scripts/AtfAndroidPreflight.ps1'
      - 'scripts/README.md'
      - 'pom.xml'
      - 'scripts/AtfSigningSourcePolicy.ps1'
      - 'scripts/AtfLauncherCapabilities.ps1'
      - 'scripts/run-atf-governance.ps1'
      - 'scripts/AtfComponentJvm.ps1'
      - 'scripts/AtfFileDigest.ps1'
      - 'scripts/run-component-suites.ps1'
      - 'whist-lab-app/app/build.gradle'
    allowDelete: true
```

</details>

## Control menținut pentru recuperarea lotului

<details>
<summary><strong>Control de regresie legat de sursă — declarație tehnică</strong></summary>

```yaml
testChanges:
  - id: RAG-36-BATCH-RECOVERY
    status: ACTIVE
    base: 3a2e79a0b7ffce267c5d36cc3d200322192a9645
    expires: 2026-12-27
    reason: >-
      The launcher resumes each static proof control through the existing invocation admission port. Complete source and compiled dependencies remain conservative identity boundaries; only the validated attempt-owned JVM temporary address is represented by a stable role. Batch promotion still requires every control, the exact review plan and the final snapshot. Recovery components count real JUnit bodies and preserve original reports; units reject foreign, duplicate or missing temporary options. Adjacent governance keeps native source ownership and existing configuration/documentation components in their primary suite; Unicode fixture names remain localized data.
    proof: "mvn -o -pl atf-tests -am -Dtest=TestChangeBatchRecoveryComponentTest,TestChangeBatchComponentTest,StaticProofRecoveryComponentTest,ProofRuntimeIdentityUnitTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.execution.proofs.TestChangeBatchRecoveryComponentTest#mixedBatchRecoveryExecutesOnlyTheFailedBodyAndPreservesOriginalReports
      negative:
        - atf.tests.execution.proofs.TestChangeBatchRecoveryComponentTest#sharedContextDriftAndAmbiguousBundlesCannotPromoteRecoveredProofs
    paths:
      - 'scripts/AtfTestChangeBatch.ps1'
      - 'scripts/run-component-suites.ps1'
      - 'atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java'
      - 'atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java'
      - 'atf-tests/src/test/java/atf/tests/execution/proofs/BatchProofRecoveryFixture.java'
      - 'atf-tests/src/test/java/atf/tests/execution/proofs/ProofRuntimeIdentity.java'
      - 'atf-tests/src/test/java/atf/tests/execution/proofs/ProofRuntimeIdentityUnitTest.java'
      - 'atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java'
      - 'atf-tests/src/test/java/atf/tests/suites/components/AtfDocumentationComponentSuite.java'
      - 'atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java'
      - 'atf-ui-browser/tests/local-game-conformance.mjs'
      - 'atf-tests/tools/component-proof-compiler-reuse.test.mjs'
      - 'atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java'
```

</details>

## Controlul reviziei spațierii metodelor

<details>
<summary><strong>Control menținut pentru spațierea declarațiilor</strong></summary>

```yaml
testChanges:
  - id: GOV-METHOD-SPACING-20261202
    status: ACTIVE
    reason: >-
      Adaugă verificarea exclusiv sintactică a spațierii metodelor și constructorilor în inventarul JVM și CLI-ul comune. Corecțiile adaugă doar spațiu între declarații; arborii sintactici normalizați, literalii, comentariile, adnotările și oracolele originale ale testelor rămân neschimbate. Matricile unitare păstrează cazurile-limită ale limbajului; componentele auditabile injectează și repară defecte prin rădăcinile Maven și Gradle declarate și păstrează paritatea diagnosticelor CLI.
    base: c72770fbbd1a8a65055b4b2656833cd1db3251bd
    expires: 2027-01-02
    proof: "mvn -o -pl atf-tests -am -Dtest=JavaMethodSpacingUnitTest,JavaMethodSpacingComponentTest,AtfSourceQualityGovernanceTest,JvmInventoryCliComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.spacing.JavaMethodSpacingComponentTest#acceptsRepairedDeclarationsWithoutInspectingGeneratedOutput
      negative:
        - atf.tests.governance.source.spacing.JavaMethodSpacingComponentTest#rejectsUnseparatedMavenAndGradleMethodsWithTheSameCliDiagnostics
        - atf.tests.governance.source.spacing.JavaMethodSpacingComponentTest#malformedOwnedSourceFailsClosed
    paths:
      - atf-test-android/src/main/java/atf/android/AdbClient.java
      - atf-test-android/src/main/java/atf/android/evidence/FontScaleRestoration.java
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentPublication.java
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentReports.java
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java
      - atf-test-android/src/main/java/atf/android/evidence/component/ComponentInputs.java
      - atf-test-android/src/main/java/atf/android/evidence/component/publication/ComponentReportPublication.java
      - atf-test-android/src/main/java/atf/android/evidence/component/snapshot/CapturedInvocation.java
      - atf-test-android/src/main/java/atf/android/evidence/component/snapshot/ComponentCaptureJournal.java
      - atf-test-android/src/main/java/atf/android/evidence/flow/UiSanityPlan.java
      - atf-test-android/src/main/java/atf/android/evidence/text/EvidenceTextParts.java
      - atf-test-android/src/main/java/atf/android/evidence/timing/AndroidPhaseTiming.java
      - atf-test-android/src/main/java/atf/android/evidence/timing/AndroidPhaseTimingCodec.java
      - atf-test-android/src/main/java/atf/android/process/CommandProcess.java
      - atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java
      - atf-test-android/src/test/java/atf/android/ai/AiBidFixtures.java
      - atf-test-android/src/test/java/atf/android/ai/OneCardDomainComponentTest.java
      - atf-test-android/src/test/java/atf/android/component/AndroidComponentAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/display/HandGeometryDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/SyntheticTableHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportAuditComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistDenseLayoutE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistMenuLayoutE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistReleaseSmokeE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidHierarchyFreshnessTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverActionTraceTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverCaptureTimingTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/actions/AndroidUiActionsComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyContractComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteRomanianExpertE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteWhistLabMatchE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/WhistLabContinuationTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/WhistLabRomanianExpertE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/recorded/OriginalMatchOracle.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/recorded/OriginalMatchOracleTest.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/recorded/OriginalWhistState.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/recorded/OriginalWhistStateTest.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/recorded/RecordedRomanianMatchAuditTest.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/romanian/RomanianMatchOracle.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/romanian/RomanianMatchOracleSeriesTest.java
      - atf-test-android/src/test/java/atf/android/e2e/oracle/romanian/RomanianMatchOracleTest.java
      - atf-test-android/src/test/java/atf/android/e2e/player/WhistChallenger.java
      - atf-test-android/src/test/java/atf/android/e2e/player/WhistChallengerTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/NameHistoryScenarios.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsContext.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixtures.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContract.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContractComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/SeriesRankingScenarios.java
      - atf-test-android/src/test/java/atf/android/e2e/records/legend/HistoryLegendAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfiles.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidContext.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/release/autogame/AutoGameReleaseScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/release/isolation/ReleaseBackupContract.java
      - atf-test-android/src/test/java/atf/android/e2e/release/isolation/ReleaseBackupContractComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/turn/BidChoiceObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTimingComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/AndroidUiFlowEvidence.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowCheckpointComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowJournalUnitTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/PairedSanityComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/replay/CapturedAndroidFlow.java
      - atf-test-android/src/test/java/atf/android/e2e/support/replay/CapturedAndroidFlowComponentTest.java
      - atf-test-android/src/test/java/atf/android/evidence/FontScaleRestorationComponentTest.java
      - atf-test-android/src/test/java/atf/android/evidence/component/ComponentInputSettingsTest.java
      - atf-test-android/src/test/java/atf/android/evidence/text/EvidenceTextPartsComponentTest.java
      - atf-test-android/src/test/java/atf/android/process/CommandProcessComponentTest.java
      - atf-test-android/src/test/java/atf/android/process/ProcessFixture.java
      - atf-tests/src/main/java/atf/tests/distribution/ApkDownloadTarget.java
      - atf-tests/src/main/java/atf/tests/distribution/ApkPayload.java
      - atf-tests/src/main/java/atf/tests/distribution/GitHubApkDownload.java
      - atf-tests/src/main/java/atf/tests/distribution/ReleaseDownloadSelection.java
      - atf-tests/src/main/java/atf/tests/distribution/ReleasePaths.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationPathRules.java
      - atf-tests/src/main/java/atf/tests/jvm/JavaMethodSpacing.java
      - atf-tests/src/main/java/atf/tests/jvm/JavaSourceParser.java
      - atf-tests/src/main/java/atf/tests/jvm/JvmArchitecture.java
      - atf-tests/src/main/java/atf/tests/learning/EvidencePolicy.java
      - atf-tests/src/main/java/atf/tests/learning/EvidencePolicyYaml.java
      - atf-tests/src/main/java/atf/tests/learning/InlineComparisonValues.java
      - atf-tests/src/main/java/atf/tests/learning/LearningReportHtmlAudit.java
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/main/java/atf/tests/reporting/GameEvidenceBodies.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportConfiguration.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportPhase.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportPolicy.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportPresentation.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportSession.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportTextAudit.java
      - atf-tests/src/main/java/atf/tests/reporting/aggregate/ComponentReportCoverage.java
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/test/java/atf/libraries/LibraryReadmeExamplesIntegrationTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryWorkspaceTest.java
      - atf-tests/src/test/java/atf/tests/browser/runner/BrowserRunnerComponentTest.java
      - atf-tests/src/test/java/atf/tests/browser/runner/BrowserSessionFixture.java
      - atf-tests/src/test/java/atf/tests/browser/runner/WhistBrowserChecksComponentTest.java
      - atf-tests/src/test/java/atf/tests/browser/toolchain/BrowserToolchainComponentTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - atf-tests/src/test/java/atf/tests/contracts/HeuristicCatalogContractTest.java
      - atf-tests/src/test/java/atf/tests/execution/components/AggregateComponentAudit.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentExecutionListener.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/ProofRecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/ProofRuntimeIdentityUnitTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/TestChangeBatchRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCaptureUnitTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/ApkDownloadComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/DownloadSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ApkIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ApkIntegrityComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/JunitIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/JunitIntegrityComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ManifestIntegrityComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseFiles.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseFilesUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/fixture/ReleaseFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/html/HtmlInvocationIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/html/HtmlInvocationIntegrityComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagCandidateFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagEvaluatorProbe.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/AchievementOwnerComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/NativeEvidenceProbe.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java
      - atf-tests/src/test/java/atf/tests/governance/source/ParserCostProbe.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/ai/AiSampleEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeEditorialProofComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/DomainGitFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/ReviewedDomains.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/reporting/ReportProducerInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/spacing/JavaMethodSpacingComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/spacing/JavaMethodSpacingUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneRules.java
      - atf-tests/src/test/java/atf/tests/governance/suites/SuiteOwnershipGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/SuiteOwnershipRules.java
      - atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/SelectionCostProbe.java
      - atf-tests/src/test/java/atf/tests/learning/selection/SelectionFixture.java
      - atf-tests/src/test/java/atf/tests/publishing/FullMatchExtentReportTest.java
      - atf-tests/src/test/java/atf/tests/publishing/RomanianExpertExtentReportTest.java
      - atf-tests/src/test/java/atf/tests/publishing/RuleComponentExtentReportTest.java
      - atf-tests/src/test/java/atf/tests/publishing/WhistAiTrainingExtentReportTest.java
      - atf-tests/src/test/java/atf/tests/publishing/WhistCorpusExtentReportTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportAudit.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportTextAuditContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/CapturedTextProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProcessComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/aggregate/ComponentReportCoverageTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/reporting/text/ReportTextValueMatcher.java
      - atf-tests/src/test/java/atf/tests/reporting/text/ReportTextValueMatcherTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-ui-browser/pages/src/main/java/ro/cardtable/browser/WhistPage.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserExperience.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGame.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserLayoutJson.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/BrowserAcceptanceSession.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/BrowserCheckResults.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/StaticSiteHost.java
      - atf-ui-browser/whist/src/main/java/ro/whistlab/browser/WhistBrowser.java
      - atf-ui-browser/whist/src/main/java/ro/whistlab/browser/WhistMatch.java
      - atf-validation/src/main/java/atf/validation/ai/AiEvaluationSnapshot.java
      - atf-validation/src/main/java/atf/validation/contract/ContractEvaluation.java
      - atf-validation/src/main/java/atf/validation/contract/JsonPathSupport.java
      - atf-validation/src/main/java/atf/validation/contract/JsonSchemaValidator.java
      - atf-validation/src/main/java/atf/validation/contract/ResponseContractRuleSet.java
      - atf-validation/src/main/java/atf/validation/contract/schema/JsonSchemaCapabilities.java
      - atf-validation/src/main/java/atf/validation/contract/schema/JsonValueEquality.java
      - atf-validation/src/test/java/atf/validation/JsonPresenceContractTest.java
      - atf-validation/src/test/java/atf/validation/JsonSchemaContractTest.java
      - atf-validation/src/test/java/atf/validation/ResponseContractReporterTest.java
      - atf-validation/src/test/java/atf/validation/ValidationPreviewRedactionTest.java
      - atf-validation/src/test/java/atf/validation/protocol/ValidationProtocolTest.java
      - atf-validation/src/test/java/atf/validation/scalar/JsonScalarEqualityContractTest.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java
      - whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/ContractGuarantee.java
      - whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/IndependentPlayer.java
      - whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/OneCardBidBelief.java
      - whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/RolloutPlanner.java
      - whist-lab-app/ai-lab/src/test/java/ro/whistlab/coach/IndependentPlayerContractTest.java
      - whist-lab-app/ai-lab/src/test/java/ro/whistlab/coach/LocalPositions.java
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/NativeStorageChecks.java
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/NativeStorageRecovery.java
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/StorageRecoveryInstrumentation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/MainActivity.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementScreenOwner.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/fixtures/DebugReplay.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/AndroidHighScoreStorage.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/HighScoresDialog.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/navigation/AppNavigation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/CheckpointPreferenceIntegrity.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/GameSessionStore.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/profile/PlayerPreferences.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/profile/PlayerSettingsDialog.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryGridMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryView.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/award/SeriesPointsFrame.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/MenuScreens.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/ScoreScreens.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/ScreenViews.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/SetupScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/WhistMenuContent.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/TableGeometry.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/TableViewportPolicy.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/window/WindowContent.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/HistoryRasterProjection.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryRaster.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryRasterAudit.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryRecoveryProof.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryViewportRaster.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistAchievementOfflineCalibrationTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionFlowComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionMotionComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionResizeComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/BidSelectionFixtures.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/HumanBidContextComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/highscores/HighScoreRepositoryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/AiTurnCoordinatorComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/persistence/GamePersistenceRankingComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryOutcomeComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistorySeriesComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryTableComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/series/AwardRasterFixture.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/androidTest/java/ro/cardtable/ui/cards/CardTypographyMeasurement.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/achievements/AchievementScreen.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/animation/AndroidCollectionSurface.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceView.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandFan.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/menu/HomeMenu.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/observation/AndroidSurfaceObservation.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/profile/PlayerNameDialog.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreHistoryView.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreTableView.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/screens/GameTitleBar.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/screens/ScreenViews.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/seat/PlayerSeatFrame.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/android/PlayedCardsView.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/TrickCollectionRun.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/cards/CardHighlight.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/hand/HandInput.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/ActionTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/MenuTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/RenderedSurface.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/SurfaceEpoch.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/profile/NameEdit.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryGridMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryScrollSync.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/ScoreTableContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/seat/SeatContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableGeometry.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableSizing.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableViewportPolicy.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/HistoryGridComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/ScoreContentComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/turn/TurnPacingComponentTest.java
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/RenderedSurfaceAudit.java
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/SurfaceObservation.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/testing/RenderedSurfaceUnitTest.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/ContractEndgame.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/ContractGuarantee.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/LateDiscard.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/MonteCarloAi.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/OneCardBidBelief.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/PublicSalvage.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/forecast/ExactContractRates.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/forecast/StreakForecast.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/simulation/SearchCancellation.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/config/GameConfig.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/model/ImmutableLists.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/rules/HowToPlay.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/GameSession.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/HandPlay.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/MatchSummary.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/ScoreHistory.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/IndependentPlayerModelTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/PreviousIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/RoundFourIndependentOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/RoundFourIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/RoundThreeIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v11/RoundElevenContractGuarantee.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v11/RoundElevenIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v11/RoundElevenOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v11/RoundElevenRolloutPlanner.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v6/RoundSixIndependentOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v6/RoundSixIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v8/RoundEightIndependentPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v8/RoundEightOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/baseline/v8/RoundEightRolloutPlanner.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/research/bidding/BidEvidence.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/research/bidding/OpeningBidEvidence.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/research/publictail/PublicTailPlannerProbe.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/strategy/SafetyCoversPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/strategy/SafetyGreedyPlayer.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/contract/ObservedLateMissRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostPositions.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/cost/CostProfile.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/CertifiedContractRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/ContextualHonorDiscardTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/ContractEndgameTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/LateDiscardBoundaryTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/MonteCarloAiTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/OneCardBidBeliefTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/PublicSalvageTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/engine/inference/ContextualHonorGuaranteeTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/forecast/BidForecastContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/forecast/DominantBidContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/forecast/ExactBeliefTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/forecast/StreakForecastTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/OpeningBidEvidenceTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/PublicTailInformationTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/RolloutBoundsOracleTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/SmallWorldEnumerationTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/AiStrategyRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/DifficultyContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/LargeHandStrategyTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/LostGameContractRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/PromotedMasterLossTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/SafetyPreferenceTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPair.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/legacy/LegacyMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v10/RoundTenContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v10/RoundTenLateDiscard.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v10/RoundTenMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v10/RoundTenOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v11/RoundElevenContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v11/RoundElevenContractGuarantee.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v11/RoundElevenLateDiscard.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v11/RoundElevenMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v11/RoundElevenOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenContractGuarantee.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenLateDiscard.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v14/RoundFourteenPublicSalvage.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenContractGuarantee.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenLateDiscard.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v17/RoundSeventeenPublicSalvage.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v2/RoundTwoContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v2/RoundTwoMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v3/RoundThreeContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v3/RoundThreeMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v4/RoundFourContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v4/RoundFourMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v4/RoundFourOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v6/RoundSixContractEndgame.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v6/RoundSixLateDiscard.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v6/RoundSixMonteCarloAi.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/baseline/v6/RoundSixOneCardBidBelief.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/ArenaProfileReplayTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/RoundEighteenTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/RoundElevenTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/RoundFifteenTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/RoundFourGameOracleTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/RoundTwelveTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/evaluation/StrategyArenaTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/mining/LossMiningTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/reference/AcceptedBaselineViews.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/reference/FrozenContinuationContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/reference/RolloutPolicy.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/regression/RolloutPolicyRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/regression/SafetyPlanningCasesTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/AiTrainingTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/DualLearningTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/RoundFiveTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/RoundFourTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/RoundSevenTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/learning/tournament/RoundSixTournamentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/match/ObservedOriginalReplayTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/model/CardPresentationTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/model/RomanianStreakContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/research/bidding/BidEvidence.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/research/bidding/BidEvidenceTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/research/bidding/ContractPressure.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/research/bidding/ContractPressureTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/research/bidding/OpeningBidEvidence.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/GameRulesBoundaryTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/OriginalInstructionsContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/OriginalVariantContractTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistRulesTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/CheckpointHistoryAuditTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/GameCheckpointIntegrityTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/GameCheckpointRejectionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/GameSessionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/MatchSummaryTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/RomanianWhistSessionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/ScoreTranslationRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/CapturedRegression.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/ForcedContract.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/OriginalVariantModelTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/PublicEndgameOracle.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/RoundFourGameOracle.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/match/OfflineMatchHarness.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/match/PlayerObservations.java
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/BridgeCases.java
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/matrix/ExhaustiveMatrixChecksComponentTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleAuditRule.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleInputs.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleIntent.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradlePublication.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleReport.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/assertions/GradleAssertions.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/input/CapturedValue.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/matrix/ExhaustiveMatrixChecks.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/verification/CapturedPngVerifier.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/verification/GradleReportVerifier.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementCatalog.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementRepository.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementState.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistHandFacts.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/HumanBidSelection.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/cards/WhistCardFace.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScoreRepository.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScores.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/localization/WhistUiText.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreHistoryTable.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/screens/MatchSetup.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TableLayoutMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TrickCardMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/content/WhistTableContent.java
```

</details>


## Guvernanță comună și responsabilitate nativă

Implementarea portabilă aparține Governance Kit fixat. [Contractul de integrare](../governance/ATF_Governance_Library.md) definește algoritmii comuni și politica locală documentată; adaptoarele native și exemplele de regresie păstrate mențin acceptanța Whist în proiect.

Integrarea păstrează regula locală `GOV-METHOD-SPACING`, selecția explicită în suita nativă și cele nouă exemple de regresie ale acesteia. Adaptorul `ParsedSource` reutilizează pozițiile sintactice din publicația fixată; cele 21 de verificări native și toate cele trei cazuri ale acceptanței originale au trecut pe sursa integrată.

<details>
<summary><strong>Autoritatea originală a acceptanței</strong></summary>

- Sursa generației: `798a12172fdaca9412894ef5fae1fd8e1c758d25`.
- Baza reviziei: `d3f4df3ea1877cd3121869b8e8caaa2fbe0204fa`.
- SHA-256 al raportului HTML original: `70a8ae1cd200fdb9f8a84b39a64cbe7bc0e71f116a0a0a7247c6b8f5f238ea6a`.
- Autoritate portabilă: `ATF_TEST_CHANGE_PROOF_ROOT/GOV-SHARED-LIBRARY-EXTRACTION/proof.json`.

Păstrează raportul `component-report.html` lângă chitanța originală. Nu mai există acțiuni deschise pentru adoptarea bibliotecii; acceptanța produsului și controalele istorice păstrează propriul domeniu.

</details>

<a id="shared-source-analysis-qualification"></a>

## Calificarea analizei comune a surselor

Implementarea mută inventarul, regulile Java, spațierea, coeziunea și faptele adnotărilor în biblioteca comună. Whist păstrează profilul, oracolele native și protocolul probelor originale. Schimbarea revizuită este calificată prin propriile dovezi legate de surse; rezultatele istorice de mai sus își păstrează domeniul original.

Controlul revizuit este în [registrul verificat](../governance/ATF_TestChangesBaseline.md#gov-shared-source-hardening). Calificarea anterioară integrării a acoperit ambele ediții.

| Dovadă | Domeniu original |
|---|---|
| Guvernanță nativă | 138 de cazuri delimitate și 3 verificări originale controlate pentru fiecare ediție |
| Păstrarea testelor | Toate cele 693 de fișiere de test din amonte și toate declarațiile native originale din fișierele modificate |
| Inventar Java | 1.067 de fișiere la acea revizie |

<details>
<summary><strong>Acceptanța originală legată de surse</strong></summary>

- Sursa generației: `d84b841fb87f8c300ff982d86a31f4a7e4956cee`.
- Baza reviziei: `3ff470d1a89370dbb6ed977ffcc291d1db360123`.
- SHA-256 al raportului HTML Extent original: `3766430de6ef9e7347d0422038e0d86366de16c4739c55a424a45aed61558111`.
- Autoritate portabilă: `ATF_TEST_CHANGE_PROOF_ROOT/GOV-SHARED-SOURCE-HARDENING/proof.json`.

Păstrează raportul original lângă chitanța sa. Schimbările protejate ulterioare cer în continuare admiterea normală legată de surse; aceste dovezi nu califică fluxuri de produs sau randarea nativă.

</details>

Verificarea integrării a constatat că mutarea cititorilor în biblioteca comună a invalidat topologia înregistrată.

- Cele 1.711 intrări prezente în ambele inventare au păstrat aceiași consumatori.
- Pentru topologia nouă, registrul cere probe distincte pentru selecția exactă și pentru respingerea dependențelor neverificate. [Procedura de calificare](../testing/execution/ATF_CollectionExecution.md).
- Harta modulelor include dependența de compilare a modulului de teste față de biblioteca de guvernanță.
- Controlul web admite clasa responsabilă de continuitatea mesei de joc și respinge un selector din alt domeniu de raportare.
- Decizia de release necesită dovezi originale pentru toate colecțiile cerute de politica sursei.

Prima rulare a componentelor pe Windows a evidențiat și două limite ale mediului de verificare.

- Git nu a putut indexa unele fișiere de test aflate pe căi lungi. Activarea căilor lungi pentru procesul Git a permis indexarea aceluiași fișier în izolare.
- Unele verificări ale prezentării Android au depășit limita de așteptare a browserului sau a procesului. Calificarea pentru release rămâne deschisă pentru aceste rapoarte originale.

## GOV-QUALITY-DECODER-20261203 — decodarea rapoartelor native

Whist folosește modelul Governance Kit G6 pentru rapoartele native. Inventarul claselor, pragul CPD și asocierea constatărilor cu fișierele aparțin proiectului.

- Cele șase probe pozitive și cele trei controale negative au trecut în lansatorul de componente.
- Cele 1709 căi comune și-au păstrat consumatorii. Modificările simulate ale celor cinci intrări de publicare au selectat toate cele șapte colecții.
- Sursa verificată este `e0b6ed8ef924ebceb5bfdaf11555e571cb041c37`. Raportul Extent are SHA-256 `3282412249a746dbd2a364f28b16d26fd1a688224fb3854394fd92fabc812485`.

În revizia EN anterioară, proba de reutilizare a depășit limita de 45 s. Lansatorul a verificat opt capturi originale și a reexecutat cazul rămas pe aceeași sursă.

## GOV-RECORDS-HISTORY-20261204 — observarea istoricului scorului

Verificările de componente și scenariul de lansare folosesc același cititor din `records.history`. Pachetul `records` are opt fișiere directe și respectă limita proiectului.

- Trei probe pozitive și două controale negative verifică citirea în ambele limbi, scorurile nevalide și limita pachetului.
- Cele șase metode din `RecordsFixturesComponentTest` au trecut și în modulul Android. Ghidul de analiză statică separă acum pachetul PMD de pașii de verificare.

Raportul Extent al controlului are SHA-256 `f673831f2a7b3d0670053602aa7d62e97667a30b2ed503e324b94676131eb0ac`. [Registrul tehnic](../governance/ATF_TestChangesBaseline.md) identifică selecțiile și sursele protejate.

<details>
<summary><strong>Controlul publicării Governance Kit</strong></summary>
```yaml
testChanges:
  - id: J4-GOVERNANCE-KIT-G19-MAIN
    status: ACTIVE
    base: 0ff073cb309b5c7d455ec8517ab2264bcd212b92
    expires: 2027-01-03
    reason: Selectează perechea calificată de producător și păstrează guvernanța locală și admiterea binarelor.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: J4-GOVERNANCE-KIT-G19-MAIN-RO
    status: ACTIVE
    base: 714e0bc0de9c1b0cec8166fa7124c90eb66221e7
    expires: 2027-01-03
    reason: Selectează perechea calificată de producător și păstrează guvernanța locală și admiterea binarelor.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=TestChangeGovernanceTest,GovernanceLibraryAdoptionTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml

```

</details>

<details>
<summary><strong>Controlul selecției la resigilare</strong></summary>

```yaml
testChanges:
  - id: WHIST-0302-RESEAL-EN
    status: ACTIVE
    base: 7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf
    expires: 2027-01-13
    reason: Bind the catalog profile to documentation and preserve Maven compile provenance.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,InvocationRecoveryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/component-compiler-inputs.mjs
      - atf-tests/tools/component-compiler-inputs.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/AtfCompilerIdentity.ps1
      - whist-lab-app/app/build.gradle
  - id: WHIST-0302-RESEAL-RO
    status: ACTIVE
    base: 5ee5318b1c4e6d01f73f437e5b5d995c002a3efe
    expires: 2027-01-13
    reason: Bind the catalog profile to documentation and preserve Maven compile provenance.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,InvocationRecoveryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/component-compiler-inputs.mjs
      - atf-tests/tools/component-compiler-inputs.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/AtfCompilerIdentity.ps1
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Controlul reluării după o corecție verificată</strong></summary>

```yaml
testChanges:
  - id: WHIST-0303-DRAFT-RECOVERY-EN
    status: ACTIVE
    base: 6d0e9f84466807bded895d9b16e0864a106cd54b
    expires: 2027-01-13
    reason: Bind draft corrections to a reviewed method and preserve collection provenance in archived originals.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-0303-DRAFT-RECOVERY-RO
    status: ACTIVE
    base: 8e9b41271d887ca01594536b6193f0a361c8c126
    expires: 2027-01-13
    reason: Bind draft corrections to a reviewed method and preserve collection provenance in archived originals.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#catalogRepairRetriesObserversAndKeepsReviewedFixtureParameters -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-recovery-artifacts.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
```

</details>
