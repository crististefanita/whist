# Contractul livrării Android

## Pe scurt

Livrarea leagă configurația surselor de identitatea APK-ului și de compatibilitatea instalării. Versiunea declarată în sursă, binarul produs și aplicația instalată au identități care trebuie verificate separat.

## Responsabilități

```mermaid
flowchart LR
    SOURCE[Surse identificate] -->|construiește în staging| BUILD[Gradle Android]
    BUILD -->|produce| APK[APK semnat]
    APK -->|verifică| STATIC[Pachet și integritate]
    STATIC -->|permite instalare| DEVICE[Aplicație instalată]
    STATIC -->|publică binarul verificat| ASSET[Asset GitHub Release]
    ASSET -->|descarcă și confruntă hash| DEVICE
    DEVICE -->|verifică separat| UI[Contracte Android]
```

<details>
<summary><strong>Legendă: build și comportament</strong></summary>

- Build-ul verifică producerea binarului, iar controalele statice verifică pachetul, SDK-urile, semnătura și alinierea.
- Verificarea dispozitivului se referă la hash-ul APK-ului instalat efectiv.

</details>

<a id="android-release-flow"></a>

## De la surse la livrare

Ieșirile buildului și dovezile de acceptanță au responsabili separați. Verificarea JVM demonstrează contractul exercitat. Dispozitivul și browserul cer observații de platformă.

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
- Dosarul păstrează proveniența APK, calificarea și verificarea descărcării; este evidența versiunii, fără a deveni o prezentare generală a proiectului. [Contract de calificare](../testing/ATF_ReleaseQualification.md)

</details>

## Condiții de livrare

- Citiți identitatea pachetului, SDK-urile și versiunea din [configurația Gradle a aplicației](../../whist-lab-app/app/build.gradle).
- Construiți într-o copie temporară proprie, cu dependențe identificate.
- Verificați API-urile Java disponibile pe platforma Android vizată; nivelul `sourceCompatibility` nu adaugă metode absente din sistem. Pentru API-uri Java mai noi decât `minSdk`, declarați `coreLibraryDesugaringEnabled` și o versiune fixată `desugar_jdk_libs` în aplicație și în modulele Android care necesită verificare izolată. Guvernanța trebuie să confrunte folosirea acestor API-uri cu configurația de desugaring.
- Verificați integritatea, semnătura, alinierea și compatibilitatea cheii pentru upgrade.
- Păstrați APK-ul și checksum-ul în `artifacts/<versionName>/`, lângă manifest și README; dovezile aparțin subdirectorului `reports`. [Catalogul livrărilor](../../artifacts/README.md) identifică versiunea curentă, iar rulările intermediare rămân externe.
- Verificați binarul instalat înainte de a atribui unui scenariu comportamentul acelei livrări.
- Distingeți build-ul local de distribuția prin magazin și de gestionarea cheilor de distribuție.

## Planul de semnare și de migrare

```mermaid
flowchart LR
    OLD["Ultimul APK distribuit"] -->|inspectează| KEY{"Semnatarul anterior este utilizabil?"}
    KEY -->|da| UPGRADE["Același pachet și versionCode mai mare"]
    KEY -->|nu| TRANSFER["Transfer verificat la instalare nouă"]
    UPGRADE -->|validează| PROFILE["Upgrade și recuperarea datelor pe fiecare API"]
    TRANSFER -->|validează| PROFILE
```

<details>
<summary><strong>Legendă — identitatea semnării și datele salvate</strong></summary>

- Înregistrează pachetul, `versionCode`, `minSdk`, SHA-256 al APK-ului și al certificatului. Folosește `apksigner verify --verbose --print-certs` pe ultimul APK livrat. Recuperează cheia anterioară exactă sub acces controlat când semnatarul este `Android Debug`. [Semnarea aplicațiilor Android](https://developer.android.com/studio/publish/app-signing)
- Pregătește cheia de livrare în stocare protejată, cu o copie pentru test. Build-ul primește configurarea explicită a semnării și verifică identitatea. Publică amprentele și metadatele verificării.
- Păstrează pachetul și identifică linia de semnare pentru a califica un upgrade transparent. Ruta unei instalări noi are nevoie de un transfer verificat din versiunea instalată. Evaluează separat schimbarea pachetului sau a SDK-ului minim.
- Setează explicit pragul rotației. `apksigner` folosește implicit cheia nouă de la API 33. Rotația de la API 28 are nevoie de configurare și calificare separate. Actualizările pe sisteme anterioare depind de vechiul semnatar, iar API 24–27 nu au rotație v3. [Opțiunile apksigner](https://developer.android.com/tools/apksigner)

</details>

| Profil Android | Verificare necesară înaintea publicării |
|---|---|
| API 24–27 | Fă upgrade de la APK-ul publicat cu un semnatar compatibil. Verifică instalarea curată și păstrarea datelor salvate. |
| API 28–32 | Verifică upgrade-ul, instalarea curată și semnatarul pentru pragul de rotație selectat. |
| API 33 și mai nou | Verifică upgrade-ul, instalarea curată, semnatarul nou și istoricul rotației. |

- Pregătește o partidă salvată și o mână în desfășurare pe versiunea publicată, pentru fiecare profil.
- Instalează candidatul, reia partida și compară preferințele, scorul, istoricul și următoarea acțiune legală.
- Înregistrează versiunea precedentă, nivelul API, amprentele certificatelor și hash-ul APK-ului instalat.
- Blochează migrarea dacă lipsește un profil obligatoriu sau se pierd date salvate. Califică exact binarul distribuit.

## Compatibilitate și calificare

Compatibilitatea unei versiuni Android noi se califică separat de alegerea `targetSdk`. Numărul SDK-ului din APK nu dovedește instalarea, afișarea ori stabilitatea pe acel sistem.

| Nivel | Ce verifică | Limită |
|---|---|---|
| Construire și pachet | Surse, dependențe, manifest, SDK-uri, semnătură și APK complet. | Nu execută aplicația pe fiecare sistem acceptat. |
| Componente JVM | Modelele ferestrei, geometria, salvarea și regulile, cu intrări controlate. | Nu execută callback-urile sistemului sau gesturile reale. |
| Android identificat | Instalare, restaurare, fereastră, interacțiune și stabilitate pe binarul efectiv. | Califică profilul și sistemul declarate, cu limitele înregistrate. |

<a id="android-existing-api28"></a>

### Calificarea pe dispozitivul API 28 existent

```mermaid
flowchart LR
    ROUTE["Serial și server ADB existente"] -->|delimitează| LEASE["Rezervare exclusivă"]
    LEASE -->|autorizează| PROFILE["Pornire · API 28 · afișaj efectiv"]
    PROFILE -->|permite| USER["Utilizator temporar deținut"]
    APK["APK semnat și SHA-256"] -->|identifică| USER
    USER -->|rulează| FLOW["Flux selectat și curățare verificată"]
```

<details>
<summary><strong>Legendă — dispozitivul existent și binarul exact</strong></summary>

- Setați `-Serial` și `-AdbServerSocket` la dispozitivul deja conectat și serverul său. Fluxul pe APK semnat verifică ruta înainte de a modifica dispozitivul.
- Transmiteți APK-ul deja semnat prin `-ApkPath`. Selecția fixează API-ul și afișajul. Octeții instalați trebuie să coincidă cu cei ai candidatului.
- După întrerupere, păstrați chitanțele originale și confruntați jurnalul utilizatorului deținut înainte de o nouă încercare. [Comanda lansatorului pentru APK semnat](../testing/execution/ATF_QualificationExecution.md#rularea-și-reluarea-unui-flux-pe-apk-semnat) acoperă fluxurile rămase.

</details>

## Distribuția prin GitHub

```mermaid
flowchart LR
    README["Linkul APK din README principal"] -->|rezolvă| INDEX["Versiune și manifest"]
    INDEX -->|candidat pregătit| BRANCH["Fișier fixat pe main"]
    INDEX -->|publicat pe GitHub| ASSET["Asset direct de release"]
    INDEX -->|publicat pe site| HTTPS["Copie HTTPS verificată"]
    BRANCH -->|descarcă| VERIFY["APK și checksum primite"]
    ASSET -->|descarcă| VERIFY
    HTTPS -->|descarcă| VERIFY
    VERIFY -->|verifică| RECEIPT["Recipisa descărcării"]
```

<details>
<summary><strong>Legendă — versiunea, canalul și octeții primiți</strong></summary>

- `currentVersion` selectează ediția publicată. `candidateVersion` selectează candidatul de test anunțat. README-ul principal prezintă un singur link APK.
- Candidatul de branch folosește `artifacts/candidate.json` cu `PREPARED`, `artifactSource: MAIN_BRANCH` și acces anonim. Ghidul, APK-ul și checksum-ul sunt separate de edițiile publicate din [catalogul release-urilor](../../artifacts/README.md).
- Asset-ul publicat pe GitHub sau copia publică verificată are recipisa propriului canal. README-ul este intrarea de navigare. [Registrul release-urilor](../../artifacts/README.md) leagă versiunea, URL-ul și dovada integrității.
- Verifică independent accesul autentificat și anonim. Verdictul unui canal se aplică doar canalului respectiv.

</details>

| Verificare | Criteriu de acceptanță |
|---|---|
| Încărcare | Numărul de octeți și checksum-ul asset-ului corespund APK-ului semnat. |
| Descărcare | Canalul declarat furnizează APK-ul complet, cu dimensiunea și SHA-256 corecte. Verifică separat ruta prin browser când este necesară. |
| Pachet | Fiecare intrare ZIP trece CRC. Manifestul și codul aplicației sunt prezente. Verifică separat semnătura și alinierea. |
| Instalare | Verifică exemplarul complet cu ID-ul de pachet așteptat și cheia de upgrade compatibilă. |

- Descarcă într-un fișier temporar. După verificarea răspunsului, a octeților și a SHA-256, redenumește fișierul în același director.
- La eșec elimină doar fișierul temporar al transferului. Păstrează cauza originală și lasă deschisă verificarea canalului declarat până la confirmare.

## Separarea accesului de transferul Android

- **Navigare:** din README deschideți pagina GitHub Release a versiunii curente, apoi **Assets** și APK-ul. Legătura directă rămâne aceeași descărcare versionată; dosarul local de documentație nu este endpoint de distribuție.
- **Acces:** HTTP 404 pe pagina proiectului sau pe asset, înaintea primirii octeților, se păstrează separat de integritatea APK-ului. Vizibilitatea declarată publică și reușita API-ului autentificat nu identifică singure cauza refuzului din browser.
- **Transfer nativ:** o probă DownloadManager identifică sistemul, modul de autorizare, statusul și motivul Android, octeții primiți, SHA-256, CRC și pachetul citit prin PackageManager. Transferul de rețea trebuie executat de Android; împingerea copiei de pe calculator nu îl substituie.
- **Credențiale:** tokenul API rămâne pe calculator. Un redirect temporar autorizat pentru asset poate fi consumat de probă, fără token global pe dispozitiv; URL-ul semnat și query-ul nu intră în documentație sau rapoarte.
- **Semnătură:** pe API 28 cereți ambele flag-uri de citire a semnăturii arhivei; refuzați absența sau numărul neașteptat de semnatari și confruntați certificatul exact. Eșecul verificatorului nu devine PASS fiindcă transferul a reușit.
- **Audit:** păstrați JSON-ul rezultatului și sursele probei inline în Extent, cu durata execuției capturate. Încercările eșuate rămân în diagnosticul separat; republicarea offline nu inventează o nouă execuție ori invocări JUnit.
- **Limită:** transferul nativ autorizat califică fișierul primit pe Android. Traseul vizual README → autentificare → Assets → fișier salvat necesită o probă distinctă în browser. Eliminați aplicația temporară și eliberați rezervarea după verificare.

<a id="whist-distribution-host-evidence"></a>

### Verificarea pe gazdă a APK-ului Whist semnat

APK-ul publicat Whist 0.34.0 din canalul Test a trecut un transfer pe server local prin clientul de distribuție. Uneltele Android SDK au verificat identitatea pachetului, alinierea și semnatarul v2 așteptat al fișierului primit.

| Etapă | Observație pe gazdă |
|---|---|
| Acces și transfer | Clientul a respins separat răspunsurile 404 pentru căutarea versiunii și pentru fișier. A respins și un fișier trunchiat, un SHA-256 diferit și o intrare ZIP cu CRC greșit. |
| Termenul cererii | Clientul a raportat expirarea cererii HTTP înainte să primească antetele întârziate ale fișierului. |
| Semnătură și curățare | APK-ul primit a avut semnatarul așteptat. Controalele au respins semnatarul absent sau diferit, iar erorile de transfer au eliminat doar fișierele parțiale create de probă. |

[Dovada transferului și a semnatarului verificate pe gazdă](../../artifacts/qualification/android-distribution/evidence/host-qualification.json)

<a id="whist-distribution-native-evidence"></a>

### Transferul nativ al APK-ului Whist prin DownloadManager

Pe Android API 28, DownloadManager a transferat APK-ul Whist 0.35.0 din canalul Test și fișierul SHA-256. PackageManager a verificat semnatarul APK-ului Whist 0.35.1 folosind fișierul publicat, disponibil local.

```mermaid
flowchart LR
    A["APK public și fișier SHA-256"] -->|cere prin Android| B["DownloadManager"]
    F["Fixture-uri Android pe loopback"] -->|servește controalele| B
    B -->|deschide descărcările proprii| C["Dimensiune, SHA-256 și CRC ZIP"]
    C -->|citește arhiva verificată| D["Identitate și semnatar prin PackageManager"]
    D -->|înregistrează rezultatul| E["Dovadă și curățare"]
```

<details>
<summary><strong>Legendă — acces și transfer</strong></summary>

- Accesul public identifică ruta de distribuție. DownloadManager furnizează octeții pentru verificarea arhivei.
- PackageManager citește semnătura din arhiva descărcată.

</details>

| Verificare | Observație |
|---|---|
| DownloadManager · 0.35.0 | APK-ul (2.269.349 B) și fișierul SHA-256 (86 B) au corespuns valorilor fixate. Verificarea CRC a trecut pentru toate cele 42 de intrări ZIP. |
| PackageManager · 0.35.1 | Interfața de semnare modernă, istoricul certificatelor și interfața veche au returnat amprenta fixată pentru `ro.whistlab.app`, codul de versiune 90. |
| Integritatea arhivei · 0.35.1 | Fișierul publicat disponibil local a corespuns dimensiunii fixate (2.269.345 B) și valorii SHA-256. Verificarea CRC a trecut pentru toate cele 42 de intrări ZIP. |
| DownloadManager · 0.35.1 | Fișierul de control a corespuns valorii SHA-256 pentru toți cei 86 B și a indicat APK-ul așteptat. Cererea pentru APK a expirat după reluări la 0 din 2.269.345 B. |
| Curățare | Proba semnatarului a eliminat copia APK-ului. Rularea standard și matricea au restaurat inventarul inițial de pachete și au eliberat rezervările. |

Watchdog-ul Android 9 a oprit `system_server` după blocarea apelului `installd.prepareAppProfile` la deblocarea utilizatorului. Blocajul a apărut și cu utilizatorul inițial în prim-plan.

```mermaid
flowchart LR
    A["Creează utilizatorul de test"] -->|pornește| B["Utilizator în fundal"]
    B -->|deblochează| C["Instalare probă semnată"]
    C -->|admite| D["Instrumentare cu utilizatorul de test"]
    D -->|eliberează| E["Utilizator de test și rezervare"]
```

<details>
<summary><strong>Legendă — ciclul utilizatorului de test</strong></summary>

- Lansatorul păstrează utilizatorul inițial în prim-plan pe toată durata probei.
- Înregistrează ID-ul pornirii și PID-ul `system_server` pentru continuitate. Verifică inventarul inițial de pachete la curățare.

</details>

[Lansatorul versionat](../../atf-test-android/tools/README.md#whist-native-distribution) · [Recipisa transferului nativ](../../artifacts/qualification/android-distribution/evidence/downloadmanager-qualification.json) · [Controalele rămase](../feedback/ATF_Governance.md#acceptanța-nativă-a-distribuției)

[Citirea arhivei în Android 9](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-9.0.0_r47/core/java/android/content/pm/PackageManager.java#4809)

### Răspunsuri controlate prin DownloadManager

Fixture-ul loopback livrează o copie a APK-ului publicat exact prin aceleași verificări Android de primire și arhivă.
Matricea înregistrează fiecare caz. Calificarea cere controlul cu APK-ul exact și toate cele cinci refuzuri așteptate.

| Răspuns controlat | Cauza originală așteptată în Extent |
| --- | --- |
| HTTP 404 | `DOWNLOAD_MANAGER_FAILED_404` |
| APK scurt, cu lungimea HTTP declarată corect | `APK_RESPONSE_LENGTH` |
| Octeți modificați la lungimea așteptată | `APK_RESPONSE_SHA256` |
| APK exact cu alt certificat așteptat | `PACKAGE_MANAGER_CERTIFICATE_MISMATCH` |
| Cerere acceptată fără corp de răspuns | `DOWNLOAD_MANAGER_DEADLINE` |

- DownloadManager a trimis cererea pozitivă pe loopback. Serverul a scris 1.998.848 din 2.269.345 B înainte de eroarea de socket.
- DownloadManager a înregistrat zero octeți și a intrat în așteptarea reluării. Matricea cu utilizator în fundal a reprodus întreruperea de către watchdog înainte de emiterea vreunui rezultat.

## Procesul unei versiuni

[Ghidul de calificare](../testing/ATF_ReleaseQualification.md) deține selecția testelor, revizia HTML și pregătirea candidatului.

```mermaid
flowchart LR
    SOURCE["Commit și versiune fixate"] -->|construiește o dată| APK["APK semnat"]
    APK -->|revizuiește dovezile| QUALIFIED["Candidat calificat"]
    QUALIFIED -->|atașează APK-ul exact și checksum-ul| DRAFT["Draft pentru tag-ul sursă"]
    DRAFT -->|publică| RELEASE["Release versionat"]
    RELEASE -->|descarcă și compară| DOSSIER["Dosar și linkuri verificate"]
```

<details>
<summary><strong>Legendă — ordinea publicării</strong></summary>

- După `git fetch`, verifică sursele cu `git merge-base --is-ancestor <commit> origin/<branch>`. Tag-ul indică acel commit exact.
- Fixează copia externă de build. Folosește același APK semnat la verificarea pachetului, scenariile selectate și distribuție.
- Creează draftul pentru tag. Atașează APK-ul și checksum-ul și compară identitățile cu registrul de livrare. Pregătește asset-urile înainte de promovare. [Administrarea release-urilor GitHub](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository)
- Publică ediția și marcheaz-o drept cea mai recentă. Corecțiile de binar intră într-o versiune nouă. [GitHub Releases](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases)
- Verifică descărcarea pe canalul declarat înainte de a actualiza registrul, linkurile și dosarul. Politica proiectului guvernează dosarul păstrat independent de setările depozitului GitHub.

</details>

## Release de mentenanță

Un patch apropiat de versiunea precedentă folosește verificări țintite după diferența reală de cod. Numărul versiunii nu justifică singur reducerea verificărilor; schimbarea regulilor, salvărilor, SDK-urilor ori dependențelor poate cere calificare suplimentară. Guvernanța folosește snapshot-ul de release și metadatele candidatului, păstrând lucrările paralele separate.

| Control | Minim pentru patch | Când se extinde |
|---|---|---|
| Surse și build | Commit identificat, copie în TMP, `assembleRelease` și `lintVitalRelease`. | Dependențe, platformă sau configurație de construire schimbate. |
| Comportament | Componentele/regresiile zonei modificate și cazurile negative relevante. | Reguli, scor, salvări sau politică AI schimbate; selecția urmărește contractul afectat. |
| Guvernanță | Dosare și prezentare release, plus linkuri și stil pentru documentele atinse. | Arhitectură ori convenții schimbate; se adaugă controalele ariei respective. |
| APK | Identitate, SDK-uri, CRC, semnătură, aliniere, compatibilitatea cheii de upgrade și SHA-256. | Manifest, instalare ori compatibilitate Android schimbate; se adaugă smoke nativ. |
| Interfață | Componentele geometriei; sanity scurt pentru interacțiunea schimbată, când dispozitivul este disponibil. | Un profil ori o tranziție nouă cere acceptanță distinctă; nu se repetă automat partida completă pe fiecare rezoluție. |
| Distribuție | Asset și checksum, apoi descărcare în canalul cerut, cu mărime și SHA-256 confruntate. | Schimbarea canalului ori a semnării cere reverificarea distribuției. |

Selecțiile executate trebuie să treacă; un eșec relevant blochează publicarea. O verificare nativă omisă se consemnează în dosarul tehnic împreună cu motivul, fără a prelua calificarea APK-ului anterior și fără a încărca pagina Release.

### Predarea patch-ului

1. Actualizați `versionName` și incrementați `versionCode` în Gradle; fixați commit-ul construit. Sursele relevante schimbate în paralel se confruntă înainte de publicare.
2. Rulați selecția de mai sus în TMP; pregătiți comenzile, rezultatele JUnit și jurnalele pentru `artifacts/<versionName>/reports/`, cu un README scurt al verificării. Rapoartele Extent provin numai din execuțiile efective ale versiunii; un reper anterior este etichetat explicit.
3. Puneți copia de audit a APK-ului semnat `WhistLab-<versionName>.apk` și checksum-ul în `artifacts/<versionName>/`; păstrați ediția curentă și imediat anterioară. Arhivați edițiile mai vechi în afara catalogului activ numai după confruntarea identității și a hash-urilor. Canalul de descărcare din README este asset-ul GitHub Release; copia din dosar servește verificării integrității.
4. Actualizați manifestul și README-ul noii versiuni, `artifacts/index.json`, catalogul și notele în bullets față de versiunea precedentă. Ghidurile generice se modifică numai dacă s-a schimbat procesul ori contractul.
5. Confruntați guvernanța înainte de publicare, publicați tag-ul și asset-urile verificate, apoi descărcați asset-ul complet în canalul declarat. Actualizați dovada descărcării și linkul direct din README numai după confruntarea versiunii curente, mărimii, SHA-256 și CRC; portalul `releases/latest` nu fixează identitatea APK-ului.

Metadatele draftului se păstrează separat în `github-release-draft.json`; `github-release.json` descrie publicarea efectivă. GitHub poate folosi adrese temporare `untagged` în draft, astfel că testul notelor legate de asset-urile publicate se execută din nou după publicare, pe adresele canonice observate. La publicare, trimiteți explicit tag-ul și commit-ul surselor și confruntați răspunsul cu identitatea APK-ului.

Înainte de crearea unui draft, încărcătorul publicării verifică notele noi: un singur rezumat introductiv de cel mult 400 de caractere Unicode și schimbări în puncte separate, fiecare de cel mult 300 de caractere. Notele invalide opresc fluxul înainte de scrieri pe GitHub; notele istorice publicate rămân imuabile. [Componentele publicării](../../atf-tests/tools/publish-github-release.test.mjs) acoperă ambele limbi și un candidat cu hash valid, dar structură editorială invalidă.

## Commit-ul surselor și commit-ul dovezilor

- **Surse:** tag-ul fixează commit-ul calificat înaintea publicării. Confruntați toate intrările APK-ului și fișierele noi; modificările documentației ori ale probelor ulterioare nu mută tag-ul.
- **Dovezi:** descărcarea reală se verifică după publicare și are un commit ulterior al rapoartelor. Nota Release fixează acest commit în `evidenceUrl`; metadatele păstrează separat `sourceCommit`.
- **Legare:** commit-ul dovezilor există înaintea introducerii hash-ului său în note. Un commit final înregistrează legătura și răspunsul GitHub; nu se încearcă autoreferențierea hash-ului unui commit.
- **Identitatea auditului:** [Guvernanța predării](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) citește indexul, manifestul și raportul direct din commitul indicat și compară SHA-256 cu raportul canonic declarat în dosarul predat. Dacă o reluare schimbă raportul canonic, fixați noul commit de dovezi în note.
- **Închidere:** după ultimul push, recitiți README-ul din GitHub și confruntați URL-ul exact cu asset-ul descărcat. Verificarea locală nu dovedește singură că documentul online a fost actualizat.

## Publicarea reluabilă pe GitHub

[Scriptul de publicare](../../atf-tests/tools/publish-github-release.mjs) primește dosarul candidatului și verdictul său `READY_FOR_HUMAN_REVIEW`.

- Manifestul declară starea `PREPARED`, repository-ul, modul de acces, URL-ul canonic și hash-urile APK-ului, checksum-ului și notelor.
- Împingeți sursa pe `main` și tag-ul versiunii pe commit-ul calificat înainte de comandă.
- Folosiți `GH_TOKEN` sau `GITHUB_TOKEN` în mediul procesului. Directorul rulării trebuie să existe în afara proiectului și a candidatului.

```powershell
node .\atf-tests\tools\publish-github-release.mjs publish $ProjectRoot $CandidateDir $VerdictFile $PublicationRun
```

La reluare, folosiți manifestul calificat, verdictul și directorul rulării inițiale. Păstrați-le până se închid publicarea și retenția.

- Jurnalul `github-publication.json` leagă commit-ul, hash-ul manifestului, hash-urile asset-urilor și ID-ul numeric al draftului. Salvează starea înaintea apelurilor care pot lăsa rezultate nedeterminate.
- Scrierea atomică și fișierul `.lock` împiedică două rulări în același director. După oprirea forțată, verificați PID-ul din fișier înainte de a elibera blocarea.

| Situație | Comportament la reluare |
|---|---|
| GitHub returnează 422 la creare | Recitește inventarul autentificat. Dacă draftul lipsește după refuz, corectați cauza și rulați din nou. |
| Conexiunea se întrerupe la creare | Caută draftul pe toate paginile după tag și marcajul manifestului. Dacă rezultatul rămâne nedeterminat, verificați inventarul autentificat și reluați după ce draftul devine vizibil. După salvarea ID-ului, scriptul recitește strict după ID. |
| Upload-ul se întrerupe sau primește 422 | Recitește asset-ul, descarcă fișierul și compară dimensiunea și SHA-256. Un fișier diferit oprește fluxul. Un asset gol în starea `starter` poate fi retras după ID în propriul draft, dacă jurnalul identifică exact upload-ul întrerupt. |
| Răspunsul de promovare se pierde | Recitește același ID și verifică asset-urile publicate. Promovarea confirmată nu se repetă. |

În notele Release păstrați marcajul HTML `atf-publication` când adăugați legătura spre auditul fixat pe commit. După promovare, publicați pe `main` catalogul, manifestele și README-ul actualizat. [Preflight-ul rotației](ATF_ReleaseRetention.md#verificarea-descărcării-înaintea-rotației) le confruntă cu descărcările reale.

## Dosarul unei versiuni

[Catalogul livrărilor](../../artifacts/README.md) păstrează ediția curentă și imediat anterioară, fiecare în `artifacts/<versionName>/`. Prezentarea versiunii și metadatele ei trimit la dovezile din `reports/`. [Politica de retenție](ATF_ReleaseRetention.md) definește arhivarea edițiilor mai vechi, înlocuirea și resetarea GitHub cerută explicit.

| Intrare | Responsabilitate |
|---|---|
| `artifacts/index.json` | Schema 2 declară `currentVersion` și cel mult două versiuni în `versions`, începând cu ediția curentă și apoi ediția imediat anterioară; toate legăturile principale identifică prima versiune. |
| `artifacts/README.md` | Catalogul stabil al livrării active și punctul de intrare în dosarul ei. |
| `artifacts/<versionName>/README.md` | Prezintă ediția, APK-ul identificat, starea predării și legăturile către metadate și rapoarte. |
| `artifacts/<versionName>/reports/README.md` | Prezintă selecțiile executate, rapoartele, rezultatele și limitele calificării. |
| Manifest și metadate în dosar | Leagă `versionName`, tag-ul, asset-urile, checksum-ul și notele; căile relative pornesc din dosarul versiunii. |
| Rapoarte, capturi, rezultate și jurnale în `reports/` | Păstrează execuția identificată, inclusiv diagnosticele negative și replay-urile etichetate; legăturile lor locale pornesc din acel subdirector. |
| [Strategia testării](../testing/ATF_TestingStrategy.md) | Deține selecția și principiile comune, independent de versiune. |

- La o versiune nouă, calificați candidatul extern și arhivați numai dosarele mai vechi decât ediția imediat anterioară. Actualizați indexul și catalogul după verificarea identității; păstrați în `release` ediția curentă și imediat anterioară, inclusiv APK-urile locale ale acestora.
- La reorganizare, mutați împreună rapoartele și fișierele asociate, confruntați hash-urile și refaceți referințele active. Căile absolute capturate și URL-urile istorice fixate pe commit își păstrează sensul original.
- Catalogul [artifacts](../../artifacts/README.md) primește dosarele calificate. Păstrează compilările și probele intermediare în directorul extern al rulării. [Retenție](ATF_ReleaseRetention.md)
- Descrierea ediției începe cu o sinteză scurtă și enumeră schimbările în puncte separate. Verificați-o înainte de sigilarea manifestului.
- Notele din GitHub Release trimit la README-ul versiunii într-un commit identificat; schimbarea navigării nu mută tag-ul și nu înlocuiește asset-ul binar.

[Guvernanța dosarelor](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java) respinge populația neînregistrată, acumularea versiunilor active, metadatele lipsă și identitățile divergente. Verificarea integrității fișierelor și a linkurilor completează acest contract structural.

### Linkul principal și proba descărcării

| Situație | Prezentare și verificare |
|---|---|
| Candidat local | Link la dosarul exact din `artifacts/<versionName>/`, stare `PREPARED` și APK local; fără afirmație de publicare GitHub. |
| Asset publicat | Link direct `releases/download/<tag>/<apkName>`. Eticheta, tag-ul și fișierul identifică aceeași versiune. |
| Asset GitHub autentificat | `PUBLISHED` cu `accessMode=AUTHENTICATED`; receipt-ul `authenticatedDownload` confirmă sesiunea contului printr-un canal declarat în politica RAG. API-ul GitHub dovedește HTTP 200; Browser MCP dovedește finalizarea descărcării. Ambele rute verifică URL-ul, octeții, SHA-256 și CRC, fără token, cookie sau antet de autorizare. |
| Copie publică verificată | `PUBLISHED_SITE` cu `accessMode=ANONYMOUS`; receipt-ul `publicDownload` confirmă pagina, APK-ul și checksum-ul prin HTTPS fără credențiale. |
| Copie completă | Răspuns reușit, mărime și SHA-256 identice cu asset-ul și binarul declarat; ZIP cu CRC valid, manifest Android și cod. Un răspuns de eroare nu se redenumește `.apk`. |
| Canal verificat | Fiecare receipt califică numai modul de acces pe care îl declară. Un rezultat autentificat nu afirmă acces anonim, iar o copie publică nu afirmă permisiunile conturilor GitHub. |
| Identitate unică | `currentVersion`, manifestul, eticheta, numele APK-ului și URL-ul identifică aceeași ediție. Dovezile unei versiuni anterioare rămân numai referințe de audit. |

Fișierul se descarcă într-un nume temporar și primește extensia finală după verificări. La trecerea în `PUBLISHED`, înlocuiți linkul local cu adresa de distribuție a aceleiași versiuni.

### Accesul anonim și ruta publică

1. După publicare, deschideți README-ul livrat într-o sesiune de browser fără cont. Urmați linkul APK din pagina afișată. Descărcați fișierul și checksum-ul fără cookie-uri, antet de autorizare sau token. Comparați mărimea și SHA-256 cu `release-validation.json` și cu fișierul checksum publicat.
2. La HTTP 404, verificați separat repository-ul, README-ul, pagina release-ului și asset-ul. Comparați rezultatul anonim cu cel din sesiunea proprietarului. Dacă și profilul sau alte repository-uri marcate public sunt inaccesibile, păstrați URL-urile, ora UTC, codurile HTTP și ID-urile cererilor pentru [GitHub Support](https://docs.github.com/en/support/contacting-github-support/creating-a-support-ticket). Un 404 anonim singur nu identifică motivul.
3. Dacă asset-ul GitHub rămâne inaccesibil anonim, publicați APK-ul semnat și checksum-ul pe o gazdă HTTPS publică, controlată de proiect. Linkul APK se termină în `/v<versionName>/WhistLab-<versionName>.apk` și folosește o adresă stabilă, fără parametri de interogare sau fragment. Dacă și README-ul de pe GitHub este inaccesibil, publicați o copie din commitul identificat pe pagina publică și verificați linkul din ea. O copie nouă a README-ului se publică după fiecare schimbare de versiune sau de destinație a descărcării.
4. Înregistrați modul declarat în `artifacts/<versionName>/reports/distribution-verification.json`: `authenticatedDownload` pentru GitHub cu autentificare sau `publicDownload` pentru Site anonim. Canalul autentificat și proba sa trebuie să corespundă politicii din `release-tools/config/release-platform-rag-policy.json`: API-ul păstrează `httpStatus=200`, iar Browser MCP păstrează `downloadCompleted=true` numai după descărcare completă. Comparați fișierul obținut; nu salvați cookie-uri sau antete de autorizare. Includeți numai metadatele verificabile. Actualizați linkul principal, reînregistrați integritatea dosarului și rulați guvernanța. După push, recitiți README-ul și repetați descărcarea folosind exact acel link și același mod de acces.

Rulați verificarea din rădăcina proiectului și introduceți adresa directă copiată din README-ul publicat.

```powershell
$version = (Get-Content artifacts/index.json -Raw | ConvertFrom-Json).currentVersion
$expected = (Get-Content "artifacts/$version/release-validation.json" -Raw | ConvertFrom-Json).release
$downloadUrl = Read-Host 'URL-ul direct din README'
$payload = [IO.Path]::GetTempFileName()
try {
    $status = curl.exe -q --fail --location --silent --show-error --max-time 60 `
        --proto '=https' --proto-redir '=https' --output $payload --write-out '%{http_code}' -- $downloadUrl
    if ($LASTEXITCODE -ne 0 -or $status -ne '200') { throw "Download returned HTTP $status" }
    $bytes = (Get-Item -LiteralPath $payload).Length
    $sha256 = (Get-FileHash -LiteralPath $payload -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($bytes -ne $expected.apkBytes -or $sha256 -ne $expected.apkSha256) {
        throw 'Downloaded APK differs from the manifest'
    }
    [pscustomobject]@{ HttpStatus = [int]$status; Bytes = $bytes; Sha256 = $sha256 }
} finally {
    Remove-Item -LiteralPath $payload
}
```

<a id="browser-download-qualification"></a>

#### Calificarea descărcării prin browser

Verificările din 22 decembrie 2026 au acoperit APK-ul publicat și fișierul SHA-256. [Versiunea Whist 0.34.0](https://github.com/crististefanita/whist/releases/tag/v0.34.0)

| Rută | Rezultat observat |
|---|---|
| Browser fără autentificare | A descărcat APK-ul și fișierul SHA-256. Suma APK-ului a coincis cu cea publicată, iar linkul din notele versiunii a deschis auditul de la commitul indicat. |
| HTTP anonim | Pagina versiunii și auditul de la commitul indicat au răspuns cu `200`. Ambele linkuri directe de descărcare au răspuns cu `302`. |
| API GitHub autentificat | A primit aceiași octeți pentru APK și fișierul SHA-256 ca browserul. Conținutul auditului a coincis cu cel de la commitul indicat. |

[Dovada calificării](../../artifacts/qualification/browser-download-audit/evidence/qualification.json) · [Auditul de la commitul indicat](https://github.com/crististefanita/whist/blob/2920b431e2f0dbde87c7f19860e469465488de28/artifacts/0.34.0/reports/README.md)

### Verificări automate ale distribuției

| Control | Scop și limită |
|---|---|
| [Guvernanța linkurilor](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java) | Aceeași versiune în catalog, etichetă și APK, local sau publicat; refuză `latest` ambiguu, Raw/blob, descărcări concurente, orice APK vechi în README și directoarele retrase. |
| [Componentele descărcării](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/ApkDownloadComponentTest.java) | HTTP loopback real: răspuns complet, 404, text salvat ca APK, trunchiere, exces, SHA greșit, CRC invalid, metadate divergente și credențială nepropagată către altă origine. Fixture-ul ZIP nu califică instalarea Android. |
| [Selecția identității](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/DownloadSelectionComponentTest.java) | Un rezultat pozitiv al versiunii online anterioare nu califică descărcarea candidatului curent. Numărul de bytes este citit exact, fără conversie numerică permisivă. |
| [Acceptanța live](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/PublishedApkDownloadAcceptanceTest.java) | Descărcare GitHub explicită, cu versiune, bytes, SHA-256, CRC și verdict în Extent. Ținta este exclusiv `currentVersion`; publicarea absentă produce HTTP 404 și FAIL, fără accesarea unui APK anterior. |

Dintr-o copie TMP cu dependențele disponibile, componentele rulează fără acces GitHub:

```powershell
mvn -B -o -pl atf-tests -am '-Dtest=ReleaseArtifactLayoutGovernanceTest,ApkDownloadComponentTest,DownloadSelectionComponentTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

După publicare, verificați APK-ul curent prin proba separată de rețea:

```powershell
mvn -B -o -pl atf-tests -am '-Dtest=PublishedApkDownloadAcceptanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' '-Datf.release.download.enabled=true' '-Datf.release.download.scope=current' test
```

- **Canal:** tokenul se citește din `GH_TOKEN` sau `GITHUB_TOKEN`; nu se transmite prin argumente, YAML ori rapoarte. Testul nu publică și nu instalează aplicația.
- **Scope:** numai `atf.release.download.scope=current` este acceptat. Identitatea și mărimea așteptată provin din manifestul curent, inclusiv când acesta este încă `PREPARED`; testul confruntă publicarea reală.
- **Raport:** `atf.release.download.report-directory` cere o cale absolută; implicit folosește TMP. Erorile și refuzul publicării lipsă rămân FAIL, fără PASS dintr-un subset mai vechi.
- **Suită offline:** guvernanța obișnuită exclude tag-ul `release-download-live`; acceptanța de rețea se selectează explicit, fără a transforma omisiunea ei într-un rezultat pozitiv.

- **Inventar:** indexul structurat, dosarele și catalogul formează aceeași populație verificată.
- **Calificare:** validarea structurală și [legarea notelor de asset-ul publicat](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) sunt controale distincte; trecerea lor nu dovedește accesul în modul declarat, proveniența Git completă sau autonomia raportului.

### Integritatea fișierelor și rezultatelor

[Guvernanța integrității](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java) citește APK-ul și dosarul activ fără a le modifica. Confruntă numele, calea canonică din dosarul versiunii, mărimea, SHA-256 și fișierul checksum; citește toate intrările ZIP pentru CRC și refuză numele duplicate ori căile necanonice.

| Legătură verificată | Contract |
|---|---|
| Manifest–payload | Registrul `integrity.files` enumeră exact toate fișierele dosarului, cu mărime și SHA-256; manifestul însuși este exclus pentru a evita autoreferința. Un fișier adăugat, șters sau modificat invalidează observația. |
| Manifest–JUnit | Fiecare grup declară exact XML-urile păstrate. Cazurile sunt renumărate, identitatea clasă–invocare este unică, iar atributele XML și totalurile declarate trebuie să coincidă. |
| Manifest–HTML auditat | Grupurile auditate declară un HTML canonic și protocolul receipt-ului. Invocările, comparațiile și verdictele sunt renumărate la ownerul lor; aceeași selecție nu păstrează și un grup XML paralel. Schema calificării distinge aceste grupuri de rezultatele istorice încă nemigrate. |
| Rezultat calificat | Sunt necesare cazuri efective și zero eșecuri, erori ori omisiuni; un container gol nu inventează teste. Un antet cu zero eșecuri nu ascunde un element `failure`, `error` sau `skipped`. |
| Manifest–intrări | Fișierul intrărilor sursă este inclus în registrul hash-urilor; amprenta și commit-ul declarate concordă, iar căile și hash-urile intrărilor sunt valide și fără duplicate. |

Înregistrarea hash-urilor este un pas de pregătire explicit, după fixarea fișierelor:

```powershell
node atf-tests/tools/record-release-integrity.mjs
```

- **Înregistrare:** unealta selectează versiunea din index, verifică stabilitatea inventarului și actualizează secțiunea `integrity`. Momentul `observedUtc` identifică observarea octeților, fără modificarea verdictului, datei execuției sau stării publicării.
- **Git:** [Atributul `text`](https://git-scm.com/docs/gitattributes) este dezactivat prin `.gitattributes` pentru întregul dosar `release`. Guvernanța confruntă atributul efectiv al fiecărui payload, inclusiv suprascrierile locale; înainte de push, octeții din obiectele Git trebuie să corespundă registrului.
- **Verificare:** după înregistrare se execută guvernanța; recalcularea hash-urilor nu face valid un XML cu eșecuri sau un APK corupt.
- **Limite:** CRC-ul și SHA-256 califică integritatea locală, separat de semnătura APK-ului, manifestul Android binar, reproducerea build-ului și identitatea commit-ului publicat. Lista intrărilor nu confruntă încă arhiva externă completă ori populația surselor live.
- **Catalog:** delimitarea secțiunilor se validează înaintea intrării curente, cu diagnostic pentru titluri lipsă sau inversate. Prezența unei versiuni în tabelul general nu substituie legătura din secțiunea curentă.

## Prezentarea unei versiuni

Pagina Release este destinată utilizatorului. Păstrează trei secțiuni cu bullets și trimite către dosarul dedicat pentru audit:

| Secțiune | Conținut |
|---|---|
| Descărcare | Autentificare în browser, linkul direct al APK-ului și checksum-ul versiunii. |
| Îmbunătățiri față de versiunea precedentă | Schimbări confirmate pentru binarul publicat, cu versiunea de comparație identificată. |
| Documentație | Legătura către rapoarte și proveniență, într-un commit identificat. |

- **Rezumat introductiv:** publicările noi încep cu un paragraf de cel mult 400 de caractere Unicode. Păstrați fiecare schimbare confirmată într-un bullet separat de cel mult 300 de caractere; validați forma înainte de crearea draftului GitHub.
- **Comparație:** dacă diferențele față de versiunea precedentă nu sunt confirmate, secțiunea se numește **Pe scurt** și descrie doar capabilități cunoscute ale versiunii. Nu transformați rezumatul în istoric inventat; următoarea livrare își adună schimbările pe parcursul dezvoltării.
- **Audit:** numerele testelor, verdicturile tehnice, mesajele despre dispozitive neverificate și diagnosticul distribuției aparțin dosarului de dovezi. Linkul din Release păstrează accesul la ele fără a încărca prezentarea produsului.

[Guvernanța prezentării](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) confruntă snapshot-ul notelor cu asset-ul și registrul: bullets, destinația APK-ului, checksum, referință de audit și comparație declarată ori rezumat explicit. Probele negative acoperă legături Raw, versiuni greșite, lipsa bazei de comparație și detalii de testare introduse în prezentare.

## Fereastra și versiunile Android noi

[Documentația Android](https://developer.android.com/develop/ui/views/layout/edge-to-edge) descrie afișarea edge-to-edge pentru aplicațiile cu `targetSdk` de cel puțin 35 pe Android 15 sau mai nou. [WindowContent](../../whist-lab-app/app/src/main/java/ro/whistlab/app/window/WindowContent.java) separă protecția vederii de măsurarea ferestrei:

| Cale din cod | Comportament implementat |
|---|---|
| `protect`, API 35+ | Adaugă barele, decupajul și IME la padding-ul inițial și consumă insets-urile. Baza se păstrează, fără acumulare la reaplicare. |
| `widthDp` / `heightDp`, API 30+ | Folosește fereastra curentă și exclude barele și decupajul, independent de vizibilitatea lor. IME nu este scăzut în această măsurare; protecția rădăcinii are cale proprie. |
| Sisteme anterioare | Măsurarea folosește configurația platformei; listenerul de protecție nu este instalat de această clasă înainte de API 35. |

[Componentele ferestrei](../../whist-lab-app/app/src/test/java/ro/whistlab/app/window/WindowPaddingComponentTest.java) verifică aritmetica și bugetele modelului. [Acceptanța nativă](../feedback/ATF_Android.md#acceptanță-nativă-android-17) confruntă viewport-ul real, gesturile, navigarea cu trei butoane, decupajul și tastatura; ea nu rezultă din modelul JVM.

## Memorie și diagnostic pe Android 17

[Android 17 / API 37](https://developer.android.com/about/versions/17/behavior-changes-all) aplică limite de memorie inclusiv aplicațiilor care țintesc versiuni anterioare. Documentația identifică intervenția limiterului prin `ApplicationExitInfo`, motivul `REASON_OTHER` și descrierea care conține `MemoryLimiter:AnonSwap`.

- Identificați APK-ul, sistemul, profilul mesei și starea aplicației din aceeași execuție.
- Înregistrați memoria de referință și evoluția ei la reluare și la mărimi diferite de mână; costul căutării AI și reactivitatea au măsurători proprii.
- Confruntați motivul ieșirii cu jurnalul AndroidRuntime; codul sau mesajul izolat nu substituie corelarea procesului și intervalului.
- Păstrați limitele sistemului pentru acceptanță și consemnați explicit un diagnostic incomplet. Corectitudinea calculelor JVM nu califică memoria procesului Android.

## Restaurarea datelor

1. Exportați salvările înaintea intervenției asupra unei aplicații cu date existente.
2. Verificați integritatea exportului înaintea instalării, resetării sau curățării.
3. Tratați eroarea de citire drept eroare, fără a o interpreta ca absență a datelor.
4. Verificați restaurarea și schema înainte de a elimina copia de siguranță.
5. Păstrați explicit limitele migrării informației lipsă.

[Build-ul aplicației](../../whist-lab-app/README.md) · [Testarea Android](../testing/ATF_Android.md) · [Istoricul scorului](../game/ATF_ScoreHistory.md)
