# Strategia de testare

<!-- atf-testing-strategy-owner -->

## Pe scurt

[Indexul testării și selecțiile executabile](README.md)

| Ce vrei să verifici? | De unde începi |
|---|---|
| Găsește un test pentru licitare, joc, scor sau reluare | [Funcții ale jocului și dovezi](#capability-evidence) |
| Identifică modulul și nivelurile sale executabile | [Matricea modul × nivel de testare](#matrice-detaliată-modul--nivel-de-testare) |
| Selectează colecțiile afectate și verifică dovezile reutilizate | [Selecții și reutilizare](#selection-and-reuse) |
| Califică o livrare Android sau o publicare Web | [Testarea Android](ATF_Android.md) · [Verificarea în browser](../platform/ATF_BrowserPresentation.md#verificare) |
| Auditează un flux Android păstrat | [Audit offline al versiunii](../platform/ATF_ReleaseRetention.md#offline-retained-release-audit) |
| Verifică aplicația iOS nativă în simulatorul local | [Perimetrul verificărilor iOS](../../ios/README.md). Calificarea livrării iOS rămâne suspendată. |

## De la proprietate la rezultat

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    CONTRACT["Proprietate"] -->|delimitează| LEVEL["Nivel minim"]
    LEVEL -->|selectează| SUITE["Cazuri și resurse"]
    SUITE -->|confruntă prin| ORACLE["Oracol independent"]
    ORACLE -->|justifică| RESULT["Rezultat și limite"]
```

<details>
<summary><strong>Legendă: așteptarea precede prezentarea</strong></summary>

- Testul stabilește așteptarea din regulă, invariant sau implementare independentă.
- Publicarea păstrează rezultatul capturat și nu repetă jocul ori oracolul.

</details>

<details>
<summary><strong>Schimbări de politică, publicare și jocuri noi</strong></summary>

O modificare de politică adaugă [evaluarea rezervată](../learning/README.md) după regresiile de domeniu. O modificare de publicare cere [auditul rezultatului](reporting/ATF_Audit.md), iar reorganizarea se verifică prin [guvernanță](../governance/README.md).

Pentru un alt joc, [admiterea domeniului](../learning/ATF_GameTransfer.md) cere reguli confirmate, observație permisă și oracol înaintea primelor componente. Colecțiile Whist și un mock al lor păstrează domeniul pentru care au fost construite; adaptorul nou își califică propriile stări și tranziții.

</details>

## Strategia comună

Acesta este documentul normativ unic al strategiei de testare. Ghidurile tematice descriu aplicarea unui contract, iar README-urile testelor descriu selecțiile și precondițiile; toate se raportează la aceeași strategie, indiferent de release.

### Niveluri de testare

| Nivel | Graniță și date | Dovadă minimă | Limite |
| --- | --- | --- | --- |
| Unitar | Un calcul sau o politică; exemple tipizate, timp controlat și așteptări derivate independent. | Verdict JUnit pentru regulă și limită. | Colaborarea între module sau randarea platformei. |
| Componentă | Granița publică a unui modul sau adaptor; implementare locală reală cu colaboratori controlați, fixture-uri legale și cazuri negative. | Date controlate, valori așteptate și observate și un caz de refuz. | O aplicație nou instalată sau un parcurs într-un browser real. |
| Integrare | Colaborare reală între module, binare fizice ori infrastructura de execuție și publicare. | Execută granița reală cu dependențele calificate și păstrează rezultatul. | Fiecare variantă a unui contract de componentă deja izolat. |
| E2E | O comandă a utilizatorului prin aplicația randată până la efectul observabil și persistența lui. | Folosește un profil Android sau browser declarat. Păstrează recepția originală și capturile esențiale. | Acoperirea exhaustivă a regulilor, politicilor sau geometriei. |

Alege mediul după nivel. Verificările de componentă pot lansa Git, Node sau un subproces controlat. E2E observă o acțiune în aplicația randată și îi păstrează rezultatul.

Înaintea probei pe platformă, identifică APK-ul sau buildul Web și notează starea inițială curată. [Testare Android](ATF_Android.md) · [Verificare browser](../platform/ATF_BrowserPresentation.md#verificare)

| Schimbare | Verificare principală | Completare necesară |
|---|---|---|
| Regulă, scor sau salvare | Teste unitare pentru reguli și calcule deterministe. Componente pentru interacțiuni și cazuri negative. | Folosește cea mai mică poziție reproductibilă sau un checkpoint, inclusiv înaintea scorului final. |
| Geometrie și display | Componente pentru limite, intersecții, centrare și populația extremă. | Sanity nativ pe profilurile care disting riscul: mână minimă/maximă, locuri la masă și licitare. |
| Navigare sau interacțiune | Componente cu date controlate și adaptoare comune pentru matricile de stare și afișaj. | Un E2E scurt existent când contează tranziția reală de platformă. |
| Serializare și publicare | Contracte de format, probe negative și replay offline. | Identitatea rezultatului, randarea Extent și disponibilitatea fallback-ului se califică separat. |
| Documentație și arhivare | Guvernanță, linkuri locale și integritatea dovezilor mutate. | Publicarea confruntă separat adresa versiunii și snapshot-ul notelor. |

Componentele folosesc un oracol independent de calculul verificat. Replay-ul citește trace-ul existent și păstrează identitatea lui; o republicare nu devine o nouă execuție Android.

Selecția urmează riscul observabil. [Matricea de afișaj](reporting/ATF_Display.md#matricea-minimă-după-risc) păstrează variațiile geometrice în componente și adaugă Android pentru font, gesturi și compoziția reală; o combinație nouă se adaugă când poate distinge un defect.

- **Izolare:** construiți în TMP și păstrați rulările intermediare în depozitul extern configurat; scenariile native cer rezervare exclusivă, stare inițială explicită și restaurarea datelor.
- **Audit:** fiecare verdict se leagă de surse, dependențe și binarul executat; checkpoint-ul păstrează acțiuni, așteptat/observat, aserții și captură, după nivelul verificării.
- **Randare:** confruntați pașii, secțiunile expandabile și imaginile cu trace-ul; consemnați distinct verificarea statică și interacțiunea efectivă în browser.
- **Limite:** un test omis, un diagnostic incomplet ori un eșec de publicare rămâne explicit în dosarul rezultatului; nu este transformat în PASS funcțional.

### Transferul verificărilor

- Identifică proprietatea și intrările care o pot infirma.
- Rulează matricea pe implementarea reală a componentei. Adaugă un control negativ pentru fiecare refuz pe care îl transferi.
- Păstrează tranziția reprezentativă minimă care trece efectiv prin platformă. Joacă cel mult două mâini și pornește dintr-un checkpoint legal pentru închiderea scorului, clasamentul final și Joacă din nou. [Matricea transferului](execution/ATF_Architecture.md#mutarea-verificărilor-din-e2e-în-componente)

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

<details>
<summary><strong>Verificările consumatorilor și limitele de responsabilitate</strong></summary>

| Bibliotecă | Verificare locală | Limita responsabilității |
|---|---|---|
| Core | API public și identitate binară prin consumatorii Maven. | Suitele unitare/de componentă ale producătorului sunt în afara reactorului local. |
| Reporting | Date capturate, comparații originale, structura Extent în engleză și acoperirea exactă a invocărilor. | Prezența HTML nu dovedește singură lizibilitatea interactivă sau un parcurs nou în aplicație. |
| Console | Integrarea consumatorilor și diagnostice. | Testele consumatorului nu înlocuiesc testele surselor producătorului. |
| Mock | Comportamentul consumatorului la granițe controlate deliberat. | Rezultatele simulate rămân intrări explicite, niciodată dovezi live fabricate. |
| Test Kit | Contracte de nivel, aserțiuni și suite prin consumatorii locali. | Perechea JAR/POM versionată definește dependența locală. |

</details>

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

<a id="prezentarea-comună-și-proprietatea-testelor"></a>
<a id="ui-three-module-plan"></a>

## Contracte comune Android–Web

`card-table-core` deține contractele portabile și majoritatea combinațiilor de afișaj ale componentelor. Adaptoarele Android și Web dețin randarea și observațiile platformei; Whist deține cazurile legale și proiecțiile publice.

| Proprietate | Probă comună de componentă | Acceptare rămasă pe platformă |
|---|---|---|
| Așezarea mesei și scalarea | Politici comune de așezare cu regiuni disponibile explicit, scară de text și populații legale de jucători/cărți; verifică încadrarea și locurile fixe între faze. | Insets native, viewport browser adaptiv și măsurători ale fontului real. |
| Reacția cărții și colectarea | Aceeași secvență de gesturi, carte respinsă/recomandată și cazuri de anulare; timpul controlat verifică ordinea evenimentelor. | Ținte tactile, fețele cărților randate și cadrele intermediare ale animației. |
| Profilul și partida reluată | Codec real, checkpoint-uri legale ale motorului, anulare, intrări invalide și restaurare idempotentă. | Redeschiderea stocării și callback-uri de ciclu de viață prin controale vizibile. |
| Licitarea și istoricul scorului | Intrări comune ale regulilor, selecție manuală, totaluri, marcaje de serie și modele localizate. | Confirmarea vizibilă, ultimele rânduri lizibile și controale accesibile. |

Folosește [contractul adaptorului](components/ATF_DisplayComponents.md) pentru a identifica aceleași cazuri pe ambele platforme. Valorile așteptate comune fără exercitarea fiecărui adaptor sunt insuficiente; compararea unei capturi simulate cu alta nu stabilește paritatea randării.

<a id="selection-and-reuse"></a>

## Selecții, reutilizare și admiterea schimbărilor de teste

1. Folosește diff-ul Git real și [modelul dependențelor executabile](execution/ATF_CollectionExecution.md#selecția-după-dependențe-executabile) pentru a identifica sursele modificate și colecțiile responsabile.
2. Revizuiește modificările protejate ale testelor față de baza și căile exacte. Admite declarațiile sursă ale selectorilor pozitivi și negativi înainte de copierea surselor sau cache-urilor de dependențe și înainte de Maven.
3. Solicită o singură metodă de instanță `void @Test` declarată neambiguu în perimetrul componentelor. Fabricile/șabloanele dinamice, testele parametrizate/repetate, supraîncărcările și compunerea nerezolvată a adnotărilor nu sunt selectori statici de probă. Vezi [admiterea selectorilor](../governance/ATF_TestChanges.md#admiterea-timpurie-a-controlului-sursei).
4. Compilează o singură dată pentru controalele necesare, apoi reconciliază descoperirea și rezultatele JUnit reale cu fiecare selector declarat. Eligibilitatea sursei nu autorizează invocări lipsă, omise sau eșuate.
5. Reutilizează numai dovezile admise pentru responsabilii nemodificați, păstrând identitățile invocărilor și octeții rapoartelor originale. Reevaluează deriva exclusiv documentară față de ambele snapshot-uri. Păstrează agregatul eșuat și cauza originală.
   Probele originale ale controlului sursei pot continua după commituri editoriale admise fără schimbarea identității execuției; guvernanța documentației curente rulează în continuare. [Continuarea probelor](../governance/ATF_TestChanges.md#editorial-continuation-of-original-proofs)

6. Execută colecțiile lipsă sau invalidate și publică rezultatele comparațiilor cu o recipisă nouă, legată de surse. Evaluatorul RAG stabilește în regim de citire dacă populația necesară este calificată.

Suitele primare dețin populații disjuncte. Selecțiile focalizate își păstrează părinții primari; rularea unui caz prin ambele puncte de intrare nu creează două cazuri unice. [Catalogul suitelor](../../config/atf-test-suites.json) și [inventarul responsabililor componentelor](../../config/atf-component-collections.json) sunt intrări executabile, nu liste istorice de rezultate.

## Ce înseamnă verificat

| Verdict | Dovadă | Limită |
|---|---|---|
| Execuție | Cazurile reale au evaluat contractul și refuzurile relevante; cauza originală și curățarea sunt păstrate. | Un test verde nu dovedește că toate comparațiile sale au fost publicate. |
| Date publicate | Invocările și comparațiile capturate se regăsesc la proprietarul corect, cu inputul și observația necesare înțelegerii. | Prezența în HTML nu dovedește că datele sunt accesibile în interfața raportului. |
| Randare | HTML-ul identificat prin hash este verificat detașat: secțiuni pliabile, ultimul rând, navigare și imagine integrală când există. | Revizia raportului nu execută din nou aplicația sau oracolul. |

[Contractul auditului](reporting/ATF_Audit.md) deține aceste verificări. În dosarul unei rulări, fiecare verdict își declară scopul; un control static sau o probă pe un singur proprietar nu califică implicit întregul arbore interactiv.

<details>
<summary><strong>Numărarea invocărilor, rapoarte și închidere</strong></summary>

- **Populație:** clasa, metoda și invocarea parametrizată identifică un caz; aserțiunile, checkpoint-urile și mâinile jucate sunt unități distincte.
- **Suprapunere:** o clasă rulată individual, apoi prin suită, ori aceeași selecție în Extent și fallback nu adaugă automat alte cazuri unice.
- **Raportare:** selecțiile de componentă și E2E publică rapoarte Extent agregate pe suită sau scop declarat, cu comparațiile capturate în timpul testului. Rezultatul JUnit și capturile fac parte din auditul selecției, fără a substitui datele comparației; unitarele rămân o categorie distinctă.
- **Închidere:** selecția executată se confruntă cu selecția cerută; un caz dispărut, un abort sau o omisiune relevantă se explică înaintea calificării.

</details>

## Rezultate pe versiuni

| Intrare | Responsabilitate |
|---|---|
| Strategia și matricea | Nivelul minim, selecția după risc, modulul responsabil și condițiile de acceptare. |
| README-ul testelor | Clasele sau suitele selectate, precondițiile, controalele și interpretarea rezultatului. |
| [Release Android publicat](../../artifacts/README.md#parcurgerea-auditului) | APK-ul candidat, selecțiile de componentă calificate, fluxurile Android reale și recipisele de execuție originale sau reutilizate. |
| [Dosarul Web](../../artifacts/WEB/README.md) | Componentele browserului, observațiile scurte de livrare și starea separată a parității între platforme. |
| Rulare pe sursa curentă | Rezultatele pentru commitul, datele de test și adaptorul verificate. Recipisa rulării îi identifică perimetrul independent de release-ul publicat. |

Un raport canonic reprezintă o selecție identificată. Suitele focalizate sunt submulțimi declarate ale selecției primare; aceeași invocare executată prin mai multe intrări se numără o singură dată în populația unică.

<details>
<summary><strong>Navigarea dovezilor, retenție și livrare</strong></summary>

- **Navigare:** componenta și E2E au intrări distincte către HTML-urile canonice ale selecțiilor.
- **Conținut:** unitarele au rezultate JUnit. Extent la componente păstrează intrările și valorile așteptate și observate, fără poze. E2E-ul scurt include capturi inline Base64 la punctele de observație selectate. Datele de audit își păstrează identitatea și proveniența.
- **Retenție:** copia separată se elimină după confruntarea datelor și verificarea HTML-ului detașat. Datele unice încă nemigrate blochează acceptarea formei finale și rămân explicit identificate.

- **Versiune:** [catalogul livrărilor](../../artifacts/README.md) trimite la rezultate, capturi și limite; acest ghid păstrează strategia generică. Istoricul urmează [politica de retenție](../platform/ATF_ReleaseRetention.md).

- **Proces:** [indexul livrărilor](../../artifacts/index.json) selectează dosarul activ. [Contractul livrării](../platform/ATF_AndroidDelivery.md#dosarul-unei-versiuni) definește structura și publicarea lui.

</details>

## Execuție și audit

- Configurează [rădăcinile externe pentru dovezi și fișiere temporare](../../scripts/README.md) înainte de a lansa [colecțiile și comenzile](execution/ATF_Collections.md). Păstrează acolo rezultatele de build, profilurile și snapshoturile.
- Reconciliază invocările JUnit cu comparațiile capturate. Publică rapoarte Extent canonice, în engleză, pentru selecțiile de componentă și E2E. Rezervă imaginile inline probelor E2E focalizate și păstrează cauzele originale ale eșecurilor.
- Înregistrează numărul de cazuri, hash-urile, durata, eșecurile și deciziile de reutilizare în auditul extern. Jurnalul arhivat păstrează rezultatul original. O interacțiune nouă are nevoie de o recipisă de execuție.

[Arhitectura testelor](execution/ATF_Architecture.md) · [Contractul auditului](reporting/ATF_Audit.md) · [Calificarea release-ului](ATF_ReleaseQualification.md) · [Guvernanța calității](../governance/README.md)
