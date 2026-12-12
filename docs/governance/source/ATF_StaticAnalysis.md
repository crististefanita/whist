# Analiză statică și calitate revizuită a codului

## Pe scurt

Analizoarele native furnizează observații asupra surselor și bytecode-ului. Guvernanța protejează identitatea, domeniul intrărilor și integritatea dovezilor; o constatare este un candidat pentru revizie, nu un test executat sau un verdict automat de defect.

## Unelte și responsabilități

| Unealtă | Contract întreținut | Limita dovezii |
|---|---|---|
| Checkstyle | Plugin 3.6.0, motor 14.5.0; opt verificări explicite, producție și teste | Importuri cu wildcard, redundante și neutilizate; instrucțiuni multiple, acolade, instrucțiuni goale, fall-through și perechea equals/hashCode. |
| PMD | Plugin 3.28.0; bune practici, proiectare, cod predispus la erori, concurență și performanță | Observațiile asupra surselor păstrează regula, poziția și explicația. Valoarea implicită neconfigurată pentru cuplare este înlocuită cu aceeași regulă configurată pentru utilitarele de calitate. |
| CPD | Pluginul PMD fixat; 100 de tokenuri, identificatorii și literalii sunt păstrați | Pozițiile duplicărilor necesită revizie: algoritmii independenți, oracolele de test și fixture-urile pot repeta intenționat cod. |
| SpotBugs | Plugin 4.10.5.0; efort Max, prag Low, bytecode de producție și test | Erorile de rezolvare a claselor și de procesare fac analiza incompletă. |
| ArchUnit | 1.5.1 | Clasele de producție compilate respectă aceleași limite între spații de nume ca guvernanța surselor. O regresie executată pe clase compilate protejează regula. |

[Profilul părinte](../../../pom.xml) declară producătorii nativi. [Admiterea politicii](../../../atf-tests/src/main/java/atf/tests/quality/StaticQualityPolicy.java) respinge versiunile schimbate, lipsa domeniului testelor, erorile de procesare ascunse și excluderile nerevizuite. Guvernanța obișnuită verifică acest contract; generarea rapoartelor este selectată explicit.

## Decodor comun și politica Whist

Biblioteca de guvernanță selectată decodează schemele analizatoarelor native, versiunile, erorile producătorilor, localizările constatărilor și aparițiile duplicate. Whist păstrează regulile revizuite pentru inventarul înscris și prezentare.

- Checkstyle și CPD trebuie să includă exact inventarul de surse admis; SpotBugs trebuie să includă exact rădăcinile de bytecode declarate.
- SpotBugs păstrează localizarea la nivel de clasă cu linia zero. CPD păstrează fiecare apariție originală și pragul minim de 100 de tokeni.
- Diagnosticele locale păstrează identitatea `QUALITY-*` și ghidul responsabil. Constatările rămân observații; producătorii incompleți nu pot califica analiza.

Implementările locale validează încă eligibilitatea Maven build-helper și decodează inventarul compilatorului Gradle. Acestea reutilizează XML-ul securizat comun, inventarul surselor și admiterea căilor canonice; mapările specifice ale seturilor de surse rămân politica Whist.

### Verificarea configurației comune

Responsabilul Governance Kit publică regulile Checkstyle și PMD în pachetul de unelte.

- Whist folosește `atf.tests.quality` drept pachet PMD.
- Verificarea indică fișierul și prima linie diferită din `config/quality`. Revizuiți diferența înainte să rulați analizoarele.

<details>
<summary><strong>Verifică profilul din rădăcina Whist</strong></summary>

Verificați arhiva `atf-governance-kit-1.0.0-g2-t4-tools.zip` cu SHA-256 `1d5bd6d084ecccc89728392f58061c895123a89d5ea63be3b8b9cc1d5839bb25`. Extrageți-o într-un director extern și indicați acel director prin `ATF_GOVERNANCE_TOOLKIT`.

```powershell
node (Join-Path $env:ATF_GOVERNANCE_TOOLKIT 'tools/quality/rulesets.mjs') check config/quality atf.tests.quality
```

Controlul de calificare a schimbat doar pachetul PMD. Comparatorul a identificat `pmd.xml` și a acceptat din nou configurația după restaurare.

</details>

## De la sursă la reparație

```mermaid
flowchart LR
    SOURCE["Inventarul surselor înghețate"] -->|compilează o dată| JVM["Bytecode deținut"]
    SOURCE -->|analizează| TOOLS["Checkstyle / PMD / CPD"]
    JVM -->|analizează| BUGS["SpotBugs / ArchUnit"]
    TOOLS -->|păstrează| REPORT["Rapoarte native originale"]
    BUGS -->|păstrează| REPORT
    REPORT -->|fundamentează| REVIEW["Revizie și reparație delimitată"]
    REVIEW -->|verifică| TEST["Cazuri unitare/de componentă afectate"]
```

<details>
<summary><strong>Legendă — observații și teste executate</strong></summary>

- XML-ul nativ rămâne dovada originală a analizorului, cu invocarea, identitatea intrărilor și diagnosticele de procesare.
- Componentele exercită contractele invalide și reparate în Extent fără poze; matricile unitare rămân în afara Extent.
- O reparație necesită o regresie relevantă și o observație nouă pentru sursa schimbată; rezultatele anterioare își păstrează identitatea originală.
- Numerele și prioritățile ajută revizia; nu sunt un procent de calitate și nu înlocuiesc înțelegerea codului.

</details>

## Domeniu și limite

- Auditul întreținut compilează și analizează sursele Maven de producție/test, inclusiv rădăcinile motorului, AI-ului și browserului conectate explicit prin build-helper.
- Adaptorul înregistrează căile originale și rolurile Maven main/test fără să schimbe proprietatea canonică a surselor; ArchUnit inspectează ieșirile de producție compilate.
- Guvernatorul Java extins verifică fiecare rădăcină Maven și Gradle declarată.
- Adaptorul Gradle admite seturile de surse JVM de producție, de test, de fixture-uri și personalizate. Inventariază variantele Android de producție și clasele testelor locale, instrumentate și de randare raster pe gazdă din sarcinile lor de compilare. Contractele Playwright pentru browser sunt compilate prin adaptorul Maven.
- Variantele Android debug și release au domenii separate pentru bytecode unde compilează clase cu același nume. SpotBugs păstrează întâi dependențele compilatorului Android, apoi adaugă runtime-ul JDK selectat și înregistrează amprentele furnizorului și ale imaginii de module.
- Inventarul Gradle înregistrează sursele Java întreținute în proiect, intrările generate ale compilatorului și directoarele de clase împreună cu identitatea sarcinii. Punctele de intrare TeaVM independente își păstrează propriul perimetru de build.
- Rapoartele lipsă sau expirate, fișierele străine, inventarele contradictorii, clasele lipsă și eșecurile producătorilor fac analiza incompletă.
- Execuția completă poate păstra constatări. Un defect revizuit sau un tipar justificat păstrează regula nativă, poziția, raționamentul și responsabilul.
- Suprimarea globală, excluderile ascunse și ștergerea așteptărilor independente nu sunt reparații.

## Comanda auditului izolat

Folosiți PowerShell 7, JDK 21, Maven și Git. Alegeți un dosar extern nou pentru rulare și un depozit Maven extern dedicat rulărilor de calitate cooperante. Căile sunt configurate de apelant, nu constante ale proiectului.

<details>
<summary><strong>Rulează auditul Maven izolat</strong></summary>

```powershell
.\scripts\run-code-quality.ps1 -RunRoot $auditRun -MavenRepository $qualityCache
```

</details>

- [Lansatorul](../../../scripts/run-code-quality.ps1) capturează intrările sursă fără material privat de semnare, compilează o dată, rulează componentele focalizate de calitate și generează rapoarte native.
- [Adaptorul de proces](../../../scripts/AtfCodeQualityProcess.ps1) deține fiecare JVM Maven, transportul argumentelor UTF-8, fișierele temporare externe, jurnalele, bugetul heap și termenul-limită; nu setează variabile globale de injectare JVM.
- Un blocaj cooperant al cache-ului împiedică producătorii de calitate concurenți să înlocuiască dependențele aceluiași snapshot.

| Artefact | Interpretare |
|---|---|
| `source-inputs.json` | Căile exacte ale intrărilor înghețate și valorile SHA-256, separate de ieșirile generate. |
| `quality-audit.json` | Commitul sursei, domeniul declarat, rezultatele producătorilor și hash-urile rapoartelor native; execuția incompletă rămâne explicită. |
| Invocare și jurnale per etapă | Obiectivele exacte, heap-ul, termenul-limită, codul de ieșire și durata. |
| `native/` | XML original per modul și admitere independentă; constatările nu sunt transformate în cazuri JUnit. |
| `components/` | Dovezi Extent pentru componentele executate de guvernanță a calității. |

Cititorul nativ verifică inventarele complete Checkstyle și CPD, bytecode-ul SpotBugs main/test și totalurile, diagnosticele de procesare și limitele identității surselor. PMD listează fișierele cu constatări, nu intrările curate; domeniul său se bazează pe configurația admisă, inventarul surselor înghețate și producătorul încheiat. Versiunile uneltelor/pluginurilor și artefactele rezolvate trebuie păstrate pentru revizie; un proces reușit cu dovezi lipsă este insuficient.

## Auditul Gradle fără dispozitiv

Configurați Android SDK pentru platforma declarată, un director extern de utilizator Gradle și un cache Maven care conține dependențele Java cu versiuni fixate ale cititorului. Folosiți un director extern nou pentru rulare.

<details>
<summary><strong>Rulează auditul Gradle fără dispozitiv</strong></summary>

```powershell
.\scripts\run-gradle-code-quality.ps1 -RunRoot $auditRun -GradleUserHome $gradleCache -MavenRepository $qualityCache -AndroidSdk $androidSdk
```

</details>

- [Lansatorul Gradle](../../../scripts/run-gradle-code-quality.ps1) fixează același inventar de surse și rulează sarcinile de compilare ale modulelor prin wrapperul cu versiune fixată.
- Graful de sarcini admite compilarea și cerințele ei. Respinge execuția testelor, împachetarea APK, instalarea și semnarea.
- Inventarul compilatorului, classpath-ul uneltelor, XML-ul nativ și confirmările de admitere rămân lângă metadatele rulării. Păstrați octeții rapoartelor împreună cu identitățile surselor, bytecode-ului și dependențelor.
- Configurează limita per proces cu `-PhaseTimeoutSeconds`. Alocă timp suplimentar pentru pornirea fără cache a Gradle și compilarea pe mașini cu resurse reduse.
- Folosiți [acoperirea testelor](../ATF_TestCoverage.md) pentru a verifica nivelul de testare care execută o decizie și aserțiunile care o protejează.

## Revizie și întreținere

1. Stabiliți execuția nativă și domeniul exact al surselor/intrărilor.
2. Prioritizați corectitudinea, proprietatea resurselor și concurența înaintea schimbărilor ample de stil.
3. Păstrați distincte implementările independente ale algoritmilor și așteptările testelor când revizuiți duplicarea.
4. Reparați cel mai mic defect confirmat. Testați unitar snapshoturile imuabile și proprietatea datelor apelantului. Păstrați în componente izolarea între fire, reluările fixture-urilor și reconstrucția fragmentelor.
5. Comparați XML-ul nativ original cu cel reparat folosind aceeași versiune a uneltei și domenii echivalente de surse și compilare. Documentați cazurile care justifică observațiile păstrate.
6. Refolosiți verificările anterioare pentru sursele, configurația și dependențele neafectate.
7. Promovați regulile stabile în acest ghid și eliminați criteriile de feedback demonstrate ca încheiate.

[Indexul guvernanței](../README.md) · [Responsabilitățile pachetelor](ATF_Packages.md) · [Strategia de testare](../../testing/ATF_TestingGuide.md)
