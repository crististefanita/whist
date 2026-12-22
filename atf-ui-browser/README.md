# Adaptor browser Card Table

## Pe scurt

Whist folosește motorul Java și contractele portabile ale mesei atât în APK, cât și în browser. Web rulează fie prin serverul JVM local, fie ca site static cu motorul compilat prin TeaVM. Rentz și Hold’em integrează versiuni fixate ale bibliotecii Web prin adaptoare proprii.

**Trasee rapide** · [Contract Android–Web](#ce-folosesc-împreună-android-și-web) · [Rulare Web](#traseele-de-execuție-web) · [JAR și AAR](#bibliotecă-pentru-adaptoare) · [Verificare](../docs/platform/ATF_BrowserPresentation.md#verificare)

## Harta mecanismelor

| Ghid responsabil | Responsabilitate |
|---|---|
| [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md) | Adaptorul browserului aplică politicile comune de masă, tipografie și interacțiune conținutului DOM măsurat. |

<a id="what-android-and-web-share"></a>

## Ce folosesc împreună Android și Web

| Contract comun de prezentare | Responsabilitate |
|---|---|
| Eticheta actorului | Un `actorLabel` opțional, furnizat de consumator, păstrează acțiunea vizibilă a jocului, inclusiv la locul uman. Antetele ascunse sunt excluse înainte de layout. |
| Textul locului | `SeatTypography` furnizează rolurile; textul măsurat se încadrează orizontal fără schimbarea înălțimii rândului. |
| Măsurarea chenarului | Numele și informațiile încadrate în stil nativ păstrează un rând, textul complet și o înălțime intrinsecă stabilă pentru valori necunoscute, cu una sau două cifre. Probele intrinseci resetează toate ancorele, inclusiv ancora inferioară moștenită, înaintea măsurării înălțimii automate. Chenarele pregătite și cele montate folosesc astfel aceeași măsurare. |
| Textul scorului | `ScoreTypography` transmite dimensiuni logice adaptoarelor sp native și rem Web; mărirea accesibilă se aplică o singură dată. |
| Identitatea chenarului | Reafișările pregătite păstrează montate vederea, tabla, antetul, atuul, rândurile compatibile și fețele depuse. O mână delegată neschimbată păstrează evantaiul, nodurile cărților și derularea; mesele incompatibile și mâinile schimbate montează conținut nou. |
| Responsabilitatea intrării | Adaptorul eliberează responsabilul mâinii anterioare înaintea pregătirii vederii și leagă un singur responsabil de evantaiul confirmat. Răspunsurile și ridicările eliberate nu pot desena sau trimite comenzi; anularea obișnuită păstrează utilizabil ascultătorul curent. Acțiunile actuale ale meniului păstrează starea deschisă. |
| Continuitatea levatei | Mesele native atașează controale doar pentru acțiuni vizibile. Stările fără acțiuni sau doar automate nu creează vecini goi ori spațiu flex suplimentar; licitarea reală și mesajele vechi rămân vizibile. |
| Limita componentelor | Probele execută constructorul și adaptoarele livrate. Rasterul nativ și geometria pictată au acceptanță separată pe platformă. |

Cele două interfețe împart regulile jocului și calculele portabile ale mesei. Fiecare adaptor măsoară și desenează cu instrumentele platformei sale.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Android["Interfață Android"]
    Web["Interfață Web"]
    Engine["Motor Whist"]
    Table["Modelul mesei"]
    Android -->|comandă| Engine
    Web -->|comandă| Engine
    Android -->|aplică| Table
    Web -->|aplică| Table
```

<details>
<summary><strong>Legendă privind regulile, geometria și randarea</strong></summary>

- Motorul validează licitațiile și cărțile, decontează scorul și stabilește actorul.
- Adaptoarele publică starea vizibilă a mesei și opțiunile jucătorului.
- Modelul mesei cuprinde geometria, evantaiul, aspectul cărților și temporizarea.
- Android îl aplică prin View-uri, iar Web prin măsurători ale fonturilor și elemente DOM.
- Tipografia și zonele de sistem se măsoară separat.
- Probele cu aceleași intrări verifică formulele, iar comparația APK–browser pe dispozitiv măsoară rezultatul randat. [Componentele de afișare](../docs/testing/components/ATF_DisplayComponents.md)

</details>

<a id="web-execution-paths"></a>

## Traseele de execuție Web

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Page["Masă în browser"]
    Http["Server JVM"]
    Worker["Web Worker"]
    Adapter["Adaptor Whist"]
    Engine["Motor Java"]
    Page -->|trimite prin| Http
    Page -->|trimite prin| Worker
    Http -->|apelează| Adapter
    Worker -->|apelează| Adapter
    Adapter -->|execută în| Engine
```

<details>
<summary><strong>Legendă privind traseul comenzilor și datele locale</strong></summary>

- Serverul JVM rulează jocul în procesul local și servește resursele Web.
- Sesiunea partidei aparține serverului și rămâne asociată filei.
- Site-ul static încarcă adaptorul și motorul transpuse în JavaScript.
- Mesajele către Web Worker rămân pe dispozitiv.
- Transportul local păstrează profilul și checkpointul prin stocarea browserului.
- Diagrama urmărește comanda. Răspunsul întoarce revizia, opțiunile legale și starea publică pe același traseu. [Transportul ediției statice](pages/web/local-transport.mjs)

</details>

| Strat | Responsabilitate |
|---|---|
| [Contractul jocului](src/main/java/ro/cardtable/browser/BrowserGame.java) | Publică locurile, cărțile permise, comenzile legale și punctajele. Validarea rămâne în motorul fiecărui joc. |
| [Serverul](src/main/java/ro/cardtable/browser/BrowserServer.java) | Servește resursele din aceeași origine. Izolează partidele pe filă, validează reviziile și respinge comenzile repetate. |
| [Geometria](src/main/java/ro/cardtable/browser/BrowserGeometry.java) | Aplică planul Java folosit în Android pentru locuri și evantai. Whist măsoară viewport-ul util, aplică încadrarea proporțională după înălțime și păstrează geometria nativă; consumatorii existenți își păstrează adaptorul anterior. |
| [Adaptorul Whist](whist/src/main/java/ro/whistlab/browser/WhistBrowser.java) | Folosește distribuirea, politicile AI și decontarea din motor. Recomandarea vine din aceeași selecție umană ca pe Android. |

## Whist pe GitHub Pages

Ediția statică distribuie motorul Java compilat cu TeaVM într-un Web Worker. Masa trimite aceleași comenzi și citește aceeași proiecție publică prin mesaje locale. După încărcarea resurselor, licitarea, AutoGame și decontarea nu fac cereri către un API.

| Contract preluat din Android | Aplicare în browser |
|---|---|
| [Tipografia antetului](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/theme/GameHeaderTypography.java) și [paleta](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/theme/TableColors.java) | Adaptorul transmite rolurile textului și culorile. DOM-ul le aplică antetului, meniului și mesei. |
| [Rezervarea mesei](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/table/TableLayoutMetrics.java) | Măsoară fereastra și păstrează același centru rezervat pentru toate mâinile variantei. |
| [Controalele de licitare](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/BidGridMetrics.java) | Cifra și confirmarea păstrează ținta tactilă de 48 de unități logice. Conturul este retras în interior, iar numărul de coloane și rândul derulabil vin din politica APK. |
| [Ritmul mutărilor](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/turn/TurnPacing.java) | Fiecare carte automată apare după întârzierea definită de APK. Adaptorul redă actorul, cartea și colectarea în ordinea produsă de motor. |

[Contractul mesei](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/TableGeometry.java) primește dimensiunile măsurate și rezervarea fazei. Android aplică dreptunghiurile în ViewGroup, iar web le aplică în DOM.
[Curba de colectare](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/animation/TrickCollectionMotion.java) evaluează progresul pe Android și furnizează în web cadrele pe care browserul le interpolează.

| Date | Retenție în ediția statică |
|---|---|
| Limba | Opțiunea Română sau English se salvează în browser. Meniul, regulile, starea mesei și realizările folosesc textele din APK. |
| Profil, Realizări și clasamente | Browserul salvează numele, progresul și clasamentele în aceeași înregistrare locală cu partida. Clasamentele folosesc topul, filtrul după configurație și marcajele AI și Exemplu din APK. |
| Partidă | Meniul permite reluarea după redeschidere. Browserul salvează checkpointul la fiecare comandă acceptată și folosește aceeași validare ca APK-ul. |
| Datele site-ului | Ștergerea stocării site-ului sau schimbarea browserului pornește un profil nou. Dacă stocarea este dezactivată, sesiunea folosește memoria filei. |

- [Codec-ul checkpointului](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/persistence/GameCheckpointCodec.java) reface distribuirea, levatele și istoricul la ultima comandă acceptată. Identitatea partidei rămâne stabilă și împiedică duplicarea rezultatelor. Un checkpoint deteriorat poate fi eliminat independent de profil și progres.
- Web Locks serializează scrierile între filele compatibile. O filă cu o revizie depășită recitește checkpointul înainte de următoarea comandă. Dacă browserul refuză scrierea, partida poate continua în memorie și afișează eroarea de stocare.
- Istoricul afișează toate mâinile și totalul după fiecare mână în coloana P. O diagonală roșie marchează licitația ratată. În coloana P, un chenar marchează bonusul de serie, iar un chenar roșu marchează penalizarea.
- Setările folosesc [aceleași valori implicite ca APK-ul](../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/screens/MatchSetup.java). Schimbarea limbii păstrează opțiunile de pe ecran, iar dialogul de reguli arată programul variantei pentru numărul selectat de jucători.
- În meniul jocului, scorul curent deschide istoricul când există mâini încheiate. La ultimul scor, **Joacă din nou** păstrează configurația și înlocuiește partida locală cu o distribuire și un identificator noi.
- Chenarele mesei preiau numele, licitația și levatele din proiecția APK. Marcajul auriu arată cărțile jucabile. Totalul apare în scor și istoric.
- [Adaptorul mâinii](src/main/java/ro/cardtable/browser/BrowserHandAdapter.java) trimite gesturile la modelul comun folosit în APK. Refuzul evidențiază cartea apăsată și opțiunile legale timp de 1.100 ms. La alegerea unei cărți legale, depunerea urmează ridicării de 150 ms. API-ul proiectează aceeași curbă și aceleași straturi ale evantaiului ca în APK.
- Fața Whist preia reperul din mâna Android. Rangul și simbolul din colț, simbolul central și colțul inversat se scalează proporțional în levată. Colectarea copiază fața de pe masă. Textul accesibil include jucătorul și cartea.
- Meniul principal Whist preia dedicația din localizarea folosită pe Android. Site-ul folosește aceeași fotografie, copiată la build din resursele aplicației.
- [Contractul chenarului de atu](../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java) furnizează dimensiunile și tipografia de bază. Android măsoară cu fontul nativ, iar Web cu Canvas. [Aceleași cazuri de încadrare](../whist-lab-app/app/src/test/resources/whist-trump-text-fit.tsv) verifică ambele adaptoare.
- Colectarea aplică temporizarea din modulul comun. Levata completă și numărătoarea actualizată a câștigătorului sunt în evenimentul de colectare. Mâna se recentrează imediat după depunere, iar masa stabilă conține cărțile din levata curentă. Redimensionarea poate înlătura desenul temporar, iar următoarea carte respectă intervalul deja programat.
- AutoGame se activează pentru mâna curentă. Comenzile în curs și dialogurile deschise suspendă programarea, păstrând selecția; încheierea o reia numai după eliberarea ambelor condiții de ocupare. Debifarea anulează următoarea decizie, iar mutările confirmate se încheie. O comandă automată respinsă oprește automatizarea fără reîncercări. Scorul și meniul principal sting selecția.

- Buildul cere PowerShell 7, JDK 21, Maven și generatorul catalogului de realizări. `$WorkRoot` și `$EvidenceRoot` indică directoare externe.
- Proba Node.js verifică inventarul public și joacă prin motorul compilat. Pentru gesturi și redeschiderea profilului, rulați [scenariile Playwright](../docs/platform/ATF_BrowserPresentation.md#verificare).

```powershell
$Site = .\atf-ui-browser\Build-WhistPages.ps1 -WorkRoot $WorkRoot
node .\atf-ui-browser\pages\verify.mjs $Site $EvidenceRoot
```

- Pentru modificările de licitare, AutoGame, limbă sau realizări, rulați `node .\atf-ui-browser\pages\verify-controls.mjs $Site $EvidenceRoot`. Proba folosește motorul compilat și înlocuiește temporizatoarele și stocarea browserului în cazurile controlate.
- În `verify.mjs`, `--ui-only` selectează geometria și ritmul mutărilor. Furnizați executabilul Chrome sau Edge înaintea opțiunii pentru a include verificările randate. `--browser-only` selectează numai parcursul în browser și cere acel executabil.
- Pentru istoricul scorului și compatibilitatea checkpointului, generați datele legale cu [WhistRecordsFixture](pages/WhistRecordsFixture.java) și rulați [verificarea Pages](pages/verify-records.mjs) cu directorul site, dosarul de dovezi și fișierul JSON al datelor. Fixture-ul compilează cu classpath-ul lansatorului JVM și `ScoredHandFixture` din testele aplicației. [Dovezi pentru ultima levată și istoricul în pereche](../release/web-paired-play-history/README.md)
- Pentru limbă, setări, navigare și Joacă din nou, rulați `node .\atf-ui-browser\pages\verify-navigation.mjs $Site $EvidenceRoot`. Proba produce și un checkpoint local pentru verificarea vizuală a reluării de la scorul final. [Dovezi pentru navigarea standard pe Android și Chrome](../release/web-navigation-reopen/README.md)
- Pentru marcajul cărților, ordinea levatelor și redimensionare, rulați `node .\atf-ui-browser\pages\verify-effects.mjs $Site $EvidenceRoot`.
- Pentru reacția la apăsarea cărții, ridicare și fața din levată, rulați `node .\atf-ui-browser\pages\verify-card-adapter.mjs $Site $EvidenceRoot`. Proba și testul JVM al modulului UI consumă același [scenariu de gesturi](../whist-lab-app/card-table-core/src/test/resources/hand-feedback.tsv).
- Folosiți `--contract-only` pentru a verifica doar geometria pe faze și mostrele curbei din artefactul compilat. Pentru această selecție, omiteți executabilul browserului.

Workflow-ul [.github/workflows/whist-pages.yml](https://github.com/crististefanita/whist/blob/main/.github/workflows/whist-pages.yml) construiește și verifică site-ul static înainte de publicarea din `main` prin GitHub Actions. După publicare, deschideți URL-ul public într-o sesiune anonimă și verificați resursele și pornirea unei mâini.

Workflow-ul Pages încarcă artefactul site-ului static și îl publică prin GitHub Pages; nu cere o ramură separată de publicare. Fișierul [dependențelor TeaVM](pages/teavm-dependencies.xml) servește buildului Pages independent de reactorul Maven ATF.

## Instalare pe iPhone, Android sau desktop

Deschide [jocul public Whist](https://crististefanita.github.io/whist/) online înainte de instalare.

| Platformă | Instalare |
|---|---|
| iPhone / iPad | Safari: **Partajare → Adaugă pe ecranul principal**; activează **Deschide ca aplicație Web** dacă este disponibil, apoi **Adaugă**. |
| Android | Chrome: **Instalează aplicația** sau **Adaugă pe ecranul principal**. |
| Desktop | Chrome sau Edge: folosește instalarea când site-ul este eligibil. |

Formularea depinde de browser. APK-ul Android rămâne un pachet nativ separat; nu poate fi instalat pe iOS. [Ghidul Apple pentru instalare](https://support.apple.com/guide/iphone/iphea86e5236/ios)

Ediția Web folosește același motor local, aceeași interfață și același depozit de checkpoint-uri în fiecare browser acceptat. Instalarea nu convertește un APK și nu adaugă un cont pe server.

- Deschide aplicația instalată o dată online pentru a-i pregăti propriul cache offline complet.
- Continuă în aplicația instalată pentru profilul ei salvat; o filă de browser și o aplicație instalată pot avea stocări separate pe iOS.
- Ștergerea datelor site-ului/aplicației, navigarea privată sau evacuarea stocării de către browser pot elimina progresul salvat.
- Instalarea nu este un backup în cloud.

### Admitere offline și actualizări

[Manifestul](pages/web/manifest.webmanifest) fixează identitatea și domeniul aplicației la directorul proiectului. [Împachetarea](pages/build-offline-app.mjs) înregistrează dimensiunea și SHA-256 pentru fiecare resursă statică, leagă șablonul workerului de identitatea buildului și respinge căile indirecte sau pictogramele incomplete. Fonturile, cărțile, meniurile și motorul sunt împachetate local.

```mermaid
flowchart LR
    ONLINE[Încărcare online completă] -->|descarcă| VERIFY[Verifică fiecare resursă]
    VERIFY -->|admite| CACHE[Cache versionat al proiectului]
    CACHE -->|furnizează| PLAY[Motor local și partidă salvată]
    UPDATE[Publicare nouă] -->|pregătește| WAIT[Așteaptă închiderea paginilor existente]
    WAIT -->|reia| VERIFY
```

<details>
<summary><strong>Legendă: admitere și activare</strong></summary>

- Cache-ul conține numai octeți verificați.
- Actualizările în așteptare păstrează documentele deschise; profilurile și checkpoint-urile au propriul depozit local.

</details>

- [Adaptorul de livrare](src/main/web/web-app.mjs) se înregistrează numai pe originea HTTPS a proiectului corespunzător. Livrarea prin loopback iOS nativ și JVM păstrează ciclul de viață existent.
- [Workerul](pages/offline-worker.template.js) verifică descărcarea completă înainte de instalare. Descărcările sau scrierile în cache eșuate nu pot înlocui instalarea completă anterioară. Un worker nou nu forțează activarea și nu preia controlul unei partide deschise.
- Resursele din cache sunt verificate din nou înainte de utilizare. Repararea acceptă numai octeții buildului așteptat; o publicare amestecată sau o resursă offline lipsă produce un răspuns explicit de indisponibilitate. URL-urile necunoscute și comenzile jocului nu intră în cache-ul static.
- Profilul, limba, realizările, clasamentele și checkpoint-urile rămân în înregistrarea locală existentă, în afara cache-ului de resurse. Închide toate ferestrele jocului și redeschide online pentru a activa o actualizare în așteptare. Prima încărcare și recuperarea după evacuarea completă a cache-ului browserului necesită rețea.

### Limitele verificării

| Strat | Responsabilitate |
|---|---|
| Unitare | Identități deterministe și manifeste invalide, fără Extent. |
| Componente | Worker și adaptor de înregistrare reale cu porturi controlate pentru rețea/cache/mesaje; precondiții și aserțiuni originale în Extent, fără poze. |
| E2E browser | O mână, apoi închiderea și redeschiderea paginii fără rețea; verifică același profil și scor salvat. |
| Acceptanță Safari | Simulatorul iPhone, separat de paritatea nativă APK/WebKit și distribuția Apple. |

[Indexul testelor](tests/README.md)

## Pornire locală

Rulați comanda din proiect cu PowerShell 7, JDK 21 și mediul Gradle Android configurat pentru generarea catalogului. `$WorkRoot` indică directorul extern pentru build și datele profilului. Deschideți adresa completă din terminal în Edge sau Chrome.

```powershell
.\atf-ui-browser\Start-WhistBrowser.ps1 -WorkRoot $WorkRoot
```

Pentru un telefon conectat la rețeaua de test, `-ListenAddress $LocalLanAddress` selectează adresa locală accesibilă. Deschideți adresa completă în browserul telefonului.

## Datele în rularea cu server JVM

| Date | Unde se păstrează |
|---|---|
| Nume și identificator | Pe dispozitiv, pentru aceeași origine web, definită prin protocol, gazdă și port. Într-o filă nouă, Whist recuperează profilul. Copia browserului poate reface numele dacă fișierul său lipsește de pe server. |
| Realizări | În `$WorkRoot/whist-profile-data`, asociate identificatorului și creditate din rezultatele confirmate de motor. |
| Partidă | Independentă pe filă. Aceeași filă poate relua partida prin reîncărcare cât timp rulează procesul serverului. |

- Ștergerea datelor site-ului, schimbarea browserului sau schimbarea originii creează un profil nou. În modul privat, retenția urmează politica browserului.
- Whist generează catalogul în `whist-presentation` fără configurare Android și folosește `org.json:json:20240205`. `-JsonLibrary` selectează un JAR din alt director; `-CatalogSource` refolosește ieșirea generată din același checkout.

## Bibliotecă pentru adaptoare

Whist construiește Web și APK din surse. Biblioteca pentru celelalte jocuri se exportă în două formate, cu verificări proprii la fiecare consumator.

- Browser 0.7 este perechea comună calificată prin lansatoarele Rentz și Hold’em. [Pachet, proveniență și identitate APK](../release/web-browser-07-shared-package/README.md)
- Biblioteca Web 0.6 are dovezi din lansatorul consumatorului Rentz. Calificarea consemnează identitatea JAR-urilor de rulare și de test și comportamentul observat în Rentz. [Calificarea în Rentz](../release/web-rentz-pinned-adoption/README.md)
- Pentru Hold’em Web 0.5, proba consumatorului verifică JAR-urile fixate de rulare și de test și adaptorul obișnuit. [Calificarea în Hold’em](../release/web-holdem-pinned-adoption/README.md)

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Shared["Calcule portabile"]
    Native["View-uri Android"]
    Browser["Server și DOM"]
    Aar["AAR Android"]
    Jar["JAR Web"]
    Native -->|include în| Aar
    Shared -->|intră în| Aar
    Shared -->|intră în| Jar
    Browser -->|include în| Jar
```

<details>
<summary><strong>Legendă privind conținutul pachetelor</strong></summary>

- [AAR-ul Android](../whist-lab-app/atf-card-table-ui/README.md#împachetare-și-consum) conține widgeturi native, teme și resurse și declară dependența JAR către [core portabil](../whist-lab-app/card-table-core/README.md).
- [Lansatorul Web](Start-CardTableBrowser.ps1) construiește rădăcinile complete de surse core și Web în JAR-uri de module separate, apoi compilează adaptorul jocului împotriva lor.
- Nu păstrează o listă individuală de surse comune.
- JAR-ul de compatibilitate asamblează serverul, contractele și resursele DOM; fiecare joc oferă motorul și proiecția.
- Arhiva de teste Web se exportă separat.
- Probează resursele, reviziile, meniul, ridicarea, colectarea, încadrarea atuului și chenarele în browser.
- JAR-urile exportate au fișiere SHA-256 alăturate.
- Site-ul Whist folosește [alt build](Build-WhistPages.ps1), care produce resurse statice din adaptorul și motorul Whist.
- Proba Pages și acceptanța JAR-ului de către Rentz sau Hold’em au intrări diferite.

</details>

<a id="pachetul-calificat-curent-05"></a>

### Perechea de compatibilitate 0.5 publicată

Fișierul alăturat `browser-build.json` leagă această versiune de commitul sursă, inventarul intrărilor și hash-urile artefactelor.

- Runtime: [Card Table Browser 0.5](lib/atf-ui-browser-0.5.jar) · [SHA-256](lib/atf-ui-browser-0.5.jar.sha256)
- Teste comune: [Testele Card Table Browser 0.5](lib/atf-ui-browser-0.5-tests.jar) · [SHA-256](lib/atf-ui-browser-0.5-tests.jar.sha256)
- Proveniență: [browser-build.json](lib/browser-build.json)

Pachetul admis păstrează API-ul anterior al viewport-ului, cu un cadru logic desktop de 414 × 896 și prag de lizibilitate limitat de spațiu. Sursa Whist curentă folosește contractul adaptiv de mai jos; consumatorii existenți păstrează versiunea fixată până la calificarea unui export nou. Identitatea pachetului nu implică acceptarea rendererului nativ al jocului.

Planul de împachetare al sursei exportă componente pentru paginare, continuitatea tablei montate, ocuparea automatizării, măsurători întârziate și dialoguri responsive. Pentru un export corespunzător, extrageți extern resursele și testele și setați `ATF_BROWSER_WEB_ROOT` și `ATF_BROWSER_RUNTIME_JAR` înainte de rularea Node. `ATF_COMPONENT_CAPTURE_DIR` colectează comparațiile și fotografiile; verificările motorului și adaptorului consumatorului rămân separate.

## Suprafața Whist adaptivă

Consultă documentul responsabil: [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#suprafața-whist-adaptivă).

### Împachetare și adaptoare portabile

Vezi [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#împachetare-și-adaptoare-portabile).

### Contractele portabile ale adaptoarelor Web și APK

Vezi [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#contractele-portabile-ale-adaptoarelor-web-și-apk).

## Verificare

Consultă documentul responsabil: [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#verificare).

[Acceptanța Whist Web pe profilul standard](../release/whist-web-acceptance/README.md) consemnează rularea JVM și Pages și verificarea publicării în sesiune anonimă.

### Spațiul etichetei de acțiune

Vezi [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#spațiul-etichetei-de-acțiune).

### Textul scorului și verificările comune de redare

Vezi [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#textul-scorului-și-verificările-comune-de-redare).

## Tipografia acțiunilor de rezultat

Consultă documentul responsabil: [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#tipografia-acțiunilor-de-rezultat).

## Adaptoare comune pentru meniu și istoric

Consultă documentul responsabil: [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#adaptoare-comune-pentru-meniu-și-istoric).

### Contract comun, adaptoare separate pe platformă

Vezi [Prezentarea browserului și contractele adaptoarelor](../docs/platform/ATF_BrowserPresentation.md#contract-comun-adaptoare-separate-pe-platformă).
