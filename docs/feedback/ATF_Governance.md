# Feedback pentru guvernanță

## Pe scurt

Aici sunt lacunele deschise de guvernanță și integrare a livrării. Mecanismele stabile aparțin ghidurilor responsabile; controalele test-change păstrate rămân intrări tehnice explicite.

<a id="source-language-governance"></a>

## Guvernanța limbii surselor

[Contractul limbii implementării](../governance/ATF_SourceLanguage.md) deține inventarul surselor, controalele lexicale revizuite, limitele datelor localizate și revizia semantică obligatorie.

## Coeziunea și evoluția pachetelor

[Responsabilitățile pachetelor](../governance/ATF_Packages.md), [guvernanța calității](../governance/README.md) și [practicile documentare](../governance/ATF_Documentation.md) dețin contractele implementate. [Limitele testelor de browser](../../atf-ui-browser/tests/README.md#granițele-runnerului-de-diagnostic) separă componentele controlate de traseele randate.

## Calificarea afirmațiilor și lansatoarelor

[Admiterea probelor](../governance/ATF_TestChanges.md#domenii-independente-ale-probelor), [executarea colecțiilor](../testing/ATF_CollectionExecution.md) și [selectarea dovezilor](../testing/ATF_ReleaseEvidence.md) dețin regulile stabile.

[Recuperarea lotului](../governance/ATF_TestChanges.md#reluarea-unui-lot-de-probe) deține reutilizarea per control pe un snapshot calificat, dovezile originale și fallback-ul conservator după schimbarea sursei. Registrul nu repetă acel contract implementat.

## Proprietatea uneltelor de release și semnarea locală

[Uneltele de livrare](../../release-tools/README.md) dețin politica de livrare, semnarea și adaptoarele de publicare. [Executarea calificării](../testing/ATF_QualificationExecution.md) deține pregătirea izolată, preflight-ul și erorile jurnalului; acestea sunt contracte implementate, nu lucrări deschise.

Declarația RAG-37 de mai jos rămâne acoperire de regresie întreținută; rezultatele specifice candidatului aparțin dosarului livrării.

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

Separarea sursei native de validator aparține [contractului de calificare](../testing/ATF_ReleaseEvidence.md#proveniența-execuției-native-și-a-validatorului). Reutilizarea cere în continuare motor, scenariu, APK și dovezi originale neschimbate.

## Bugetul de execuție al componentelor de browser

[Runnerul de diagnostic](../../atf-ui-browser/tests/README.md#granițele-runnerului-de-diagnostic) deține bugetele de execuție și diagnosticele resurselor. Controlul RAG-39 rămâne în [baza test-change](../governance/ATF_TestChangesBaseline.md); investigațiile de timp finalizate nu sunt feedback deschis.

## Pilot LangGraph în umbră

Calea de producție rămâne un lansator PowerShell determinist, cu checkpoint-uri Maven/Gradle legate de sursă și un evaluator Node cu acces doar la citire.

[Recuperarea probelor statice](../../atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java) și [recuperarea invocărilor](../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java) verifică întreruperea, reluarea legată de sursă, populațiile exacte ale invocărilor și paritatea raport/JUnit pentru acest lansator. Aceste rezultate nu dovedesc un pilot LangGraph: acest checkout nu conține un coordonator executabil bazat pe grafuri sau o rulare măsurată a grafului.

[Calificarea release-ului](../testing/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph) definește contractele stabile de reluare și selecție pe platformă.

LangGraph oferă noduri explicite, stare partajată și limite de checkpoint, dar nu scurtează compilarea. Un nod eșuat poate fi reluat de la început, așadar pilotul trebuie să demonstreze idempotența efectelor secundare și să lege fiecare reluare de sursă, comandă și receipt-urile inițiale. Vezi [îndrumarul oficial LangGraph pentru fluxuri](https://docs.langchain.com/oss/javascript/langgraph/thinking-in-langgraph).

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | În acest checkout nu există un pilot executabil de coordonare prin graf sau o comparație măsurată. Componentele existente pentru reluare legată de sursă, populația invocărilor și paritatea raport/JUnit acoperă doar lansatorul determinist. | Construiți un pilot shadow izolat care apelează numai comenzile existente. Injectați întreruperi în fiecare etapă și cereți paritate exactă pentru selecție, identitățile rapoartelor/JUnit și verdict, fără efecte secundare duplicate și fără autoritate de semnare, publicare sau ciclu de viață. Măsurați pornirea, costul unei rulări normale și recuperarea pe aceleași cazuri; adoptați numai dacă timpul median de recuperare scade cu cel puțin 20%, iar costul unei rulări neîntrerupte crește cu cel mult 5%. Niciun model nu poate stabili sau slăbi verdictul unui release. |

<a id="testchanges-admission-before-collection-preparation"></a>

## Admiterea testChanges înainte de pregătirea colecției

[Admiterea timpurie a probelor](../governance/ATF_TestChanges.md#admiterea-timpurie-a-controlului-sursei) și [metadatele timpurii ale livrării](../testing/ATF_QualificationExecution.md#early-release-metadata) dețin verificările legate de sursă înainte de pregătire sau Maven. Reutilizarea nu ocolește acele verificări.

<a id="framework-selection-boundaries"></a>

## Limitele selecției ATF

[Responsabilii independenți](../testing/ATF_CollectionExecution.md#responsabili-independenți-pentru-componentele-atf) dețin populațiile suitelor și identitățile dovezilor. [Selecția dependențelor](../testing/ATF_CollectionExecution.md#selecția-după-dependențe-executabile) deține invalidarea, iar [fixture-urile lansatoarelor](../testing/ATF_CollectionExecution.md#launcher-fixtures) dețin izolarea diagnosticului și costul; aceste contracte nu stabilesc o accelerare nemăsurată a livrării.

## Admiterea schemei de raportare

[Admiterea schemei de raportare](../testing/ATF_ReleaseQualification.md#admiterea-schemei-de-raportare) deține combinațiile acceptate de schemă/raport și păstrarea manifestelor istorice. Registrul nu repetă această politică implementată.

## Control activ: RAG-37 release-tools

Controlul de revizie acoperă granița modulului, mutarea metadatelor publice de semnare, clasificarea căilor protejate, proprietatea spațiului temporar extern și intrările executabile de calificare. Octeții keystore-ului local sunt excluși și protejați separat de filtrarea sursei și verificarea continuității certificatului.

<details>
<summary>Controlul RAG-37 întreținut — declarație tehnică</summary>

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
<summary>Control de regresie legat de sursă — declarație tehnică</summary>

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
