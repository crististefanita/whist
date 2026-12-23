# Guvernanța calității ATF

## Pe scurt

Guvernanța transformă principiile de structură în verificări executabile locale. Suita inspectează sursele, documentele și contractele bibliotecilor consumate, fără dispozitiv, turneu sau acces la servicii externe.

## Ghiduri complementare

- [Bune practici documentare](ATF_Documentation.md): organizare, redactare, legende, navigare și revizie live.
- Compară intrările README-first, proprietarii, descoperirea și proba executabilă între repo-urile ATF. [Distributed Executable Knowledge Architecture](ATF_ExecutableKnowledge.md)
- [Schimbarea testelor](ATF_TestChanges.md): așteptări independente, control negativ și transferul responsabilității.
- [Responsabilitățile pachetelor](source/ATF_Packages.md): structura motorului, aplicației și testelor, coeziune și limite de dependență.

- [Analiză statică nativă](source/ATF_StaticAnalysis.md): unelte fixate, domeniul main/test, limitele bytecode-ului și revizia observațiilor originale.
- [Acoperirea testelor Java](source/ATF_TestCoverage.md) explică selecția cohortelor JaCoCo, comparația contoarelor și păstrarea comportamentului testat la schimbarea nivelului.

## Perimetru și responsabilități

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    POLICY["Politică explicită"] -->|delimitează| INVENTORY["Inventar de surse"]
    INVENTORY -->|alimentează| GUARDS["Verificări"]
    DOCS["Documente curente"] -->|alimentează| GUARDS
    GUARDS -->|localizează| FINDING["Abatere explicabilă"]
    FINDING -->|cere| REVIEW["Corecție și revizie"]
```

<details>
<summary><strong>Legendă: un rezultat are un perimetru</strong></summary>

- Inventarul include rădăcinile Maven declarate și rădăcinile JVM suplimentare din politică.
- Validatoarele documentare inspectează toate README-urile și fișierele Markdown din docs, excluzând directoarele generate.

</details>

[Suita locală](../../atf-tests/src/test/java/atf/tests/governance/AtfQualityGovernanceSuite.java) și [politica](../../config/atf-governance-policy.json) definesc contractul executabil. Adaptarea păstrează regulile reutilizabile ale verificatoarelor comune; ipotezele despre modulele altor aplicații nu sunt importate.

| Inventar | Invariantă |
|---|---|
| Maven | Rădăcina declarată și POM-ul responsabil sunt păstrate împreună, inclusiv pentru module imbricate; metadatele nu sunt reconstruite din primele segmente ale căii. |
| Rădăcini suplimentare | Modulul și calea sunt explicite, iar `test` este boolean; rădăcina rămâne în modulul său. |
| Proprietate | Un fișier are un singur responsabil și un singur set de surse; suprapunerile sunt refuzate, fără deduplicare care ar ascunde ambiguitatea. |

[Contractele inventarului](../../atf-tests/src/test/java/atf/tests/governance/support/SourceInventoryContractTest.java) verifică atât sursa validă, cât și configurațiile care ar pierde identitatea sau ar schimba proprietarul.

## Inventar JVM prin CLI

Porniți [inventarul JVM](../../scripts/run-jvm-inventory.ps1) din checkout-ul care furnizează unealta. Parametrul `-ProjectRoot` indică proiectul inspectat. `-ScratchRoot` indică un director existent în afara ambelor checkout-uri.

Sunt necesare PowerShell 7, JDK 21 și cache-ul local Jackson.

<details>
<summary><strong>Exportă inventarul JVM</strong></summary>

```powershell
.\scripts\run-jvm-inventory.ps1 -ProjectRoot $checkout -ScratchRoot $scratch
```

</details>

| Intrare sau verdict | Contract |
|---|---|
| Maven | `mavenModules` coincide cu modulele reactorului și cu POM-urile descoperite. O rădăcină implicită absentă poate fi omisă. O rădăcină configurată explicit trebuie să existe. |
| Gradle și alte seturi | `additionalSourceRoots` declară modulul, calea relativă canonică și rolul `test`. Rădăcinile din afara modulului și suprapunerile sunt refuzate inclusiv când directoarele sunt goale. |
| Excepții | `reviewedPackages` cere inventarul exact, motivul și acțiunea. `productionBoundaryAdapters` cere fișierul de producție exact, motivul și referințele interzise permise care încă există. |
| Ieșire `0` sau `2` | JSON cu versiune de schemă, module, rădăcini, roluri, număr de fișiere și pachete, excepții declarate și diagnostice. `0` indică succes, iar `2` indică abateri în inventarul complet. |
| Ieșire `1` | Intrarea sau perimetrul sunt invalide. Detaliul este scris pe stderr. |

CLI-ul și suita aplică aceleași reguli de cale a pachetului, importuri, spațiere a metodelor, coeziune și dependențe. [Probele de componentă](../../atf-tests/src/test/java/atf/tests/governance/support/JvmInventoryCliComponentTest.java) verifică inventarul și diagnosticele pe un proiect separat. Compilarea reactorului, stratificarea testelor și guvernanța documentară au verificări proprii.

## Reguli executabile

| Zonă | Contract | Limită |
|---|---|---|
| Reactor | Modulele sursă coincid cu politica; bibliotecile comune rămân binare | Nu copiem implementarea sau infrastructura de regresie a producătorului. |
| Pachete | Declarația corespunde căii; coeziunea se verifică separat pe modul și set de surse | Numărul de fișiere nu măsoară singur calitatea semantică. |
| Coeziune | Maximum opt fișiere Java pe pachet; inventarul curent nu folosește derogări | O acumulare de responsabilități cere separare, fără mărirea pragului. |
| Importuri | Fără importuri duplicate; comentariile și șirurile nu devin cod | Verificarea lexicală folosește parserul comun. |
| Spațierea metodelor | Cel puțin o linie goală separă metodele și constructorii adiacenți, înaintea comentariilor sau adnotărilor | Parserul sintactic acoperă fiecare rădăcină Java declarată; matricile unitare și componentele auditabile resping separatorii lipsă și sintaxa invalidă. |
| Dependențe | Motorul nu cunoaște Android, ATF sau JUnit; infrastructura respectă direcțiile declarate | Test Kit deține integrarea JUnit locală; implementarea consolei și probele sale native sunt consumate prin livrarea binară. |
| Niveluri | O clasă executabilă Maven are un singur nivel; tabelul ghidului corespunde codului | Clasele ajutătoare și modulele Gradle au politici explicite. |
| Documentație | Structură, proză, stil, diagrame, legende, linkuri, fragmente și căi relocabile | Formularea în română și corectitudinea conceptuală cer și revizie editorială. |

Politica nu permite mărirea automată a pragului sau generarea derogărilor pentru a obține succes. Probele negative verifică și mecanismul generic al excepțiilor: identitate exactă a fișierelor, motiv și acțiune de separare; o excepție devenită inutilă este respinsă. Aceste probe sintetice nu introduc derogări în proiect.

## Declarațiile testelor

[Parserul sintactic](../../atf-tests/src/test/java/atf/tests/governance/source/JavaTestDeclarations.java) folosește JDK-ul activ, în memorie, fără generare de clase sau procesarea adnotărilor. [Regulile nivelurilor](../../atf-tests/src/test/java/atf/tests/governance/source/TestLayerRules.java) consumă această structură și păstrează separat rezolvarea adnotărilor compuse.

O inspecție deține și închide propriul manager de fișiere JDK. Inspecțiile șirurilor folosesc sarcini și diagnostice independente; loturile explicite de fișiere împart o singură sarcină exclusiv sintactică. O eroare de sintaxă respinge inspecția fără să contamineze o sarcină ulterioară, iar un parser închis nu poate fi reutilizat.

| Frontieră | Contract |
|---|---|
| Declarație | Poziția adnotării față de modificatori, forma calificată și spațierea nu schimbă proprietarul. |
| Execuție declarată | Metodele tipului și containerele `@Nested` identifică execuția; o clasă interioară folosită ca fixture nu etichetează automat exteriorul. |
| Graf de adnotări | Importuri explicite sau cu wildcard, declarații reale și cicluri delimitate; ambiguitățile sunt refuzate. |
| Surse invalide | O eroare de sintaxă produce diagnostic cu linie și coloană, fără inventar gol acceptat. |
| Limită | Inspecția nu încarcă tipurile aplicației, nu execută JUnit și nu substituie compilarea sau rezolvarea completă a moștenirii. |

[Componentele sintaxei](../../atf-tests/src/test/java/atf/tests/governance/source/TestLayerSyntaxTest.java) verifică refuzurile și vecinii valizi, inclusiv exemple Java în șiruri care nu trebuie tratate ca declarații.

### Măsurarea pereche a costului parserului

[Sonda de cost](../../atf-tests/src/test/java/atf/tests/governance/source/ParserCostProbe.java), exclusiv pentru teste, compară parserul de producție cu căile implicite JDK pe același inventar Maven Java înghețat. Ambele se opresc la parsarea sintaxei, fără analiza tipurilor sau încărcarea claselor aplicației.

| Frontieră | Contractul măsurării |
|---|---|
| Intrări | Citiți sursele UTF-8 o singură dată, păstrați căile și amprentați inventarul complet ordonat. |
| Proprietate | Un JVM de măsurare temporar are limită explicită de heap, număr declarat de procesoare și termen de proces; fiecare încercare deține un manager de fișiere și fiecare sursă primește o sarcină de parsare și diagnostice noi. Resursele compilatorului nu rămân în proprietarul funcțional. |
| Referință | Ambele moduri dezactivează procesarea adnotărilor; producția folosește căi goale pentru clase și procesoare, iar referința folosește căile implicite JDK. |
| Ordine | Încălziți ambele moduri, apoi alternați ordinea perechilor măsurate. |
| Cost | Păstrați timpul brut al parsării separat de totalul deținerii, normalizării AST și amprentării; înregistrați JDK, VM, sistemul de operare și numărul de procesoare. |
| Corectitudine | Cereți același număr de surse și aceleași amprente AST normalizate în fiecare încercare; refuzați intrările goale, duplicate sau incorecte sintactic. |

Duratele observate rămân în auditul extern. Izolarea configurației este o graniță de corectitudine; accelerarea cere dovezi măsurate și nu se deduce niciodată doar din opțiuni.

## Rulare izolată

Pentru un fișier sau pentru inventarul documentar complet, folosiți [CLI-ul de documentație](ATF_Documentation.md#cli-pentru-guvernanța-documentației). Acesta testează aceleași reguli editoriale ca suita.

Pentru verificarea dovezilor publicate, folosiți un checkout Git cu obiectele commiturilor indicate în notele de release. Suita citește acele obiecte local, iar un obiect lipsă produce eroare.

Din rădăcina proiectului:

<details>
<summary><strong>Rulează guvernanța în izolare</strong></summary>

```powershell
.\scripts\run-atf-governance.ps1
```

</details>

Lansatorul compilează și verifică aceeași copie temporară. [Preflight-ul de calificare](../testing/execution/ATF_QualificationExecution.md#snapshot-și-preflight-înainte-de-maven) confruntă artefactele și fixează separat sursele și dosarul de release. Schimbările din checkout sau copie invalidează rezultatul.

Fiecare rulare instalează bibliotecile din `lib` în depozitul Maven privat. Când cache-ul comun este configurat, Maven citește dependențele externe direct din depozitul suplimentar, în regim doar pentru citire. `-MavenCache` alege explicit cache-ul. [Configurarea cache-ului](../../scripts/README.md#precondiții-după-intrare)

Pentru o copie de lucru deja pregătită, cu bibliotecile și modulele necesare:

<details>
<summary><strong>Rulează suita de calitate dintr-un checkout pregătit</strong></summary>

```powershell
mvn -B '-Dmaven.repo.local=<depozit-Maven-propriu>' -pl atf-tests -am '-Dtest=AtfQualityGovernanceSuite' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

</details>

`atf.governance.root` selectează copia verificată. Proprietatea `atf.governance.gitRoot` indică checkout-ul folosit pentru [diff-ul testelor](ATF_TestChanges.md#verificarea-diff-ului-git) și pentru obiectele istorice ale dovezilor publicate.

## Dovezi și limite

- Rezultatul nativ păstrează clasa, regula și abaterea localizată.
- Probele negative verifică detectarea unui defect injectat și acceptarea documentului sănătos vecin.
- Inventarul surselor nu ignoră un pachet valid numit `target` din interiorul unei rădăcini compilate.
- [Igiena rădăcinii](../../atf-tests/src/test/java/atf/tests/governance/source/workspace/WorkspaceHygieneGovernanceTest.java) refuză directoare nerecunoscute, căi temporare locale aplatizate și fișiere compilate rătăcite. Verificarea este numai cititoare; curățarea cere inventar și ținte rezolvate în perimetrul numit.
- [Strategia unică](../../atf-tests/src/test/java/atf/tests/governance/documentation/strategy/TestingStrategyGovernanceTest.java) păstrează un proprietar normativ, ghiduri generice fără rezultate și un catalog explicativ pentru fiecare rădăcină de teste declarată.
- Verificarea documentară nu certifică algoritmul jocului, randarea Android sau compatibilitatea tuturor bibliotecilor.
- [Fluxul de integrare a bibliotecilor](../platform/README.md#library-integration) deține calificarea binarelor.
- Deficiențele semantice și datoria de separare rămân vizibile în [feedback](../feedback/ATF_Governance.md).
- [Retenția dovezilor release-ului](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java) refuză PNG-uri identice deja încorporate. Prezența octeților nu certifică viewerul, autonomia corpurilor Android sau integritatea APK-ului; acestea au controale distincte.
- [Integritatea livrării](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java) confruntă APK-ul, checksum-ul, CRC-ul, inventarul hash-urilor și cazurile JUnit reale. Probele negative alterează și fișiere ale căror hash-uri au fost recalculate, pentru a califica separat oracolul semantic. [Contractul și limitele](../platform/ATF_AndroidDelivery.md#integritatea-fișierelor-și-rezultatelor) disting observarea octeților de execuție, semnătură și proveniență.

[Arhitectura testării](../testing/execution/ATF_Architecture.md) · [Documentație](ATF_Documentation.md) · [Schimbarea testelor](ATF_TestChanges.md)

## Revizia semantică

Verificările structurale trebuie completate prin controale ale afirmațiilor factuale care au proprietar executabil. Revizia semantică rămâne obligatorie pentru reguli, compatibilitate și limitele descrise în mai multe rezumate.

- [Responsabilitățile pachetelor](source/ATF_Packages.md) cer starea, dependențele și invarianta fiecărui mecanism; mutarea unui fișier nu demonstrează singură coeziunea.
- [Bunele practici documentare](ATF_Documentation.md) dețin grila editorială și separarea rezultatului extern de contract.
- [Registrul de guvernanță](../feedback/ATF_Governance.md) listează dovezile care mai sunt necesare pentru acceptanță.

[Limba implementării](source/ATF_SourceLanguage.md) guvernează explicațiile din surse în engleză, independent de datele localizate ale jocului și edițiile documentare.

[Propuneri de schimbare a testelor](ATF_TestChangeProposals.md) și [controale revizuite ale schimbării testelor](ATF_TestChangesBaseline.md).
