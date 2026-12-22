# Lansatoarele proiectului

## Pe scurt

- [Proba unui control testChanges](run-component-suites.ps1) folosește selecția offline declarată și scrie dovada legată de commit. [Contractul probei](../docs/governance/ATF_TestChanges.md#dovada-controlului-verificat)

- [Guvernanța schimbărilor de teste](run-atf-governance.ps1) primește baza Git a revizuirii. [Contractul diff-ului](../docs/governance/ATF_TestChanges.md#verificarea-diff-ului-git) explică perimetrul, expirarea și refuzurile.

- [Inventarul JVM](run-jvm-inventory.ps1) verifică sursele unui checkout selectat. [Contractul CLI](../docs/governance/README.md#inventar-jvm-prin-cli) explică perimetrul, excepțiile și codurile de ieșire.

- [Izolare E2E Android](Invoke-AtfAndroidDisposableUser.ps1) creează, deblochează și elimină un utilizator secundar temporar sub rezervarea activă a dispozitivului. Jurnalul persistent de deținere permite recuperarea pregătirii întrerupte; starea pachetului utilizatorului original este verificată înainte și după curățare. [Acceptanța APK-ului semnat](../atf-test-android/src/test/java/atf/android/e2e/release/README.md) definește frontiera datelor și raportarea.

- [Agregarea componentelor Maven și Gradle](run-component-suites.ps1) compilează într-un staging propriu și execută suitele Maven primare, colecțiile aplicației și selecția JVM distinctă a bibliotecii UI comune. Taskurile Gradle selectate împart o singură lansare. Fiecare selecție păstrează un HTML Extent și receipt proprii. [Contractul auditului](../docs/testing/reporting/ATF_Audit.md#agregarea-componentelor-pe-sursa-live) explică inventarul, refuzurile și separarea de calificarea APK-ului.

- Pentru calificare incrementală, `-SourceRoot` indică snapshot-ul fixat și `-Groups` primește identificatorii selecțiilor care trebuie rulate. Lista omisă selectează toate grupurile. Parametrul -ReuseFrom indică dosarul anterior de componente. Lansatorul rulează grupurile cu intrări afectate sau dovezi invalide. [Regula de reutilizare](../docs/testing/execution/ATF_ReleaseEvidence.md#reutilizarea-dovezilor-de-componentă)

- [Uneltele de release](../release-tools/README.md) dețin RAG-ul consultativ, continuitatea identității de semnare și adaptoarele de publicare, descărcare și sincronizare locală. Lansatoarele comune de joc, Android și componente rămân aici.

- [Exportul AAR al bibliotecii grafice](export-card-table-ui.ps1) construiește coordonata lipsă din intrările modulului și ale uneltelor Gradle. Un export repetat verifică manifestul și hash-urile pachetului existent.

Acest director coordonează operații care traversează modulele: verificări, construirea aplicației și scenarii Android activate explicit. Algoritmii, validatoarele și testele uneltelor aparțin modulelor care dețin comportamentul.

- Lansatoarele citesc rădăcina proiectului din propria poziție și pregătesc copii temporare.
- Grupurile componentelor sunt admise pe baza cataloagelor live înainte de staging.
- Octeții payload-ului release sunt copiați doar pentru grupurile care declară un snapshot release; fiecare rulare păstrează inventarul complet de hash-uri și verifică octeții live ai release-ului înainte și după execuție.
- Rezultatele se păstrează în depozitul extern configurat.

## De ce s-a relansat o suită

Citește decizia fiecărui grup în `component-reuse.json` și costul în `timing.json`. `-Groups` limitează execuția. O rulare restrânsă reușită preia și originalele admise ale celorlalte grupuri.

| Decizie | Cum citești dovada |
|---|---|
| `REUSE` | Urmărește originea înregistrată până la recipisa de execuție, raportul Extent și artefactele de recuperare declarate. |
| `RUN` | Citește `affectedInputs` ca să identifici intrările schimbate care aparțin grupului. |
| `INVALID` | Citește eroarea înregistrată și calea dovezii anterioare. Lipsa unui original cere o rulare nouă pentru acel grup. |

Înainte să dai o continuare la `-ReuseFrom`, verifică originalele grupurilor pe care vrei să le preiei. Păstrează identitatea sursei și a dependențelor împreună cu raportul. [Contractul dovezilor](../docs/testing/execution/ATF_ReleaseEvidence.md#reutilizarea-dovezilor-de-componentă) · [Criterii de reutilizare rămase](../docs/testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction)

Pe un snapshot identic al candidatului, combină `-ResumeFrom` cu `-ReuseFrom` pentru a relua invocările eșuate și a completa grupurile absente din încercare cu dovezile release-ului anterior. Planul marchează a doua sursă prin `FALLBACK`. [Decizia de reluare](../docs/testing/execution/ATF_ReleaseEvidence.md#resume-with-the-published-baseline)

<a id="ops-02"></a>

## Componenta de scor AI independent

Folosește `-Groups whist-lab-app-ai` pentru cazul offline de scor. Cu `-ReuseFrom`, citește rândul AI din `component-reuse.json`. Grupul selectează un singur caz în `:ai-lab:test` și produce raportul Extent și recipisa Gradle.

| Măsură | Unde o citești |
|---|---|
| Admiterea dovezilor | `components.reuse-check` în `timing.json` |
| Lansări Gradle | `gradleBatch` în `source-component-run.json`. `null` înseamnă zero lansări în lot. |
| Compilare | `:ai-lab:compileJava` și indicatorul de lucru din cronometrarea Gradle. |

Rulează producătorul din rădăcina proiectului, cu `$artifacts` setat la un director absolut pe care îl controlezi. Pasează același director lansatorului de componente prin `-AiScoreArtifactRepository $artifacts`.

```powershell
& ./whist-lab-app/gradlew.bat -p ./whist-lab-app/algorithm-build --offline `
  -Pwhist.independentScoreComponent=true "-Pwhist.ai.artifactRepository=$artifacts" `
  -Pwhist.ai.produceScoreArtifact=true :ai-lab:sealIndependentScoreArtifact
```

Producătorul sigilează perechea versionată JAR/POM împreună cu `producer.json` și raportul Extent original. Consumatorul verifică hash-urile și rulează același caz exact pe binar. O continuare admisă preia raportul anterior fără să lanseze Gradle.

Pentru o continuare editorială, păstrează împreună `component-reuse.json` și `source-component-run.json`. Planul înregistrează amprentele originale, iar recipisa agregată arată dacă s-a lansat Gradle.

## Responsabilități

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    RUN["Lansator"] -->|selectează| MODULE["Modul responsabil"]
    MODULE -->|execută| CHECK["Verificare"]
    CHECK -->|păstrează| OUT["Rezultat extern"]
```

<details>
<summary><strong>Legendă: coordonare și implementare</strong></summary>

- Un lansator alege modulele, parametrii și resursele.
- Motorul și laboratorul dețin jocul și evaluarea offline, infrastructura Android deține dispozitivul, iar consumatorul raportării deține datele publicate.

</details>

## Alegerea intrării

| Operație | Intrare și contract |
|---|---|
| Reguli și evaluare offline | [run-whist-collection.ps1](run-whist-collection.ps1), cu [colecții și precondiții](../docs/testing/execution/ATF_Collections.md). |
| Partide și perspective controlate | [Laboratorul AI](../whist-lab-app/ai-lab/README.md), cu lansatoarele `run-offline-*`. |
| Calitatea proiectului | [run-atf-governance.ps1](run-atf-governance.ps1), cu [perimetru explicit](../docs/governance/README.md). |
| Calificare Android semnată | [run-whist-signed-e2e.ps1](run-whist-signed-e2e.ps1) verifică dovada per grup și pregătește Maven înaintea rezervării. [Reluare și import](../docs/testing/execution/ATF_QualificationExecution.md#rularea-și-reluarea-unui-flux-pe-apk-semnat) |
| Scenarii pe dispozitiv | [Ghidul Android](../docs/testing/ATF_Android.md) și [matricea de ecrane](../docs/testing/reporting/ATF_Display.md). |

## Unde se află uneltele

- [Laboratorul AI](../whist-lab-app/ai-lab/tools/README.md): corpus, modele, diagnostic și calificarea politicilor.
- [Infrastructura Android](../atf-test-android/tools/README.md): replay-ul și predarea datelor Android capturate.
- [Consumatorul raportării](../atf-tests/tools/README.md): validarea și selecția intrărilor publicate.

PowerShell se verifică sintactic separat de execuția operației. Un scenariu Android cere aplicație identificată și rezervare exclusivă; documentarea comenzii nu reprezintă o execuție pe dispozitiv.

## Precondiții după intrare

Lansatorul componentelor folosește [opțiuni JVM limitate la suită](AtfComponentJvm.ps1).

- Compilarea Maven, rezolvarea classpath-ului și suitele Java folosesc directoare temporare în spațiul extern de calificare. Lansatorul restaurează valorile `TEMP` și `TMP` ale apelantului după fiecare invocare.
- Fixture-urile Maven primesc dosarul rulării prin `WHIST_EVIDENCE_ROOT` și un subdirector izolat `WHIST_FIXTURE_DIAGNOSTICS`. Selecția componentei Android API primește și SDK-ul API 36 configurat; preflight-ul eșuează dacă platforma lipsește.
- Fixture-urile `@TempDir` și fișierele frameworkului nu revin la Temp-ul utilizatorului Windows. Elimină `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS` și `JDK_JAVA_OPTIONS` moștenite înainte de lansare; diagnosticul numește variabila, dar nu îi afișează valoarea.
- Suitele normale și probele testChanges individuale sau în lot folosesc același profil. JVM-urile copil nu moștenesc proprietățile suitei.

| Intrare | Resurse și date necesare | Ce verifică executarea |
|---|---|---|
| `run-whist-collection.ps1` | JDK selectat prin `JavaHome`, wrapper Gradle și cache JVM; protocol, candidat și corpus când colecția le cere. | Validează colecția și identitățile, pregătește copia și apelează Gradle cu `--offline`; raportează separat codul de ieșire. |
| `run-documentation-governance.ps1` | JDK 21, dependențe Jackson în cache și JAR-urile Governance Kit/Core fixate în `lib/`. | [Verificare editorială](../docs/governance/ATF_Documentation.md#cli-pentru-guvernanța-documentației) pentru fișiere selectate sau inventarul complet. |
| `run-atf-governance.ps1` | JDK, Maven executabil, POM-uri și perechi JAR/POM. | Verifică APK-urile înainte de Maven și confruntă inventarele surselor și ale dosarului de release. În mod implicit rulează `AtfQualityGovernanceSuite`; `-GovernanceSuite AtfRagGovernanceSuite` lansează colecția offline, limitată, pentru RAG, lansator, integritatea rapoartelor și publicare. Fișierele temporare Maven și Surefire rămân în spațiul extern de calificare. În Windows, configurați un `WHIST_QUALIFICATION_TEMP_ROOT` extern cu o cale scurtă pentru fixture-urile JVM, JUnit și PowerShell imbricate. Rularea RAG exportă un singur Extent HTML canonic, manifestul SHA-256 și fișierele JUnit auxiliare. Sunt acceptați doar acești doi selectori. [Contractul snapshot-ului](../docs/testing/execution/ATF_QualificationExecution.md#snapshot-și-preflight-înainte-de-maven) · [Colecția RAG](../docs/testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph) |
| `run-offline-*` | Uneltele și parametrii declarați de fiecare fișier; unele intrări folosesc căi locale explicite. | Execută protocolul acelei intrări; disponibilitatea uneltei nu se deduce din parsarea scriptului. |
| Flux Android | Configurația ADB, binarul aplicației, rezervare și backup verificat. | [Contractul infrastructurii](../atf-test-android/README.md) delimitează transportul, comanda și observația. |

- Colecțiile JVM nu cer conectarea emulatorului.
- Setați `WHIST_MAVEN_SHARED_CACHE` la calea absolută a unui depozit de dependențe pregătit pentru citire. Pregătiți-l o singură dată dintr-un cache Maven verificat, cu JAR-uri și POM-uri din versiuni publicate și cu metadatele depozitului. Dependențele publicate sub `atf.api` pot folosi cache-ul comun. Artefactele `SNAPSHOT` ale reactorului, fișierele de blocare și cele temporare rămân în spațiul privat. Puneți `atf-shared-cache.json` la rădăcina depozitului, cu `{"schemaVersion":1,"kind":"ATF_MAVEN_DEPENDENCIES"}`. Maven citește direct dependențele comune în regim offline și scrie artefactele de build în depozitul privat al fiecărei rulări. Guvernanța RAG verifică amprenta JAR-urilor și POM-urilor din cache-ul comun înainte și după fiecare rulare și respinge modificările. Actualizați depozitul comun între rulări. Parametrul explicit pentru cache are prioritate. Un cache Maven obișnuit păstrează copierea în depozitul privat.
- În cache pot coexista descriptori POM și JAR-uri din mai multe versiuni. Verifică relațiile dintre dependențele pluginului și calea de clase a reactorului pentru a identifica versiunile folosite de Maven. Actualizează versiunea fixată în declarația dependenței sau a pluginului la cea mai recentă versiune compatibilă și calific-o offline.
- POM-ul Maven rădăcină stabilește versiunile comune pentru Gson, Jackson, JUnit Jupiter și JaCoCo. Gradle citește de acolo versiunile folosite în modulele `test-audit` și `game-core`. Confirmă versiunile selectate în căile de clase ale testelor și în raportul de acoperire.
- Contractul comun de capabilități ale lansatoarelor rezolvă uneltele necesare înaintea probelor de versiune, verifică Java 17+, versiunile runtime Maven și Node și intrările wrapper-ului Gradle fixate prin HTTPS/SHA-256. Implementarea este AtfLauncherCapabilities.ps1; [registrul de calificare](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) consemnează contractul și limitele.
- Fiecare rulare aplicabilă păstrează launcher-capabilities.json, cu hash-ul helper-ului și căile observate.
- Disponibilitatea transportului Android ADB rămâne o verificare separată, legată de rezervare; existența executabilului nu dovedește un dispozitiv conectat sau pornit.
- Testele procesului Android acoperă refuzul, timeout-ul, oprirea limitată și păstrarea cauzelor de curățare fără emulator.

## Identitatea execuției

[Lansatorul colecțiilor](run-whist-collection.ps1) deține validarea bazei și rezervarea evaluării. Uniformizarea precondițiilor și diagnosticului rămâne în [feedback-ul coordonării](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata).

- [Contractul bazei candidatului](../docs/testing/execution/ATF_Collections.md#identitatea-completă-a-bazei-candidatului) validează inventarul complet, hash-urile și copia finală, cu migrare explicită a identității. Criteriile și rezultatele rămân distincte, iar configurația generală nu se umple cu identitățile unor experimente încheiate.

- [Registrul comun](../docs/learning/ATF_EvaluationRegistry.md) serializează rezervările și refuză suprapunerile evaluării între corpusuri. Lansatoarele de diagnostic înregistrează reutilizarea pentru învățare; o rulare întreruptă nu eliberează automat distribuțiile.

## Pregătirea Maven și recuperarea snapshotului

[Recuperarea snapshotului](AtfComponentResume.ps1) validează inventarele originale ale surselor și release-urilor și scrie checkpointuri atomice. [Admiterea Maven](AtfComponentMaven.ps1) verifică separat identitatea pregătirii, clasele compilate, octeții dependențelor și classpathul.

Lansatorul poate reutiliza compilarea după întreruperea etapei de classpath; un classpath alterat reface doar acea etapă, iar clasele schimbate sau o chitanță străină, invalidă ori lipsă cer o nouă pregătire. Maven, Surefire și procesele Node copil primesc spații temporare delimitate sub dosarul extern al rulării; lansatorul restaurează variabilele `TMP`/`TEMP` ale apelantului după fiecare proces. Niciun helper nu rulează jocul și nu schimbă verdictul raportului.

- AtfComponentSelection.ps1 rezolvă și validează selectorii înainte de crearea dosarului de rulare sau staging-ul sursei. [Registrul de guvernanță](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) consemnează contractul și limitele.
- Recipisa este reverificată contra cataloagelor de suite, Gradle și ownership din staging.
- Grupurile proprietare ale release-ului primesc arborele complet păstrat; celelalte selecții explicite omit octeții payload-ului, dar păstrează manifestul complet, identitatea catalogului, controalele de derivă live și preflight-ul artefactelor.
- Grupul legacy atf-tests și selecția implicită păstrează staging-ul complet. Reluarea refuză grupurile care au nevoie de payload-ul absent din workspace-ul original.

## Intrări private de semnare

- [O singură politică a surselor](AtfSigningSourcePolicy.ps1) admite numai metadatele publice de semnare și omite intrările private locale înainte de calcularea hash-urilor.
- [Copierea](Copy-AtfSourceInputs.ps1) validează manifestul complet, căile canonice și absența linkurilor în strămoșii sursei și destinației înainte de scriere.
- Intrările private sunt refuzate chiar și într-un manifest vechi. [Ghidul de semnare](../release-tools/.atf-signing/README.md) definește lista publică permisă și limitele politicii.

## Preflight-ul uneltelor pentru browser

- [Verificările capabilităților browserului](AtfBrowserToolchain.ps1) rulează înaintea generării catalogului Whist, compilării modulelor ori rezolvării dependențelor Pages.
- Java, javac și jar trebuie să fie aplicații rezolvabile și să raporteze Java 17 sau mai nou.
- Pages verifică Maven printr-o probă de versiune delimitată înainte de pregătire; existența executabilului nu este suficientă.

| Graniță | Semnificație |
|---|---|
| Unelte Java | Probele de versiune delimitate califică suportul nivelului Java la căile observate; lansatorul invocă acele executabile rezolvate. |
| Maven | Rulează -version printr-un proces copil cu durată limitată; rezolvarea dependențelor, pluginurile, rețeaua și rularea Maven efectivă rămân verificări separate. |
| Gradle | Validează wrapper-ul versionat, URL-ul distribuției HTTPS, pin-ul SHA-256 și digestul JAR-ului înainte de a porni alt proces; lansatorul înregistrează separat rezultatul taskului Gradle. |
| Eșecul procesului | Refuză unelte lipsă, aliasuri/răspunsuri fără versiune, versiuni vechi, coduri nenule și timeout. Oprește numai procesul copil deținut când este necesar, îl eliberează și păstrează cauzele primare și de curățare. |
| Identitatea sursei | Recipisa și diagnosticele disponibilității/versiunii identifică scriptul de preflight consumat prin SHA-256. Nu reprezintă verdict de APK, randare în browser ori release. |

- Contractul comun de capabilități ale lansatoarelor rezolvă uneltele necesare înaintea probelor de versiune, verifică Java 17+, versiunile runtime Maven și Node și URL-ul HTTPS cu hash-urile SHA-256 ale wrapper-ului Gradle înaintea pregătirii workspace-ului sau Maven. Implementarea este AtfLauncherCapabilities.ps1; [registrul de calificare](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) consemnează contractul și limitele.
- Fiecare rulare aplicabilă păstrează launcher-capabilities.json, cu hash-ul helper-ului și căile observate. Pregătirea workspace-ului și Maven începe după aceste verificări.
- Transportul ADB rămâne o verificare separată, legată de rezervare; existența unui executabil nu dovedește conectarea sau pornirea dispozitivului.
- Componentele controlate înlocuiesc răspunsurile de rezolvare/versiune și portul privat al procesului; matricile de refuz nu cer shell, browser, build ori dispozitiv. Ordinea reală a lansatoarelor și legarea comenzilor rezolvate se verifică separat de disponibilitatea Java reală.
