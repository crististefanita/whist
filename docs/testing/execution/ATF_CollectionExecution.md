# Executarea colecțiilor și reutilizarea compilării

## Pe scurt

Runnerul colecțiilor deține pregătirea izolată a surselor, admiterea dependențelor, reutilizarea compilării și recuperarea invocărilor. Indexul colecțiilor selectează scopul și nivelul testelor; acest ghid definește mecanismele de execuție.

- [Ghid de intrare](ATF_Collections.md)

## Responsabili independenți pentru componentele ATF

[Catalogul suitelor Maven](../../../config/atf-test-suites.json) leagă fiecare selector primar de un grup; [inventarul responsabililor ATF](../../../config/atf-component-collections.json) enumeră clasele sale finale exacte. Un modul este o unitate de compilare, iar un grup deține un receipt de execuție independent și un raport Extent canonic. Toate grupurile Maven selectate împart aceeași pregătire și compilare.

| Grup | Responsabilitate |
|---|---|
| `atf-tests` | Calitatea sursei, limite și proprietatea suitelor |
| `atf-tests-documentation` | Guvernanță editorială, ghiduri actuale și integritatea payload-ului release-ului |
| `atf-tests-provenance` | Atestări de sursă, integritatea artefactelor imuabile și versiuni |
| `atf-tests-android` | Preflight Android simulat și contracte de prezentare |
| `atf-tests-github` | Contracte simulate pentru distribuție, publicare și descărcare |
| `atf-tests-orchestration` | Lansatoare, checkpoint-uri și execuție portabilă |
| `atf-tests-reporting` | Comparații capturate, publicarea rapoartelor și dovezi de învățare |

- `run-component-suites.ps1 -Groups` acceptă acești identificatori de grup independent de modulul Maven comun. Fiecare clasă executabilă are exact un responsabil primar. Suitele focalizate rămân perspective de diagnostic ale părinților primari declarați; nu adaugă acoperire și nu înlocuiesc un receipt primar eșuat.

- `component-evidence-scope.mjs` compară inventarele sursei. Cu același descriptor de responsabilitate, schimbările numai în Markdown selectează responsabilul documentației; ghidurile bilingve ale regulilor selectează și colecția regulilor.
- Schimbările ghidurilor bibliotecilor păstrează dependența de integritatea sursei. Inventarul release-ului schimbat invalidează responsabilul documentației. Codul ATF comun, selectorii schimbați și căile necunoscute invalidează conservator consumatorii necesari.

<a id="reporting-qualification"></a>

### Calificarea raportării

| Contract exercitat | Nivel | Dovadă de calificare |
| --- | --- | --- |
| Valori din memorie, text tipizat, entități, ordinea fragmentelor, reguli de selecție și configurație capturată | Unitar | Păstrează fiecare caz JUnit pozitiv și negativ. |
| Integrare cu sistemul de fișiere, randare efectivă, procese, publicare sau Android | Componentă | Păstrează observațiile care permit auditarea contractului exercitat. |

- [Poarta de raportare](../../../atf-tests/src/test/java/atf/tests/reporting/GameEvidenceBodiesContractTest.java) execută 98 de cazuri unitare și înregistrează identitățile JUnit într-o singură invocare de componentă. [Proba AUTO cu un singur proprietar](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) verifică ordinea grupurilor de aserțiuni și ambii operanzi originali ai comparației eșuate.
- [Testele unitare pentru rapoarte detașate](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportReferencesUnitTest.java) verifică amprenta înainte de citirea unui fișier și resping valorile originale alterate. [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/reporting/autonomy/StandaloneReportContractComponentTest.java) admite raportul detașat real, refuză raportul cu o legătură externă și verifică fișierul detașat lipsă.
- [Cazurile unitare pentru inventarul rezultatelor native](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/NativeModuleResultsUnitTest.java) verifică XML-uri Surefire sintetice, includerea diagnosticului și refuzul DOCTYPE. [Publicarea raportului combinat de acceptanță](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/CombinedAcceptanceReport.java) folosește în continuare rezultatele reale ale modulelor.
- [Comparația locală Reporting](../../../artifacts/qualification/reporting-auto-single-owner-unit-shift.json) a trecut 27/27 pe referința publicată 0.37.0 și 26/26 după mutarea aserțiunilor AUTO cu un singur proprietar la unitar. Proba cu doi proprietari verifică randarea reală și PNG-ul exact. Suita unitară a trecut 191/191.
- Structura și resursele comune respectă [contractul de prezentare](../reporting/ATF_Presentation.md).
- Măsurarea compactă include șablonul, locatorul, indexul și corpurile raportului împachetat separat. Fiecare raport păstrează timpii și probele propriei execuții.
- Compară HTML-ul canonic și recipisele execuției conform [contractului de retenție](../../platform/ATF_ReleaseRetention.md). Păstrează capturile Android lângă scenarii și verifică exact mutațiile rapoartelor sintetice.

| Rezultat Extent | Înainte (B) | După (B) | Diferență (B) |
|---|---:|---:|---:|
| HTML | 3.134.909 | 3.119.640 | -15.269 |
| Stocare compactă | 2.537.614 | 2.536.102 | -1.512 |

<details>
<summary><strong>Comparații Extent focalizate și calificări anterioare</strong></summary>

- Componenta de reluare păstrează PNG-ul exact sub titlul punctului de control. [Calificarea conversiei](../../../artifacts/qualification/README.md#reporting-png-conversion)
- [Comparația anterioară a inventarului nativ](../../../artifacts/qualification/reporting-native-results-unit-shift.json) a trecut 29/29 pentru referința publicată 0.36.1 și 28/28 după mutarea unui caz. Suita unitară principală a trecut 190/190. Ambele originale Extent s-au restaurat offline octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) | Diferență (B) |
|---|---:|---:|---:|
| HTML | 3.165.741 | 3.149.986 | -15.755 |
| Șablon compact | 21.117 | 21.410 | +293 |
| Stocare compactă | 2.540.061 | 2.539.061 | -1.000 |

- [Comparația sigiliului raportului detașat](../../../artifacts/qualification/reporting-standalone-seal-unit-shift.json) a trecut 29/29 în ambele rulări. Reluarea controlată a înlocuit captura raportului detașat și captura porții unitare. Ambele rapoarte HTML au fost restaurate offline octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) | Diferență (B) |
|---|---:|---:|---:|
| HTML | 3 163 101 | 3 165 276 | +2 175 |
| Șablon compact | 21 606 | 21 206 | -400 |
| Stocare compactă | 2 539 583 | 2 539 613 | +30 |

- [Testele unitare de selecție](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) fixează profilul de lucru și resping aceeași invocare când apare în fișiere la căi diferite. [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java) rulează toate cele șase profiluri în JVM-uri separate, compară rezultatele cu oracolul și verifică publicarea și refuzul pe HTML real.
- [Comparația pentru profilul selecției](../../../artifacts/qualification/reporting-selection-profile-unit-shift.json) a trecut 29/29 în ambele rulări. Reluarea controlată a înlocuit cele două capturi de selecție și captura porții unitare. Ambele rapoarte HTML au fost restaurate offline octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 173 621 | 3 163 273 |
| Șablon compact | 22 617 | 21 291 |
| Stocare compactă | 2 542 447 | 2 539 274 |

- Testele unitare verifică [bugetul capturilor și atribuirea lor la pas](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserFlowBudgetUnitTest.java), precum și [coerența verdictului](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java). [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) publică două scenarii în același raport. Fiecare își păstrează PNG-urile originale, ordinea acțiunilor și aserțiunile. La publicare, proba cu o captură externă verifică absența unui raport HTML parțial.
- [Comparația atribuirii dovezilor pe scenarii Web](../../../artifacts/qualification/reporting-browser-evidence-owner-shift.json) a trecut 30/30 înainte și 29/29 după. Cazul de memorie a fost reluat pe aceleași intrări, iar dovada timeoutului a fost păstrată. Reluarea controlată a păstrat capturile comune și a folosit captura raportului cu ambele scenarii. Ambele rapoarte HTML au fost restaurate offline octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 195 780 | 3 173 751 |
| Șablon compact | 22 193 | 21 779 |
| Stocare compactă | 2 545 140 | 2 541 604 |

- [Testele unitare ale codecului Android](../../../atf-test-android/src/test/java/atf/android/evidence/timing/AndroidPhaseTimingCodecTest.java) resping câmpurile lipsă din înregistrările de timp declarate și nepotrivirile de flux, fază sau poziție. [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/contracts/AndroidPhaseTraceReplayContractTest.java) redă intervalele originale în Extent și în HTML de rezervă. Cazul Extent respinge și durata atribuită altei faze.
- [Comparația reluării fazelor Android](../../../artifacts/qualification/reporting-android-phase-replay-witness.json) a trecut 31/31 înainte și 30/30 după. Reluarea controlată a retras invocarea separată pentru refuz și a folosit captura Extent actualizată. Ambele rapoarte HTML au fost restaurate offline octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 209 117 | 3 195 975 |
| Șablon compact | 22 647 | 22 001 |
| Stocare compactă | 2 547 077 | 2 544 950 |

- [Testele unitare de prezentare](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) verifică bugetul contextului opțional între proprietari în AUTO, SUMMARY și FULL. [Matricea de publicare](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) verifică în fiecare mod ambele randări HTML, toate comparațiile și octeții PNG originali.
- [Comparația publicării rapoartelor de joc](../../../artifacts/qualification/reporting-game-publication-matrix-shift.json) a trecut 34/34 înainte și 31/31 după. Reluarea controlată a scos trei combinații de randare și a folosit cele patru capturi de publicare actualizate și dovada noii porți unitare. Verificarea offline a restaurat ambele rapoarte HTML octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 257 325 | 3 209 305 |
| Șablon compact | 22 866 | 22 312 |
| Stocare compactă | 2 551 536 | 2 546 740 |

- [Testele unitare de admitere a capturilor](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java) păstrează titlul și octeții PNG originali și refuză capturile lipsă, externe sau invalide. [Componenta de publicare Web](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) verifică ordinea capturilor în Extent și confirmă că o captură externă nu lasă un raport HTML parțial.
- [Comparația verificării preliminare a capturilor Web](../../../artifacts/qualification/reporting-browser-capture-preflight-shift.json) a trecut 35/35 înainte și 34/34 după. Reluarea controlată a păstrat capturile nemodificate și a folosit o singură verificare preliminară în locul celor două invocări de refuz. Verificarea offline a restaurat ambele rapoarte HTML octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 272 876 | 3 257 422 |
| Șablon compact | 22 964 | 22 760 |
| Stocare compactă | 2 553 246 | 2 551 372 |

- [Testele unitare ale auditului HTML](../../../atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java) acceptă un raport valid și resping șase mutații distincte ale comparațiilor, proprietarului, contextului, verdictului și duratei. [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) respinge un punct de control mutat între invocări într-un raport FULL randat.
- [Comparația pentru auditul HTML al rapoartelor de învățare](../../../artifacts/qualification/reporting-learning-html-audit-unit-shift.json) a trecut 36/36 înainte și 35/35 după. Reluarea controlată a eliminat cazul de componentă cu șase mutații și a folosit capturile actualizate ale probei FULL și porții unitare. Verificarea offline a restaurat ambele rapoarte HTML octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 287 749 | 3 273 091 |
| Șablon compact | 23 368 | 22 245 |
| Stocare compactă | 2 553 999 | 2 552 539 |

- [Testul unitar al politicii](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) verifică păstrarea checkpointului complet la eșec în AUTO, SUMMARY și FULL. [Componenta Reporting](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) verifică fragmentele punctului de control, valorile complete ale ultimei neconcordanțe și refuzul dacă lipsește un fragment.
- [Comparația pentru checkpointul de învățare](../../../artifacts/qualification/reporting-learning-checkpoint-unit-shift.json) a trecut 38/38 înainte și 36/36 după. Reluarea controlată a păstrat capturile nemodificate, a folosit o probă AUTO în locul celor trei invocări și a actualizat dovada porții unitare. Verificarea offline a restaurat ambele rapoarte HTML octet cu octet.

| Rezultat Extent | Înainte (B) | După (B) |
|---|---:|---:|
| HTML | 3 319 357 | 3 287 887 |
| Șablon compact | 23 282 | 22 914 |
| Stocare compactă | 2 556 774 | 2 553 536 |

- [Cazurile unitare de conversie PNG](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) verifică numele, codarea Base64 exactă și refuzul datelor care nu sunt PNG. [Componentele de raportare](../reporting/README.md) verifică randarea punctului de control Android și observațiile cu imagini.
- [Comparația pentru conversia PNG](../../../artifacts/qualification/reporting-screenshot-evidence-unit-shift.json) a trecut 39/39 înainte și 38/38 după. Reluarea controlată a păstrat capturile comune, a scos invocarea duplicată și a folosit captura actualizată pentru observații. Extent a măsurat 3 334 189 → 3 320 759 octeți, cu 2 560 157 → 2 557 941 octeți în stocarea compactă. Verificarea offline a restaurat ambele rapoarte HTML octet cu octet.

- [Testele unitare de prezentare](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) verifică bugetul comun FULL pentru mai mulți proprietari. Matricea de componentă păstrează ambele renderere, toate modurile de detaliu și octeții originali ai PNG-urilor.
- [Comparația matricei FULL](../../../artifacts/qualification/reporting-full-presentation-matrix-shift.json) a trecut 40/40 înainte și 39/39 după. Redarea acelorași capturi fără modificări, cu dovada actualizată a porții unitare, a măsurat 3 350 763 → 3 334 182 octeți în Extent și 2 560 015 → 2 558 521 octeți în stocarea compactă. Ambele dosare au restaurat HTML-ul original octet cu octet.

- Cele cinci [cazuri unitare de continuitate a mesei Web](../components/ATF_TableContinuity.md#phase-observation) compară urme controlate. Componenta adaptorului Web păstrează observațiile de dinainte și după depunere.
- [comparația de continuitate Web](../../../artifacts/qualification/reporting-web-continuity-unit-owner.json) a trecut 41/41 pe referință și 40/40 după mutare. Redarea acelorași capturi cu și fără invocarea duplicată a măsurat în Extent 3 379 451 → 3 350 759 octeți, iar stocarea compactă 2 567 578 → 2 560 473 octeți. Fiecare dosar a restaurat HTML-ul original octet cu octet.

- [Bugetul fluxului Web](../../../artifacts/qualification/reporting-browser-budget-unit-shift.json) are șapte cazuri unitare. La componentă, publicatorul verifică raportul cu patru capturi PNG și refuză un buget incomplet înainte să scrie HTML.
- [Comparația pentru forma dovezilor Web](../../../artifacts/qualification/reporting-browser-evidence-shape-unit-shift.json) a păstrat patru cazuri unitare. În acea rulare, componenta a refuzat și PNG-urile externe sau invalide și inventarul incorect, înainte de scrierea HTML. Referința istorică a trecut 47/47.
- [Dovezile pașilor Web](../../../artifacts/qualification/reporting-browser-step-unit-shift.json) mută opt verificări de intrare la unit. La componentă, publicatorul verifică ordinea stărilor, PNG-urile originale și refuzul înainte de scrierea HTML. Comparația întregii suite de raportare a rulat 43, apoi 42 de cazuri. Extent a măsurat 3 425 749 → 3 408 555 octeți, iar dosarul compact al raportului 2 583 996 → 2 582 645 octeți. Ambele dosare restaurează originalele octet cu octet.
- [Redarea fazelor Android](../../../artifacts/qualification/reporting-phase-replay-unit-shift.json) verifică în codec câmpurile de timp lipsă și identificatorii de flux, fază ori poziție care nu corespund. Extent și HTML-ul de rezervă redau intervalele originale. Extent verifică și refuzul atribuirii lor altei faze. În comparația integrală 42→41, raportul Extent a măsurat 3 392 909 → 3 380 118 octeți.
- [Calificarea valorilor comparate](../../../artifacts/qualification/reporting-comparison-values-unit-shift.json) a trecut 49/49 pe referință și 48/48 după mutare. Testele unitare verifică tipurile și decodarea fără pierderi. Componenta păstrează dovada HTML pentru JSON inline, JSON tipizat limitat și textul lung complet.

| Comparație focalizată | Reducere Extent | Reducere raport compact |
| --- | ---: | ---: |
| [Admiterea revizuirii offline](../../../artifacts/qualification/reporting-detached-review-unit-shift.json) | 20.037 B | 516 B |
| [Refuzurile de continuitate a mesei Web](../../../artifacts/qualification/reporting-table-continuity-unit-shift.json) | 24.693 B | 22.851 B |
| Selecția dovezilor | 62.180 B | 64.743 B |
| Prezentarea și reutilizarea valorilor | 35.811 B | 34.681 B |
| Admiterea recipiselor și profilurile de memorie | 21.341 B | 22.411 B |
| [Politica YAML și totalurile native](../../../artifacts/qualification/reporting-input-unit-shift.json) | 13.725 B | 14.366 B |
| [Regulile YAML și datele capturate pentru selecție](../../../artifacts/qualification/reporting-selection-unit-shift.json) | 30.811 B | 32.785 B |
| [Codecul de timp Android și redarea intervalelor](../../../artifacts/qualification/reporting-timing-unit-shift.json) | 53.315 B | 55.892 B |
| [Gruparea câmpurilor obligatorii din raport](../../../artifacts/qualification/reporting-field-groups-unit-shift.json) | 13.564 B | 14.200 B |
| [Referințele rapoartelor autonome](../../../artifacts/qualification/reporting-standalone-references-unit-shift.json) | 33.070 B | 35.418 B |
| [Citirea rapoartelor XML Surefire](../../../artifacts/qualification/reporting-native-xml-unit-shift.json) | 12.637 B | 13.276 B |
| [Admiterea rapoartelor de învățare](../../../artifacts/qualification/reporting-learning-admission-unit-shift.json) | 15.072 B | 15.715 B |
| [Selecția FULL a dovezilor](../../../artifacts/qualification/reporting-full-selection-unit-shift.json) | 24.266 B | 24.197 B |
| [Numărul invocărilor din manifest](../../../artifacts/qualification/reporting-manifest-denominator-unit-shift.json) | 15.762 B | 17.163 B |
| [Limita corpului obligatoriu al dovezii](../../../artifacts/qualification/reporting-body-budget-unit-shift.json) | 14.734 B | 15.376 B |
| [Bugetul opțional comun](../../../artifacts/qualification/reporting-optional-budget-unit-shift.json) | 13.000 B | 13.641 B |
| [Admiterea raportului autonom](../../../artifacts/qualification/reporting-standalone-admission-unit-shift.json) | 15.807 B | 16.666 B |
| [Valori obligatorii și depășirea FULL](../../../artifacts/qualification/reporting-full-overflow-unit-shift.json) | 13.069 B | 12.950 B |
| [Valori comparate inline și limitate](../../../artifacts/qualification/reporting-comparison-values-unit-shift.json) | 14.648 B | 15.290 B |
| [Amprenta capturii](../../../artifacts/qualification/reporting-capture-integrity-unit-shift.json) | 13.156 B | 12.822 B |
| [Instantaneul politicii YAML](../../../artifacts/qualification/reporting-policy-unit-shift.json) | 14.629 B | 14.343 B |

În fiecare comparație, raportul HTML canonic s-a restaurat octet cu octet. [Valorile raportului](../../../artifacts/qualification/reporting-unit-shift.json) · [Admiterea recipiselor și profilurile de memorie](../../../artifacts/qualification/reporting-admission-unit-shift.json)

[Calificarea probei de memorie](../../../artifacts/qualification/reporting-heap-qualification.json) a trecut 64/64. După mutarea verificărilor de timp la codec, [suita primară și următoarea mutare la unitare](../../../artifacts/qualification/reporting-field-groups-unit-shift.json) au trecut 60/60, respectiv 59/59.

[Calificarea XML-ului nativ](../../../artifacts/qualification/reporting-native-xml-unit-shift.json) a trecut 58/58 pe referință și 57/57 după mutare. Testele unitare verifică parsarea XML și refuzul declarației de tip de document. Componenta citește fișiere Surefire reale și verifică totalurile și diagnosticele.

[Calificarea admiterii rapoartelor de învățare](../../../artifacts/qualification/reporting-learning-admission-unit-shift.json) a trecut 57/57 pe referință și 56/56 după mutare. Testele unitare verifică reunirea rezultatelor capturate și refuză selecțiile goale sau compuse doar din cazuri sărite. Componenta HTML păstrează dovezile SKIP și ERROR, valorile tipizate și timpii.

[Calificarea selecției FULL](../../../artifacts/qualification/reporting-full-selection-unit-shift.json) a trecut 56/56 pe referință și 55/55 după mutare. Un test unitar verifică păstrarea listei ordonate de recipise peste pragurile adaptive. Componenta HTML verifică valorile originale și respinge modificarea domeniului selecției.

[Calificarea manifestului de captură](../../../artifacts/qualification/reporting-manifest-denominator-unit-shift.json) a trecut 55/55 pe referință și 54/54 după mutare. Testele unitare verifică numărul invocărilor în manifestele curente și vechi. Componenta citește recipise reale, verifică raportul complet și respinge o recipisă lipsă sau modificată.

[Calificarea bugetului pentru corpul dovezii](../../../artifacts/qualification/reporting-body-budget-unit-shift.json) a trecut 54/54 pe referință și 53/53 după mutare. Testul unitar verifică limita exactă a bugetului. Componenta verifică HTML-ul din recipise reale și refuză publicarea dacă dovezile obligatorii depășesc limita.

[Calificarea integrității capturii](../../../artifacts/qualification/reporting-capture-integrity-unit-shift.json) a trecut 53/53 pe referință și 52/52 după mutare. Testul unitar verifică dacă sursa publicată corespunde amprentei admise. Componenta compune opt recipise reale și respinge o recipisă modificată la încărcare și la publicare.

[Calificarea bugetului opțional comun](../../../artifacts/qualification/reporting-optional-budget-unit-shift.json) a trecut 52/52 pe referință și 51/51 după mutare. Testele unitare verifică rezervarea bugetului, refuzurile și contabilizarea contextului capturat. Componenta Extent păstrează inventarul publicat, omiterea notei care depășește bugetul, ordinea câmpurilor obligatorii și ultima valoare integrală.

[Calificarea admiterii raportului autonom](../../../artifacts/qualification/reporting-standalone-admission-unit-shift.json) a trecut 51/51 pe referință și 50/50 după mutare. Testele unitare verifică amprenta originală și resping octeții modificați sau referințele externe. Componenta admite în continuare fișierul detașat real și verifică refuzurile la citire.

[Calificarea depășirii bugetului FULL](../../../artifacts/qualification/reporting-full-overflow-unit-shift.json) a trecut 50/50 pe referință și 49/49 după mutare. Testele unitare verifică limita exactă a valorii obligatorii după umplerea bugetului opțional. Componenta păstrează HTML-ul incomplet și comparația eșuată originală.

</details>

#### Admiterea capturilor Web

[Comparația admiterii capturilor](../../../artifacts/qualification/reporting-browser-capture-admission-shift.json) consemnează 26/26 probe de componentă în referința publicată și 25/25 după mutarea regulilor de captură în teste unitare. Ambele rapoarte HTML Extent au fost restaurate offline octet cu octet.

| Colecția de raportare | Înainte (B) | După (B) |
|---|---:|---:|
| HTML Extent | 3 119 665 | 3 104 842 |
| Stocare compactă pentru această colecție | 2 535 237 | 2 535 648 |

#### Refuzurile la publicarea rapoartelor

[Comparația refuzurilor la publicare](../../../artifacts/qualification/reporting-publication-refusal-unit-shift.json) consemnează 25/25 probe de componentă înainte și 24/24 după mutarea a cinci refuzuri deterministe în teste unitare. Componenta verifică refuzul, păstrarea raportului acceptat și promovarea unei versiuni verificate.

| Colecția de raportare | Înainte (B) | După (B) |
|---|---:|---:|
| HTML Extent | 3 104 842 | 3 096 363 |
| Stocare compactă pentru această colecție | 2 535 648 | 2 535 429 |

Ambele rapoarte HTML Extent au fost restaurate offline octet cu octet.

#### Prezentarea FULL cu un singur proprietar

[Comparația de raportare](../../../artifacts/qualification/reporting-full-single-owner-unit-shift.json) consemnează 24/24 de probe de componentă înainte și 23/23 după mutare. Poarta unitară a trecut 98 de cazuri. Suita păstrează FULL cu doi proprietari în Extent și AUTO și SUMMARY în HTML autonom.

| Colecția de raportare | Înainte (B) | După (B) |
|---|---:|---:|
| HTML Extent | 3 070 063 | 3 054 819 |
| Stocare compactă | 2 528 399 | 2 527 074 |

Ambele rapoarte au fost restaurate offline octet cu octet.

### Selecția după dependențe executabile

Graful candidatului selectează responsabilii care rulează și identifică dovezile originale care pot fi reutilizate.

- [Politica dependențelor](../../../config/atf-component-dependencies.json) fixează furnizorii, muchiile executabile, domeniile observatorilor și rolurile cititorilor.
- [Constructorul grafului](../../../atf-tests/tools/atf-component-dependencies.mjs) urmărește tipurile și importurile Java, importurile Node și intrările proceselor, precum și modulele și funcțiile PowerShell. Ciclurile păstrează toți consumatorii accesibili.
- Domeniile declarate acoperă controalele din întregul depozit. Importurile generate identifică intrările producătorului, iar citirile executabile disting sursele live de fixture-urile injectate.

```mermaid
flowchart LR
    INPUT[Sursa schimbată] -->|interoghează| GRAPH[Graful candidatului fixat]
    GRAPH -->|clasă finală accesibilă sau domeniu observat| RUN[Execută responsabilii afectați]
    GRAPH -->|nicio dependență afectată| ADMIT[Verifică dovezile originale]
    ADMIT -->|admite octeții verificați| REUSE[Reutilizează raportul și receipt-ul neschimbate]
    GRAPH -->|intrare necunoscută sau nerevizuită| FULL[Execută toți responsabilii ATF]
```

<details>
<summary><strong>Legendă — decizii după dependențe</strong></summary>

- O clasă finală accesibilă sau un observator selectează responsabilul. Domeniul la nivel de clasă și modul poate include mai mulți consumatori decât folosește o execuție.
- Planificarea și admiterea folosesc același graf fixat al candidatului. Comanda de admitere îl identifică prin `--source-root`.
- Rădăcinile lipsă, furnizorii nedeclarați, sursele nerevizuite și dovezile istorice urmează traseul conservator.

</details>

- [Inventarul sigiliilor](../../../config/atf-component-reader-seals.json) fixează corpurile revizuite separat de topologia executabilă. Selecția urmărește corpurile schimbate și consumatorii lor.
- Sigiliile corpurilor normalizează sfârșiturile de linie. Manifestele sursei și dovezile originale păstrează hash-urile octeților exacți.

| Schimbare sau limită de admitere | Selecție |
|---|---|
| Corp revizuit și sigiliu corespunzător, cu aceeași topologie admisă | Numai consumatorii corpurilor de cititor schimbate; observatorii metadatelor nu lărgesc selecția. |
| Mai mulți cititori revizuiți | Reuniunea consumatorilor fiecărui cititor schimbat. |
| Politica topologiei, rădăcini, muchii, populație de furnizori sau rol de cititor schimbat | Calificare ATF completă. |
| Sigiliu lipsă, învechit sau străin; consumator necunoscut; inventar schimbat fără explicație | Calificare ATF completă. |
| Origine istorică fără inventarul separat al sigiliilor | Admitere conservatoare; rapoartele vechi nu se reetichetează. |

Actualizarea topologiei stabilește o nouă bază de admitere. Dovezile dintr-o altă politică impun în continuare o selecție conservatoare. Reutilizarea selectivă se reia pentru modificările revizuite ale corpurilor cititorilor când ambele copii ale sursei folosesc aceeași politică de topologie admisă.

Testele de dependențe reutilizează manifestul de sursă verificat când acesta este legat de copia de execuție. Rulările independente capturează inventarul direct.

Comanda de propunere, numai pentru citire, capturează un inventar proaspăt al sursei și scrie două fișiere noi în afara checkout-ului.

```powershell
.\scripts\Get-AtfSourceInputs.ps1 -SourceRoot (Get-Location).Path -AsJson > '<scratch-root>/source-inputs.json'
node .\atf-tests\tools\atf-dependency-cli.mjs '<scratch-root>/source-inputs.json' '<scratch-root>/reader-policy-proposal.json'
```

- Revizuiește domeniile cititorilor și furnizorii generați înainte de adoptarea propunerii de topologie și a fișierului vecin `atf-component-reader-seals.json`. Schimbările cititorilor sau ale selecției cer controale pozitive și negative revizuite.
- Propunerea creează fișiere candidat pentru revizie. Calificarea admite separat intrările revizuite și dovezile originale.
- Planul de reutilizare înregistrează hash-urile topologiei și ale sigiliilor, cititorii schimbați și lanțul de dependențe sau domeniul observatorului pentru fiecare selecție. Admiterea cere recipisele originale, identitățile JUnit și hash-urile Extent.
- [Proba Maven concurentă](../../../artifacts/qualification/deka-reader-fixture-repair/README.md#concurrent-reader-selection) leagă controalele de selecție de cele două rulări complete ale clasei de proprietate.

- `prepare-component-reuse.mjs` verifică sursa originală, snapshot-ul release-ului, rularea rădăcină, identitățile JUnit și hash-urile rapoartelor înaintea copierii octeților neschimbați. Evaluatorul cere fiecare responsabil ATF nou atunci când sursa candidatului conține noul descriptor, indiferent de versiunea de release declarată. Sursele istorice fără descriptor păstrează contractul monolitic; rapoartele lor nu pot fi reetichetate drept dovezi ale partițiilor.

```mermaid
flowchart LR
    DIFF[Diff sursă și release] -->|clasifică schimbările| OWNER[Harta responsabililor calificată]
    OWNER -->|Markdown sau dosar| DOC[Colecția documentației]
    OWNER -->|cod comun sau necunoscut| CONSUMERS[Colecțiile consumatorilor necesari]
    OWNER -->|intrări neschimbate| VERIFY[Verifică receipt-uri și hash-uri originale]
    VERIFY -->|octeți verificați| REUSE[Reutilizează octeții Extent originali]
    DOC -->|execuție nouă| AUDIT[Un Extent canonic per responsabil]
    CONSUMERS -->|execuție nouă| AUDIT
    REUSE -->|dovezi originale| AUDIT
```

<details>
<summary><strong>Legendă: compilarea, execuția și reutilizarea rămân separate</strong></summary>

- O singură compilare Maven poate servi mai multe colecții primare.
- Un receipt reutilizat își păstrează identificatorii invocărilor și proveniența originale; nu este o execuție nouă.
- După partiționare, prefixul containerului de suită se schimbă, iar identificatorii finali Jupiter și rezultatele rămân comparabile.
- Măsurați separat pregătirea și execuția colecțiilor și declarați identitățile lipsă sau nou adăugate la verificarea parității.

</details>

Fixture-urile de guvernanță determină release-ul activ prin `artifacts/index.json` și folosesc același validator al publicării ca livrarea. O versiune istorică eliminată sau o configurație nouă a responsabililor nu trebuie să schimbe implicit precondiția dovedită de un control negativ.


### Scripturi cu intrări exacte

Catalogul de dependențe enumeră cele două scripturi Zero Match în schema de proveniență. Celelalte instrumente AI rămân în colecțiile lor. O cale declarată care lipsește blochează reutilizarea.

### Resigilarea profilului catalogului

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PROFILE["Profil resigilat"] -->|verifică| SEAL["Hash și inventar"]
    SEAL -->|admite| DOC["Documentație"]
    DOC -->|compară| BASE["Checkpoint publicat"]
    BASE -->|selectează| RUN["Afectat sau FAIL"]
```

<details>
<summary><strong>Legendă: selecția la resigilare</strong></summary>

- Un profil admis leagă hash-ul, schema și sigiliul sursei curente. Schimbarea lui trimite doar colecția atf-tests-documentation spre selecție.
- Invocările PASS neafectate păstrează identitatea JUnit și captura originală. Un profil invalid sau o politică schimbată cere selecție conservatoare.
- Rădăcinile Maven aprobate permit aceeași cheie de compilare când profilul rămâne în afara lor. Inventarul execuției păstrează profilul integral.

</details>

## Reutilizarea compilării Maven

Compilarea și execuția au identități separate. [Inventarul compilatorului](../../../atf-tests/tools/component-compiler-inputs.mjs) omite Markdown-ul editorial, revizia bilingvă și sursele Java admise numai pentru teste din afara rădăcinilor Maven. Inventarul execuției rămâne complet.

| Limită | Admitere și rezultat |
|---|---|
| Cheia compilării | Inventarul sursei needitoriale, binarele JDK, instalarea Maven, setările utilizatorului și opțiunile de mediu acceptate trebuie să corespundă. Parametrii externi necunoscuți dezactivează reutilizarea. |
| Perimetru Maven | [Admiterea rețetei](../../../scripts/AtfCompilerIdentity.ps1) leagă octeții politicii și POM-urilor, inclusiv rădăcinile literale, adăugirile build-helper și resursele profilurilor. Numai Java dintr-o rădăcină suplimentară declarată de test, în afara tuturor rădăcinilor Maven de compilare/resurse, poate ieși din cheia compilării. |
| Graniță conservatoare | Furnizorii comuni, resursele, POM-urile, binarele, lansatoarele și fișierele necunoscute rămân incluse. Pluginurile, extensiile, reactoarele imbricate sau rădăcinile nerezolvate nesuportate păstrează cheia needitorială completă; rețetele nelegate de inventar sau indirecte sunt respinse. |
| Ieșirea compilată | [Admiterea ieșirii](../../../scripts/AtfComponentMaven.ps1) verifică clasele, resursele, octeții dependențelor JAR/POM, inventarul înghețat al intrărilor și destinațiile classpath-ului. Datele lipsă sau alterate selectează pregătirea nouă. |
| Pointerul spațiului | [Contractul comun](../../../scripts/AtfComponentWorkspace.ps1) leagă schema 2 de manifestele originale ale sursei/release-ului și contextul catalogului. Pointerele vechi schema 1 rămân explicite și nu pot primi context modern ori califica rezultate de teste reutilizate. |
| Altă rulare | [Împrumutul](../../../scripts/AtfComponentMavenReuse.ps1) determină spațiul original al compilatorului în rădăcina temporară externă configurată și păstrează rezervarea exclusivă pe toată execuția. Nu se copiază depozitul sau arborele claselor. |
| Generarea probelor | `-CompilerReuseFrom <compiler-run>` poate împrumuta compilarea admisă la generarea unui control sau a lotului. Generarea nouă execută fiecare control selectat. Un `-TestChangeControl` focalizat poate relua propriul checkpoint admis prin `-ResumeFrom`, pe revizia și compilarea identice; invocările nerezolvate rulează din nou, iar comparațiile originale trecute rămân sigilate. Execuția eșuată ori incompletă nu promovează o probă. `-ReuseFrom` rămâne interzis la generarea probelor. |
| Snapshot-ul execuției | Snapshot-urile actuale ale sursei și release-ului rămân obligatorii. Reutilizarea compilării nu creditează un test; selecția responsabililor și validarea rapoartelor originale rămân independente. |
| Durata de viață | Referințele funcționează numai cât supraviețuiește spațiul verificat al compilatorului. Spațiile ocupate, lipsă, indirecte ori străine și recipisele nesigilate declanșează compilarea nouă; rapoartele păstrate se pot reutiliza independent. |

- Modificările de documentație și de teste exclusive Gradle admise pot păstra compilatorul Maven, iar responsabilul afectat rulează pe snapshot-ul actual. Sigiliile octeților și rezervările spațiului rămân obligatorii; după curățare, pregătirea reîncepe din sursă.

Runnerul înregistrează identitatea compilatorului, admiterea cache-ului și sigilarea ieșirii ca etape de timp distincte. Împrumutul refuzat înregistrează motivul înaintea pregătirii noi; compilarea împrumutată păstrează recipisa originală și referința legată prin hash. Contextul curent al sursei/catalogului și execuția nouă a controalelor rămân independente de contextul original al compilării.

<a id="invocation-recovery"></a>

### Reluarea în interiorul unei selecții Maven

[Lansatorul componentelor](../../../scripts/run-component-suites.ps1) admite același snapshot de sursă/release prin `-ResumeFrom` înaintea citirii checkpoint-urilor invocărilor. Responsabilii complet trecuți își păstrează rapoartele originale. Într-un responsabil Maven eșuat, [contractul reluării](../../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java) admite exact ID-urile JUnit, observațiile neutre și sigiliile originale ale octeților înaintea păstrării invocărilor trecute.

```mermaid
flowchart LR
    CHECKPOINT[Checkpoint JUnit original] -->|leagă| ADMIT[Admiterea sursei și dovezilor]
    ADMIT -->|păstrează| PASS[Comparații originale trecute]
    ADMIT -->|selectează ID-urile cunoscute| RETRY[ID-uri eșuate sau incomplete]
    ADMIT -->|descoperire în curs| DISCOVER[Containere de metodă de redescoperit]
    DISCOVER -->|înregistrează cazurile| JUNIT[Rezultate JUnit proaspete]
    RETRY -->|execută| JUNIT
    PASS -->|furnizează| REPORT[Extent reconciliat]
    JUNIT -->|furnizează| REPORT
```

<details>
<summary><strong>Legendă: execuția și republicarea rămân distincte</strong></summary>

- Invocările finalizate păstrează intrările neutre, comparațiile evaluate, temporizarea originală a fazelor și diagnosticele în fișiere de captură imuabile.
- Un checkpoint JUnit independent sigilează acei octeți după evenimentele de înregistrare și rezultat.
- Cu un checkpoint complet se execută numai ID-urile nerezolvate. Descoperirea verifică testele statice, inclusiv cele imbricate, și containerele identităților parametrizate.
- Cu un checkpoint incomplet, descoperirea curentă admite capturile PASS statice după ID. Păstrează și un container de metodă finalizat cu succes dacă are cel puțin un caz înregistrat și fiecare caz are o captură PASS admisă.
- Celelalte containere își redescoperă cazurile. Aici intră și checkpointurile fără marcaj de finalizare. Recipisa finală cere finalizarea containerelor selectate, apariția tuturor ID-urilor restante și apartenența noilor ID-uri la acele containere.
- Capturile lipsă, sursa schimbată, identitățile străine și erorile de container blochează admiterea.
- [Publicatorul](../../../atf-tests/src/test/java/atf/tests/execution/recovery/RecoveryPublication.java) republică valorile originale admise prin Reporting, alături de rezultatele proaspete ale reluării.
- O reluare eșuată rămâne FAIL; raportul original nu este editat niciodată.
- Extent-ul canonic rămâne autonom, cu valori complete și hash-urile provenienței.
- Indexul însoțitor descrie rezultatul acceptat și listează digesturile rapoartelor HTML inițial și de reluare din zona temporară. Un prefix reconstruit după întreruperea procesului este etichetat ca republicare.
- Reutilizarea unei colecții recuperate cu verdict PASS verifică dovezile sigilate de recuperare.
- Compilarea, responsabilul complet și invocările au reguli separate de reutilizare; generarea nouă a probelor testChanges execută fiecare control declarat; recuperarea focalizată a unei probe urmează același contract de capturi neutre, cu identități suplimentare pentru Git, selectori și compilator.

</details>

[Componentele controlate](../../../atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecoveryComponentTest.java) folosesc JVM-uri copil, contoare independente ale corpurilor, întrerupere reală de proces și fișiere corupte. Califică reluarea fără interacțiune Android sau poze.

Rulările istorice fără checkpoint-uri de invocare păstrează reluarea selecției întregi. Gradle păstrează protocolul checkpoint-urilor pe task; acest contract se aplică invocărilor Maven/Jupiter.

### I/O pentru snapshot și compilator

[Suportul pentru fișiere](../../../scripts/AtfFileDigest.ps1) citește octeții SHA-256 din nou și folosește enumerarea nativă a directoarelor; data și mărimea fișierelor nu autorizează reutilizarea.

| Graniță | Contract |
|---|---|
| Admiterea copierii | Validați manifestul complet, granița semnării publice și căile directe înainte de directoare sau copiere; respingeți destinațiile duplicate. |
| Lot limitat | Cel mult patru lucrători reverifică sursa/destinația la utilizare și calculează independent hash-ul octeților scriși. Windows folosește fluxuri cu buffer, păstrând data modificării și atributele; celelalte platforme păstrează copierea nativă. |
| Validare nouă | Reinventariați sursele/release-urile din staging și live după copiere și după compilare; adăugările, ștergerile, schimbările cu metadate identice și căile indirecte rămân refuzuri. |
| Selecție și copiere release | [`AtfComponentSelection.ps1`](../../../scripts/AtfComponentSelection.ps1) validează grupurile cerute și calculează hash-urile cataloagelor de suite, Gradle și ownership înainte de crearea dosarului de rulare sau a staging-ului. Selecțiile implicite/toate și grupul legacy `atf-tests` rămân conservatoare. Un grup cu `releaseSnapshot: true` primește întregul arbore release; celelalte grupuri explicite omit copierea payload-ului, păstrând inventarul complet `release-inputs.json` și contextul sursă/catalog. |
| Payload release omis | Staging-ul sursei nu trebuie să conțină directorul `artifacts/`. Runnerul calculează hash-ul inventarului live complet înainte și după rulare și execută preflight-ul artefactelor asupra lui. Neconcordanța hash-ului selector/catalog, deriva release-ului sau reluarea unui grup proprietar al release-ului dintr-un staging fără payload sunt refuzate. Recipisele vechi de workspace fără indicatorul payload-ului păstrează interpretarea de copiere completă. |
| Sigiliul compilării | Sortați ordinal aceleași înregistrări de clase, resurse și dependențe și calculați hash-ul conținutului exact; un cache de metadate nu înlocuiește citirea. |
| Observabilitate | Înregistrați separat admiterea selectorilor, `snapshot.inventory`, `snapshot.copy`, `snapshot.verify`, `snapshot.artifact-preflight` și `components.post-compile-snapshot`. Etapele copil ale snapshotului se suprapun cu durata părintelui și nu se adună de două ori. |
| Măsurare | Comparați manifeste și sigilii identice, declarați prima trecere față de citirile repetate și limitele cache-ului OS, păstrând timpii originali. Un câștig I/O local este distinct de accelerarea întregului release. |

Inventarierea și sigilarea nu inițializează compilatorul copierii. Inițializarea lotului aparține etapei măsurate de copiere; un eșec de copiere sau preflight păstrează cauza originală și blochează calificarea.

[Componenta de selecție](../../../atf-tests/tools/component-selection.test.mjs) respinge grupurile necunoscute, duplicate sau schimbate înainte de staging. [Componenta snapshotului](../../../atf-tests/tools/snapshot-io.test.mjs) verifică omiterea unui arbore release fără legătură, păstrând inventarul complet de hash-uri și refuzul la derivă. Doar colecția de documentație declară proprietatea payload-ului release; controalele RAG generice nu moștenesc copierea voluminoasă.

```mermaid
flowchart LR
    SOURCE[Snapshot actual al sursei] -->|admite perimetrul Maven| FILTER[Păstrează dependențele compilării]
    FILTER -->|elimină numai intrări admise| KEY[Cheia compilatorului și uneltelor]
    KEY -->|verifică octeții și rezervă| CACHE[Spațiul compilat original]
    KEY -->|lipsă ori incompatibil| BUILD[Pregătire Maven nouă]
    CACHE -->|oferă clase verificate| RUN[Responsabilul de test selectat]
    BUILD -->|sigilează ieșirea| RUN
    SOURCE -->|oferă date actuale de execuție| RUN
    RUN -->|capturează aserțiuni noi| REPORT[Extent legat de sursa actuală]
```

<details>
<summary><strong>Legendă: reutilizarea compilatorului păstrează dovezile independente de execuție</strong></summary>

- ReuseFrom poate reutiliza compilarea între snapshot-uri de execuție diferite.
- ResumeFrom cere în continuare același snapshot complet și spațiul său păstrat.
- Parametrii de mediu neacceptați nu împrumută ieșiri din cache; generarea întreruptă a classpath-ului se poate relua local din compilarea admisă.
- Timpul de pregătire și execuția testelor se raportează separat.

</details>

### Recuperarea după curățarea fișierelor temporare

| Intrare păstrată | Limita recuperării |
|---|---|
| Raportul original și receipt-ul execuției | Dovezile testelor se reutilizează numai pentru intrări neschimbate ale responsabilului și octeți originali verificați. Lipsa spațiului compilatorului nu invalidează aceste rapoarte. |
| Spațiul verificat al compilatorului | Un classpath complet admis poate fi împrumutat sub rezervare. Lipsa classpath-ului păstrează compilarea numai pentru spațiul care o deține; consumatorul nu poate împrumuta pregătire parțială. |
| Cache-ul dependențelor | Accelerează pregătirea nouă, dar nu poate furniza verdictul unui test sau califica ieșirea compilată. Păstrați-l separat de snapshot-urile temporare. |
| Niciun spațiu temporar | Porniți o rulare nouă din checkout și intrările explicite ale release-ului. Căile lipsă selectează pregătirea nouă; un pointer vechi către spațiu nu autorizează reutilizarea. |

CLI-ul și adaptorul de componentă folosesc aceeași [politică a rădăcinilor temporare](../../../atf-tests/tools/qualification-temp-root.mjs). O rădăcină explicită de lucru verifică în continuare fiecare director temporar configurat al sistemului și limita fizică a checkout-ului. Setările locale, identitatea de semnare și datele de învățare sunt intrări durabile, nu ieșiri ale compilării.



<a id="select-invocations-after-a-reviewed-source-repair"></a>

## Selectarea invocărilor după o corecție verificată

- Transmiteți `-RepairFrom <încercare> -RepairSourceRoot <surse-inițiale-fixate>` lansatorului. Păstrați checkpointul suitei originale, capturile și raportul Extent.
- Admiterea pe colecții are prioritate. Cu `-ResumeFrom`, checkpointul existent al snapshotului curent are prioritate.

```mermaid
flowchart LR
    OLD["Capturi și inventare originale"] -->|leagă| DIFF["Verifică diff-ul admis"]
    DIFF -->|PASS static verificat| KEEP["Păstrează comparația"]
    DIFF -->|eșuat, dinamic sau neverificat| RUN["Execută ID-ul JUnit"]
    DIFF -->|diff străin sau sigiliu lipsă| SUITE["Execută toată suita selectată"]
    KEEP -->|publică| EXTENT["Extent canonic"]
    RUN -->|adaugă| EXTENT
    SUITE -->|produce| EXTENT
```

<details>
<summary><strong>Legendă — selecție pe test</strong></summary>

- Checkpointul și capturile confirmă observația originală.
- Descoperirea JUnit curentă verifică identitățile selectate.

</details>

| Decizie | Dovadă |
| --- | --- |
| `REUSE_PASS` | Același catalog, același inventar de release și același profil de raportare. ID static exact, fixture sigilat și comparație originală trecută. |
| `RUN_*` | Caz eșuat, întrerupt sau nedescoperit, identitate dinamică ori dependență în afara profilului verificat. |
| `RUN_ALL` | Originale lipsă, cod executabil schimbat, diff necunoscut, populație schimbată ori dependențe neverificate ale fixture-urilor. |

Profilul inițial acoperă registrul, metadatele reviziei și numai adăugarea sau eliminarea de linii goale în cele două fișiere lansator verificate. Scanările surselor live și cazurile dinamice se execută. RAG verifică `recovery/source-repair.json` față de surse, checkpointul original și ID-urile reconciliate.

<a id="reuse-published-documentation-observations"></a>

## Reutilizarea observațiilor publicate de documentație

Dovezile publicate ale componentelor includ checkpointul, capturile, recipisa și raportul Extent. Restaurează arborii original și moștenit într-un director extern nou înainte de revizuirea invocărilor.

```mermaid
flowchart LR
    ORIGINAL["Dovezi publicate de invocare"] -->|verifică și restaurează| REVIEW["Sursă și catalog revizuite"]
    REVIEW -->|intrări identice| CARRY["Păstrează PASS original"]
    REVIEW -->|afectat sau eșuat| RUN["Execută ID-urile selectate"]
    CARRY -->|aduce comparațiile originale| EXTENT["Extent canonic"]
    RUN -->|aduce rezultatele noi| EXTENT
    EXTENT -->|predă deciziile| RAG["Verifică deciziile în RAG"]
```

<details>
<summary><strong>Legendă — observații publicate</strong></summary>

- Profilul leagă cele două cataloage, checkpointul și raportul original, precum și inventarul sursei candidatului. Hashurile profilului și sigiliului bilingv se păstrează în inventar.
- Profilul indică fixture-urile și metodele revizuite. Un observator afectat, un FAIL sau o metodă fără revizie intră în execuție.
- Transmite colecția restaurată prin `-RepairFrom` și sursa calificată prin `-RepairSourceRoot`. Pentru catalogul revizuit, o dovadă de documentație invalidă oprește reluarea înainte de JUnit.
- Recipisa leagă verdictul original și eventuala reluare de raportul acceptat. RAG recalculează decizia pentru fiecare ID JUnit.

</details>

Pentru o ediție compactă, [restaurează dosarul publicat](../../../atf-tests/tools/README.md#published-report-store) în `$CanonicalDossier`, apoi restaurează dovezile de invocare în `$RepairOrigins`.

```powershell
node atf-tests/tools/invocation-body-store.mjs restore --candidate $CanonicalDossier --output $RepairOrigins
```

[Comanda de restaurare](../../../atf-tests/tools/invocation-body-store.mjs) verifică hash-urile și domeniul, apoi pune arborii sigilați la dispoziție în `originals/` și `inherited/`. Pentru o ediție veche, verifică hash-urile arhivelor în manifestul publicat înainte de extragerea acelorași arbori.

<a id="review-the-unresolved-methods-before-junit"></a>

### Revizuirea metodelor rămase înainte de JUnit

| Comparația intrărilor | Decizia |
| --- | --- |
| PASS anterior, declarație și intrări identice | Păstrează comparația și captura originale. |
| O intrare revizuită a fost adăugată, eliminată sau modificată | Execută metoda afectată. |
| FAIL anterior sau dependență neclară | Execută ID-ul JUnit original. |

[Profilul revizuit](../../../config/atf-catalog-repair-profile.json) enumeră intrările fiecărei metode. Comparația acoperă inventarele sursei și ale release-ului.

Un selector de director detectează adăugările și eliminările. Dosarul consemnează căile afectate lângă fiecare decizie, înainte de pornirea JUnit.

- Rulează [planificatorul invocărilor publicate](../../../atf-tests/tools/plan-published-repair.mjs) cu inventarele sursei și catalogului, cei doi arbori restaurați și un director extern de ieșire.
- Revizuiește deciziile pe invocare înainte de a adopta profilul propus.

- O colecție preluată își păstrează amprentele originale.
- Profilul indică arborele publicat care deține checkpointul.
- Trecerea Governance Kit cere recipisa ambelor ediții și hash-urile JAR/POM.
- Alte schimbări de biblioteci blochează această reluare.

<a id="select-invocations-after-a-catalog-navigation-repair"></a>

## Selectarea invocărilor după o corecție de navigare în catalog

Folosiți încercarea originală și sursele fixate prin aceleași opțiuni `-RepairFrom` și `-RepairSourceRoot`. Lansatorul compară inventarele de release atunci când hash-urile surselor coincid. Domeniul verificat admite adăugarea legăturii lipsă către strategie în indexul rapoartelor active și actualizarea intrării sale din inventar.

~~~mermaid
flowchart LR
    OLD["Checkpoint și catalog originale"] -->|leagă| DIFF["Verifică două fișiere schimbate"]
    DIFF -->|admite PASS din fixture| KEEP["Comparații păstrate"]
    DIFF -->|selectează FAIL și cititorii| RUN["Rezultate JUnit proaspete"]
    DIFF -->|refuză schimbări necunoscute| FULL["Suita completă de documentație"]
    KEEP -->|publică| EXTENT["Extent canonic"]
    RUN -->|publică| EXTENT
    FULL -->|publică| EXTENT
~~~

<details>
<summary><strong>Legendă — corecție de catalog</strong></summary>

- Indexul de release, sursele, identitatea APK-ului și restul dosarului trebuie să coincidă.
- Parametrii verificați ai fixture-urilor își păstrează ID-urile JUnit. Cititorii catalogului și cazurile nerezolvate se execută.
- Dosarul leagă hash-urile ambelor inventare, diff-ul fișierelor și fiecare decizie JUnit.

</details>

| Decizie | Limita verificării |
| --- | --- |
| `REUSE_PASS` | Intrări verificate și identice, plus captura PASS a ID-ului JUnit. |
| `RUN_AFFECTED` | Testul citește octeții modificați sau navigarea catalogului. |
| `RUN_UNREVIEWED` | Dependența rămâne neclarificată, de exemplu verificarea Git live. |
| `RUN_FAIL` | Rezultatul original a eșuat și ID-ul său se execută. |

[Profilul](../../../config/atf-catalog-repair-profile.json) înregistrează domeniul verificat al surselor și regulile invocărilor. Recipisa păstrează octeții exacți ai profilului. RAG recalculează deciziile JUnit din profilul legat de surse și rezultatele originale.

O captură lipsă, un diff străin sau un profil neverificat selectează suita completă. [Fluxul de calificare](ATF_QualificationExecution.md#rag-verdict-recovery) consumă recipisa reconciliată.



<a id="corpus-invocation-review"></a>

### Revizia invocărilor corpusului

| Diferență de intrări | Selecție |
|---|---|
| Cititor independent din recuperare sau ghidul bibliotecii | Păstrează rezultatele PASS eligibile ale corpusului și capturile originale. |
| Profil de lucru | Selectează metoda profilului. |
| Probă comună, lansator, declarație Java sau pachet Reporting | Selectează metodele care citesc aceste intrări. |
| FAIL anterior sau original lipsă | Execută invocarea afectată după regulile de recuperare. |

Rulează revizia separată când sigiliul `originals` al ediției de referință include `atf-tests-orchestration`. Planificatorul invocărilor publicate revizuiește și arborele moștenit.

```powershell
node atf-tests/tools/corpus-invocation-scope.mjs --published $BaselineVersion `
  (Join-Path $RepairOrigins 'originals') $CandidateSourceInputs $CandidateCatalogInputs
```

Integrează `review.rules` în `publishedGroups.atf-tests-orchestration.rules` când ambele revizii leagă același candidat și același original. Păstrează `decisions` în dosarul de calificare. [Comanda de revizie](../../../atf-tests/tools/corpus-invocation-scope.mjs) verifică sigiliul invocărilor publicate, checkpointul, raportul HTML, proveniența și ID-urile exacte ale metodelor JUnit.

<a id="reviewed-draft-correction"></a>

## Reluarea după o corecție verificată în test

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PRIOR["Checkpoint + Extent"] -->|leagă| SEAL["Inventare și proveniență"]
    SEAL -->|verifică| DIFF["Corpul metodei"]
    DIFF -->|preia| PASS["PASS cu intrări identice"]
    DIFF -->|execută| RUN["Afectat sau FAIL"]
```

<details>
<summary><strong>Legendă · Corecție și reluare</strong></summary>

- Domeniul verificat este corpul unui singur test JUnit de documentație, fără parametri. Catalogul, bibliotecile și restul declarației rămân identice.
- Revizia numește metoda, cititorii afectați, hash-urile inventarelor, checkpointul și raportul original. Capturile PASS trebuie să treacă admiterea. Sigiliile cititorilor folosesc LF pentru fișiere LF și CRLF.
- Recipisa din directorul colecției are prioritate pentru originalele publicate. Un hash greșit sau un diff în afara domeniului oprește reluarea declarată.

</details>

## Readmiterea după editări concurente ale documentației

Verificarea finală a snapshot-ului poate respinge un agregat chiar dacă au trecut colecțiile sale izolate. Readmiterea păstrează acel `FAIL` original; admite separat fiecare responsabil promovat, pe baza intrărilor livrate. Nu rescrie agregatul, identitățile invocărilor, receipt-urile execuțiilor sau octeții Extent.

| Limită | Dovezi obligatorii și decizie |
|---|---|
| Captură | La derivă, runnerul scrie `source-snapshot-check.json` și patru inventare observate: sursă și release din staging/checkout. Agregatul respins leagă verificarea prin SHA-256; verificarea leagă fiecare observație și ambele inventare așteptate. Rulările stabile nu creează aceste fișiere suplimentare. |
| Execuție originală | Sursa din staging și ambele observații ale release-ului trebuie să coincidă exact cu inventarele originale. Diferențele observate trebuie să fie Markdown editorial recunoscut și să coincidă cu diagnosticele originale. Markdown-ul folosit ca resursă, codul, căile necunoscute, erorile de inventariere și dovezile incomplete ori alterate resping readmiterea. |
| Selecția responsabililor | Clasificatorul existent de dependențe compară sursa livrată cu execuția originală. Responsabilii modificați rulează din nou; cei neafectați pot reutiliza numai rapoarte promovate, verificate prin hash și identități JUnit corespunzătoare. Un responsabil eșuat nu poate împrumuta rezultatul altuia. Ghidurile regulilor de joc și ale bibliotecilor păstrează consumatorii suplimentari. |
| Transport | Planul de reutilizare păstrează agregatul respins original și toate observațiile legate sub identitatea originală de proveniență. Payload-urile release-ului declară aceste fișiere; evaluatorul RAG verifică același contract și expune `readmission` separat de verdictul original. Observațiile istorice lipsă nu se reconstruiesc din mesaje de log. |

Selecția responsabililor folosește întotdeauna diff-ul complet al reviziei livrate, inclusiv editările ulterioare verificării originale a sursei.

```mermaid
flowchart LR
    REJECT[Agregat respins] -->|verifică inventarele capturate| CHECK[Derivă editorială numai în checkout]
    CHECK -->|compară intrările livrate| OWNER[Selecția existentă a responsabililor]
    OWNER -->|responsabil modificat ori eșuat| RUN[Execuție nouă de componentă]
    OWNER -->|responsabil promovat neschimbat| KEEP[Extent și receipt originale]
    RUN -->|leagă snapshot-ul actual| FINAL[Verificarea finală a sursei]
    KEEP -->|păstrează identitatea originală| FINAL
```

<details>
<summary><strong>Legendă: readmiterea păstrează execuția respinsă</strong></summary>

- Captura observațiilor demonstrează ce s-a schimbat la limita originală.
- Selecția responsabililor determină apoi ce mai trebuie verificat pe sursa livrată.
- O rulare nouă trebuie să treacă propria verificare finală a snapshot-ului; readmiterea nu poate ascunde încă o editare concurentă sau califica o colecție eșuată.

</details>

Folosiți `run-component-suites.ps1 -ReuseFrom <rejected-run> -RunRoot <new-external-run>` cu selecțiile `-Groups` necesare, baza Git explicită pentru revizie și căile locale configurate ale uneltelor/cache-ului. `-ResumeFrom` rămâne limitat la snapshot-uri complete identice; editarea documentației cere un snapshot nou. Reutilizarea compilatorului rămâne o decizie independentă, verificată la nivel de octeți.

Testul Maven de proprietate rulează întreaga selecție de documentație, inclusiv cazurile de reutilizare independentă a recipiselor și de refuz. În ediția românească, această invocare folosește un termen Java separat de cinci minute. Calificarea consemnează durata și limita de execuție pentru fiecare ediție. [Calificarea reutilizării documentației prin Maven](../../../artifacts/qualification/deka-reader-fixture-repair/evidence/maven-documentation-reuse.json)

<a id="launcher-fixtures"></a>

## Costul și diagnosticele fixture-urilor de lansare

[Profilul resurselor](../../../config/launcher-fixture-profile.json) declară memoria suitei, execuția serială a proceselor copil, limitele fluxurilor și opțiunile JVM ale suitei. Valoarea implicită `timeoutMs: 90000` stabilește o limită de 90 de secunde pentru comenzile din acest profil. Controlul de timeout stabilește explicit un termen pentru comanda testată.

- [Runnerul colecțiilor](../../../scripts/run-component-suites.ps1) cere SDK-ul API 36 configurat înaintea Maven numai pentru grupul de fixture-uri `atf-tests-android`. Celelalte grupuri Maven nu moștenesc această cerință; selecțiile Gradle ale aplicației își păstrează propriul prag SDK, iar runnerul restaurează valorile mediului la închiderea scopului.

- Un fixture cu mai multe încercări pregătește o singură dată compilarea imuabilă, apoi rulează fiecare încercare într-un proces copil separat. Timpii pregătirii și încercărilor rămân separați. Chitanțele eșecurilor rămân în afara rădăcinii temporare a fixture-ului.
- [Suportul de proces](../../../atf-tests/tools/fixture-process.mjs) scrie un receipt de diagnostic cu nume unic înaintea curățării fixture-ului. Receipt-ul păstrează identitatea cauzei originale, finalurile limitate ale fluxurilor stdout/stderr și durata măsurată.

- Un proces copil eșuat emite acele observații limitate și către părinte, astfel încât auditul să nu depindă de o cale temporară. Configurați `WHIST_FIXTURE_DIAGNOSTICS`, `WHIST_EVIDENCE_ROOT` sau `WHIST_QUALIFICATION_TEMP_ROOT` în afara checkout-ului; ieșirile nu pot ajunge în directoarele surselor.

- La [rularea directă a fixture-ului](../../../atf-tests/tools/fixture-process.mjs), alege o cale absolută în afara checkout-ului și creează directorul înainte de a seta `WHIST_FIXTURE_DIAGNOSTICS`. Launcherul colecțiilor își pregătește propriul director de diagnostic.

  ```powershell
  New-Item -ItemType Directory -Force -Path $diagnosticsRoot | Out-Null
  $env:WHIST_FIXTURE_DIAGNOSTICS = $diagnosticsRoot
  ```

- [Martorul de timeout real](../../../atf-tests/tools/fixture-process.test.mjs) confirmă că procesul copil a scris ambele prefixe înainte de întrerupere și citește fluxurile salvate după eliminarea fixture-ului.

- Lansatorul Java copiază ieșirea combinată limitată în aserțiunea de timeout înaintea curățării fixture-ului; un log lipsă adaugă eroarea capturii fără să înlocuiască identitatea timeout-ului.

| Nivel | Responsabilitate |
|---|---|
| Unitar | Matrici pure pentru intrările compilatorului, limitele fluxurilor și cauze de timeout/ieșire simulate. Nu au raport Extent. |
| Componentă | Ciclul real al procesului, păstrarea ieșirii întrerupte și admiterea reală a compilatorului/probelor, inclusiv fiecare contract original de refuz. Comparațiile rămân în Extent fără poze. |
| Măsurare | Înregistrați separat pregătirea proaspătă, reutilizarea compilatorului și reluarea selecției. Măsurarea pornirii unui proces nu este un benchmark al compilării Maven fără cache. |

- Componentele pentru ordinea lansării execută clasele CLI canonice deja compilate printr-un port al compilatorului controlat explicit. Ele păstrează punctele reale de intrare, cererile validatorului, codurile de ieșire și diagnosticele; vecinii pentru probele sursei, regulile editoriale și integritatea artefactelor sunt calificați separat.

- Gazda copiată include configurația fixată a modulelor sale. Această limită a fixture-ului nu modifică preflight-ul de producție și nu califică compilarea de sine stătătoare.

Matricea intrărilor compilatorului are un singur responsabil unitar. Admiterea reală a compilatorului are un singur responsabil de componentă; eliminarea unei lansări duplicate nu pune în cache un verdict și nu elimină cazurile sale negative. Comparați numărul real al proceselor copil și duratele etapelor în profilul declarat; păstrați rezultatele în auditul extern, nu ca afirmații istorice despre durate în acest ghid.


<a id="compiler-cost-partitions"></a>

## Separarea costurilor compilării

Pregătirea Maven nouă produce măsurători diagnostice lângă sigiliul existent al octeților. Aceste observații nu autorizează reutilizarea: sursa curentă, uneltele, recipisele originale, hash-urile complete ale rezultatelor și admiterea classpath-ului rămân obligatorii. Sigiliul măsurat are aceeași identitate ca cel obișnuit.

| Observație | Semnificație și limită |
|---|---|
| `compiler-output-cost.json` | Intervale monotone distincte pentru enumerare/metadate, hash-uri proaspete, sortare/formarea identității și coordonarea rămasă. Suma lor este egală cu totalul măsurat. |
| Populația fișierelor | Numărul exact de fișiere hash-uite, directoarele vizitate și lungimile observate înainte de hash. Lungimile observate nu măsoară citirile fizice sau alocările. |
| `compiler-receipt-initial-cost.json` | Intervale separate de serializare și publicare atomică pentru recipisa Maven inițială. |
| `compiler-receipt-classpath-cost.json` | Aceeași separare pentru recipisa unui classpath rezolvat acum. Un classpath reutilizat nu are o nouă observație de scriere. |
| Fixture de admitere rece/caldă | `component-maven-reuse.test.mjs` înregistrează sigilarea completă a rezultatelor și admiterea separată a recipisei calde pe același fixture de patru fișiere. Fingerprint-urile egale și refuzurile pentru alterări/clase lipsă califică identitatea; fixture-ul nu invocă Maven și nu pretinde reducerea timpului de compilare. |
| Admitere | Fiecare măsurătoare declară `qualified: false`. O operație măsurată eșuată își golește observația; fișierul de cost nu înlocuiește recipisa sursei sau compilării. |

Doar sigilarea rezultatelor noi activează ceasurile detaliate de parcurgere. Reutilizarea verifică în continuare octeții actuali, fără măsurători pe fișier. Profilul nu restrânge intrările compilării, nu omite rezultate, nu schimbă selecția rapoartelor și nu pretinde accelerare.

```mermaid
flowchart LR
    Outputs[Rezultatele compilării] -->|intră în| Walk[Enumerare și inspecție]
    Walk -->|alimentează| Hash[Hash pe octeți proaspeți]
    Hash -->|alimentează| Seal[Sortare și formarea identității]
    Seal -->|înregistrează| Receipt[Serializarea recipisei]
    Receipt -->|confirmă| Publish[Publicare atomică]
    Seal -->|este verificat de| Admission[Regulile existente de admitere]
```

<details>
<summary><strong>Legendă: măsurători și autoritate</strong></summary>

- Intervalele ceasului explică un cost observat; recipisele octeților legate de sursă autorizează reutilizarea.
- Coordonarea rămasă include admiterea rădăcinilor și costul măsurării.
- Probele de componentă reconciliază numărul și intervalele cu hash-uri independente; nu califică performanța pe orice calculator sau alocările randării.

</details>


<a id="source-bound-native-digest"></a>

## Cititor nativ legat de sursă

Sigiliul poate reutiliza implementarea SHA-256 pe flux complet deja inițializată pentru copierea verificată. Elimină lansările PowerShell și reflecția repetate la granița fiecărui fișier; nu memorează hash-uri și nu schimbă algoritmul verificării octeților.

| Stare | Cititor și autoritate |
|---|---|
| Copiere inițializată de sursa curentă | Inițializatorul publică în proces un delegat static cu hash-ul definiției C# exacte. Sigiliul verifică definiția curentă, metoda așteptată și invocarea unică înainte de selecție. |
| Capabilitate lipsă, străină sau învechită | Păstrează calea PowerShell originală cu SHA-256 proaspăt. Apelurile doar pentru hash nu compilează suport nativ pentru pregătirea sigiliului. |
| Verificarea fișierelor | Fiecare fișier selectat este deschis și citit integral la fiecare sigilare. Dimensiunea, timpul, disponibilitatea cititorului și măsurătorile anterioare nu autorizează un hash. |
| Căi și erori | Verificările existente ale căilor directe, populației complete, fișierelor lipsă și erorilor de citire rămân active. Ambele implementări eliberează fluxurile. |
| Măsurare | `hashReader` identifică în costurile diagnostice calea selectată; amprenta conține doar căile relative sortate și hash-urile integrale originale. |

Descriptorul din proces conține identitatea codului și un delegat, nu conținut sau rezultate pe fișier. Nu este cache pe disc sau apărare față de un operator care poate înlocui codul executat. Comparațiile de performanță păstrează contextul rece/cald, ordinea, toate probele și identitatea sursei; timpul pe o gazdă nu stabilește o accelerare universală a release-ului.
