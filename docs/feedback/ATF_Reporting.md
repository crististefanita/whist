# Calificarea publicării și a predării rezultatelor

## Pe scurt

Consumatorul deține înregistrările jocului, selecția, oracolul și indexarea externă. Defectele generice de API sau randare urmează [rutarea către responsabilul bibliotecilor](README.md).

## RPT-OBSERVATION-CONTRACT — validare după capabilitățile declarate

**P2 · integrarea adaptorului.** Profilurile explicite acoperă deja rapoarte neutre fără HTTP. Asocierea unei capturi OBSERVE cu acțiunea și ownerul declarați urmează contractul comun; feedback-ul local păstrează calificarea adaptorului și a datelor consumate.

- [ ] După livrarea capabilității comune, calificați adaptorul real și raportul produs cu biblioteca efectiv consumată. Verificați proprietarul capturii, inventarul expected/actual și refuzul la eliminarea capturii declarate.


<a id="bounded-component-inputs"></a>

## Costul intrărilor consumatorului

[Ghidul componentelor Gradle](../testing/components/ATF_GradleComponents.md#bounded-matrix-inputs) definește agregarea intrărilor matricilor, populațiile independente și contextul primei abateri. Optimizările ulterioare păstrează aceleași oracole și măsoară separat corpurile cazurilor, resursele comune și imaginile observațiilor E2E.

| Prioritate | Responsabil și calificare rămasă | Nivel și criteriu de închidere |
|---|---|---|
| P2 | Costul consumatorului raportării în afara [profilului delimitat al selectorului](../testing/reporting/ATF_Presentation.md#selecție-și-compoziție-cu-resurse-delimitate), în special populații mari cu eșecuri randate și corpuri obligatorii lungi. | Variați independent comparațiile randate, mărimea corpurilor și densitatea eșecurilor; măsurați alocarea reală și etapele compoziției, păstrând fiecare eșec selectat, valoare obligatorie și omisiune. Componentele cu o singură copie per înregistrare și o compoziție HTML reală mică nu califică acest domeniu mai larg al randării. |

## RPT-BOUNDED-REPORT-HEAP — finalizare sigură pentru suite mari

**RPT-03 · P1 · 90/100.** Recipisele consumatorului acoperă faza comună de randare și navigare. Biblioteca mai are nevoie de măsurători izolate și de o probă delimitată de recuperare.

| Responsabil | Criteriu de închidere |
|---|---|
| Biblioteca Reporting | Măsoară separat vârfurile de memorie la randare și navigare și demonstrează reducerea copierilor integrale repetate. |
| Consumator | Variază comparațiile, lungimea corpurilor, densitatea eșecurilor și capturile incluse. La epuizarea memoriei sau întrerupere, păstrează JUnit și HTML-ul canonic și califică o încercare nouă înainte de promovare. |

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
<summary><strong>Control tehnic pentru pachetul Reporting adoptat</strong></summary>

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
```

</details>

<details>
<summary><strong>Control tehnic pentru fixture-ul Git</strong></summary>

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
