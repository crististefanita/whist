# Registrul controalelor verificate ale testelor

Schimbările testelor pentru Whist, Android, Web, iOS, joc și calificarea release-urilor rămân la ownerul acestui proiect. [Proiectul care publică bibliotecile comune](../../lib/README.md#shared-library-source) întreține registrul lor de teste în propriul depozit.

## Pe scurt

Registrul consemnează motivul revizuirii unei schimbări de test protejate, baza Git și căile vizate, precum și selectorii de componentă care demonstrează contractul. Declarațiile originale își păstrează bazele de revizie și datele de expirare. Aplicarea la diff-ul curent cere o [verificare separată a eligibilității și proba originală](ATF_TestChanges.md#dovada-controlului-verificat).

<a id="test-change-proof-flow"></a>

## De la diff-ul revizuit la dovezile de release

| Etapă | Ce se verifică | Contractul responsabil |
|---|---|---|
| Revizuirea diff-ului | Identifică baza Git și căile protejate exacte. Fiecare cale afectată cere un control `VERIFIED` eligibil și neexpirat. | [Diff și eligibilitate](ATF_TestChanges.md#verificarea-diff-ului-git) |
| Admiterea generării probei | Rezolvă selectorii literali pozitivi și negativi înainte de copierea surselor sau pornirea Maven. Reverifică sursa după pregătirea copiei. | [Admiterea timpurie](ATF_TestChanges.md#admiterea-timpurie-a-controlului-sursei) |
| Verificarea probei originale | Confruntă ID-ul controlului, baza, commitul, hash-ul diff-ului brut și identitățile invocărilor. Păstrează raportul Extent alături de recipisa legată prin hash. | [Generarea și verificarea](ATF_TestChanges.md#generarea-și-folosirea-probei) |
| Calificarea release-ului | Folosește sursele admise, dovezile de componentă acceptate și verificările selectate pentru platformă. RAG evaluează dosarul candidat și furnizează verdictul pentru revizia umană. | [Verdictul RAG](../testing/ATF_ReleaseQualification.md#verdictul-rag-read-only) |
| Observarea rutelor componentelor | Compară rutele de reutilizare înregistrate în `component-reuse.json` și `source-component-run.json`. Diagnosticul este independent de proba schimbării testelor și de verdictul release-ului. | [Pilotul LangGraph](../testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph) |

```mermaid
flowchart LR
    DIFF["Bază Git și diff protejat"] -->|selectează| REGISTER["Control revizuit"]
    REGISTER -->|verifică selectorii| PREFLIGHT["Admitere timpurie a sursei"]
    PREFLIGHT -->|admite generarea| PROOF["JUnit și Extent original"]
    PROOF -->|leagă| COMPONENTS["Calificarea componentelor"]
    COMPONENTS -->|produce| RECEIPTS["Recipise de componentă"]
    RECEIPTS -->|alimentează dosarul| RAG["RAG de release"]
    RECEIPTS -.->|furnizează rutele| SHADOW["LangGraph opțional"]
```

<details>
<summary><strong>Legendă — declarație, probă și observație</strong></summary>

- Registrul identifică un control și perimetrul revizuirii sale.
- Rezultatele JUnit și raportul Extent original demonstrează selectorii declarați pentru diff-ul revizuit.
- Lansatoarele admit dovezile, iar RAG evaluează dosarul de release. Revizia umană decide promovarea.
- Pilotul LangGraph compară rutele înregistrate ale componentelor. Verifică `source-provenance.json` la salvarea comparației și înainte de reluarea ei într-un proces nou. Intrările lui sunt separate de probele schimbării testelor și de verdictul RAG.

</details>

## Controale verificate

<details>
<summary><strong>Limitele fluxurilor ADB și integritatea capturilor PNG</strong></summary>

```yaml
testChanges:
  - id: ANDROID-ADAPTER-OUTPUT-EN
    status: VERIFIED
    base: 802079e3ec2179eb06e07622bb1b9a36ec7cb768
    expires: 2027-01-19
    reason: Verifică limitele exacte ale fluxurilor text și binare, păstrează erorile de transport și admite numai capturi PNG complete.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am "-Dtest=CommandProcessComponentTest#separatesBinaryOutputAndKeepsNonzeroExit+mergedTextAcceptsItsExactBoundaryAndRefusesAnExtraByte+binaryOutputHasItsOwnBoundaryAndDiagnosticTextRetainsItsCap+blockedDrainCannotTurnProcessExitIntoAnUnboundedJoin+readFailureIsNotSilentlyReportedAsSuccessAndCleanupCannotMaskIt,AndroidUiDriverCaptureTimingTest#smallCompletePngIsPublishedUnchanged+largePngWithoutItsEndChunkIsRejectedBeforePublication" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.process.CommandProcessComponentTest#separatesBinaryOutputAndKeepsNonzeroExit
        - atf.android.e2e.driver.AndroidUiDriverCaptureTimingTest#smallCompletePngIsPublishedUnchanged
      negative:
        - atf.android.process.CommandProcessComponentTest#mergedTextAcceptsItsExactBoundaryAndRefusesAnExtraByte
        - atf.android.process.CommandProcessComponentTest#binaryOutputHasItsOwnBoundaryAndDiagnosticTextRetainsItsCap
        - atf.android.process.CommandProcessComponentTest#blockedDrainCannotTurnProcessExitIntoAnUnboundedJoin
        - atf.android.process.CommandProcessComponentTest#readFailureIsNotSilentlyReportedAsSuccessAndCleanupCannotMaskIt
        - atf.android.e2e.driver.AndroidUiDriverCaptureTimingTest#largePngWithoutItsEndChunkIsRejectedBeforePublication
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverCaptureTimingTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/UiDeviceCapture.java
      - atf-test-android/src/test/java/atf/android/process/CommandProcessComponentTest.java
      - atf-test-android/src/test/java/atf/android/process/ProcessFixture.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: ANDROID-ADAPTER-OUTPUT-RO
    status: VERIFIED
    base: 6faa09ecf61df8f66ef89089f11dc8c8f95894bd
    expires: 2027-01-19
    reason: Verifică limitele exacte ale fluxurilor text și binare, păstrează erorile de transport și admite numai capturi PNG complete.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am "-Dtest=CommandProcessComponentTest#separatesBinaryOutputAndKeepsNonzeroExit+mergedTextAcceptsItsExactBoundaryAndRefusesAnExtraByte+binaryOutputHasItsOwnBoundaryAndDiagnosticTextRetainsItsCap+blockedDrainCannotTurnProcessExitIntoAnUnboundedJoin+readFailureIsNotSilentlyReportedAsSuccessAndCleanupCannotMaskIt,AndroidUiDriverCaptureTimingTest#smallCompletePngIsPublishedUnchanged+largePngWithoutItsEndChunkIsRejectedBeforePublication" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.process.CommandProcessComponentTest#separatesBinaryOutputAndKeepsNonzeroExit
        - atf.android.e2e.driver.AndroidUiDriverCaptureTimingTest#smallCompletePngIsPublishedUnchanged
      negative:
        - atf.android.process.CommandProcessComponentTest#mergedTextAcceptsItsExactBoundaryAndRefusesAnExtraByte
        - atf.android.process.CommandProcessComponentTest#binaryOutputHasItsOwnBoundaryAndDiagnosticTextRetainsItsCap
        - atf.android.process.CommandProcessComponentTest#blockedDrainCannotTurnProcessExitIntoAnUnboundedJoin
        - atf.android.process.CommandProcessComponentTest#readFailureIsNotSilentlyReportedAsSuccessAndCleanupCannotMaskIt
        - atf.android.e2e.driver.AndroidUiDriverCaptureTimingTest#largePngWithoutItsEndChunkIsRejectedBeforePublication
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverCaptureTimingTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/UiDeviceCapture.java
      - atf-test-android/src/test/java/atf/android/process/CommandProcessComponentTest.java
      - atf-test-android/src/test/java/atf/android/process/ProcessFixture.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Captura OBSERVE și refuzul originalului lipsă</strong></summary>

```yaml
testChanges:
  - id: WHIST-REPORT-OBSERVE-EN
    status: VERIFIED
    base: 86a177e8f9fd934d0788902f4e6bb8f1de1e00b4
    expires: 2027-01-15
    reason: Califică publicarea capturii, observația și comparația pe adaptorul real. Refuză înlocuirea capturii declarate cu octeți identici ai altui proprietar.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot,AndroidUiFlowReportPublisherTest#refusesRemovedDeclaredCaptureEvenWhenIdenticalBytesSurviveElsewhere" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot
      negative:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesRemovedDeclaredCaptureEvenWhenIdenticalBytesSurviveElsewhere
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
  - id: WHIST-REPORT-OBSERVE-RO
    status: VERIFIED
    base: 49746aad615d4adeab96b5c92cec8ee9a7a16a4c
    expires: 2027-01-15
    reason: Califică publicarea capturii, observația și comparația pe adaptorul real. Refuză înlocuirea capturii declarate cu octeți identici ai altui proprietar.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot,AndroidUiFlowReportPublisherTest#refusesRemovedDeclaredCaptureEvenWhenIdenticalBytesSurviveElsewhere" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot
      negative:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesRemovedDeclaredCaptureEvenWhenIdenticalBytesSurviveElsewhere
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
```

</details>

<details>
<summary><strong>Alocările consumatorului și inventarul omisiunilor</strong></summary>

```yaml
testChanges:
  - id: WHIST-REPORT-ALLOCATIONS-EN
    status: VERIFIED
    base: 86a177e8f9fd934d0788902f4e6bb8f1de1e00b4
    expires: 2027-01-15
    reason: Măsoară alocările în profilurile ortogonale cu biblioteca reală. Verifică păstrarea valorilor obligatorii și refuză ștergerea inventarului omisiunilor din HTML.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap,ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts,EvidenceSelectionContractTest#sampledHtmlKeepsTheOriginalFailureAndRejectsErasedOmissionInventory" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap
      negative:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts
        - atf.tests.learning.EvidenceSelectionContractTest#sampledHtmlKeepsTheOriginalFailureAndRejectsErasedOmissionInventory
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
  - id: WHIST-REPORT-ALLOCATIONS-RO
    status: VERIFIED
    base: 49746aad615d4adeab96b5c92cec8ee9a7a16a4c
    expires: 2027-01-15
    reason: Măsoară alocările în profilurile ortogonale cu biblioteca reală. Verifică păstrarea valorilor obligatorii și refuză ștergerea inventarului omisiunilor din HTML.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap,ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts,EvidenceSelectionContractTest#sampledHtmlKeepsTheOriginalFailureAndRejectsErasedOmissionInventory" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap
      negative:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts
        - atf.tests.learning.EvidenceSelectionContractTest#sampledHtmlKeepsTheOriginalFailureAndRejectsErasedOmissionInventory
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
```

</details>

<a id="rag-reader-baseline-proof"></a>

<details>
<summary><strong>RAG — admiterea topologiei cititorilor și a sigiliilor</strong></summary>

```yaml
testChanges:
  - id: RAG-READER-BASELINE
    status: VERIFIED
    base: c0db442ea2829dd738d00a0c3c981bf533a382a3
    expires: 2027-01-03
    reason: Recalifică topologia curentă a dependențelor și corpurile cititorilor. Demonstrează reutilizarea selectivă pentru admiterea comună și revenirea la selecția conservatoare între revizii ale topologiei. Leagă intrările testelor de dependențe de recipisa copiei de execuție și respinge modificarea manifestului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers,AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports,AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/atf-dependency-fixture.mjs
```

</details>

<a id="rag-21-hard-stop-proof"></a>

<details>
<summary><strong>RAG-21 — recuperarea verdictului de release după oprire forțată</strong></summary>

```yaml
testChanges:
  - id: RAG-21-HARD-STOP
    status: VERIFIED
    base: f039a1aedea9315b6e1c620f23ef83ffddd11ac2
    expires: 2027-01-03
    reason: Califică recuperarea automată a spațiului de lucru Windows după opriri forțate, fără reluarea etapelor admise. Respinge comenzile suprapuse cât timp procesul original deține blocarea sistemului de operare.
    proof: 'mvn -o -pl release-tools -am "-Dtest=LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination,LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.release.tools.LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination
      negative:
        - atf.release.tools.LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseHardStopComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-job.cs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-supervision.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-supervisor.ps1
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
```

</details>

<a id="rag-21-verdict-recovery-proof"></a>

<details>
<summary><strong>RAG-21 — recuperarea verdictului de release</strong></summary>

```yaml
testChanges:
  - id: RAG-21-VERDICT-RECOVERY
    status: VERIFIED
    base: aa4f9560bc4cd8cad89623eb24a58cce0e0c5cea
    expires: 2027-01-03
    reason: Califică pilotul de verdict cu acces doar la citire la ambele limite ale comenzilor admise. Respinge recipisele străine sau alterate înainte de următoarea comandă.
    proof: 'mvn -o -pl release-tools -am "-Dtest=LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses,LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.release.tools.LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses
      negative:
        - atf.release.tools.LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
```

</details>

<a id="rag-21-attempt-proof"></a>

<details>
<summary><strong>RAG-21 — legarea încercării componentelor și checkpointul LangGraph</strong></summary>

```yaml
testChanges:
  - id: RAG-21-SHADOW-CHECKPOINT
    status: VERIFIED
    base: ec9e128e6327ae1758bb8cb38f1651d70dbe0914
    expires: 2027-01-03
    reason: Leagă planul de reutilizare de încercarea sursă și păstrează octeții originali ai planului la import. Admite planul și checkpointul exact și respinge dovezile alterate sau străine înainte de reutilizare.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#boundReusePublishesTheAttemptAndPreservesOriginalPlanBytes,ReleaseRagProvenanceComponentTest#modernComponentReusePlanMustMatchAttemptBeforeOriginEvidenceIsAccepted,LangGraphShadowCheckpointComponentTest#checkpointPublicationPreservesBoundBytes,ComponentEvidenceScopeComponentTest#boundReuseRejectsChangedAndForeignPlansBeforeCopying,LangGraphShadowCheckpointComponentTest#checkpointAdmissionRejectsForeignAndAlteredPayloads" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#boundReusePublishesTheAttemptAndPreservesOriginalPlanBytes
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#modernComponentReusePlanMustMatchAttemptBeforeOriginEvidenceIsAccepted
        - atf.release.tools.LangGraphShadowCheckpointComponentTest#checkpointPublicationPreservesBoundBytes
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#boundReuseRejectsChangedAndForeignPlansBeforeCopying
        - atf.release.tools.LangGraphShadowCheckpointComponentTest#checkpointAdmissionRejectsForeignAndAlteredPayloads
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-reuse-binding.mjs
      - atf-tests/tools/component-reuse-binding.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/src/test/java/atf/release/tools/LangGraphShadowCheckpointComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/checkpoint.mjs
      - release-tools/src/test/resources/langgraph-shadow/package-lock.json
      - release-tools/src/test/resources/langgraph-shadow/package.json
      - release-tools/src/test/resources/langgraph-shadow/shadow.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>RAG-36 și LAB-02: identitatea exactă a controlului și recuperarea compozitorului</strong></summary>

```yaml
testChanges:
  - id: RAG-36-LAB-02-IDENTITY-COMPOSER
    status: VERIFIED
    base: 2b906f7a8b79693ccf3dc9325f074573f7cf1a7e
    expires: 2026-12-29
    reason: Leagă fiecare recipisă a lotului de identitatea completă a controlului revizuit și califică recuperarea compozitorului real de perechi după o oprire brutală, fără schimbarea jocurilor sursă imuabile sau a dovezilor invocărilor.
    proof: "mvn -o -pl atf-tests -am \"-Dtest=TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot,TestChangeBatchComponentTest#changedControlIdentityPreventsPublicationEvenWhenTheIdsStayTheSame,TestChangeBatchComponentTest#invalidProofReceiptOrReportIdentityPreventsBatchPublication,TestChangeProofComponentTest#requiredProofsIncludeEveryVerifiedControlOfTheCommittedDiff,CorpusPublicationComponentTest#composerHardStopPreservesPairsAndRecoversByExactClaimIdentity,CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals\" \"-Dsurefire.failIfNoSpecifiedTests=false\" test"
    checks:
      positive:
        - atf.tests.execution.components.TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#requiredProofsIncludeEveryVerifiedControlOfTheCommittedDiff
        - atf.tests.learning.publication.CorpusPublicationComponentTest#composerHardStopPreservesPairsAndRecoversByExactClaimIdentity
      negative:
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedControlIdentityPreventsPublicationEvenWhenTheIdsStayTheSame
        - atf.tests.execution.components.TestChangeBatchComponentTest#invalidProofReceiptOrReportIdentityPreventsBatchPublication
        - atf.tests.learning.publication.CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeBatchComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeProofComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - scripts/AtfTestChangeBatch.ps1
      - scripts/run-component-suites.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/documentation-editions.json
      - whist-lab-app/ai-lab/tools/testing/corpus-publication.test.mjs
      - whist-lab-app/ai-lab/tools/qualification/learning-batches-hard-stop-child.mjs
```

</details>

<details>
<summary><strong>Preflight-ul lansatoarelor și măsurarea generării probelor</strong></summary>

```yaml
testChanges:
  - id: RAG-32-35-LAUNCHER-PROOF
    status: VERIFIED
    base: 66510dfebb066e4cb2e7652cae1989b59cc0962d
    expires: 2026-12-26
    reason: Calificați preflight-ul comun Java, Maven, Gradle și Node și curățarea ADB cu timp limitat; reduceți scanările Git protejate repetate, păstrând identitatea octeților și cauzele refuzurilor.
    proof: "mvn -o -pl atf-tests -am -Dtest=LauncherCapabilitiesComponentTest,BrowserToolchainComponentTest,AndroidReleasePreflightComponentTest,TestChangeProofComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#requiredToolsResolveBeforeVersionProbesAndBeforeLauncherPreparation
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#commandScriptLaunchUsesArgumentBoundariesAndRetainsExitCodes
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#javaAndMavenVersionsPrecedeBrowserPreparation
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#controlledProcessSeparatesReadinessTimeoutAndOriginalFailure
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#admissionRechecksChangedSourcesAndSeparatesProofGeneration
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#generatedIgnoredOutputsDoNotInvalidateProofButIgnoredProtectedSourcesDo
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#markdownFixturesAndSelectionContractsRemainProtected
      negative:
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#missingMalformedAndUnpinnedToolsAreRejectedBeforeExpensiveWork
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#missingOldAliasAndInterruptedToolsCannotPassOrMaskOriginalCauses
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#theNativeLauncherBlocksBeforeStagingOrMaven
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofFromAnotherCommitCannotBeReused
    paths:
      - atf-test-android/tools/AndroidDeviceSetup.psm1
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeAdmissionCli.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/browser/toolchain/BrowserToolchainComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeProofComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/LauncherCapabilitiesComponentTest.java
      - atf-tests/src/test/resources/toolchain/browser-toolchain-contract.ps1
      - atf-tests/src/test/resources/toolchain/launcher-capabilities-contract.ps1
      - config/atf-component-collections.json
      - config/atf-component-reader-seals.json
      - scripts/AtfBrowserToolchain.ps1
      - scripts/AtfLauncherCapabilities.ps1
      - scripts/AtfStandaloneJava.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
      - scripts/run-whist-collection.ps1
      - docs/governance/ATF_TestChangesBaseline.md
```

</details>

<details>
<summary><strong>RPT-03 și WEB-16: profiluri de raport independente și continuitatea mâinilor succesive</strong></summary>

```yaml
testChanges:
  - id: RPT-03-ORTHOGONAL-PROFILES
    status: VERIFIED
    base: 1fcfc43c0fc3fb7098a3877ad479171f8629586d
    expires: 2026-12-28
    reason: Variază independent volumul comparațiilor raportului consumatorului, dimensiunea corpurilor și densitatea eșecurilor sub același heap și aceeași limită de artefact, păstrând fiecare eșec și valoare completă.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap
      negative:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/report-heap-profile.json
  - id: WEB-16-SUCCESSIVE-DEALS
    status: VERIFIED
    base: 1fcfc43c0fc3fb7098a3877ad479171f8629586d
    expires: 2026-12-28
    reason: Verifică ancore stabile pentru tablă și cărți în mâini consecutive de 8, 5 și 1 carte pentru trei până la șase locuri și respinge deplasarea de un pixel sau trasările de eliminare malformate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.WebTableContinuityComponentTest#successiveDealContinuityOraclePassesInTheWebComponentOwner
      negative:
        - atf.tests.reporting.browser.WebTableContinuityComponentTest#aiDriftAndMalformedTracesAreRejectedByTheSameContinuityOracle
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
      - atf-ui-browser/tests/table-continuity.test.mjs
```

</details>

<details>
<summary><strong>Navigarea rapoartelor release fără rescrierea dovezilor istorice</strong></summary>

```yaml
testChanges:
  - id: RELEASE-REPORT-NAVIGATION
    status: VERIFIED
    base: a44b8616bcdaf44a893a08bc36440b5566436a35
    expires: 2026-12-28
    reason: Verifică navigarea de la ediție la audit și legătura către strategia comună, fără a cere modificarea octeților rapoartelor istorice sigilate în manifest.
    proof: 'mvn -B -ntp -pl atf-tests -am "-Dtest=ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes,ReleaseArtifactLayoutGovernanceTest#onlyTheExplicitTypedWebFolderIsAcceptedBesideAndroidVersions" "-Datf.governance.testChanges.baseRef=a44b8616bcdaf44a893a08bc36440b5566436a35" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#onlyTheExplicitTypedWebFolderIsAcceptedBesideAndroidVersions
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - config/atf-component-reader-seals.json
      - release/README.md
      - release/index.json
      - release/0.25.0/README.md
      - release/0.25.0/reports/README.md
      - release/0.24.2/README.md
      - release/0.24.2/reports/README.md
```

</details>

<a id="rag-36-and-lab-02-receipt-admission-and-curator-recovery"></a>

<details>
<summary><strong>RAG-36 and LAB-02 receipt admission and curator recovery</strong></summary>

```yaml
testChanges:
  - id: RAG-36-LAB-01-RECOVERY
    status: VERIFIED
    base: 5a188a7b82b4d356404624c1eaa5d3aca4788f0c
    expires: 2026-12-26
    reason: Leagă admiterea recipisei per control și recuperarea lotului complet de diff-ul exact al sursei; înregistrează ordinea încercărilor și identitățile recipiselor în Extent; oprește curatorul de corpus în timpul copierii etapizate și verifică recuperarea explicită cu identitatea controlată. Califică metadatele release-ului cu înregistrarea publicării și notele legate de commit.
    proof: "mvn -o -pl atf-tests -am '-Dtest=TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot,TestChangeBatchComponentTest#failedControlDoesNotStopTheRemainingControlsOrPublishTheirProofs,TestChangeBatchComponentTest#isolatedDriverCorrectionRerunsTheBundleAndSharedInputDriftRejectsPromotion,TestChangeBatchComponentTest#changedSourcePreventsPublicationOfPassingControls,TestChangeBatchComponentTest#changedReviewPreventsPublicationOfPassingControls,TestChangeBatchComponentTest#invalidProofReceiptOrReportIdentityPreventsBatchPublication,CorpusPublicationComponentTest#hardStoppedPublisherExcludesLiveWritersAndRecoversOnlyTheOriginalClaim,CorpusPublicationComponentTest#curatorTraversesAndPublishesGeneratedArchiveWithMeasuredResources,CorpusPublicationComponentTest#curatorHardStopPreservesArchiveAndRecoversByExactClaimIdentity,CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals,ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes,ReleasePresentationGovernanceTest#everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset,ReleaseIntegrityGovernanceTest#registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation,TestChangeGovernanceTest#protectedChangesRequireOneCurrentControlOnTheReviewedGitBase' '-Datf.governance.testChanges.baseRef=5a188a7b82b4d356404624c1eaa5d3aca4788f0c' '-Dsurefire.failIfNoSpecifiedTests=false' test"
    checks:
      positive:
        - atf.tests.execution.components.TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot
        - atf.tests.execution.components.TestChangeBatchComponentTest#failedControlDoesNotStopTheRemainingControlsOrPublishTheirProofs
        - atf.tests.execution.components.TestChangeBatchComponentTest#isolatedDriverCorrectionRerunsTheBundleAndSharedInputDriftRejectsPromotion
        - atf.tests.learning.publication.CorpusPublicationComponentTest#hardStoppedPublisherExcludesLiveWritersAndRecoversOnlyTheOriginalClaim
        - atf.tests.learning.publication.CorpusPublicationComponentTest#curatorTraversesAndPublishesGeneratedArchiveWithMeasuredResources
        - atf.tests.learning.publication.CorpusPublicationComponentTest#curatorHardStopPreservesArchiveAndRecoversByExactClaimIdentity
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset
        - atf.tests.governance.documentation.release.ReleaseIntegrityGovernanceTest#registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation
        - atf.tests.governance.source.changes.TestChangeGovernanceTest#protectedChangesRequireOneCurrentControlOnTheReviewedGitBase
      negative:
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedSourcePreventsPublicationOfPassingControls
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedReviewPreventsPublicationOfPassingControls
        - atf.tests.execution.components.TestChangeBatchComponentTest#invalidProofReceiptOrReportIdentityPreventsBatchPublication
        - atf.tests.learning.publication.CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeBatchComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - scripts/AtfTestChangeBatch.ps1
      - whist-lab-app/ai-lab/tools/qualification/atomic-directory-hard-stop-child.mjs
      - whist-lab-app/ai-lab/tools/qualification/active-corpus-hard-stop-child.mjs
      - whist-lab-app/ai-lab/tools/testing/corpus-publication.test.mjs
      - release/0.26.0/github-release.json
      - release/0.26.0/release-presentation.json
      - release/0.26.0/reports/README.md
      - config/documentation-editions.json
      - docs/feedback/README.md
      - docs/governance/ATF_TestChangesBaseline.md
      - release/0.26.0/release-validation.json
```

</details>

<details>
<summary><strong>Semantica etapelor din recipisa raportului cu limită de resurse</strong></summary>

```yaml
testChanges:
  - id: RPT-03-REPORT-RECEIPT
    status: VERIFIED
    base: 1111491938af2939fe691bc7d31a083176d5aaac
    expires: 2026-12-26
    reason: Leagă profilul limitat al consumatorului de identitățile exacte și duratele etapelor de publicare; păstrează semantica limitelor cumulative și nu pretinde vârfuri izolate pentru randare sau navigare.
    proof: "mvn -o -pl atf-tests -am -Dtest=ReportHeapComponentTest,PublicationFailureProcessComponentTest,AtfSourceQualityGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#boundedSmallMediumAndLargeReportsKeepEveryComparisonUnderTheDeclaredHeap
        - atf.tests.reporting.acceptance.heap.PublicationFailureProcessComponentTest#freshProcessCanPublishAndSealTheCandidate
      negative:
        - atf.tests.reporting.acceptance.heap.PublicationFailureProcessComponentTest#realHeapExhaustionAndAbruptTerminationCannotPromotePartialReports
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
```

</details>


<details>
<summary><strong>Calificarea selectorilor înainte de staging și măsurarea compilatorului</strong></summary>

```yaml
testChanges:
  - id: RAG-33-34-SELECTION-REUSE
    status: VERIFIED
    base: 49ed70f6cfe24e920f4bcf309a161be62b670b10
    expires: 2026-12-25
    reason: Validați selectorii înainte de staging, omiteți octeții payload-ului release fără proprietar păstrând inventarele complete și măsurați sigilarea rece a rezultatelor față de admiterea caldă a recipisei fără slăbirea verificărilor complete ale octeților.
    proof: "mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,SnapshotIoComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#selectorsAreValidatedBeforePreparationAndOnlyReleaseOwnersStageReleaseBytes
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#modernCompilerPointersAndLegacyInputsPreserveSealsAndExplicitRefusals
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#unselectedReleasePayloadStaysOutsideStageWhileItsFullInventoryRemainsBound
      negative:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#markdownFixturesAndSelectionContractsRemainProtected
    paths:
      - scripts/AtfComponentSelection.ps1
      - scripts/AtfComponentWorkspace.ps1
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/run-component-suites.ps1
      - atf-tests/tools/component-selection.test.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/io/SnapshotIoComponentTest.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Cititor comun legat de sursă și sigilii integrale neschimbate</strong></summary>

```yaml
testChanges:
  - id: RAG-SEALED-HASH-READER
    status: VERIFIED
    base: 6a48a82930c01a331149f8bb90306595ef9d7dc2
    expires: 2026-12-25
    reason: Reuse the already initialized source-bound native digest without caching file hashes or compiling for hash-only callers. Preserve complete independent byte oracles, original fallback, missing/corrupt output refusal and direct-path guards.
    proof: "mvn -o -pl atf-tests -am -Dtest=DigestReadComponentTest,QualificationCostComponentTest,SnapshotIoComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metrics.DigestReadComponentTest#preparedReaderKeepsIndependentFullByteDigestsAndColdFallback
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#measuredSealAndReceiptPreserveIndependentByteIdentity
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#byteInventoriesAndNamedSnapshotPhasesRemainEquivalent
      negative:
        - atf.tests.governance.documentation.release.rag.scope.metrics.DigestReadComponentTest#foreignReadersAndFreshCorruptionCannotBorrowAValidSeal
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#costsCannotAuthorizeMissingOrCorruptedCompilerOutput
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#sameMetadataDriftCorruptionAndIndirectPathsCannotQualify
    paths:
      - scripts/AtfFileDigest.ps1
      - scripts/AtfComponentMaven.ps1
      - atf-tests/tools/seal-reader.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/DigestReadComponentTest.java
  - id: RAG-DOMAIN-CATALOG-HASH-READER
    status: VERIFIED
    base: 6a48a82930c01a331149f8bb90306595ef9d7dc2
    expires: 2026-12-25
    reason: Reuse the already initialized source-bound native digest without caching file hashes or compiling for hash-only callers. Preserve complete independent byte oracles, original fallback, missing/corrupt output refusal and direct-path guards.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>


<details>
<summary><strong>Eșecuri originale ale calificării și sigilarea măsurată a compilării</strong></summary>

```yaml
testChanges:
  - id: RAG-QUALIFICATION-COST-DIAGNOSTICS
    status: VERIFIED
    base: 3e35994db80a8224d63928b1b83f5489ecd4d5e6
    expires: 2026-12-25
    reason: Preserve primary command failures when timing publication fails. Measure disjoint compiler traversal, hashing, identity and receipt publication without changing byte seals, admission authority or source-bound recovery.
    proof: "mvn -o -pl atf-tests -am -Dtest=QualificationCostComponentTest,SnapshotIoComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#timingRetainsActionResultsAndExistingJournalOwnership
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#measuredSealAndReceiptPreserveIndependentByteIdentity
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#byteInventoriesAndNamedSnapshotPhasesRemainEquivalent
      negative:
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#nestedJournalFailureCannotReplaceTheOriginalCancellation
        - atf.tests.governance.documentation.release.rag.scope.metrics.QualificationCostComponentTest#costsCannotAuthorizeMissingOrCorruptedCompilerOutput
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#sameMetadataDriftCorruptionAndIndirectPathsCannotQualify
    paths:
      - scripts/AtfQualificationTiming.ps1
      - scripts/AtfComponentMaven.ps1
      - scripts/AtfComponentResume.ps1
      - scripts/run-component-suites.ps1
      - atf-tests/tools/qualification-costs.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/QualificationCostComponentTest.java
  - id: RAG-DOMAIN-CATALOG-QUALIFICATION-COST
    status: VERIFIED
    base: 3e35994db80a8224d63928b1b83f5489ecd4d5e6
    expires: 2026-12-25
    reason: Preserve primary command failures when timing publication fails. Measure disjoint compiler traversal, hashing, identity and receipt publication without changing byte seals, admission authority or source-bound recovery.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>


<details>
<summary><strong>Execuția independentă a comenzilor Android și admiterea preliminară a metadatelor</strong></summary>

```yaml
testChanges:
  - id: ANDROID-ACTION-DISPATCH
    status: VERIFIED
    base: af2b14b9a5d4861214e192fa7b6d9c780e5e7066
    expires: 2026-12-25
    reason: Separă comenzile rezolvate de selecția ierarhiei și de fazele apelantului. Păstrează ordinea, duratele, reîncercările și anularea, menținând cauza originală dacă raportarea eșuează la rândul său.
    proof: "mvn -o -pl atf-test-android -am -Dtest=AndroidUiActionsComponentTest,AndroidUiDriverActionTraceTest,AndroidUiDriverComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.e2e.driver.actions.AndroidUiActionsComponentTest#facadePreservesCommandOrderSequenceAndDispatchOnlyDurations
        - atf.android.e2e.driver.actions.AndroidUiActionsComponentTest#callerOwnedSetupAndBodyKeepTheirActionsAtTheOriginalCheckpoint
        - atf.android.e2e.driver.AndroidUiDriverActionTraceTest#recordsTheResolvedAndroidTapAndMeasuredDispatchWithoutInventingTheResult
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#nextHandIsRevealedInsideTheScoreViewport
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#lateAchievementNoticeIsDismissedBeforeTheNextScroll
      negative:
        - atf.android.e2e.driver.actions.AndroidUiActionsComponentTest#commandTimeoutAndCancellationKeepOriginalCauseEvenWhenFailureReportingBreaks
        - atf.android.e2e.driver.actions.AndroidUiActionsComponentTest#aSuccessPublicationFailureCannotInventASecondFailedCommand
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/actions/AndroidUiActions.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/actions/AndroidUiActionsComponentTest.java
  - id: RELEASE-METADATA-ADMISSION
    status: VERIFIED
    base: af2b14b9a5d4861214e192fa7b6d9c780e5e7066
    expires: 2026-12-25
    reason: Separă comenzile rezolvate de selecția ierarhiei și de fazele apelantului. Păstrează ordinea, duratele, reîncercările și anularea, menținând cauza originală dacă raportarea eșuează la rândul său.
    proof: "mvn -o -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#validTestChangeProofPrecedesSourceCopyAndMavenInBothLaunchers
      negative:
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#metadataDefectsStopBothLaunchersBeforeCopyCacheOrMaven
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#invalidTestChangeProofStopsBothLaunchersBeforeCopyOrMaven
    paths:
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/run-component-suites.ps1
      - scripts/run-atf-governance.ps1
      - atf-tests/tools/release-metadata-preflight.mjs
      - atf-tests/tools/release-metadata-preflight.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metadata/ReleaseMetadataComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java
  - id: RAG-DOMAIN-CATALOG-ACTION-METADATA
    status: VERIFIED
    base: af2b14b9a5d4861214e192fa7b6d9c780e5e7066
    expires: 2026-12-25
    reason: Separă comenzile rezolvate de selecția ierarhiei și de fazele apelantului. Păstrează ordinea, duratele, reîncercările și anularea, menținând cauza originală dacă raportarea eșuează la rândul său.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Evaluarea limitată a schemei și pregătirea independentă a procesului ADB</strong></summary>

```yaml
testChanges:
  - id: SCHEMA-BUDGET-ADMISSION
    status: VERIFIED
    base: c7a286f22ec0c148631d933e7f4ff2512d76c0e7
    expires: 2026-12-25
    reason: Limitează arborii compleți ai schemei și instanței și lucrul repetitiv, păstrând politica publică, căile, ordinea și evaluările independente. Matricile pure ale limitelor rămân teste unitare.
    proof: "mvn -o -pl atf-tests -am -Dtest=SchemaBudgetComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.contracts.validation.SchemaBudgetComponentTest#boundedContractsRetainPathsOrderAndEvaluationIsolation
      negative:
        - atf.tests.contracts.validation.SchemaBudgetComponentTest#excessiveInputsAndRepeatedRulesFailClosedUnderBothPolicies
    paths:
      - atf-validation/src/main/java/atf/validation/contract/schema/JsonSchemaBudget.java
      - atf-validation/src/main/java/atf/validation/contract/schema/JsonSchemaCapabilities.java
      - atf-validation/src/main/java/atf/validation/contract/schema/JsonValueEquality.java
      - atf-validation/src/main/java/atf/validation/contract/JsonSchemaValidator.java
      - atf-validation/src/test/java/atf/validation/JsonSchemaContractTest.java
      - atf-tests/src/test/java/atf/tests/contracts/validation/SchemaBudgetComponentTest.java
  - id: ADB-PROCESS-READINESS
    status: VERIFIED
    base: c7a286f22ec0c148631d933e7f4ff2512d76c0e7
    expires: 2026-12-25
    reason: Limitează arborii compleți ai schemei și instanței și lucrul repetitiv, păstrând politica publică, căile, ordinea și evaluările independente. Matricile pure ale limitelor rămân teste unitare.
    proof: "mvn -o -pl atf-tests -am -Dtest=AndroidReleasePreflightComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#controlledProcessSeparatesReadinessTimeoutAndOriginalFailure
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#theSignedReleaseEntryRecordsTheEffectiveProfile
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#theNativeLauncherStartsMavenOnlyAfterAValidPreflight
      negative:
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#aTimedOutAdbProcessProducesABlockedReceipt
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#theNativeLauncherBlocksBeforeStagingOrMaven
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#aForeignLeaseBlocksBeforeCallingAdb
    paths:
      - atf-test-android/tools/AndroidDeviceSetup.psm1
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java
  - id: RAG-DOMAIN-CATALOG-SCHEMA-PROCESS
    status: VERIFIED
    base: c7a286f22ec0c148631d933e7f4ff2512d76c0e7
    expires: 2026-12-25
    reason: Limitează arborii compleți ai schemei și instanței și lucrul repetitiv, păstrând politica publică, căile, ordinea și evaluările independente. Matricile pure ale limitelor rămân teste unitare.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Proprietatea checkpoint-ului și jurnalul separat</strong></summary>

```yaml
testChanges:
  - id: RPT-CHECKPOINT-TRANSACTION
    status: VERIFIED
    base: 4caf2294d3a2bf3abce7aaa8a624546a8620cabb
    expires: 2026-12-24
    reason: Validați checkpoint-ul înaintea transferului acțiunilor, păstrați jurnalul anterior și cauza originală la refuz și reluare, fără dublă înregistrare. Separați codificarea pură de coordonare și păstrați formatul, intervalele, republicarea și HTML-ul autonom.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AndroidUiFlowCheckpointComponentTest,AndroidUiFlowTraceTest,AndroidUiFlowTimingComponentTest,CapturedAndroidFlowComponentTest,AndroidUiFlowReportPublisherTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#originalDispatchAndFailureSurviveReplayAndDetachedHtml
        - atf.android.e2e.support.AndroidUiFlowTraceTest#assertionsKeepCheckpointOrderContextAndVerdicts
        - atf.android.e2e.support.AndroidUiFlowTimingComponentTest#individualPublicationUsesCapturedPhaseIntervalsAndPreservesFullPngs
        - atf.android.e2e.support.replay.CapturedAndroidFlowComponentTest#immutableReplayRetainsOriginalOwnersValuesVerdictsActionsAndTiming
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#embedsCompleteSupportingTextSafelyFromTheFingerprintedBytes
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
      negative:
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#rejectedInputsPreservePendingActionsExistingPhasesAndOriginalManifest
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#failedJournalWriteRollsBackOnlyTheUncommittedCheckpointAndRetriesOnce
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#timingFailureAfterReplacementCannotRollBackCommittedEvidence
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesFalseDriverTitleWithIdenticalRowsComparisonsAndPng
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowJournal.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowJournalUnitTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowCheckpointComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Dovezi AI tranzacționale și oracole independente pe populații finite</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-AI-EVIDENCE
    status: VERIFIED
    base: bc55b04371c899e4bccc06ec5c8c6f251f28fad5
    expires: 2026-12-25
    reason: Admite atomic eșantioanele ponderate complete, păstrează sensurile frecvenței și utilității finite și refuză rândurile corupte folosind un oracol independent și un mutant netranzacțional.
    proof: "mvn -o -pl atf-tests -am -Dtest=AiSampleEvidenceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.ai.AiSampleEvidenceComponentTest#finiteWeightedFrequenciesAndPointsMatchIndependentOracles
      negative:
        - atf.tests.governance.source.ai.AiSampleEvidenceComponentTest#invalidSamplesPreserveEvidenceAndTheOriginalDefectIsDetected
    paths:
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/inference/BidSampleEvidence.java
      - atf-ui-browser/tests/bid-evidence.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/source/ai/AiSampleEvidenceComponentTest.java
```

</details>

<details>
<summary><strong>Navigarea realizărilor deținută de activitate și restaurarea stării comune</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-UI-ACHIEVEMENTS
    status: VERIFIED
    base: bc55b04371c899e4bccc06ec5c8c6f251f28fad5
    expires: 2026-12-25
    reason: Păstrează starea comună a derulării și obiectivului selectat prin ciclul activității Whist fără a rescrie progresul persistent sau a pretinde acceptanța recreării native.
    proof: "mvn -o -pl atf-tests -am -Dtest=AchievementOwnerComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.AchievementOwnerComponentTest#activityOwnedStatePreservesTheSharedSelectionAndScroll
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.AchievementOwnerComponentTest#hiddenAbsentAndObsoleteStateCannotReopenAnotherRoute
    paths:
      - whist-lab-app/app/src/main/java/ro/whistlab/app/MainActivity.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementScreenOwner.java
      - atf-ui-browser/tests/achievement-owner.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/AchievementOwnerComponentTest.java
```

</details>

<details>
<summary><strong>Clasificarea domeniului AI și selecția exactă a controalelor din Git</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-SELECTION-AI
    status: VERIFIED
    base: bc55b04371c899e4bccc06ec5c8c6f251f28fad5
    expires: 2026-12-25
    reason: Păstrează dovezile AI separate de domeniile nativ și raportare menținând reuniunea diferențelor mixte, refuzul căilor neacoperite și proprietarii fără ambiguitate.
    proof: "mvn -o -pl atf-tests -am -Dtest=TestChangeDomainComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#reviewedDomainsPreserveChecksAndKeepTheirPathsDisjoint
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#validatorAndEditorialDiffsExcludeUnaffectedUiAndReporting
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#mixedDiffsRestoreEachAffectedDomain
      negative:
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#uncoveredAndAmbiguousDomainChangesRemainBlocked
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/TestChangeDomainComponentTest.java
```

</details>

<details>
<summary><strong>Proprietari primari și granițe de sursă pentru componentele realizărilor și AI</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-CATALOG-AI-ACHIEVEMENTS
    status: VERIFIED
    base: bc55b04371c899e4bccc06ec5c8c6f251f28fad5
    expires: 2026-12-25
    reason: Înregistrează noii proprietari ai componentelor fără omisiuni sau suprapuneri și păstrează granițele pachetelor și sigiliile explicite ale cititorilor.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfAndroidComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Legarea consumatorului Whist montat și refuzul proprietarului</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-UI-BINDINGS
    status: VERIFIED
    base: a5cfb295dd7c52b3b6ffb5054c54cb959ba80bd4
    expires: 2026-12-25
    reason: Leagă conținutul Whist montat de API-ul nativ măsurat și refuză proprietarii lipsă, duplicați, tăiați sau invalidați fără a pretinde acceptanța glifelor native.
    proof: "mvn -o -pl atf-tests -am -Dtest=WhistBindingComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#mountedWhistViewsSupplyCurrentHeaderTrumpAndCardBindings
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#missingDuplicateClippedAndDisposedWhistBindingsAreRejected
    paths:
      - whist-lab-app/app/src/main/java/ro/whistlab/app/observation/WhistSurfaceObservation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/TrumpIndicatorView.java
      - atf-ui-browser/tests/whist-native-bindings.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java
```

</details>

<details>
<summary><strong>Eșecuri reale ale procesului de publicare și recuperare printr-o nouă încercare</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-REPORTING-PROCESS
    status: VERIFIED
    base: a5cfb295dd7c52b3b6ffb5054c54cb959ba80bd4
    expires: 2026-12-25
    reason: Califică granița eșecului real al procesului consumatorului limitat păstrând JUnit original, octeții canonici și identitatea persistentă a etapei; alocările bibliotecii rămân separate.
    proof: "mvn -o -pl atf-tests -am -Dtest=PublicationFailureProcessComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.PublicationFailureProcessComponentTest#freshProcessCanPublishAndSealTheCandidate
      negative:
        - atf.tests.reporting.acceptance.heap.PublicationFailureProcessComponentTest#realHeapExhaustionAndAbruptTerminationCannotPromotePartialReports
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProcessComponentTest.java
```

</details>

<details>
<summary><strong>Proprietarii componentelor adăugate pentru consumator și proces</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-CATALOG-BINDINGS
    status: VERIFIED
    base: a5cfb295dd7c52b3b6ffb5054c54cb959ba80bd4
    expires: 2026-12-25
    reason: Păstrează granițele pachetelor, proprietarii primari independenți și inventarele pozitive explicite la înregistrarea calificării focalizate a consumatorului și procesului.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest,TestChangeDomainComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfAndroidComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Sigilii independente și contextul sursei și catalogului calificat</strong></summary>

```yaml
testChanges:
  - id: RAG-READER-SEAL-OWNERS
    status: VERIFIED
    base: 99ca70c73f007730dadd4b76f7aab283ddc0fc2d
    expires: 2026-12-24
    reason: Separați topologia validată de corpurile cititorilor revizuiți; selectați consumatorii reali și observatorii inventarului, păstrând calificarea completă pentru topologie, sigilii lipsă și domenii necunoscute. Păstrați rapoartele originale și verificați contextul explicit sursă/catalog la reluare și refuzul unei proveniențe greșite.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest,QualifiedCatalogContextComponentTest,SuiteOwnershipGovernanceTest,TestChangeReviewComponentTest,ComponentEvidenceScopeComponentTest,ReleaseRagProvenanceComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.context.QualifiedCatalogContextComponentTest#sourceAndCatalogIdentitySurvivesRestartWithoutRelabelingHistoricalReports
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#documentationDriftReadmitsOnlyUnchangedOwnersAndPreservesRejectedEvidence
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
        - atf.tests.governance.documentation.release.rag.scope.context.QualifiedCatalogContextComponentTest#missingForeignContextAndLiveCatalogCorruptionCannotQualify
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#readerSealsAndCatalogContextCannotBypassSourceChangeReview
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#componentReportsFromAnotherSourceInventoryCannotQualifyTheApk
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/context/QualifiedCatalogContextComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfProvenanceComponentSuite.java
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/atf-dependency-references.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/atf-dependency-cli.mjs
      - atf-tests/tools/atf-dependency-fixture.mjs
      - atf-tests/tools/atf-reader-seals.test.mjs
      - atf-tests/tools/component-qualification-context.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/release-test-scope.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/AtfComponentResume.ps1
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>I/O pentru snapshot și compilator fără scurtături prin metadate</strong></summary>

```yaml
testChanges:
  - id: RAG-SNAPSHOT-NATIVE-IO
    status: VERIFIED
    base: 3b28996f3e818558d237eca5989f12df48502c0c
    expires: 2026-12-24
    reason: Păstrează manifestele exacte ale surselor/release-urilor și sigiliile compilării prin citiri native noi, copiere verificată limitată și faze de snapshot numite. Păstrează admiterea completă înaintea mutației și refuzurile pentru drift, corupere, material privat, destinații duplicate și linkuri. Guvernează separat responsabilitățile primare și reutilizarea compilatorului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SnapshotIoComponentTest,LauncherSourceInventoryComponentTest,SigningSourceIsolationComponentTest,ComponentEvidenceScopeComponentTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#byteInventoriesAndNamedSnapshotPhasesRemainEquivalent
        - atf.tests.governance.support.LauncherSourceInventoryComponentTest#outputBoundariesKeepLegalPackagesAndDetectSourceChanges
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#editorialChangesReuseVerifiedMavenCompilationAndKeepFreshExecutionInputs
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#documentationDriftReadmitsOnlyUnchangedOwnersAndPreservesRejectedEvidence
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.tests.governance.documentation.release.rag.scope.io.SnapshotIoComponentTest#sameMetadataDriftCorruptionAndIndirectPathsCannotQualify
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#aPublicPathCannotFollowALinkToPrivateMaterial
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#aForgedManifestCannotCopyPrivateMaterialOrPartiallyExportPublicFiles
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#contentDigestsCannotBypassSourceChangeReview
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - scripts/AtfFileDigest.ps1
      - scripts/Get-AtfSourceInputs.ps1
      - scripts/Copy-AtfSourceInputs.ps1
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/AtfComponentMaven.ps1
      - scripts/run-component-suites.ps1
      - scripts/run-atf-governance.ps1
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/io/SnapshotIoComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Responsabilitatea compilării Maven și execuție nouă</strong></summary>

```yaml
testChanges:
  - id: RAG-MAVEN-INPUT-OWNERSHIP
    status: VERIFIED
    base: 2ca72d50c35d15375b294cce8aa502dc18feb4fd
    expires: 2026-12-24
    reason: Leagă rețetele literale Maven și build-helper înainte să excludă Java de test exclusiv Gradle înregistrată din cheia compilării. Păstrează resursele, intrările necunoscute, snapshoturile complete ale execuției și sigiliile ieșirilor. Rulează controale noi pe snapshoturi Gradle modificate cu compilator reutilizat; respinge rețete și ieșiri nesuportate, străine, indirecte sau corupte.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#literalMavenRootsKeepSharedProvidersAndRejectUnknownOrUnboundRecipes
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#gradleOnlyChangesReuseCompilationWithoutReusingControlVerdicts
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#editorialChangesReuseVerifiedMavenCompilationAndKeepFreshExecutionInputs
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#tamperedCompilerCannotQualifyProofGeneration
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - scripts/AtfCompilerIdentity.ps1
      - scripts/AtfComponentMaven.ps1
      - scripts/run-component-suites.ps1
      - atf-tests/tools/component-compiler-inputs.mjs
      - atf-tests/tools/component-compiler-inputs.test.mjs
      - atf-tests/tools/component-compiler-scope.test.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Unitare de politici comune și admiterea gazdei statice</strong></summary>

```yaml
testChanges:
  - id: WHIST-SHIFT-LEFT-HOST
    status: VERIFIED
    base: 7ea1ac3d32b5abf313db445217f36fcadd8a1d61
    expires: 2026-12-24
    reason: Mută oracolele izolate de viewport și potrivire a textului din atu în unitare JUnit comune, păstrând matricile colaborării Whist. Impune granițele seturilor de surse și raportării. Admite modulele și fonturile livrate înainte de browser, respinge cererile HTTP invalide și păstrează un parcurs sanity limitat pe jocul compilat.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GradleAuditGovernanceTest,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#rawJunitUnitsAndAuditedComponentsRetainTheirDeclaredBoundaries
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#productTestsDoNotKeepRawJUnitAssertionsBesideTheAuditFacade
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#deliveredSiteModulesAndFontsAreAdmittedBeforeBrowserStartup
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
      negative:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#unitDeclarationsCannotHideAnAuditedComponentOrReportingDependency
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/tests/BrowserUi.java
      - atf-ui-browser/tests/Run-BrowserUi.ps1
      - atf-ui-browser/tests/ro/cardtable/testing/browser/StaticSiteHost.java
      - atf-ui-browser/tests/static-host.test.mjs
      - config/gradle-audit-collections.properties
      - config/atf-component-dependencies.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TrumpTileTextFitTest.java
```

</details>

<details>
<summary><strong>Readmiterea pe responsabil după deriva editorială concurentă</strong></summary>

```yaml
testChanges:
  - id: RAG-DOCUMENTATION-DRIFT-READMISSION
    status: VERIFIED
    base: f6bdc5cc432c167a72486b71b01d9b7d5e06c74b
    expires: 2026-12-21
    reason: Preserve rejected aggregates and original reports while readmitting passing owners from bound staged/live observations; rerun changed owners and reject missing, corrupt, non-editorial or failed evidence.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ReleaseRagProvenanceComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#documentationDriftReadmitsOnlyUnchangedOwnersAndPreservesRejectedEvidence
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#documentationDriftReadmissionKeepsTheRejectedAggregateAndOriginalReports
      negative:
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#documentationDriftRequiresBoundObservationsInTheReleasePayload
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#markdownFixturesAndSelectionContractsRemainProtected
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagComponentEvidenceFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/component-source-check.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/run-component-suites.ps1
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Admiterea canonică a modificărilor testelor înaintea pregătirii sursei și Maven</strong></summary>

```yaml
testChanges:
  - id: RAG-EARLY-TEST-CHANGE-ADMISSION
    status: VERIFIED
    base: 65bb00dbcd555a9d6e9284d3088014e77be06795
    expires: 2026-12-20
    reason: Rulează validatorii canonici Git și ai probelor înaintea copierii sursei ori Maven, reverifică după pregătire și separă generarea probelor de autorizarea normală, fără acceptarea dovezilor străine, incomplete sau modificate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeProofComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#admissionUsesTheSameProofVerdictAndDiagnosticsAsFinalGovernance
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#validTestChangeProofPrecedesSourceCopyAndMavenInBothLaunchers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
      negative:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#admissionRechecksChangedSourcesAndSeparatesProofGeneration
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#generatedIgnoredOutputsDoNotInvalidateProofButIgnoredProtectedSourcesDo
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#invalidTestChangeProofStopsBothLaunchersBeforeCopyOrMaven
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeAdmissionCli.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeProofComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - scripts/AtfTestChangeAdmission.ps1
      - scripts/AtfStandaloneJava.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
      - config/atf-component-dependencies.json
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - .github/workflows/whist-components.yml
      - atf-tests/tools/workflow-test-change-admission.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
```

</details>

<details>
<summary><strong>Responsabilitate după dependențe executabile și admiterea conservatoare a cititorilor</strong></summary>

```yaml
testChanges:
  - id: RAG-REAL-COMPONENT-DEPENDENCIES
    status: VERIFIED
    base: 9a655cff56265ac9609628c4deea1c50965cbcd4
    expires: 2026-12-20
    reason: Selectează consumatorii tranzitivi reali fără tratarea datelor clasificatorului ca importuri; cere populații complete ale sursei, cititori revizuiți și furnizori generați, păstrând dovezile originale imuabile și selecția conservatoare pentru intrări necunoscute.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - atf-tests/tools/atf-component-dependencies.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-dependency-references.mjs
      - atf-tests/tools/atf-script-references.mjs
      - atf-tests/tools/atf-dependency-cli.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/release-test-scope.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Guvernanța adresei de joc pe GitHub Pages</strong></summary>

```yaml
testChanges:
  - id: WHIST-PAGES-DOCUMENTATION
    status: VERIFIED
    base: 671a35e0b205069168779a8c6901adb939eab29c
    expires: 2026-12-16
    reason: Adresa Pages proprie este o destinație de publicare, iar identificatorii proiectelor străine rămân sub control editorial. Sursele adaptorului intră în inventarul JVM.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#ownPagesDestinationIsPublicationData
      negative:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#externalAndNonCanonicalPagesDestinationsRemainSubjectToProseRules
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - config/atf-governance-policy.json
```

</details>

<details>
<summary><strong>Pregătirea offline și recuperarea după curățarea fișierelor temporare</strong></summary>

```yaml
testChanges:
  - id: RAG-OFFLINE-CLEAN-RESTART
    status: VERIFIED
    base: b179972ff1e9c16e6b7ae52dff0077993bb8623b
    expires: 2026-12-20
    reason: Separă politica rădăcinilor temporare de CLI și admiterea classpath-ului de verificarea ieșirii compilate, păstrând pregătirea nouă după curățare și respingând pregătirea parțială, indirectă sau străină fără slăbirea verificării probelor originale.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#editorialChangesReuseVerifiedMavenCompilationAndKeepFreshExecutionInputs
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot
    paths:
      - scripts/AtfComponentMaven.ps1
      - atf-tests/tools/qualification-temp-root.mjs
      - atf-tests/tools/qualification-temp-root.test.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
```

</details>

<details>
<summary><strong>Reutilizarea componentelor după ownership, versificarea patch și căi portabile de calificare</strong></summary>

```yaml
testChanges:
  - id: RAG-COMPONENT-OWNERSHIP
    status: VERIFIED
    base: 4b96da72e6bc8c97e1a01db4517a50a9f9d67574
    expires: 2026-12-20
    reason: Derivă ownership-ul componentelor din harta colecțiilor Gradle, reutilizează numai suite neschimbate cu hash-uri legate de dovezi, refuză implicit intrările partajate sau necunoscute, aplică incrementul 0.x.y în funcție de riscul schimbării și rezolvă rădăcinile de calificare din configurația mașinii.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest,ComponentEvidencePortabilityComponentTest,QualificationLauncherComponentTest,ReleaseVersionComponentTest,ReleaseRagProvenanceComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidencePortabilityComponentTest#evidenceAndSdkRootsResolveFromMachineConfiguration
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#aPinnedComponentCandidateProducesCitedHumanReviewWithoutChangingInputsOrCallingE2e
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidencePortabilityComponentTest#androidSdkDoesNotSilentlyFallBackWhenNoMachinePathIsConfigured
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidencePortabilityComponentTest#relativeEvidenceRootIsRejectedInsteadOfResolvingAgainstTheCheckout
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#aMalformedReleaseVersionPatternBlocksPolicyWithoutCrashingTheEvaluator
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidencePortabilityComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/versioning/ReleaseVersionComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/android-user-ownership.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/publish-github-release.test.mjs
      - atf-tests/tools/qualification-temp-root.mjs
      - atf-tests/tools/qualification-temp-root.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/tools/release-version.mjs
      - atf-tests/tools/release-version.test.mjs
      - config/release-platform-rag-policy.json
      - scripts/AtfLocalPaths.ps1
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
      - scripts/export-card-table-ui.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
      - scripts/run-documentation-governance.ps1
      - scripts/run-jvm-inventory.ps1
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Control verificat: acceptanța nativă a acțiunilor și a istoricului</strong></summary>

```yaml
testChanges:
  - id: PORTRAIT-ACTION-REGIONS-AND-HISTORY
    status: VERIFIED
    base: 5ae98e8cc1863c7513f0d7b8396087f19c0bc6cb
    expires: 2026-12-05
    reason: Distanța se măsoară față de chenar și acțiunea lui observată, păstrând refuzul suprapunerilor; adaugă dimensiuni exacte, localizare, actori pregătiți legal și accesul la toate rândurile și coloanele.
    proof: 'gradlew.bat :app:testDebugUnitTest -Pwhist.displayComponents=true; mvn -Dtest=AndroidDisplayComponentSuite,RecordsRunContractComponentTest,RecordsFixturesComponentTest,AndroidUiFlowReportPublisherTest test; mvn -Dtest=WhistRecordsE2eTest#historyPresentationAcrossDeclaredPortraitProfiles -Datf.android.enabled=true test'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/SyntheticTableHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveEvidence.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java
      - atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixtures.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsContext.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContract.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContractComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/NameHistoryScenarios.java
```

Un reper simulat arată cum acțiunea ignoră comparația distanțelor pe aceleași coordonate. Controalele negative păstrează erorile de text, actor, dimensiune și identitate ale rândului; verificarea nativă cere metadatele instalării, rezervarea și arhiva privată definite în [contractul Android](../testing/ATF_Android.md#profil-istoric-clasamente-și-serii).

</details>

<details>
<summary><strong>Control verificat: proporțiile mesei și acțiunea deasupra numelui</strong></summary>

```yaml
testChanges:
  - id: DISPLAY-PROPORTIONS-ACTION-AND-HISTORY
    status: VERIFIED
    base: 8933374e33ab6eee9cb4217ed1a6112aebacc9b3
    expires: 2026-12-05
    reason: Aplică cerința de reducere a înălțimii fețelor jucate și lățimii atuului, mărire a chenarelor și separare completă a acțiunii de nume; păstrează geometria fără suprapuneri și identitatea cronologică a scorului.
    proof: 'gradlew.bat :app:testDebugUnitTest -Pwhist.displayComponents=true --offline --no-daemon; pwsh -NoProfile -File scripts/run-whist-responsive-sanity.ps1 -ComponentsOnly'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/profile/ResponsiveDisplayProfile.java
      - atf-test-android/src/test/java/atf/android/e2e/display/profile/ResponsiveDisplayProfileComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/SyntheticTableHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveTableState.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
```

Oracolul dimensiunilor respectă cerința de prezentare, iar controalele negative refuză înălțimea depășită, acțiunea lipsă, textul abreviat și suprapunerea peste nume. Verificarea nativă rămâne distinctă de observația simulată și de mecanismul JVM.

</details>

<details>
<summary><strong>Control verificat: măsurarea istoricului și invariantele registrului</strong></summary>

```yaml
testChanges:
  - id: HISTORY-MEASUREMENT-AND-LEDGER-INVARIANTS
    status: VERIFIED
    base: 180ea08cb639fd09291d191278e18fa93ae6db96
    expires: 2026-12-05
    reason: Extrage agregarea măsurătorilor din vederea Android și adaugă refuzuri pentru locuri invalide, pierderea levatelor și dimensiuni imposibile; păstrează sufixele necunoscute, imutabilitatea și măsurarea ultimei celule.
    proof: 'gradlew.bat :game-core:test --tests ro.whistlab.core.session.ScoreHistoryInvariantTest --offline; gradlew.bat :app:testDebugUnitTest --tests ro.whistlab.app.score.ScoreHistory*Test --offline'
    paths:
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/ScoreHistoryInvariantTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryMeasureComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java
```

Regresia se verifică pe sursa anterioară corecției. Furnizorii de fonturi sunt injectați în componente; calificarea rasterului și a fontului Android rămâne separată. Diagnosticul classSPath nu este reclasificat drept defect al produsului.

</details>

<details>
<summary><strong>Control verificat: istoric compact și rezultatul explicit al contractului</strong></summary>

```yaml
testChanges:
  - id: COMPACT-HISTORY-EXPLICIT-CONTRACT-OUTCOME
    status: VERIFIED
    base: 6e8f3f38e94f0513597b197bc8fa60ce73ee371b
    expires: 2026-12-05
    reason: Aplică geometria compactă agreată și schema cu levate explicite; păstrează prefixul necunoscut, comparațiile independente de scor, conservarea levatelor și verificarea celulelor complete în ambele limbi.
    proof: 'gradlew.bat :app:testDebugUnitTest :app:assembleDebug -Pwhist.displayComponents=true --offline --no-daemon; mvn -Dtest=RecordsFixturesComponentTest,RecordsRunContractComponentTest,AndroidUiFlowReportPublisherTest test; mvn -Dtest=WhistRecordsE2eTest#compactHistoryAndSlashedContractsRemainReadable -Datf.android.enabled=true test'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryTableComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryOutcomeComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixtures.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/NameHistoryScenarios.java
      - atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java
```

Zero, eșecul cu puncte pozitive, datele necunoscute și mâna neîncheiată au rezultate distincte. Controalele negative refuză levate fracționare, negative, neservite sau contradictorii, iar măsurătorile injectate nu înlocuiesc randarea nativă.

</details>

<details>
<summary><strong>Control verificat: indicator de atu comun și depunere discretă</strong></summary>

```yaml
testChanges:
  - id: UNIFORM-TRUMP-AND-COMPACT-BID-SUBMISSION
    status: VERIFIED
    base: e183df449ad54d4281925f905ce3a65cf4b6cdf3
    expires: 2026-12-05
    reason: Elimină rândul redundant despre cartea neîntoarsă și folosește aceeași ramă cu două regiuni în toate modurile; păstrează valoarea vizibilă, identitatea accesibilă și ținta tactilă. Sincronizează dimensiunile mâinii și indicii locurilor cu politica de afișaj modificată în paralel.
    proof: 'gradlew.bat :app:testDebugUnitTest :app:assembleDebug -Pwhist.displayComponents=true --offline --no-daemon; pwsh -NoProfile -File scripts/run-whist-responsive-sanity.ps1 -ComponentsOnly'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveGameFlow.java
```

Controalele păstrează cartea sau culoarea, lizibilitatea, poziția și descrierea accesibilă; absența textului redundant nu înlocuiește valoarea vizibilă. Măsurătorile de font injectate califică politica comună, iar verificarea nativă compară aceeași geometrie cu și fără atu.

</details>

<details>
<summary><strong>Ghiduri ale bibliotecilor — index scurt și ghiduri per bibliotecă</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-USAGE-GUIDES
    status: VERIFIED
    base: 52270cdbff4a7234c2cc6581c910d3431105f76e
    expires: 2026-11-30
    reason: Păstrează inventarul binar plat exact și cere doar indexul plus cele patru ghiduri de utilizare; păstrează refuzurile independente pentru fișiere lipsă, directoare și fișiere suplimentare, identitatea fizică CodeSource și responsabilitatea pentru surse și feedback.
    proof: 'mvn -B -ntp -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest,LibraryDocumentationExampleTest,DocumentationPolicyGovernanceTest#libraryMaintenanceFooterDoesNotExemptBodyOtherOwnersOrOtherFiles+libraryUsageGuidesAreGovernedAndKeepSourceOwnerOnlyInMaintenanceFooter test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/GovernanceProject.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
  - id: LIBRARY-PROVENANCE-RELOCATION
    status: VERIFIED
    base: 5b226d8370679dbbaa8654b5718e6d95a9f6acff
    expires: 2026-12-29
    reason: Mută manifestul de proveniență lângă bibliotecile distribuite, păstrând octeții, hash-urile JAR/POM și acceptanța consumatorilor; respinge copiile din documentația platformei sau din rădăcina depozitului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=PlatformLibraryIntegrityTest,PlatformLibraryContractTest,CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.libraries.PlatformLibraryIntegrityTest#provenanceLivesWithLibrariesAndRejectsPlatformDocsPlacement
      negative:
        - atf.libraries.PlatformLibraryIntegrityTest#rejectsProvenanceStoredOnlyWithPlatformDocs
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/tests/publishing/CoreReportingConsumerContractTest.java
```

Exemplele sunt extrase din README-uri și verificate pe JAR-urile fizice. Schimbarea păstrează perechile publicate și oracolele existente.

</details>

<details>
<summary><strong>Control verificat: adresa tehnică a descărcării publice</strong></summary>

```yaml
testChanges:
  - id: DOCUMENTATION-PUBLIC-RELEASE-URI
    status: VERIFIED
    base: cd4e62e4fd89bb5134f874aee1912aa086a5bda2
    expires: 2026-12-05
    reason: Distinge destinația tehnică a linkului stabil al propriului repository de proza vizibilă; păstrează refuzul identificatorilor din etichete, alte proiecte, căi de sursă și URL-uri modificate.
    proof: 'mvn -B -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - config/atf-governance-policy.json
```

Reproducerea constă în acceptarea linkului public ca referință editorială; controalele negative păstrează verificările pentru etichete, alte proiecte și variante neanonime. [Contractul documentației](ATF_Documentation.md#conținut-stabil-și-date-variabile) definește limita fără excepții generale pentru URL-uri.

</details>

<details>
<summary><strong>Control verificat: pagina versiunii declarate</strong></summary>

```yaml
testChanges:
  - id: DOCUMENTATION-DECLARED-RELEASE-PAGE
    status: VERIFIED
    base: a5eebec1805b760c876f03d2439da8b73d8e3cec
    expires: 2026-12-06
    reason: Recunoaște strict pagina tag-ului livrării declarate, împreună cu APK-ul și checksum-ul; păstrează verificarea prozei vizibile, a altor versiuni și a adreselor modificate.
    proof: 'mvn -B -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/main/java/atf/tests/distribution/ApkDownloadTarget.java
```

[Identitatea livrării](../platform/ATF_AndroidDelivery.md) stabilește versiunea; [politica documentației](ATF_Documentation.md#conținut-stabil-și-date-variabile) clasifică numai destinațiile canonice. Exemplele trebuie să refuze pagina nedeclarată, altă versiune, alt depozit, imaginea și URL-urile modificate; eticheta vizibilă rămâne permisă.

</details>

<details>
<summary><strong>Control verificat: proprietatea și documentația bibliotecilor</strong></summary>

```yaml
testChanges:
  - id: LIBRARY-OWNERSHIP-README
    status: VERIFIED
    base: d46948264e7b35347ad812be1e67e9fba30eef05
    expires: 2026-11-30
    reason: Cere exact patru perechi JAR/POM într-un singur director, README-ul dedicat și responsabilitatea producătorului comun pentru surse și feedback; păstrează identitatea binară fizică, oracolele negative independente și acceptanța consumatorului.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=PlatformLibraryContractTest,PlatformLibraryIntegrityTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
```

Controalele negative refuză README-ul lipsă, documentele suplimentare, un director în loc de README și atribuirea codului ori feedback-ului unui consumator. Bibliotecile distribuite își păstrează coordonatele și hash-urile.

Inventarul declarat la baza Git este cel al incrementului verificat. Perechile și ghidurile actuale sunt definite în [contractul bibliotecilor](../../lib/README.md).

</details>

<details>
<summary><strong>Control verificat: autorizarea testelor pe diff-ul Git</strong></summary>

```yaml
testChanges:
  - id: GOVERNANCE-GIT-TEST-CHANGES
    status: VERIFIED
    base: 08706c3a1a3fe0172b706da2c69e9f767fde54bd
    expires: 2026-12-19
    reason: Leagă autorizarea de commitul revizuit, căile exacte și expirarea, cu probe negative pe depozite Git reale.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeReviewComponentTest,TestChangeGovernanceTest,DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeControls.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeGitFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - scripts/run-atf-governance.ps1
```

</details>

<details>
<summary><strong>Control verificat pentru trasabilitatea probei de schimbare</strong></summary>

```yaml
testChanges:
  - id: GOVERNANCE-TEST-CHANGE-PROOF
    status: VERIFIED
    base: 7a28a0978e6b50c1f9dd85cbad40544aecaea06d
    expires: 2026-12-19
    reason: Leagă proba offline de control, baza revizuită, commit și conținutul diff-ului și cere un control negativ executat.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeProofComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofMatchesExactGitReviewAndDeclaredCases
      negative:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofFromAnotherCommitCannotBeReused
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofWithoutPassingNegativeControlIsRefused
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofRequiresTheSameIdentityAndReportBytes
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#verifiedControlNeedsProofAndCleanCommittedInputs
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeControls.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeProofChecks.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeProof.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeProofComponentTest.java
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Control verificat pentru fațada sesiunii și restaurare</strong></summary>

```yaml
testChanges:
  - id: GAME-SESSION-BOUNDARY
    status: VERIFIED
    base: 48a94740184e39bc23de975c3d133bd132620492
    expires: 2026-12-19
    reason: Confruntă mutările, scorul și reluarea prin fațada publică folosind un oracol JVM și verifică refuzul fără mutație.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GameSessionBoundaryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.game.GameSessionBoundaryComponentTest#resumesBiddingPlayingAndScoreAndAdvancesTheSameMatch
      negative:
        - atf.tests.governance.source.game.GameSessionBoundaryComponentTest#illegalCommandsAndCorruptCheckpointsAreRefused
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/game/GameSessionBoundaryComponentTest.java
      - atf-tests/src/test/resources/session/GameSessionProbe.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/CheckpointHistoryAuditTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/MatchSummaryTest.java
```

</details>

<details>
<summary><strong>Control verificat pentru bugetul loturilor Gradle</strong></summary>

```yaml
testChanges:
  - id: CORE-GRADLE-BATCH-BUDGET
    status: VERIFIED
    base: 2b16b7c6b5c0909b59d924189a938683345087a1
    expires: 2026-12-19
    reason: Fixează bugetul comun și separarea loturilor de strategie, cu refuz pentru suprascrierea heap-ului și oprirea la primul caz.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GradleAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#coreBatchesHaveOneDeclaredBudgetAndSeparatePolicyExperiments
      negative:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#coreBatchPolicyDetectsTheOldHeapOverrideAndEarlyExit
    paths:
      - config/test-collections.json
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/match/OfflineMockMatchTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/match/OfflinePerspectiveMatchTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/match/OfflineStrategyProfileMatchTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistModelTest.java
      - whist-lab-app/gradle/component-audit.gradle
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleReport.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistExhaustiveTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistRulesTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/testing/OriginalVariantModelTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/coach/IndependentPlayerModelTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/SymmetricSeriesComponentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/OriginalVariantContractTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/verification/GradleReportVerifier.java
```

</details>

<details>
<summary><strong>Control verificat pentru execuția probelor și mutarea verificării dialogurilor</strong></summary>

```yaml
testChanges:
  - id: OFFLINE-QUALITY-BOUNDARIES
    status: VERIFIED
    base: f2c1b58d50e57922bbbb9ac44c977149328d7c0c
    expires: 2026-12-19
    reason: Verifică citirea concurentă a ieșirii Node și păstrează selecția manuală în dialoguri suprapuse fără repetarea legendei în traseul de licitare.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#verboseNodeRunDrainsBothStreamsFromTheSelectedDirectory
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nonZeroNodeExitKeepsTheChildDiagnostic
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/HumanBidResumeComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/release/README.md
```

</details>

<details>
<summary><strong>Control verificat pentru rădăcina temporară a calificării</strong></summary>

```yaml
testChanges:
  - id: RAG-09-TEMP-ROOT
    status: VERIFIED
    base: f2c1b58d50e57922bbbb9ac44c977149328d7c0c
    expires: 2026-12-19
    reason: Calificarea folosește un director temporar extern și blochează căile care intră într-un checkout înainte de copiere sau Maven.
    proof: 'mvn -o -pl atf-tests -am -Dtest=QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#governancePassesWithAnIsolatedRootAndThePinnedInputManifest
      negative:
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#aJunctionInTempCannotHideAGitWorktree
    paths:
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
```

</details>

<details>
<summary><strong>Controale verificate pentru selecția și publicarea lotului</strong></summary>

```yaml
testChanges:
  - id: GOV-06-PLAN-CONTROLS
    status: VERIFIED
    base: 6f36177aae63557abfeb18160b6ec1101dcf509c
    expires: 2026-12-19
    reason: Descoperă controalele VERIFIED ale diff-ului real și păstrează identitatea commitului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeProofComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#requiredProofsIncludeEveryVerifiedControlOfTheCommittedDiff
      negative:
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofFromAnotherCommitCannotBeReused
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeProofComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: GOV-06-PUBLISH-BATCH
    status: VERIFIED
    base: 6f36177aae63557abfeb18160b6ec1101dcf509c
    expires: 2026-12-19
    reason: Descoperă controalele VERIFIED ale diff-ului real și păstrează identitatea commitului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeBatchComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.components.TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot
      negative:
        - atf.tests.execution.components.TestChangeBatchComponentTest#failedControlDoesNotStopTheRemainingControlsOrPublishTheirProofs
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedSourcePreventsPublicationOfPassingControls
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedReviewPreventsPublicationOfPassingControls
    paths:
      - scripts/AtfTestChangeBatch.ps1
      - scripts/run-component-suites.ps1
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeBatchComponentTest.java
```

</details>

<details>
<summary><strong>Controale verificate pentru orientarea documentelor în ambele ediții</strong></summary>

```yaml
testChanges:
  - id: DOC-ORIENTATION-EN
    status: VERIFIED
    base: 14c16ebf3b1dea52a15849f506ed81032bb55337
    expires: 2026-12-17
    reason: Impune secțiunea introductivă în limba configurată și respinge cealaltă ediție fără relaxarea verificărilor de structură sau conținut.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationReadmeStructureGovernanceTest,DocumentationPolicyGovernanceTest,DocumentationGovernanceCliComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape
      negative:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#theOtherEditionHeadingIsRejectedByTheStructuralRule
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationReadmeStructureRules.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java
  - id: DOC-ORIENTATION-RO
    status: VERIFIED
    base: 007e3f660c4a2bf7dfa16cc1cb2c1996190c8020
    expires: 2026-12-17
    reason: Impune secțiunea introductivă în limba configurată și respinge cealaltă ediție fără relaxarea verificărilor de structură sau conținut.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationReadmeStructureGovernanceTest,DocumentationPolicyGovernanceTest,DocumentationGovernanceCliComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape
      negative:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#theOtherEditionHeadingIsRejectedByTheStructuralRule
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationReadmeStructureRules.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java
```

</details>

<details>
<summary><strong>Limba ramurii și proveniența publicării originale</strong></summary>

```yaml
testChanges:
  - id: WHIST-DOCUMENTATION-LANGUAGE
    status: VERIFIED
    base: 129a629bb65cfedf6032b503c1b826fba63d4a42
    expires: 2026-12-18
    reason: Verifică fiecare document Markdown în limba ramurii, inclusiv tabele, texte de diagrame și explicații YAML. Păstrează datele API și octeții publicării originale; confruntă ambele ediții cu declarațiile buildurilor și respinge proza amestecată, legăturile, comenzile și hash-urile modificate.
    proof: 'mvn -pl atf-tests -am -Dtest=DocumentationLanguageComponentTest,DocumentationGovernanceCliComponentTest,DocumentedModuleMapGovernanceTest,ReleasePresentationGovernanceTest,DocumentationArchiveGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#codeAndLinkTargetsRemainTechnicalDataWhileVisibleLabelsAreChecked
        - atf.tests.governance.documentation.cli.DocumentationGovernanceCliComponentTest#acceptsSeveralExplicitFilesAndExcludesAnUnselectedDefect
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#rootMapMatchesTheBuildDeclarations
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset
        - atf.tests.governance.documentation.DocumentationArchiveGovernanceTest#translatedReleaseGuidesRetainTheOriginalDocumentsAtTheirPinnedGitCommit
      negative:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#englishBranchRejectsShortForeignLabelsAndDiagramCaptions
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#romanianBranchRejectsAnEnglishGuideOrOwnerHeading
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#aMissingModuleAChangedScopeAndAnInvertedEdgeAreRejected
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#translatedPresentationKeepsTheReleaseStructureAssetsAndOriginalPointCount
    paths:
      - atf-test-android/src/test/README.md
      - atf-test-android/src/test/java/atf/android/e2e/release/README.md
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationLanguageRules.java
      - atf-tests/src/test/README.md
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationArchiveGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMap.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMapGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationLanguageComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/release-documentation-provenance.mjs
      - atf-tests/tools/release-documentation-provenance.test.mjs
      - atf-validation/src/test/README.md
      - config/atf-governance-policy.json
      - whist-lab-app/ai-lab/src/test/README.md
      - whist-lab-app/app/src/androidTest/README.md
      - whist-lab-app/app/src/main/java/ro/whistlab/app/README.md
      - whist-lab-app/app/src/rasterTest/README.md
      - whist-lab-app/app/src/test/README.md
      - whist-lab-app/atf-card-table-ui/src/androidTest/README.md
      - whist-lab-app/atf-card-table-ui/src/test/README.md
      - whist-lab-app/game-core/src/test/README.md
      - whist-lab-app/ios-bridge/src/test/README.md
      - whist-lab-app/test-audit/src/test/README.md
      - whist-lab-app/test-audit/src/testFixtures/README.md
```

</details>

<details>
<summary><strong>Profil JVM al raportării limitat la suită</strong></summary>

```yaml
testChanges:
  - id: WHIST-COMPONENT-JVM-MAIN
    status: VERIFIED
    base: e36b62a1e53d3bf593533f6a14c52687be8a3596
    expires: 2026-12-18
    reason: Limitează opțiunile raportării la JVM-ul suitei și refuză variabilele moștenite înaintea pregătirii; păstrează oracolele proceselor copil.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentJvmLauncherComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#scopeBelongsToTheSuiteAndChildBytesStreamsAndExitRemainOriginal
      negative:
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#whitespaceGlobalOptionsAreStillRejected
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theComponentJvmProfileCannotChangeWithoutAReviewedControl
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmFixture.java
      - atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - scripts/run-component-suites.ps1
      - scripts/AtfComponentJvm.ps1
  - id: WHIST-COMPONENT-JVM-RO
    status: VERIFIED
    base: 080da13d8f4edb48637043a0f6b1083ce58bcce5
    expires: 2026-12-18
    reason: Limitează opțiunile raportării la JVM-ul suitei și refuză variabilele moștenite înaintea pregătirii; păstrează oracolele proceselor copil.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentJvmLauncherComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#scopeBelongsToTheSuiteAndChildBytesStreamsAndExitRemainOriginal
      negative:
        - atf.tests.execution.jvm.ComponentJvmLauncherComponentTest#whitespaceGlobalOptionsAreStillRejected
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theComponentJvmProfileCannotChangeWithoutAReviewedControl
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmFixture.java
      - atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - scripts/run-component-suites.ps1
      - scripts/AtfComponentJvm.ps1
```

</details>

<details>
<summary><strong>Limita semnării private pentru calificarea surselor</strong></summary>

```yaml
testChanges:
  - id: WHIST-SIGNING-SOURCE-MAIN
    status: VERIFIED
    base: 23de3299a3ddd40a739fc5a444e80b48bb928aef
    expires: 2026-12-18
    reason: Exclude intrările private locale de semnare din identitatea și copierea surselor; păstrează identitatea publică și refuză căile falsificate sau indirecte.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SigningSourceIsolationComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#gitReconstructionMatchesACheckoutContainingALocalKey
      negative:
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#aForgedManifestCannotCopyPrivateMaterialOrPartiallyExportPublicFiles
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theSigningExportPolicyRequiresAnExplicitReview
    paths:
      - scripts/AtfSigningSourcePolicy.ps1
      - scripts/Get-AtfSourceInputs.ps1
      - scripts/Copy-AtfSourceInputs.ps1
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
  - id: WHIST-SIGNING-SOURCE-RO
    status: VERIFIED
    base: e25226e090d2a2f55a265d1bfbb8993342d2c126
    expires: 2026-12-18
    reason: Exclude intrările private locale de semnare din identitatea și copierea surselor; păstrează identitatea publică și refuză căile falsificate sau indirecte.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SigningSourceIsolationComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#gitReconstructionMatchesACheckoutContainingALocalKey
      negative:
        - atf.tests.governance.support.SigningSourceIsolationComponentTest#aForgedManifestCannotCopyPrivateMaterialOrPartiallyExportPublicFiles
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theSigningExportPolicyRequiresAnExplicitReview
    paths:
      - scripts/AtfSigningSourcePolicy.ps1
      - scripts/Get-AtfSourceInputs.ps1
      - scripts/Copy-AtfSourceInputs.ps1
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/LauncherSourceInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/SourceInputFixture.java
      - atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
```

</details>

<details>
<summary><strong>Sigilarea intrărilor publicării înaintea observării GitHub</strong></summary>

```yaml
testChanges:
  - id: WHIST-PUBLICATION-SEAL-MAIN
    status: VERIFIED
    base: 8032a380bd1e683ac47950216e22a7679ca0b4d4
    expires: 2026-12-18
    reason: Sigilează catalogul și manifestele finale față de Git publicat înaintea inventarului, reverifică-le după observare și califică tagurile locale înaintea reconstrucției surselor; păstrează oracolele proiecției și transportului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#publicationSealsTheManifestBeforeObservingGithub
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#unqualifiedLocalTagsStopBeforeSourceReconstruction
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#publicationSealAndReconstructionRequireReviewedControls
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ReleasePublicationSealComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/collect-github-release-retention.mjs
      - atf-tests/tools/github-release-retention.test.mjs
      - atf-tests/tools/github-retention-fixture.mjs
      - atf-tests/tools/github-retention-seal.mjs
      - atf-tests/tools/github-retention-seal.test.mjs
      - atf-tests/tools/release-git-snapshot.test.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
  - id: WHIST-PUBLICATION-SEAL-RO
    status: VERIFIED
    base: fbbe8127088a6015e8288f3290eb09bb430995c5
    expires: 2026-12-18
    reason: Sigilează catalogul și manifestele finale față de Git publicat înaintea inventarului, reverifică-le după observare și califică tagurile locale înaintea reconstrucției surselor; păstrează oracolele proiecției și transportului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#publicationSealsTheManifestBeforeObservingGithub
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#unqualifiedLocalTagsStopBeforeSourceReconstruction
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#publicationSealAndReconstructionRequireReviewedControls
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ReleasePublicationSealComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/collect-github-release-retention.mjs
      - atf-tests/tools/github-release-retention.test.mjs
      - atf-tests/tools/github-retention-fixture.mjs
      - atf-tests/tools/github-retention-seal.mjs
      - atf-tests/tools/github-retention-seal.test.mjs
      - atf-tests/tools/release-git-snapshot.test.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
```

</details>

<details>
<summary><strong>Proba contractelor vizuale și reuniunea fluxurilor native obligatorii</strong></summary>

```yaml
testChanges:
  - id: WHIST-VISUAL-SCOPE-MAIN
    status: VERIFIED
    base: f7d876687c476c5684d0a3a7a27fc8e8b6956ddb
    expires: 2026-12-18
    reason: Restrânge numai contractele numerice de prezentare verificate; păstrează responsabilii de componentă obligatorii și reunește fiecare flux de interacțiune, persistență, scor și runtime necunoscut cu verificarea nativă.
    proof: 'mvn -o -pl atf-tests -am -Dtest=VisualContractScopeComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#provenTypographyKeepsNativeSanityAndItsComponentOwners
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#theRealPlannerBindsPinnedBytesAndKeepsUnavailableProofsConservative
      negative:
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#mixedBehaviorAndBinaryChangesCannotLoseMandatoryFlows
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#unprovenContractsKeepEveryNativeFlow
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#visualScopeProofsCannotChangeWithoutReview
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/VisualContractScopeComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/visual-change-contracts.mjs
      - atf-tests/tools/visual-contract-sources.mjs
      - atf-tests/tools/visual-scope-fixture.mjs
      - atf-tests/tools/visual-contracts.test.mjs
  - id: WHIST-VISUAL-SCOPE-RO
    status: VERIFIED
    base: a04c0bda3823620774ee4a431b5c13662f6f7ff8
    expires: 2026-12-18
    reason: Restrânge numai contractele numerice de prezentare verificate; păstrează responsabilii de componentă obligatorii și reunește fiecare flux de interacțiune, persistență, scor și runtime necunoscut cu verificarea nativă.
    proof: 'mvn -o -pl atf-tests -am -Dtest=VisualContractScopeComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#provenTypographyKeepsNativeSanityAndItsComponentOwners
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#theRealPlannerBindsPinnedBytesAndKeepsUnavailableProofsConservative
      negative:
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#mixedBehaviorAndBinaryChangesCannotLoseMandatoryFlows
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#unprovenContractsKeepEveryNativeFlow
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#visualScopeProofsCannotChangeWithoutReview
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/VisualContractScopeComponentTest.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/visual-change-contracts.mjs
      - atf-tests/tools/visual-contract-sources.mjs
      - atf-tests/tools/visual-scope-fixture.mjs
      - atf-tests/tools/visual-contracts.test.mjs
```

</details>

<details>
<summary><strong>Terminologie operațională engleză și deținerea persistentă a utilizatorului temporar</strong></summary>

```yaml
testChanges:
  - id: WHIST-DOC-RECOVERY-MAIN
    status: VERIFIED
    base: 05fde6ecb286184c044b89b161a6036a24357de0
    expires: 2026-12-18
    reason: Verifică terminologia ghidurilor engleze față de codul live și păstrează utilizatorii originali prin deținere persistentă, pregătire întreruptă și recuperare legată de rezervare, cu transport simulat.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationTerminologyComponentTest,DocumentationGovernanceCliComponentTest,AndroidUserOwnershipComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest#technicalLiteralsAndRomanianAreOutsideTheEnglishProseRule
        - atf.tests.governance.documentation.cli.DocumentationGovernanceCliComponentTest#translationArtifactsHaveTheSameFullAndSelectedDiagnostics
        - atf.tests.governance.documentation.release.rag.scope.AndroidUserOwnershipComponentTest#durableRecoveryPreservesOriginalAndForeignUsersWithMockTransport
      negative:
        - atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest#linkLabelsAndTableCellsRemainVisible
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#userRecoveryAndEnglishVocabularyRequireReviewedControls
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationTerminologyRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidUserOwnershipComponentTest.java
      - atf-tests/tools/android-user-ownership.test.mjs
      - scripts/AtfAndroidUserOwnership.ps1
      - atf-test-android/src/test/java/atf/android/e2e/release/README.md
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
  - id: WHIST-DOC-RECOVERY-RO
    status: VERIFIED
    base: 6ce614b643e76d62b068899871658040f90c7186
    expires: 2026-12-18
    reason: Verifică terminologia ghidurilor engleze față de codul live și păstrează utilizatorii originali prin deținere persistentă, pregătire întreruptă și recuperare legată de rezervare, cu transport simulat.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationTerminologyComponentTest,DocumentationGovernanceCliComponentTest,AndroidUserOwnershipComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest#technicalLiteralsAndRomanianAreOutsideTheEnglishProseRule
        - atf.tests.governance.documentation.cli.DocumentationGovernanceCliComponentTest#translationArtifactsHaveTheSameFullAndSelectedDiagnostics
        - atf.tests.governance.documentation.release.rag.scope.AndroidUserOwnershipComponentTest#durableRecoveryPreservesOriginalAndForeignUsersWithMockTransport
      negative:
        - atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest#linkLabelsAndTableCellsRemainVisible
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#userRecoveryAndEnglishVocabularyRequireReviewedControls
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationTerminologyRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidUserOwnershipComponentTest.java
      - atf-tests/tools/android-user-ownership.test.mjs
      - scripts/AtfAndroidUserOwnership.ps1
      - atf-test-android/src/test/java/atf/android/e2e/release/README.md
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
```

</details>

<details>
<summary><strong>Proveniența motorului nativ și contractele portabile Web/Android</strong></summary>

```yaml
testChanges:
  - id: WHIST-NATIVE-ADAPTER-MAIN
    status: VERIFIED
    base: 6016fe842dc7b7110fdf7812a4a54004bdb321b1
    expires: 2026-12-19
    reason: Separă identitatea motorului nativ și a scenariului de validatorul curent; păstrează chitanțele originale și verifică adaptoarele portabile Web/Android cu măsurători controlate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest,WhistSurfaceAdapterComponentTest,ReleaseRagAndroidComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.ReleaseRagAndroidComponentTest#nativeRuntimeAndValidatorRevisionsRemainIndependentInTheRealEvaluator
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#legacyEvidenceAndSourceSelectionKeepTheirIndependentGuards
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#nativeSourceAdmissionAndAdapterOraclesCannotBypassReview
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/NativeEvidenceProbe.java
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
      - atf-tests/tools/source-input-identity.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagAndroidComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/android-e2e-evidence.mjs
      - atf-tests/tools/apply-android-e2e.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-android-e2e.mjs
  - id: WHIST-NATIVE-ADAPTER-RO
    status: VERIFIED
    base: 2ea1ccb42cb1d7b34f481438411bbe49b6d61c99
    expires: 2026-12-19
    reason: Separă identitatea motorului nativ și a scenariului de validatorul curent; păstrează chitanțele originale și verifică adaptoarele portabile Web/Android cu măsurători controlate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest,WhistSurfaceAdapterComponentTest,ReleaseRagAndroidComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.ReleaseRagAndroidComponentTest#nativeRuntimeAndValidatorRevisionsRemainIndependentInTheRealEvaluator
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#legacyEvidenceAndSourceSelectionKeepTheirIndependentGuards
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#nativeSourceAdmissionAndAdapterOraclesCannotBypassReview
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/NativeEvidenceProbe.java
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
      - atf-tests/tools/source-input-identity.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagAndroidComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/tools/android-e2e-evidence.mjs
      - atf-tests/tools/apply-android-e2e.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-android-e2e.mjs
```

</details>

<details>
<summary><strong>Lizibilitatea scorului comun și continuitatea AI/jucător</strong></summary>

```yaml
testChanges:
  - id: SHARED-SCORE-MAIN
    status: VERIFIED
    base: 06badb5679bd9deb2ec87bae0a587128fbcec571
    expires: 2026-12-19
    reason: Revizuiește sincronizarea producătorului comun, adaptoarele portabile, auditul local și tipografia reală Web; refuză ștergerea prematură a levatei.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest,WhistSurfaceAdapterComponentTest,NativeSourceProvenanceComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#nativeSourceAdmissionAndAdapterOraclesCannotBypassReview
    paths:
      - atf-ui-browser/tests/fixtures.mjs
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/trick-playback.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportAudit.java
      - whist-lab-app/atf-card-table-ui/src/test/README.md
  - id: SHARED-SCORE-RO
    status: VERIFIED
    base: 19fbb34af6791e57e890f4856b3ca3bfbb2a9bf2
    expires: 2026-12-19
    reason: Revizuiește sincronizarea producătorului comun, adaptoarele portabile, auditul local și tipografia reală Web; refuză ștergerea prematură a levatei.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest,WhistSurfaceAdapterComponentTest,NativeSourceProvenanceComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#nativeSourceAdmissionAndAdapterOraclesCannotBypassReview
    paths:
      - atf-ui-browser/tests/fixtures.mjs
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/trick-playback.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryGridComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreContentComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportAudit.java
      - config/gradle-audit-collections.properties
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/test/README.md
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/boundary/UiLibraryBoundaryComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/seat/PlayerSeatMetricsComponentTest.java
```

</details>

<details>
<summary><strong>Tipografia nativă a scorului și verificarea notelor de release</strong></summary>

```yaml
testChanges:
  - id: SCORE-TYPOGRAPHY-MAIN
    status: VERIFIED
    base: 1e078d06f4000d848675d87497302bad3052903d
    expires: 2026-12-19
    reason: Align score adapters and qualify Android API compatibility, complete launcher fixtures, transport line endings and independent component reuse without weakening artifact or unknown-input rejection.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest,ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
        - atf.tests.governance.source.android.AndroidJavaApiGovernanceTest#androidProductionAvoidsTheJava16StreamTerminal
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#governancePassesWithAnIsolatedRootAndThePinnedInputManifest
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation
        - atf.tests.governance.documentation.release.rag.scope.AndroidUserOwnershipComponentTest#durableRecoveryPreservesOriginalAndForeignUsersWithMockTransport
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/publish-github-release.test.mjs
      - atf-ui-browser/tests/fixtures.mjs
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/ScoreTypographyProbe.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/boundary/UiLibraryBoundaryComponentTest.java
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/app/build.gradle
      - config/gradle-audit-collections.properties
      - scripts/AtfAndroidUserOwnership.ps1
      - atf-tests/tools/android-user-ownership.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidUserOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
  - id: SCORE-TYPOGRAPHY-RO
    status: VERIFIED
    base: 910439dab4bbcd72afe2d0a18c4fb9f583d339c6
    expires: 2026-12-19
    reason: Align score adapters and qualify Android API compatibility, complete launcher fixtures, transport line endings and independent component reuse without weakening artifact or unknown-input rejection.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest,ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
        - atf.tests.governance.source.android.AndroidJavaApiGovernanceTest#androidProductionAvoidsTheJava16StreamTerminal
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#governancePassesWithAnIsolatedRootAndThePinnedInputManifest
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation
        - atf.tests.governance.documentation.release.rag.scope.AndroidUserOwnershipComponentTest#durableRecoveryPreservesOriginalAndForeignUsersWithMockTransport
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/publish-github-release.test.mjs
      - atf-ui-browser/tests/fixtures.mjs
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/ScoreTypographyProbe.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/boundary/UiLibraryBoundaryComponentTest.java
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/app/build.gradle
      - config/gradle-audit-collections.properties
      - scripts/AtfAndroidUserOwnership.ps1
      - atf-tests/tools/android-user-ownership.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidUserOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
```

</details>

<details>
<summary><strong>Rezumatele notelor de release</strong></summary>

```yaml
testChanges:
  - id: NOTE-SUMMARY-MAIN
    status: VERIFIED
    base: 25ac9be5697dea9664268b9982e287fc05797b51
    expires: 2026-12-19
    reason: Acceptă un singur paragraf introductiv limitat, păstrând secțiunile canonice, limitele Unicode și notele istorice.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#translatedPresentationKeepsTheReleaseStructureAssetsAndOriginalPointCount
      negative:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#missingEvidenceNonBulletProseAndUnrecordedChangesAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
  - id: NOTE-SUMMARY-RO
    status: VERIFIED
    base: 290590801afd29e201b03ebf43f10c6c4e8ad5a8
    expires: 2026-12-19
    reason: Acceptă un singur paragraf introductiv limitat, păstrând secțiunile canonice, limitele Unicode și notele istorice.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#translatedPresentationKeepsTheReleaseStructureAssetsAndOriginalPointCount
      negative:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#missingEvidenceNonBulletProseAndUnrecordedChangesAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
```

</details>

<details>
<summary><strong>Tipografia acțiunilor de rezultat</strong></summary>

```yaml
testChanges:
  - id: SCORE-ACTIONS-MAIN
    status: VERIFIED
    base: 30812f432d7e744e6f2acf711e30dbd1848fbacb
    expires: 2026-12-19
    reason: Mărește doar acțiunile de rezultat prin roluri comune și păstrează accesul în ferestre înguste, celelalte fonturi și ordinea callback-urilor.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreActionsRejectStaleRolesClippingAndRepeatedScaling
    paths:
      - atf-ui-browser/Build-WhistPages.ps1
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/score-presentation.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
  - id: SCORE-ACTIONS-RO
    status: VERIFIED
    base: f680c257777611dc19d3cdf24a4295ed9b697029
    expires: 2026-12-19
    reason: Mărește doar acțiunile de rezultat prin roluri comune și păstrează accesul în ferestre înguste, celelalte fonturi și ordinea callback-urilor.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedPresentationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreActionsRejectStaleRolesClippingAndRepeatedScaling
    paths:
      - atf-ui-browser/Build-WhistPages.ps1
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/score-presentation.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
```

</details>

<details>
<summary><strong>Interfața standard a raportului</strong></summary>

```yaml
testChanges:
  - id: RPT-OVERVIEW-MAIN
    status: VERIFIED
    base: a07e597fb9238e89f6614643442c344058c66362
    expires: 2026-12-20
    reason: Preserve the standard English report interface and original case-owned captures, comparisons and outcomes.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures
      negative:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#missingCaptureIsRejectedBeforeReportCreation
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#externalCaptureAndInvalidPngCannotBePublished
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#invalidLayerAndImageShapeDoNotCreatePartialReports
    paths:
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
  - id: RPT-OVERVIEW-RO
    status: VERIFIED
    base: 4a7b06cb78b5e98bcca3f45d62d1681073327a9a
    expires: 2026-12-20
    reason: Preserve the standard English report interface and original case-owned captures, comparisons and outcomes.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures
      negative:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#missingCaptureIsRejectedBeforeReportCreation
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#externalCaptureAndInvalidPngCannotBePublished
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#invalidLayerAndImageShapeDoNotCreatePartialReports
    paths:
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
```

</details>

<details>
<summary><strong>Adaptoare comune pentru meniu și istoric</strong></summary>

```yaml
testChanges:
  - id: UI-MENU-HISTORY-MAIN
    status: VERIFIED
    base: 8812885a4ecba84f9dfca3980a2c0b4165e4b900
    expires: 2026-12-20
    reason: Bind native and browser menu intentions and history appearance through shared models, preserving legacy behavior and immutable library coordinates.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedMenuHistoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#historyTypographyAndDividersFollowTheNativePolicy
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#menuAdaptersKeepNativeLabelsOrderAndDispatch
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#newLibraryCoordinatesUseTwoPartsAndLegacyCoordinatesAreReuseOnly
      negative:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#invalidStylesAreAtomicAndClearingRestoresTheBaseline
    paths:
      - config/gradle-audit-collections.properties
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/Start-CardTableBrowser.ps1
      - atf-ui-browser/pages/src/main/java/ro/cardtable/browser/PageJson.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGame.java
      - atf-ui-browser/src/main/web/index.html
      - atf-ui-browser/src/main/web/records.mjs
      - atf-ui-browser/src/main/web/table-menu.mjs
      - atf-ui-browser/src/main/web/table.css
      - atf-ui-browser/src/main/web/table.mjs
      - scripts/export-card-table-ui.ps1
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/menu/TableMenuContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreHistoryView.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-ui-browser/tests/MenuHistoryProbe.java
      - atf-ui-browser/tests/menu-history-contract.mjs
      - atf-ui-browser/tests/menu-history.test.mjs
      - atf-ui-browser/tests/package-version.test.mjs
      - scripts/CardTableLibraryVersion.psm1
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryAppearance.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
  - id: UI-MENU-HISTORY-RO
    status: VERIFIED
    base: 82d9dd9426c5a3ee7826f187bacf29879e30d1e3
    expires: 2026-12-20
    reason: Bind native and browser menu intentions and history appearance through shared models, preserving legacy behavior and immutable library coordinates.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedMenuHistoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#historyTypographyAndDividersFollowTheNativePolicy
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#menuAdaptersKeepNativeLabelsOrderAndDispatch
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#newLibraryCoordinatesUseTwoPartsAndLegacyCoordinatesAreReuseOnly
      negative:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#invalidStylesAreAtomicAndClearingRestoresTheBaseline
    paths:
      - config/gradle-audit-collections.properties
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/Start-CardTableBrowser.ps1
      - atf-ui-browser/pages/src/main/java/ro/cardtable/browser/PageJson.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGame.java
      - atf-ui-browser/src/main/web/index.html
      - atf-ui-browser/src/main/web/records.mjs
      - atf-ui-browser/src/main/web/table-menu.mjs
      - atf-ui-browser/src/main/web/table.css
      - atf-ui-browser/src/main/web/table.mjs
      - scripts/export-card-table-ui.ps1
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/menu/TableMenuContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreHistoryView.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-ui-browser/tests/MenuHistoryProbe.java
      - atf-ui-browser/tests/menu-history-contract.mjs
      - atf-ui-browser/tests/menu-history.test.mjs
      - atf-ui-browser/tests/package-version.test.mjs
      - scripts/CardTableLibraryVersion.psm1
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryAppearance.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
```

</details>

<details>
<summary><strong>Identitatea livrării Android</strong></summary>

```yaml
testChanges:
  - id: RELEASE-02113-MAIN
    status: VERIFIED
    base: 569462291a317cb4e4d6a2077d3a08fd336f92ec
    expires: 2026-12-20
    reason: Increment the Android delivery identity without changing gameplay; bind the advertised APK to candidate metadata.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#theMainReadmeOmitsRawApkDigestWhileTheVersionManifestRetainsIt
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#aPreparedAuthenticatedCandidateMayDeclareOnlyItsExactFutureGithubAsset
    paths:
      - whist-lab-app/app/build.gradle
  - id: RELEASE-02113-RO
    status: VERIFIED
    base: 552d4389703219c9ee07bfb46102be17c5d3e6f2
    expires: 2026-12-20
    reason: Increment the Android delivery identity without changing gameplay; bind the advertised APK to candidate metadata.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#theMainReadmeOmitsRawApkDigestWhileTheVersionManifestRetainsIt
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#aPreparedAuthenticatedCandidateMayDeclareOnlyItsExactFutureGithubAsset
    paths:
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Admiterea probelor native după schimbări exclusiv Web</strong></summary>

```yaml
testChanges:
  - id: NATIVE-WEB-ADMISSION-MAIN
    status: VERIFIED
    base: 569462291a317cb4e4d6a2077d3a08fd336f92ec
    expires: 2026-12-20
    reason: Păstrează probele originale ale aceluiași APK după schimbări exclusive ale modulului Web și respinge runtime-ul Android, scenariile ori proveniența schimbate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#legacyEvidenceAndSourceSelectionKeepTheirIndependentGuards
    paths:
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance-fixture.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
  - id: NATIVE-WEB-ADMISSION-RO
    status: VERIFIED
    base: 552d4389703219c9ee07bfb46102be17c5d3e6f2
    expires: 2026-12-20
    reason: Păstrează probele originale ale aceluiași APK după schimbări exclusive ale modulului Web și respinge runtime-ul Android, scenariile ori proveniența schimbate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#legacyEvidenceAndSourceSelectionKeepTheirIndependentGuards
    paths:
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance-fixture.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
  - id: NATIVE-WEB-ADMISSION-COLLECTOR
    status: VERIFIED
    base: 1e078d06f4000d848675d87497302bad3052903d
    expires: 2026-12-20
    reason: Păstrează probele originale ale aceluiași APK după schimbări exclusive ale modulului Web și respinge runtime-ul Android, scenariile ori proveniența schimbate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#legacyEvidenceAndSourceSelectionKeepTheirIndependentGuards
    paths:
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance-fixture.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
```

</details>

<details>
<summary><strong>Meniuri comune și audit pe baza revizuită a colectorului</strong></summary>

```yaml
testChanges:
  - id: SHARED-MENU-AUDIT-BASE-MAIN
    status: VERIFIED
    base: 1e078d06f4000d848675d87497302bad3052903d
    expires: 2026-12-20
    reason: Leagă meniurile, aspectul istoricului, raportarea și lansatorul izolat de comparații reale pozitive și negative pe baza Git declarată.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedMenuHistoryComponentTest,BrowserExtentPublicationComponentTest,ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#historyTypographyAndDividersFollowTheNativePolicy
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#menuAdaptersKeepNativeLabelsOrderAndDispatch
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures
      negative:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#invalidStylesAreAtomicAndClearingRestoresTheBaseline
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#externalCaptureAndInvalidPngCannotBePublished
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#aPreparedCandidateCannotClaimPublicationOrInventASourceCommit
    paths:
      - .github/workflows/whist-components.yml
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
  - id: SHARED-MENU-AUDIT-BASE-RO
    status: VERIFIED
    base: 552d4389703219c9ee07bfb46102be17c5d3e6f2
    expires: 2026-12-20
    reason: Leagă meniurile, aspectul istoricului, raportarea și lansatorul izolat de comparații reale pozitive și negative pe baza Git declarată.
    proof: 'mvn -o -pl atf-tests -am -Dtest=SharedMenuHistoryComponentTest,BrowserExtentPublicationComponentTest,ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#historyTypographyAndDividersFollowTheNativePolicy
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#menuAdaptersKeepNativeLabelsOrderAndDispatch
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures
      negative:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#invalidStylesAreAtomicAndClearingRestoresTheBaseline
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#externalCaptureAndInvalidPngCannotBePublished
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#aPreparedCandidateCannotClaimPublicationOrInventASourceCommit
    paths:
      - .github/workflows/whist-components.yml
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
```

</details>

<details>
<summary><strong>Identitatea cu două componente și admiterea auditului legat de sursă</strong></summary>

```yaml
testChanges:
  - id: TWO-PART-RELEASE-AND-AUDIT
    status: VERIFIED
    base: 0020521d3793c90c5da53d9efb53c8ab03e35680
    expires: 2026-12-20
    reason: Păstrează ordonarea numerică cu două componente și cea istorică în publicare, reconstrucție, descărcare și proiecția locală; respinge sursa și raportul străine înaintea modificărilor GitHub.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseVersionComponentTest,ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredTwoPartReleaseConvention
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#releaseAdaptersAcceptTwoPartNamesAndRejectForeignAuditCommits
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#absentVersionCannotBecomeADownloadIdentity
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#aPreparedCandidateCannotClaimPublicationOrInventASourceCommit
    paths:
      - .github/workflows/whist-components.yml
      - atf-tests/src/main/java/atf/tests/distribution/ApkDownloadTarget.java
      - atf-tests/src/main/java/atf/tests/distribution/ReleaseVersion.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseCatalogPresentation.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseHandoffState.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/versioning/ReleaseVersionComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyRules.java
      - atf-tests/tools/check-release-artifacts.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/documentation-editions.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/github-release-journal.mjs
      - atf-tests/tools/github-release-retention.mjs
      - atf-tests/tools/local-release-sync.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/publication-audit.mjs
      - atf-tests/tools/publication-audit.test.mjs
      - atf-tests/tools/publish-github-release.mjs
      - atf-tests/tools/record-release-integrity.mjs
      - atf-tests/tools/release-documentation-provenance.mjs
      - atf-tests/tools/release-version.mjs
      - atf-tests/tools/release-version.test.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
      - config/release-platform-rag-policy.json
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Linkuri de produs adaptate limbii</strong></summary>

```yaml
testChanges:
  - id: BILINGUAL-GAME-SECTION
    status: VERIFIED
    base: df7d1954a0b4098f9678ed54acc911a57600adff
    expires: 2026-12-20
    reason: Citește limba configurată a documentației înaintea verificării secțiunii de produs; păstrează linkurile exacte APK și online și respinge adresele străine de publicare.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest,ReleasePresentationGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#theGameSectionHasOnlyTheDirectApkAndTheOnlineGame
      negative:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#rawRepositoryLinksAndAnotherVersionsAssetsAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
```

</details>


<details>
<summary><strong>Responsabilitatea pregătirii Maven și admiterea reluării</strong></summary>

```yaml
testChanges:
  - id: MAVEN-PREPARATION-BOUNDARY
    status: VERIFIED
    base: 08d0c425bba7ea9f58b5188612654d6b252a55ba
    expires: 2026-12-20
    reason: Separă admiterea outputurilor Maven de recuperarea snapshotului păstrând refuzul classpathurilor alterate, claselor schimbate și chitanțelor străine sau incomplete; păstrează selecția offline.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#componentResumeImportsOnlyVerifiedEvidenceFromTheInterruptedSnapshot
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - scripts/AtfComponentResume.ps1
      - scripts/AtfComponentMaven.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Responsabilitate independentă a colecțiilor ATF și reutilizarea dovezilor imuabile</strong></summary>

```yaml
testChanges:
  - id: RAG-ATF-COLLECTION-OWNERS
    status: VERIFIED
    base: 2da37aa6d962db58ef9954c5da96f44e09154ab6
    expires: 2026-12-20
    reason: Partiționează inventarele primare pozitive fără schimbarea identităților finale; izolează execuția editorială și a payload-ului, păstrează receipt-urile originale și respinge reetichetarea istorică, schimbările comune sau necunoscute și suitele falsificate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#documentationChangesReuseIndependentOriginalReceipts
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#sharedUnknownAndHistoricalInputsCannotHideAffectedCollections
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfAndroidComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfDocumentationComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfGithubComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfProvenanceComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/tools/atf-component-ownership.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/release-test-scope.mjs
      - config/atf-component-collections.json
      - config/atf-test-suites.json
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Catalogul actual și contractele de publicare în fixture-urile de guvernanță</strong></summary>

```yaml
testChanges:
  - id: RAG-CURRENT-GOVERNANCE-FIXTURES
    status: VERIFIED
    base: 2da37aa6d962db58ef9954c5da96f44e09154ab6
    expires: 2026-12-20
    reason: Determină indexul actual al rapoartelor din catalog, validează notele actuale cu validatorul publicării și copiază configurația declarată a responsabililor în fixture-urile izolate ale lansatoarelor, fără schimbarea dosarelor istorice.
    proof: 'mvn -o -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest,ReleasePresentationGovernanceTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#sealedReportIndexesStayOutsideOwnerProseAndLanguageRules
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#currentPublisherNotesUseTheCanonicalValidatorAndRetainTheAuditLink
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#governancePassesWithAnIsolatedRootAndThePinnedInputManifest
      negative:
        - atf.tests.governance.documentation.release.ReleasePresentationGovernanceTest#missingEvidenceNonBulletProseAndUnrecordedChangesAreRejected
        - atf.tests.governance.documentation.release.rag.scope.QualificationLauncherComponentTest#checkoutTmpStopsBothLaunchersBeforeStagingOrMaven
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
```

</details>

<details>
<summary><strong>Ghiduri editoriale în surse și payload-uri de fixture protejate</strong></summary>

```yaml
testChanges:
  - id: RAG-NONBUILD-DOCUMENTATION
    status: VERIFIED
    base: 2da37aa6d962db58ef9954c5da96f44e09154ab6
    expires: 2026-12-20
    reason: Păstrează ghidurile Markdown din rădăcinile sursei ca intrări editoriale, iar payload-urile de resurse, testele executabile și contractele de selecție a colecțiilor își păstrează controalele revizuite în stări Git reale.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#sourceReadmesRemainEditorialAcrossGitStates
      negative:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#markdownFixturesAndSelectionContractsRemainProtected
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
```

</details>

<details>
<summary><strong>Identitatea compilatorului și admiterea ieșirii Maven între rulări</strong></summary>

```yaml
testChanges:
  - id: RAG-MAVEN-COMPILER-REUSE
    status: VERIFIED
    base: d77e2444643082ad481a9d90608e1d78daff9c13
    expires: 2026-12-20
    reason: Separă datele editoriale de execuție de compilare, validează uneltele și fiecare ieșire din cache sub rezervare exclusivă și respinge sursele, dependențele, căile și receipt-urile alterate, fără a credita ieșirile reutilizate ca teste executate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#editorialChangesReuseVerifiedMavenCompilationAndKeepFreshExecutionInputs
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#compilerInventoriesKeepPayloadsAndRejectInvalidSourceIdentities
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-compiler-inputs.mjs
      - atf-tests/tools/component-compiler-inputs.test.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - scripts/AtfCompilerIdentity.ps1
      - scripts/AtfComponentMaven.ps1
      - scripts/AtfComponentMavenReuse.ps1
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Navigare către sursa canonică a bibliotecilor</strong></summary>

```yaml
testChanges:
  - id: J4-LIBRARY-SOURCE-NOTE-EN-20261122
    status: VERIFIED
    base: 65bb00dbcd555a9d6e9284d3088014e77be06795
    expires: 2026-12-22
    reason: Permite exclusiv nota cerută către sursa canonică în ghidurile directe ale bibliotecilor, păstrând controale negative pentru alte proiecte, rute greșite, exemple delimitate și alte documente.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=DocumentationPolicyGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,DocumentationStyleGovernanceTest,DocumentationProseGovernanceTest,DocumentationReadmeStructureGovernanceTest" "-Datf.governance.testChanges.baseRef=65bb00dbcd555a9d6e9284d3088014e77be06795" "-Dsurefire.failIfNoSpecifiedTests=false" test
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#canonicalLibrarySourceNotesAreNavigationInBothLanguages
      negative:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#librarySourceNoteCannotHideWrongPathsFencesOrExtraProjectText
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: J4-LIBRARY-SOURCE-NOTE-RO-20261122
    status: VERIFIED
    base: be23ba5416fe090807e34b73bc8bf3ed8e4f61ca
    expires: 2026-12-22
    reason: Permite exclusiv nota cerută către sursa canonică în ghidurile directe ale bibliotecilor, păstrând controale negative pentru alte proiecte, rute greșite, exemple delimitate și alte documente.
    proof: mvn -B -ntp -pl atf-tests -am "-Dtest=DocumentationPolicyGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,DocumentationStyleGovernanceTest,DocumentationProseGovernanceTest,DocumentationReadmeStructureGovernanceTest" "-Datf.governance.testChanges.baseRef=be23ba5416fe090807e34b73bc8bf3ed8e4f61ca" "-Dsurefire.failIfNoSpecifiedTests=false" test
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#canonicalLibrarySourceNotesAreNavigationInBothLanguages
      negative:
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#librarySourceNoteCannotHideWrongPathsFencesOrExtraProjectText
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
```

</details>

<details>
<summary><strong>Selectori statici de probă și matrice de testare legată de surse</strong></summary>

```yaml
testChanges:
  - id: RAG-STATIC-SELECTOR-ADMISSION
    status: VERIFIED
    base: 79434786cdc484924cad429ef8356681be9e596c
    expires: 2026-12-22
    reason: Admit unambiguous static component declarations before copying sources or caches and Maven, retain authoritative JUnit discovery, and govern the module-level testing map against live declarations.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeSelectorComponentTest,TestLayerGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeSelectorComponentTest#staticSourceDeclarationsAdmitWithoutLoadingApplicationClasses
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
      negative:
        - atf.tests.governance.source.changes.TestChangeSelectorComponentTest#dynamicAndAmbiguousDeclarationsFailBeforeProofExecution
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideCannotHideMissingDuplicateOrIncorrectLevels
    paths:
      - atf-tests/src/main/java/atf/tests/jvm/JavaSourceParser.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/main/java/atf/tests/testchange/selectors/SelectorSources.java
      - atf-tests/src/main/java/atf/tests/testchange/selectors/StaticProofSelectors.java
      - atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeGitFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeSelectorComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Limba documentației — metadatele ancorelor și proza vizibilă</strong></summary>

```yaml
testChanges:
  - id: J4-DOC-ANCHORS-EN-20261122
    status: VERIFIED
    base: 79434786cdc484924cad429ef8356681be9e596c
    expires: 2026-12-22
    reason: Exclude atributele ancorelor HTML din clasificarea limbii, păstrând verificarea etichetelor vizibile, prozei adiacente, exemplelor escapate și liniilor diagnostice originale.
    proof: mvn -B -ntp -pl atf-tests -am test "-Dtest=DocumentationLanguageComponentTest,DocumentationPolicyGovernanceTest,DocumentationReadmeStructureGovernanceTest" "-Datf.governance.testChanges.baseRef=79434786cdc484924cad429ef8356681be9e596c" "-Dsurefire.failIfNoSpecifiedTests=false"
    checks:
      positive:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#anchorAttributesRemainTechnicalDataInBothEditions
      negative:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#anchorMarkupCannotHideForeignVisibleTextOrItsLine
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationLanguageRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationLanguageComponentTest.java
  - id: J4-DOC-ANCHORS-RO-20261122
    status: VERIFIED
    base: b45ef6424a417375fe5cf92ed8e5da1935a392c2
    expires: 2026-12-22
    reason: Exclude atributele ancorelor HTML din clasificarea limbii, păstrând verificarea etichetelor vizibile, prozei adiacente, exemplelor escapate și liniilor diagnostice originale.
    proof: mvn -B -ntp -pl atf-tests -am test "-Dtest=DocumentationLanguageComponentTest,DocumentationPolicyGovernanceTest,DocumentationReadmeStructureGovernanceTest" "-Datf.governance.testChanges.baseRef=b45ef6424a417375fe5cf92ed8e5da1935a392c2" "-Dsurefire.failIfNoSpecifiedTests=false"
    checks:
      positive:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#anchorAttributesRemainTechnicalDataInBothEditions
      negative:
        - atf.tests.governance.documentation.language.DocumentationLanguageComponentTest#anchorMarkupCannotHideForeignVisibleTextOrItsLine
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationLanguageRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationLanguageComponentTest.java
```

</details>

<details>
<summary><strong>Continuarea editorială a probelor și admiterea browserului adaptiv</strong></summary>

```yaml
testChanges:
  - id: RAG-EDITORIAL-PROOF-CONTINUATION
    status: VERIFIED
    base: eab1603b30fa40c026bcc86ce1220854d8b91761
    expires: 2026-12-22
    reason: Preserve original proof identity across verified linear editorial descendants, reject executable or control changes, and keep the adaptive browser component entry points under explicit source review.
    proof: 'mvn -o -pl atf-tests -am -Dtest=TestChangeEditorialProofComponentTest,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeEditorialProofComponentTest#editorialDescendantsPreserveOriginalProofBytesAndExposeProvenance
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#dropdownAndScoreTypographyPreserveNativeFactsAndCommandBindings
      negative:
        - atf.tests.governance.source.changes.TestChangeEditorialProofComponentTest#executableInputsControlsAndRevertedCodeCannotReuseEditorialProofs
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/EditorialProofContinuation.java
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeAdmissionCli.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeControls.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeProof.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeEditorialProofComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/responsive-fixture.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - atf-ui-browser/tests/score-typography.test.mjs
      - atf-ui-browser/tests/surface-lifecycle.test.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/packaged-sanity.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Paginare lizibilă și desenarea stabilă a chenarelor</strong></summary>

```yaml
testChanges:
  - id: WEB-PAGING-PAINT
    status: VERIFIED
    base: e79c84cad19dd559bb6b70fe529196783f7bf318
    expires: 2026-12-23
    reason: Verify readable compact paging controls and preserve native-style seat rows, fitted ink, accessible facts and unchanged frame geometry across actor handoffs.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/seat-paint.test.mjs
      - atf-ui-browser/tests/turn-continuity.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Continuitatea tablei montate și calificarea browserului comun</strong></summary>

```yaml
testChanges:
  - id: WEB-MOUNTED-PACKAGE
    status: VERIFIED
    base: c4e49a7e3ec248678c5a0fc93fc417fd2f9a869f
    expires: 2026-12-23
    reason: Verify mounted board continuity, pending AutoGame intent, ranking spacing and available-height fitting, and portable exports of the same shared components.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/tests/automation-handoff.test.mjs
      - atf-ui-browser/tests/packaged-sanity.mjs
      - atf-ui-browser/tests/responsive-fixture.mjs
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/seat-paint.test.mjs
      - atf-ui-browser/tests/surface-lifecycle.test.mjs
      - atf-ui-browser/tests/turn-continuity.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Tranziții stabile ale mesei și închiderea clară a cititorului</strong></summary>

```yaml
testChanges:
  - id: WEB-TRANSITION-STABILITY
    status: VERIFIED
    base: bb3430825c04293d98ceaee30dfe4dd181c5faea
    expires: 2026-12-23
    reason: Verify retained headers and hand scroll, fresh menu callbacks, delayed layout isolation, explicit native-frame opt-in and Close distinct from Previous/Next.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/tests/layout-delivery.test.mjs
      - atf-ui-browser/tests/responsive-fixture.mjs
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/seat-paint.test.mjs
      - atf-ui-browser/tests/turn-continuity.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Cărți montate și responsabilitatea intrării la schimbarea fazelor</strong></summary>

```yaml
testChanges:
  - id: WEB-CARD-OWNERSHIP
    status: VERIFIED
    base: 06383795adfecdc8189cdcf000412d0403fbd207
    expires: 2026-12-23
    reason: Retain compatible hand and deposited faces, rebind exactly one delegated owner, invalidate font continuations before geometry and separate source-cache checks from native policy compilation.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#mountedCardsAndLayoutOwnersSurvivePhaseAndActorChanges
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/tests/asset-revision.test.mjs
      - atf-ui-browser/tests/hand-lifecycle.test.mjs
      - atf-ui-browser/tests/layout-delivery.test.mjs
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/seat-paint.test.mjs
      - atf-ui-browser/tests/turn-continuity.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Rezervarea intrinsecă a mesei și mâini consecutive stabile</strong></summary>

```yaml
testChanges:
  - id: WEB-INTRINSIC-FOOTPRINT
    status: VERIFIED
    base: c07a11a46e2c48a25272ea81de5f63797794538b
    expires: 2026-12-23
    reason: Keep fitted seat rows single-line, separate native viewport policy and minimum reservation from allocated scene size, and verify deposited-card boundaries without masking intentional fan recentering.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#mountedCardsAndLayoutOwnersSurvivePhaseAndActorChanges
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#surfaceLifecycleRejectsInvalidPagesAndCallbacksAfterDisposal
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/tests/layout-delivery.test.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/seat-measurements.test.mjs
      - atf-ui-browser/tests/table-continuity.mjs
      - atf-ui-browser/tests/table-continuity.test.mjs
      - atf-ui-browser/tests/table-height.test.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - config/atf-component-dependencies.json
```

</details>


<details>
<summary><strong>Depuneri ordonate în navigator și aserțiuni evaluate în raport</strong></summary>

```yaml
testChanges:
  - id: WEB-ORDERED-CHECKPOINTS
    status: VERIFIED
    base: 6cd3958315261c95218de7f724fdc4a7ad907960
    expires: 2026-12-23
    reason: Păstrează dovezile ordonate înainte/după depunere, aserțiunile individuale și distincția dintre acțiune și observație, refuzând intrările incomplete sau contradictorii fără rescrierea rapoartelor istorice.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#standardOverviewKeepsEnglishNarrativeAndScenarioOwnedCaptures
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#orderedStepsKeepEachActionBeforeAfterAndAssertionsInTheirOriginalOwner
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#individualDepositsKeepOrderedBeforeAfterComparisons
      negative:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#missingCaptureIsRejectedBeforeReportCreation
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#externalCaptureAndInvalidPngCannotBePublished
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#invalidLayerAndImageShapeDoNotCreatePartialReports
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#incompleteOrContradictoryStepEvidenceIsRejectedBeforePublication
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/table-checkpoints.mjs
      - atf-ui-browser/tests/table-checkpoints.test.mjs
      - atf-ui-browser/tests/table-continuity.mjs
      - config/atf-component-dependencies.json
```

</details>


<details>
<summary><strong>Ancore intrinseci și dosar Web portabil</strong></summary>

```yaml
testChanges:
  - id: WEB-HANDOFF-DOSSIER
    status: VERIFIED
    allowDelete: true
    base: 9cc19f7f16b1c09f6e5737ffee9a97e18a26e668
    expires: 2026-12-23
    reason: Izolează întinderea produsă de ancora inferioară moștenită în fixture-uri de componentă fără poze, păstrează un singur parcurs browser ilustrat și respinge inventarele de rapoarte corupte sau clasificate greșit.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest,WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#preparedAndLiveSeatsShareIntrinsicHeightWithoutBottomAnchorStretch
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#onlyTheExplicitTypedWebFolderIsAcceptedBesideAndroidVersions
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/web/WebReleaseDossierComponentTest.java
      - config/atf-component-dependencies.json
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfDocumentationComponentSuite.java
      - atf-ui-browser/src/main/web/index.html
      - atf-ui-browser/src/main/web/seat-presentation.mjs
      - atf-ui-browser/src/main/web/surface-fit.mjs
      - atf-ui-browser/src/main/web/table.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/responsive-surface.test.mjs
      - config/atf-component-collections.json
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/WebReleaseDossierComponentTest.java
      - atf-tests/tools/web-release-dossier.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - atf-ui-browser/tests/seat-handoff.test.mjs
```

</details>


<details>
<summary><strong>Contractul comun al distribuirilor legale și fazelor fiecărui loc</strong></summary>

```yaml
testChanges:
  - id: WEB-EVERY-SEAT-PHASES
    status: VERIFIED
    base: ae48475aaa6a6d52759f51597dcab73baa6ccbdd
    expires: 2026-12-23
    reason: Refolosește o singură matrice de politici native și Web pentru fiecare distribuire legală, actor și câștigător al colectării, cu regresii de ancore, mutații deliberate de deplasare și indici de audit echivalenți fără poze în componente.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest,WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#everySeatAndLegalDealShareOneNativeWebPhaseContract
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#preparedAndLiveSeatsShareIntrinsicHeightWithoutBottomAnchorStretch
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#sharedPhaseOracleRejectsEveryDisplacedOrMissingSeat
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/tools/web-release-dossier.test.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/seat-handoff.test.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - atf-ui-browser/tests/phase-contract.test.mjs
      - atf-ui-browser/tests/portable-contract.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/TablePhaseAdapters.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TablePhaseContract.java
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Proprietatea prezentării portabile și admiterea parcursurilor minimale</strong></summary>

```yaml
testChanges:
  - id: UI-THREE-MODULES
    status: VERIFIED
    base: 79056231f4264770968f7876ce7ac1704d2c8de9
    expires: 2026-12-23
    allowDelete: true
    reason: Mută clasele portabile neschimbate și identitățile componentelor la responsabili expliciți; păstrează bazele adaptoarelor și respinge observațiile incomplete, parcursurile lungi și testele unitare sau browser neprotejate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest,DocumentedModuleMapGovernanceTest,GradleAuditGovernanceTest,BrowserExtentPublicationComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#everySeatAndLegalDealShareOneNativeWebPhaseContract
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#portableMenuRolesPreserveBothAdapterBaselines
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#rootMapMatchesTheBuildDeclarations
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#fullDiffSeesCommittedStagedUnstagedUntrackedAndIgnoredTestPaths
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#sharedPhaseOracleRejectsEveryDisplacedOrMissingSeat
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#minimalFlowsReconcileHandsAndRejectMatricesOrExcessiveCaptures
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#passingTableFlowsCannotUnderstateTheirHandOrCaptureBudget
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#markdownFixturesAndSelectionContractsRemainProtected
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#explicitModuleLocationsRejectDuplicateAndEscapingAliases
    paths:
      - .github/workflows/whist-pages.yml
      - atf-test-android/src/test/java/atf/android/e2e/display/profile/ResponsiveDisplayProfile.java
      - atf-test-android/src/test/java/atf/android/e2e/display/profile/ResponsiveDisplayProfileComponentTest.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/factual/BuildModuleDeclarations.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMapGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/tools/visual-change-contracts.mjs
      - atf-ui-browser/Package-CardTableBrowser.ps1
      - atf-ui-browser/Prepare-WhistCatalog.ps1
      - atf-ui-browser/Start-CardTableBrowser.ps1
      - atf-ui-browser/Start-WhistBrowser.ps1
      - atf-ui-browser/build.gradle
      - atf-ui-browser/lib/browser-build-0.2.14.json
      - atf-ui-browser/lib/browser-build-0.2.15.json
      - atf-ui-browser/lib/browser-build.json
      - atf-ui-browser/pages/verify-card-adapter.mjs
      - atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGame.java
      - atf-ui-browser/src/main/web/index.html
      - atf-ui-browser/src/main/web/surface-fit.mjs
      - atf-ui-browser/src/main/web/table.mjs
      - atf-ui-browser/src/main/web/viewport.mjs
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/flow-budget.mjs
      - atf-ui-browser/tests/flow-budget.test.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/menu-history.test.mjs
      - atf-ui-browser/tests/menu-roles.test.mjs
      - atf-ui-browser/tests/portable-contract.mjs
      - atf-ui-browser/tests/ro/cardtable/contract/MenuTypographyContract.java
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-governance-policy.json
      - config/gradle-audit-collections.properties
      - config/release-platform-rag-policy.json
      - scripts/export-card-table-ui.ps1
      - scripts/run-component-suites.ps1
      - scripts/run-whist-responsive-sanity.ps1
      - whist-lab-app/app/achievement-catalog.gradle
      - whist-lab-app/app/build.gradle
      - whist-lab-app/app/src/main/achievement-rules/whist-achievements.yaml
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistAchievementCatalog.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistAchievementCodec.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistAchievementRepository.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistAchievementState.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistHandFacts.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/WhistMatchFacts.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementPresentation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/animation/TrickCollectionRequest.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/bidding/BidGridMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/bidding/HumanBidSelection.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/cards/CardFaceMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/cards/WhistCardFace.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/hand/HandLayoutMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/HighScoreCodec.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/HighScorePresentation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/HighScoreRepository.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/highscores/HighScores.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/localization/WhistUiText.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/GameCheckpointCodec.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/SavedNumbers.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryColumn.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryTable.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreRows.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/MatchSetup.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/TableLayoutMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/TrickCardMetrics.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/content/WhistTableContent.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/theme/TrumpTileStyle.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TablePhaseContract.java
      - whist-lab-app/atf-card-table-ui/build.gradle
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/animation/CollectionTarget.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/animation/TrickCollectionMotion.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/animation/TrickCollectionRun.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFace.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceInk.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardHighlight.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandCard.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandInput.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandLayoutMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/menu/HomeMenuContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/menu/TableMenuContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/profile/NameEdit.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryAppearance.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryGridMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/HistoryScrollSync.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreTableContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/ScoreTypography.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/screens/GameTitleLayout.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/screens/ScreenViews.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/seat/PlayerSeatMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/seat/SeatContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/seat/SeatFactLayout.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/seat/SeatTypography.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/PlayedCardContent.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/PlayedCardMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/PlayedCardStyle.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/ScoreGridStyle.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/TableGeometry.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/TableSeatLayout.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/TableSizing.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/TableViewportPolicy.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/theme/TableColors.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/turn/TurnPacing.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/boundary/UiLibraryBoundaryComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/cards/CardFaceInkComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/cards/CardHighlightComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/cards/CardTypographyComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/hand/HandInputTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/HomeMenuContentComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/profile/NameEditComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/HistoryGridComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreContentComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/screens/GameTitleLayoutComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/seat/SeatContentComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/seat/SeatFactLayoutComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/table/TablePresentationComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/turn/TurnPacingComponentTest.java
      - whist-lab-app/atf-card-table-ui/src/test/resources/card-typography.tsv
      - whist-lab-app/atf-card-table-ui/src/test/resources/hand-feedback.tsv
      - whist-lab-app/card-table-core/build.gradle
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/CollectionTarget.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/TrickCollectionMotion.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/TrickCollectionRun.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/cards/CardFace.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/cards/CardFaceInk.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/cards/CardFaceMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/cards/CardHighlight.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/hand/HandCard.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/hand/HandInput.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/hand/HandLayoutMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/HomeMenuContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/MenuTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/TableMenuContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/profile/NameEdit.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryAppearance.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryGridMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/HistoryScrollSync.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/ScoreTableContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/ScoreTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/screens/GameTitleLayout.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/seat/PlayerSeatMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/seat/SeatContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/seat/SeatFactLayout.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/seat/SeatTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/PlayedCardContent.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/PlayedCardMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/PlayedCardStyle.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/ScoreGridStyle.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableGeometry.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableSeatLayout.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableSizing.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableViewportPolicy.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/theme/TableColors.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/turn/TurnPacing.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/boundary/PortableSurfaceComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/cards/CardFaceInkComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/cards/CardHighlightComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/cards/CardTypographyComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandInputTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/menu/HomeMenuContentComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/menu/TableMenuContentComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/profile/NameEditComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/HistoryAppearanceComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/HistoryGridComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/ScoreContentComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/screens/GameTitleLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/seat/SeatContentComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/seat/SeatFactLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/table/TablePresentationComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/turn/TurnPacingComponentTest.java
      - whist-lab-app/card-table-core/src/test/resources/card-typography.tsv
      - whist-lab-app/card-table-core/src/test/resources/hand-feedback.tsv
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/SurfaceContinuity.java
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/SurfaceObservation.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/testing/SurfaceObservationTest.java
      - whist-lab-app/gradle/component-audit.gradle
      - whist-lab-app/settings.gradle
      - whist-lab-app/whist-presentation/achievement-catalog.gradle
      - whist-lab-app/whist-presentation/build.gradle
      - whist-lab-app/whist-presentation/src/main/achievement-rules/whist-achievements.yaml
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementCatalog.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementCodec.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementRepository.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementState.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistHandFacts.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistMatchFacts.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/presentation/WhistAchievementPresentation.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/animation/TrickCollectionRequest.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/BidGridMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/HumanBidSelection.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/cards/CardFaceMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/cards/WhistCardFace.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/hand/HandLayoutMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScoreCodec.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScorePresentation.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScoreRepository.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/highscores/HighScores.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/localization/WhistUiText.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/persistence/GameCheckpointCodec.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/persistence/SavedNumbers.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreHistoryColumn.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreHistoryTable.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/score/ScoreRows.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/screens/MatchSetup.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TableLayoutMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TrickCardMetrics.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/content/WhistTableContent.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/TrumpTileStyle.java
```

</details>

<details>
<summary><strong>Versiunea Android pentru prezentarea comună</strong></summary>

```yaml
testChanges:
  - id: WHIST-024-DELIVERY-VERSION
    status: VERIFIED
    base: d99ab5071b7a8a285ca055fc5938485f19a03aa4
    expires: 2026-12-23
    reason: Increment the Android delivery identity for the extracted shared presentation modules without changing test selection, task filters or runtime rules.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseVersionComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#absentVersionCannotBecomeADownloadIdentity
    paths:
      - whist-lab-app/app/build.gradle
```

</details>
<details>
<summary><strong>Geometrie mobilă fracționară și admiterea proprietarilor extrași</strong></summary>

```yaml
testChanges:
  - id: WHIST-024-MOBILE-GEOMETRY-ADMISSION
    status: VERIFIED
    base: b4da7a1f867f77b857a07ad17fd35c961f174aef
    expires: 2026-12-23
    reason: Normalize fractional mobile CSS height before integer layout, preserve invalid-input rejection, reconcile extracted source owners and historical visual aliases, and readmit only identical native builds after verification maintenance.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest,ReleaseRagPlatformGovernanceTest,NativeSourceProvenanceComponentTest,VisualContractScopeComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#preparedAndLiveSeatsShareIntrinsicHeightWithoutBottomAnchorStretch
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#everyDeclaredApplicationAndSharedUiCollectionIsIncludedInReleaseExtentAndRag
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#theRealPlannerBindsPinnedBytesAndKeepsUnavailableProofsConservative
      negative:
        - atf.tests.governance.documentation.release.rag.scope.VisualContractScopeComponentTest#unprovenContractsKeepEveryNativeFlow
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/visual-change-contracts.mjs
      - atf-tests/tools/visual-contracts.test.mjs
      - atf-ui-browser/src/main/web/index.html
      - atf-ui-browser/src/main/web/surface-fit.mjs
      - atf-ui-browser/src/main/web/table.mjs
      - atf-ui-browser/tests/layout-delivery.test.mjs
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Inputuri limitate pentru auditul proiecțiilor Whist</strong></summary>

```yaml
testChanges:
  - id: WHIST-024-PROJECTION-AUDIT-INPUTS
    status: VERIFIED
    base: d43a8576d3a9c850302194769178411f1c4933c9
    expires: 2026-12-23
    reason: Refactorizează inputurile matricii proiecțiilor Whist, păstrând cele patru identități și toate perechile exhaustive; verifică independent populația și păstrează contextul exact al primului eșec. Verifică nivelurile și admiterea conservatoare a dependențelor; execută separat cazurile Gradle modificate. Verifică separat rolurile suplimentare și indexul opțional de referințe pe dosarul real și cu fixture-uri negative.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GradleAuditGovernanceTest,AtfCollectionOwnershipComponentTest,WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - atf-tests/tools/web-release-dossier.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/content/WhistTableContentComponentTest.java
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Inputurile matricilor de geometrie și istoric</strong></summary>

```yaml
testChanges:
  - id: WHIST-0241-MATRIX-INPUTS
    status: VERIFIED
    base: d7f3a384248ddfab0b1531072a4361f15f20eb40
    expires: 2026-12-23
    reason: Păstrează fiecare pereche de geometrie și istoric, invariant condițional, mână reală și reluare JSON, agregând inputurile reușite cu populație verificată independent și context precis la prima nepotrivire; pregătește identitatea următorului APK de mentenanță.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GradleAuditGovernanceTest,AtfCollectionOwnershipComponentTest,ReleaseVersionComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#absentVersionCannotBecomeADownloadIdentity
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryTableComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/app/build.gradle
      - config/atf-component-dependencies.json
```

</details>

<details>
<summary><strong>Matrice limitate și controale noi pentru probe</strong></summary>

```yaml
testChanges:
  - id: WHIST-0242-MATRIX-COMPILER
    status: VERIFIED
    base: 7db8d301596e32384f5d7940a41654ee2fadf552
    expires: 2026-12-23
    reason: Păstrează buclele matricilor, oracolele originale și populațiile independente, limitând intrările pentru înregistrări, raster, geometrie fină și animație. Include testele raster în responsabilul primar al istoricului, fără raportare dublată. Separă reutilizarea compilării Maven admise de execuția nouă a probelor, inclusiv eșecul, ieșirea incompletă și bytecode-ul alterat. Pregătește un APK de mentenanță cu jocul și afișarea neschimbate.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GradleAuditGovernanceTest,ComponentEvidenceScopeComponentTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#borrowedCompilerDoesNotCacheControlExecution
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#tamperedCompilerCannotQualifyProofGeneration
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#failedControlsCannotPromoteAProof
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - scripts/run-component-suites.ps1
      - whist-lab-app/app/build.gradle
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryRaster.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryViewportRaster.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/HistoryRasterAudit.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryCumulativeComponentTest.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryPhoneRasterComponentTest.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryRecoveryRasterComponentTest.java
      - whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/ScoreHistoryResponsiveRasterComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionMotionComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionRequestComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionResizeComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/animation/TrickCollectionRunComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/AutoGameBidActionComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/CompletedTrickOwnershipComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryCheckpointTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryGridMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistorySeriesComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryTableComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/award/SeriesPointsFrameComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableSeatOrderComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/gradle/app-component-collections.gradle
```

</details>

<details>
<summary><strong>Sanity pereche și producători de rapoarte calificați</strong></summary>

```yaml
testChanges:
  - id: WHIST-PAIRED-PRODUCER-20261124
    status: VERIFIED
    base: 95d0bab317302507d12c2bab47450e168af20dd3
    expires: 2026-12-24
    reason: Folosim o intenție comună APK/Web, păstrăm fiecare checkpoint semantic cu capturi limitate, inventariem rendererii, menținem eșecurile și identitățile parametrice originale și refuzăm calificarea bazată numai pe totaluri.
    proof: 'mvn -o -pl atf-tests -am -Dtest=PairedSanityComponentTest,AndroidComponentReportContractTest,BrowserExtentPublicationComponentTest,ReportProducerInventoryComponentTest,AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,PackageCohesionGovernanceTest,AtfCollectionOwnershipComponentTest,HtmlInvocationIntegrityComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.journal.PairedSanityComponentTest#sharedPlanExecutesTheSameRolesInBothAdaptersAndPreservesFailure
        - atf.android.e2e.support.journal.PairedSanityComponentTest#nativeSemanticStepsAndFourCapturesSurviveReplayAndDetachedPublication
        - atf.android.component.AndroidComponentReportContractTest#bothRenderersRetainOutcomesInvocationsAndOriginalComparisons
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#pairedSanityPublishesEverySemanticRoleAndItsOwnFourImages
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#everyRendererBoundaryHasAnExplicitOwnerAndExistingQualification
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.android.e2e.support.journal.PairedSanityComponentTest#missingExtraOrReorderedEvidenceIsRejectedBeforeChangingTheJournal
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#passingTableFlowsCannotUnderstateTheirHandOrCaptureBudget
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#incompleteOrContradictoryStepEvidenceIsRejectedBeforePublication
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#missingDuplicateOrMisclassifiedProducersAndLostContractsAreRejected
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#legacyAggregateCannotQualifyMissingOriginalComparisons
        - atf.tests.governance.documentation.release.integrity.html.HtmlInvocationIntegrityComponentTest#missingComparisonsFailureSkipAndMissingFixtureCannotQualify
    paths:
      - atf-test-android/src/main/java/atf/android/evidence/flow/UiSanityPlan.java
      - atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/autogame/AutoGameReleaseScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidContext.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseBidE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisher.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/AndroidUiFlowEvidence.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/WhistLabScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/AndroidUiFlowJournal.java
      - atf-test-android/src/test/java/atf/android/e2e/support/journal/PairedSanityComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/replay/CapturedAndroidFlow.java
      - atf-test-android/src/test/java/atf/android/evidence/flow/UiSanityPlanUnitTest.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/CombinedAcceptanceReport.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/reporting/ReportProducerInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/flow-budget.mjs
      - atf-ui-browser/tests/flow-budget.test.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - atf-ui-browser/tests/sanity-plan.mjs
      - atf-ui-browser/tests/sanity-plan.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - config/report-producers.json
      - config/table-sanity-plan.json
```

</details>

<details>
<summary><strong>Rapoarte detașate și recuperarea stocării native</strong></summary>

```yaml
testChanges:
  - id: P1-DETACHED-STORAGE
    status: VERIFIED
    base: 57a161faf4414207629c6819d3c2a0154de3fe5c
    expires: 2026-12-24
    reason: Păstrați octeții și comparațiile originale fără dependențe auxiliare; verificați fazele stocării native, erorile explicite de corupere, izolarea profilului și restaurarea pachetului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=StandaloneReportContractComponentTest,DetachedReviewComponentTest,HtmlInvocationIntegrityComponentTest,NativeStoragePlanComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,GradleAuditGovernanceTest,AndroidJavaApiGovernanceTest,ReportProducerInventoryComponentTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.autonomy.StandaloneReportContractComponentTest#detachedBytesRemainAuditableWithoutTheirFormerDirectory
        - atf.tests.reporting.autonomy.DetachedReviewComponentTest#producerInventoryAndOfflineObservationsRejectMissingOrForeignQualification
        - atf.tests.governance.documentation.release.integrity.html.HtmlInvocationIntegrityComponentTest#aPassingOwnedReceiptMatchesItsActualRowsAndCannotBeCountedTwice
        - atf.tests.governance.documentation.release.integrity.html.HtmlInvocationIntegrityComponentTest#currentAtfExtentReceiptsQualifyWithoutDuplicateJunitXml
        - atf.tests.governance.documentation.release.integrity.html.HtmlInvocationIntegrityComponentTest#modernQualificationRefusesMissingHtmlGroupsAndDuplicateXmlReporting
        - atf.android.component.storage.NativeStoragePlanComponentTest#orderedNativeReceiptPreservesFailuresAndRejectsLostForeignOrContradictoryCases
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
      negative:
        - atf.tests.reporting.autonomy.StandaloneReportContractComponentTest#alteredMissingAndUnsealedArtifactsCannotBeAdmitted
        - atf.tests.reporting.autonomy.StandaloneReportContractComponentTest#aFreshHashCannotAuthorizeExternalOrBrokenEvidence
        - atf.tests.governance.documentation.release.integrity.html.HtmlInvocationIntegrityComponentTest#anExternalEvidenceAttachmentCannotQualifyAnOtherwisePassingReceipt
    paths:
      - atf-test-android/src/test/java/atf/android/component/storage/NativeStoragePlanComponentTest.java
      - atf-test-android/tools/native-storage-contract.mjs
      - atf-test-android/tools/native-storage-contract.test.mjs
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/html/HtmlInvocationIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/html/HtmlInvocationIntegrityComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/report-autonomy.mjs
      - atf-tests/tools/report-autonomy.test.mjs
      - atf-ui-browser/tests/review-detached-reports.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - config/native-storage-components.json
      - scripts/run-native-storage-components.ps1
      - whist-lab-app/app/build.gradle
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/NativeStorageChecks.java
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/NativeStorageRecovery.java
      - whist-lab-app/app/src/androidTest/java/ro/whistlab/app/persistence/nativecomponent/StorageRecoveryInstrumentation.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/MainActivity.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/CheckpointPreferenceIntegrity.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/persistence/GameSessionStore.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/persistence/CheckpointPreferenceIntegrityComponentTest.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/localization/WhistUiText.java
```

</details>

<details>
<summary><strong>Împrumut calificat al compilării și diagnostic Browser separat</strong></summary>

```yaml
testChanges:
  - id: RAG-COMPILER-BROWSER-COHESION
    status: VERIFIED
    allowDelete: true
    base: 19929344b76cfbeee3bf810193469ef4393949fa
    expires: 2026-12-24
    reason: Admiteți pointerele moderne și vechi printr-un contract legat de context; păstrați sigiliile, rezervările, controalele noi și refuzul observabil. Separați selecția Browser, ciclul de viață, scenariile și rezultatele fără eliminări de cazuri ori schimbări de joc.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserRunnerComponentTest,WhistBrowserChecksComponentTest,ComponentEvidenceScopeComponentTest,QualifiedCatalogContextComponentTest,WhistSurfaceAdapterComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,TestChangeReviewComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.browser.runner.BrowserRunnerComponentTest#ownedLifecyclePreservesOrderingMutedHeadlessOptionsAndResultSchema
        - atf.tests.browser.runner.WhistBrowserChecksComponentTest#everyDiagnosticSelectionRetainsItsOrderedCaseIdentitiesAndViewports
        - atf.tests.browser.runner.WhistBrowserChecksComponentTest#offlineComponentsAndStandaloneDiagnosticsUseTheSamePinnedClientWithoutBundledBrowsers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#modernCompilerPointersAndLegacyInputsPreserveSealsAndExplicitRefusals
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#changedCatalogKeepsCompilerIdentityAndExecutesControlsWithFreshContext
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#borrowedCompilerDoesNotCacheControlExecution
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#gradleOnlyChangesReuseCompilationWithoutReusingControlVerdicts
        - atf.tests.governance.documentation.release.rag.scope.context.QualifiedCatalogContextComponentTest#sourceAndCatalogIdentitySurvivesRestartWithoutRelabelingHistoricalReports
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#deliveredSiteModulesAndFontsAreAdmittedBeforeBrowserStartup
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
      negative:
        - atf.tests.browser.runner.BrowserRunnerComponentTest#failedCaptureBodyAndCleanupCannotMaskTheOriginalOrHideTheNextCase
        - atf.tests.browser.runner.BrowserRunnerComponentTest#launchAndShutdownFailuresPreserveThePrimaryCauseAndCloseOnlyOwnedResources
        - atf.tests.browser.runner.BrowserRunnerComponentTest#earlyContextFailuresAndJavascriptErrorsCannotBecomePassingCases
        - atf.tests.browser.runner.WhistBrowserChecksComponentTest#invalidSelectionsDuplicateOwnersAndInterruptedFlowsCannotInventSuccessfulCases
        - atf.tests.browser.runner.WhistBrowserChecksComponentTest#aClosedWriterCannotCreditLaterRowsOrRewritePublishedEvidence
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#failedControlsCannotPromoteAProof
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#incompleteControlsCannotPromoteAProof
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#tamperedCompilerCannotQualifyProofGeneration
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#theSharedCompilerWorkspaceContractRequiresAReviewedControl
    paths:
      - atf-tests/pom.xml
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/browser/runner/BrowserRunnerComponentTest.java
      - atf-tests/src/test/java/atf/tests/browser/runner/BrowserSessionFixture.java
      - atf-tests/src/test/java/atf/tests/browser/runner/WhistBrowserChecksComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/BrowserAcceptanceSession.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/BrowserCheckResults.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/BrowserCheckSupport.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/StaticSiteHost.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/WhistBrowserCardScenarios.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/WhistBrowserChecks.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/WhistBrowserLayoutScenarios.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/WhistBrowserTableScenarios.java
      - atf-ui-browser/tests/BrowserUi.java
      - atf-ui-browser/tests/ro/cardtable/testing/browser/StaticSiteHost.java
      - atf-ui-browser/tests/Run-BrowserUi.ps1
      - atf-ui-browser/tests/static-host.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/atf-governance-policy.json
      - scripts/AtfComponentMavenReuse.ps1
      - scripts/AtfComponentResume.ps1
      - scripts/AtfComponentWorkspace.ps1
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Reluarea invocărilor legată de sursă și terminologia engleză revizuită</strong></summary>

```yaml
testChanges:
  - id: RAG-INVOCATION-RECOVERY-TERMINOLOGY
    status: VERIFIED
    base: a1dfdbf9dd1afe9adbe9659201c4863e73f12d10
    expires: 2026-12-24
    reason: Păstrează comparațiile originale trecute prin fișiere neutre de captură, admite identitățile JUnit curente și rerulează numai invocările nerezolvate. Păstrează reluările eșuate, sigiliile sursei și rapoartelor, Extent autonom, indecșii relativi și textul tehnic literal.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ReleaseRagProvenanceComponentTest,InvocationRecoveryComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,DocumentationTerminologyComponentTest,DocumentationGovernanceCliComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#successfulOwnerReusePreservesItsOriginalSealedAttemptArtifacts
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
      negative:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#aFailedRetryStaysFailedUntilOnlyItsRemainingIdentitiesPass
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#currentSuiteDiscoveryRefusesMissingAndForeignOriginalIdentities
        - atf.tests.governance.documentation.language.DocumentationTerminologyComponentTest#domainTermsRetainMeaningWithoutRejectingCodeOrExceptionTerminology
        - atf.tests.governance.documentation.cli.DocumentationGovernanceCliComponentTest#translationArtifactsHaveTheSameFullAndSelectedDiagnostics
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#recoveredComponentAttemptsMustRemainDeclaredSealedAndReadable
    paths:
      - atf-tests/tools/component-recovery-artifacts.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java
      - atf-test-android/src/main/java/atf/android/evidence/component/snapshot/CapturedInvocation.java
      - atf-test-android/src/main/java/atf/android/evidence/component/snapshot/ComponentCaptureJournal.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationTerminologyRules.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentExecutionListener.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCaptureUnitTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/language/DocumentationTerminologyComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Responsabilitatea probelor de licitație și domeniul executabil de o carte</strong></summary>

```yaml
testChanges:
  - id: AI-BID-EVIDENCE-DOMAIN
    status: VERIFIED
    base: 3e071bba4d2123ad355d0e57b9e39c741d1af4de
    expires: 2026-12-24
    reason: Păstrează ordinea actualizărilor numerice și fațada publică a probelor de licitație, refuză probe invalide și păstrează deciziile sursei fixate, semințele, bugetul și anularea. Compară domeniul YAML de o carte cu intrarea și condiționarea runtime, inclusiv câmpuri omise sau inversate.
    proof: "mvn -o -pl atf-tests -am -Dtest=BidEvidenceComponentTest,OneCardDomainComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.ai.BidEvidenceComponentTest#weightedEstimatesRetainIndependentArithmeticAndFacadeCompatibility
        - atf.android.ai.BidEvidenceComponentTest#stoppingKeepsTheMinimumEffectivePopulationAndPairedVariance
        - atf.android.ai.BidEvidenceComponentTest#frozenBidOutputsSeedsAndWorkOrderRemainByteIdentical
        - atf.android.ai.BidEvidenceComponentTest#independentDecisionsKeepCancellationAndWorkBudgetOwnership
        - atf.android.ai.OneCardDomainComponentTest#theManifestMatchesTheRuntimeDomainAndKeepsItsSetsImmutable
        - atf.android.ai.OneCardDomainComponentTest#everyModeTableSizeAndPublicShapeKeepsEntrySeparateFromConditioning
        - atf.android.ai.OneCardDomainComponentTest#unsupportedTablesModesAndMissingTrumpKeepTheOriginalFallback
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.android.ai.BidEvidenceComponentTest#invalidWeightsAndUtilitiesCannotClaimCompletedEvidence
        - atf.android.ai.OneCardDomainComponentTest#missingOrReversedDomainFieldsFailInsteadOfSilentlyChangingTheContract
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - atf-test-android/pom.xml
      - atf-test-android/src/test/java/atf/android/ai/AiBidFixtures.java
      - atf-test-android/src/test/java/atf/android/ai/BidEvidenceComponentTest.java
      - atf-test-android/src/test/java/atf/android/ai/OneCardDomainComponentTest.java
      - atf-test-android/src/test/resources/ai/bid-evidence-baseline.tsv
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/MonteCarloAi.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/OneCardBidBelief.java
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/engine/inference/BidSampleEvidence.java
      - config/whist-play-objectives.yaml
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Acțiuni semantice de meniu și politica timpurie a checkpoint-urilor</strong></summary>

```yaml
testChanges:
  - id: UI-ACTION-CHECKPOINT-POLICY
    status: VERIFIED
    base: 47c07656cf806c6696467a8ba83c8fca4b4dbe1a
    expires: 2026-12-24
    reason: Unificați rolurile comenzilor și acțiunilor secundare între meniuri, setări și scor; păstrați comenzile, etichetele complete și zonele de apăsare. Admiteți sumarele checkpoint-urilor prin politica publică Reporting capturată înaintea schimbării jurnalului ori proprietarului acțiunilor; refuzați depășirile istorice la publicare și păstrați valorile Unicode originale și semantica reîncercării.
    proof: "mvn -o -pl atf-tests -am -Dtest=SharedMenuHistoryComponentTest,SharedPresentationComponentTest,AndroidUiFlowTraceTest,AndroidUiFlowReportPublisherTest,AndroidUiFlowCheckpointComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#semanticActionTypographyMatchesHomeSetupAndScoreWithoutChangingCommands
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
        - atf.android.e2e.support.AndroidUiFlowTraceTest#assertionsKeepCheckpointOrderContextAndVerdicts
        - atf.android.e2e.support.AndroidUiFlowTraceTest#liveCaptureKeepsItsPublicPolicyWhileLegacyReplayUsesPublicationPolicy
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#livePublicationUsesTheSamePublicPolicyAsCheckpointAdmission
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.android.e2e.support.AndroidUiFlowTraceTest#overlongAssertionIsRejectedBeforeOwnershipAndJournalChange
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesAssertionValuesThatWouldBeTruncatedInExtent
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#failedJournalWriteRollsBackOnlyTheUncommittedCheckpointAndRetriesOnce
        - atf.android.e2e.support.journal.AndroidUiFlowCheckpointComponentTest#timingFailureAfterReplacementCannotRollBackCommittedEvidence
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreActionsRejectStaleRolesClippingAndRepeatedScaling
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisher.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTrace.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowTraceTest.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/AndroidUiFlowEvidence.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/CheckpointAssertionPolicy.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-ui-browser/src/main/web/table.css
      - atf-ui-browser/src/main/web/table.mjs
      - atf-ui-browser/tests/action-typography.test.mjs
      - atf-ui-browser/tests/fixtures.mjs
      - atf-ui-browser/tests/score-presentation.mjs
      - atf-ui-browser/tests/shared-presentation.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/ScoreScreens.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/SetupScreen.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/screens/ScreenViews.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/ActionTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/MenuTypography.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/score/ScoreTypography.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/score/ScoreTypographyComponentTest.java
```

</details>

<details>
<summary><strong>Stabilitatea termenelor proceselor și costul pereche al inspecției sintactice</strong></summary>

```yaml
testChanges:
  - id: GOV-PROCESS-PARSER-MEASUREMENT
    status: VERIFIED
    base: 0f63cef42900a5c0df278c966de206fe8adf1a62
    expires: 2026-12-24
    reason: Separați expirarea controlată a proceselor de pregătirea fixture-urilor și limitele de protecție fără schimbarea semanticii publice a transportului. Măsurați parsarea sintactică de producție și cu căi implicite JDK pe un inventar de surse înghețat, cu ordine pereche și amprente AST identice; păstrați controalele independente pentru adnotări, ambiguitate, sintaxă și ciclu de viață, fără prag de viteză.
    proof: "mvn -o -pl atf-tests -am -Dtest=CommandProcessComponentTest,TestLayerSyntaxTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.process.CommandProcessComponentTest#separatesBinaryOutputAndKeepsNonzeroExit
        - atf.android.process.CommandProcessComponentTest#drainsBothFullPipesWithoutDeadlock
        - atf.android.process.CommandProcessComponentTest#mergedOutputUsesTheSameDeadline
        - atf.android.process.CommandProcessComponentTest#completionBeforeTheDeadlineKeepsBothOutputsAndTheExitCode
        - atf.android.process.CommandProcessComponentTest#interruptionKillsTheOwnedProcessAndKeepsTheInterruptFlag
        - atf.tests.governance.source.TestLayerSyntaxTest#syntaxInspectionCostUsesOneFrozenInventoryAndPreservesAstAcrossOptions
        - atf.tests.governance.source.TestLayerSyntaxTest#everyTopLevelExecutableKeepsItsOwnLayer
        - atf.tests.governance.source.TestLayerSyntaxTest#qualifiedAndInlineMethodAnnotationsIdentifyAnExecutableClass
        - atf.tests.governance.source.TestLayerSyntaxTest#annotationsBetweenModifiersBelongToTheDeclaredType
        - atf.tests.governance.source.TestLayerSyntaxTest#fixtureMethodsCannotTurnAnEnclosingHelperIntoAnExecutable
        - atf.tests.governance.source.TestLayerSyntaxTest#anIdentifierContainingInterfaceIsStillAConcreteClass
        - atf.tests.governance.source.TestLayerSyntaxTest#annotationDiscoveryIgnoresExamplesAndKeepsTheRealDeclaration
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.source.TestLayerGovernanceTest#theGuideMapsEveryGovernedSourceModuleWithoutClaimingBinarySourceSuites
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
      negative:
        - atf.android.process.CommandProcessComponentTest#aLateProcessStartIsBoundedAndItsEventualProcessIsCleaned
        - atf.android.process.CommandProcessComponentTest#blockedDrainCannotTurnProcessExitIntoAnUnboundedJoin
        - atf.android.process.CommandProcessComponentTest#readFailureIsNotSilentlyReportedAsSuccessAndCleanupCannotMaskIt
        - atf.android.process.CommandProcessComponentTest#aBlockedStdoutDoesNotHideTheOriginalStderrFailure
        - atf.android.process.CommandProcessComponentTest#startFailureKeepsTheOriginalCauseWithoutAClockRace
        - atf.android.process.CommandProcessComponentTest#timedOutTreeKillsDescendantHoldingThePipeAfterParentExit
        - atf.tests.governance.source.TestLayerSyntaxTest#parserOwnershipSurvivesASyntaxErrorAndEndsAtClose
        - atf.tests.governance.source.TestLayerSyntaxTest#wildcardImportsResolveOnlyAnUnambiguousComposedAnnotation
        - atf.tests.governance.source.TestLayerSyntaxTest#syntaxErrorsCannotBecomeSuccessfulEmptyDiscovery
        - atf.tests.governance.source.TestLayerSyntaxTest#parserCostProbeRejectsAmbiguousInputsAndMalformedSources
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
    paths:
      - atf-test-android/src/main/java/atf/android/process/CommandProcess.java
      - atf-test-android/src/test/java/atf/android/process/CommandProcessComponentTest.java
      - atf-test-android/src/test/java/atf/android/process/ProcessFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/ParserCostProbe.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerSyntaxTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Recuperarea invocărilor unei probe statice pe aceeași revizie calificată</strong></summary>

```yaml
testChanges:
  - id: RAG-STATIC-PROOF-RECOVERY
    status: VERIFIED
    base: ed9473ee05bd6780a6dce6da86e262533570ca79
    expires: 2026-12-24
    reason: Păstrează comparațiile originale trecute și reia numai invocările statice nerezolvate pe aceeași revizie Git, selectori, context sursă/catalog, sigiliu al octeților compilați și toolchain. Menține încercările originale eșuate imuabile, refuză intrări alterate sau străine și păstrează controalele independente ale recuperării responsabililor primari și ale populației Extent finale.
    proof: "mvn -o -pl atf-tests -am -Dtest=StaticProofRecoveryComponentTest,InvocationRecoveryComponentTest,ComponentEvidenceScopeComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest,TestChangeProofComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.execution.proofs.StaticProofRecoveryComponentTest#failedProofRetriesOnlyItsFailedBodyAndRetainsOriginalComparisons
        - atf.tests.execution.proofs.StaticProofRecoveryComponentTest#interruptionResumesOnlyMissingBodiesFromTheKnownStaticPopulation
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#staticProofResumeKeepsItsOriginalControlAndVerifiedCompilation
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.execution.proofs.StaticProofRecoveryComponentTest#unresolvedRootCauseRemainsAFailedProof
        - atf.tests.execution.proofs.StaticProofRecoveryComponentTest#foreignReviewSelectionCompilerOrToolchainCannotReuseAProof
        - atf.tests.execution.proofs.StaticProofRecoveryComponentTest#alteredCapturesAndOriginalReportsCannotAuthorizeReuse
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofFromAnotherCommitCannotBeReused
        - atf.tests.governance.source.changes.TestChangeProofComponentTest#proofWithoutPassingNegativeControlIsRefused
    paths:
      - atf-tests/src/test/java/atf/tests/execution/proofs/ProofRecoveryFixture.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofRun.java
      - atf-tests/src/test/java/atf/tests/execution/proofs/StaticProofSelectors.java
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeProofExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - scripts/run-component-suites.ps1
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Identitatea release-ului pentru îmbunătățirea calificată a procesului</strong></summary>

```yaml
testChanges:
  - id: RELEASE-0-25-0-IDENTITY
    status: VERIFIED
    base: d8f48628e19533ea466a5a9001d5072aac2b7987
    expires: 2026-12-24
    reason: Avansează metadatele versiunii Android după calificarea recuperării probelor statice, fără schimbarea execuției aplicației. Păstrează verificările independente ale incrementului după risc și identitatea release-ului legată de sursă.
    proof: "mvn -o -pl atf-tests -am -Dtest=ReleaseVersionComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Implementare în engleză și calificare limitată a lansatoarelor</strong></summary>

```yaml
testChanges:
  - id: GOV-EN-LAUNCHER-COST
    status: VERIFIED
    base: 9dc7455729b8ef111e7598f7787e911dd71d1100
    expires: 2026-12-24
    reason: Impuneți abaterile revizuite ale limbii engleze din implementare, independent de datele localizate și edițiile documentare. Păstrați refuzurile și cauzele originale ale lansatoarelor, diagnosticele limitate ale proceselor copil înaintea curățării, eliminați lansările duplicate de admitere a compilării și mențineți matricile pure în stratul unitar.
    proof: "mvn -o -pl atf-tests -am -Dtest=SourceLanguageComponentTest,SourceLanguageGovernanceTest,LauncherFixtureComponentTest,ComponentEvidenceScopeComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest,TestLayerGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest,ReleaseRagProvenanceComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.language.SourceLanguageComponentTest#acceptsLocalizedDataWithOneOwnedPopulation
        - atf.tests.governance.source.language.SourceLanguageGovernanceTest#implementationCommentsAndDiagnosticsUseEnglish
        - atf.tests.governance.documentation.release.rag.scope.launcher.LauncherFixtureComponentTest#completedChildrenRetainIndependentTimingsAndResourceIdentity
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#modernCompilerPointersAndLegacyInputsPreserveSealsAndExplicitRefusals
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#borrowedCompilerDoesNotCacheControlExecution
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#staticProofResumeKeepsItsOriginalControlAndVerifiedCompilation
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
        - atf.tests.governance.source.TestLayerGovernanceTest#executableMavenClassesHaveOneLayerAndTheGuideMatchesTheirDeclarations
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#provenanceReceiptMustBindTheSameComponentManifestAndAggregateRun
      negative:
        - atf.tests.governance.source.language.SourceLanguageComponentTest#rejectsRomanianImplementationOnBothEditions
        - atf.tests.governance.documentation.release.rag.scope.launcher.LauncherFixtureComponentTest#interruptedChildPreservesBothStreamsBeforeOwnedFixtureCleanup
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#failedControlsCannotPromoteAProof
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#incompleteControlsCannotPromoteAProof
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#tamperedCompilerCannotQualifyProofGeneration
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#lexicalGuardFindsRealViolationsAndIgnoresExamples
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - .gitignore
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveDisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveEvidence.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveGameFlow.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveSanityRun.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveSettings.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveTableState.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/SimultaneousTableChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/DisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/GameplayDisplay.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/GameplayGeometry.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/ResponsiveGeometry.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/ScreenGeometry.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardLabelText.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/UiHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/waiting/UiStateAwaiter.java
      - atf-test-android/src/test/java/atf/android/e2e/evidence/frames/PngUptimeMetadata.java
      - atf-test-android/src/test/java/atf/android/e2e/evidence/frames/TrickFrameAnalysis.java
      - atf-test-android/src/test/java/atf/android/e2e/evidence/frames/TrickFrameCapture.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/configuration/DefaultGameScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/persistence/SavedGamePreparationPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/persistence/SavedGameRecoveryScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/persistence/SavedGameResumePhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanPlayPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/ThirteenCardFanFlow.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SingleCardCenteringCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerNavigationCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardDisplayScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardPlayScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/support/TrickUiState.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/tricks/CompletedTrickScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/UiFlowCheckpoint.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/WhistLabScenario.java
      - atf-test-android/src/test/java/atf/android/e2e/support/flow/WhistLabScenarioArtifactsComponentTest.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseCatalogPresentation.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/CombinedAcceptanceReport.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResults.java
      - atf-tests/src/test/java/atf/tests/reporting/replay/ReplayEvidenceFiles.java
      - atf-tests/src/test/java/atf/tests/reporting/replay/UiFlowReplay.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - atf-tests/tools/android-e2e-evidence.mjs
      - atf-tests/tools/android-package-registration.test.mjs
      - atf-tests/tools/android-user-ownership.test.mjs
      - atf-tests/tools/android-user-readiness.test.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/component-compiler-scope.test.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/fixture-process.mjs
      - atf-tests/tools/fixture-process.test.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/tools/source-language-admission.test.mjs
      - atf-tests/tools/source-language-tokens.mjs
      - atf-tests/tools/source-language.mjs
      - atf-tests/tools/source-language.test.mjs
      - atf-tests/tools/workflow-test-change-admission.test.mjs
      - atf-ui-browser/pages/verify-card-adapter.mjs
      - atf-ui-browser/pages/verify-controls.mjs
      - atf-ui-browser/pages/verify-effects.mjs
      - atf-ui-browser/pages/verify-navigation.mjs
      - atf-ui-browser/pages/verify-records.mjs
      - atf-ui-browser/pages/verify.mjs
      - atf-ui-browser/pages/web/local-transport.mjs
      - atf-ui-browser/tests/run-components.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-app-collections.properties
      - config/launcher-fixture-profile.json
      - config/source-language-policy.json
      - scripts/Copy-AtfSourceInputs.ps1
      - scripts/export-card-table-ui.ps1
      - scripts/Get-AtfSourceInputs.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
      - whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/AndroidWhistAchievementStorage.java
      - whist-lab-app/gradle/app-component-collections.gradle
      - whist-lab-app/whist-presentation/achievement-catalog.gradle
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementCatalog.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementCodec.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistAchievementRepository.java
      - whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/achievements/WhistMatchFacts.java
```

</details>

<details>
<summary><strong>Diagnostice pentru timeout-ul lansatorului Java</strong></summary>

```yaml
testChanges:
  - id: RAG-JAVA-FIXTURE-TAIL
    status: VERIFIED
    base: 1a1b4c8cff2cfa0472a331b5800513ae3f94d5e8
    expires: 2026-12-24
    reason: Păstrați ieșirea combinată limitată a procesului copil în aserțiunea Java de timeout înaintea curățării fixture-ului. Mențineți identitatea timeout-ului original când captura diagnosticului eșuează și păstrați matricile pentru dimensiunea fluxurilor în teste unitare.
    proof: "mvn -o -pl atf-tests -am -Dtest=LauncherFixtureComponentTest,SourceLanguageGovernanceTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.launcher.LauncherFixtureComponentTest#javaTimeoutRetainsCombinedOutputBeforeFixtureCleanup
        - atf.tests.governance.source.language.SourceLanguageGovernanceTest#implementationCommentsAndDiagnosticsUseEnglish
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
      negative:
        - atf.tests.governance.documentation.release.rag.scope.launcher.LauncherFixtureComponentTest#missingJavaLogDoesNotMaskTheOriginalTimeout
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFailureLog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
```

</details>

<details>
<summary><strong>Conținut nativ măsurat și promovarea verificată a raportului</strong></summary>

```yaml
testChanges:
  - id: UI-CONTENT-REPORT-PUBLICATION
    status: VERIFIED
    base: a51c9ab5889ea1d5f167ad4f60de44a76dc3d93d
    expires: 2026-12-24
    reason: Califică adaptarea API-urilor Android de măsurare și publicarea tranzacțională a rapoartelor cu heap limitat. Păstrează matricile pure în unitare și limitele rasterului nativ și ale etapelor opace din bibliotecă.
    proof: "mvn -o -pl atf-tests -am -Dtest=AndroidComponentReportContractTest,ReportProducerInventoryComponentTest,WhistSurfaceAdapterComponentTest,ComponentPublicationComponentTest,ReportHeapComponentTest,AtfSourceQualityGovernanceTest,SourceLanguageGovernanceTest,SuiteOwnershipGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.component.AndroidComponentReportContractTest#bothRenderersRetainOutcomesInvocationsAndOriginalComparisons
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#everyRendererBoundaryHasAnExplicitOwnerAndExistingQualification
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
        - atf.tests.reporting.acceptance.ComponentPublicationComponentTest#verificationMustPassBeforeCanonicalReplacement
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#boundedSmallMediumAndLargeReportsKeepEveryComparisonUnderTheDeclaredHeap
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.language.SourceLanguageGovernanceTest#implementationCommentsAndDiagnosticsUseEnglish
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#missingDuplicateOrMisclassifiedProducersAndLostContractsAreRejected
        - atf.tests.reporting.acceptance.ComponentPublicationComponentTest#failedVerificationLimitsAndOriginalErrorsPreserveThePreviousReportAndJUnit
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - config/source-language-inventory-profile.json
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageGovernanceTest.java
      - config/report-producers.json
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java
      - atf-test-android/src/main/java/atf/android/evidence/component/publication/ComponentReportPublication.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/CapturedTextProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-ui-browser/tests/native-observation-fixture.mjs
      - atf-ui-browser/tests/native-observation.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/report-heap-profile.json
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/RenderedSurface.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/SurfaceEpoch.java
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/RenderedSurfaceAudit.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/testing/RenderedSurfaceUnitTest.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/observation/AndroidSurfaceObservation.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/android/BoardLayout.java
```

</details>

<a id="current-domain-controls"></a>

## Controale revizuite pe domenii

Aceste declarații separă proprietarii independenți ai schimbărilor. Un control revizuit nu este un rezultat al execuției; numai controalele atinse de diff-ul Git real cer probă. Declarațiile istorice compuse își păstrează identitatea și nu se republică drept dovezi ale domeniilor.

<details>
<summary><strong>Inventarul complet al surselor și regulile limbii implementării</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-VALIDATOR
    status: VERIFIED
    base: 7d1ada70b932e7018b6bd815d806c970010ea821
    expires: 2026-12-25
    reason: Păstrați inventarul complet al surselor și regulile limbii implementării separat de domeniile fără legătură, cu acoperire explicită a refuzurilor și proveniența dovezilor originale.
    proof: "mvn -o -pl atf-tests -am -Dtest=SourceLanguageGovernanceTest,SourceLanguageComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.language.SourceLanguageGovernanceTest#implementationCommentsAndDiagnosticsUseEnglish
        - atf.tests.governance.source.language.SourceLanguageComponentTest#acceptsLocalizedDataWithOneOwnedPopulation
      negative:
        - atf.tests.governance.source.language.SourceLanguageComponentTest#rejectsRomanianImplementationOnBothEditions
    paths:
      - config/source-language-inventory-profile.json
      - config/source-language-policy.json
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageComponentTest.java
      - atf-tests/tools/source-language.mjs
      - atf-tests/tools/source-language-tokens.mjs
      - atf-tests/tools/source-language.test.mjs
      - atf-tests/tools/source-language-admission.test.mjs
```

</details>

<details>
<summary><strong>Observațiile măsurate ale suprafeței native și Web</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-UI
    status: VERIFIED
    base: 7d1ada70b932e7018b6bd815d806c970010ea821
    expires: 2026-12-25
    reason: Păstrați observațiile măsurate ale suprafeței native și web separat de domeniile fără legătură, cu acoperire explicită a refuzurilor și proveniența dovezilor originale.
    proof: "mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#everySeatAndLegalDealShareOneNativeWebPhaseContract
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#sharedPhaseOracleRejectsEveryDisplacedOrMissingSeat
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-ui-browser/tests/native-observation-fixture.mjs
      - atf-ui-browser/tests/native-observation.test.mjs
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/RenderedSurface.java
      - whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/observation/SurfaceEpoch.java
      - whist-lab-app/card-table-core/src/testFixtures/java/ro/cardtable/testing/RenderedSurfaceAudit.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/testing/RenderedSurfaceUnitTest.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/observation/AndroidSurfaceObservation.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/table/android/BoardLayout.java
```

</details>

<details>
<summary><strong>Publicarea, dovezile originale și resursele limitate ale raportului</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-REPORTING
    status: VERIFIED
    base: 7d1ada70b932e7018b6bd815d806c970010ea821
    expires: 2026-12-25
    reason: Păstrați publicarea, dovezile originale și resursele limitate ale raportului separat de domeniile fără legătură, cu acoperire explicită a refuzurilor și proveniența dovezilor originale.
    proof: "mvn -o -pl atf-tests -am -Dtest=AndroidComponentReportContractTest,ReportProducerInventoryComponentTest,ComponentPublicationComponentTest,ReportHeapComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.component.AndroidComponentReportContractTest#bothRenderersRetainOutcomesInvocationsAndOriginalComparisons
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#everyRendererBoundaryHasAnExplicitOwnerAndExistingQualification
        - atf.tests.reporting.acceptance.ComponentPublicationComponentTest#verificationMustPassBeforeCanonicalReplacement
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#boundedSmallMediumAndLargeReportsKeepEveryComparisonUnderTheDeclaredHeap
      negative:
        - atf.tests.governance.source.reporting.ReportProducerInventoryComponentTest#missingDuplicateOrMisclassifiedProducersAndLostContractsAreRejected
        - atf.tests.reporting.acceptance.ComponentPublicationComponentTest#failedVerificationLimitsAndOriginalErrorsPreserveThePreviousReportAndJUnit
    paths:
      - config/report-producers.json
      - config/report-heap-profile.json
      - atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java
      - atf-test-android/src/main/java/atf/android/evidence/component/publication/ComponentReportPublication.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/CapturedTextProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/reporting/ReportProducerInventoryComponentTest.java
      - atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java
```

</details>

<details>
<summary><strong>Responsabilitățile independente ale surselor, pachetelor și suitelor primare</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-CATALOG
    status: VERIFIED
    base: 7d1ada70b932e7018b6bd815d806c970010ea821
    expires: 2026-12-25
    reason: Păstrați responsabilitățile independente ale surselor, pachetelor și suitelor primare separat de domeniile fără legătură, cu acoperire explicită a refuzurilor și proveniența dovezilor originale.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/atf-test-suites.json
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-tests/src/test/java/atf/tests/governance/source/AtfSourceQualityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/SuiteOwnershipGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
```

</details>

<details>
<summary><strong>Rutarea pe domenii din Git și gruparea tranzacțională a probelor</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-SELECTION
    status: VERIFIED
    base: 7d1ada70b932e7018b6bd815d806c970010ea821
    expires: 2026-12-25
    reason: Păstrați rutarea pe domenii din git și gruparea tranzacțională a probelor separat de domeniile fără legătură, cu acoperire explicită a refuzurilor și proveniența dovezilor originale.
    proof: "mvn -o -pl atf-tests -am -Dtest=TestChangeDomainComponentTest,TestChangeBatchComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#reviewedDomainsPreserveChecksAndKeepTheirPathsDisjoint
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#validatorAndEditorialDiffsExcludeUnaffectedUiAndReporting
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#mixedDiffsRestoreEachAffectedDomain
        - atf.tests.execution.components.TestChangeBatchComponentTest#publishesBothControlsAfterCheckingTheSnapshot
      negative:
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#uncoveredAndAmbiguousDomainChangesRemainBlocked
        - atf.tests.execution.components.TestChangeBatchComponentTest#failedControlDoesNotStopTheRemainingControlsOrPublishTheirProofs
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedSourcePreventsPublicationOfPassingControls
        - atf.tests.execution.components.TestChangeBatchComponentTest#changedReviewPreventsPublicationOfPassingControls
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/ReviewedDomains.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/DomainGitFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/TestChangeDomainComponentTest.java
      - scripts/AtfTestChangeBatch.ps1
      - atf-tests/src/test/java/atf/tests/execution/components/TestChangeBatchComponentTest.java
```

</details>

<details>
<summary><strong>Publicarea atomică a corpusului și a loturilor pereche</strong></summary>

```yaml
testChanges:
  - id: LAB-ATOMIC-PUBLICATION
    status: VERIFIED
    base: 6d496cee24aa2b1e0d97892da24bc584a07545d8
    expires: 2026-12-25
    reason: Publish complete fresh results once, preserve original bytes and failures, and reject interrupted or concurrent writes without an archive or device.
    proof: "mvn -o -pl atf-tests -am -Dtest=CorpusPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#completeCorpusAndPairedBatchesKeepIndependentOriginalByteHashes
      negative:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals
    paths:
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - whist-lab-app/ai-lab/tools/qualification/atomic-directory.mjs
      - whist-lab-app/ai-lab/tools/qualification/atomic-directory.test.mjs
      - whist-lab-app/ai-lab/tools/testing/publication-fixtures.mjs
      - whist-lab-app/ai-lab/tools/testing/corpus-publication.test.mjs
      - whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs
      - whist-lab-app/ai-lab/tools/learning/whist-learning-batches.mjs
```

</details>

<details>
<summary><strong>Proprietatea componentelor de publicare și inventarul cititorilor</strong></summary>

```yaml
testChanges:
  - id: LAB-PUBLICATION-CATALOG
    status: VERIFIED
    base: 6d496cee24aa2b1e0d97892da24bc584a07545d8
    expires: 2026-12-25
    reason: Keep publication components in one primary orchestration collection and retain complete source, suite and dependency-reader inventories.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Selecție cu resurse delimitate și compoziție integrală</strong></summary>

```yaml
testChanges:
  - id: REPORT-SELECTION-COST
    status: VERIFIED
    base: 57cb89ce2b849c9f0a773a2ed9d8cc47c0adff82
    expires: 2026-12-25
    reason: Retain complete original outcomes and omissions while reading each immutable capture once; qualify changed-source and changed-context refusal under the declared selector profile.
    proof: "mvn -o -pl atf-tests -am -Dtest=EvidenceSelectionComponentTest,EvidenceSelectionContractTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.learning.selection.EvidenceSelectionComponentTest#boundedPopulationsReadEachCaptureOnceAndKeepAllMandatoryOutcomes
        - atf.tests.learning.EvidenceSelectionContractTest#autoThresholdsAreInclusiveAtMinusExactAndPlusOne
        - atf.tests.learning.EvidenceSelectionContractTest#summaryRetainsAllOutcomesAndGateWithoutCherryPickingPassingScores
        - atf.tests.learning.EvidenceSelectionContractTest#fullKeepsEveryCheckpointAndOriginalValuesEvenBeyondAdaptiveThresholds
        - atf.tests.learning.EvidenceSelectionContractTest#optionalBudgetKeepsWholeDeduplicatedRecordsAtBoundary
        - atf.tests.learning.EvidenceSelectionContractTest#capturedPolicyAndReceiptCannotBeChangedByLaterYamlOrCallerMutation
        - atf.tests.learning.EvidenceSelectionContractTest#configuredRegressionsStayCompleteWhenLearningIsSampled
      negative:
        - atf.tests.learning.selection.EvidenceSelectionComponentTest#completeCompositionKeepsOriginalValuesAndRejectsChangedCaptures
        - atf.tests.learning.EvidenceSelectionContractTest#tooSmallConfiguredBodyRefusesPublicationBeforeCreatingAnApparentlyCompleteReport
    paths:
      - atf-tests/src/main/java/atf/tests/learning/EvidenceSelection.java
      - atf-tests/src/main/java/atf/tests/learning/EvidencePopulation.java
      - atf-tests/src/main/java/atf/tests/learning/EvidenceDiagnostics.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/SelectionFixture.java
      - atf-tests/src/test/java/atf/tests/learning/selection/SelectionCostProbe.java
      - config/report-selection-profile.json
```

</details>

<details>
<summary><strong>Proprietatea selecției raportării și granițele surselor</strong></summary>

```yaml
testChanges:
  - id: REPORT-SELECTION-CATALOG
    status: VERIFIED
    base: 57cb89ce2b849c9f0a773a2ed9d8cc47c0adff82
    expires: 2026-12-25
    reason: Keep the selector components in one primary reporting owner and preserve source, package and dependency-reader boundaries.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest,PackageCohesionGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
        - atf.tests.governance.source.PackageCohesionGovernanceTest#unreviewedPackagePassesAtEightFilesAndRejectsTheNinth
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Categorii explicite de feedback și închidere corectă</strong></summary>

```yaml
testChanges:
  - id: GOV-07-FEEDBACK-INDEX
    status: VERIFIED
    base: 7d82c7157b222df9af6b320ed5853564b2ccbbde
    expires: 2026-12-25
    reason: GOV-07 validates all active feedback tables, unique IDs, local owners and explicit completion without a minimum row quota.
    proof: "mvn -o -pl atf-tests -am -Dtest=FeedbackIndexGovernanceTest,DocumentationPolicyGovernanceTest,DocumentationReadmeStructureGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.feedback.FeedbackIndexGovernanceTest#projectFeedbackIndexHasUniqueOrderedScoresAndExistingOwnerLinks
        - atf.tests.governance.documentation.feedback.FeedbackIndexGovernanceTest#smallMultipleTracksAndExplicitCompletionHaveNoArtificialMinimum
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#feedbackPriorityRegisterUsesUniqueScoresFromHighestToLowest
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#mainGameSectionUsesTheSharedBrowserActionLabel
      negative:
        - atf.tests.governance.documentation.feedback.FeedbackIndexGovernanceTest#rejectsDuplicateIdsInvalidScoresWrongOrderAndBrokenOwnerLinks
        - atf.tests.governance.documentation.feedback.FeedbackIndexGovernanceTest#requiresARecognizableTodoTableAndAResolvableLocalOwnerLink
        - atf.tests.governance.documentation.feedback.FeedbackIndexGovernanceTest#laterTablesInvalidPrioritiesAndFalseCompletionRemainVisible
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#theOtherEditionHeadingIsRejectedByTheStructuralRule
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/FeedbackIndexRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
```

</details>

<details>
<summary><strong>Preflight al uneltelor browserului legat de sursă</strong></summary>

```yaml
testChanges:
  - id: RAG-31-BROWSER-PREFLIGHT
    status: VERIFIED
    base: 7d82c7157b222df9af6b320ed5853564b2ccbbde
    expires: 2026-12-25
    reason: RAG-31 rejects missing or incompatible browser build tools before preparation and preserves original process and cleanup causes.
    proof: "mvn -o -pl atf-tests -am -Dtest=BrowserToolchainComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#javaCapabilitiesAndMavenPresencePrecedeBrowserPreparation
      negative:
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#missingOldAliasAndInterruptedToolsCannotPassOrMaskOriginalCauses
    paths:
      - scripts/AtfBrowserToolchain.ps1
      - atf-ui-browser/Start-WhistBrowser.ps1
      - atf-ui-browser/Start-CardTableBrowser.ps1
      - atf-ui-browser/Build-WhistPages.ps1
      - atf-tests/src/test/java/atf/tests/browser/toolchain/BrowserToolchainComponentTest.java
      - atf-tests/src/test/resources/toolchain/browser-toolchain-contract.ps1
```

</details>

<details>
<summary><strong>Proprietatea colecțiilor pentru feedback și unelte</strong></summary>

```yaml
testChanges:
  - id: FEEDBACK-TOOLCHAIN-CATALOG
    status: VERIFIED
    base: 7d82c7157b222df9af6b320ed5853564b2ccbbde
    expires: 2026-12-25
    reason: Preserve complete source and package boundaries and one primary owner for every new component or unit test.
    proof: "mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,SuiteOwnershipGovernanceTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#everyMavenExecutableHasOnePrimaryOwnerAndEveryFocusedGateIsDeclared
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
      negative:
        - atf.tests.governance.suites.SuiteOwnershipGovernanceTest#newOmittedClassOverlapWrongLayerAndHiddenSelectionAreRejected
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfOrchestrationComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>RAG-38: checkpointuri serializate și selecția exactă după cititori și consumatori</strong></summary>

```yaml
testChanges:
  - id: RAG-38-CHECKPOINT-SELECTION
    status: VERIFIED
    base: 48f10669a84bbbcaab548b5b04824afea0be32f2
    expires: 2026-12-14
    reason: Serializează actualizările concurente ale checkpointurilor testelor dinamice JUnit, dovedește selecția sigiliilor cititorilor față de graful live al consumatorilor și restaurează README-ul imuabil al raportului 0.25.0 la octeții înregistrați în manifest, păstrând proprietarii ATF separați.
    proof: "mvn -B -ntp -pl atf-tests -am \"-Dtest=AtfCollectionOwnershipComponentTest,InvocationRecoveryComponentTest,ReleaseIntegrityGovernanceTest\" \"-Datf.governance.testChanges.baseRef=48f10669a84bbbcaab548b5b04824afea0be32f2\" -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#concurrentDynamicRegistrationsKeepOneCompleteCheckpoint
        - atf.tests.governance.documentation.release.ReleaseIntegrityGovernanceTest#registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentExecutionListener.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/DomainGitFixture.java
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - docs/governance/ATF_TestChangesBaseline.md
      - release/0.25.0/reports/README.md
```

</details>

<details>
<summary><strong>RAG-39: bugetele testelor responsive din browser</strong></summary>

```yaml
testChanges:
  - id: RAG-39-BROWSER-BUDGETS
    status: VERIFIED
    base: f6ae65c12128f27799a3662e6f31be3a39a5296c
    expires: 2026-12-28
    reason: Păstrează matricea responsive Chromium completă și toate aserțiunile existente, stabilind limite pentru comandă și wrapper peste durata măsurată pe Windows; controlul negativ continuă să respingă stilurile invalide.
    proof: 'mvn -o -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest,SharedMenuHistoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#adaptiveWebMenusKeepTextIndependentOfTheUsableViewport
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#historyTypographyAndDividersFollowTheNativePolicy
      negative:
        - atf.tests.governance.uiadapter.SharedMenuHistoryComponentTest#invalidStylesAreAtomicAndClearingRestoresTheBaseline
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-ui-browser/tests/fixtures.mjs
      - config/atf-component-reader-seals.json
      - docs/feedback/ATF_Governance.md
      - docs/governance/ATF_TestChangesBaseline.md
```

</details>

<details>
<summary><strong>RAG-40 și RAG-41: volumul capturilor din raport și continuitatea la predarea AI</strong></summary>

```yaml
testChanges:
  - id: RAG-DOMAIN-REPORTING-20261129
    status: VERIFIED
    base: 5ba3980789490d8f15b8c856fc32d40cfa974441
    expires: 2026-12-29
    reason: Califică independent volumul capturilor inline și anvelopa combinată a raportului consumatorului, păstrând fiecare comparație, eșec, corp complet, etapă de publicare și sigiliu al cititorului.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#orthogonalConsumerProfilesRetainEveryFailureAndValueUnderTheDeclaredHeap
      negative:
        - atf.tests.reporting.acceptance.heap.ReportHeapComponentTest#invalidProfileCouplingIsRejectedBeforeAnyChildStarts
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/BoundedReportProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - config/atf-component-reader-seals.json
      - config/report-heap-profile.json
  - id: RAG-DOMAIN-WEB-20261129
    status: VERIFIED
    base: 5ba3980789490d8f15b8c856fc32d40cfa974441
    expires: 2026-12-29
    reason: Respinge recentrarea neautorizată a mâinii când este depusă o carte a AI-ului, păstrând limitele legale ale eliminării de către jucător și geometria stabilă pentru trei până la șase locuri.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.WebTableContinuityComponentTest#successiveDealContinuityOraclePassesInTheWebComponentOwner
      negative:
        - atf.tests.reporting.browser.WebTableContinuityComponentTest#aiDriftAndMalformedTracesAreRejectedByTheSameContinuityOracle
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
      - atf-ui-browser/tests/table-continuity.test.mjs
```

</details>

## Control pentru extragerea guvernanței comune

Generatorul original leagă acest control de commit-ul revizuit, diferența Git și cazurile native. Admiterea normală verifică recipisa originală și raportul Extent; metadatele singure nu dovedesc o verificare reușită.

<details>
<summary><strong>Control menținut pentru extragerea guvernanței comune — declarație tehnică</strong></summary>

```yaml
testChanges:
  - id: GOV-SHARED-LIBRARY-EXTRACTION
    status: VERIFIED
    base: 1234d98078bacc0d64f202c8e4d6b852efd3d9d2
    expires: 2027-01-01
    reason: >-
      Extract portable documentation, syntax and publication algorithms into the pinned Governance Kit without removing native test identities or local Whist policy. The consumer keeps explicit inventories, the BULLET_ONLY legend profile, release/APK/content/ownership checks and existing negative fixtures. Qualification uses the real parent Git base, validates the loaded pair and source input digest, and exercises native discovery, rejection and repair.
    proof: 'mvn -o -pl atf-tests -am -Dtest=GovernanceLibraryAdoptionTest,DocumentationStyleGovernanceTest,DocumentationReadmeStructureGovernanceTest,DocumentationProseGovernanceTest,DocumentationDiagramGovernanceTest,DocumentationAnchorGovernanceTest,DocumentationLegendRulesUnitTest,DocumentationLinkTargetsUnitTest,DocumentationLinkGovernanceTest,DocumentationGovernanceCliComponentTest,DocumentationPolicyGovernanceTest,DocumentationOwnershipComponentTest,DocumentationTerminologyGovernanceTest,DocumentationTerminologyComponentTest,DocumentationLanguageComponentTest,FeedbackIndexGovernanceTest,FeedbackIndexUnitTest,ModuleBoundaryGovernanceTest,PackageCohesionGovernanceTest,SourceLanguageGovernanceTest,SourceLanguageUnitTest,SourceLanguageComponentTest,TestLayerGovernanceTest,TestLayerSyntaxTest,JvmInventoryCliComponentTest,TestChangeGovernanceTest,TestChangeReviewComponentTest,TestChangeSelectorComponentTest,TestChangeProofComponentTest,QualificationLauncherComponentTest -Datf.governance.testChanges.baseRef=1234d98078bacc0d64f202c8e4d6b852efd3d9d2 -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar
      negative:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#nativeWrapperPreservesSharedDiagnosticsAndAcceptsTheRepair
    paths:
      - atf-tests/pom.xml
      - atf-tests/README.md
      - atf-tests/src/main/java/atf/tests/documentation/diagram/DocumentationDiagramRules.java
      - atf-tests/src/main/java/atf/tests/documentation/diagram/DocumentationLegendRules.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationPathRules.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationProseRules.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationReadmeStructureRules.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationStyleRules.java
      - atf-tests/src/main/java/atf/tests/documentation/links/DocumentationLinkTargets.java
      - atf-tests/src/main/java/atf/tests/documentation/links/DocumentationLocalLinks.java
      - atf-tests/src/main/java/atf/tests/documentation/links/MarkdownAnchorIndex.java
      - atf-tests/src/main/java/atf/tests/documentation/ownership/DocumentationOwnershipRules.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/FeedbackIndexRules.java
      - atf-tests/src/main/java/atf/tests/jvm/JavaSourceParser.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/links/DocumentationLinkTargetsUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeAdmissionFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/ModuleBoundaryGovernanceTest.java
      - docs/ATF_Governance_Library.md
      - docs/feedback/ATF_Governance.md
      - docs/governance/ATF_Documentation.md
      - lib/atf-governance-kit-1.0.0-g1.jar
      - lib/atf-governance-kit-1.0.0-g1.pom
      - lib/library-provenance.json
      - lib/README.Governance.md
      - lib/README.md
      - pom.xml
      - README.md
      - scripts/AtfQualificationSnapshot.ps1
      - scripts/AtfStandaloneJava.ps1
      - scripts/AtfTestChangeAdmission.ps1
      - scripts/README.md
      - scripts/run-documentation-governance.ps1
      - scripts/run-jvm-inventory.ps1
    allowDelete: true
```

</details>

- Setați `ATF_TEST_CHANGE_PROOF_ROOT` la rădăcina externă a dovezii originale pentru această ediție.
- Păstrați `proof.json` și `component-report.html` împreună sub ID-ul controlului; EN și RO păstrează execuții originale independente.


<details>
<summary><strong>Declarații canonice și execuții originale specifice ediției</strong></summary>

- Declarațiile arhivate traduse păstrează baza tehnică și comanda canonice engleze; proza explicativă este localizată.
- [Declarația română originală](https://github.com/crististefanita/whist/blob/d5ab6714c37e3dc4a5a14ae3c4d09e237a1c1a52/docs/governance/ATF_TestChangesBaseline.md#control-pentru-extragerea-guvernanței-comune) își păstrează baza revizuită separată și istoricul generației.
- Chitanțele și rapoartele originale își păstrează propria sursă, bază Git și propriii octeți; o declarație tradusă nu le rescrie și nu certifică o execuție nouă.

</details>

## Controlul integrării calității native

<details>
<summary><strong>Control nativ de calitate întreținut</strong></summary>

```yaml
testChanges:
  - id: GOV-NATIVE-QUALITY-20261202
    status: VERIFIED
    reason: >-
      Adaugă Checkstyle, PMD/CPD, SpotBugs și ArchUnit limitat la teste, cu versiuni fixate și proiecții explicite ale surselor Maven main/test și build-helper. Păstrează observațiile native originale, respinge politica restrânsă, ieșirile expirate sau incomplete și clasele lipsă și păstrează controalele reale de bytecode invalid/reparat. Reparațiile elimină importurile neutilizate confirmate și simplifică o buclă redundantă de spațiere a metodelor fără să schimbe comportamentul jocului sau așteptările testelor. Domeniul producătorilor nativi și calificarea Gradle neconectată rămasă sunt explicite.
    base: 65806db5de1c166f2c592a7c8894b4979c367100
    expires: 2027-01-03
    proof: "mvn -o -pl atf-tests -am -Dtest=StaticQualityGovernanceTest,StaticQualityPolicyUnitTest,NativeQualityReportComponentTest,NativeQualityReportUnitTest,MavenQualitySourcesComponentTest,ArchitectureBytecodeGovernanceTest,JavaMethodSpacingUnitTest,JavaMethodSpacingComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.quality.StaticQualityGovernanceTest#liveProfilePinsNativeToolsAndPreservesProductionAndTestScope
        - atf.tests.governance.source.quality.sources.MavenQualitySourcesComponentTest#declaredSharedSourcesRetainTheirMavenAnalysisRole
        - atf.tests.governance.source.quality.ArchitectureBytecodeGovernanceTest#compiledMavenOwnersRespectTheirProductionBoundaries
      negative:
        - atf.tests.governance.source.quality.StaticQualityGovernanceTest#narrowingToolScopeIsRejectedAndTheOriginalPolicyRepairsIt
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#cliRejectsFailedProducersMissingMetadataAndStaleReports
        - atf.tests.governance.source.quality.sources.MavenQualitySourcesComponentTest#unknownEscapingAndDynamicSourceBridgesCannotHideInputs
        - atf.tests.governance.source.quality.ArchitectureBytecodeGovernanceTest#aConcreteTestDependencyLeakIsRejectedAndTheNeutralContractRepairsIt
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistDenseLayoutE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverActionTraceTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/SeriesRankingScenarios.java
      - atf-tests/pom.xml
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/src/main/java/atf/tests/jvm/JavaMethodSpacing.java
      - atf-tests/src/main/java/atf/tests/quality/MavenQualitySources.java
      - atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java
      - atf-tests/src/main/java/atf/tests/quality/QualityRuleSets.java
      - atf-tests/src/main/java/atf/tests/quality/QualityXml.java
      - atf-tests/src/main/java/atf/tests/quality/StaticQualityPolicy.java
      - atf-tests/src/main/java/atf/tests/quality/cli/QualityAuditCli.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
      - atf-tests/src/test/java/atf/tests/execution/jvm/ComponentJvmFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationAnchorGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagEvaluatorProbe.java
      - atf-tests/src/test/java/atf/tests/governance/source/PackageCohesionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/ArchitectureBytecodeGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/QualityReportFixture.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/StaticQualityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/StaticQualityPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/sources/MavenQualitySourcesComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - atf-validation/src/test/java/atf/validation/ai/AiEvaluationEvaluatorTest.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/documentation-editions.json
      - config/quality/checkstyle.xml
      - config/quality/pmd.xml
      - pom.xml
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseEvidenceGateComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseProjectRootComponentTest.java
      - scripts/AtfCodeQualityEvidence.ps1
      - scripts/AtfCodeQualityProcess.ps1
      - scripts/run-code-quality.ps1
```

</details>

## Controlul calității Gradle și al acoperirii

<details>
<summary><strong>Control întreținut pentru calitatea Gradle și acoperire</strong></summary>

```yaml
testChanges:
  - id: GOV-GRADLE-QUALITY-COVERAGE-20261202
    status: VERIFIED
    base: 161c6b55d8bec0c31b3eec7910f267997cea7e18
    expires: 2027-01-03
    reason: >-
      Califică intrările compilatorului Gradle și apartenența ieșirilor independent de Maven. Păstrează limita Android de compilare și respinge intrările lipsă, clasificate greșit sau împrumutate. Verifică dacă profilul Maven opțional de acoperire detectează lipsa datelor de raportare, activarea accidentală și pierderea opțiunilor JVM.
    proof: "mvn -o -pl atf-tests -am -Dtest=GradleQualityInventoryComponentTest,GradleAuditGovernanceTest,MavenCoverageProfileComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.quality.gradle.GradleQualityInventoryComponentTest#inventoriesVariantBytecodeSeparatelyAndMergesOnlyAuthoredSourceMembership
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#liveProfileCapturesUnfilteredCoverageInOneOptInFork
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#qualityInventoryOwnsEachAndroidCompilerRoleAndUsesActualCompilationInputs
      negative:
        - atf.tests.governance.source.quality.gradle.GradleQualityInventoryComponentTest#rejectsMissingAuthoredInputsAndBorrowedBytecode
        - atf.tests.governance.source.quality.gradle.GradleQualityInventoryComponentTest#rejectsMisclassifiedOrForeignSources
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#rejectsActivationStaleDataFilteringAndIncompleteReports
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#qualityInventoryRejectsTestExecutionAndApkTasksWhileAllowingCompilerDependencies
    paths:
      - atf-tests/src/main/java/atf/tests/quality/MavenCoverageProfile.java
      - atf-tests/src/main/java/atf/tests/quality/gradle/GradleQualityCli.java
      - atf-tests/src/main/java/atf/tests/quality/gradle/GradleQualityInventory.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/coverage/MavenCoverageProfileComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/gradle/GradleQualityInventoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/atf-governance-policy.json
      - config/documentation-editions.json
      - pom.xml
      - scripts/AtfCodeQualityProcess.ps1
      - scripts/AtfGradleNativeAnalysis.ps1
      - scripts/run-gradle-code-quality.ps1
      - whist-lab-app/app/src/debug/java/ro/whistlab/app/fixtures/OriginalMatchReplay.java
      - whist-lab-app/gradle/quality-inventory.init.gradle
      - whist-lab-app/gradle/quality-tool-classpaths.init.gradle
```

</details>

## Controlul nivelului de testare pentru rapoartele native

<details>
<summary><strong>Control întreținut pentru nivelul testelor de rapoarte native</strong></summary>

```yaml
testChanges:
  - id: GOV-NATIVE-QUALITY-SHIFT-LEFT-20261203
    status: VERIFIED
    base: 7e06c6a63a1000cceaebcf0b7be5246c751042ce
    expires: 2027-01-03
    reason: >-
      Mută într-un test unitar dedicat diagnosticul direct pentru clasele lipsă și constatarea SpotBugs din raportul reparat. Păstrează în Extent cazurile de admitere a raportului nativ și de respingere la nivelul CLI. Compară acoperirea pe octeți identici ai claselor de producție cu selecția inițială combinată de teste unitare și de componentă.
    proof: "mvn -o -Pcoverage-audit -pl atf-tests -am -Dtest=NativeQualityReportUnitTest,NativeQualityReportComponentTest -Dsurefire.failIfNoSpecifiedTests=false verify"
    checks:
      positive:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#nativeFindingsRemainObservationsWithOriginalLocations
      negative:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#cliRejectsFailedProducersMissingMetadataAndStaleReports
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/QualityReportFixture.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Controlul reparațiilor de calitate nativă

<details>
<summary><strong>Control menținut pentru reparațiile de calitate nativă</strong></summary>

```yaml
testChanges:
  - id: GOV-NATIVE-QUALITY-REPAIRS-20261203
    status: VERIFIED
    base: 07254615a28e9c79315b2eff0f12b964d4467370
    expires: 2027-01-03
    reason: >-
      Verifică proprietatea și reconstrucția dovezilor JSON cu aserțiuni unitare izolate și oracole de componentă auditate. Păstrează în componentele Gradle izolarea AI între fire și reluarea partidelor legale. Exercită căile de lucru Web respinse fără a porni browserul.
    proof: "mvn -o -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.reporting.GameEvidenceBodiesContractTest#jsonFragmentsRemainWholeTypedDocumentsWithEveryOrderedArrayValue
      negative:
        - atf.tests.reporting.GameEvidenceBodiesContractTest#ambiguousJsonAndConflictingFragmentsAreRejected
    paths:
      - .github/workflows/whist-pages.yml
      - atf-tests/src/main/java/atf/tests/reporting/GameEvidenceBodies.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesUnitTest.java
      - atf-ui-browser/src/main/java/ro/cardtable/browser/tool/BrowserBuild.java
      - atf-ui-browser/tests/browser-build-path.unit.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/simulation/SearchWork.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/LostGameContractRegressionTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/simulation/SearchWorkComponentTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/simulation/SearchWorkUnitTest.java
```

</details>

## Reluarea unei probe și pragurile antetului

<details>
<summary><strong>Control menținut pentru reluare și nivelul testelor</strong></summary>

```yaml
testChanges:
  - id: GOV-SINGLE-PROOF-RECOVERY-20261203
    status: VERIFIED
    base: 2157d057095326bc3c60b8a4ebf862dd1afc17d2
    expires: 2027-01-03
    reason: >-
      Reia controlul selectat cu compilarea verificată când întreruperea precedă crearea directorului. Păstrează respingerea căilor originale incorecte și admiterea dovezilor existente. Mută pragurile izolate de aranjare la JUnit și păstrează observațiile măsurate în componente.
    proof: "mvn -o -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#staticProofResumeRunsMissingControlWithVerifiedCompilation+staticProofResumeRejectsMalformedOriginalControlPath -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#staticProofResumeRunsMissingControlWithVerifiedCompilation
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#staticProofResumeRejectsMalformedOriginalControlPath
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - scripts/run-component-suites.ps1
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/screens/GameTitleLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/seat/SeatFactLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/screens/GameTitleLayoutTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/SeatFactLayoutTest.java
```

</details>

<details>
<summary><strong>Controale revizuite — proprietatea JVM și versiunea Android</strong></summary>

```yaml
testChanges:
  - id: GOV-JVM-OWNERSHIP-EN
    status: VERIFIED
    base: 27dfcc6d57224df957a12145fd8b6afdd33cda2e
    expires: 2027-01-06
    reason: Corectează coeziunea pachetelor și spațierea declarațiilor, păstrează proprietatea suitelor și verifică topologia regenerată a cititorilor.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries,DocumentationPolicyGovernanceTest#capabilityEvidenceFollowsNativeTestLevelsAndCollections,AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses,LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination,ReleaseRagPlatformGovernanceTest#releaseGuideExplainsTempQualificationBeforePromotionAndCanonicalReporting,AtfSourceQualityGovernanceTest#lexicalGuardFindsRealViolationsAndIgnoresExamples,DocumentationPolicyGovernanceTest#capabilityEvidenceDetectsLostLevelAndMisdirectedTask,AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands,LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage" -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: true
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#capabilityEvidenceFollowsNativeTestLevelsAndCollections
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses
        - atf.release.tools.recovery.LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#releaseGuideExplainsTempQualificationBeforePromotionAndCanonicalReporting
      negative:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#lexicalGuardFindsRealViolationsAndIgnoresExamples
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#capabilityEvidenceDetectsLostLevelAndMisdirectedTask
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands
        - atf.release.tools.recovery.LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/README.md
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseHardStopComponentTest.java
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseHardStopComponentTest.java
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
  - id: GOV-JVM-OWNERSHIP-RO
    status: VERIFIED
    base: 1254df4e430ed686f5722a41c111c21ee3b447f9
    expires: 2027-01-06
    reason: Corectează coeziunea pachetelor și spațierea declarațiilor, păstrează proprietatea suitelor și verifică topologia regenerată a cititorilor.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries,DocumentationPolicyGovernanceTest#capabilityEvidenceFollowsNativeTestLevelsAndCollections,AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses,LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination,ReleaseRagPlatformGovernanceTest#releaseGuideExplainsTempQualificationBeforePromotionAndCanonicalReporting,AtfSourceQualityGovernanceTest#lexicalGuardFindsRealViolationsAndIgnoresExamples,DocumentationPolicyGovernanceTest#capabilityEvidenceDetectsLostLevelAndMisdirectedTask,AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands,LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage" -Dsurefire.failIfNoSpecifiedTests=false test'
    allowDelete: true
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#capabilityEvidenceFollowsNativeTestLevelsAndCollections
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses
        - atf.release.tools.recovery.LangGraphReleaseHardStopComponentTest#recoversSealedStagesAfterForcedTermination
        - atf.tests.governance.documentation.release.ReleaseRagPlatformGovernanceTest#releaseGuideExplainsTempQualificationBeforePromotionAndCanonicalReporting
      negative:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#lexicalGuardFindsRealViolationsAndIgnoresExamples
        - atf.tests.governance.documentation.DocumentationPolicyGovernanceTest#capabilityEvidenceDetectsLostLevelAndMisdirectedTask
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands
        - atf.release.tools.recovery.LangGraphReleaseHardStopComponentTest#excludesLiveCommandsBeforeRetryingUnacceptedStage
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/README.md
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseHardStopComponentTest.java
      - release-tools/src/test/java/atf/release/tools/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseHardStopComponentTest.java
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
  - id: WHIST-027-ANDROID-VERSION-EN
    status: VERIFIED
    base: 27dfcc6d57224df957a12145fd8b6afdd33cda2e
    expires: 2027-01-06
    reason: Crește codul și versiunea Android pentru următoarea versiune minoră eligibilă conform politicii bazate pe diferențe.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention,ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-027-ANDROID-VERSION-RO
    status: VERIFIED
    base: 1254df4e430ed686f5722a41c111c21ee3b447f9
    expires: 2027-01-06
    reason: Crește codul și versiunea Android pentru următoarea versiune minoră eligibilă conform politicii bazate pe diferențe.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention,ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - whist-lab-app/app/build.gradle
```

</details>

<a id="gov-shared-source-hardening"></a>
<details>
<summary><strong>Ramura engleză: calificarea algoritmilor comuni și a lotului de surse</strong></summary>

```yaml
testChanges:
  - id: GOV-SHARED-SOURCE-HARDENING
    status: VERIFIED
    base: 0f4f588dbc18aec6cc74a10fa84128aae7b08324
    expires: 2027-01-03
    reason: >-
      Califică algoritmii Java comuni și analiza într-un singur lot, selecția componentelor, harta dependențelor Maven și responsabilul pentru continuitatea web. Păstrează pragurile, diagnosticele și protocolul probelor originale din Whist.
    proof: "mvn -o -Datf.test.heap.max=512m -pl atf-tests -am -Dtest=DocumentationGovernanceCliComponentTest,DocumentationPolicyGovernanceTest,DocumentationOwnershipComponentTest,FeedbackIndexGovernanceTest,FeedbackIndexUnitTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLanguageComponentTest,GovernanceLibraryAdoptionTest,AtfSourceQualityGovernanceTest,JvmInventoryCliComponentTest,PlatformLibraryIntegrityTest,GradleAuditGovernanceTest,ModuleBoundaryGovernanceTest,PackageCohesionGovernanceTest,JavaMethodSpacingUnitTest,JavaMethodSpacingComponentTest,TestLayerGovernanceTest,TestLayerSyntaxTest,AtfCollectionOwnershipComponentTest,TestChangeDomainComponentTest,DocumentedModuleMapGovernanceTest,DocumentationProseGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#reviewedDomainsPreserveChecksAndKeepTheirPathsDisjoint
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#rootMapMatchesTheBuildDeclarations
        - atf.tests.governance.documentation.DocumentationProseGovernanceTest#ownerReadmesKeepRapidScanProseWithinTheDocumentedLimit
      negative:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#renamedLegacyCopiesAreRejectedAndRepairRestoresSharedOwnership
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#uncoveredAndAmbiguousDomainChangesRemainBlocked
    paths:
      - README.md
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/TestChangeDomainComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - pom.xml
      - atf-tests/pom.xml
      - lib/library-provenance.json
      - lib/atf-core-1.0.0-c6.jar
      - lib/atf-core-1.0.0-c6.pom
      - lib/atf-governance-kit-1.0.0-g3.jar
      - lib/atf-governance-kit-1.0.0-g3.pom
      - lib/README.Governance.md
      - lib/README.Core.md
      - atf-tests/src/main/java/atf/tests/quality/QualityXml.java
      - atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java
      - atf-tests/src/main/java/atf/tests/quality/MavenQualitySources.java
      - atf-tests/src/main/java/atf/tests/quality/gradle/GradleQualityInventory.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/gradle/GradleQualityInventoryComponentTest.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java
      - atf-tests/src/main/java/atf/tests/documentation/ownership/DocumentationOwnershipRules.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/FeedbackIndexRules.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/main/java/atf/tests/jvm/AtfJavaSourceInventory.java
      - atf-tests/src/main/java/atf/tests/jvm/JavaMethodSpacing.java
      - atf-tests/src/main/java/atf/tests/jvm/JvmArchitecture.java
      - atf-tests/src/main/java/atf/tests/jvm/JvmSourceInventory.java
      - atf-tests/src/main/java/atf/tests/jvm/PackageCohesionRules.java
      - atf-tests/src/main/java/atf/tests/jvm/SourceQualityRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/ParserCostProbe.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerSyntaxTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/android/AndroidJavaApiGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - docs/ATF_Governance_Library.md
      - docs/governance/ATF_TestChangesBaseline.md
      - docs/feedback/ATF_Governance.md
      - docs/feedback/README.md
      - atf-tests/README.md
```

</details>

<a id="gov-shared-source-hardening-ro"></a>
<details>
<summary><strong>Ramura română: calificarea algoritmilor comuni și a lotului de surse</strong></summary>

```yaml
testChanges:
  - id: GOV-SHARED-SOURCE-HARDENING-RO
    status: VERIFIED
    base: a00af25f6b00e86f8b5ad683df7713c46a445487
    expires: 2027-01-03
    reason: >-
      Califică algoritmii Java comuni și analiza într-un singur lot, selecția componentelor, harta dependențelor Maven și responsabilul pentru continuitatea web. Păstrează pragurile, diagnosticele și protocolul probelor originale din Whist.
    proof: "mvn -o -Datf.test.heap.max=512m -pl atf-tests -am -Dtest=DocumentationGovernanceCliComponentTest,DocumentationPolicyGovernanceTest,DocumentationOwnershipComponentTest,FeedbackIndexGovernanceTest,FeedbackIndexUnitTest,DocumentationAnchorGovernanceTest,DocumentationLinkGovernanceTest,DocumentationLanguageComponentTest,GovernanceLibraryAdoptionTest,AtfSourceQualityGovernanceTest,JvmInventoryCliComponentTest,PlatformLibraryIntegrityTest,GradleAuditGovernanceTest,ModuleBoundaryGovernanceTest,PackageCohesionGovernanceTest,JavaMethodSpacingUnitTest,JavaMethodSpacingComponentTest,TestLayerGovernanceTest,TestLayerSyntaxTest,AtfCollectionOwnershipComponentTest,TestChangeDomainComponentTest,DocumentedModuleMapGovernanceTest,DocumentationProseGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#reviewedDomainsPreserveChecksAndKeepTheirPathsDisjoint
        - atf.tests.governance.documentation.factual.DocumentedModuleMapGovernanceTest#rootMapMatchesTheBuildDeclarations
        - atf.tests.governance.documentation.DocumentationProseGovernanceTest#ownerReadmesKeepRapidScanProseWithinTheDocumentedLimit
      negative:
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#renamedLegacyCopiesAreRejectedAndRepairRestoresSharedOwnership
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#missingOrUnreviewedDependenciesCannotAuthorizeReuse
        - atf.tests.governance.source.changes.domains.TestChangeDomainComponentTest#uncoveredAndAmbiguousDomainChangesRemainBlocked
    paths:
      - README.md
      - atf-tests/src/test/java/atf/tests/governance/source/changes/domains/TestChangeDomainComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - pom.xml
      - atf-tests/pom.xml
      - lib/library-provenance.json
      - lib/atf-core-1.0.0-c6.jar
      - lib/atf-core-1.0.0-c6.pom
      - lib/atf-governance-kit-1.0.0-g3.jar
      - lib/atf-governance-kit-1.0.0-g3.pom
      - lib/README.Governance.md
      - lib/README.Core.md
      - atf-tests/src/main/java/atf/tests/quality/QualityXml.java
      - atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java
      - atf-tests/src/main/java/atf/tests/quality/MavenQualitySources.java
      - atf-tests/src/main/java/atf/tests/quality/gradle/GradleQualityInventory.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/gradle/GradleQualityInventoryComponentTest.java
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationInventory.java
      - atf-tests/src/main/java/atf/tests/documentation/ownership/DocumentationOwnershipRules.java
      - atf-tests/src/main/java/atf/tests/documentation/policy/FeedbackIndexRules.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibrarySurface.java
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - atf-tests/src/main/java/atf/tests/jvm/AtfJavaSourceInventory.java
      - atf-tests/src/main/java/atf/tests/jvm/JavaMethodSpacing.java
      - atf-tests/src/main/java/atf/tests/jvm/JvmArchitecture.java
      - atf-tests/src/main/java/atf/tests/jvm/JvmSourceInventory.java
      - atf-tests/src/main/java/atf/tests/jvm/PackageCohesionRules.java
      - atf-tests/src/main/java/atf/tests/jvm/SourceQualityRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerRules.java
      - atf-tests/src/test/java/atf/tests/governance/source/ParserCostProbe.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerSyntaxTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/android/AndroidJavaApiGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - docs/ATF_Governance_Library.md
      - docs/governance/ATF_TestChangesBaseline.md
      - docs/feedback/ATF_Governance.md
      - docs/feedback/README.md
      - atf-tests/README.md
```

</details>

<details>
<summary><strong>SPEC-02: punctaj unitar și reluare din checkpoint</strong></summary>

```yaml
testChanges:
  - id: SPEC-02-SHIFTLEFT
    status: VERIFIED
    base: c23a7d6e4507a2064460e5a8d48374059c99572a
    expires: 2027-01-03
    reason: >-
      Mută calculul determinist al scorului în teste unitare, verifică istoricul și reluarea cu checkpointuri controlate și retrage lansatoarele E2E Android de partidă completă.
    proof: "mvn -o -pl atf-tests,atf-test-android -am -Dtest=GradleAuditGovernanceTest,RecordsFixturesComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    allowDelete: true
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryReadsOneNamedCellInBothLocales
      negative:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#rawUnitTaskRejectsIncompleteDynamicOrAmbiguousSelectors
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryRejectsWrongSeatWrongTotalAndStaleHand
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteRomanianExpertE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteWhistLabMatchE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/RomanianMenuOptionsE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/WhistLabContinuationTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
      - atf-tests/src/test/java/atf/tests/governance/configuration/ConfigurationLocationComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-ui-browser/pages/WhistRecordsFixture.java
      - atf-ui-browser/pages/verify-records.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - config/test-collections.json
      - scripts/run-complete-match.ps1
      - scripts/run-romanian-expert.ps1
      - scripts/run-whist-ai-validation.ps1
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryCheckpointTest.java
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/RomanianScoringUnitTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/SymmetricSeriesComponentTest.java
  - id: SPEC-02-SHIFTLEFT-RO
    status: VERIFIED
    base: 8b2e2bedf60a9f1b7d0081eb18834978b1b70dd2
    expires: 2027-01-03
    reason: >-
      Mută calculul determinist al scorului în teste unitare, verifică istoricul și reluarea cu checkpointuri controlate și retrage lansatoarele E2E Android de partidă completă.
    proof: "mvn -o -pl atf-tests,atf-test-android -am -Dtest=GradleAuditGovernanceTest,RecordsFixturesComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    allowDelete: true
    checks:
      positive:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#everyGradleTestClassHasOneExplicitLayerAndAnAuditedBase
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryReadsOneNamedCellInBothLocales
      negative:
        - atf.tests.governance.source.gradle.GradleAuditGovernanceTest#rawUnitTaskRejectsIncompleteDynamicOrAmbiguousSelectors
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryRejectsWrongSeatWrongTotalAndStaleHand
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteRomanianExpertE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/CompleteWhistLabMatchE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/RomanianMenuOptionsE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/WhistLabContinuationTest.java
      - atf-test-android/src/test/java/atf/android/e2e/records/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
      - atf-tests/src/test/java/atf/tests/governance/configuration/ConfigurationLocationComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/gradle/GradleAuditGovernanceTest.java
      - atf-ui-browser/pages/WhistRecordsFixture.java
      - atf-ui-browser/pages/verify-records.mjs
      - atf-ui-browser/tests/match-continuity.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - config/test-collections.json
      - scripts/run-complete-match.ps1
      - scripts/run-romanian-expert.ps1
      - scripts/run-whist-ai-validation.ps1
      - whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryCheckpointTest.java
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/RomanianScoringUnitTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/SymmetricSeriesComponentTest.java
```

</details>

## GOV-QUALITY-DECODER-20261203 — decodarea comună a rapoartelor native

Proba originală a executat selecția declarată. [Feedbackul arhivat al proiectului](https://github.com/crististefanita/whist/blob/1e00b69633a02934beb8ea54714599ef68752e67/docs/feedback/ATF_Governance.md) păstrează identitatea sursei și a raportului.

<details>
<summary><strong>Control tehnic — main</strong></summary>

```yaml
testChanges:
  - id: GOV-QUALITY-DECODER-20261203
    status: VERIFIED
    base: 9d5327cbcbd8f02a4e1992e88a543d7cbb7fee8a
    expires: 2026-12-17
    reason: >-
      Deleagă schemele și faptele rapoartelor native către decodorul comun, păstrând inventarul exact de surse și bytecode, localizarea SpotBugs la nivel de clasă, aparițiile CPD, diagnosticele originale și probele negative/cu remediere.
    proof: "mvn -o -Datf.test.heap.max=512m -pl atf-tests -am -Dtest=NativeQualityReportUnitTest,NativeQualityReportComponentTest,GovernanceLibraryAdoptionTest,AtfCollectionOwnershipComponentTest,DocumentationProseGovernanceTest,DocumentedModuleMapGovernanceTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#nativeFindingsRemainObservationsWithOriginalLocations
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#nativeWrapperPreservesSharedDiagnosticsAndAcceptsTheRepair
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#consumerSourcesCannotShadowTheSharedImplementation
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar
      negative:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#cliRejectsFailedProducersMissingMetadataAndStaleReports
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#renamedLegacyCopiesAreRejectedAndRepairRestoresSharedOwnership
    paths:
      - pom.xml
      - atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Control tehnic — main_RO</strong></summary>

```yaml
testChanges:
  - id: GOV-QUALITY-DECODER-20261203-RO
    status: VERIFIED
    base: 4d843200c9fd0f74d7cd44d7990b1546fc49c881
    expires: 2026-12-17
    reason: >-
      Deleagă schemele și faptele rapoartelor native către decodorul comun, păstrând inventarul exact de surse și bytecode, localizarea SpotBugs la nivel de clasă, aparițiile CPD, diagnosticele originale și probele negative/cu remediere.
    proof: "mvn -o -Datf.test.heap.max=512m -pl atf-tests -am -Dtest=NativeQualityReportUnitTest,NativeQualityReportComponentTest,GovernanceLibraryAdoptionTest,AtfCollectionOwnershipComponentTest,DocumentationProseGovernanceTest,DocumentedModuleMapGovernanceTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#nativeFindingsRemainObservationsWithOriginalLocations
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#loadedPublicationAndHistoricalCorePinMatchPhysicalProvenance
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#nativeWrapperPreservesSharedDiagnosticsAndAcceptsTheRepair
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#consumerSourcesCannotShadowTheSharedImplementation
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#standaloneCompilerUsesThePinnedBridgeAndRejectsAMissingJar
      negative:
        - atf.tests.governance.source.quality.NativeQualityReportComponentTest#cliRejectsFailedProducersMissingMetadataAndStaleReports
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
        - atf.tests.governance.library.GovernanceLibraryAdoptionTest#renamedLegacyCopiesAreRejectedAndRepairRestoresSharedOwnership
    paths:
      - pom.xml
      - atf-tests/src/main/java/atf/tests/quality/NativeQualityReports.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/NativeQualityReportUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## GOV-RECORDS-HISTORY-20261204 — Observarea celulelor din istoricul scorului

Componenta de observație citește celulele istoricului pentru verificările Android. Controlul păstrează regula de opt fișiere pe pachet și verifică interpretarea scorului în ambele limbi.

<details>
<summary><strong>Control tehnic — main</strong></summary>

```yaml
testChanges:
  - id: GOV-RECORDS-HISTORY-20261204
    status: VERIFIED
    allowDelete: true
    base: 9d5327cbcbd8f02a4e1992e88a543d7cbb7fee8a
    expires: 2026-12-17
    reason: >-
      Move the existing Android score history reader into its own package and update both imports. Retain every test identity, the original observation contract and the eight-file cohesion limit.
    proof: "mvn -o -pl atf-tests,atf-test-android -am -Dtest=RecordsFixturesComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryReadsOneNamedCellInBothLocales
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
      negative:
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryRejectsWrongSeatWrongTotalAndStaleHand
        - atf.tests.governance.source.PackageCohesionGovernanceTest#unreviewedPackagePassesAtEightFilesAndRejectsTheNinth
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/history/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
```

</details>

<details>
<summary><strong>Control tehnic — main_RO</strong></summary>

```yaml
testChanges:
  - id: GOV-RECORDS-HISTORY-20261204-RO
    status: VERIFIED
    allowDelete: true
    base: 4d843200c9fd0f74d7cd44d7990b1546fc49c881
    expires: 2026-12-17
    reason: >-
      Move the existing Android score history reader into its own package and update both imports. Retain every test identity, the original observation contract and the eight-file cohesion limit.
    proof: "mvn -o -pl atf-tests,atf-test-android -am -Dtest=RecordsFixturesComponentTest,AtfSourceQualityGovernanceTest,PackageCohesionGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryReadsOneNamedCellInBothLocales
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.PackageCohesionGovernanceTest#currentProjectUsesNoCohesionExceptions
      negative:
        - atf.android.e2e.records.RecordsFixturesComponentTest#firstHandHistoryRejectsWrongSeatWrongTotalAndStaleHand
        - atf.tests.governance.source.PackageCohesionGovernanceTest#unreviewedPackagePassesAtEightFilesAndRejectsTheNinth
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/records/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/history/HistoryCellObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/records/RecordsFixturesComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseHomeE2eTest.java
```

</details>

<details>
<summary><strong>Calificarea livrării — finalizarea observată a comenzilor</strong></summary>

```yaml
testChanges:
  - id: RAG-EXIT-BASED-QUALIFICATION
    status: VERIFIED
    base: 27dfcc6d57224df957a12145fd8b6afdd33cda2e
    expires: 2027-01-06
    reason: Califică comenzile pe baza rezultatelor obținute la încheiere și păstrează controalele de anulare, limită de timp explicită și izolare a dispozitivului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=BrowserToolchainComponentTest#javaAndMavenVersionsPrecedeBrowserPreparation,AndroidReleasePreflightComponentTest#signedPreflightUsesOnlyTheExistingExactTransport,AdbClientContractTest#acceptsTheExplicitNoDeadlineValueAndRejectsNegativeTimeouts,CommandProcessComponentTest#cancellingAnUnboundedCommandStopsTheOwnedTree,AndroidReleasePreflightComponentTest#controlledProcessSeparatesReadinessTimeoutAndOriginalFailure,BrowserToolchainComponentTest#missingOldAliasAndInterruptedToolsCannotPassOrMaskOriginalCauses,LauncherCapabilitiesComponentTest#requiredToolsResolveBeforeVersionProbesAndBeforeLauncherPreparation,LauncherCapabilitiesComponentTest#missingMalformedAndUnpinnedToolsAreRejectedBeforeExpensiveWork" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#javaAndMavenVersionsPrecedeBrowserPreparation
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#signedPreflightUsesOnlyTheExistingExactTransport
        - atf.android.AdbClientContractTest#acceptsTheExplicitNoDeadlineValueAndRejectsNegativeTimeouts
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#requiredToolsResolveBeforeVersionProbesAndBeforeLauncherPreparation
      negative:
        - atf.android.process.CommandProcessComponentTest#cancellingAnUnboundedCommandStopsTheOwnedTree
        - atf.tests.governance.documentation.release.rag.scope.AndroidReleasePreflightComponentTest#controlledProcessSeparatesReadinessTimeoutAndOriginalFailure
        - atf.tests.browser.toolchain.BrowserToolchainComponentTest#missingOldAliasAndInterruptedToolsCannotPassOrMaskOriginalCauses
        - atf.tests.governance.support.LauncherCapabilitiesComponentTest#missingMalformedAndUnpinnedToolsAreRejectedBeforeExpensiveWork
    paths:
      - atf-test-android/src/test/java/atf/android/AdbClientContractTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistReleaseSmokeE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriver.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/actions/AndroidUiActionsComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidContext.java
      - atf-test-android/src/test/java/atf/android/e2e/release/isolation/ReleaseDeviceHandoff.java
      - atf-test-android/src/test/java/atf/android/e2e/release/isolation/ReleaseDeviceHandoffComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/isolation/ReleaseTestDataBoundary.java
      - atf-test-android/src/test/java/atf/android/process/CommandProcessComponentTest.java
      - atf-test-android/src/test/java/atf/android/suites/AndroidDisplayComponentSuite.java
      - atf-test-android/tools/AndroidDeviceSetup.psm1
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/test/java/atf/tests/browser/toolchain/BrowserToolchainComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagEvaluatorProbe.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/AchievementOwnerComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/NativeSourceProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/SharedPresentationComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistSurfaceAdapterComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidUserOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ReleasePublicationSealComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/VisualContractScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/context/QualifiedCatalogContextComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/io/SnapshotIoComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/launcher/LauncherFixtureUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metadata/ReleaseMetadataComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/DigestReadComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/QualificationCostComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/versioning/ReleaseVersionComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/web/WebReleaseDossierComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/ai/AiSampleEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/language/SourceLanguageUnitTest.java
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/support/LauncherCapabilitiesComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/uiadapter/SharedMenuHistoryComponentTest.java
      - atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java
      - atf-tests/src/test/resources/toolchain/browser-toolchain-contract.ps1
      - atf-tests/tools/android-e2e-provenance.test.mjs
      - atf-tests/tools/android-package-registration.test.mjs
      - atf-tests/tools/android-user-ownership.test.mjs
      - atf-tests/tools/android-user-readiness.test.mjs
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/component-compiler-scope.test.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/component-selection.test.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/fixture-process.test.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/qualification-costs.test.mjs
      - atf-tests/tools/seal-reader.test.mjs
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/tools/workflow-test-change-admission.test.mjs
      - config/launcher-fixture-profile.json
      - release-tools/src/test/java/atf/release/tools/LangGraphShadowCheckpointComponentTest.java
      - scripts/AtfAndroidUserOwnership.ps1
      - scripts/AtfBrowserToolchain.ps1
      - scripts/AtfLauncherCapabilities.ps1
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
```

</details>

<details>
<summary><strong>Ceasul comun pentru animația levatei</strong></summary>

```yaml
testChanges:
  - id: WHIST-027-TRICK-PLAYBACK
    status: VERIFIED
    base: 27dfcc6d57224df957a12145fd8b6afdd33cda2e
    expires: 2027-01-06
    reason: Verifică animația livrată a levatei cu o limită deterministă pentru cadrul următor și păstrează respingerea independentă a ștergerii premature a levatei.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes+trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#scoreTextAdapterKeepsLocalizedActionsAtLargerWebSizes
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.SharedPresentationComponentTest#trickPlaybackRejectsPrematureClearingAndKeepsCollectionOrigins
    paths:
      - atf-ui-browser/tests/trick-playback.mjs
```

</details>

## WHIST-DOC-GROUPS-20261209

```yaml
testChanges:
  - id: WHIST-DOC-GROUPS-20261209-EN
    status: VERIFIED
    base: 23856c85ab015144a907058ed9274bd1062c6146
    expires: 2027-03-09
    reason: Aplică pragul documentar al bibliotecii comune, verifică indexurile și exclude rapoartele generate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape+ninthGuideOrChildGroupIsRejectedWithoutCountingGeneratedReports" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape
      negative:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ninthGuideOrChildGroupIsRejectedWithoutCountingGeneratedReports
    paths:
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
  - id: WHIST-DOC-GROUPS-20261209-RO
    status: VERIFIED
    base: 87fd7b7e872a3808ef140b966cb262e3a700e55e
    expires: 2027-03-09
    reason: Aplică pragul documentar al bibliotecii comune și aliniază adaptoarele de componentă la contractul Node al ediției române.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape+ninthGuideOrChildGroupIsRejectedWithoutCountingGeneratedReports,ComponentEvidenceScopeComponentTest#verboseNodeRunDrainsBothStreamsFromTheSelectedDirectory+nonZeroNodeExitKeepsTheChildDiagnostic" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#verboseNodeRunDrainsBothStreamsFromTheSelectedDirectory
      negative:
        - atf.tests.governance.documentation.DocumentationReadmeStructureGovernanceTest#ninthGuideOrChildGroupIsRejectedWithoutCountingGeneratedReports
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nonZeroNodeExitKeepsTheChildDiagnostic
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - config/atf-component-reader-seals.json
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
```

<details>
<summary><strong>Admiterea loturilor de zero și verificarea cărților în browser</strong></summary>

```yaml
testChanges:
  - id: WHIST-ZERO-PAIRED-EN
    status: VERIFIED
    base: 972d48699ad13b2f63c0ed456e63dacfc50f77e3
    expires: 2027-01-15
    reason: The cohort receipt keeps separate denominators and refuses overlapping seeds before publication. The Gradle run preserves original paired outcomes for both cohorts.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ZeroMatchQualificationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.ZeroMatchQualificationComponentTest#admitsDistinctCohortsWithIndependentDenominators
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.ZeroMatchQualificationComponentTest#refusesOverlapBeforePublishingTheSummary
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/ZeroMatchQualificationComponentTest.java
      - whist-lab-app/ai-lab/tools/qualification/zero-match-summary.mjs
      - whist-lab-app/ai-lab/tools/qualification/zero-match-summary.test.mjs
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPair.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPairedMatchTest.java
  - id: WHIST-BROWSER-CARD-REACH-EN
    status: VERIFIED
    base: 972d48699ad13b2f63c0ed456e63dacfc50f77e3
    expires: 2027-01-15
    reason: Proba responsivă verifică fiecare carte din mâna maximă și fontul afișat. Controalele păstrează măsurătorile și resping decuparea sau observațiile expirate. Capturile din Chrome Android califică afișarea regulii candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned+nativeContentMeasurementsRejectClippingAndLateOwners" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
    paths:
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
  - id: WHIST-ZERO-PAIRED-RO
    status: VERIFIED
    base: b82b9ea72332beebdfd1901d2718e0aa0c7a7216
    expires: 2027-01-15
    reason: The cohort receipt keeps separate denominators and refuses overlapping seeds before publication. The Gradle run preserves original paired outcomes for both cohorts.
    proof: 'mvn -o -pl atf-tests -am -Dtest=ZeroMatchQualificationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.ZeroMatchQualificationComponentTest#admitsDistinctCohortsWithIndependentDenominators
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.ZeroMatchQualificationComponentTest#refusesOverlapBeforePublishingTheSummary
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/ZeroMatchQualificationComponentTest.java
      - whist-lab-app/ai-lab/tools/qualification/zero-match-summary.mjs
      - whist-lab-app/ai-lab/tools/qualification/zero-match-summary.test.mjs
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPair.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/zero/ZeroMatchPairedMatchTest.java
  - id: WHIST-BROWSER-CARD-REACH-RO
    status: VERIFIED
    base: b82b9ea72332beebdfd1901d2718e0aa0c7a7216
    expires: 2027-01-15
    reason: Proba responsivă verifică fiecare carte din mâna maximă și fontul afișat. Controalele păstrează măsurătorile și resping decuparea sau observațiile expirate. Capturile din Chrome Android califică afișarea regulii candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned+nativeContentMeasurementsRejectClippingAndLateOwners" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
    paths:
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
```

</details>

<details>
<summary><strong>Layout web, metadate de lansare și proprietatea probelor Zero Match</strong></summary>

```yaml
testChanges:
  - id: WHIST-WIDE-LAYOUT-EN
    status: VERIFIED
    base: f811ee0839f0253c24181947208deb6910d9c15f
    expires: 2027-01-15
    reason: Admite lățimile măsurate pe desktop și respinge dimensiunile invalide. Verifică metadatele de lansare, proprietatea probelor Zero Match și inventarul Web.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned+nativeContentMeasurementsRejectClippingAndLateOwners,NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections+immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs,ReleaseMetadataComponentTest,AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames+realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership+currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-ui-browser/tests/fixtures.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/suites/components/AtfProvenanceComponentSuite.java
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-component-collections.json
      - atf-tests/tools/atf-component-dependencies.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-WIDE-LAYOUT-RO
    status: VERIFIED
    base: 9b5a5c0f3f999714770137bc6e731aa6a2b12585
    expires: 2027-01-15
    reason: Admite lățimile măsurate pe desktop și respinge dimensiunile invalide. Verifică metadatele de lansare, proprietatea probelor Zero Match și inventarul Web.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned+nativeContentMeasurementsRejectClippingAndLateOwners,NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections+immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs,ReleaseMetadataComponentTest,AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames+realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership+currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#webAndNativePortablePortsKeepMeasuredGeometryFacesAndGesturesAligned
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#positiveInventoriesPartitionEveryAtfComponentWithoutChangingLeafNames
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#portableWebInventoryChecksHashesPathsAndEvidenceOwnership
        - atf.tests.governance.documentation.release.web.WebReleaseDossierComponentTest#currentWebDossierHasOneIllustratedFlowAndNoComponentCaptures
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistSurfaceAdapterComponentTest#nativeContentMeasurementsRejectClippingAndLateOwners
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-ui-browser/tests/fixtures.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java
      - atf-ui-browser/tests/whist-surface-contract.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-tests/src/test/java/atf/tests/suites/components/AtfProvenanceComponentSuite.java
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-component-collections.json
      - atf-tests/tools/atf-component-dependencies.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Reluare Whist Pages și dovezi Reporting</strong></summary>

```yaml
testChanges:
  - id: WHIST-PAGES-RESUME-EN
    status: VERIFIED
    base: 3ab3d49a142834d82ab8e667b1b52b547be06099
    expires: 2027-01-15
    reason: Verifică tura rămasă a botului pe salvarea nativă și verifică dovada exactă de adoptare Reporting înainte de reutilizarea pe metodă.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections,ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-ui-browser/pages/WhistRecordsFixture.java
      - atf-ui-browser/pages/verify-records.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
  - id: WHIST-PAGES-RESUME-RO
    status: VERIFIED
    base: 48a74f761cb325975736cf9de444440e3fb73dd1
    expires: 2027-01-15
    reason: Verifică tura rămasă a botului pe salvarea nativă și verifică dovada exactă de adoptare Reporting înainte de reutilizarea pe metodă.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections,ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.NativeSourceProvenanceComponentTest#presentationOwnersSelectOnlyAffectedCollections
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - atf-ui-browser/pages/WhistRecordsFixture.java
      - atf-ui-browser/pages/verify-records.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Comparația reluării calificării Whist</strong></summary>

```yaml
testChanges:
  - id: WHIST-0322-COORDINATORS-EN
    status: VERIFIED
    base: 84d4a195f69cf1ff8a28524c558fb2e95568345c
    expires: 2027-01-15
    reason: Qualify pinned APK metadata and protect accepted recovery receipts through coordinator changes.
    proof: 'mvn -o -pl atf-tests,release-tools -am "-Dtest=ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses
      negative:
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0322-COORDINATORS-RO
    status: VERIFIED
    base: 3eed12f6615f6e57680b752aadde0b6ff61c2947
    expires: 2027-01-15
    reason: Qualify pinned APK metadata and protect accepted recovery receipts through coordinator changes.
    proof: 'mvn -o -pl atf-tests,release-tools -am "-Dtest=ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses
      negative:
        - atf.release.tools.recovery.LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Versiunea APK Android 0.32.3</strong></summary>

```yaml
testChanges:
  - id: WHIST-0323-ANDROID-EN
    status: VERIFIED
    base: 352b7f2538bf13506b83caac6560689b9c9f8f43
    expires: 2027-01-15
    reason: Leagă probele native Android de identitatea noii versiuni a APK-ului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,ReleaseRagProvenanceComponentTest#aMalformedReleaseVersionPatternBlocksPolicyWithoutCrashingTheEvaluator" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#aMalformedReleaseVersionPatternBlocksPolicyWithoutCrashingTheEvaluator
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0323-ANDROID-RO
    status: VERIFIED
    base: 155302cb291da277ee1336ea0d450ebbcc2f4428
    expires: 2027-01-15
    reason: Leagă probele native Android de identitatea noii versiuni a APK-ului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,ReleaseRagProvenanceComponentTest#aMalformedReleaseVersionPatternBlocksPolicyWithoutCrashingTheEvaluator" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.documentation.release.rag.ReleaseRagProvenanceComponentTest#aMalformedReleaseVersionPatternBlocksPolicyWithoutCrashingTheEvaluator
    paths:
      - whist-lab-app/app/build.gradle
```

</details>

<details>
<summary><strong>Reluarea calificării 0.32.4</strong></summary>

```yaml
testChanges:
  - id: WHIST-0324-RAG-21-EN
    status: VERIFIED
    base: 22b545aeb86fe6074ecbe93b78de4019d5f241e7
    expires: 2027-01-15
    reason: Preserve admitted published and same-source PASS captures across a JVM interruption and qualify the renewed reader seals and Android version metadata.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures+transientCheckpointLockRetriesTheSameAtomicReplacement,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
      negative:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#transientCheckpointLockRetriesTheSameAtomicReplacement
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - whist-lab-app/app/build.gradle
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0324-RAG-21-RO
    status: VERIFIED
    base: f9fe46ce652a737e95265392d76e6104ca2ce2d8
    expires: 2027-01-15
    reason: Preserve admitted published and same-source PASS captures across a JVM interruption and qualify the renewed reader seals and Android version metadata.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures+transientCheckpointLockRetriesTheSameAtomicReplacement,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification,AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
      negative:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#transientCheckpointLockRetriesTheSameAtomicReplacement
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationCheckpoint.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - whist-lab-app/app/build.gradle
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>


<details>
<summary><strong>0.33.0 native hand layout and dependency preflight</strong></summary>

```yaml
testChanges:
  - id: WHIST-0330-HAND-RAG-EN
    status: VERIFIED
    base: 2543abe89e7cdbc39923e7f771ff6b708c66dd7b
    expires: 2027-01-15
    reason: Bind the measured native hand, its Android routes and dependency preflight to the reviewed candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceView.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandFan.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/MeasuredHandLayout.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-catalog-repair-profile.json
      - atf-tests/tools/component-evidence-scope.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0330-HAND-RAG-RO
    status: VERIFIED
    base: b73fc8ecbf7c41928dc9337f0f32334d29a04227
    expires: 2027-01-15
    reason: Bind the measured native hand, its Android routes and dependency preflight to the reviewed candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceView.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/HandFan.java
      - whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/MeasuredHandLayout.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-catalog-repair-profile.json
      - atf-tests/tools/component-evidence-scope.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.1 corpus selection and repeatable completion</strong></summary>

```yaml
testChanges:
  - id: WHIST-0331-CORPUS-RAG-EN
    status: VERIFIED
    base: 4985b08945657eee1acd1920d5ae836043cbe8a3
    expires: 2027-01-15
    reason: Bind source-scoped corpus selection, idempotent completion publication and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0331-CORPUS-RAG-RO
    status: VERIFIED
    base: b02591a91ff23aacae6d1b81eb3e55021ac9b712
    expires: 2027-01-15
    reason: Bind source-scoped corpus selection, idempotent completion publication and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.2 release-tools checkpoint and stage verification</strong></summary>

```yaml
testChanges:
  - id: WHIST-0332-TOOLS-RAG-EN
    status: VERIFIED
    base: 691c6b67253900c8509dd6133689638a104d5b8f
    expires: 2027-01-15
    reason: Bind release-tools invocation repair, exactly-once verification of fresh stages and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0332-TOOLS-RAG-RO
    status: VERIFIED
    base: e7fa14cf3f10ea5982cec71db7869aa369f11207
    expires: 2027-01-15
    reason: Bind release-tools invocation repair, exactly-once verification of fresh stages and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.3 controlled fixture inputs and receipt-chain admission</strong></summary>

```yaml
testChanges:
  - id: WHIST-0333-INPUTS-RAG-EN
    status: VERIFIED
    base: 8f8e14e18e1bad1ff6cb8a15dd600ccdb17b1585
    expires: 2027-01-15
    reason: Bind isolated inventory, documentation and recovery invocation inputs, chain-first LangGraph resume and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0333-INPUTS-RAG-RO
    status: VERIFIED
    base: bc0131ebe31d86475ad2bf55879aac3d70b2662a
    expires: 2027-01-15
    reason: Bind isolated inventory, documentation and recovery invocation inputs, chain-first LangGraph resume and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.4 isolated review and recovery inputs</strong></summary>

```yaml
testChanges:
  - id: WHIST-0334-INVENTORY-RAG-EN
    status: VERIFIED
    base: eef4eac7d80d4b5e65a9f3c32caf09fe3a55a1ca
    expires: 2027-01-15
    reason: Bind isolated review and invocation-recovery methods, candidate member digests and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0334-INVENTORY-RAG-RO
    status: VERIFIED
    base: 5b96bc587820c1a6c41e902859ac84a3512c2a65
    expires: 2027-01-15
    reason: Bind isolated review and invocation-recovery methods, candidate member digests and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.5 documentation fixtures and release route</strong></summary>

```yaml
testChanges:
  - id: WHIST-0335-INVENTORY-RAG-EN
    status: VERIFIED
    base: 87cc2ebaebb4fc9344cfa0295a6e7eb7c852a08a
    expires: 2027-01-15
    reason: Bind isolated documentation fixtures, the reviewed remote route and Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0335-INVENTORY-RAG-RO
    status: VERIFIED
    base: 78fc46ef59399ee19293f1fe3ae17af1e9849125
    expires: 2027-01-15
    reason: Bind isolated documentation fixtures, the reviewed remote route and Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - atf-tests/tools/plan-published-repair.mjs
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.6 isolated proof and launcher fixtures</strong></summary>

```yaml
testChanges:
  - id: WHIST-0336-INVENTORY-RAG-EN
    status: VERIFIED
    base: ae39519e3d69ad55930ecf693db900bbeed1869f
    expires: 2027-01-15
    reason: Bind the isolated Git proof and launcher fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0336-INVENTORY-RAG-RO
    status: VERIFIED
    base: c6a53a3ef3e3b25227c1d4093113eabf5282638d
    expires: 2027-01-15
    reason: Bind the isolated Git proof and launcher fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.7 isolated catalog and presentation fixtures</strong></summary>

```yaml
testChanges:
  - id: WHIST-0337-INVENTORY-RAG-EN
    status: VERIFIED
    base: 7729f1a9dea222c62aef12660b67ca668a78ce43
    expires: 2027-01-15
    reason: Bind the isolated catalog and presentation fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0337-INVENTORY-RAG-RO
    status: VERIFIED
    base: f994fc506d054e1bc3a86c681f6415fee8273f39
    expires: 2027-01-15
    reason: Bind the isolated catalog and presentation fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.33.8 documentation fixtures and Android version</strong></summary>

```yaml
testChanges:
  - id: WHIST-0338-INVENTORY-RAG-EN
    status: VERIFIED
    base: 13d70e3512e7261245f91ca286762d201fd7b42e
    expires: 2027-01-15
    reason: Bind temporary documentation fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0338-INVENTORY-RAG-RO
    status: VERIFIED
    base: a600ce8115507178f18c48a281f6d62494430558
    expires: 2027-01-15
    reason: Bind temporary documentation fixture inputs and the Android version-only candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>0.34.0 manual hand viewport and RAG boundary replay</strong></summary>

```yaml
testChanges:
  - id: WHIST-0339-INVENTORY-RAG-EN
    status: VERIFIED
    base: 1f901db7339ca613044ee23d2b8c60746e1f8187
    expires: 2027-01-15
    reason: Bind the manual hand viewport, repeated RAG pause and isolated governance probes to the candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0339-INVENTORY-RAG-RO
    status: VERIFIED
    base: 06d841e7a6de4ef81b12bf48a036388f3e9a07bc
    expires: 2027-01-15
    reason: Bind the manual hand viewport, repeated RAG pause and isolated governance probes to the candidate.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification,ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary,ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary
        - atf.tests.governance.documentation.release.rag.scope.metadata.ReleaseMetadataComponentTest#metadataIsIndependentFromArtifactQualification
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - whist-lab-app/app/build.gradle
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Cache Maven comun pentru calificare</strong></summary>

```yaml
testChanges:
  - id: WHIST-SHARED-MAVEN-CACHE-EN
    status: VERIFIED
    base: b34dae793a6abdad8fbefabd31ae72527cc0da10
    expires: 2027-01-15
    reason: Verifică reutilizarea directă a dependențelor și respingerea JAR-urilor modificate sau a căilor nepermise în timpul calificării.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars+sharedMavenCacheRejectsModifiedBytesAndIndirectPaths" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheRejectsModifiedBytesAndIndirectPaths
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/AtfComponentMaven.ps1
      - scripts/AtfMavenCache.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
  - id: WHIST-SHARED-MAVEN-CACHE-RO
    status: VERIFIED
    base: d73b003894233c93cf7d0ad7fa0015890f80f82e
    expires: 2027-01-15
    reason: Verifică reutilizarea directă a dependențelor și respingerea JAR-urilor modificate sau a căilor nepermise în timpul calificării.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars+sharedMavenCacheRejectsModifiedBytesAndIndirectPaths" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheRejectsModifiedBytesAndIndirectPaths
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeReview.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - scripts/AtfComponentMaven.ps1
      - scripts/AtfMavenCache.ps1
      - scripts/run-atf-governance.ps1
      - scripts/run-component-suites.ps1
```

</details>

<details>
<summary><strong>Versiuni de dependențe comune JVM</strong></summary>

```yaml
testChanges:
  - id: WHIST-JVM-DEPENDENCY-ALIGNMENT-EN
    status: VERIFIED
    base: 80c3d4c892ef5372d40e7ddacaa18abccbe5ba4f
    expires: 2027-01-15
    reason: Verifică dacă execuția Maven încarcă versiunea Gson administrată și respinge o versiune declarată diferită.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=PlatformLibraryIntegrityTest#runtimeGsonMatchesTheRootMavenVersion+runtimeGsonRejectsADifferentDeclaredVersion" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.libraries.PlatformLibraryIntegrityTest#runtimeGsonMatchesTheRootMavenVersion
      negative:
        - atf.libraries.PlatformLibraryIntegrityTest#runtimeGsonRejectsADifferentDeclaredVersion
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - config/atf-component-reader-seals.json
      - pom.xml
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/test-audit/build.gradle
  - id: WHIST-JVM-DEPENDENCY-ALIGNMENT-RO
    status: VERIFIED
    base: e77161df48acbfeeb151897c8ef252d8cc603e38
    expires: 2027-01-15
    reason: Verifică dacă execuția Maven încarcă versiunea Gson administrată și respinge o versiune declarată diferită.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=PlatformLibraryIntegrityTest#runtimeGsonMatchesTheRootMavenVersion+runtimeGsonRejectsADifferentDeclaredVersion" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.libraries.PlatformLibraryIntegrityTest#runtimeGsonMatchesTheRootMavenVersion
      negative:
        - atf.libraries.PlatformLibraryIntegrityTest#runtimeGsonRejectsADifferentDeclaredVersion
    paths:
      - atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java
      - config/atf-component-reader-seals.json
      - pom.xml
      - whist-lab-app/game-core/build.gradle
      - whist-lab-app/test-audit/build.gradle
```

</details>

<details>
<summary><strong>Registrul canonic al propunerilor de schimbare a testelor</strong></summary>

```yaml
testChanges:
  - id: WHIST-FEEDBACK-GOVERNANCE-BOUNDARY-EN
    status: VERIFIED
    base: 69c074ace55302b26c6fd5417baecf3a6cf160ef
    expires: 2027-01-15
    reason: Verifică autorizarea prin registrul canonic al propunerilor și refuzul unui control verificat înscris acolo.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=TestChangeReviewComponentTest#canonicalProposalPreservesTheExactActiveFeedbackAuthorization+rejectsVerifiedControlsInProposalsAndIgnoresOtherGovernanceDocuments" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#canonicalProposalPreservesTheExactActiveFeedbackAuthorization
      negative:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#rejectsVerifiedControlsInProposalsAndIgnoresOtherGovernanceDocuments
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeControls.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-FEEDBACK-GOVERNANCE-BOUNDARY-RO
    status: VERIFIED
    base: 65d02441555b5449f9d11b3dae3dc00402c833ec
    expires: 2027-01-15
    reason: Verifică autorizarea prin registrul canonic al propunerilor și refuzul unui control verificat înscris acolo.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=TestChangeReviewComponentTest#canonicalProposalPreservesTheExactActiveFeedbackAuthorization+rejectsVerifiedControlsInProposalsAndIgnoresOtherGovernanceDocuments" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#canonicalProposalPreservesTheExactActiveFeedbackAuthorization
      negative:
        - atf.tests.governance.source.changes.TestChangeReviewComponentTest#rejectsVerifiedControlsInProposalsAndIgnoresOtherGovernanceDocuments
    paths:
      - atf-tests/src/main/java/atf/tests/testchange/GitTestChangeSnapshot.java
      - atf-tests/src/main/java/atf/tests/testchange/TestChangeControls.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - config/atf-component-reader-seals.json
```

</details>

<details>
<summary><strong>Control pentru sigiliul lansatorului Android Display</strong></summary>

```yaml
testChanges:
  - id: WHIST-ANDROID-DISPLAY-PLAYERNAMES-EN
    status: VERIFIED
    base: cd42324a187ea9924a2af97dad0614d2c6b14971
    expires: 2027-01-15
    reason: Include sursa comună PlayerNames în intrările Maven Android Display și califică sigiliul actualizat al lansatorului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - config/atf-component-reader-seals.json
  - id: WHIST-ANDROID-DISPLAY-PLAYERNAMES-RO
    status: VERIFIED
    base: 2969baa8ba168f6421f154f1fb46061c155588d6
    expires: 2027-01-15
    reason: Include sursa comună PlayerNames în intrările Maven Android Display și califică sigiliul actualizat al lansatorului.
    proof: 'mvn -o -pl atf-tests -am "-Dtest=AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports+topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#reviewedReaderSealsSelectOnlyTheirConsumersAndPreserveOriginalReports
      negative:
        - atf.tests.governance.suites.AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification
    paths:
      - config/atf-component-reader-seals.json
```

</details>
