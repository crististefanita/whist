# Whist Lab

## Pe scurt

Whist Lab este un joc local de levate pentru 3–6 jucători și un laborator pentru verificarea regulilor, interfețelor și politicilor sale de joc. Edițiile Android și browser folosesc același motor Java; proiectul păstrează corectitudinea jocului, comportamentul randat și calificarea livrării ca responsabilități de verificare distincte.

O mutare pornește de la mâna jucătorului și de la cărțile deja jucate public. Jucătorul urmează culoarea dacă poate. Motorul stabilește câștigătorul levatei și cine deschide următoarea levată. [Regulile jocului](docs/game/README.md) · [Dovezi pentru o levată](docs/testing/ATF_TestingGuide.md#one-trick-proof)

## Jocul

- **[Descarcă APK 0.26.0](https://github.com/crististefanita/whist/releases/download/v0.26.0/WhistLab-0.26.0.apk)**
- **[Joacă pe iPhone, Android sau desktop](https://crististefanita.github.io/whist/)**

## Harta modulelor

### Un joc, două interfețe active

Motorul jocului deține jocul legal și starea. Trei module de prezentare separă contractele portabile de randarea Android și browser. Proiecțiile specifice rămân la joc; calculele comune nu fac singure pixelii desenați identici.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    GAME["Adaptor joc"]
    CORE["card-table-core"]
    ANDROID["Adaptor Android"]
    WEB["Adaptor Web"]
    APK["APK"]
    BROWSER["Browser"]
    GAME -->|furnizează| CORE
    CORE -->|definește| ANDROID
    CORE -->|definește| WEB
    ANDROID -->|randează| APK
    WEB -->|randează| BROWSER
    WEB -->|include| IOS["iOS local"]
```

<details>
<summary><strong>Legendă — comenzi, stare și afișare</strong></summary>

- Fluxul descrie responsabilități la execuție, fără a reprezenta dependențe de build.
- Motorul validează comenzile și expune starea; adaptoarele dețin interacțiunea cu ecranul și măsurătorile de platformă.
- Android folosește interfața nativă a mesei.
- Browserul rulează printr-un server JVM local sau un Web Worker TeaVM; iOS local include interfața statică și motorul complet în WKWebView, fără backend de joc.
- Contractele portabile de geometrie și tipografie cer verificări randate separate pentru fonturi, insets și ținte tactile. [Contractul Android–Web](atf-ui-browser/README.md#what-android-and-web-share)

</details>

<details>
<summary><strong>Instalare și stocare locală</strong></summary>

- Android instalează APK-ul de mai sus.
- Pe iPhone sau iPad, deschide legătura Web în Safari și folosește **Partajare → Adaugă pe ecranul principal** (activează **Deschide ca aplicație Web** dacă este disponibil).
- Deschide aplicația Web instalată o dată online pentru a pregăti jocul offline; profilul și partida rămân în stocarea locală a site-ului. [Instalare și stocare](atf-ui-browser/README.md#instalare-pe-iphone-android-sau-desktop)

</details>

### Module pe scurt — responsabilități

| Zonă | Module sau căi sursă | Responsabilitate |
|---|---|---|
| Reguli și politici | `game-core`, `whist-presentation`, `ai-lab`, `card-table-names` | Comenzi legale, punctaj, proiecții Whist și evaluarea offline a politicilor. |
| Prezentare comună | `card-table-core`, `card-table-android` (`whist-lab-app/atf-card-table-ui/`), `card-table-web` (`atf-ui-browser/`) | Contracte portabile pentru masă, cu adaptoare de randare Android și Web. |
| Aplicații | `app`, `ios/` | Clientul Android și o gazdă locală iOS WebKit; rendererul browserului și interfața inclusă în iOS provin din `card-table-web`. |
| Verificare | `atf-validation`, `atf-test-android`, `test-audit`, `atf-tests` | Validarea regulilor, scenarii Android, dovezi pentru componente și guvernanța proiectului. |
| Livrare | `release-tools`, `scripts/`, `release/` | Calificare RAG, orchestrarea buildului și dosarul livrării curente. |

Aplicația iOS locală reutilizează interfața de browser inclusă; `ios-bridge` susține teste independente de referință ale motorului tradus. Calificarea release-ului iOS rămâne suspendată, iar paritatea funcțională și vizuală Android–iOS nu este demonstrată. [Scopul iOS](docs/platform/ATF_iOSDelivery.md)

### Motorul și platformele

Această hartă evidențiază dependențele aplicațiilor față de motor și rendererul inclus în iOS. Traseul browserului este descris mai sus; puntea iOS experimentală rămâne vizibilă deoarece este declarată în buildul Gradle implicit.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    app["Android app"]
    card_table_android["card-table-android"]
    ios["iOS · WebKit local"]
    card_table_web["Bundle UI comun"]
    ios_bridge["ios-bridge"]
    game_core["game-core"]
    whist_presentation["Proiecție Whist"]
    card_table_names["card-table-names"]
    app -->|folosește| card_table_android
    app -->|folosește| game_core
    app -->|folosește| whist_presentation
    ios -->|folosește| card_table_web
    ios_bridge -->|expune| game_core
    game_core -->|folosește| card_table_names
    classDef parked fill:#f5f5f5,stroke:#777,stroke-dasharray:4 3
    class ios,ios_bridge parked
```

<details>
<summary><strong>Legendă — direcția dependențelor și scopul release-ului</strong></summary>

- Săgețile pleacă de la consumator spre dependență.
- Inventarul modulelor și configurațiile dependențelor de mai jos sunt verificate față de POM-uri și fișierele Gradle.
- `game-core` deține regulile, calculul scorului și deciziile AI.
- O politică de joc primește mâna proprie și informațiile publice ale mesei; evaluarea offline aparține `ai-lab`.
- Android deține ecranele, preferințele și checkpointurile. iOS include aceeași interfață comună completă și același motor folosite de adaptorul static de browser.
- Puntea Java susține testele de referință; randarea nativă, persistența și distribuția semnată păstrează criterii separate de acceptanță. [Scopul platformei](docs/platform/ATF_iOSDelivery.md)

</details>

| Zonă | Responsabil și ghid |
|---|---|
| Reguli și politici | [game-core](whist-lab-app/game-core/README.md) · [card-table-names](whist-lab-app/card-table-names/README.md) · [ai-lab](whist-lab-app/ai-lab/README.md) |
| Interfețe și adaptoare locale | [Android](whist-lab-app/app/src/main/java/ro/whistlab/app/README.md) · [Core](whist-lab-app/card-table-core/README.md) · [Adaptor Android pentru masă](whist-lab-app/atf-card-table-ui/README.md) · [Web](atf-ui-browser/README.md) · [iOS local](ios/README.md) |
| Validare și scenarii pe dispozitiv | [atf-validation](atf-validation/README.md) · [atf-test-android](atf-test-android/README.md) |
| Verificare și audit | [atf-tests](atf-tests/README.md) · [test-audit](whist-lab-app/test-audit/README.md) · [Build JVM](whist-lab-app/algorithm-build/README.md) |
| Execuție și livrare | [Scripturi comune](scripts/README.md) · [Unelte de release](release-tools/README.md) · [Catalogul livrărilor](release/README.md) |

<details>
<summary><strong>Declarațiile verificate din Maven și Gradle</strong></summary>

| Build | Module declarate |
|---|---|
| Maven | atf-validation, atf-test-android, release-tools, atf-tests |
| Gradle | app, game-core, whist-presentation, card-table-core, card-table-android, card-table-web, card-table-names, ai-lab, test-audit, ios-bridge |
| Gradle JVM | game-core, ai-lab, card-table-names, test-audit |

Dependențele directe folosesc configurația din modulul consumator.

| Build | Consumator | Configurație | Dependențe directe |
|---|---|---|---|
| Maven | atf-validation | compile | atf-core |
| Maven | atf-validation | test | atf-test-kit |
| Maven | atf-test-android | compile | atf-core, atf-reporting, atf-test-kit |
| Maven | atf-test-android | test | atf-console |
| Maven | release-tools | test | atf-test-kit |
| Maven | atf-tests | compile | atf-test-kit, atf-core, atf-test-android, atf-reporting, atf-governance-kit |
| Maven | atf-tests | test | atf-validation, release-tools |
| Maven | atf-tests | test | atf-console, atf-mock |
| Gradle | app | implementation | game-core, card-table-android, whist-presentation |
| Gradle | app | testImplementation | card-table-core |
| Gradle | card-table-android | api | card-table-core |
| Gradle | card-table-web | api | card-table-core |
| Gradle | card-table-web | implementation | card-table-names |
| Gradle | whist-presentation | api | game-core, card-table-core |
| Gradle | game-core | implementation | card-table-names |
| Gradle | game-core | testImplementation | ai-lab |
| Gradle | ios-bridge | implementation | game-core |
| Gradle | ios-bridge | testImplementation | whist-presentation |
| Gradle | fixture-uri comune | testImplementation | test-audit |

Tabelul Gradle descrie modulele buildului implicit și dependențele directe între ele. Rândul `fixture-uri comune` descrie configurarea partajată a testelor. Maven listează dependențele directe din grupul ATF și folosește `compile` când POM-ul omite scope-ul.

</details>

### De la surse la livrare

Ieșirile buildului și dovezile de acceptanță au responsabili separați. Un rezultat JVM demonstrează contractul exercitat; acceptanța pe dispozitiv sau browser cere propria observație de platformă.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Gradle["Gradle"]
    APK["Android APK"]
    JVM["Componente JVM"]
    Maven["Maven ATF"]
    ReleaseTools["Unelte de release"]
    Platform["Android · Web"]
    Evidence["Aserțiuni"]
    Gate["Calificare"]
    Dossier["Dosar"]
    Gradle -->|împachetează| APK
    Gradle -->|testează| JVM
    Maven -->|verificări| Evidence
    JVM -->|comparații| Evidence
    Maven -->|rulează| ReleaseTools
    APK -->|candidat| Gate
    Platform -->|observații| Evidence
    Evidence -->|acceptanță| Gate
    ReleaseTools -->|recomandă| Gate
    Gate -->|păstrează| Dossier
```

<details>
<summary><strong>Legendă — ce demonstrează calificarea</strong></summary>

- Gradle construiește aplicația Android și rulează verificări JVM.
- Maven adaugă modulele ATF, scenariile Android și guvernanța proiectului; probele de browser urmează ghidul adaptorului lor.
- Extent înregistrează aserțiuni și diagnostice pentru verificările selectate.
- Un rezultat de componentă nu înlocuiește geometria pictată sau comportamentul pe dispozitiv.
- Calificarea RAG asociază verificările selectate cu identitatea sursei și a candidatului.
- Dosarul păstrează proveniența APK, calificarea și verificarea descărcării; este evidența versiunii, fără a deveni o prezentare generală a proiectului. [Contract de calificare](docs/testing/ATF_ReleaseQualification.md)

</details>

## Verificare și ghiduri

Din rădăcina repository-ului, folosește Java 21, PowerShell 7 și Node.js. Colecția rapidă pregătește o rulare izolată și verifică reguli și contexte publice; consultă ghidul colecțiilor înainte de a alege regresii mai largi, verificări pe dispozitiv sau cercetare.

```powershell
.\scripts\run-whist-collection.ps1 -Collection quick
```

<details>
<summary><strong>Stack tehnologic — execuție, raportare și verificare</strong></summary>

| Tehnologie | Responsabilitate în Whist | Declarație canonică |
|---|---|---|
| Java 21 · ținte de bytecode Java 17 | ATF-ul Maven, validarea și uneltele de livrare rulează pe Java 21; modulele Android și Gradle comune țintesc Java 17. | [Compilatorul Maven](pom.xml) · [Modulul UI Android](whist-lab-app/atf-card-table-ui/build.gradle) |
| Maven · Gradle 9.6.1 | Maven deține reactorul ATF; wrapperul Gradle fixat construiește aplicația Android, prezentarea comună și modulele JVM pentru politici. | [Reactorul Maven](pom.xml) · [Wrapperul Gradle](whist-lab-app/gradle/wrapper/gradle-wrapper.properties) |
| Android Gradle Plugin 9.5.0 · Android SDK 36 | Construiește aplicația nativă și componentele reutilizabile ale mesei Android. | [Buildul Gradle](whist-lab-app/build.gradle) · [Aplicația Android](whist-lab-app/app/build.gradle) |
| SwiftUI · WKWebView · Xcode | Găzduiește local interfața comună completă; stocarea și randarea platformei cer acceptanță nativă. | [Proiectul nativ](ios/project.yml) · [Workflow iOS](.github/workflows/ios.yml) |
| TeaVM 0.15.0 | Compilează traseul Java al jocului pentru execuția în browser și inclusă în iOS. | [Dependențele browserului](atf-ui-browser/pages/teavm-dependencies.xml) |
| Web App Manifest · Service Worker | Instalează ediția de browser pe ecranul principal și admite un runtime offline complet, verificat prin hash. | [Ediția Web instalabilă](atf-ui-browser/README.md#instalare-pe-iphone-android-sau-desktop) |
| J2ObjC 3.1 | Traduce motorul pentru teste de conformitate de referință; nu este legat în interfața iOS de producție. | [Pregătirea de referință](ios/scripts/prepare-shared-core.sh) |
| Checkstyle · PMD/CPD · SpotBugs · ArchUnit | Analiză statică nativă și guvernanța dependențelor compilate; constatările necesită revizia sursei. | [Contractul calității](docs/governance/source/ATF_StaticAnalysis.md) · [Profil Maven](pom.xml) |
| JaCoCo | Măsoară execuția instrucțiunilor, liniilor și ramurilor pentru o cohortă selectată de teste. | [Ghidul de acoperire](docs/governance/ATF_TestCoverage.md) · [Profil Maven](pom.xml) |
| JUnit Jupiter 5.11.0 · JUnit 4.13.2 | Teste Maven de guvernanță/scenarii și teste Gradle unitare/de componente. | [Versiunile Maven](pom.xml) · [Fixture-uri de audit Gradle](whist-lab-app/test-audit/build.gradle) |
| ATF Reporting · ExtentReports 5.1.2 | Publică HTML auditabil pentru suitele selectate de componente și platformă. Testele unitare rămân în afara Extent. | [Contractul bibliotecii de raportare](lib/README.Reporting.md) · [test-audit](whist-lab-app/test-audit/README.md) |
| Playwright Java 1.49.0 · Node.js | Interacțiune headless cu browserul, verificări ale site-ului static și unelte offline pentru politici. | [Dependența Playwright](atf-tests/pom.xml) · [Verificări browser](atf-ui-browser/README.md) · [Laboratorul AI](whist-lab-app/ai-lab/README.md) |
| GitHub Actions | Construiește și publică ediția statică din browser din `main`; oferă calificarea componentelor cu sursa fixată și un workflow nativ iOS separat de inginerie. | [Workflow Pages](.github/workflows/whist-pages.yml) · [Calificarea componentelor](.github/workflows/whist-components.yml) · [Inginerie iOS](.github/workflows/ios.yml) |
| PowerShell 7 | Coordonează verificarea izolată, RAG și pregătirea livrării. | [Punctele de intrare ale scripturilor](scripts/README.md) · [Uneltele de release](release-tools/README.md) |

Versiunile rezumă declarațiile curente din build; POM-urile, fișierele Gradle și manifestele legate rămân autoritative.

</details>

### Schimbare, dovezi și întreținere

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Change["Contract<br/>schimbat"]
    Owner["Modul<br/>responsabil"]
    Checks["Verificări<br/>delimitate"]
    Review["Revizuire<br/>dovezi"]
    Guide["Ghid<br/>actual"]
    Feedback["Lacună<br/>activă"]
    Change -->|localizează| Owner
    Owner -->|selectează| Checks
    Checks -->|inspectează| Review
    Review -->|acceptat| Guide
    Review -->|incomplet| Feedback
    Feedback -->|corectează| Owner
```

<details>
<summary><strong>Legendă — guvernanță și documentație durabilă</strong></summary>

- Guvernanța verifică informațiile modulelor, convențiile de cod și teste, structura documentației, linkurile și paritatea edițiilor.
- Testele de comportament și de platformă își demonstrează propriile contracte.
- Selectează colecțiile de cercetare pentru dovezi privind politicile; compară intrări controlate și limite declarate înainte de a interpreta forța de joc.
- Acceptanța livrării rămâne o decizie separată.
- Actualizează ghidul responsabil când o corecție schimbă un contract durabil.
- Păstrează criteriile de acceptanță nerezolvate în feedback și elimină narațiunea rezultatelor încheiate.
- Edițiile EN/RO păstrează căile, comenzile și topologia diagramelor.

</details>

| Întrebare | Ghid |
|---|---|
| Ce verificări trebuie rulate? | [Strategia de testare](docs/testing/README.md) · [Matrice modul × nivel](docs/testing/ATF_TestingGuide.md#matrice-detaliată-modul--nivel-de-testare) · [Colecții](docs/testing/execution/ATF_Collections.md) · [Android](docs/testing/ATF_Android.md) |
| Unde sunt dovezile ultimei livrări? | [Auditul release-ului Android](release/README.md#parcurgerea-auditului) · [Dosarul testelor Web](release/WEB/README.md) |
| Ce protejează codul și documentația? | [Guvernanța calității](docs/governance/README.md) · [Standardul documentației](docs/governance/ATF_Documentation.md) |
| Unde aparțin configurația și căile generate? | [Configurarea proiectului](config/README.md) · [Execuție și reutilizare](docs/testing/execution/ATF_CollectionExecution.md) |
| Cum sunt definite jocul și evaluarea politicilor? | [Reguli](docs/game/README.md) · [Arhitectura AI](docs/ai/README.md) |
| Unde sunt contractele detaliate și lacunele deschise? | [Indexul documentației](docs/README.md) · [Feedback activ](docs/feedback/README.md) |

Contractele dependențelor și proveniența sunt reunite în [indexul local al bibliotecilor](lib/README.md).

## Guvernanță reutilizabilă

[Contractul bibliotecii](docs/governance/ATF_Governance_Library.md) și [ghidul de integrare](lib/README.Governance.md) separă regulile comune de politicile locale. Wrapper-ele JUnit ale proiectului păstrează selecția, fixture-urile negative și cerințele suplimentare.
