# Calificarea publicării și a predării rezultatelor

## Pe scurt

Califică vârfurile izolate ale bibliotecii, recuperarea publicării și conținutul repetat. [Contractele de raportare și publicare](../testing/reporting/README.md)

## RPT-BOUNDED-REPORT-HEAP — finalizare sigură pentru suite mari

**RPT-03 · P1 · 90/100.** [Profilurile declarate ale consumatorului](../testing/reporting/ATF_Presentation.md#consumer-resource-envelope) delimitează populația deja calificată. Biblioteca mai are nevoie de măsurători izolate și de o probă delimitată de recuperare.

| Responsabil | Criteriu de închidere |
|---|---|
| Biblioteca Reporting | Măsoară separat vârfurile de memorie la randare și navigare și demonstrează reducerea copierilor integrale repetate. |
| Consumator | Califică epuizarea memoriei sau întreruperea în rendererul real dincolo de profilurile declarate. Păstrează JUnit și HTML-ul canonic și califică o încercare nouă înainte de promovare. |

[Contractul publicării verificate](../testing/reporting/ATF_Audit.md#publicarea-verificată-a-componentelor)

## RPT-EXTENT-REPEATED-PAYLOAD — compactare fără pierderea auditului

**P2 · compactarea HTML-ului de componentă fără reducerea dovezilor.** Payload-urile identice pot crește dimensiunea și timpul de navigare al raportului. Profilarea exactă aparține dosarului extern al execuției; criteriul urmărește mecanismul de compactare și păstrarea auditabilității. Capabilitățile reutilizabile urmează [rutarea comună](README.md#responsabilitatea-schimbării).

- [ ] Profilul compact trebuie să păstreze fiecare owner, comparație, verdict și corp integral accesibil offline în același HTML. Nu eliminați valori și nu mutați conținutul în ZIP, JSON ori fișiere externe.
- [ ] Evaluați referințe interne content-addressed pentru corpuri byte-identice repetate. Fiecare invocare trebuie să afișeze conținutul integral corect; conținutul poate fi stocat o singură dată în HTML autonom.
- [ ] Păstrați capturile PNG inline Base64 și navigarea către checkpoint-ul original; optimizarea textului nu trebuie să altereze identitatea capturii sau asocierea ownerului.
- [ ] Expuneți un sumar de dimensiune pe categorie și o opțiune de prezentare configurabilă. Preview-ul se poate scurta, dar corpul integral și criteriul PASS/FAIL rămân verificabile.
- [ ] Calificați HTML-ul singur într-un director gol, cu payload-uri repetate, lungi, diferite și Base64. Confruntați byte-for-byte fiecare valoare vizibilă și verificați hash-ul raportului final.

Măsurarea justifică investigarea reducerii redundanței; nu dovedește că toate corpuri similare au același sens. Referințele se pot unifica numai pentru payload-uri identice, iar verdictul nu poate depinde de modul compact.

## Contractele responsabile

- [Predarea rezultatelor](../testing/reporting/ATF_Handoff.md) deține proveniența republicării, idempotența înregistrării și pointerele distincte pentru încercare și acceptanță.
- [Auditul publicării](../testing/reporting/ATF_Audit.md#calificarea-unui-producător) deține calificarea fiecărui producător, comparațiile originale, ultima valoare, capturile și controalele negative.
- [Contractul Android](../testing/reporting/ATF_Android.md) deține asocierea acțiune–observație–comparație și distincția dintre rezultatul funcțional și publicare.

[Retenție](../learning/ATF_Retention.md)

<details>
<summary><strong>Declarații de test legate de bazele revizuite</strong></summary>

```yaml
testChanges:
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
