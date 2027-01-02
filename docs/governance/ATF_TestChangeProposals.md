# Propuneri deschise de modificare a testelor

## Pe scurt

Registrul cuprinde propunerile active de modificare a testelor protejate. Fiecare declarație precizează baza Git, domeniul și probele cerute. [Guvernanța modificărilor de test](ATF_TestChanges.md)

## Realizări Whist

[Feedback pentru realizări](../feedback/README.md#achievements-human-calibration)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WHIST-COMPACT-RAG-HANDOFF-EN
    status: ACTIVE
    base: 82941effa0b32b8020cbc1ecdf14e71d85dc8959
    expires: 2027-01-13
    reason: Qualify byte-exact compact report restoration before the RAG gates and keep the reviewed dependency graph current.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=QualificationLauncherComponentTest#compactCandidateRestoresBeforeRagAdmission,ReleaseToolsScriptBoundaryComponentTest,AtfCollectionOwnershipComponentTest#postPublicationSelectionUsesQualifiedReaders -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/scripts/README.md
  - id: WHIST-COMPACT-RAG-HANDOFF-RO
    status: ACTIVE
    base: 51873af2a034d9e5bdbeb8e2d6d7d8cc4f3133f5
    expires: 2027-01-13
    reason: Qualify byte-exact compact report restoration before the RAG gates and keep the reviewed dependency graph current.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=QualificationLauncherComponentTest#compactCandidateRestoresBeforeRagAdmission,ReleaseToolsScriptBoundaryComponentTest,AtfCollectionOwnershipComponentTest#realDependencyClosuresSelectOnlyTheirConsumers -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/scripts/README.md
  - id: WHIST-REVIEWED-READER-SELECTION-DEADLINE-RO
    status: ACTIVE
    base: 79b203e0f4db4cd1c933bda6f8f9aadabc28837d
    expires: 2027-01-11
    reason: Aplică selecției cititorilor revizuiți termenul standard al contractelor Node când suitele de proprietate rulează în paralel și păstrează selectorii, aserțiunile și verificările dovezilor.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-DOCUMENTATION-REUSE-DEADLINE-RO
    status: ACTIVE
    base: 8f55d891bbf9c71150234d0a913fd9ec64f3a897
    expires: 2027-01-11
    reason: Permite executarea completă a contractului de reutilizare a documentației într-un interval propriu măsurat și păstrează aserțiunile și celelalte teste de proprietate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/suites/AtfCollectionOwnershipComponentTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-DEKA-READER-SELECTION-EN
    status: ACTIVE
    base: afaf75b4ca7a0ce8cf41ca5a409b2c127cb10df5
    expires: 2027-01-11
    reason: Califică selecția exactă pentru un cititor revizuit și păstrează selecția completă pentru cititorul fără sigiliu.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-reader-seals.json
  - id: WHIST-DEKA-READER-SELECTION-RO
    status: ACTIVE
    base: 1502b27d81739fca569d08ee191faaccc9073f76
    expires: 2027-01-11
    reason: Califică selecția exactă pentru un cititor revizuit și păstrează selecția completă pentru cititorul fără sigiliu.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-reader-seals.json
  - id: ACH01-VIEWPORT-OFFSET-EN
    status: ACTIVE
    base: 4ef74afc8a426cbb13293e303760396f87e750e4
    expires: 2027-01-13
    reason: Reproduce loss of the partly visible achievement row offset at activity recreation.
    proof: 'gradlew.bat --offline :card-table-android:testDebugUnitTest --tests ro.cardtable.ui.achievements.AchievementScreenRowsTest'
    paths:
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java
  - id: ACH01-VIEWPORT-OFFSET-RO
    status: ACTIVE
    base: aff1f1e3b041178e60c301e071e876a98d01492e
    expires: 2027-01-13
    reason: Reproduce loss of the partly visible achievement row offset at activity recreation.
    proof: 'gradlew.bat --offline :card-table-android:testDebugUnitTest --tests ro.cardtable.ui.achievements.AchievementScreenRowsTest'
    paths:
      - whist-lab-app/atf-card-table-ui/src/test/java/ro/cardtable/ui/achievements/AchievementScreenRowsTest.java
  - id: ACH01-SETTLED-HAND-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Bind activity recreation to the original scored match and hand.
    proof: 'gradlew.bat :app:testDebugCommandsComponents --tests ro.whistlab.app.navigation.AppNavigationComponentTest.activityRecreationReopensOnlyTheSameSettledHand'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java
      - config/atf-component-reader-seals.json
  - id: ACH01-SETTLED-HAND-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Bind activity recreation to the original scored match and hand.
    proof: 'gradlew.bat :app:testDebugCommandsComponents --tests ro.whistlab.app.navigation.AppNavigationComponentTest.activityRecreationReopensOnlyTheSameSettledHand'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/navigation/AppNavigationComponentTest.java
      - config/atf-component-reader-seals.json
```

</details>

## Calificarea jucătorilor AI

[Feedback pentru jucătorii AI](../feedback/ATF_Ai.md)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: LAB-02-CORPUS-WORKLOAD
    status: ACTIVE
    base: 3a2e79a0b7ffce267c5d36cc3d200322192a9645
    expires: 2026-12-27
    reason: >-
      The versioned workload fixes distinct legal traces, seat and series diversity, selection cap and resource limits before execution. The same immutable archive qualifies complete curation and exact-claim recovery; original source and publication hashes, inventory and recovered selection remain independent comparisons. Timings and peak RSS are bounded observations for that workload, without claims about other archive sizes or playing strength.
    proof: "mvn -o -pl atf-tests -am -Dtest=CorpusPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test"
    checks:
      positive:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#declaredDistinctWorkloadQualifiesPublicationAndRecoveryWithinOneBudget
      negative:
        - atf.tests.learning.publication.CorpusPublicationComponentTest#interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals
    paths:
      - 'atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java'
      - 'whist-lab-app/ai-lab/tools/qualification/active-corpus-hard-stop-child.mjs'
      - 'whist-lab-app/ai-lab/tools/qualification/corpus-workload-profile.json'
      - 'whist-lab-app/ai-lab/tools/testing/corpus-workload.test.mjs'
```

</details>

## Publicare și orchestrare

[Feedbackul proiectului](../feedback/README.md)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WHIST-ARTIFACTS-QUALIFICATION-DOSSIER-EN
    status: ACTIVE
    base: 1cfe953c462a488fa2bb39493c261cf36014c5b2
    expires: 2027-01-13
    reason: Register the qualification dossier, keep rejection of a separate release tree and qualify the observed dependency topology.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest,ReleaseMetadataComponentTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - atf-tests/tools/release-metadata-preflight.test.mjs
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
  - id: WHIST-ARTIFACTS-QUALIFICATION-DOSSIER-RO
    status: ACTIVE
    base: 7c34db5b4e6a825710ee564a15935ce1d6ae83e6
    expires: 2027-01-13
    reason: Register the qualification dossier, keep rejection of a separate release tree and qualify the observed dependency topology.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest,ReleaseMetadataComponentTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - atf-tests/tools/release-metadata-preflight.test.mjs
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
  - id: RAG-21-FINAL-PLAN-EN
    status: ACTIVE
    base: 47ef795aa68cd4ab88ee8d80f138ed1307dfe852
    expires: 2027-01-19
    reason: Bind the requested plan to the final advisory verdict while preserving the original Maven launcher and historical verifier callers.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=RagAdvisoryGateComponentTest,ReleaseToolsScriptBoundaryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java
      - release-tools/src/main/java/atf/release/tools/ReleaseToolsCli.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
  - id: RAG-21-FINAL-PLAN-RO
    status: ACTIVE
    base: b7b6c2b4d16937c185a5dcbf857f11b11567e4ce
    expires: 2027-01-19
    reason: Bind the requested plan to the final advisory verdict while preserving the original Maven launcher and historical verifier callers.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=RagAdvisoryGateComponentTest,ReleaseToolsScriptBoundaryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java
      - release-tools/src/main/java/atf/release/tools/ReleaseToolsCli.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
  - id: RAG-21-RESUME-STARTUP-EN
    status: ACTIVE
    base: e320a70ec29cea38ca125ad051c727bd9b7929f8
    expires: 2027-01-19
    reason: Overlap SDK startup for a pending resume while preserving exact input, receipt and command admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LangGraphReleaseRecoveryComponentTest,LangGraphReleaseHardStopComponentTest,LangGraphShadowCheckpointComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/checkpoint.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: UIX06-RENTZ-FOREGROUND-EN
    status: ACTIVE
    base: e320a70ec29cea38ca125ad051c727bd9b7929f8
    expires: 2027-01-19
    reason: Keep the background requester quiet inside the disposable profile while preserving ownership and original-user restoration.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUserOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
  - id: RAG-21-RESUME-STARTUP-RO
    status: ACTIVE
    base: dc4aca56967f1aae1be170a79a8c992470b78e2b
    expires: 2027-01-19
    reason: Overlap SDK startup for a pending resume while preserving exact input, receipt and command admission.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LangGraphReleaseRecoveryComponentTest,LangGraphReleaseHardStopComponentTest,LangGraphShadowCheckpointComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/checkpoint.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: UIX06-RENTZ-FOREGROUND-RO
    status: ACTIVE
    base: dc4aca56967f1aae1be170a79a8c992470b78e2b
    expires: 2027-01-19
    reason: Keep the background requester quiet inside the disposable profile while preserving ownership and original-user restoration.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUserOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - scripts/Invoke-AtfAndroidDisposableUser.ps1
  - id: RAG-21-INPUT-BINDING-RECHECK-EN
    status: ACTIVE
    base: 4900c17c4e637daa7f17abdfac302a6b48138d36
    expires: 2027-01-19
    reason: Preserve independent ordered file digests, exact pilot and project binding and sealed recovery.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics+anApkDigestInThePinnedMainReadmeBlocksRagWithoutMaskingTheSourceCheck+refusesAPlanThatSubstitutesItsOwnBaselineOrOmitsSnapshotFiles,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands,LangGraphShadowCheckpointComponentTest#checkpointPublicationPreservesBoundBytes+checkpointAdmissionRejectsForeignAndAlteredPayloads" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-INPUT-BINDING-RECHECK-RO
    status: ACTIVE
    base: b5f53d963d27a6616343d9a93507b0cd1c2b873d
    expires: 2027-01-19
    reason: Preserve independent ordered file digests, exact pilot and project binding and sealed recovery.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics+anApkDigestInThePinnedMainReadmeBlocksRagWithoutMaskingTheSourceCheck+refusesAPlanThatSubstitutesItsOwnBaselineOrOmitsSnapshotFiles,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands,LangGraphShadowCheckpointComponentTest#checkpointPublicationPreservesBoundBytes+checkpointAdmissionRejectsForeignAndAlteredPayloads" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-ISOLATED-SNAPSHOT-EN
    status: ACTIVE
    base: 1353ce1bdfc2fc297a225b93326128547e469602
    expires: 2027-01-19
    reason: Preserve source path containment, exact file hashes, ordinal diagnostics and the independent source inventory.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics+anApkDigestInThePinnedMainReadmeBlocksRagWithoutMaskingTheSourceCheck+refusesAPlanThatSubstitutesItsOwnBaselineOrOmitsSnapshotFiles,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/source-snapshot-validation.test.mjs
  - id: RAG-21-ISOLATED-SNAPSHOT-RO
    status: ACTIVE
    base: badbd5662cab778bca153b739f02c07741de5151
    expires: 2027-01-19
    reason: Preserve source path containment, exact file hashes, ordinal diagnostics and the independent source inventory.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics+anApkDigestInThePinnedMainReadmeBlocksRagWithoutMaskingTheSourceCheck+refusesAPlanThatSubstitutesItsOwnBaselineOrOmitsSnapshotFiles,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/source-snapshot-validation.test.mjs
  - id: RAG-21-BOUNDED-READS-EN
    status: ACTIVE
    base: 3a8160a8c891806f41eb7d42193b0fe4fcf2d50a
    expires: 2027-01-19
    reason: Reuse bounded reader buffers with unchanged ordered file digests, independent inventories and fail-closed recovery.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-BOUNDED-READS-RO
    status: ACTIVE
    base: bad6627fd9625a494c70bb5772f45326c28759b8
    expires: 2027-01-19
    reason: Reuse bounded reader buffers with unchanged ordered file digests, independent inventories and fail-closed recovery.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-REPEATED-SOURCE-EN
    status: ACTIVE
    base: ec11f9835838658ff9c67d37b780bc6c3bed349f
    expires: 2027-01-19
    reason: Păstrează toate verificările instantaneului sursă, clasifică o singură dată perechea imuabilă din fiecare comparație și păstrează amprentele ordonate și recuperarea sigilată.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-REPEATED-SOURCE-RO
    status: ACTIVE
    base: 82c1e162175db824b8585ccad8c1b1161dc9405e
    expires: 2027-01-19
    reason: Păstrează toate verificările instantaneului sursă, clasifică o singură dată perechea imuabilă din fiecare comparație și păstrează amprentele ordonate și recuperarea sigilată.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedDependenciesAndUnknownInputsCannotReuseTheirConsumers,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics,LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses+rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-COMMON-CATALOG-EN
    status: ACTIVE
    base: 7411de78509dd202509a5ec41abef3fdd2fb64ab
    expires: 2027-01-19
    reason: Limitează citirile catalogului de guvernanță, verifică toate căile și amprentele originale, păstrează prima cale respinsă și măsoară catalogul în interiorul verificării comune a surselor.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=QualifiedCatalogContextComponentTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
  - id: RAG-21-COMMON-CATALOG-RO
    status: ACTIVE
    base: 7abcf5cfd28a2ead0046a7d4869eeea311903a46
    expires: 2027-01-19
    reason: Limitează citirile catalogului de guvernanță, verifică toate căile și amprentele originale, păstrează prima cale respinsă și măsoară catalogul în interiorul verificării comune a surselor.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=QualifiedCatalogContextComponentTest" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
  - id: RAG-21-REVERSE-COMMON-COST-EN
    status: ACTIVE
    base: 975d3218cc979aec7c246f12f4c6382dc1e34f24
    expires: 2027-01-13
    reason: Leagă verificarea consultativă Java de octeții parsați și testează instantaneele fixate ale edițiilor.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=RagAdvisoryGateComponentTest,ComponentEvidenceScopeComponentTest#disposablePackageRegistrationReconcilesObservedBytesAndPreservesTheOriginalCause+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
  - id: RAG-21-REVERSE-COMMON-COST-RO
    status: ACTIVE
    base: 80fb20afa373e5d90987e536977eb28d99597cd5
    expires: 2027-01-13
    reason: Leagă verificarea consultativă Java de octeții parsați și testează instantaneele fixate ale edițiilor. Confirmă cazurile de disponibilitate ale fixture-ului RO și documentația bilingvă în procese separate, cu termene proprii.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=RagAdvisoryGateComponentTest,ComponentEvidenceScopeComponentTest#disposablePackageRegistrationReconcilesObservedBytesAndPreservesTheOriginalCause+currentDocumentationEditionsRejectUnreviewedProseAndMismatchedRecords" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
  - id: RAG-21-BOUNDED-ADMISSION-EVALUATION-EN
    status: ACTIVE
    base: 65fce9ee3b03931818bf0f37bc538426a0184c54
    expires: 2027-01-13
    reason: Limitează citirile în flux la admiterea Java și citirile recipiselor independente, păstrând dimensiunile, amprentele, citările, parsarea strictă și ordinea validării.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseEvidenceGateComponentTest,ReleaseRagProvenanceComponentTest#modernComponentReusePlanMustMatchAttemptBeforeOriginEvidenceIsAccepted,ReleaseRagProvenanceComponentTest#aPinnedComponentCandidateProducesCitedHumanReviewWithoutChangingInputsOrCallingE2e" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - release-tools/src/main/java/atf/release/tools/ReleaseEvidenceGate.java
      - release-tools/src/test/java/atf/release/tools/ReleaseEvidenceGateComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
  - id: RAG-21-BOUNDED-ADMISSION-EVALUATION-RO
    status: ACTIVE
    base: c8c46f0406b689642b041b5085a95a17d83ef86f
    expires: 2027-01-13
    reason: Limitează citirile în flux la admiterea Java și citirile recipiselor independente, păstrând dimensiunile, amprentele, citările, parsarea strictă și ordinea validării.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseEvidenceGateComponentTest,ReleaseRagProvenanceComponentTest#modernComponentReusePlanMustMatchAttemptBeforeOriginEvidenceIsAccepted,ReleaseRagProvenanceComponentTest#aPinnedComponentCandidateProducesCitedHumanReviewWithoutChangingInputsOrCallingE2e" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - release-tools/src/main/java/atf/release/tools/ReleaseEvidenceGate.java
      - release-tools/src/test/java/atf/release/tools/ReleaseEvidenceGateComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
  - id: RAG-21-BOUNDED-COMMON-CHECKS-EN
    status: ACTIVE
    base: 415ea6d00570135c766b8ac975e224f740b3ba63
    expires: 2027-01-13
    reason: Limitează verificările paralele pentru fișierele din dosar și instantaneul sursă, păstrând căile sigure, amprentele, inventarele complete și diagnosticele în ordinea manifestului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseRagGithubComponentTest#boundedPayloadVerificationReportsTheFirstDeclaredMismatch,ReleaseRagGithubComponentTest#publishedCandidateRejectsAnUnsealedLocalFileDespiteAnExactPublishedGitDossier,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
  - id: RAG-21-BOUNDED-COMMON-CHECKS-RO
    status: ACTIVE
    base: 36e2286a3d07f84c9752792dad0d78ecaeb50376
    expires: 2027-01-13
    reason: Limitează verificările paralele pentru fișierele din dosar și instantaneul sursă, păstrând căile sigure, amprentele, inventarele complete și diagnosticele în ordinea manifestului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseRagGithubComponentTest#boundedPayloadVerificationReportsTheFirstDeclaredMismatch,ReleaseRagGithubComponentTest#publishedCandidateRejectsAnUnsealedLocalFileDespiteAnExactPublishedGitDossier,ReleaseRagProvenanceComponentTest#changedSourceAndArtifactBytesBlockWithSeparateDiagnostics" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
  - id: RAG-21-VERIFIED-PILOT-STARTUP-EN
    status: ACTIVE
    base: 10b15b146ca2049220a49fa8a24701da40199b70
    expires: 2027-01-13
    reason: Suprapune inițializarea LangGraph cu inventarierea externă după verificarea fișierelor pilotului față de revizia curată. Păstrează admiterea și lanțul de recipise sigilate.
    proof: 'mvn -o -B -ntp -pl release-tools -am "-Dtest=LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses,LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: RAG-21-VERIFIED-PILOT-STARTUP-RO
    status: ACTIVE
    base: 710e1208bffd2948e198202a7b100a8c31176853
    expires: 2027-01-13
    reason: Suprapune inițializarea LangGraph cu inventarierea externă după verificarea fișierelor pilotului față de revizia curată. Păstrează admiterea și lanțul de recipise sigilate.
    proof: 'mvn -o -B -ntp -pl release-tools -am "-Dtest=LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses,LangGraphReleaseRecoveryComponentTest#rejectsTamperedOrForeignRecoveryBeforeCommands" -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/src/test/resources/langgraph-shadow/release-recovery-inputs.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - release-tools/src/test/resources/langgraph-shadow/shadow.test.mjs
  - id: WHIST-0350-METADATA-EN
    status: ACTIVE
    base: c097390ea941c55cd3dac26a680835f64b88579d
    expires: 2027-01-19
    reason: Avansează versiunea Android pentru schimbările de joc deja integrate și califică trecerea la versiunea minoră înaintea distribuirii APK-ului semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention+aChangeRiskCannotClaimAnIncorrectVersionIncrement" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0350-METADATA-RO
    status: ACTIVE
    base: 2af6f87b09cdf9580a0bc8acf5e8ec1d762c4324
    expires: 2027-01-19
    reason: Avansează versiunea Android pentru schimbările de joc deja integrate și califică trecerea la versiunea minoră înaintea distribuirii APK-ului semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention+aChangeRiskCannotClaimAnIncorrectVersionIncrement" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#theApplicationUsesTheDeclaredPatchReleaseConvention
      negative:
        - atf.tests.governance.documentation.release.versioning.ReleaseVersionComponentTest#aChangeRiskCannotClaimAnIncorrectVersionIncrement
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0350-SHARED-ATF-CACHE-EN
    status: ACTIVE
    base: c097390ea941c55cd3dac26a680835f64b88579d
    expires: 2027-01-19
    reason: Admite dependențele ATF publicate în cache-ul Maven comun și refuză artefactele locale SNAPSHOT din același spațiu de nume.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars+sharedMavenCacheRejectsModifiedBytesAndIndirectPaths" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheRejectsModifiedBytesAndIndirectPaths
    paths:
      - atf-tests/tools/component-maven-reuse.test.mjs
      - config/atf-component-reader-seals.json
      - scripts/AtfMavenCache.ps1
  - id: WHIST-0350-SHARED-ATF-CACHE-RO
    status: ACTIVE
    base: 2af6f87b09cdf9580a0bc8acf5e8ec1d762c4324
    expires: 2027-01-19
    reason: Admite dependențele ATF publicate în cache-ul Maven comun și refuză artefactele locale SNAPSHOT din același spațiu de nume.
    proof: 'mvn -o -B -ntp -pl atf-tests -am "-Dtest=ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars+sharedMavenCacheRejectsModifiedBytesAndIndirectPaths" -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheAdmitsAnUnchangedTailWithoutCopyingJars
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#sharedMavenCacheRejectsModifiedBytesAndIndirectPaths
    paths:
      - atf-tests/tools/component-maven-reuse.test.mjs
      - config/atf-component-reader-seals.json
      - scripts/AtfMavenCache.ps1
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
  - id: WHIST-0304-QUALIFIED-REPLAY-EN
    status: ACTIVE
    base: 84f6116d0461c9397836ace6e0cc298624d4d97a
    expires: 2027-01-13
    reason: Bind authentic corpus captures and reopen a complete LangGraph receipt chain without dispatch.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/corpus-invocation-scope.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - config/documentation-editions.json
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/checkpoint.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - whist-lab-app/app/build.gradle
  - id: WHIST-0304-QUALIFIED-REPLAY-RO
    status: ACTIVE
    base: 1a7a26dfa30631a046e2df078d33945072cbcf04
    expires: 2027-01-13
    reason: Bind authentic corpus captures and reopen a complete LangGraph receipt chain without dispatch.
    proof: 'mvn -o -B -ntp -pl release-tools -am -Dtest=LangGraphReleaseRecoveryComponentTest#reusesSealedStagesAcrossProcesses -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/corpus-invocation-scope.mjs
      - config/atf-catalog-repair-profile.json
      - config/atf-component-reader-seals.json
      - config/atf-component-dependencies.json
      - config/documentation-editions.json
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/checkpoint.mjs
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - whist-lab-app/app/build.gradle
  - id: WHIST-0304-ASSERTION-CELLS-EN
    status: ACTIVE
    base: 84f6116d0461c9397836ace6e0cc298624d4d97a
    expires: 2027-01-13
    reason: Qualify apostrophe serialization and preserve the original assertion values in their native checkpoint.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
  - id: WHIST-0304-ASSERTION-CELLS-RO
    status: ACTIVE
    base: 1a7a26dfa30631a046e2df078d33945072cbcf04
    expires: 2027-01-13
    reason: Qualify apostrophe serialization and preserve the original assertion values in their native checkpoint.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
  - id: WHIST-0310-AUTOGAME-EVIDENCE-EN
    status: ACTIVE
    base: 84f6116d0461c9397836ace6e0cc298624d4d97a
    expires: 2027-01-13
    reason: Qualify late achievement capture and preserve original evidence for independent flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/release/autogame/AutoGameReleaseScenario.java
      - atf-tests/tools/android-e2e-evidence.mjs
      - atf-tests/tools/android-e2e-provenance-fixture.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
  - id: WHIST-0310-AUTOGAME-EVIDENCE-RO
    status: ACTIVE
    base: 1a7a26dfa30631a046e2df078d33945072cbcf04
    expires: 2027-01-13
    reason: Qualify late achievement capture and preserve original evidence for independent flows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/release/autogame/AutoGameReleaseScenario.java
      - atf-tests/tools/android-e2e-evidence.mjs
      - atf-tests/tools/android-e2e-provenance-fixture.mjs
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-provenance.test.mjs
  - id: WHIST-0310-ARTIFACT-CONTRACT-EN
    status: ACTIVE
    base: 84f6116d0461c9397836ace6e0cc298624d4d97a
    expires: 2027-01-13
    reason: Reject version-specific artifact links in reusable testing guidance.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=TestingStrategyGovernanceTest#variableResultsAndConcreteReleaseLinksAreRefused,ReleaseRagPlatformGovernanceTest#candidateLifecycleKeepsBuildAndPublicationOutsideRagAndRequiresAnExactMainSnapshot,ReleaseVersionComponentTest#releaseAdaptersKeepLegacyTwoPartNamesAndPublishThePatchIdentity,QualificationLauncherComponentTest#driftInReleaseEvidenceInvalidatesAnOtherwisePassingRun -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/publication-audit.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyRules.java
  - id: WHIST-0310-ARTIFACT-CONTRACT-RO
    status: ACTIVE
    base: 1a7a26dfa30631a046e2df078d33945072cbcf04
    expires: 2027-01-13
    reason: Reject version-specific artifact links in reusable testing guidance.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=TestingStrategyGovernanceTest#variableResultsAndConcreteReleaseLinksAreRefused,ReleaseRagPlatformGovernanceTest#candidateLifecycleKeepsBuildAndPublicationOutsideRagAndRequiresAnExactMainSnapshot,ReleaseVersionComponentTest#releaseAdaptersKeepLegacyTwoPartNamesAndPublishThePatchIdentity,QualificationLauncherComponentTest#driftInReleaseEvidenceInvalidatesAnOtherwisePassingRun -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/publication-audit.test.mjs
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyRules.java
  - id: WHIST-0311-CHECKPOINT-REPLAY-EN
    status: ACTIVE
    base: ff788a24e9c330170e17748db29edcf77770c4b3
    expires: 2027-01-13
    reason: Bind published invocation originals across a verified Governance Kit update and publish the completed LangGraph handoff atomically.
    proof: 'mvn -o -B -ntp -pl atf-tests,release-tools -am -Dtest=InvocationRecoveryComponentTest,LangGraphReleaseRecoveryComponentTest#publishesOnlyAnAlreadyCompletedReplay -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/plan-published-repair.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - whist-lab-app/app/build.gradle
  - id: WHIST-0311-CHECKPOINT-REPLAY-RO
    status: ACTIVE
    base: 3ea5b0daa663ebd010eff52b2d905947d7d77c73
    expires: 2027-01-13
    reason: Bind published invocation originals across a verified Governance Kit update and publish the completed LangGraph handoff atomically.
    proof: 'mvn -o -B -ntp -pl atf-tests,release-tools -am -Dtest=InvocationRecoveryComponentTest,LangGraphReleaseRecoveryComponentTest#publishesOnlyAnAlreadyCompletedReplay -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java
      - atf-tests/tools/catalog-repair-profile.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/plan-published-repair.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/src/test/java/atf/release/tools/recovery/LangGraphReleaseRecoveryComponentTest.java
      - release-tools/src/test/resources/langgraph-shadow/release-recovery.mjs
      - whist-lab-app/app/build.gradle
```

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

```yaml
testChanges:
  - id: ARTIFACT-CATALOG-20261214-EN
    status: ACTIVE
    base: 50832c6598e57d27fb88a53231870552de5e51e3
    expires: 2027-01-13
    reason: >-
      Align the published catalog path with the artifacts perimeter. Verify the current catalog and preserve hash-bound evidence reached through historical Git references. Update the qualification snapshot and reader policy for the relocated catalog.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes+theOldCatalogDirectoryCannotReappearEvenWhenEmpty,ReleaseCommitEvidenceComponentTest#gitLinkBindsTheIndexManifestAndExactReportBytes -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes
        - atf.tests.governance.documentation.release.handoff.ReleaseCommitEvidenceComponentTest#gitLinkBindsTheIndexManifestAndExactReportBytes
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#theOldCatalogDirectoryCannotReappearEvenWhenEmpty
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentAggregateAcceptanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseCatalogPresentation.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseHandoffState.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/DownloadSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/PublishedApkDownloadAcceptanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ApkIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/fixture/ReleaseFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagCandidateFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagComponentEvidenceFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagGithubEvidenceFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/PrimaryBranchGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneRules.java
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/tools/component-qualification-context.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/github-retention-seal.test.mjs
      - atf-tests/tools/local-release-sync.test.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/publish-github-release.test.mjs
      - atf-tests/tools/release-documentation-provenance.test.mjs
      - atf-tests/tools/release-metadata-preflight.test.mjs
      - atf-tests/tools/release-version.test.mjs
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/tools/source-language.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
      - atf-tests/tools/visual-contracts.test.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - release-tools/scripts/Resolve-ReleaseToolsProject.ps1
      - release-tools/src/main/java/atf/release/tools/ReleaseProjectRoot.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseProjectRootComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseToolsScriptBoundaryComponentTest.java
      - scripts/AtfQualificationSnapshot.ps1
  - id: ARTIFACT-CATALOG-20261214-RO
    status: ACTIVE
    base: 8c20c3a3089ab41dcf155499ce99ce3261bb6864
    expires: 2027-01-13
    reason: >-
      Align the published catalog path with the artifacts perimeter. Verify the current catalog and preserve hash-bound evidence reached through historical Git references. Update the qualification snapshot and reader policy for the relocated catalog.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes+theOldCatalogDirectoryCannotReappearEvenWhenEmpty,ReleaseCommitEvidenceComponentTest#gitLinkBindsTheIndexManifestAndExactReportBytes -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes
        - atf.tests.governance.documentation.release.handoff.ReleaseCommitEvidenceComponentTest#gitLinkBindsTheIndexManifestAndExactReportBytes
      negative:
        - atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest#theOldCatalogDirectoryCannotReappearEvenWhenEmpty
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentAggregateAcceptanceTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationReadmeStructureGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactCatalog.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseCatalogPresentation.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseHandoffState.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/DownloadSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/download/PublishedApkDownloadAcceptanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/ApkIntegrity.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/integrity/fixture/ReleaseFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagCandidateFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagComponentEvidenceFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagGithubEvidenceFixture.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/QualificationLauncherComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/changes/TestChangeReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/PrimaryBranchGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneRules.java
      - atf-tests/tools/atf-component-ownership.test.mjs
      - atf-tests/tools/catalog-repair-profile.test.mjs
      - atf-tests/tools/component-evidence-scope.mjs
      - atf-tests/tools/component-maven-reuse.test.mjs
      - atf-tests/tools/component-proof-compiler-reuse.test.mjs
      - atf-tests/tools/component-qualification-context.mjs
      - atf-tests/tools/component-qualification-context.test.mjs
      - atf-tests/tools/component-source-check.test.mjs
      - atf-tests/tools/documentation-editions.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/github-retention-seal.test.mjs
      - atf-tests/tools/local-release-sync.test.mjs
      - atf-tests/tools/prepare-component-reuse.mjs
      - atf-tests/tools/prepare-component-reuse.test.mjs
      - atf-tests/tools/publish-github-release.test.mjs
      - atf-tests/tools/release-documentation-provenance.test.mjs
      - atf-tests/tools/release-metadata-preflight.test.mjs
      - atf-tests/tools/release-version.test.mjs
      - atf-tests/tools/snapshot-io.test.mjs
      - atf-tests/tools/source-language.mjs
      - atf-tests/tools/verify-release-git-snapshot.mjs
      - atf-tests/tools/visual-contracts.test.mjs
      - atf-tests/tools/web-release-dossier.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/config/release-platform-rag-policy.json
      - release-tools/scripts/Resolve-ReleaseToolsProject.ps1
      - release-tools/src/main/java/atf/release/tools/ReleaseProjectRoot.java
      - release-tools/src/test/java/atf/release/tools/RagAdvisoryGateComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseProjectRootComponentTest.java
      - release-tools/src/test/java/atf/release/tools/ReleaseToolsScriptBoundaryComponentTest.java
      - scripts/AtfQualificationSnapshot.ps1
```

```yaml
testChanges:
  - id: WHIST-GOV-BOLD-LEGEND-EN
    status: ACTIVE
    base: b05e4ac03bf4a5e0f4c5970bad69dec715db39ed
    expires: 2027-01-04
    reason: Verify native legend acceptance, negative controls and admission of the selected Maven pair.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationLegendRulesUnitTest,DocumentationDiagramGovernanceTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/diagram/DocumentationLegendRulesUnitTest.java
      - pom.xml
  - id: WHIST-GOV-BOLD-LEGEND-RO
    status: ACTIVE
    base: f33f4e9d61a116c911ea571dfc4355a47da0a624
    expires: 2027-01-04
    reason: Verify native legend acceptance, negative controls and admission of the selected Maven pair.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=DocumentationLegendRulesUnitTest,DocumentationDiagramGovernanceTest,GovernanceLibraryAdoptionTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/diagram/DocumentationLegendRulesUnitTest.java
      - pom.xml
```

</details>

## Raportare

[Calificarea resurselor de raportare](../testing/reporting/ATF_Presentation.md#consumer-resource-envelope)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: COMPACT-EXTENT-REPORT-EN
    status: ACTIVE
    base: e477988fdedfc622f184e97faf8b89151f0e82d1
    expires: 2027-01-20
    reason: >-
      Qualify the opt-in compact Extent companion and preserve canonical reporting evidence.
    proof: 'mvn -B -o -ntp -pl atf-tests -am -Dtest=GameReportPublicationContractTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.game.report.presentation=compact test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: COMPACT-EXTENT-REPORT-RO
    status: ACTIVE
    base: 65d5118cf50b58a7648a7759448480a9b02f7f7d
    expires: 2027-01-20
    reason: >-
      Califică fișierul Extent compact opțional și păstrează dovezile canonice de raportare.
    proof: 'mvn -B -o -ntp -pl atf-tests -am -Dtest=GameReportPublicationContractTest -Dsurefire.failIfNoSpecifiedTests=false -Datf.game.report.presentation=compact test'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORTING-J34-EN
    status: ACTIVE
    base: 61c42f6d3fe8e6e9d8749056d35172ce5112fda4
    expires: 2027-01-13
    reason: >-
      Verifică pachetul distribuit pe care îl selectează Whist.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,ReleaseSuiteReportingGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: WHIST-REPORTING-J34-RO
    status: ACTIVE
    base: 32890c22684ef37ca1cd9440b2931d69dc094a83
    expires: 2027-01-13
    reason: >-
      Verifică perechea distribuită și compatibilitatea lansatorului care probează ediția română.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,ReleaseSuiteReportingGovernanceTest,ReleasePresentationGovernanceTest#currentPublisherNotesUseTheCanonicalValidatorAndRetainTheAuditLink -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
  - id: WHIST-REPORTING-J35-EN
    status: ACTIVE
    base: f811ee0839f0253c24181947208deb6910d9c15f
    expires: 2027-01-13
    reason: Verify the physical Reporting package and Whist media publication with the native consumer selection.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AndroidUiFlowReportPublisherTest,GameReportPublicationContractTest,CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,PlatformLibraryIntegrityTest,ReleaseSuiteReportingGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: WHIST-REPORTING-J35-RO
    status: ACTIVE
    base: 9b5a5c0f3f999714770137bc6e731aa6a2b12585
    expires: 2027-01-13
    reason: Verify the physical Reporting package and Whist media publication with the native consumer selection.
    proof: 'mvn -B -ntp -pl atf-tests -am -Dtest=AndroidUiFlowReportPublisherTest,GameReportPublicationContractTest,CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,PlatformLibraryIntegrityTest,ReleaseSuiteReportingGovernanceTest,TestChangeGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
```

```yaml
testChanges:
  - id: WHIST-REPORTING-RO-GIT-FIXTURE
    status: ACTIVE
    base: 1a7a26dfa30631a046e2df078d33945072cbcf04
    expires: 2027-01-13
    reason: Use the bounded fixture process overload available in the Romanian checkout.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseRagGithubComponentTest#publishedDossierRejectsAnUnsealedGitFileEvenWithMatchingCatalogAndObservation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/RagGithubEvidenceFixture.java
```

</details>

## Infrastructura locală de testare

[Execuția calificării](../testing/execution/ATF_QualificationExecution.md) · [Responsabilitatea testelor adaptorului Android](../testing/ATF_Android.md#suprafețe-testate) · [Calificarea resurselor de raportare](../testing/reporting/ATF_Presentation.md#consumer-resource-envelope)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: AND-COLLECTION-DETACH-EN
    status: ACTIVE
    base: ce2d77225e0bda14296a4e6cdd1aafcb219d9a5e
    expires: 2027-01-19
    reason: >-
      Verifică păstrarea intervalului vizibil la detașarea mesei Android și continuarea lui exclusiv pe masa nouă.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --offline'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: AND-COLLECTION-DETACH-RO
    status: ACTIVE
    base: 7db1cbaca096ade6ec08be907c90e4dec816c0fd
    expires: 2027-01-19
    reason: >-
      Verifică păstrarea intervalului vizibil la detașarea mesei Android și continuarea lui exclusiv pe masa nouă.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --offline'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: AUTOGAME-PENDING-STOP-EN
    status: ACTIVE
    base: a21884ba9e3ae8afe398b73897a4e92810cb7ce4
    expires: 2027-01-19
    reason: >-
      Qualify the active AutoGame stop action against a completed bid or card result queued on the owner thread.
      Check the exact saved session, accepted command journal and positive delivery control.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --offline'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: AUTOGAME-PENDING-STOP-RO
    status: ACTIVE
    base: 21b4605cb924e397c1f8c62d4945926d5f1dc64c
    expires: 2027-01-19
    reason: >-
      Qualify the active AutoGame stop action against a completed bid or card result queued on the owner thread.
      Check the exact saved session, accepted command journal and positive delivery control.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --offline'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: GRADLE-CORE-660-EN
    status: ACTIVE
    base: 7552f8a860ded5a5163248ed4a0d69f8b2a9041c
    expires: 2027-01-19
    reason: >-
      Check conditioned contract points under the correct probability model and retain neutral RoundSix parity.
      Qualify one final Extent publication for all 658 original test methods and both added contract regressions.
      Preserve explicit checkpoint selections.
      Validate the published local rules and the opposite-language help on both documentation editions.
    proof: 'gradlew.bat -p algorithm-build :game-core:test --offline --no-daemon'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/LargeHandStrategyTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/documentation/HelpMarkdownComponentTest.java
      - whist-lab-app/game-core/src/test/resources/app-help/english.txt
      - whist-lab-app/gradle/component-audit.gradle
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleAuditedTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleReport.java
  - id: GRADLE-CORE-660-RO
    status: ACTIVE
    base: ca9875a414c65f0e8f65a46de8b17b1a5bf1a7bf
    expires: 2027-01-19
    reason: >-
      Check conditioned contract points under the correct probability model and retain neutral RoundSix parity.
      Qualify one final Extent publication for all 658 original test methods and both added contract regressions.
      Preserve explicit checkpoint selections.
      Validate the published local rules and the opposite-language help on both documentation editions.
    proof: 'gradlew.bat -p algorithm-build :game-core:test --offline --no-daemon'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/policy/LargeHandStrategyTest.java
      - whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/documentation/HelpMarkdownComponentTest.java
      - whist-lab-app/game-core/src/test/resources/app-help/english.txt
      - whist-lab-app/gradle/component-audit.gradle
      - whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleAuditedTest.java
      - whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/GradleReport.java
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

## Interfața comună pentru jocuri de cărți

[Feedback pentru interfața comună](../feedback/ATF_Platform.md#shared-card-interface)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: UI04-FIRST-DRAW-EN
    status: ACTIVE
    base: 33d9470f94750e000a97b0805f4a85ac9db24623
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: UI04-FIRST-DRAW-RO
    status: ACTIVE
    base: d85c7437d3fbcd1b2662fb029bc524a33d55dfd0
    expires: 2027-01-12
    reason: Preserve the first-draw callback owned by the replacement table.
    proof: 'gradlew.bat :app:testDebugDisplayComponents --tests ro.whistlab.app.screens.AutoGameHeaderComponentTest.staleFirstDrawCannotConsumeTheReplacementCallback'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

</details>

## Publicatorul Extent pentru browser

Lansatorul PowerShell și classpath-ul din cache au fost verificate în ambele ediții. Raportul pereche păstrează și capturile originale ale dispozitivului inline. [Recipisa de calificare](../../artifacts/qualification/web-android-normal-diagnostics/evidence/qualification.json)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WEB16-EXTENT-POM-EN
    status: ACTIVE
    base: 819f3b576c8bf793623d6fa62f24764df31fe765
    expires: 2027-01-20
    reason: Rezolvă biblioteca Reporting din POM-ul Maven și păstrează scenariile pereche Android și Chrome cu dovezile inline.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#pairedSanityPublishesEverySemanticRoleAndItsOwnFourImages
      negative:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#missingCaptureIsRejectedBeforeReportCreation
    paths:
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WEB16-EXTENT-POM-RO
    status: ACTIVE
    base: 204c8b145e9c4ec313ecc32f4d4225ede376c026
    expires: 2027-01-20
    reason: Rezolvă biblioteca Reporting din POM-ul Maven și păstrează scenariile pereche Android și Chrome cu dovezile inline.
    proof: 'mvn -o -pl atf-tests -am -Dtest=BrowserExtentPublicationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#pairedSanityPublishesEverySemanticRoleAndItsOwnFourImages
      negative:
        - atf.tests.reporting.browser.BrowserExtentPublicationComponentTest#missingCaptureIsRejectedBeforeReportCreation
    paths:
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Pachetul comun de teste Browser

[Calificarea Browser 0.7](../../artifacts/qualification/web-browser-07-shared-package/README.md) consemnează exportul verificat și proba de control cu planul omis.

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WEB15-PACKAGED-FLOW-PLAN-EN
    status: ACTIVE
    base: 7aceef6d9cff4cb044c5cdbdb7611791afbeb5e1
    expires: 2027-01-21
    reason: Păstrează același contract de flux în surse și în JAR-ul Browser de teste extras și leagă topologia dependențelor de intrările verificate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest#minimalFlowsReconcileHandsAndRejectMatricesOrExcessiveCaptures,AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/flow-budget.test.mjs atf-ui-browser/tests/sanity-plan.test.mjs atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - atf-ui-browser/tests/sanity-plan.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WEB15-PACKAGED-FLOW-PLAN-RO
    status: ACTIVE
    base: e23e043b359bf8055f627ac505e8c06ad4511dea
    expires: 2027-01-21
    reason: Păstrează același contract de flux în surse și în JAR-ul Browser de teste extras și leagă topologia dependențelor de intrările verificate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WhistSurfaceAdapterComponentTest#minimalFlowsReconcileHandsAndRejectMatricesOrExcessiveCaptures,AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-ui-browser/tests/flow-budget.test.mjs atf-ui-browser/tests/sanity-plan.test.mjs atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - atf-ui-browser/tests/sanity-plan.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Publicarea compactă în RAG

[Calificarea publicării](../../artifacts/qualification/component-compact-report/README.md) consemnează raportul sigilat, invocările restaurate și proba de conversie istorică.

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WHIST-COMPACT-RAG-PUBLICATION-EN
    status: ACTIVE
    base: 37ccc46c353179c446f0a745888a1c99e98495d1
    expires: 2027-01-20
    reason: Qualify compact release publication and offline restoration against the original sealed manifest.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest,ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation,ReleaseCommitEvidenceComponentTest,ReleaseIntegrityGovernanceTest,ReleaseEvidenceRetentionGovernanceTest,ReleaseSuiteReportingGovernanceTest,ReleaseToolsScriptBoundaryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#compactPublicationPreservesOfflineEvidence
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#publicationSealsTheManifestBeforeObservingGithub
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ReleasePublicationSealComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/tools/compact-publication.test.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - atf-tests/tools/invocation-body-store.test.mjs
      - atf-tests/tools/local-release-sync.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/scripts/Publish-GithubRelease.ps1
      - release-tools/scripts/README.md
  - id: WHIST-COMPACT-RAG-PUBLICATION-RO
    status: ACTIVE
    base: 548484fe3dfb964c3f5b210f1be6f8926f56341a
    expires: 2027-01-20
    reason: Qualify compact release publication and offline restoration against the original sealed manifest.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleasePublicationSealComponentTest,ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation,ReleaseCommitEvidenceComponentTest,ReleaseIntegrityGovernanceTest,ReleaseEvidenceRetentionGovernanceTest,ReleaseSuiteReportingGovernanceTest,ReleaseToolsScriptBoundaryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#compactPublicationPreservesOfflineEvidence
      negative:
        - atf.tests.governance.documentation.release.rag.scope.ReleasePublicationSealComponentTest#publicationSealsTheManifestBeforeObservingGithub
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ReleasePublicationSealComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/tools/compact-publication.test.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - atf-tests/tools/invocation-body-store.test.mjs
      - atf-tests/tools/local-release-sync.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - release-tools/scripts/Publish-GithubRelease.ps1
      - release-tools/scripts/README.md
```

</details>

## Dovezile finale de recuperare a componentelor

Raportul acceptat și recipisele de recuperare formează dovada componentei pentru o ediție nouă. [Contractul predării](../testing/reporting/ATF_Handoff.md#component-release-recovery)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WHIST-FINAL-RECOVERY-EVIDENCE-EN
    status: ACTIVE
    base: 3643840fc6e3bd0800ef25f89e3ae29500758c78
    expires: 2027-01-20
    reason: Seal final component evidence and reject intermediate attempts from new Android release dossiers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons+interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures+aFailedRetryStaysFailedUntilOnlyItsRemainingIdentitiesPass+partialDiscoveryKeepsSevenPassingBodiesAndRunsOnlyUnresolvedCases+interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate+changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused,ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation
      negative:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - atf-tests/tools/compact-publication.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-FINAL-RECOVERY-EVIDENCE-RO
    status: ACTIVE
    base: aa49b3c2d6872c2e067a1a1299d2b22bfda1363c
    expires: 2027-01-20
    reason: Seal final component evidence and reject intermediate attempts from new Android release dossiers.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons+interruptedStaticPopulationResumesTheMissingBodiesFromDurableCaptures+aFailedRetryStaysFailedUntilOnlyItsRemainingIdentitiesPass+partialDiscoveryKeepsSevenPassingBodiesAndRunsOnlyUnresolvedCases+interruptedDiscoveryKeepsAllThreePassesFromTheCompletedTemplate+changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused,ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#retryRunsOnlyFailedAndAbortedIdsAndRepublishesOriginalComparisons
        - atf.tests.governance.documentation.release.rag.scope.ComponentEvidenceScopeComponentTest#githubPublicationResumesByIdAndVerifiesDownloadsBeforeRotation
      negative:
        - atf.tests.execution.recovery.InvocationRecoveryComponentTest#changedSourcesUnknownPopulationsAndTamperedEvidenceAreRefused
    paths:
      - atf-tests/src/test/java/atf/tests/execution/components/ComponentSuiteExecution.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java
      - atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java
      - atf-tests/tools/compact-publication.test.mjs
      - atf-tests/tools/evaluate-release-rag.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Guvernanța lansării complete

Calificarea release-ului verifică versiunea comună a instrumentului de acoperire și pachetul responsabil pentru dovezile publicate. [Predarea recuperării](../testing/reporting/ATF_Handoff.md#component-release-recovery)

<details>
<summary><strong>Controale pentru bazele revizuite</strong></summary>

```yaml
testChanges:
  - id: WHIST-FINAL-RELEASE-GOVERNANCE-EN
    status: ACTIVE
    base: ec3aeab8aa5513ad64a37a2ff5327e408dede99c
    allowDelete: true
    expires: 2027-01-20
    reason: Verify package ownership, centralized coverage, native viewport bounds, and the original bytes of retained reports.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries,ReleaseIntegrityGovernanceTest,ReleaseCommitEvidenceComponentTest,MavenCoverageProfileComponentTest,TestChangeDomainComponentTest,AndroidUiDriverComponentTest,ReleasePresentationGovernanceTest#everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset,DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape,TestingStrategyGovernanceTest#oneStrategyOwnerServesAllReleasesAndGenericTestingGuides -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#liveProfileCapturesUnfilteredCoverageInOneOptInFork
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#fixedHeaderSiblingsDoNotEnterTheScrollViewportContract
      negative:
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#nonScrollableViewportRejectsNestedContentBeyondItsBounds
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#rejectsActivationStaleDataFilteringAndIncompleteReports
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/UiHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-tests/src/main/java/atf/tests/quality/MavenCoverageProfile.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/coverage/MavenCoverageProfileComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-FINAL-RELEASE-GOVERNANCE-RO
    status: ACTIVE
    base: 7ed287f9c76a0923dac0732203436201e23b8937
    allowDelete: true
    expires: 2027-01-20
    reason: Verify package ownership, centralized coverage, native viewport bounds, and the original bytes of retained reports.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries,ReleaseIntegrityGovernanceTest,ReleaseCommitEvidenceComponentTest,MavenCoverageProfileComponentTest,TestChangeDomainComponentTest,AndroidUiDriverComponentTest,ReleasePresentationGovernanceTest#everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset,DocumentationReadmeStructureGovernanceTest#ownerDocumentsKeepAReadableStableShape,TestingStrategyGovernanceTest#oneStrategyOwnerServesAllReleasesAndGenericTestingGuides -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.source.AtfSourceQualityGovernanceTest#sourcesRespectPackagePathsImportsAndProductionBoundaries
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#liveProfileCapturesUnfilteredCoverageInOneOptInFork
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#fixedHeaderSiblingsDoNotEnterTheScrollViewportContract
      negative:
        - atf.android.e2e.driver.AndroidUiDriverComponentTest#nonScrollableViewportRejectsNestedContentBeyondItsBounds
        - atf.tests.governance.source.quality.coverage.MavenCoverageProfileComponentTest#rejectsActivationStaleDataFilteringAndIncompleteReports
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/UiHierarchy.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyDocument.java
      - atf-tests/src/main/java/atf/tests/quality/MavenCoverageProfile.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidenceComponentTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/reporting/ReleaseSuiteReportingGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/quality/coverage/MavenCoverageProfileComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Legarea observațiilor la masa Whist

Licitația și jocul observă rădăcina montată a mesei. Testul verifică legăturile curente și respinge legăturile invalide.

<details>
<summary><strong>Verificarea legăturilor Whist</strong></summary>

```yaml
testChanges:
  - id: WHIST-MOUNTED-BINDINGS-EN
    status: ACTIVE
    base: ec3aeab8aa5513ad64a37a2ff5327e408dede99c
    expires: 2027-01-20
    reason: Require the mounted observation root for both bidding and play, preserving the binding failure checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WhistBindingComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#mountedWhistViewsSupplyCurrentHeaderTrumpAndCardBindings
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#missingDuplicateClippedAndDisposedWhistBindingsAreRejected
    paths:
      - atf-ui-browser/tests/whist-native-bindings.test.mjs
  - id: WHIST-MOUNTED-BINDINGS-RO
    status: ACTIVE
    base: 7ed287f9c76a0923dac0732203436201e23b8937
    expires: 2027-01-20
    reason: Require the mounted observation root for both bidding and play, preserving the binding failure checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WhistBindingComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#mountedWhistViewsSupplyCurrentHeaderTrumpAndCardBindings
      negative:
        - atf.tests.governance.documentation.release.rag.nativeproof.WhistBindingComponentTest#missingDuplicateClippedAndDisposedWhistBindingsAreRejected
    paths:
      - atf-ui-browser/tests/whist-native-bindings.test.mjs
```

</details>

## Dovezi compacte pentru publicarea rapoartelor Android

Testele de componentă compară integral șirurile HTML. Dovezile rețin verdictul, punctele de control, capturile și verificările de respingere.

<details>
<summary><strong>Revizuirea dovezilor de publicare</strong></summary>

```yaml
testChanges:
  - id: WHIST-COMPACT-PUBLISHER-WITNESSES-EN
    status: ACTIVE
    base: 24e33de5772b9ce221df4ead4a2f6346e7abfef7
    expires: 2027-01-20
    reason: Record exact Android publisher markup comparisons as boolean witnesses while preserving component evidence and rejection checks.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiFlowReportPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot
      negative:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesFalseDriverTitleWithIdenticalRowsComparisonsAndPng
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-COMPACT-PUBLISHER-WITNESSES-RO
    status: ACTIVE
    base: 3d14ea4f5818f0c4f64fea9b20923344ce944c1b
    expires: 2027-01-20
    reason: Record exact Android publisher markup comparisons as boolean witnesses while preserving component evidence and rejection checks.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=AndroidUiFlowReportPublisherTest -Dsurefire.failIfNoSpecifiedTests=false test'
    checks:
      positive:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#publishesEachAndroidCheckpointWithStandardUiTablesAndInlineScreenshot
      negative:
        - atf.android.e2e.support.AndroidUiFlowReportPublisherTest#refusesFalseDriverTitleWithIdenticalRowsComparisonsAndPng
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/support/AndroidUiFlowReportPublisherTest.java
      - config/atf-component-reader-seals.json
```

</details>

## Restaurarea compactă RAG pe versiuni

Rapoartele compacte de lucru și cele publicate se restaurează într-un director denumit după versiune. Testele verifică identitatea octeților și resping denumirile de versiune nesigure.

<details>
<summary><strong>Revizuirea căii de restaurare</strong></summary>

```yaml
testChanges:
  - id: WHIST-VERSIONED-COMPACT-RAG-RESTORE-EN
    status: ACTIVE
    base: 24e33de5772b9ce221df4ead4a2f6346e7abfef7
    expires: 2027-01-20
    reason: Restore both compact report layouts in an isolated versioned leaf and reject unsafe versions before any RAG gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=QualificationLauncherComponentTest#compactCandidateRestoresBeforeRagAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
  - id: WHIST-VERSIONED-COMPACT-RAG-RESTORE-RO
    status: ACTIVE
    base: 3d14ea4f5818f0c4f64fea9b20923344ce944c1b
    expires: 2027-01-20
    reason: Restore both compact report layouts in an isolated versioned leaf and reject unsafe versions before any RAG gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=QualificationLauncherComponentTest#compactCandidateRestoresBeforeRagAdmission -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - release-tools/scripts/Invoke-ReleaseRag.ps1
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
```

</details>

## Poarta unitară pentru corpurile rapoartelor

Colecția de raportare execută testele unitare și înregistrează o singură observație pentru calificare.

<details>
<summary><strong>Revizia corpurilor rapoartelor</strong></summary>

```yaml
testChanges:
  - id: WHIST-REPORT-BODY-UNIT-GATE-EN
    status: ACTIVE
    base: f509e3cd72d2aeffb8bec43df4c08250e22d6594
    expires: 2027-01-15
    reason: Execute the report-body unit tests in ordinary reporting qualification and retain a compact receipt that verifies the complete population.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-BODY-UNIT-GATE-RO
    status: ACTIVE
    base: 29e31268b2ebb28490c68ba30665ec3f98035916
    expires: 2027-01-15
    reason: Execute the report-body unit tests in ordinary reporting qualification and retain a compact receipt that verifies the complete population.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

</details>

## Versiunea Whist 0.35.1

```yaml
testChanges:
  - id: WHIST-0351-RELEASE-VERSION-EN
    status: ACTIVE
    base: f509e3cd72d2aeffb8bec43df4c08250e22d6594
    expires: 2027-01-15
    reason: Bind the 0.35.1 versionName and versionCode to the signed candidate and verify exact reconstruction of the previous Gradle input.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0351-RELEASE-VERSION-RO
    status: ACTIVE
    base: 29e31268b2ebb28490c68ba30665ec3f98035916
    expires: 2027-01-15
    reason: Bind the 0.35.1 versionName and versionCode to the signed candidate and verify exact reconstruction of the previous Gradle input.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
```

## Verificarea portabilă a retenției

```yaml
testChanges:
  - id: WHIST-REPORT-RETENTION-PORTABILITY-EN
    status: ACTIVE
    base: f509e3cd72d2aeffb8bec43df4c08250e22d6594
    expires: 2027-01-15
    reason: Verify the full retained artifact population through Git standard input and allow the same byte-exact archive restoration to finish on Windows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseEvidenceRetentionGovernanceTest,ReleaseSuiteReportingGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
  - id: WHIST-REPORT-RETENTION-PORTABILITY-RO
    status: ACTIVE
    base: 29e31268b2ebb28490c68ba30665ec3f98035916
    expires: 2027-01-15
    reason: Verify the full retained artifact population through Git standard input and allow the same byte-exact archive restoration to finish on Windows.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseEvidenceRetentionGovernanceTest,ReleaseSuiteReportingGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/PublishedReleasePayload.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/handoff/ReleaseCommitEvidence.java
```

## Integritatea artefactelor restaurate

```yaml
testChanges:
  - id: WHIST-RESTORED-APK-INTEGRITY-EN
    status: ACTIVE
    base: f509e3cd72d2aeffb8bec43df4c08250e22d6594
    expires: 2027-01-15
    reason: Check the restored APK inside the isolated artifacts root while preserving registered-path, archive, hash and payload inventory validation.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseIntegrityGovernanceTest#registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
  - id: WHIST-RESTORED-APK-INTEGRITY-RO
    status: ACTIVE
    base: 29e31268b2ebb28490c68ba30665ec3f98035916
    expires: 2027-01-15
    reason: Check the restored APK inside the isolated artifacts root while preserving registered-path, archive, hash and payload inventory validation.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseIntegrityGovernanceTest#registeredReleasesKeepTheirActualApkManifestPayloadAndSuccessfulJunitPopulation -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java
```

## Potrivirea textului rapoartelor în suita unitară

```yaml
testChanges:
  - id: WHIST-REPORT-TEXT-UNIT-GATE-EN
    status: ACTIVE
    base: 7f33ffe315f1dce4866db4bcc6929457f91abee7
    expires: 2027-01-15
    reason: Move the three deterministic report text cases into unit scope and verify every case under the existing reporting component gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/text/ReportTextValueMatcherTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-TEXT-UNIT-GATE-RO
    status: ACTIVE
    base: a2cde17a279917c31489203c02a15eb2b2b5cd8f
    expires: 2027-01-15
    reason: Move the three deterministic report text cases into unit scope and verify every case under the existing reporting component gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/text/ReportTextValueMatcherTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Auditul textului din rapoarte în suita unitară

```yaml
testChanges:
  - id: WHIST-REPORT-AUDIT-UNIT-GATE-EN
    status: ACTIVE
    base: bfb2072c3d05c893b4854c05553add3be895c88d
    expires: 2027-01-15
    reason: Move the three pure report text audit cases into unit scope and keep complete outcomes in the existing reporting gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameReportTextAuditContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportTextAuditContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-AUDIT-UNIT-GATE-RO
    status: ACTIVE
    base: 833df74d85e088171a42ecae76e13067a2cb27a4
    expires: 2027-01-15
    reason: Move the three pure report text audit cases into unit scope and keep complete outcomes in the existing reporting gate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameReportTextAuditContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportTextAuditContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Cititorii probei native și ai raportării Extent

```yaml
testChanges:
  - id: WHIST-NATIVE-DOWNLOAD-READERS-EN
    status: ACTIVE
    base: be32c602a5ebd796fbb1e9ac29e1927380c5458c
    expires: 2027-01-15
    reason: Bind the native DownloadManager launcher and the Extent evidence publisher to the reviewed reader policy.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-NATIVE-DOWNLOAD-READERS-RO
    status: ACTIVE
    base: d9354ea91169c2397378881051397de38b08fcf6
    expires: 2027-01-15
    reason: Bind the native DownloadManager launcher and the Extent evidence publisher to the reviewed reader policy.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfCollectionOwnershipComponentTest#topologyMissingSealsAndUnknownReaderScopesCannotNarrowQualification -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Selecția unitară a dovezilor și cititorul lansatorului Android

```yaml
testChanges:
  - id: WHIST-SELECTION-UNIT-NATIVE-READER-EN
    status: ACTIVE
    base: d05fc9c587d8a71b627187e16914f55127a55741
    expires: 2027-01-15
    reason: Execute pure evidence-selection cases under the reporting unit gate and admit the revised Android launcher reader.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameReportTextAuditContractTest,EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-tests/tools/android-user-ownership.test.mjs atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractFixture.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-SELECTION-UNIT-NATIVE-READER-RO
    status: ACTIVE
    base: 991e7ac4c40a21628782347664d18114f4fb7625
    expires: 2027-01-15
    reason: Execute pure evidence-selection cases under the reporting unit gate and admit the revised Android launcher reader.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameEvidenceBodiesUnitTest,ReportTextValueMatcherTest,GameReportTextAuditContractTest,EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test; node --test atf-tests/tools/android-user-ownership.test.mjs atf-tests/tools/atf-reader-seals.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractFixture.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Valorile raportului la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-VALUES-UNIT-EN
    status: ACTIVE
    base: dd8d68ac607eb662324bb6b31217e888762a7072
    expires: 2027-01-15
    reason: Verifică formatarea valorilor, setările tipizate și reutilizarea valorilor inline prin poarta unitară comună. Păstrează verificările YAML, recipisele capturate și publicarea arhivei la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPolicyContractTest,LearningRunReportContractTest,GameReportPresentationUnitTest,InlineComparisonValuesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/InlineComparisonValuesUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-VALUES-UNIT-RO
    status: ACTIVE
    base: 31498ff9affb280dd118e8b7fd4de984389e6e47
    expires: 2027-01-15
    reason: Verifică formatarea valorilor, setările tipizate și reutilizarea valorilor inline prin poarta unitară comună. Păstrează verificările YAML, recipisele capturate și publicarea arhivei la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPolicyContractTest,LearningRunReportContractTest,GameReportPresentationUnitTest,InlineComparisonValuesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/InlineComparisonValuesUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea recipiselor și a profilurilor de memorie la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-ADMISSION-UNIT-EN
    status: ACTIVE
    base: 4e879872e31c7a765b51503077b1078bb2ec3bf9
    expires: 2027-01-15
    reason: Verifică admiterea recipiselor și independența axelor de memorie în poarta unitară. Componentele exercită profilul real și resping publicarea după modificarea unei surse închise.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,ReportHeapProfileUnitTest,ReportHeapComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractFixture.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapProfileAssertions.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapProfileUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-ADMISSION-UNIT-RO
    status: ACTIVE
    base: baf44429559647943d6a501234500aabf8c86a7c
    expires: 2027-01-15
    reason: Verifică admiterea recipiselor și independența axelor de memorie în poarta unitară. Componentele exercită profilul real și resping publicarea după modificarea unei surse închise.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,ReportHeapProfileUnitTest,ReportHeapComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractFixture.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapProfileAssertions.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapProfileUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Versiunea Whist 0.35.2

```yaml
testChanges:
  - id: WHIST-0352-RELEASE-VERSION-EN
    status: ACTIVE
    base: a1406843478c8f58e7527c26473ca7af1ce9aafe
    expires: 2027-01-15
    reason: Leagă release-ul Android semnat de versiunea Whist 0.35.2 și verifică limita de reutilizare a componentelor la schimbarea versiunii.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0352-RELEASE-VERSION-RO
    status: ACTIVE
    base: 9a69734bf60e682d63b13924b882000c0a7fb088
    expires: 2027-01-15
    reason: Leagă release-ul Android semnat de versiunea Whist 0.35.2 și verifică limita de reutilizare a componentelor la schimbarea versiunii.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
```

## Selecția probei de distribuție nativă

```yaml
testChanges:
  - id: WHIST-0352-NATIVE-DISTRIBUTION-SCOPE-EN
    status: ACTIVE
    base: a1406843478c8f58e7527c26473ca7af1ce9aafe
    expires: 2027-01-15
    reason: Direcționează lansatorul probei DownloadManager către calificarea de componentă și păstrează selecția Android pentru căile de execuție necunoscute.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-reader-seals.json
  - id: WHIST-0352-NATIVE-DISTRIBUTION-SCOPE-RO
    status: ACTIVE
    base: 9a69734bf60e682d63b13924b882000c0a7fb088
    expires: 2027-01-15
    reason: Direcționează lansatorul probei DownloadManager către calificarea de componentă și păstrează selecția Android pentru căile de execuție necunoscute.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-reader-seals.json
```

## Calificarea unitară a intrărilor de raportare

```yaml
testChanges:
  - id: WHIST-REPORT-INPUTS-UNIT-EN
    status: ACTIVE
    base: 6ac644359e484fc321d7956c7dea9b07d40e22c0
    expires: 2027-01-15
    reason: Verifică politica YAML și totalurile native în memorie, cu încărcarea fișierelor, inventarul rezultatelor și respingerea XML la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidencePolicyYamlUnitTest,NativeModuleResultsUnitTest,GameReportPolicyContractTest,NativeModuleResultsComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/EvidencePolicyYaml.java
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResults.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-INPUTS-UNIT-RO
    status: ACTIVE
    base: 5c4cdeac53373e44b503ee836099f5ae25973bee
    expires: 2027-01-15
    reason: Verifică politica YAML și totalurile native în memorie, cu încărcarea fișierelor, inventarul rezultatelor și respingerea XML la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidencePolicyYamlUnitTest,NativeModuleResultsUnitTest,GameReportPolicyContractTest,NativeModuleResultsComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/EvidencePolicyYaml.java
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResults.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Calificarea unitară a politicii de selecție a dovezilor

```yaml
testChanges:
  - id: WHIST-REPORT-SELECTION-UNIT-EN
    status: ACTIVE
    base: c5bc49b7470a1af4b1cc3e8c9a630a8613691d76
    expires: 2027-01-15
    reason: Verifică în memorie regulile YAML și independența selecției față de mutații. Păstrează capturarea politicii din fișier, raportul randat, auditul omisiunilor și refuzul publicării parțiale la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidencePolicyYamlUnitTest,EvidenceSelectionPolicyUnitTest,EvidenceSelectionContractTest,GameReportPolicyContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-SELECTION-UNIT-RO
    status: ACTIVE
    base: be2e2cb6a266ec85dc1dfb6d5d71f77e3bdcd778
    expires: 2027-01-15
    reason: Verifică în memorie regulile YAML și independența selecției față de mutații. Păstrează capturarea politicii din fișier, raportul randat, auditul omisiunilor și refuzul publicării parțiale la nivel de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidencePolicyYamlUnitTest,EvidenceSelectionPolicyUnitTest,EvidenceSelectionContractTest,GameReportPolicyContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea valorilor capturate cu memorie limitată

```yaml
testChanges:
  - id: WHIST-REPORT-HEAP-RECOVERY-EN
    status: ACTIVE
    base: c02877c0cfe5ab8eb4e96f88748d4e9b016647dc
    expires: 2027-01-31
    reason: Citește elementele PRE în flux pentru a verifica toate valorile originale cu alocări limitate. Păstrează cele șase profiluri de randare izolate, plafonul de memorie și termenul existent al procesului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReportHeapUnitTest,ReportHeapComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/CapturedTextProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapUnitTest.java
  - id: WHIST-REPORT-HEAP-RECOVERY-RO
    status: ACTIVE
    base: e5b31cae6ae314de6ff0de5142494c811f2f11b7
    expires: 2027-01-31
    reason: Citește elementele PRE în flux pentru a verifica toate valorile originale cu alocări limitate. Păstrează cele șase profiluri de randare izolate, plafonul de memorie și termenul existent al procesului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReportHeapUnitTest,ReportHeapComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/CapturedTextProbe.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapUnitTest.java
```

## Calificarea unitară a câmpurilor de timp

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-SIX-EN
    status: ACTIVE
    base: c02877c0cfe5ab8eb4e96f88748d4e9b016647dc
    expires: 2027-01-31
    reason: Verifică în codec câmpurile lipsă și identificatorii independenți ai timpilor. Păstrează redarea intervalelor originale și refuzul fazei greșite prin Extent și rendererul HTML de rezervă. Sigiliile finale ale cititorilor leagă ambele schimbări de raportare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidPhaseTimingCodecTest,AndroidPhaseTraceReplayContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-SIX-RO
    status: ACTIVE
    base: e5b31cae6ae314de6ff0de5142494c811f2f11b7
    expires: 2027-01-31
    reason: Verifică în codec câmpurile lipsă și identificatorii independenți ai timpilor. Păstrează redarea intervalelor originale și refuzul fazei greșite prin Extent și rendererul HTML de rezervă. Sigiliile finale ale cititorilor leagă ambele schimbări de raportare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidPhaseTimingCodecTest,AndroidPhaseTraceReplayContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
```

## Calificarea unitară a grupurilor de câmpuri obligatorii

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-SEVEN-EN
    status: ACTIVE
    base: eac489b35ede95cca6d6a3bbe37f423a2d706002
    expires: 2027-01-31
    reason: Verifică în memorie gruparea câmpurilor obligatorii și independența față de bugetul opțional. Păstrează în Extent ordinea exactă a rândurilor, ultima valoare integrală și contoarele bugetului opțional comun.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,GameEvidenceBodiesContractTest,GameReportPublicationContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-SEVEN-RO
    status: ACTIVE
    base: 93e78b72ab7047eb7aa4317be734fac517bb29c6
    expires: 2027-01-31
    reason: Verifică în memorie gruparea câmpurilor obligatorii și independența față de bugetul opțional. Păstrează în Extent ordinea exactă a rândurilor, ultima valoare integrală și contoarele bugetului opțional comun.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,GameEvidenceBodiesContractTest,GameReportPublicationContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
```

## Calificarea unitară a referințelor din rapoartele autonome

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-EIGHT-EN
    status: ACTIVE
    base: fdd5d946f9f885440d5b712893d48f1c307c7cfe
    expires: 2027-01-31
    reason: Verifică în memorie referințele raportului autonom. Păstrează predarea reală din fișier și refuzul unei referințe externe chiar dacă sigiliul este valid.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StandaloneReportContractComponentTest,StandaloneReportReferencesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-EIGHT-RO
    status: ACTIVE
    base: a54c0d766260da6c568ca2431e1a0bf557b08070
    expires: 2027-01-31
    reason: Verifică în memorie referințele raportului autonom. Păstrează predarea reală din fișier și refuzul unei referințe externe chiar dacă sigiliul este valid.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=StandaloneReportContractComponentTest,StandaloneReportReferencesUnitTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## XML-ul rapoartelor native la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-NINE-EN
    status: ACTIVE
    base: ba0329bc993d7165af28864d35cf3f81fd78a045
    expires: 2027-01-31
    reason: Mută parsarea XML deterministă în unitare și păstrează în componente citirea rapoartelor native din fișiere.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeModuleResultsUnitTest,NativeModuleResultsComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResults.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-NINE-RO
    status: ACTIVE
    base: 89f672d06e00831fb57f9969513d8ef8377d6e29
    expires: 2027-01-31
    reason: Mută parsarea XML deterministă în unitare și păstrează în componente citirea rapoartelor native din fișiere.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeModuleResultsUnitTest,NativeModuleResultsComponentTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResults.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

## Admiterea rapoartelor de învățare la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-TEN-EN
    status: ACTIVE
    base: 39f507f2d4a76d1da5e1eb80663d71de73c158ce
    expires: 2027-01-31
    reason: Mută admiterea deterministă a recipiselor de învățare în unitare și păstrează rezultatele și timpii în HTML-ul real.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-TEN-RO
    status: ACTIVE
    base: c28bba3cb55fd428aabca6b1800b5e48a534bdd3
    expires: 2027-01-31
    reason: Mută admiterea deterministă a recipiselor de învățare în unitare și păstrează rezultatele și timpii în HTML-ul real.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Selecția completă a dovezilor la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-ELEVEN-EN
    status: ACTIVE
    base: b391098a96bcd942ea433d2e8fb563f673f652b9
    expires: 2027-01-31
    reason: Mută selecția deterministă FULL la unitare și păstrează în componenta HTML dovezile publicate și verificarea proprietarului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,EvidenceSelectionContractTest,LearningRunReportContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-ELEVEN-RO
    status: ACTIVE
    base: 84c5edaf542aa4bc28171ad4b0b92c59d6a4d213
    expires: 2027-01-31
    reason: Mută selecția deterministă FULL la unitare și păstrează în componenta HTML dovezile publicate și verificarea proprietarului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,EvidenceSelectionContractTest,LearningRunReportContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Numărul invocărilor capturate la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-TWELVE-EN
    status: ACTIVE
    base: 57e9eef9ee2b3b8c33125069c5930ac5d6116174
    expires: 2027-01-31
    reason: Mută verificarea numărului de invocări la unitare și păstrează refuzurile recipiselor reale lipsă sau modificate în publicare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,EvidenceSelectionComponentTest#completeCompositionKeepsOriginalValuesAndRejectsChangedCaptures,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-TWELVE-RO
    status: ACTIVE
    base: 7f446a16dd05adaffb49dcb03c851e1d04a53649
    expires: 2027-01-31
    reason: Mută verificarea numărului de invocări la unitare și păstrează refuzurile recipiselor reale lipsă sau modificate în publicare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=LearningReceiptAdmissionUnitTest,LearningRunReportContractTest,EvidenceSelectionComponentTest#completeCompositionKeepsOriginalValuesAndRejectsChangedCaptures,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

### Limita corpului obligatoriu al dovezii

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-THIRTEEN-EN
    status: ACTIVE
    base: 98fd53fb0720b6f38aeb13dac315c3db85d20e45
    expires: 2027-01-31
    reason: Mută limita corpului obligatoriu în testele unitare și păstrează publicarea și refuzul pe recipise reale.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.learning.EvidenceSelectionContractTest,atf.tests.learning.LearningReceiptAdmissionUnitTest,atf.tests.reporting.GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-THIRTEEN-RO
    status: ACTIVE
    base: 779b37da14f4605b672adcab4d8a96c11d09a8e3
    expires: 2027-01-31
    reason: Mută limita corpului obligatoriu în testele unitare și păstrează publicarea și refuzul pe recipise reale.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.learning.EvidenceSelectionContractTest,atf.tests.learning.LearningReceiptAdmissionUnitTest,atf.tests.reporting.GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

### Amprenta capturii de învățare

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-FOURTEEN-EN
    status: ACTIVE
    base: 4a4cf98cc9e68edb67eb043364d549d273e4bc0d
    expires: 2027-01-31
    reason: Mută verificarea amprentei capturii la unit și păstrează refuzurile pe fișiere la admitere și publicare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.learning.LearningReceiptAdmissionUnitTest,atf.tests.learning.LearningRunReportContractTest,atf.tests.learning.selection.EvidenceSelectionComponentTest,atf.tests.reporting.GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-FOURTEEN-RO
    status: ACTIVE
    base: 0b8b0dd29e08bf1de367009f8a65e7815afb5f6f
    expires: 2027-01-31
    reason: Mută verificarea amprentei capturii la unit și păstrează refuzurile pe fișiere la admitere și publicare.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.learning.LearningReceiptAdmissionUnitTest,atf.tests.learning.LearningRunReportContractTest,atf.tests.learning.selection.EvidenceSelectionComponentTest,atf.tests.reporting.GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/learning/LearningRunReport.java
      - atf-tests/src/test/java/atf/tests/learning/LearningReceiptAdmissionUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

### Strategia de testare consolidată

```yaml
testChanges:
  - id: WHIST-TEST-STRATEGY-OWNER-EN
    status: ACTIVE
    base: 4a4cf98cc9e68edb67eb043364d549d273e4bc0d
    expires: 2027-01-31
    reason: Mută verificarea nivelurilor și a capabilităților în strategia canonică și retrage ghidul separat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.source.TestLayerGovernanceTest,atf.tests.governance.documentation.DocumentationPolicyGovernanceTest,atf.tests.governance.documentation.strategy.TestingStrategyGovernanceTest,atf.tests.governance.documentation.links.DocumentationLinkGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java
      - config/atf-catalog-repair-profile.json
      - docs/testing/ATF_TestingGuide.md
    allowDelete: true
  - id: WHIST-TEST-STRATEGY-OWNER-RO
    status: ACTIVE
    base: 0b8b0dd29e08bf1de367009f8a65e7815afb5f6f
    expires: 2027-01-31
    reason: Mută verificarea nivelurilor și a capabilităților în strategia canonică și retrage ghidul separat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.source.TestLayerGovernanceTest,atf.tests.governance.documentation.DocumentationPolicyGovernanceTest,atf.tests.governance.documentation.strategy.TestingStrategyGovernanceTest,atf.tests.governance.documentation.links.DocumentationLinkGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/capability/CapabilityEvidenceRules.java
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
      - atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java
      - config/atf-catalog-repair-profile.json
      - docs/testing/ATF_TestingGuide.md
    allowDelete: true
```

### Bugetul opțional comun al raportului

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-FIFTEEN-EN
    status: ACTIVE
    base: ca231319d3e23ccc6f7aace68fad8140153f7115
    expires: 2027-01-31
    reason: Verifică direct bugetul opțional comun și păstrează inventarul publicat și câmpurile obligatorii în matricea Extent existentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/GameReportPresentation.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportSession.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-FIFTEEN-RO
    status: ACTIVE
    base: 4df80fccdcfaa2835441736c8fcacb385144309c
    expires: 2027-01-31
    reason: Verifică direct bugetul opțional comun și păstrează inventarul publicat și câmpurile obligatorii în matricea Extent existentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/GameReportPresentation.java
      - atf-tests/src/main/java/atf/tests/reporting/GameReportSession.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
```

### Admiterea raportului autonom

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-SIXTEEN-EN
    status: ACTIVE
    base: e4d27afdbde45a410955b6d6d65c2875e414934c
    expires: 2027-01-31
    reason: Verifică octeții raportului autonom la nivel unitar și păstrează admiterea și refuzurile pentru fișierul detașat real.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-SIXTEEN-RO
    status: ACTIVE
    base: 36115a66bfd02361a834fc1a9f30a329d78294d8
    expires: 2027-01-31
    reason: Verifică octeții raportului autonom la nivel unitar și păstrează admiterea și refuzurile pentru fișierul detașat real.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/main/java/atf/tests/reporting/autonomy/StandaloneReportContract.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

### Depășirea bugetului obligatoriu al raportului

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-SEVENTEEN-EN
    status: ACTIVE
    base: 533867a3c962053b1e7939b1dfcfaab13ab43a3e
    expires: 2027-01-31
    reason: Verifică limitele valorilor obligatorii și ale bugetului FULL la unit și păstrează proba publicării incomplete cu rândul de eșec original.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-SEVENTEEN-RO
    status: ACTIVE
    base: 5aee9ee63a9abbebb2c35f06a2c87a99f403d405
    expires: 2027-01-31
    reason: Verifică limitele valorilor obligatorii și ale bugetului FULL la unit și păstrează proba publicării incomplete cu rândul de eșec original.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
```

### Valori comparate inline și limitate

```yaml
testChanges:
  - id: WHIST-REPORT-UNIT-EIGHTEEN-EN
    status: ACTIVE
    base: 849eadb97309dab254f8ecc741919508b22e9478
    expires: 2027-01-31
    reason: Mută clasificarea valorilor comparate și decodarea fără pierderi la testele unitare. Păstrează în componentă dovada HTML pentru JSON tipizat și inline, precum și recuperarea integrală a textului lung.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/InlineComparisonValuesUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-UNIT-EIGHTEEN-RO
    status: ACTIVE
    base: 4bb16fc5e9d369b5b53e9151be0b800c7f52146c
    expires: 2027-01-31
    reason: Mută clasificarea valorilor comparate și decodarea fără pierderi la testele unitare. Păstrează în componentă dovada HTML pentru JSON tipizat și inline, precum și recuperarea integrală a textului lung.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/InlineComparisonValuesUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

## Versiunea Whist 0.36.0

```yaml
testChanges:
  - id: WHIST-0360-RELEASE-VERSION-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-31
    reason: Bind the governed minor version for the compact header correction to the signed Android build and verify the component reuse boundary.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0360-RELEASE-VERSION-RO
    status: ACTIVE
    base: 2bc73f61cb1c0301d84d4e09a0338e54b75cba53
    expires: 2027-01-31
    reason: Bind the governed minor version for the compact header correction to the signed Android build and verify the component reuse boundary.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
```

### Coeziunea pachetului de raportare

```yaml
testChanges:
  - id: WHIST-0353-REPORTING-COHESION-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-31
    reason: Keep the reporting policy unit tests cohesive and verify the governed Java source boundaries.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0353-REPORTING-COHESION-RO
    status: ACTIVE
    base: b4645f6e11731e06becfebb0e6f29fec318f287e
    expires: 2027-01-31
    reason: Keep the reporting policy unit tests cohesive and verify the governed Java source boundaries.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-0353-REPORTING-COHESION-REMOVE-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-31
    reason: Remove the former YAML evidence-policy test file after moving all six cases into the existing policy unit suite.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
  - id: WHIST-0353-REPORTING-COHESION-REMOVE-RO
    status: ACTIVE
    base: b4645f6e11731e06becfebb0e6f29fec318f287e
    expires: 2027-01-31
    reason: Remove the former YAML evidence-policy test file after moving all six cases into the existing policy unit suite.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=EvidenceSelectionPolicyUnitTest,GameEvidenceBodiesContractTest,AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidencePolicyYamlUnitTest.java
```

### Primary branch guidance in both editions

```yaml
testChanges:
  - id: WHIST-PRIMARY-BRANCH-LANGUAGE-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-12
    reason: Require the official main branch and push instruction in the declared documentation language and retain obsolete branch refusals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.source.workspace.PrimaryBranchGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/PrimaryBranchGovernanceTest.java
  - id: WHIST-PRIMARY-BRANCH-LANGUAGE-RO
    status: ACTIVE
    base: 3a560ccdd280fbf4b3172685b2d4bc8d196f71ca
    expires: 2027-01-12
    reason: Require the official main branch and push instruction in the declared documentation language and retain obsolete branch refusals.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.source.workspace.PrimaryBranchGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/source/workspace/PrimaryBranchGovernanceTest.java
```

### Audit index for each release edition

```yaml
testChanges:
  - id: WHIST-LOCAL-AUDIT-INDEX-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-12
    reason: Follow the published audit index for the documentation edition and retain the canonical evidence and existing rejection cases.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
  - id: WHIST-LOCAL-AUDIT-INDEX-RO
    status: ACTIVE
    base: 3a560ccdd280fbf4b3172685b2d4bc8d196f71ca
    expires: 2027-01-12
    reason: Follow the published audit index for the documentation edition and retain the canonical evidence and existing rejection cases.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.governance.documentation.release.ReleaseArtifactLayoutGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java
```

### Amprenta cititorului pentru legăturile din dosar

```yaml
testChanges:
  - id: WHIST-0353-WEB-LINK-READER-RO
    status: ACTIVE
    base: 3a560ccdd280fbf4b3172685b2d4bc8d196f71ca
    expires: 2027-01-31
    reason: Bind the edition-local documentation checks and resolve Markdown link fragments as URLs before checking files.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/atf-component-reader-seals.json
      - atf-tests/tools/web-release-dossier.test.mjs
  - id: WHIST-0353-WEB-LINK-TEST-EN
    status: ACTIVE
    base: fc12655851de4a33545e954f024dfcb7e889ae53
    expires: 2027-01-31
    reason: Resolve relative Markdown links and fragments in the audited Web dossier test without weakening ownership checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=WebReleaseDossierComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/web-release-dossier.test.mjs
```

## Instantaneul politicii de raportare și șabloanele compacte

```yaml
testChanges:
  - id: WHIST-REPORT-POLICY-AND-COMPACT-TEMPLATES-EN
    status: ACTIVE
    base: efea2bf352cb5a017ff2c0c04c624ec6daa8e6ec
    expires: 2027-01-31
    reason: Move the YAML snapshot contract to unit coverage and prove lossless storage and restoration of component report templates.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,AtfReportingComponentSuite,ReleasePublicationSealComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
      - atf-tests/tools/compact-report-store.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-POLICY-COMPONENT-REMOVE-EN
    status: ACTIVE
    base: efea2bf352cb5a017ff2c0c04c624ec6daa8e6ec
    expires: 2027-01-31
    reason: Transfer the immutable policy assertions and the equivalent YAML mutation to the registered reporting unit suite.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,AtfReportingComponentSuite,ReleasePublicationSealComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
  - id: WHIST-REPORT-POLICY-AND-COMPACT-TEMPLATES-RO
    status: ACTIVE
    base: a8f39ab387bd194264d7fa31db6d12f7d02de8fe
    expires: 2027-01-31
    reason: Move the YAML snapshot contract to unit coverage and prove lossless storage and restoration of component report templates.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,AtfReportingComponentSuite,ReleasePublicationSealComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportComponentSuite.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - atf-tests/tools/compact-report-rag-launcher.test.mjs
      - atf-tests/tools/compact-report-store.mjs
      - atf-tests/tools/compact-report-store.test.mjs
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-POLICY-COMPONENT-REMOVE-RO
    status: ACTIVE
    base: a8f39ab387bd194264d7fa31db6d12f7d02de8fe
    expires: 2027-01-31
    reason: Transfer the immutable policy assertions and the equivalent YAML mutation to the registered reporting unit suite.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,AtfReportingComponentSuite,ReleasePublicationSealComponentTest,QualificationLauncherComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPolicyContractTest.java
```

## Procese gestionate în calificarea raportării

```yaml
testChanges:
  - id: WHIST-REPORT-CHILD-PROCESS-OWNER-EN
    status: ACTIVE
    base: 2e17c5e5097275280d068255e8133711736d8afd
    expires: 2027-01-31
    reason: Use managed child execution for offline report review and publication fault probes while preserving their original evidence and functional checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProcessComponentTest.java
  - id: WHIST-REPORT-CHILD-PROCESS-OWNER-RO
    status: ACTIVE
    base: af7ed4bf130244b76a30055f71c98a9fef1e4dc9
    expires: 2027-01-31
    reason: Use managed child execution for offline report review and publication fault probes while preserving their original evidence and functional checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=atf.tests.suites.components.AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/PublicationFailureProcessComponentTest.java
```

## Verificări locale pentru raportarea Web

```yaml
testChanges:
  - id: WHIST-REPORT-LOCAL-UNIT-SHIFT-EN
    status: ACTIVE
    base: 2e17c5e5097275280d068255e8133711736d8afd
    expires: 2027-01-31
    reason: Keep deterministic Web continuity and evidence budget cases in their unit owners while retaining the browser publisher and positive continuity in reporting components.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test and node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfUnitSuite.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudget.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudgetUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-LOCAL-UNIT-SHIFT-RO
    status: ACTIVE
    base: af7ed4bf130244b76a30055f71c98a9fef1e4dc9
    expires: 2027-01-31
    reason: Keep deterministic Web continuity and evidence budget cases in their unit owners while retaining the browser publisher and positive continuity in reporting components.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test and node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
      - atf-tests/src/test/java/atf/tests/suites/AtfUnitSuite.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudget.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudgetUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a admiterii revizuirii offline

```yaml
testChanges:
  - id: WHIST-DETACHED-REVIEW-RETIRE-EN
    status: ACTIVE
    base: 9a4ff1039ad5e2497fbaa25d823332e281af251f
    expires: 2027-01-31
    reason: Retire the duplicate component invocation once the exact three Node checks are required by the unit owner.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewComponentTest.java
  - id: WHIST-DETACHED-REVIEW-UNIT-EN
    status: ACTIVE
    base: 9a4ff1039ad5e2497fbaa25d823332e281af251f
    expires: 2027-01-31
    reason: Register the detached review contract with the primary unit suite and retain mandatory reporting unit coverage and the offline browser reader.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-DETACHED-REVIEW-RETIRE-RO
    status: ACTIVE
    base: f7d61a3b8af58493279aa2dac60f47a95a51dbff
    expires: 2027-01-31
    reason: Retire the duplicate component invocation once the exact three Node checks are required by the unit owner.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewComponentTest.java
  - id: WHIST-DETACHED-REVIEW-UNIT-RO
    status: ACTIVE
    base: f7d61a3b8af58493279aa2dac60f47a95a51dbff
    expires: 2027-01-31
    reason: Register the detached review contract with the primary unit suite and retain mandatory reporting unit coverage and the offline browser reader.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/DetachedReviewUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a formei dovezilor Web

```yaml
testChanges:
  - id: WHIST-BROWSER-EVIDENCE-SHAPE-UNIT-EN
    status: ACTIVE
    base: a23fb35411ccff92d3fcaa15958e51444ac3f9e9
    expires: 2027-01-31
    reason: Test deterministic Web evidence shape in the unit owner and retain the real publisher refusal and capture checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/suites/AtfUnitSuite.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-BROWSER-EVIDENCE-SHAPE-UNIT-RO
    status: ACTIVE
    base: ae13af23c9f880cdb94506e53815c6d4b2df8ee3
    expires: 2027-01-31
    reason: Test deterministic Web evidence shape in the unit owner and retain the real publisher refusal and capture checks.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/src/test/java/atf/tests/suites/AtfUnitSuite.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - atf-ui-browser/tests/Publish-BrowserExtent.ps1
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Validarea pașilor Web și pornirea proceselor de test

```yaml
testChanges:
  - id: WHIST-BROWSER-STEP-UNIT-EN
    status: ACTIVE
    base: 0bcf88a23026fe678fb9dc6a63e2010bbc3b9204
    expires: 2027-01-31
    reason: Move deterministic Web step checks to unit coverage, retain physical publication checks and observe fixture readiness before interruption.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test && node --test --test-concurrency=1 atf-tests/tools/fixture-process.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/tools/fixture-process.test.mjs
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - config/report-producers.json
      - config/atf-component-reader-seals.json
  - id: WHIST-BROWSER-STEP-UNIT-RO
    status: ACTIVE
    base: e2598a647ce1cf75f5622e76634e4266084464a4
    expires: 2027-01-31
    reason: Move deterministic Web step checks to unit coverage, retain physical publication checks and observe fixture readiness before interruption.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test && node --test --test-concurrency=1 atf-tests/tools/fixture-process.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - atf-tests/tools/fixture-process.test.mjs
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - config/report-producers.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a fazei din captura Android

```yaml
testChanges:
  - id: WHIST-PHASE-REPLAY-UNIT-EN
    status: ACTIVE
    base: 9afb5a9afa43c6d0aeeb5de9a9b7424c39615327
    expires: 2027-01-31
    reason: Check captured phase ownership at the codec and keep positive Extent and fallback replay plus the Extent refusal.
    proof: 'mvn -o -B -ntp -pl atf-test-android,atf-tests -am -Dtest=AndroidPhaseTimingCodecTest,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-PHASE-REPLAY-UNIT-RO
    status: ACTIVE
    base: 0d1e50dabbea51f0f51e454787df39c87386931f
    expires: 2027-01-31
    reason: Check captured phase ownership at the codec and keep positive Extent and fallback replay plus the Extent refusal.
    proof: 'mvn -o -B -ntp -pl atf-test-android,atf-tests -am -Dtest=AndroidPhaseTimingCodecTest,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
```

## Proprietarul unitar al continuității Web

```yaml
testChanges:
  - id: WHIST-CONTINUITY-UNIT-OWNER-REMOVE-EN
    status: ACTIVE
    base: dbdaef445974ee3aa7377636a92907b3fa788d89
    expires: 2027-01-31
    reason: Retire the duplicate Reporting wrapper. The Web owner runs all five controlled continuity cases directly.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfReportingComponentSuite,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
  - id: WHIST-CONTINUITY-UNIT-OWNER-CATALOG-EN
    status: ACTIVE
    base: dbdaef445974ee3aa7377636a92907b3fa788d89
    expires: 2027-01-31
    reason: Refresh the Reporting selection and reader seals for the retired wrapper.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfReportingComponentSuite,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-CONTINUITY-UNIT-OWNER-REMOVE-RO
    status: ACTIVE
    base: 511db1f6c4fa6861525d8579283239030105a15e
    expires: 2027-01-31
    reason: Retire the duplicate Reporting wrapper. The Web owner runs all five controlled continuity cases directly.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfReportingComponentSuite,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/WebTableContinuityComponentTest.java
  - id: WHIST-CONTINUITY-UNIT-OWNER-CATALOG-RO
    status: ACTIVE
    base: 511db1f6c4fa6861525d8579283239030105a15e
    expires: 2027-01-31
    reason: Refresh the Reporting selection and reader seals for the retired wrapper.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfReportingComponentSuite,WhistSurfaceAdapterComponentTest -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-ui-browser/tests/table-continuity.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a bugetului comun pentru rapoarte FULL

```yaml
testChanges:
  - id: WHIST-FULL-PRESENTATION-UNIT-EN
    status: ACTIVE
    base: 8dba8582b00506d223e3720fa7a5aab4f4e8de63
    expires: 2027-01-31
    reason: Check shared FULL budget and owner accounting in the presentation unit suite while retaining real Extent and fallback publications.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-FULL-PRESENTATION-UNIT-RO
    status: ACTIVE
    base: 740616bd61dbbf501483e3a0ab5a125ec559ed0a
    expires: 2027-01-31
    reason: Check shared FULL budget and owner accounting in the presentation unit suite while retaining real Extent and fallback publications.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a dovezilor PNG

```yaml
testChanges:
  - id: WHIST-SCREENSHOT-EVIDENCE-UNIT-REMOVE-EN
    status: ACTIVE
    base: 5f2e804a3cf13dc5bafe839fc02ec3df6472bf96
    expires: 2027-01-31
    reason: Retire the component class after moving its in-memory PNG checks to the Android unit owner.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceComponentTest.java
  - id: WHIST-SCREENSHOT-EVIDENCE-UNIT-OWNER-EN
    status: ACTIVE
    base: 5f2e804a3cf13dc5bafe839fc02ec3df6472bf96
    expires: 2027-01-31
    reason: Check PNG conversion in Android unit tests and retain real Android checkpoint and observation-only rendering.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
      - atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-SCREENSHOT-EVIDENCE-UNIT-REMOVE-RO
    status: ACTIVE
    base: ec491096d723d965f27b8851162aaeeae3016552
    expires: 2027-01-31
    reason: Retire the component class after moving its in-memory PNG checks to the Android unit owner.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceComponentTest.java
  - id: WHIST-SCREENSHOT-EVIDENCE-UNIT-OWNER-RO
    status: ACTIVE
    base: ec491096d723d965f27b8851162aaeeae3016552
    expires: 2027-01-31
    reason: Check PNG conversion in Android unit tests and retain real Android checkpoint and observation-only rendering.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
      - atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a checkpointului de învățare

```yaml
testChanges:
  - id: WHIST-LEARNING-CHECKPOINT-UNIT-OWNER-EN
    status: ACTIVE
    base: a5393e98028b0fd3bbb17719e6e2ca96d421bf9b
    expires: 2027-01-31
    reason: Verify the detail modes at the unit selection owner and keep a real chunked checkpoint with complete failure text in Reporting.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-LEARNING-CHECKPOINT-UNIT-OWNER-RO
    status: ACTIVE
    base: 8ae6d9206a73eb0a37bfa1a9c6acded390c4ab9b
    expires: 2027-01-31
    reason: Verify the detail modes at the unit selection owner and keep a real chunked checkpoint with complete failure text in Reporting.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

## Verificarea unitară a auditului HTML pentru învățare

```yaml
testChanges:
  - id: WHIST-LEARNING-HTML-AUDIT-UNIT-OWNER-EN
    status: ACTIVE
    base: 493c4612d974764b140d1ffb864fc0307a506d2e
    expires: 2027-01-31
    reason: Check the learning HTML audit with in-memory mutations and retain a cross-owner refusal against the published FULL report.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-LEARNING-HTML-AUDIT-UNIT-OWNER-RO
    status: ACTIVE
    base: 2047656740751fd4de38a2cf06f3963c4478b8cb
    expires: 2027-01-31
    reason: Check the learning HTML audit with in-memory mutations and retain a cross-owner refusal against the published FULL report.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea preliminară a capturilor Web

```yaml
testChanges:
  - id: WHIST-BROWSER-CAPTURE-PREFLIGHT-OWNER-EN
    status: ACTIVE
    base: ff7f00c6598609c0fe5bedcdf27c8c2fc7ed6b03
    expires: 2027-01-31
    reason: Keep the three filesystem refusals in one browser publisher case and verify malformed image inventories at the existing browser evidence unit owner.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-BROWSER-CAPTURE-PREFLIGHT-OWNER-RO
    status: ACTIVE
    base: 58e284a2124728d4e63a7fc2c436dca484f9f622
    expires: 2027-01-31
    reason: Keep the three filesystem refusals in one browser publisher case and verify malformed image inventories at the existing browser evidence unit owner.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Publicarea raportului de joc și verificarea unitară a bugetului

```yaml
testChanges:
  - id: WHIST-GAME-PUBLICATION-MATRIX-UNIT-OWNER-EN
    status: ACTIVE
    base: e66312ee22962b75a94a10e751b73a51d9ac4bf2
    expires: 2027-01-31
    reason: Verify shared optional context accounting at unit while retaining real Extent and fallback HTML, original PNGs, all detail modes and interrupted publication.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-GAME-PUBLICATION-MATRIX-UNIT-OWNER-RO
    status: ACTIVE
    base: 90544cc09d27b9bf3775cb11c8419bfcb937b5ac
    expires: 2027-01-31
    reason: Verify shared optional context accounting at unit while retaining real Extent and fallback HTML, original PNGs, all detail modes and interrupted publication.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

## Dovada reluării fazelor Android

```yaml
testChanges:
  - id: WHIST-ANDROID-PHASE-REPLAY-WITNESS-OWNER-EN
    status: ACTIVE
    base: 2394ed7e7def4b0660e5f7c3921d8e159cfefda9
    expires: 2027-01-31
    reason: Keep field validation at the existing Android timing codec owner and preserve both real renderers and malformed-owner refusal in the component replay.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-ANDROID-PHASE-REPLAY-WITNESS-OWNER-RO
    status: ACTIVE
    base: 6f6a0d76c6fde4fada0b1521c038969c5da6d7b9
    expires: 2027-01-31
    reason: Keep field validation at the existing Android timing codec owner and preserve both real renderers and malformed-owner refusal in the component replay.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java
      - config/atf-component-reader-seals.json
```

## Dovezile Web în raport, pe scenarii

```yaml
testChanges:
  - id: WHIST-BROWSER-REPORT-EVIDENCE-OWNER-OWNER-EN
    status: ACTIVE
    base: df40b01c0dfdfebad15f8f5afd99f9320c1434d0
    expires: 2027-01-31
    reason: Regulile deterministe pentru dovezi și buget rămân la testele unitare Web. Componenta publică ambele scenarii cu PNG-urile originale într-un singur raport Extent și verifică refuzul înainte de scrierea HTML.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - config/atf-component-reader-seals.json
  - id: WHIST-BROWSER-REPORT-EVIDENCE-OWNER-OWNER-RO
    status: ACTIVE
    base: a69df9dd19142846d462b8fd5d610463042371b7
    expires: 2027-01-31
    reason: Regulile deterministe pentru dovezi și buget rămân la testele unitare Web. Componenta publică ambele scenarii cu PNG-urile originale într-un singur raport Extent și verifică refuzul înainte de scrierea HTML.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserReportFixture.java
      - config/atf-component-reader-seals.json
```

## Responsabilitatea testelor de selecție și dovezile Web originale

```yaml
testChanges:
  - id: WHIST-REPORT-SELECTION-AND-WEB-RECEIPTS-OWNER-EN
    status: ACTIVE
    base: 85a2df169cae4769247d429570c0cfd23b7c1f63
    expires: 2027-01-31
    reason: Verifică la nivel unitar profilul declarat și identitățile duplicate. Păstrează probele de proces și de publicare HTML și verifică offline cele patru arhive de dovezi Web.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-tests/tools/audit-web-contrast-archive.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/tools/audit-web-contrast-archive.mjs
      - atf-tests/tools/audit-web-contrast-archive.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-SELECTION-AND-WEB-RECEIPTS-OWNER-RO
    status: ACTIVE
    base: c13f59236a67b5909e5c362438bbc2276a422646
    expires: 2027-01-31
    reason: Verifică la nivel unitar profilul declarat și identitățile duplicate. Păstrează probele de proces și de publicare HTML și verifică offline cele patru arhive de dovezi Web.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test && node --test atf-tests/tools/audit-web-contrast-archive.test.mjs'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java
      - atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/tools/audit-web-contrast-archive.mjs
      - atf-tests/tools/audit-web-contrast-archive.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Verificarea amprentei raportului detașat

```yaml
testChanges:
  - id: WHIST-STANDALONE-REPORT-SEAL-UNIT-OWNER-EN
    status: ACTIVE
    base: 8fb03b14ab2e0a77463c2ad72f184923b30495eb
    expires: 2027-01-31
    reason: Verifică forma și precedența amprentei la nivel unitar. Păstrează raportul detașat real, fișierul lipsă și refuzul legăturii externe în probele de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-STANDALONE-REPORT-SEAL-UNIT-OWNER-RO
    status: ACTIVE
    base: 264b83991f6d74f1d34863df1084b19fe48232a8
    expires: 2027-01-31
    reason: Verifică forma și precedența amprentei la nivel unitar. Păstrează raportul detașat real, fișierul lipsă și refuzul legăturii externe în probele de componentă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - config/atf-component-reader-seals.json
```

## Selecția fluxurilor pentru release Android

```yaml
testChanges:
  - id: WHIST-ANDROID-RELEASE-SCOPE-OWNER-EN
    status: ACTIVE
    base: f95b6fd32ddfa638247561c2ef466c43053dd061
    expires: 2027-01-31
    reason: Păstrează sursele testelor browser și atributele verificate ale rapoartelor în calificarea de componentă. Menține selecția Android conservatoare pentru celelalte căi partajate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-ANDROID-RELEASE-SCOPE-OWNER-RO
    status: ACTIVE
    base: 4cfebb986b46137ec0357666fd45469ec3a391eb
    expires: 2027-01-31
    reason: Păstrează sursele testelor browser și atributele verificate ale rapoartelor în calificarea de componentă. Menține selecția Android conservatoare pentru celelalte căi partajate.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ComponentEvidenceScopeComponentTest#nodeContractTestsKeepReuseClassificationInsideTheRealBuildBoundary -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/evaluate-release-rag.mjs
      - atf-tests/tools/release-test-scope.mjs
      - atf-tests/tools/release-test-scope.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Controlul surselor JVM pentru calificarea release-ului

```yaml
testChanges:
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-REMOVE-EN-CANDIDATE
    status: ACTIVE
    base: 9644a024aca5ce134e20d85dfe8ecf88a4ba85f4
    expires: 2027-01-31
    reason: Mută integrarea opțională a raportului în pachetul de publicare și îi păstrează activarea explicită.
    allowDelete: true
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportTest.java
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-OWNER-EN-CANDIDATE
    status: ACTIVE
    base: 9644a024aca5ce134e20d85dfe8ecf88a4ba85f4
    expires: 2027-01-31
    reason: Restabilește delimitarea pachetului de învățare și spațierea surselor de test. Verifică cititorii publicării Browser și reutilizarea probelor independente.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/publication/LearningRunReportTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-REMOVE-EN-PUBLISHED
    status: ACTIVE
    base: b7ad52806609372d5af50134328a40768348d778
    expires: 2027-01-31
    reason: Mută integrarea opțională a raportului în pachetul de publicare și îi păstrează activarea explicită.
    allowDelete: true
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportTest.java
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-OWNER-EN-PUBLISHED
    status: ACTIVE
    base: b7ad52806609372d5af50134328a40768348d778
    expires: 2027-01-31
    reason: Restabilește delimitarea pachetului de învățare și spațierea surselor de test. Verifică cititorii publicării Browser și reutilizarea probelor independente.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/publication/LearningRunReportTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-REMOVE-RO
    status: ACTIVE
    base: 6bbb1360d7b0a8d8adf7802f2f624e6bb4b2d9ce
    expires: 2027-01-31
    reason: Mută integrarea opțională a raportului în pachetul de publicare și îi păstrează activarea explicită.
    allowDelete: true
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/LearningRunReportTest.java
  - id: WHIST-RELEASE-SOURCE-GOVERNANCE-OWNER-RO
    status: ACTIVE
    base: 6bbb1360d7b0a8d8adf7802f2f624e6bb4b2d9ce
    expires: 2027-01-31
    reason: Restabilește delimitarea pachetului de învățare și spațierea surselor de test. Verifică cititorii publicării Browser și reutilizarea probelor independente.
    proof: 'mvn -o -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest,GameReportPresentationUnitTest,AtfCollectionOwnershipComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/learning/publication/LearningRunReportTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/tools/atf-component-dependencies.test.mjs
      - atf-tests/tools/atf-component-ownership.test.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Identitatea release-ului Android 0.36.1

```yaml
testChanges:
  - id: WHIST-0361-RELEASE-VERSION-EN
    status: ACTIVE
    base: b7ad52806609372d5af50134328a40768348d778
    expires: 2027-01-31
    reason: Leagă versiunea 0.36.1 și codul Android 93 de candidatul de mentenanță semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0361-RELEASE-VERSION-RO
    status: ACTIVE
    base: 6bbb1360d7b0a8d8adf7802f2f624e6bb4b2d9ce
    expires: 2027-01-31
    reason: Leagă versiunea 0.36.1 și codul Android 93 de candidatul de mentenanță semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
```

## Inventarul rezultatelor native la nivel unitar

```yaml
testChanges:
  - id: WHIST-NATIVE-RESULT-INVENTORY-REMOVE-EN
    status: ACTIVE
    base: a95cb4d9e7dd57a6d2ede597ce4158f65066e250
    expires: 2027-01-31
    reason: Mută inventarul fișierelor Surefire sintetice și aserțiunile de refuz în clasa unitară a rezultatelor native.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
  - id: WHIST-NATIVE-RESULT-INVENTORY-OWNER-EN
    status: ACTIVE
    base: a95cb4d9e7dd57a6d2ede597ce4158f65066e250
    expires: 2027-01-31
    reason: Descoperă cazul mutat la unitar, păstrează publicarea în Extent și sigilează topologia ambelor schimbări de sursă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-NATIVE-RESULT-INVENTORY-REMOVE-RO
    status: ACTIVE
    base: 3fe10c0acf1fd0bd588eea1409f2a822ed155329
    expires: 2027-01-31
    reason: Mută inventarul fișierelor Surefire sintetice și aserțiunile de refuz în clasa unitară a rezultatelor native.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsComponentTest.java
  - id: WHIST-NATIVE-RESULT-INVENTORY-OWNER-RO
    status: ACTIVE
    base: 3fe10c0acf1fd0bd588eea1409f2a822ed155329
    expires: 2027-01-31
    reason: Descoperă cazul mutat la unitar, păstrează publicarea în Extent și sigilează topologia ambelor schimbări de sursă.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Geometria meniului Android compact

```yaml
testChanges:
  - id: WHIST-COMPACT-HOME-GEOMETRY-EN
    status: ACTIVE
    base: a95cb4d9e7dd57a6d2ede597ce4158f65066e250
    expires: 2027-01-31
    reason: Verifică alegerea meniului compact la scara implicită și păstrează alegerea aspectului standard pe ecrane mai înalte sau la text mărit.
    proof: 'gradlew.bat --offline :card-table-core:unitTest --tests ro.cardtable.ui.menu.HomeMenuLayoutTest'
    paths:
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/menu/HomeMenuLayoutTest.java
  - id: WHIST-COMPACT-HOME-GEOMETRY-RO
    status: ACTIVE
    base: 3fe10c0acf1fd0bd588eea1409f2a822ed155329
    expires: 2027-01-31
    reason: Verifică alegerea meniului compact la scara implicită și păstrează alegerea aspectului standard pe ecrane mai înalte sau la text mărit.
    proof: 'gradlew.bat --offline :card-table-core:unitTest --tests ro.cardtable.ui.menu.HomeMenuLayoutTest'
    paths:
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/menu/HomeMenuLayoutTest.java
```

## Metadatele ediției Whist Lab 0.37.0

```yaml
testChanges:
  - id: WHIST-0370-RELEASE-VERSION-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Leagă versiunea 0.37.0 și codul 94 de schimbarea meniului compact și candidatul semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
  - id: WHIST-0370-RELEASE-VERSION-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Leagă versiunea 0.37.0 și codul 94 de schimbarea meniului compact și candidatul semnat.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=ReleaseMetadataComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - whist-lab-app/app/build.gradle
```

## Dovezi PNG Android la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-ANDROID-PNG-UNIT-REMOVE-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Verifică octeții PNG și numele sursei în AndroidScreenshotEvidenceUnitTest. Păstrează captura integrată în HTML la reluarea observației.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidScreenshotEvidenceUnitTest,AtfUnitSuite,AtfReportingComponentSuite,ReportProducerInventoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
  - id: WHIST-REPORT-ANDROID-PNG-UNIT-OWNER-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Leagă testul unitar, proba de componentă păstrată și inventarul producătorilor de sursele responsabile.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidScreenshotEvidenceUnitTest,AtfUnitSuite,AtfReportingComponentSuite,ReportProducerInventoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java
      - atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/report-producers.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-ANDROID-PNG-UNIT-REMOVE-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Verifică octeții PNG și numele sursei în AndroidScreenshotEvidenceUnitTest. Păstrează captura integrată în HTML la reluarea observației.
    allowDelete: true
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidScreenshotEvidenceUnitTest,AtfUnitSuite,AtfReportingComponentSuite,ReportProducerInventoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java
  - id: WHIST-REPORT-ANDROID-PNG-UNIT-OWNER-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Leagă testul unitar, proba de componentă păstrată și inventarul producătorilor de sursele responsabile.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AndroidScreenshotEvidenceUnitTest,AtfUnitSuite,AtfReportingComponentSuite,ReportProducerInventoryComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java
      - atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java
      - atf-tests/src/test/java/atf/tests/suites/components/AtfReportingComponentSuite.java
      - config/atf-component-collections.json
      - config/report-producers.json
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Responsabilitatea testului unitar pentru meniul compact

```yaml
testChanges:
  - id: WHIST-0370-HOME-MENU-UNIT-OWNER-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Declară HomeMenuLayoutTest în inventarul unitar Gradle pentru verificarea proprietarului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GradleAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/gradle-audit-collections.properties
  - id: WHIST-0370-HOME-MENU-UNIT-OWNER-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Declară HomeMenuLayoutTest în inventarul unitar Gradle pentru verificarea proprietarului.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GradleAuditGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - config/gradle-audit-collections.properties
```

## Indexurile sigilate ale rapoartelor Android

```yaml
testChanges:
  - id: WHIST-0370-REPORT-INDEX-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Verify that the sealed Romanian report index is recognized alongside the English index.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: WHIST-0370-REPORT-INDEX-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Verify that the sealed Romanian report index is recognized alongside the English index.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=DocumentationPolicyGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationPolicyGovernanceTest.java
  - id: WHIST-0370-NATIVE-DOCUMENTATION-EN
    status: ACTIVE
    base: a956783f8874b5e174a1fdce5e360130b03ee3b8
    expires: 2027-01-31
    reason: Verify readmission of an unchanged native build after host documentation checks change.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
  - id: WHIST-0370-NATIVE-DOCUMENTATION-RO
    status: ACTIVE
    base: c5ec1c16911d3e74a2819d1648778e8b6bda83b7
    expires: 2027-01-31
    reason: Verify readmission of an unchanged native build after host documentation checks change.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=NativeSourceProvenanceComponentTest#immutableRuntimeEvidenceSurvivesValidatorMaintenanceButRejectsChangedInputs -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/tools/android-e2e-provenance.mjs
      - atf-tests/tools/android-e2e-runtime-scope.test.mjs
```

## Verificările AUTO pentru un singur proprietar la nivel unitar

```yaml
testChanges:
  - id: WHIST-REPORT-AUTO-SINGLE-UNIT-EN
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Verify single-owner AUTO assertion grouping and original failure operands in memory, while the two-owner fallback keeps the same physical rendering witness.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
  - id: WHIST-REPORT-AUTO-SINGLE-UNIT-RO
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Verify single-owner AUTO assertion grouping and original failure operands in memory, while the two-owner fallback keeps the same physical rendering witness.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
```

## Lățimea mesei compacte la trei locuri pe Android

```yaml
testChanges:
  - id: WHIST-WEB16-COMPACT-BOARD-EN
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Prove the observed three-seat Android viewport can mount a real board within the window and preserve seat anchors across bidding and play.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents --tests ro.whistlab.app.table.GameTablePhaseGeometryComponentTest.compactThreeSeatBoardFitsThePhysicalWindowAndKeepsItsPhaseAnchors'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - config/atf-component-dependencies.json
  - id: WHIST-WEB16-COMPACT-BOARD-RO
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Prove the observed three-seat Android viewport can mount a real board within the window and preserve seat anchors across bidding and play.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents --tests ro.whistlab.app.table.GameTablePhaseGeometryComponentTest.compactThreeSeatBoardFitsThePhysicalWindowAndKeepsItsPhaseAnchors'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - config/atf-component-dependencies.json
```

## Referința de opt cărți pentru derularea mâinii

```yaml
testChanges:
  - id: WHIST-HAND-EIGHT-CARD-PITCH-EN
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Verify the eight-card pitch and rank width in portable unit tests. Retain the measured Android fan and localised menu checks at component level.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest --tests ro.cardtable.ui.hand.HandLayoutMetricsTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
  - id: WHIST-HAND-EIGHT-CARD-PITCH-RO
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Verify the eight-card pitch and rank width in portable unit tests. Retain the measured Android fan and localised menu checks at component level.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest --tests ro.cardtable.ui.hand.HandLayoutMetricsTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
  - id: WHIST-HAND-SCROLL-RESPONSIVE-EN
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Verificăm mâna vizibilă, antetul și locurile în același cadru. Audităm indicii celor 13 cărți în perechile de capturi de după derularea orizontală.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=TableViewportAuditComponentTest,TableViewportObservationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/SimultaneousTableChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistDenseLayoutE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ThirteenCardHandScroll.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
  - id: WHIST-HAND-SCROLL-RESPONSIVE-RO
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Verificăm mâna vizibilă, antetul și locurile în același cadru. Audităm indicii celor 13 cărți în perechile de capturi de după derularea orizontală.
    proof: 'mvn -o -B -ntp -pl atf-test-android -am -Dtest=TableViewportAuditComponentTest,TableViewportObservationComponentTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java
      - atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveMenuChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/SimultaneousTableChecks.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistDenseLayoutE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ThirteenCardHandScroll.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
```

## Testele mâinilor dense și accesul prin derulare

```yaml
testChanges:
  - id: WHIST-DENSE-HAND-COVERAGE-EN-LOCAL
    status: ACTIVE
    base: f6400c3cc5dc584eea50c1093e75d2154962c6a4
    expires: 2027-01-31
    reason: Exercise private hand geometry in the Gradle unit task and keep horizontal reachability at the renderer or device owner.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ThirteenCardHandScroll.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/ThirteenCardFanFlow.java
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/run-components.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
  - id: WHIST-DENSE-HAND-UNIT-MOVE-EN-LOCAL
    status: ACTIVE
    base: f6400c3cc5dc584eea50c1093e75d2154962c6a4
    expires: 2027-01-31
    allowDelete: true
    reason: Replace the single audited hand geometry class with its equivalent raw JUnit class in the portable unit source set.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest'
    paths:
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandGeometryTest.java
  - id: WHIST-DENSE-HAND-COVERAGE-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Exercise private hand geometry in the Gradle unit task and keep horizontal reachability at the renderer or device owner.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/ThirteenCardFanFlow.java
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/run-components.mjs
      - config/gradle-audit-collections.properties
  - id: WHIST-DENSE-HAND-UNIT-MOVE-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    allowDelete: true
    reason: Replace the single audited hand geometry class with its equivalent raw JUnit class in the portable unit source set.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest'
    paths:
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandGeometryTest.java
  - id: WHIST-DENSE-HAND-COVERAGE-RO-LOCAL
    status: ACTIVE
    base: da7c0f9e0a115e660d2f77da79c4e6b03071d733
    expires: 2027-01-31
    reason: Exercise private hand geometry in the Gradle unit task and keep horizontal reachability at the renderer or device owner.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ThirteenCardHandScroll.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/ThirteenCardFanFlow.java
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/run-components.mjs
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
  - id: WHIST-DENSE-HAND-UNIT-MOVE-RO-LOCAL
    status: ACTIVE
    base: da7c0f9e0a115e660d2f77da79c4e6b03071d733
    expires: 2027-01-31
    allowDelete: true
    reason: Replace the single audited hand geometry class with its equivalent raw JUnit class in the portable unit source set.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest'
    paths:
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandGeometryTest.java
  - id: WHIST-DENSE-HAND-COVERAGE-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Exercise private hand geometry in the Gradle unit task and keep horizontal reachability at the renderer or device owner.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/FanSetupPhase.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/fan/ThirteenCardFanFlow.java
      - atf-ui-browser/tests/hand-reachability.mjs
      - atf-ui-browser/tests/responsive-game.mjs
      - atf-ui-browser/tests/run-components.mjs
      - config/gradle-audit-collections.properties
  - id: WHIST-DENSE-HAND-UNIT-MOVE-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    allowDelete: true
    reason: Replace the single audited hand geometry class with its equivalent raw JUnit class in the portable unit source set.
    proof: 'gradlew.bat --offline -Pcardui.only=core :card-table-core:unitTest'
    paths:
      - whist-lab-app/card-table-core/src/test/java/ro/cardtable/ui/hand/HandGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandGeometryTest.java
```

## Regiunile măsurate ale mesei și etichetele native ale cărților

```yaml
testChanges:
  - id: WHIST-THIRTEEN-CARD-WITNESS-EN-LOCAL
    status: ACTIVE
    base: 4ca38a63d543b68917bf63f6f0e7fad5e31cd8f9
    expires: 2027-01-31
    reason: Verify measured table geometry in portable units and recognize exact card identities from native captures.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardLabelText.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyContractComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-THIRTEEN-CARD-WITNESS-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Verify measured table geometry in portable units and recognize exact card identities from native captures.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardLabelText.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyContractComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-THIRTEEN-CARD-WITNESS-RO-LOCAL
    status: ACTIVE
    base: 3ef2018091a4046f994a3ed4c9c61c1947559826
    expires: 2027-01-31
    reason: Verify measured table geometry in portable units and recognize exact card identities from native captures.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardLabelText.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyContractComponentTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-THIRTEEN-CARD-WITNESS-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Verify measured table geometry in portable units and recognize exact card identities from native captures.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/CardLabelText.java
      - atf-test-android/src/test/java/atf/android/e2e/driver/hierarchy/HierarchyContractComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
```

## Prima afișare compactă a mâinii și geometria atuului

```yaml
testChanges:
  - id: WHIST-COMPACT-INITIAL-HAND-EN-LOCAL
    status: ACTIVE
    base: 625f052c3fd69f8143745241bf19fdba8a209863
    expires: 2027-01-31
    reason: Confirm initial compact hand visibility without changing bidding ownership, and verify deterministic trump geometry in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TrumpTileTextFitTest.java
  - id: WHIST-COMPACT-INITIAL-HAND-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Confirm initial compact hand visibility without changing bidding ownership, and verify deterministic trump geometry in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TrumpTileTextFitTest.java
  - id: WHIST-COMPACT-INITIAL-HAND-RO-LOCAL
    status: ACTIVE
    base: abc83ad3fbe55d40b763c6e5beb399ba78bb1948
    expires: 2027-01-31
    reason: Confirm initial compact hand visibility without changing bidding ownership, and verify deterministic trump geometry in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TrumpTileTextFitTest.java
  - id: WHIST-COMPACT-INITIAL-HAND-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Confirm initial compact hand visibility without changing bidding ownership, and verify deterministic trump geometry in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/main/java/ro/whistlab/app/screens/GameScreen.java
      - whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TrumpTileTextFitTest.java
```

## Mâna și toate locurile la prima afișare pe compact

```yaml
testChanges:
  - id: WHIST-COMPACT-ALL-SEATS-EN-LOCAL
    status: ACTIVE
    base: 181f581e569fba7acb51d66742054f60ded5ca5f
    expires: 2027-01-31
    reason: Qualify the initial compact viewport with every seat and the private hand, and run isolated Display calculations in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest && mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java
  - id: WHIST-COMPACT-ALL-SEATS-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Qualify the initial compact viewport with every seat and the private hand, and run isolated Display calculations in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest && mvn -o -pl atf-test-android -am test-compile'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java
  - id: WHIST-COMPACT-ALL-SEATS-RO-LOCAL
    status: ACTIVE
    base: ca81caeb34f40f3e56baba6162e290a6e71a8bc0
    expires: 2027-01-31
    reason: Qualify the initial compact viewport with every seat and the private hand, and run isolated Display calculations in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest && mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java
  - id: WHIST-COMPACT-ALL-SEATS-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Qualify the initial compact viewport with every seat and the private hand, and run isolated Display calculations in JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest && mvn -o -pl atf-test-android -am test-compile'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/seat/PlayerSeatMetricsComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java
```

## Mâna la trei locuri pe compact și unitarele cărților jucate

```yaml
testChanges:
  - id: WHIST-COMPACT-SEVENTEEN-EN-LOCAL
    status: ACTIVE
    base: a576f7bc15b652ee7fdffad17d76cddba3169125
    expires: 2027-01-31
    reason: Exercise three-seat compact geometry and verify deterministic played-card metrics in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
  - id: WHIST-COMPACT-SEVENTEEN-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Exercise three-seat compact geometry and verify deterministic played-card metrics in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
  - id: WHIST-COMPACT-SEVENTEEN-RO-LOCAL
    status: ACTIVE
    base: a973fccc218d3aa60c48a25f58489daf2851103e
    expires: 2027-01-31
    reason: Exercise three-seat compact geometry and verify deterministic played-card metrics in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
  - id: WHIST-COMPACT-SEVENTEEN-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Exercise three-seat compact geometry and verify deterministic played-card metrics in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
```

## Mâna la cinci locuri pe compact și verificările Display la unitar

```yaml
testChanges:
  - id: WHIST-COMPACT-FIVE-EN-LOCAL
    status: ACTIVE
    base: bf2fca5426bcc0998738765c03578d80da050a58
    expires: 2027-01-31
    reason: Exercise the compact first view at five seats and verify isolated Display calculations in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
  - id: WHIST-COMPACT-FIVE-RO-LOCAL
    status: ACTIVE
    base: a740c2cfc259af60ffe9e952e17edda638cc4234
    expires: 2027-01-31
    reason: Exercise the compact first view at five seats and verify isolated Display calculations in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/localization/WhistUiTextTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java
```

## Mâna la șase locuri pe compact și verificările Display la unitar

```yaml
testChanges:
  - id: WHIST-COMPACT-SIX-EN-LOCAL
    status: ACTIVE
    base: b4f7caf2df0c77fd1713cefd91a7f5eae8f6007f
    expires: 2027-01-31
    reason: Exercise the compact first view at six seats and verify isolated table geometry in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-COMPACT-SIX-RO-LOCAL
    status: ACTIVE
    base: be1b8b0470e0090966a02237af3d4aa9872a975b
    expires: 2027-01-31
    reason: Exercise the compact first view at six seats and verify isolated table geometry in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTableLayoutComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
```

## Licitația la șase locuri pe Android compact

```yaml
testChanges:
  - id: WHIST-COMPACT-SIX-BIDS-EN-LOCAL
    status: ACTIVE
    base: b4f7caf2df0c77fd1713cefd91a7f5eae8f6007f
    expires: 2027-01-31
    reason: Exercise the native compact bid strip and keep the original grid and confirmation checks.
    proof: 'mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
  - id: WHIST-COMPACT-SIX-BIDS-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Exercise the native compact bid strip and keep the original grid and confirmation checks.
    proof: 'mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
  - id: WHIST-COMPACT-SIX-BIDS-RO-LOCAL
    status: ACTIVE
    base: be1b8b0470e0090966a02237af3d4aa9872a975b
    expires: 2027-01-31
    reason: Exercise the native compact bid strip and keep the original grid and confirmation checks.
    proof: 'mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
  - id: WHIST-COMPACT-SIX-BIDS-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Exercise the native compact bid strip and keep the original grid and confirmation checks.
    proof: 'mvn -o -pl atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerTableScenario.java
```

## Prima levată la șase locuri și verificările Display la unitar

```yaml
testChanges:
  - id: WHIST-SIX-FIRST-TRICK-EN-LOCAL
    status: ACTIVE
    base: 0f2f920901c39f60d4699106bb3a372c0592e5b5
    expires: 2027-01-31
    reason: Verify the compact first-trick flow and keep deterministic played-card slot geometry in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
  - id: WHIST-SIX-FIRST-TRICK-RO-LOCAL
    status: ACTIVE
    base: b6ddb9f23547a8d47a3737df6c449ba6be2c7ee7
    expires: 2027-01-31
    reason: Verify the compact first-trick flow and keep deterministic played-card slot geometry in portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrickCardMetricsComponentTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/PlayedCardMetricsTest.java
```

## A doua levată la șase locuri și verificările Display la unitar

```yaml
testChanges:
  - id: WHIST-SIX-SECOND-TRICK-EN-LOCAL
    status: ACTIVE
    base: c6d5454279c499a3bb0621685aac556f0393012b
    expires: 2027-01-31
    reason: Verify the second compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-SIX-SECOND-TRICK-EN-RANGE
    status: ACTIVE
    base: 8eea49489634c5278ea07ca447424f5b52db2215
    expires: 2027-01-31
    reason: Verify the second compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
  - id: WHIST-SIX-SECOND-TRICK-RO-LOCAL
    status: ACTIVE
    base: f6c15c77c9bbe8b84f293f650738e4eb8c65d6f4
    expires: 2027-01-31
    reason: Verify the second compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-SIX-SECOND-TRICK-RO-RANGE
    status: ACTIVE
    base: 2d65b53c73eba1b75bea66aa32444fed21d4fb9e
    expires: 2027-01-31
    reason: Verify the second compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
```

## A treia levată la șase locuri și verificările Display la unitar

```yaml
testChanges:
  - id: WHIST-SIX-THIRD-TRICK-EN-LOCAL
    status: ACTIVE
    base: 8e1f86a1154927321884aeeb66abd3d2a90a7520
    expires: 2027-01-31
    reason: Verify the third compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
  - id: WHIST-SIX-THIRD-TRICK-RO-LOCAL
    status: ACTIVE
    base: 37ad791eae946f51ee5d8a413014694c0fcddc6c
    expires: 2027-01-31
    reason: Verify the third compact six-seat trick and move isolated Display contracts to portable JUnit.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :card-table-core:unitTest'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableViewportPolicyTest.java
      - whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/table/TableGeometryTest.java
```

## Mâna completă în licitația Oh Hell compactă

```yaml
testChanges:
  - id: OH-HELL-TEN-BIDDING-EN-LOCAL
    status: ACTIVE
    base: bd958c033776f8133c616ebf20396a0b51faf3ae
    expires: 2027-01-31
    reason: Keep the ten-card Oh Hell bidding hand fully visible on compact Android and qualify the observer and normal input flow.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :app:testDebugBiddingComponents'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
  - id: OH-HELL-TEN-BIDDING-RO-LOCAL
    status: ACTIVE
    base: d6dac1cb92e902392bd4979fb01984dda3fde7e7
    expires: 2027-01-31
    reason: Keep the ten-card Oh Hell bidding hand fully visible on compact Android and qualify the observer and normal input flow.
    proof: 'gradlew.bat --offline :app:testDebugDisplayComponents :app:testDebugBiddingComponents'
    paths:
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - config/gradle-audit-collections.properties
      - whist-lab-app/app/src/test/java/ro/whistlab/app/screens/AutoGameHeaderComponentTest.java
```

## Responsabilitățile verificării versiunii Android

```yaml
testChanges:
  - id: WHIST-ANDROID-VERIFICATION-COHESION-EN
    status: ACTIVE
    base: b6c01050ffc93b363d6268bb7e9be12c31b8763f
    expires: 2027-01-31
    allowDelete: true
    reason: Share display-profile actions across Android verification flows and keep reporting unit methods readable.
    proof: 'mvn -o -pl atf-tests,atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveDisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveSanityRun.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/ResponsiveDisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidContext.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WHIST-ANDROID-VERIFICATION-COHESION-RO
    status: ACTIVE
    base: d89fb6468176c99b37b2b69fbb4931f6fabffbfa
    expires: 2027-01-31
    allowDelete: true
    reason: Share display-profile actions across Android verification flows and keep reporting unit methods readable.
    proof: 'mvn -o -pl atf-tests,atf-test-android -am test-compile'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveDisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/display/flow/responsive/ResponsiveSanityRun.java
      - atf-test-android/src/test/java/atf/android/e2e/display/support/ResponsiveDisplayActions.java
      - atf-test-android/src/test/java/atf/android/e2e/records/WhistRecordsE2eTest.java
      - atf-test-android/src/test/java/atf/android/e2e/release/ReleaseBidContext.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Admiterea capturilor în Extent Web

```yaml
testChanges:
  - id: WEB-EXTENT-CAPTURE-UNIT-EN
    status: ACTIVE
    base: 8e1eee4d00f8b87b028c0f228a27808ac40a8bbc
    expires: 2027-01-31
    reason: Verificăm admiterea capturilor la nivel unitar. Probele de componentă păstrează scenariile Extent și refuzul publicării.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: WEB-EXTENT-CAPTURE-UNIT-RO
    status: ACTIVE
    base: 938dd516286a8ac9cf8f47021a6f2d5e49ee47a7
    expires: 2027-01-31
    reason: Verificăm admiterea capturilor la nivel unitar. Probele de componentă păstrează scenariile Extent și refuzul publicării.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShape.java
      - atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java
      - atf-ui-browser/tests/BrowserExtent.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Refuzurile la publicarea rapoartelor

```yaml
testChanges:
  - id: REPORT-PUBLICATION-REFUSAL-UNIT-EN
    status: ACTIVE
    base: 5c9abbcd428ab3e3c9c660063acafd7bf5866070
    expires: 2027-01-31
    reason: Verificăm refuzurile controlate la nivel unitar. Extent păstrează proba cu respingerea și promovarea raportului din zona de pregătire.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationRefusalUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: REPORT-PUBLICATION-REFUSAL-UNIT-RO
    status: ACTIVE
    base: ecf7beff73aef1385023c10a67ce7b7cb6cbfd20
    expires: 2027-01-31
    reason: Verificăm refuzurile controlate la nivel unitar. Extent păstrează proba cu respingerea și promovarea raportului din zona de pregătire.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfUnitSuite,AtfReportingComponentSuite -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java
      - atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationRefusalUnitTest.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```

## Grila fixă de licitație pe Android

```yaml
testChanges:
  - id: UI-02-COMPACT-BID-GRID-EN
    status: ACTIVE
    base: 8190cbcd5fc246dea6d08b5c6b0b60e9121858c5
    expires: 2027-01-31
    reason: Verificăm toate opțiunile din grila compactă fixă și păstrăm derularea orizontală în zona cărților.
    proof: 'gradlew.bat --offline --no-daemon :app:testDebugDisplayComponents --tests ro.whistlab.app.table.GameTablePhaseGeometryComponentTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
  - id: UI-02-COMPACT-BID-GRID-RO
    status: ACTIVE
    base: 3f3605e1fff879b3ed89533027d3041c0a37d113
    expires: 2027-01-31
    reason: Verificăm toate opțiunile din grila compactă fixă și păstrăm derularea orizontală în zona cărților.
    proof: 'gradlew.bat --offline --no-daemon :app:testDebugDisplayComponents --tests ro.whistlab.app.table.GameTablePhaseGeometryComponentTest'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/GameTablePhaseGeometryComponentTest.java
      - whist-lab-app/app/src/test/java/ro/whistlab/app/table/NativePhaseAdapter.java
```

## Raportarea FULL la nivelul prezentării

```yaml
testChanges:
  - id: REPORT-FULL-SINGLE-OWNER-UNIT-EN
    status: ACTIVE
    base: 3920e4b17219b15670deff3458907dc30c946c1c
    expires: 2027-01-31
    reason: Verificăm unitar contabilizarea FULL pentru un proprietar. Păstrăm probele de publicare în Extent și HTML autonom.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,GameReportPublicationContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
  - id: REPORT-FULL-SINGLE-OWNER-UNIT-RO
    status: ACTIVE
    base: 4fcbadc06e3f664fbdee8352b4e3ce1ff3a81f80
    expires: 2027-01-31
    reason: Verificăm unitar contabilizarea FULL pentru un proprietar. Păstrăm probele de publicare în Extent și HTML autonom.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=GameReportPresentationUnitTest,GameReportPublicationContractTest,GameEvidenceBodiesContractTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java
      - atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java
      - config/atf-component-reader-seals.json
```

## Așază observațiile grilei lângă suportul Display

```yaml
testChanges:
  - id: UI02-BID-DISPLAY-COHESION-EN
    status: ACTIVE
    base: 0a22a0067f2cc013942b077adf62c29f2aae2e5a
    expires: 2027-01-31
    allowDelete: true
    reason: Păstrăm observațiile comune despre geometria grilei lângă contractele de suport Display.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/support/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
  - id: UI02-BID-DISPLAY-COHESION-RO
    status: ACTIVE
    base: 7250e3e11b1c1413ab54eb0816c3d3e8fdf626db
    expires: 2027-01-31
    allowDelete: true
    reason: Păstrăm observațiile comune despre geometria grilei lângă contractele de suport Display.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=AtfSourceQualityGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - atf-test-android/src/test/java/atf/android/e2e/display/support/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/FixedBidGridObservation.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/SixPlayerBiddingCheck.java
      - atf-test-android/src/test/java/atf/android/e2e/gameplay/presentation/ThirteenCardBiddingCheck.java
      - config/atf-component-dependencies.json
      - config/atf-component-reader-seals.json
```
