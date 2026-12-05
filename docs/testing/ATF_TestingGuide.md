# Ghid de testare

## Pe scurt

Alege testul după granița care poate eșua, apoi selectează colecția responsabilă. Ghidul mapează modulele Whist la verificările executabile, inclusiv convențiile diferite folosite de Maven, Gradle și adaptorul browser. [Strategia de testare](README.md) rămâne proprietarul normativ al politicii de risc și acceptare; matricea oferă harta implementării.

Pornește de la [harta funcțiilor](#capability-evidence) ca să urmărești un comportament până la testul și dovada lui.

Livrarea Android și publicarea Web sunt active, cu responsabili de calificare distincți. iOS are o cale nativă separată de simulator local, în timp ce calificarea release-ului său rămâne suspendată. Un test JVM al punții nu califică execuția nativă, paritatea vizuală sau aplicația iOS completă.

```mermaid
flowchart LR
    Change[Contract modificat] -->|identifică| Owner[Modul responsabil]
    Owner -->|alege granița| Layer[Nivel minim util]
    Layer -->|selectează| Collection[Colecție primară]
    Collection -->|observă| Evidence[Comparații și proveniență]
    Evidence -->|admite| RAG[Calificarea release-ului]
```

<details>
<summary><strong>Legendă — responsabilitate înainte de execuție</strong></summary>

- O modificare de sursă selectează consumatorii prin [contractul dependențelor](execution/ATF_CollectionExecution.md#selecția-după-dependențe-executabile), nu printr-o listă dedusă din numele fișierelor.
- Dovezile reutilizate își păstrează identitățile invocărilor și octeții raportului original.
- O execuție nouă are un certificat nou legat de surse.
- Rezultatul unei componente dovedește granița exercitată.
- Fonturile, interacțiunea tactilă și callback-urile sistemului necesită acceptare randată separată când li se modifică contractele.

</details>

## Niveluri și medii

| Nivel | Graniță și date potrivite | Ce nu stabilește |
|---|---|---|
| Unitar | Un calcul sau o politică; exemple tipizate, timp controlat și așteptări derivate independent. | Colaborarea între module sau randarea platformei. |
| Componentă | Granița publică a unui modul sau adaptor; implementare locală reală cu colaboratori controlați, fixture-uri legale și cazuri negative. | O aplicație nou instalată sau un parcurs într-un browser real. |
| Integrare | Colaborare reală între module, binare fizice ori infrastructura de execuție și publicare. | Fiecare variantă a unui contract de componentă deja izolat. |
| E2E | O comandă a utilizatorului prin aplicația randată până la efectul observabil și persistența lui. | Acoperirea exhaustivă a regulilor, politicilor sau geometriei. |

Mediul este o dimensiune separată. O componentă poate lansa Git, Node sau un subproces controlat fără Android. O captură salvată, un răspuns ADB simulat sau un jurnal arhivat nu devine execuție E2E.

## Matrice detaliată modul × nivel de testare

### Declarații Maven

- `✅` înseamnă că clasele executabile live declară nivelul, direct sau printr-o adnotare compusă.
- `—` înseamnă că nu există o asemenea declarație executabilă. Nu solicită o suită artificială și nu implică acoperire lipsă.
- [Guvernanța matricei](../../atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java) compară rândurile cu inventarul surselor parsate prin JDK și respinge modulele lipsă, duplicate sau incorecte.

<!-- atf-maven-level-matrix -->

| Modul | Unitar | Componentă | Integrare | E2E | Responsabil și scop principal |
|---|---|---|---|---|---|
| `atf-validation` | ✅ | ✅ | — | — | [Validare](../../atf-validation/README.md): oracole pentru contractele publice ale regulilor și dovezilor; fără dependență de aplicație. |
| `atf-test-android` | ✅ | ✅ | ✅ | ✅ | [Verificare Android](../../atf-test-android/README.md): ceasuri, adaptoare ADB, observații, integrarea raportării și parcursuri în aplicația instalată. |
| `release-tools` | — | ✅ | — | — | [Unelte de release](../../release-tools/README.md): rezolvarea rădăcinii, admiterea RAG, hash-uri exacte ale dovezilor și adaptoare operaționale de release. |
| `atf-tests` | ✅ | ✅ | ✅ | — | [Verificare ATF](../../atf-tests/README.md): consumatori de binare, contracte ale adaptoarelor, guvernanța surselor/documentației și calificarea release-ului; responsabilul de raportare capturează trasările de continuitate browser fără capturi de ecran în Extent. |

<!-- /atf-maven-level-matrix -->

Fiecare clasă Maven executabilă are exact un nivel. Clasele de suită descriu selecții; ajutoarele, fixture-urile și publicatorii nu sunt invocări suplimentare de test. [Contractul sintactic](../governance/README.md#declarațiile-testelor) definește inspectarea claselor imbricate și adnotărilor compuse fără executarea codului aplicației.

### Granițe Gradle și browser

Rândurile descriu granițe executabile, nu adnotări Maven. Proprietatea setului de surse determină raportarea; cuvântul „unit” din taskul de gazdă Android nu transformă cazurile sale de componentă în unitare izolate.

| Modul | Unitar | Componentă | Integrare | E2E | Proprietate și selecție executabilă |
|---|---|---|---|---|---|
| `whist-lab-app/card-table-core` | ✅ | ✅ | — | — | `unitTest` verifică pragurile de viewport, potrivirea glifelor, normalizarea și proprietatea snapshoturilor; `test` deține modelele portabile, geometria combinată, rolurile de text și controalele negative. [Core](../../whist-lab-app/card-table-core/README.md) |
| `whist-lab-app/atf-card-table-ui` | — | ✅ | ✅ | — | `testDebugUnitTest` verifică contractele adaptorului nativ. Instrumentarea focalizată califică separat widgeturile reale; fără matrice E2E completă de rezoluții. [Renderer Android](../../whist-lab-app/atf-card-table-ui/README.md) |
| `atf-ui-browser` | ✅ | ✅ | ✅ | ✅ | Unitare izolate pentru cadre, roluri de simboluri și viewport; proiecție Java comună și componente cu DOM/ceas controlat; un parcurs browser scurt, explicit, verifică legăturile. [Renderer Web](../platform/ATF_BrowserPresentation.md#verificare) |
| `whist-lab-app/whist-presentation` | — | ✅ | — | — | Proiecție portabilă specifică jocului; furnizorii existenți de componente APK/Web păstrează identitățile cazurilor de catalog, checkpoint și prezentare. |
| `whist-lab-app/app` | — | ✅ | — | — | Taskurile primare de comenzi, licitare, afișare, istoric și realizări verifică proiecțiile Whist și ciclul de viață fără dispozitiv. Parcursurile aplicației instalate aparțin modulului E2E Android din Maven. |
| `whist-lab-app/game-core` | ✅ | ✅ | — | — | Contorizarea efortului de căutare și aritmetica scorului la nivel unitar. Interacțiunea regulilor cu checkpointurile la nivel de componentă. Învățarea AI are colecții separate, activate explicit. |
| `whist-lab-app/ai-lab` | — | ✅ | — | — | Jucător independent și comparații offline ale politicilor pe fixture-uri legale și distribuiri rezervate. |
| `whist-lab-app/test-audit` | — | ✅ | — | — | Captură, aserțiuni evaluate și reconciliere raport/JUnit; dependență folosită numai la testare. |
| `atf-ui-browser/pages` | — | ✅ | — | — | Motorul pentru găzduire statică și stocarea în browser, prin colecția Maven a adaptorului; nu califică iOS nativ. |
| `atf-ui-browser/whist` | — | ✅ | — | — | Contractele motorului Web Whist, proiecției și stocării prin componentele adaptorului Maven. |
| `whist-lab-app/card-table-names` | — | — | — | — | Vocabularul comun de nume verificat prin consumatorii game-core; fără suită proprie declarată. |
| `whist-lab-app/ios-bridge` | — | ✅ | — | — | Contracte JVM portabile pentru stare/checkpoint și regresia recomandării umane Android; livrarea release-ului nativ iOS rămâne suspendată. |
| `ios/` | ✅ | ✅ | — | ✅ | Unitare de pregătire/admitere pe gazdă, un driver comun de conformitate în Workerul WebKit real, componente independente ale motorului de referință tradus, un parcurs nativ de două mâini și acceptanță scurtă de randare cu checkpoint comun. Acceptanța vizuală pereche Android rămâne necalificată. [Scop nativ](../../ios/README.md) |

| Responsabilitate comună | Contract executabil |
|---|---|
| Maparea modulelor | Android se mapează la directorul existent `atf-card-table-ui`; Web se mapează la `atf-ui-browser`. Pachetele Java rămân stabile. |
| Fixture-uri neutre | Observațiile logice imuabile și oracolul de continuitate din core nu conțin reguli de joc. Whist oferă programele legale și proiecțiile publice. |
| Rezultatul unitarelor | Cazurile izolate `unitTest` păstrează diagnostice JUnit fără Extent. |
| Rezultatul componentelor | Capturează precondiții și comparații evaluate așteptat/observat în Extent canonic; fără poze de continuitate. |
| Matricea componentelor | Rezoluție, densitate, scară de text, limbă, mărimi legale ale mâinii, actori și câștigători. |
| Selecția E2E | Un parcurs scurt explicit și un viewport lizibil, cel mult două mâini și patru capturi normale; păstrează separat primul eșec. |
| Admitere și publicare | Respinge matricele sau planurile lungi înainte de pornire, apoi reconciliază rundele reale și referințele imaginilor înaintea publicării HTML. |
| Limita randării | Planurile egale ale politicii nu califică desenarea nativă a fonturilor. [Continuitate și contractul adaptoarelor](components/ATF_TableContinuity.md) |

### Biblioteci binare consumate

| Bibliotecă | Verificare locală | Limita responsabilității |
|---|---|---|
| Core | API public și identitate binară prin consumatorii Maven. | Suitele unitare/de componentă ale producătorului sunt în afara reactorului local. |
| Reporting | Date capturate, comparații originale, structura Extent în engleză și acoperirea exactă a invocărilor. | Prezența HTML nu dovedește singură lizibilitatea interactivă sau un parcurs nou în aplicație. |
| Console | Integrarea consumatorilor și diagnostice. | Testele consumatorului nu înlocuiesc testele surselor producătorului. |
| Mock | Comportamentul consumatorului la granițe controlate deliberat. | Rezultatele simulate rămân intrări explicite, niciodată dovezi live fabricate. |
| Test Kit | Contracte de nivel, aserțiuni și suite prin consumatorii locali. | Perechea JAR/POM versionată definește dependența locală. |

[Indexul bibliotecilor binare](../../lib/README.md) deține versiunile și proveniența. Modulele sursă UI comune rămân în checkout; consumatorii AAR/JAR-urilor exportate verifică aceiași octeți livrați și arhiva de teste, în loc să copieze sursele producătorului.

<a id="capability-evidence"></a>

## Funcții ale jocului și dovezi

Pornește de la un comportament vizibil jucătorului. Fiecare rând trimite la cea mai mică verificare existentă care poate demonstra granița indicată.

| Funcție | Nivel și task | Dovadă existentă | Dovezi de execuție |
| --- | --- | --- | --- |
| Configurare și variante · Valori implicite și alegeri păstrate pentru profilul selectat | Componentă · `:app:testDebugDisplayComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/screens/MatchSetupComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Licitare · Recomandare legală și alegere manuală în fiecare poziție | Componentă · `:app:testDebugBiddingComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/HumanBidMatrixComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Jocul cărților · Urmarea culorii, atuul obligatoriu și câștigătorul levatei | Componentă · `:game-core:quickRegressionTest` | [Testul sursă](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistRulesTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| AutoGame · Jocul automat se oprește la scorul mâinii curente | Componentă · `:app:testDebugCommandsComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/AutoGameHandComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Punctaj · Bonus exact și penalizare simetrică pentru rezultate legale | Unitar · `:game-core:unitTest` | [Testul sursă](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/RomanianScoringUnitTest.java) | [Rezultate JUnit](execution/ATF_Collections.md#rulare-offline-din-rădăcina-proiectului) |
| Istoric · Mâinile jucate păstrează rezultatele cunoscute și valorile istorice necunoscute | Componentă · `:app:testDebugHistoryComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryOutcomeComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Reluare · Un checkpoint reface licitarea, levata în curs și scorurile finale | Componentă · `:game-core:regressionSessionTest` | [Testul sursă](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/GameSessionTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Realizări · O mână restaurată acordă progresul o singură dată | Componentă · `:app:testDebugAchievementsComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistContractAchievementsComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |
| Clasament final · Clasamentul și rejucarea urmează checkpointul de final | Componentă · `:app:testDebugCommandsComponents` | [Testul sursă](../../whist-lab-app/app/src/test/java/ro/whistlab/app/persistence/GamePersistenceRankingComponentTest.java) | [Dovezi de componentă](components/ATF_GradleComponents.md#acceptanță-și-retenție) |

<a id="one-trick-proof"></a>

### O levată de la decizie la afișare

Urmărește rezultatul levatei la trei niveluri. Componenta Android verifică starea colectării înainte de randare.

| Etapă | Ce demonstrează verificarea existentă |
| --- | --- |
| Informație publică | [Observația politicii de joc](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/BlindPolicyObservationTest.java) verifică accesul la mâna jucătorului curent și la starea publică a locurilor. |
| Carte permisă și câștigător | [Regulile jocului](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/GameRulesTest.java) verifică urmarea culorii și alegerea câștigătorului cu și fără atu. |
| Starea rezultatului afișat | [Colectarea levatei pe Android](../../whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/CompletedTrickOwnershipComponentTest.java) verifică păstrarea cărților și a câștigătorului stabilit de motor. |

### Scor, istoric și reluare

| Nivel | Ce verifică |
|---|---|
| Unitar | `:game-core:unitTest` verifică aritmetica scorului cu așteptări independente și rezultate JUnit. |
| Componentă | Restaurează un checkpoint legal controlat și compară licitația, levatele, punctele mâinii și totalul cumulativ ale jucătorului identificat cu valorile așteptate. Verifică jucătorul greșit, totalul greșit și mâna veche. Extent păstrează intrarea, comparațiile și verdictul fără capturi. |
| E2E | Observă fluxul real de scor sau reluare și o valoare vizibilă reprezentativă. Refolosește o mână existentă sau un checkpoint legal de final, cu cel mult două mâini jucate. |

## Contracte comune Android–Web

| Proprietate | Probă comună de componentă | Acceptare rămasă pe platformă |
|---|---|---|
| Așezarea mesei și scalarea | Politici comune de așezare cu regiuni disponibile explicit, scară de text și populații legale de jucători/cărți; verifică încadrarea și locurile fixe între faze. | Insets native, viewport browser adaptiv și măsurători ale fontului real. |
| Reacția cărții și colectarea | Aceeași secvență de gesturi, carte respinsă/recomandată și cazuri de anulare; timpul controlat verifică ordinea evenimentelor. | Ținte tactile, fețele cărților randate și cadrele intermediare ale animației. |
| Profilul și partida reluată | Codec real, checkpoint-uri legale ale motorului, anulare, intrări invalide și restaurare idempotentă. | Redeschiderea stocării și callback-uri de ciclu de viață prin controale vizibile. |
| Licitarea și istoricul scorului | Intrări comune ale regulilor, selecție manuală, totaluri, marcaje de serie și modele localizate. | Confirmarea vizibilă, ultimele rânduri lizibile și controale accesibile. |

Folosește [contractul adaptorului](components/ATF_DisplayComponents.md) pentru a identifica aceleași cazuri pe ambele platforme. Valorile așteptate comune fără exercitarea fiecărui adaptor sunt insuficiente; compararea unei capturi simulate cu alta nu stabilește paritatea randării.

## Selecții, reutilizare și admiterea schimbărilor de teste

1. Identifică sursele modificate și colecția responsabilă prin diff-ul Git real și modelul dependențelor.
2. Revizuiește modificările protejate ale testelor față de baza și căile exacte. Admite declarațiile sursă ale selectorilor pozitivi și negativi înainte de copierea surselor sau cache-urilor de dependențe și înainte de Maven.
3. Solicită o singură metodă de instanță `void @Test` declarată neambiguu în perimetrul componentelor. Fabricile/șabloanele dinamice, testele parametrizate/repetate, supraîncărcările și compunerea nerezolvată a adnotărilor nu sunt selectori statici de probă. Vezi [admiterea selectorilor](../governance/ATF_TestChanges.md#admiterea-timpurie-a-controlului-sursei).
4. Compilează o singură dată pentru controalele necesare, apoi reconciliază descoperirea și rezultatele JUnit reale cu fiecare selector declarat. Eligibilitatea sursei nu autorizează invocări lipsă, omise sau eșuate.
5. Reutilizează numai dovezi admise pentru responsabili nemodificați. Reevaluează deriva exclusiv documentară față de ambele snapshot-uri; păstrează agregatul eșuat și cauza originală.
   Probele originale ale controlului sursei pot continua după commituri editoriale admise fără schimbarea identității execuției; guvernanța documentației curente rulează în continuare. [Continuarea probelor](../governance/ATF_TestChanges.md#editorial-continuation-of-original-proofs)

6. Execută responsabilii lipsă sau invalidați, publică comparațiile și lasă evaluatorul RAG doar în citire să decidă dacă populația necesară este calificată.

Suitele primare dețin populații disjuncte. Selecțiile focalizate își păstrează părinții primari; rularea unui caz prin ambele puncte de intrare nu creează două cazuri unice. [Catalogul suitelor](../../config/atf-test-suites.json) și [inventarul responsabililor componentelor](../../config/atf-component-collections.json) sunt intrări executabile, nu liste istorice de rezultate.

## Execuție și audit

Configurează [rădăcinile externe pentru dovezi și fișiere temporare](../../scripts/README.md) înainte de lansare. Rezultatele build-ului, profilurile de test și snapshot-urile intermediare rămân în afara checkout-ului; folosește setări locale mașinii în locul căilor fixe. [Colecțiile și comenzile](execution/ATF_Collections.md) enumeră lansatoarele acceptate și selecția pe responsabil.

- Porțile de componentă și E2E publică rapoarte Extent canonice separate, în engleză, prin biblioteca de raportare. Capturează intrările, comparațiile așteptat/obținut, cauzele originale și identitățile invocărilor în timpul execuției.
- Imaginile Base64 inline aparțin observațiilor E2E focalizate. Oracolele de geometrie și raster JVM publică precondițiile și comparațiile fără imagini; unitarele izolate nu au raport Extent.
- Rezultatele JUnit reconciliază populația executată. Republicarea sau reluarea unui jurnal arhivat nu califică o interacțiune nouă.
- Păstrează numerele concrete, hash-urile, timpii, eșecurile și deciziile de reutilizare în auditul extern. Ghidurile generice descriu mecanisme și rămân valabile pentru release-uri viitoare.

[Arhitectura testelor](ATF_Architecture.md) · [Contractul auditului](reporting/ATF_Audit.md) · [Calificarea release-ului](ATF_ReleaseQualification.md) · [Guvernanța calității](../governance/README.md)
