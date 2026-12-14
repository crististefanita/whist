# Qualification of publication and delivery of results

## Overview

The consumer holds the game records, selection, oracle and external indexation. Generic API or rendering defects follow [routing to the library manager](README.md).

## RPT-OBSERVATION-CONTRACT - validation by declared capabilities

**P2 · adaptor integration.** The explicit profiles already cover neutral reports without HTTP. The combination of an OBSERVE capture with the action and the reported owner shall follow the joint contract; the local feedback shall retain the qualification of the adapter and the data consumed.

- [ ] After delivery of the common capability, qualify the actual adapter and the report produced with the actual consumed library. Check the owner of the capture, inventory expected/actual and refusal to remove the declared capture.


<a id="bounded-component-inputs"></a>

## Cost of consumer inputs

The [Gradle component guide](../testing/components/ATF_GradleComponents.md#bounded-matrix-inputs) defines matrix input aggregation, independent populations and first-mismatch context. Further optimizations preserve the same oracles and measure case bodies, shared resources and E2E observation images separately.

| Priority | Owner and remaining qualification | Level and criterion of closure |
|---|---|---|
| P2 | Reporting-consumer cost beyond the [bounded selector profile](../testing/reporting/ATF_Presentation.md#bounded-selection-and-composition), especially large rendered failure populations and long mandatory bodies. | Vary rendered comparisons, body size and failure density independently; measure actual allocation and composition phases while retaining every selected failure, mandatory value and omission. One-snapshot selection components and a small real HTML composition do not qualify this broader rendering envelope. |

## RPT-BOUNDED-REPORT-HEAP - Safe completion for large suites

**RPT-03 · P1 · 90/100.** The current consumer receipts cover the combined render and navigation phase. The generic renderer still needs isolated measurements and a bounded recovery test.

| Owner | Closure criterion |
|---|---|
| Reporting library | Measure render and navigation peaks separately and demonstrate the reduction of repeated full-document copies. |
| Consumer | Vary comparisons, body size, failure density and inline captures. On exhaustion or interruption, keep JUnit and canonical HTML intact and qualify a fresh attempt before promotion. |

[Verified publication contract](../testing/reporting/ATF_Audit.md#verified-component-publication)

## RPT-EXTENT-REPEATED-PAYLOAD - Compaction without audit loss

**P2 · component HTML compaction without reducing evidence.** Identical Payload can increase the size and navigation time of the report. Accurate profiling belongs to the external run dossier; the criterion follows the compaction mechanism and the audit maintenance. Reusable capabilities follow [common routing](README.md#change-ownership).

- [ ] The compact profile must keep each owner, comparison, verdict and fully accessible offline body in the same HTML. Do not remove values or move content to ZIP, JSON or external files.
- [ ] Evaluate internal content-addressed references for repeated byte-identical bodies. Each invocation must expose its complete original content; the content may be stored once in the autonomous HTML.
- [ ] Keep the PNG inline Base64 and navigation to the original checkpoint; the text optimisation shall not alter the identity of the capture or the association of the owner.
- [ ] Expose a size summary by category and a configurable presentation option. The preview may shorten, but the whole body and criterion PASS/FAIL remain verifiable.
- [ ] Qualify HTML alone in an empty directory with repeated, long, different payloads and Base64. Confront byte-for-byte each visible value and check the final report hash.

Measurement justifies investigating the reduction of redundancy; it does not prove that all similar bodies make the same sense. References can be unified only for identical payloads, and the verdict cannot depend on compact mode.

## Owning contracts

- [Results handoff](../testing/reporting/ATF_Handoff.md) owns republication provenance, idempotent registration and distinct attempt and acceptance pointers.
- [Publication audit](../testing/reporting/ATF_Audit.md#qualification-of-a-producer) holds the qualification of each producer, the original comparisons, the last value, captures and negative controls.
- [Android contract](../testing/reporting/ATF_Android.md) holds the association of action-observation-comparison and the distinction between the functional result and publication.

[Retention](../learning/ATF_Retention.md)

<details>
<summary><strong>Technical control for the adopted Reporting package</strong></summary>

```yaml
testChanges:
  - id: WHIST-REPORTING-J34-EN
    status: ACTIVE
    base: 61c42f6d3fe8e6e9d8749056d35172ce5112fda4
    expires: 2027-01-13
    reason: >-
      Verify the physical producer package selected by Whist.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,ReleaseSuiteReportingGovernanceTest -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
  - id: WHIST-REPORTING-J34-RO
    status: ACTIVE
    base: 32890c22684ef37ca1cd9440b2931d69dc094a83
    expires: 2027-01-13
    reason: >-
      Verify the published pair and the launcher used to qualify the Romanian edition.
    proof: 'mvn -o -B -ntp -pl atf-tests -am -Dtest=CoreReportingConsumerContractTest#allLibrariesLoadTheDeclaredSingleFlatJar,ReleaseSuiteReportingGovernanceTest,ReleasePresentationGovernanceTest#currentPublisherNotesUseTheCanonicalValidatorAndRetainTheAuditLink -Dsurefire.failIfNoSpecifiedTests=false test'
    paths:
      - pom.xml
      - atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/NodeReleaseContracts.java
```

</details>

<details>
<summary><strong>Technical control for the Git fixture</strong></summary>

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
