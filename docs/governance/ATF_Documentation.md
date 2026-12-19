# Bune practici pentru documentație

## Pe scurt

Documentația explică un contract, proprietarul lui și modul de folosire sau verificare. Codul, configurația și testele live stabilesc comportamentul; propunerile și limitele încă necalificate sunt marcate explicit.

## Responsabilități

```mermaid
flowchart LR
    SOURCE[Cod, POM și teste] -->|definesc| CONTRACT[Contract stabil]
    CONTRACT -->|explică în| DOC[Document responsabil]
    CHECK[Guvernanță și revizie] -->|confruntă| DOC
    GAP[Lacună activă] -->|urmărește în| FEEDBACK[Feedback]
```

<details>
<summary><strong>Legendă: sursă, contract și lacună</strong></summary>

- O regulă stabilă are un singur document responsabil.
- Feedback-ul păstrează diferența rămasă și criteriul de închidere; rezultatul unei rulări se arhivează separat și nu devine automat contract.

</details>

## Organizarea ghidurilor

- Rădăcina docs deține indexul ariilor; README-ul fiecărei arii explică limita și trimite cititorul la ghidul responsabil.
- Gruparea urmărește întrebările și responsabilitățile cititorului: joc, decizie, învățare, testare, publicare, platformă, guvernanță și feedback.
- Ghidurile complementare ale aceleiași arii stau împreună; un subdirector nou cere o responsabilitate distinctă și mai multe documente care o justifică.
- Grupează documentele după responsabilitate și traseu de lectură; separă o zonă când proprietatea devine neclară, nu pentru o țintă de număr de fișiere.
- Un fișier nou apare când deține un contract sau un proces propriu; un titlu ori un exemplu suplimentar poate rămâne secțiune.
- Un ghid care unește două mecanisme indică limitele lor și trimite la proprietarul fiecărui contract.
- Indexul priorităților din `docs/feedback/README.md` separă pachetele de lucru offline de pragurile de acceptanță/cercetare. ID-urile sunt unice între categorii, scorurile 1–100 descresc în fiecare tabel, iar legăturile locale către proprietari includ fragmente valide; [testul de guvernanță](../../atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexGovernanceTest.java) verifică toate tabelele și cazurile negative.


- [Responsabilitatea mecanismelor](../../config/documentation-ownership.json) atribuie fiecărui mecanism extras un singur ghid responsabil; ghidurile de intrare trimit direct la responsabili, iar aceștia trimit înapoi.
- `DOC-OWNER-CONFIG` respinge declarațiile lipsă pentru registre existente, cheile JSON duplicate, versiunile de schemă neîntregi și identitățile netextuale; niciun plan parțial nu este admis. Diagnosticele păstrează calea politicii/registrului revizuit și linia parserului.
- `DOC-OWNER-ROUTE` identifică o rută directă lipsă. Validarea responsabilității și a legăturilor locale reutilizează decodarea URI și limitele checkout-ului; referințele externe nu pot conta drept responsabilitate sau opri inspecția, iar căile codificate ori fragmentele valide își păstrează sensul.
- Exemplele din blocuri de cod sau din cod inline nu pot îndeplini navigarea.
- [Componentele responsabilității](../../atf-tests/src/test/java/atf/tests/governance/documentation/ownership/DocumentationOwnershipComponentTest.java) compară diagnosticele CLI selectate/complete și elimină deliberat rute sau corup registrul.

Numele de orientare este `README.md`. Ghidurile descriptive folosesc `ATF_<PascalCase>.md`, cu nume scurt în contextul ariei; limba ori profilul se indică numai când disting contracte reale.

Un backlog finalizat nu are un număr minim obligatoriu de rânduri. Declarați un registru complet gol prin `<!-- feedback:empty -->`; marcajul nu poate coexista cu rânduri active și nu poate proveni dintr-un exemplu delimitat. Selectați ID-urile înainte de lucru, păstrați extern dovezile exacte ale închiderii și eliminați un prag părinte numai după atingerea nivelului său de verificare.

<a id="feedback-and-closure"></a>

## Feedback și închidere

| Înregistrare | Ce păstrează |
|---|---|
| [Feedback](../feedback/README.md) | Responsabilul, prioritatea, lacuna și nivelul de acceptanță. Precizează dacă este un defect demonstrat, o calificare lipsă sau o ipoteză de cercetare. |
| Ghidul responsabil | Comportamentul sau procedura stabilă, referințele la surse și limita verificării. Consolidează regulile duplicate și actualizează linkurile existente. |
| Dosarul rulării sau al versiunii | Sursa exactă, profilul de test ori de dispozitiv, verdictul original și cazurile de refuz relevante. |
| [Controalele schimbării testelor](ATF_TestChanges.md) | ID-urile controalelor, bazele revizuite, dovezile cerute și reconcilierea. Păstrează înregistrările până la reconcilierea controlului. |

Închide criteriul când verificarea nominală și refuzurile relevante ating nivelul declarat pe sursa identificată. Păstrează criteriile încă deschise în registrul responsabil.

Indexul de feedback trimite la rezultatele verificate ale ultimei livrări. Paginile consemnează observațiile, criteriile de acceptanță rămase și dovezile de închidere. Păstrează procedurile reutilizabile în ghidurile responsabile și declarațiile legate de surse în [registrul propunerilor de schimbare a testelor](ATF_TestChangeProposals.md) sau în [registrul bazelor revizuite](ATF_TestChangesBaseline.md).

## Contract unic și stadiu explicit

Fiecare mecanism are un singur ghid responsabil pentru definiții și procedura completă. Un index sau un ghid vecin poate păstra sinteza necesară orientării, cu link către contract; formulele, inventarele și pașii se întrețin la proprietar.

| Stadiu | Afirmație admisă |
|---|---|
| Implementat | Numește consumatorul, domeniul și limita din codul curent. |
| Propus | Precizează mecanismul cerut, proprietarul și criteriul de calificare; rămâne distinct de capabilitatea existentă. |
| Calificat | Identifică nivelul efectiv verificat; rezultatul și identitatea copiei se păstrează extern. |

La o contradicție, confruntați codul și configurația, restrângeți afirmația la domeniul demonstrat și păstrați lacuna în feedback. O cerință de proces, un test structural trecut sau un câmp declarativ nu dovedesc singure implementarea mecanismului.

## Primul ecran

| Întrebare | Conținut vizibil |
|---|---|
| Ce este și la ce folosește? | Titlu și orientare scurtă. |
| Cine deține comportamentul? | Responsabil, intrări și limite. |
| Cum funcționează? | Relația principală, prin schemă, listă sau tabel compact. |
| Cum îl verific? | Test, comandă sau criteriu observabil, cu nivelul său. |
| Unde aprofundez? | Legături către documentele responsabile și sursele relevante. |

Scopul, responsabilitatea și limita principală rămân vizibile. Detaliile secundare, excepțiile și justificările lungi pot sta în blocuri pliabile.

<a id="main-readme"></a>

## README-ul principal

README-ul principal orientează cititorul către produs, surse și verificare:

- Prezintă jocul cu descărcarea directă a APK-ului și linkul pentru browser. Identifică APK-ul curent conform [contractului README-ului public](../testing/ATF_ReleaseQualification.md#suprafața-readme-ului-public).
- Așază harta motorului comun și a platformelor imediat după linkurile jocului. Folosește tabelul modulelor pentru a explica responsabilitățile și a trimite către fiecare responsabil. Păstrează fluxul complet de construire, calificare și publicare în [ghidul de livrare](../platform/ATF_AndroidDelivery.md#android-release-flow).
- După hartă, oferă o verificare locală scurtă și trimite la strategie, guvernanță și calificare. Regulile de joc, pașii de publicare și rezultatele au ghiduri și dosare proprii.

Confruntați rolurile din hartă cu [reactorul Maven](../../pom.xml), [modulele Gradle](../../whist-lab-app/settings.gradle) și configurația modulului care consumă dependența. Pentru o dependență de test, sursa de adevăr este declarația ei din build. [Guvernanța hărții](../../atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMapGovernanceTest.java) confruntă modulele, dependențele directe și muchiile aplicației și verifică omisiunile, scope-urile greșite și inversarea direcției.

## Limbă, stil și proză

- Toate documentele Markdown sunt în engleză pe `main` și în română cu diacritice pe `main_RO`, la aceleași căi. Numele stabile ale fișierelor și identificatorii API își păstrează forma. Nivelurile titlurilor, forma tabelelor, topologia diagramelor, destinațiile legăturilor și comenzile se mențin sincronizate.
- Fișierele executabile rămân identice între ediții. Variază numai limba documentației și metadatele reviziei bilingve fixate; comparați identitatea bloburilor Git și verificați harta Maven/Gradle documentată înaintea publicării oricărei ediții.
- Titlurile, tabelele, diagramele și rezumatele pliabile folosesc limba documentului.
- Verificarea limbii clasifică proza vizibilă; destinațiile Markdown, codul în linie și atributele ancorelor HTML rămân date tehnice. Textul din ancoră sau de lângă ea este verificat în continuare, iar marcajul redat literal rămâne proză vizibilă.
- Identificatorii API, comenzile și etichetele originale citate își păstrează forma exactă.
- Folosiți un singur titlu principal, o secțiune `Overview` în engleză sau `Pe scurt` în română, titluri progresive și liste cu marcatorul `-`.
- Un paragraf vizibil are cel mult trei propoziții; responsabilitățile și comparațiile se exprimă prin forma care le face ușor de parcurs.
- Fonturile și culorile aparțin aplicației care afișează Markdown; documentele folosesc structură semantică, fără CSS local.
- Fiecare bloc de cod are limbajul declarat, iar fiecare bloc pliabil are rezumat explicit și delimitare echilibrată.

### Terminologia operațională

Descrieți operația definită de cod: directorul conține fișiere, snapshot-ul fixează intrările, asset-ul este o descărcare publicată, iar chitanța consemnează o observație. Suma de control stabilește identitatea octeților; nu dovedește comportamentul aplicației sau accesul public.

Regula terminologică refuză traducerile greșite identificate în textul englez vizibil, inclusiv în celulele tabelelor și etichetele linkurilor. Literalii tehnici, URL-urile și exemplele delimitate își păstrează scrierea. Aceeași regulă rulează prin CLI și suită; revizia editorială verifică în continuare sensul față de cod și documentația română.

### Prezentarea ediției și dovezile originale

Ghidurile edițiilor folosesc limba ramurii la căile canonice. Traducerea prezentării nu schimbă APK-ul, rezultatele testelor, identitatea sursei sau rapoartele canonice de audit.

| Responsabilitate | Verificare |
|---|---|
| Textul publicării originale | `documentation-provenance.json` fixează căile documentelor originale, dimensiunile și SHA-256 la un commit Git |
| Prezentarea tradusă | Guvernanța limbii verifică fiecare document Markdown, inclusiv celulele tabelelor, etichetele legăturilor și textele diagramelor |
| Inventarul livrării | Reobservă hash-urile după schimbarea prezentării; păstrează toate faptele despre calificare și binare |
| Ediția română | Păstrează aceeași structură și aceleași exemple tehnice; verifică revizia EN/RO fixată |

## Algoritmi comuni și răspundere locală

[Integrarea Governance Kit](ATF_Governance_Library.md) definește biblioteca comună fixată. [Fațada locală](../../atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java) păstrează politica proiectului și identificatorii și pozițiile sursă ale diagnosticelor.

| Responsabil | Contract |
|---|---|
| Biblioteca comună | Parsare portabilă, reguli de documentație, fapte sintactice și verificarea publicației. |
| Fațada locală | Documente obligatorii, ediție, clasificarea livrării și deduplicarea canonică a selecțiilor CLI. |
| Politică locală | Profilul explicit de legendă `BULLET_ONLY`, verificări de livrare/APK/conținut, responsabilități și marcaje tehnice de închidere a feedback-ului. |
| Adaptoare native | Identități originale, controale pentru intrări incorecte sau lipsă, remedieri și descoperirea reală a suitei. |

[Adoptarea nativă](../../atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java) verifică perechea încărcată, compilatorul independent de pregătire și absența implementării comune copiate.
## Diagrame și tabele

- O diagramă răspunde unei întrebări și folosește concepte scurte, cu verbe pe muchii.
- Fluxurile și dependențele noi preferă lectura stânga–dreapta; stările și ordinea temporală folosesc forma potrivită relației.
- Fiecare diagramă Mermaid este urmată imediat de un bloc `<details>` închis, fără `open`; rezumatul explicit începe cu **Legendă** și numește scopul.
- Explică relațiile, proprietatea și limitele dovezii prin bullets `- ` la primul nivel: un punct concis per bullet, cu o continuare indentată numai pentru același punct.
- Păstrează paragrafele, tabelele, exemplele de cod și secțiunile imbricate în afara legendei; trimite la ghidul responsabil sau folosește un bloc de referință separat pentru un inventar lung.
- Aplică acest contract întregului inventar de documente, inclusiv README-urilor de module și indexurilor de livrare. Exemplele Markdown din blocuri de cod rămân exemple, nu diagrame randate.
- Tabelele compară informații paralele; două tabele principale au între ele o explicație sau o secțiune cu alt rol.
- O hartă de dependențe se confruntă cu POM-urile, distingând execuția, testarea și propagarea opțională.

| Diagnostic | Corecția necesară |
|---|---|
| `DOC-DIAG-LEGEND` | Refă blocul colapsat imediat, rezumatul explicit și delimitatorul de închidere. |
| `DOC-DIAG-LEGEND-BULLETS` | Înlocuiește conținutul nestructurat sau gol al legendei cu bullets concise despre responsabilitate și limită. |

[Guvernanța diagramelor](../../atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationDiagramGovernanceTest.java) scanează inventarul live. [Regresiile parserului](../../atf-tests/src/test/java/atf/tests/governance/documentation/diagram/DocumentationLegendRulesUnitTest.java) acoperă combinațiile de sintaxă; [componentele CLI](../../atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java) compară diagnosticele scanării complete și ale selecției pe fișier, fără modificarea sursei.

## Conținut stabil și date variabile

Valorile definite de reguli, limitele API și exemplele didactice generale sunt parte a contractului. Rezultatele curente se păstrează extern; dovezile selectate pentru o livrare intră în [dosarul versiunii](../platform/ATF_AndroidDelivery.md#dosarul-unei-versiuni), separat de ghidurile generice.

- Controalele tehnice active au identitate și ciclu propriu de reconciliere; închiderea feedback-ului păstrează controlul până când criteriul lui este demonstrat.
- Identificatorul unui control YAML recunoscut după schemă este dată tehnică și se păstrează intact.
- Verificarea identificatorilor de proiect protejează proza și celelalte câmpuri; un bloc incomplet sau fără schema controlului nu primește această încadrare.
- Adresa `releases/latest` și destinațiile livrării declarate sunt date tehnice numai în linkuri Markdown: pagina tag-ului, APK-ul și checksum-ul provin din aceeași [identitate tipizată](../../atf-tests/src/main/java/atf/tests/distribution/ApkDownloadTarget.java), selectată prin [politica proiectului](../../config/atf-governance-policy.json). Eticheta vizibilă, alte versiuni ori repository-uri și adresele cu query, fragment sau sufix rămân verificate. Clasificarea nu declară descărcarea, publicarea remote sau integritatea APK-ului.

## Revizie și sincronizare live

[Workflow-ul de documentație](../../.github/workflows/whist-documentation-editions.yml) verifică perechea curentă `main` și `main_RO` la push pe oricare ramură. Compară ambele inventare curente și înregistrarea comună de revizie cu perechea fixată. Publică întâi conținutul românesc și pune aceeași înregistrare de revizie pe ambele ramuri. Un push intermediar poate eșua până ajunge și a doua ramură.

Notele din pagina Release sunt o prezentare pentru utilizator: descărcare și schimbări în bullets, urmate de o legătură către dovezi. [Contractul livrării](../platform/ATF_AndroidDelivery.md#prezentarea-unei-versiuni) definește diferențele confirmate față de versiunea precedentă și rezumatul **Pe scurt** folosit când comparația nu este stabilită.

[Guvernanța prezentării](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) validează acest perimetru separat de ghidurile tehnice. Detaliile testelor și limitele dispozitivelor se păstrează în dosarul de dovezi al versiunii.

1. Citiți sursa, configurația, testul și ghidul responsabil în starea lor curentă.
2. Clasificați informația ca regulă stabilă, propunere, lacună sau rezultat de execuție.
3. Formulați afirmația și limita ei, cu legătura către sursa care o deține.
4. Verificați destinațiile și fragmentele linkurilor, inclusiv după mutări sau consolidări.
5. Comparați din nou fișierele înainte de scriere și păstrați modificările concurente.
6. Executați verificările relevante și identificați rădăcina, inventarul și sursele validate.

Trasabilitatea unei afirmații este `afirmație → sursă live → document responsabil → test sau criteriu → nivel executat`. O cale validă nu dovedește sensul afirmației, iar un test structural nu certifică interacțiunea Android.

## CLI pentru guvernanța documentației

[Lansatorul](../../scripts/run-documentation-governance.ps1) acceptă rădăcina explicită a proiectului și unul sau mai multe documente. Omiterea opțiunii `-File` verifică inventarul complet. API-ul Java și suita folosesc aceeași [implementare a regulilor](../../atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java).

<details>
<summary><strong>Verifică fișierele selectate prin CLI</strong></summary>

```powershell
.\scripts\run-documentation-governance.ps1 -ProjectRoot $ProjectRoot -File @(
    'README.md', 'docs/governance/ATF_Documentation.md'
) -Json
```

</details>

- Căile sunt relative la proiect. Inventarul include README-uri, ghidurile bibliotecilor din `lib` și fișierele Markdown din `docs`. Căile externe, cele necanonice și directoarele generate sunt refuzate la selecția explicită.
- Lansatorul cere JDK 21, dependențele Jackson/SnakeYAML din cache și JAR-urile Governance Kit/Core fixate în `lib/`. `-MavenCache` indică depozitul local, iar `-ScratchRoot` indică un director extern existent pentru compilare. Lansarea folosește cache-ul pentru citire și compilează doar sursele necesare CLI-ului.
- Opțiunea `-Json` păstrează codul, fișierul, linia, constatarea, regula și remedierea. Verdictul este același pe fișier indiferent de selecție. Legăturile locale se validează în contextul întregului proiect.
- Codul de ieșire `0` indică succes, `2` indică abateri documentare și `1` indică o intrare invalidă sau o eroare de execuție. [Probele cu fixture-uri](../../atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java) acoperă paritatea și refuzurile.

Verificarea documentară include structura, linkurile, fragmentele, proza, stilul, diagramele, căile și regulile editoriale locale de conținut și feedback. [Suita de guvernanță](README.md#rulare-izolată) verifică și afirmațiile care depind de surse, inventarul modulelor și livrarea.

## Verificare și evaluare editorială

[Suita locală](README.md) verifică structura, proza, stilul, diagramele, linkurile și perimetrul surselor. Linkurile locale trebuie să se rezolve în checkout, inclusiv după rezolvarea unei căi simbolice. Referințele către alte proiecte folosesc URL-uri stabile.

Pentru afirmații verificabile, folosiți un tabel în ghidul responsabil și confruntați valorile cu implementarea directă. Păstrați un caz corect și mutații controlate pentru valori, rânduri lipsă sau duplicate. [Colecția de documentație](../testing/execution/ATF_Collections.md) confruntă [tabelul de scor Whist](../game/README.md#scor-și-serii) cu motorul.

- Comparați fiecare ghid tradus cu ajutorul din aplicație în limba sa.
- Confruntați regulile motorului cu date și așteptări independente de text.
- Introduceți o schimbare controlată de sens și cereți diagnosticul la nivel de afirmație.

| Criteriu editorial | Punctaj maxim |
|---|---:|
| Fidelitate față de cod și limite | 20 |
| Responsabilitate unică și contract | 20 |
| Navigare și durabilitatea linkurilor | 20 |
| Claritate și densitate utilă | 20 |
| Verificabilitate | 20 |

Aceeași grilă se aplică întregului set revizuit. Nota și justificarea se păstrează în auditul extern; trecerea verificărilor automate nu produce automat nota maximă sau închiderea unui criteriu de produs.

[Indexul documentației](../README.md) · [Schimbarea testelor](ATF_TestChanges.md) · [Responsabilități și lacune](../feedback/README.md)

## Note despre sursa bibliotecilor

Cele șase ghiduri din `lib` pot încheia cu o singură notă marcată către sursa canonică a bibliotecii.
Linkul oferă navigare; POM-ul, proveniența și testele locale stabilesc versiunea
consumată și acceptanța. Celelalte referințe la proiecte rămân supuse politicii
documentației.
