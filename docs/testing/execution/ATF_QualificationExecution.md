# Execuția și recuperarea calificării

## Pe scurt

Runnerul deține pregătirea izolată, preflight-ul, checkpointurile invocărilor și recuperarea. Evaluatorul RAG consumă dovezile rezultate; nu execută și nu publică versiunea candidată.

- [Ghid de intrare](../ATF_ReleaseQualification.md)

### Dovezi publicate și native

| Intrare | Decizie la reluare |
|---|---|
| Preflight pentru cititori | Verifică topologia și sigiliile candidatului înainte de planificarea invocărilor publicate. |
| Checkpoint publicat | Admite recipisa, raportul original și identitățile capturilor. Execută observațiile afectate, eșuate sau lipsă. |
| Probe izolate de guvernanță | Verifică intrările declarate pentru Git, lansator și documentele construite în test. Cititorii catalogului, ghidurilor și indexului de feedback păstrează selecția proprie. |
| Acceptanță Android punctuală | Leagă profilurile și eșecurile de APK-ul semnat. Preia rezultatele de componentă independent de observațiile native. |
| Execuție LangGraph completă | Verifică cele trei recipise și citește verdictul sigilat. O reluare validă execută zero etape. |

[Acceptanță Android](../ATF_Android.md#focused-android-acceptance) · [Selecția din checkpoint](ATF_CollectionExecution.md#reuse-published-documentation-observations)

### Reluarea unei selecții întrerupte din checkpointul publicat

```mermaid
flowchart LR
    POLICY["Topologia și sigiliile cititorilor"] -->|admite selecția| SEED
    BASE["Checkpoint publicat"] -->|alimentează| SEED["Rezultate PASS și ID-uri rămase"]
    SEED -->|selectează| RUN["Lansator de invocări"]
    RUN -->|înregistrează| SAVE["Checkpoint de invocări"]
    SAVE -.->|reia| RUN
    SAVE -->|leagă| EXTENT["Raport Extent reconciliat și recipisă"]
```

<details>
<summary><strong>Legendă — dovezi și reluare</strong></summary>

- O topologie sau un sigiliu expirat oprește selecția înainte de compilare și de pornirea invocărilor.
- Traseul continuu înregistrează populația admisă și fiecare verdict observat.
- Reluarea citește checkpointul rulării întrerupte și pornește invocările rămase.
- Checkpointul nou păstrează hashurile checkpointului publicat și ale raportului original.
- Un raport provizoriu sau o captură fără verdict sigilat lasă invocarea în așteptare.
- Invocările corpusului citesc sursele din dependențele revizuite. Rotația indexului de artefacte păstrează capturile PASS. O schimbare la unealta corpusului sau la profilul de lucru selectează consumatorii afectați.
- Checkpointul release-tools leagă suita de intrarea proprie în catalog. O invocare cu intrări revizuite poate păstra rezultatul PASS original. O intrare schimbată, un eșec sau lipsa reviziei selectează invocarea pentru execuție.
- Probele controlate de inventar, CLI editorial și recuperare statică citesc implementările declarate și fixture-urile generate. Rotația catalogului păstrează capturile lor PASS. Verificările pe inventarul și catalogul live își păstrează intrările proprii.
- Probele izolate de revizie și recuperare citesc depozite Git temporare și checkpointuri generate. Controlul copierii raportului își păstrează propriile intrări.

</details>

## Orchestrare și poarta de adoptare LangGraph

| Scop | Cale | Rezultat |
| --- | --- | --- |
| Califică un candidat | [Lansatorul de componente](ATF_CollectionExecution.md), apoi [lansatorul RAG determinist](../../../release-tools/scripts/Invoke-ReleaseRag.ps1) | Dovezi canonice și verdict consultativ. |
| Auditează rutele componentelor | [Pilotul opțional de rutare](#rularea-pilotului-opțional-pentru-rutele-componentelor) | Comparație ordonată a reutilizării pentru o încercare înregistrată. |
| Reia verificarea verdictului | [Pilotul opțional de recuperare pe Windows](#rag-verdict-recovery) | Verdict consultativ cu etapele admise reutilizate. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    DIFF["Diff Git fixat"] -->|selectează suitele| RUN["Lansator de componente"]
    RUN -->|asamblează dovezile| DOSSIER["Dosar cu dovezi"]
    DOSSIER -->|alimentează lansatorul| VERDICT["Verdict RAG"]
    VERDICT -->|informează| REVIEW["Responsabilul de livrare"]
    RUN -.->|furnizează înregistrări| SHADOW["Pilot de rutare"]
    DOSSIER -.->|furnizează intrări| PILOT["Pilot Windows"]
    PILOT -.->|reia etapele| VERDICT
```

<details>
<summary><strong>Legendă — calificarea și aria piloților</strong></summary>

- Săgețile continue urmăresc calificarea. PowerShell pregătește sursele, rulează suitele selectate și admite dovezile reutilizabile.
- Dosarul alimentează succesiunea RAG directă: Java `verify-evidence`, evaluarea Node, apoi Java `verify-rag`.
- Săgețile punctate arată diagnozele opționale. Pilotul de rutare citește o încercare încheiată. Pilotul Windows programează etapele rămase ale aceluiași lansator RAG.
- Responsabilul de livrare decide promovarea. Verdictul îi oferă dovezi pentru decizie.

</details>

<details>
<summary><strong>Controale operaționale — spațiu de lucru, suite și rapoarte</strong></summary>

- Ambele lansatoare de calificare pregătesc rădăcina configurată `WHIST_EVIDENCE_ROOT` înainte de pregătirea surselor și resping o cale din checkout. Configurațiile Node de test își creează părintele configurat dacă lipsește, atât la rulare directă, cât și prin RAG.
- `AtfRagGovernanceSuite` acoperă schema, proveniența, preflight-ul Android/GitHub, selecția din diff, izolarea lansatorului, integritatea raportului și sigilarea publicării. Contractul respinge porțile lipsă și verificările fără legătură sau de distribuire live.
- Lansatorul copiază raportul Extent HTML obligatoriu în `component-extent.html` și înregistrează numărul de octeți și SHA-256 în `governance-report-manifest.json`. Suita implicită `AtfQualityGovernanceSuite` înregistrează `NOT_REQUIRED` pentru acest contract de raportare.
- Reutilizarea admite selecții complete de componente. [Reluarea în interiorul unei selecții Maven](ATF_CollectionExecution.md#reluarea-în-interiorul-unei-selecții-maven) reconciliază ID-urile invocărilor originale și reluate pe baza unui checkpoint sigilat și legat de sursă. Produce un raport Extent nou și le păstrează pe ambele originale.

</details>

### Legarea reutilizării componentelor de o încercare

| Înregistrare | Legătură verificată de lansator |
| --- | --- |
| `source-provenance.json` | `-ReuseFrom` înregistrează un GUID nou drept `componentReuseAttempt`. |
| `component-reuse.json` v3 | Producătorul leagă `attempt.id` și `attempt.provenanceSha256`. Lansatorul calculează hash-ul octeților planului și compară SHA-256 cu valoarea producătorului înainte de a folosi o decizie. |
| Recipisa rulării și checkpointul întreruperii | Ambele înregistrează `componentReusePlanSha256`. Reluarea verifică încercarea, proveniența, hash-ul planului și ordinea grupurilor reutilizate înainte de copierea dovezilor. |

Lansatorul de componente scrie primul checkpoint asociat înainte de pornirea Maven sau Gradle.

- **Reluare.** Lista `results` goală arată că execuția încă nu a început și leagă planul verificat de colecțiile păstrate. Reluați prin `-ResumeFrom`. Pilotul de verdict folosește rezultatul după calificarea componentelor și își reia etapele prin recipisele proprii.
- **Navigarea.** Navigarea în catalog se verifică înainte de execuția componentelor. Pilotul de verdict citește raportul Extent final și deciziile sigilate pe invocări. O schimbare a candidatului sau catalogului cere o încercare nouă de verdict. [Corecția de catalog](ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)
- **Evaluare independentă.** La o corecție de catalog pe invocări, evaluarea citește checkpointul original, profilul sigilat în inventarul surselor și raportul Extent reconciliat. Trecerea unui test din execuție în reutilizare în ambele rezumate eșuează la verificarea independentă. [Profilul de decizie](ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)

### Rularea pilotului opțional pentru rutele componentelor

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    INPUT["Înregistrările încercării"] -->|verifică legarea| PLAN["planRoutes"]
    PLAN -->|transmite rutele| COMPARE["compareRecordedReuse"]
    PLAN -.->|salvează la --pause| PAUSE["Checkpoint nativ"]
    PAUSE -.->|restaurează la --resume| COMPARE
    COMPARE -->|afișează rezultatul| OUTPUT["Comparația rutelor"]
```

<details>
<summary><strong>Legendă — rutele și aria checkpointului</strong></summary>

- Înregistrările provin dintr-o singură încercare de componente încheiată. Pilotul citește planul, recipisa originală și, pentru v3, proveniența sursei.
- `MATCH` și `REUSE` indică reutilizarea așteptată. `RUN` și `INVALID` indică execuția planificată.
- Comparația verifică grupurile și ordinea față de `reusedGroups` din recipisă.
- Traseul punctat salvează un tuplu nativ LangGraph după `planRoutes` și reia de la `compareRecordedReuse`.

</details>

| Intrare | Verificare disponibilă |
| --- | --- |
| Plan v3, recipisă și proveniență din aceeași încercare | Verifică legarea încercării. Afișează hash-urile intrărilor, amprenta sursei și ID-ul încercării, cu comparație directă și reluare disponibile. |
| Plan v2 și recipisa originală | Compară rutele istorice. Reluarea din checkpoint cere legarea v3. |
| Comparație încheiată | Codul `0` indică acordul, `2` o diferență, iar `1` o eroare de admitere sau observare. |

<details>
<summary><strong>Comenzi — instalarea pilotului și compararea rutelor</strong></summary>

Copiați [pilotul și fișierul cu dependențe fixate](../../../release-tools/src/test/resources/langgraph-shadow/) într-un director temporar în afara checkout-ului. Folosiți înregistrările unei singure încercări `-ReuseFrom` încheiate.

```powershell
npm ci --prefix $PilotRoot --ignore-scripts --no-audit --no-fund
npm test --prefix $PilotRoot
$Shadow = Join-Path $PilotRoot 'shadow.mjs'
$Inputs = @('component-reuse.json', 'source-component-run.json', 'source-provenance.json') |
  ForEach-Object { Join-Path $RunRoot $_ }
node $Shadow @Inputs
```

</details>

### Oprirea și reluarea pilotului

| Comandă | Ce verifică sau salvează |
| --- | --- |
| `--pause` | Rulează `planRoutes` și scrie tuplul nativ înainte de comparație. Codul `0` confirmă salvarea. |
| `--resume` | Verifică cele trei hash-uri, pilotul, dependențele fixate, încercarea și rutele salvate. Restaurează același fir, execută doar `compareRecordedReuse` și păstrează checkpointul original. |
| Intrări sau checkpoint schimbate | Oprește fluxul la proveniență străină, stare alterată sau limită neașteptată. Fluxul de actualizări LangGraph confirmă nodul executat. |

<details>
<summary><strong>Comenzi — salvarea și restaurarea checkpointului de rutare</strong></summary>

Folosiți intrările v3 și o cale nouă pentru checkpoint într-un director extern existent. Publicarea folosește o legătură directă între fișiere pentru a păstra intact checkpointul existent.

```powershell
node $Shadow --pause $Checkpoint @Inputs
node $Shadow --resume $Checkpoint @Inputs
```

[Checkpointuri LangGraph](https://docs.langchain.com/oss/javascript/langgraph/checkpointers)

</details>

<a id="rag-verdict-recovery"></a>

### Verificarea recuperării verdictului RAG cu acces doar la citire

Catalogul de ownership acceptă formele LF și CRLF ale acelorași octeți la selectarea dependențelor. Admiterea sursei și a recipiselor verifică hashurile originale. O modificare de conținut invalidează reutilizarea ownership-ului, iar graful păstrează verdictul blocat în istoricul încercării.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    RUN["Reluare cu intrări fixate"] -->|run.json există| CHAIN["Lanț de recipise"]
    RUN -->|run.json lipsește| STOP["Refuz"]
    CHAIN -->|respinge modificări sau goluri| STOP
    CHAIN -->|programează etapele lipsă| PENDING["Etape rămase"]
    PENDING -->|admite verdictul| END["Verdict consultativ"]
    CHAIN -->|lanț complet, graful rămâne inactiv| END
    PENDING -->|păstrează ieșirea fără recipisa 02| OLD["Verdict neadmis"]
```

<details>
<summary><strong>Legendă — lanțul de recipise și execuția</strong></summary>

- Rularea pornește din `run.json`. Recipisele leagă etapa, ID-ul rulării și hash-ul înregistrării precedente. Un gol sau o recipisă schimbată oprește lansarea înainte de citirea dovezilor externe.
- LangGraph programează execuția de la prima recipisă lipsă. Lanțul complet returnează verdictul admis fără lansarea grafului sau a comenzilor etapelor.
- Înainte de recipisa 02, reluarea păstrează `verdict.json` ca `unadmitted-verdict-*.json` și rulează evaluatorul. Recipisa 02 și hash-ul exact al verdictului guvernează reutilizarea.

</details>

<details>
<summary><strong>Controale — identitatea fixată și admiterea octeților</strong></summary>

- Inițializează explicit o rădăcină externă nouă. Reluarea cere fișierul `run.json` original. Inițializarea refuză și păstrează o identitate existentă.
- Reluarea verifică din nou identitățile intrărilor și logurile etapelor, apoi SHA-256 exact al verdictului acceptat. Hash-ul și validarea folosesc aceiași octeți.
- Manifestul și planul intern vin din același inventar al candidatului. Un plan extern are hash propriu. Reluarea recitește inventarul.
- Supervizorul Windows serializează recuperarea și închide arborele anterior înainte de reîncercare. Responsabilii livrării controlează execuția suitelor, semnarea, promovarea și publicarea.

</details>

<details>
<summary><strong>Dovezi — checkpointurile calificate ale verdictului</strong></summary>

- Proba Windows întrerupe rularea înainte și după publicarea atomică a fișierului `run.json`, pentru dosare pregătite și blocate. Reluarea refuză o identitate lipsă, apoi execută etapele 01–03 o singură dată de la identitatea publicată. Coordonatorul refuză reluarea concurentă și reinițializarea. Redeschiderea rulării complete nu lansează nicio etapă. [Dovada reluării de la identitatea rulării](../../../release/rag-run-identity-recovery/README.md)
- Proba de admitere pe Windows acoperă dosare pregătite și blocate înainte și după publicarea atomică a recipisei 01. Reia o singură dată admiterea nepublicată, reutilizează recipisa publicată octet cu octet și redeschide dosarul complet cu zero etape lansate. [Dovada reluării admiterii](../../../release/rag-admission-recovery/README.md)
- Proba Windows întrerupe execuția după scrierea verdictului și înainte de publicarea recipisei 02. Verifică păstrarea octeților, reutilizarea admiterii, o singură repetare a evaluării și redeschiderea fără execuții pentru dosarele pregătite și blocate. [Calificarea reluării](../../../release/rag-preseal-recovery/README.md)
- Proba de evaluare pe Windows oprește execuția imediat după publicarea recipisei 02. Reluarea reutilizează admiterea, evaluarea și octeții exacți ai verdictului, apoi execută doar verificarea pentru dosarul pregătit și cel blocat. Redeschiderea dosarului complet nu lansează nicio etapă. [Dovada reluării după publicarea evaluării](../../../release/rag-evaluation-postseal/README.md)
- Proba de verificare pe Windows folosește dosare admise și blocate înainte și după publicarea recipisei 03. Înainte de publicare reutilizează 01 și 02 și repetă o singură dată verificarea neadmisă. Lanțul complet se redeschide fără lansarea etapelor. [Dovada reluării verificării](../../../release/rag-verification-recovery/README.md)

</details>

| Recipise admise la reluare | Etapa următoare din `Invoke-ReleaseRag.ps1` | Recipisă scrisă |
| --- | --- | --- |
| Doar identitatea rulării | `admit-evidence` execută Java `verify-evidence`. | `01-admit-evidence.json` |
| Până la 01 inclusiv | `evaluate` execută Node și scrie `verdict.json`. | `02-evaluate.json` |
| Până la 02 inclusiv | `verify-verdict` execută Java `verify-rag` pe aceiași octeți. | `03-verify-verdict.json` |
| Până la 03 inclusiv | Returnează verdictul admis. | Reutilizează lanțul. |

| Cod de ieșire | Semnificație |
| --- | --- |
| `0` | Java a admis `READY_FOR_HUMAN_REVIEW`. |
| `2` | Java a admis `BLOCKED`. |
| `75` | Pauza la `admit-evidence` sau `evaluate` este sigilată. Reluarea aceleiași pauze reverifică prefixul și lansează zero etape. |
| `1` | Rularea a fost refuzată sau o comandă de etapă a eșuat. |

**Observație GitHub expirată.** Pentru un verdict gata de revizie care include `GITHUB_RETENTION`, reluarea verifică din nou termenul observației. Dacă a expirat, [colectați o observație proaspătă](../ATF_ReleaseQualification.md#retenția-pe-github-după-publicare) și porniți o rulare externă nouă. Fișierul de observație face parte din identitatea intrărilor rulării inițiale.

<a id="restore-qualified-source-for-rag"></a>

#### Reconstruirea sursei publicate

Folosiți dosarul păstrat pentru a relua RAG dintr-un spațiu curat. [Verificatorul instantaneului Git](../../../atf-tests/tools/verify-release-git-snapshot.mjs) restaurează fișierele calificate într-un director extern nou.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    TAG["Tag calificat"] -->|citește obiectele Git| CHECK["Verifică octeții"]
    PLAN["Inventar și rețetă EOL"] -->|fixează octeții| CHECK
    CHECK -->|admite toate fișierele| RESTORE["Instantaneu sursă extern"]
    CHECK -->|detectează diferențe| STOP["BLOCKED"]
```

<details>
<summary><strong>Legendă — reconstrucție din Git</strong></summary>

- Rezolvați local tagul calificat înainte de reconstrucție. Tagul fixează commitul sursă, iar inventarul fixează fiecare fișier.
- Rețeta EOL reface terminatorii de linie calificați. Dacă octeții diferă, destinația rămâne absentă.
- Instantaneul alimentează pilotul de verdict. Verificarea publicării și retenției citește dosarul păstrat.

</details>

| Rulare | Intrări necesare |
| --- | --- |
| Rulare nouă | Folosiți un checkout curat și copiați pilotul din acel checkout, cu SDK-ul fixat. Verificarea octeților include terminatorii de linie. |
| Reluare | Păstrați directorul extern al rulării și căile de intrare. Adăugați `--resume`. |
| Dosar publicat | Adăugați `--github-retention-file` cu o observație proaspătă. Folosiți `--maven` când Maven se află în afara căii implicite. |

<details>
<summary><strong>Comenzi — reconstrucția și reluarea pilotului Windows</strong></summary>

```powershell
$Verifier = Join-Path $ProjectRoot 'atf-tests/tools/verify-release-git-snapshot.mjs'
node $Verifier --repo $ProjectRoot --candidate $CandidateDir `
  --recipe (Join-Path $CandidateDir 'reports/diagnostics/source-reconstruction.json') `
  --restore-source $SourceSnapshotDir --output $SnapshotReceipt

$Recovery = Join-Path $PilotRoot 'release-recovery.mjs'
$RagInputs = @('--run-root', $VerdictRun, '--project-root', $ProjectRoot,
  '--candidate-dir', $CandidateDir, '--source-root', $SourceSnapshotDir,
  '--plan-file', $QualificationPlan, '--github-retention-file', $RetentionReceipt)
node $Recovery @RagInputs --stop-after admit-evidence
node $Recovery @RagInputs --resume --stop-after evaluate
node $Recovery @RagInputs --resume
node $Recovery @RagInputs --resume --publish-completion
```

</details>

După reluarea completă, `--publish-completion` publică atomic `completed-replay.json`. Repetarea cererii verifică recipisa existentă și îi păstrează octeții. O recipisă diferită oprește reluarea. [Calificarea predării locale pe Windows](../../../release/rag-completion-handoff-recovery/README.md)

<a id="delivery-interruption-evidence"></a>

#### Reia o livrare întreruptă

Redeschide jurnalul publicării pentru a reconcilia efectele acceptate și a încheia livrarea rămasă. Probele Windows folosesc un transport simulat și persistent.

```mermaid
flowchart LR
    START["Livrare întreruptă"] -->|redeschide| JOURNAL["Jurnalul publicării"]
    JOURNAL -->|disponibil| RECONCILE["Reconciliază efectele acceptate"]
    JOURNAL -->|blocare rămasă| OPERATOR["Verifică oprirea și deblochează"]
    OPERATOR -->|reîncearcă| JOURNAL
    RECONCILE -->|reia operațiile rămase| VERIFY["Verifică publicarea și octeții"]
```

<details>
<summary><strong>Legendă — recuperarea livrării</strong></summary>

- Jurnalul leagă candidatul și efectele acceptate. Reluarea reverifică identitatea publicării și a fișierelor înaintea scrierilor.
- Jurnalul blocat oprește accesul la transport până când operatorul confirmă oprirea procesului și elimină blocarea rămasă.

</details>

| Punct de întrerupere | Recuperare verificată |
| --- | --- |
| Ciornă creată, confirmare pierdută | Găsește ciorna existentă în inventarul autentificat, înregistrează ID-ul original și reia încărcările rămase. [Recuperarea după crearea ciornei](../../../release/rag-draft-ack-recovery/README.md) |
| APK acceptat | Reutilizează APK-ul acceptat, încarcă fișierul sumei de control și promovează ciorna. [Reluarea încărcării APK](../../../release/rag-apk-upload-recovery/README.md) |
| Fișierul sumei de control acceptat | Reutilizează fișierul cu suma de control potrivită și încheie promovarea fără să îl trimită din nou. [Reluarea încărcării sumei de control](../../../release/rag-checksum-upload-recovery/README.md) |
| Ciornă promovată | Verifică prin citiri publicarea acceptată și ambele fișiere. [Reluarea confirmării promovării](../../../release/rag-promotion-ack-recovery/README.md) |
| Jurnal rămas blocat | Verifică identitatea procesului oprit și elimină blocarea rămasă în fixture înainte de reîncercare. [Recuperarea asistată a blocării](../../../release/rag-journal-lock-recovery/README.md) |

<details>
<summary><strong>Controale — intrări fixate și recuperarea proceselor</strong></summary>

- Rularea fixează HEAD-ul checkout-ului curat, `origin/main` și `origin/main_RO`, hash-ul rutei de citire `origin`, octeții lansatorului și ai pilotului, inventarul candidatului și al surselor, planul, versiunea Node și comanda Maven. O cale Maven absolută fixează și hash-ul executabilului. Fixează și observația GitHub, dacă este furnizată.
- Supervizorul obține o blocare exclusivă `FileShare.None` pe `execution.lock` și se alătură unui obiect Job Windows cu nume înainte să lanseze procesul de lucru. Windows eliberează blocarea când proprietarul iese. O lansare concurentă așteaptă puțin eliberarea blocării.
- Configurează `origin` către gateway-ul care expune ediția RO pregătită înainte de prima etapă. Dacă ruta se schimbă, o reluare respinge recipisele înainte să lanseze etape.
- După o oprire forțată, folosiți `--resume` cu rularea respectivă și intrările fixate. O recipisă lipsă din mijlocul lanțului, o intrare schimbată, un jurnal sau un verdict alterat opresc recuperarea înainte de orice comandă rămasă.
- La o comparație cu arhiva, păstrați verdictul și marcajele de timp originale. O evaluare curentă poate semnala un blocaj dacă dovezile GitHub sau Android au expirat.

</details>

### Resigilarea înainte de verdict

- Lansatorul calculează selecția pe baza intrărilor semnate și admite capturile din checkpointul publicat.
- Pilotul LangGraph compară rutele și reia verdictul după ultima recipisă acceptată. O reluare completă verifică lanțul fără comenzi de etapă.

### Corecții între încercări

- [Reluarea după corecție](ATF_CollectionExecution.md#reviewed-draft-correction) produce recipisa selecției înainte de verdict.
- LangGraph verifică recipisele etapelor acceptate. Un verdict sigilat se poate redeschide fără comenzi de etapă.

Pentru comparația de adoptare, porniți două directoare cu aceleași intrări sigilate.

- LangGraph rulează implicit. Folosiți `--deterministic` pentru coordonarea secvențială pe Windows.
- Checkpointul păstrează modul la reluare. Ambele moduri folosesc aceleași comenzi și același validator.

```mermaid
flowchart LR
    I["Același dosar sigilat"] -->|leagă| V["Verifică fișierele pilotului"]
    V -->|permite| P["Sigilează inventarul intrărilor"]
    V -->|Rulare nouă LangGraph| S["Încarcă SDK-ul"]
    P -->|Determinist| C["Admite dovezi, evaluează, verifică verdictul"]
    P -->|LangGraph| G["Coordonare prin graf"]
    S -->|inițializează| G
    G -->|lansează| C
    C -->|SHA-256| R["Recipise de etapă și verdict"]
    R -->|susține| A["Compară paritatea și durata totală"]
```

<details>
<summary><strong>Legendă — comparația coordonatorilor</strong></summary>

- Cei doi coordonatori execută aceleași trei comenzi de etapă după admiterea intrărilor.
- O rulare LangGraph nouă încarcă SDK-ul în paralel cu calculul amprentelor, după verificarea fișierelor pilotului față de revizia curată. Etapele așteaptă admiterea.
- Recipisele etapelor leagă verdictul și efectele comenzilor de intrările sigilate.
- Folosește durata totală pentru pragul de 5%. Timpii de admitere, de așteptare a SDK-ului și de etapă localizează diferențele.

</details>

Producătorul verifică o etapă nouă o singură dată, înainte de sigilare. Coordonatorul compară rezultatul citit din recipisă cu valoarea verificată. Fiecare reluare reverifică prefixul admis față de dovezile sale.

### Criterii de adoptare

- Păstrează recipisa de reluare lângă bilanțul selecției.
- Urmărește comenzile admise și testele prin recipisele de etapă și numărul invocărilor.

| Condiție | Dovadă necesară |
| --- | --- |
| Reluare verificată | Reverificați ID-ul rulării, amprenta sursei și recipisele dovezilor. Demonstrați refuzul înaintea unei comenzi rămase dacă dovezile sunt invalide. |
| Acoperirea întreruperilor | Testați pe gazde și în puncte de întrerupere reprezentative. Păstrați selecția suitelor și identitățile originale ale rapoartelor și ale rezultatelor JUnit. Detectați repetarea efectelor secundare. |
| Paritatea verdictului | Comparați dosare gata de revizie și dosare blocate prin ambele căi, cu aceleași intrări proaspete. Confirmați reutilizarea etapelor admise și păstrați decizia de promovare la responsabilul de livrare. |
| Costul rulării neîntrerupte | Măsoară fiecare rulare de la pornirea procesului la ieșire pe aceeași gazdă, cu directoare noi și aceleași intrări sigilate. Costul suplimentar față de lansatorul determinist poate fi de cel mult 5%. |
| Costul recuperării | Măsoară procesul `--resume` de la pornire până la ieșire, pe aceeași gazdă și la același punct de întrerupere. Compară medianele deterministă și LangGraph pentru fiecare dosar. Mediana LangGraph trebuie să fie cu cel puțin 20% mai mică. |

Un nod LangGraph reluat poate porni de la început. Aceste praguri se aplică oricărui coordonator al comenzilor reale. [Îndrumarul LangGraph pentru fluxuri](https://docs.langchain.com/oss/javascript/langgraph/thinking-in-graph-api)

- [Reluarea pauzelor sigilate în 0.34.0](../../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
- [Dovezile parității recuperării pe Windows](../../../release/whist-release-recovery/README.md)
- [Măsurarea costului rulării neîntrerupte pe Windows](../../../release/whist-release-recovery/README.md#uninterrupted-cost)
- [Măsurarea costului după încărcarea SDK-ului în paralel](../../../release/whist-release-recovery/README.md#verified-sdk-startup-cost)
- [Evaluarea repetată a sursei pe BLOCKED](../../../release/whist-release-recovery/README.md#blocked-repeated-source-evaluation)
- [Legarea intrărilor într-o fereastră rezervată](../../../release/whist-release-recovery/README.md#blocked-input-binding-exclusive)
- [Instantaneul sursă într-o fereastră rezervată](../../../release/whist-release-recovery/README.md#blocked-source-snapshot-exclusive)
- [Legarea intrărilor la repetarea ordinii inverse](../../../release/whist-release-recovery/README.md#blocked-input-binding-recheck)
- [Recuperarea după evaluare în procese separate](../../../release/whist-release-recovery/README.md#post-evaluation-process-recovery)
- [Încărcarea SDK în paralel la reluare](../../../release/whist-release-recovery/README.md#resume-sdk-overlap)
- [Decizia deschisă și probele controlate](../../feedback/ATF_Governance.md#pilot-langgraph-în-umbră)

## Limitele pregătirii Maven

Pe Windows, monitorizați recipisele închise sau permiteți partajarea la ștergere când citiți un checkpoint activ. Scriitorul invocă înlocuirea atomică de cel mult cinci ori la refuz de acces, cu pauze de 250 ms în total. Un refuz persistent păstrează ultimul checkpoint și blochează admiterea colecției.

[Recuperarea snapshotului](../../../scripts/AtfComponentResume.ps1) deține identitatea sursei și persistența checkpointurilor; [admiterea Maven](../../../scripts/AtfComponentMaven.ps1) deține verificarea claselor compilate, a dependențelor și a classpathului.

Lansatorul componentelor compune aceste verificări. Compilarea validă supraviețuiește unui classpath întrerupt sau alterat, dar clasele schimbate ori chitanțele străine, lipsă sau invalide cer o nouă pregătire. Testele verifică ambele decizii fără Maven sau dispozitiv.


## Snapshot și preflight înainte de Maven

<a id="early-release-metadata"></a>

### Metadatele preliminare ale release-ului

După admiterea controlului sursei, ambele lansatoare verifică metadatele înainte de inventarul surselor, copiere sau Maven. [Inspecția metadatelor](../../../atf-tests/tools/release-metadata-preflight.mjs) verifică identitățile catalogului și destinațiile ghidurilor, decizia E2E activă, inventarul canonic al fluxurilor, căile, contoarele și forma profilului, fără a deschide APK-uri sau rapoarte HTML.

- CLI-ul existent al documentației aplică aceleași reguli editoriale ca guvernanța pentru `artifacts/README.md`; diagnosticele originale rămân în `release-editorial.json`. Guvernanța tuturor documentelor și a notelor publicării rămâne obligatorie ulterior.
- `release-metadata.json` leagă intrările JSON și octeții indexului release-ului. Reverificarea copiei respinge metadatele schimbate înainte de Maven, inclusiv un index valid, dar diferit.
- `PASS` pentru metadate nu reprezintă calificare. Rezultatele originale ale componentelor, hash-urile rapoartelor, octeții livrării și admiterea RAG finală rămân autoritare; diagnosticul focalizat nu poate înlocui un grup primar eșuat.

[Lansatorul de componente](../../../scripts/run-component-suites.ps1) și [lansatorul de guvernanță](../../../scripts/run-atf-governance.ps1) folosesc [aceeași pregătire](../../../scripts/AtfQualificationSnapshot.ps1). Maven compilează și verifică fișierele din aceeași copie temporară.

- Ambele lansatoare scriu artefactele de build într-un depozit Maven privat și citesc dependențele direct din cache-ul comun atunci când este configurat.
- Lansatorul de guvernanță înregistrează calea cache-ului și amprenta SHA-256 în `governance-result.json`. Reverifică amprenta după Maven și respinge modificările. [Configurarea cache-ului](../../../scripts/README.md#precondiții-după-intrare)
- Verificarea probelor publicate citește obiecte Git istorice din checkout-ul indicat, prin commit, fără a citi fișierele live din acesta.

[Preflight-ul directorului temporar](../../../atf-tests/tools/qualification-temp-root.mjs) rulează înaintea probelor de capabilitate/versiune, creării dosarului de rulare, copierii surselor sau apelării Maven. Aceeași ordine se aplică lansatoarelor comune pentru componente și guvernanță și porții Java din `release-tools`; un `TMP`/`TEMP` invalid nu trebuie să lase date de performanță JVM sau alte fișiere în calea de checkout respinsă.

- `TMP`, `TEMP` și directorul ales de sistem trebuie să indice directoare externe existente.
- Controlul verifică atât calea declarată, cât și destinația fizică după rezolvarea linkurilor. Un checkout detectat la oricare dintre strămoși, inclusiv un worktree cu fișier `.git`, produce `QUALIFICATION-TEMP-IN-CHECKOUT`.
- O cale inexistentă, relativă ori inaccesibilă produce `QUALIFICATION-TEMP-INVALID`.
- Lansatorul de guvernanță plasează fișierele temporare Maven și Surefire în spațiul izolat (`maven-temp`) și restaurează `TEMP`/`TMP` ale apelantului. Lansatorul de componente delimitează compilarea Maven, rezolvarea classpath-ului și fiecare suită în directoare din spațiul extern al rulării, restaurând `TEMP`/`TMP` după fiecare proces. Setați `WHIST_QUALIFICATION_TEMP_ROOT` pentru a păstra ambele spații pe discul dorit.
- În Windows, păstrați rădăcina externă configurată scurtă și puțin adâncă pentru a lăsa loc segmentelor imbricate JVM, JUnit și PowerShell. Tratează aceasta doar ca igienă a căilor: nu repară un fixture fără intrări de modul sau un mock executabil care nu respectă contractul lansatorului. Calea rămâne locală mașinii, iar lansatorul îi verifică în continuare destinația fizică.

| Moment | Control și dovadă |
| --- | --- |
| Fixarea | `source-inputs.json` descrie sursele de build. `release-inputs.json` fixează separat toate fișierele din `artifacts/`, inclusiv catalogul și dosarele păstrate. |
| Înainte de Maven | [Preflight-ul](../../../atf-tests/tools/check-release-artifacts.mjs) confruntă numele, octeții și SHA-256 pentru APK-urile din catalog și fișierele lor `.sha256`. `release-preflight.log` păstrează identitățile observate sau cauza refuzului. |
| Închiderea | Inventarul copiei și al checkout-ului se confruntă din nou. Orice fișier adăugat, modificat sau șters invalidează rezultatul, iar receipt-ul indică locul și calea. |

Dosarele release-urilor înregistrate sunt intrări imuabile: nu modificați indexul rapoartelor unei versiuni publicate pentru a adăuga navigare curentă. Adăugați legăturile în catalogul rădăcină sau în dosarul noului candidat, apoi calificați octeții exacți ai candidatului.

`-PinnedSourceInputs` leagă lansarea de lista folosită la selecție. O modificare între plan și execuție oprește procesul înainte de Maven. Amprenta `artifacts/` se păstrează separat, astfel încât dosarul de dovezi să nu intre în amprenta sursei APK.

- [Limita surselor de semnare](../../../release-tools/.atf-signing/README.md) exclude materialul privat local din identitatea surselor și din staging. Aceeași revizie Git trebuie reconstruită cu intrări identice cu sau fără cheie locală.
- Identitatea certificatului public rămâne intrare sursă. Adăugările fără legătură rămân vizibile și invalidează o listă sursă fixată.
- [Controalele de componentă](../../../atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java) verifică reconstrucția, rotația cheii private, manifestele falsificate și căile indirecte.


## Cronologia calificării

| Intrare | Intervale măsurate |
|---|---|
| `timing.json` din lansatoare | Snapshot și preflight, cache, compilare Maven, suite sau lansarea Gradle comună, verificarea rapoartelor, pregătirea și restaurarea Android. |
| Chitanța de lângă HTML | Generarea Extent și auditul HTML în JVM și Android. Gradle măsoară finalizarea și auditul sesiunii. |
| Verdictul RAG și observația GitHub | Durata fiecărei porți RAG, inventarul, descărcarea, hash-urile și confruntarea publicării. |
| [Comandă măsurată](../../../scripts/Measure-AtfReleaseCommand.ps1) | Build APK, semnare, push, publicare sau audit executat separat. Blocul de comandă întoarce un singur cod de ieșire numeric. |

Fiecare etapă are început și sfârșit UTC observate, durată monotonă și rezultat. `REUSED` și `NOT_RUN` au motiv și zero timp de execuție. Pentru procesele care lucrează în paralel, [cronologia](../../../atf-tests/tools/assemble-release-timeline.mjs) calculează reuniunea intervalelor observate și arată separat pauzele.

Cronologia păstrează diferența dintre durata monotonă și intervalul UTC al aceleiași etape.

```powershell
.\scripts\Measure-AtfReleaseCommand.ps1 -Stage apk.build -TimingFile $BuildTiming -Command {
  & $GradleLauncher --offline :app:assembleRelease | Out-Host
  $LASTEXITCODE
}
node .\atf-tests\tools\assemble-release-timeline.mjs $ProjectRoot $TimelineFile @TimingReceipts
```

Alegeți receipt-urile aceleiași calificări, inclusiv verdictul RAG. Cronologia nu deduce durate pentru faze lipsă. [Verificarea înaintea curățării](../../platform/ATF_ReleaseRetention.md#curățarea-locală-după-livrare)

### Măsurarea separată a planificării, componentelor și reluării pilotului

Fixați baza, commitul candidat și inventarul sursei pentru fiecare comparație. Păstrați ieșirile într-un director extern nou. Înregistrați care rulări folosesc un cache încălzit și care pregătesc mediul de la început.

```powershell
.\scripts\Measure-AtfReleaseCommand.ps1 -Stage rag.diff-plan -TimingFile $PlanTiming -Command {
  node .\atf-tests\tools\plan-release-tests.mjs $ProjectRoot $SourceSnapshotDir `
    $SourceInputs $Version $ScopeFile | Out-Host
  $LASTEXITCODE
}
```

| Măsurare | Procedură |
|---|---|
| Planificarea pe diff-ul real | Folosiți un `source-inputs.json` fixat și o cale nouă pentru rezultatul selecției. Păstrați baza, candidatul și grupurile selectate alături de recipisa de timp. |
| Calificarea componentelor selectate | Transmiteți grupurile de componente din selecție și `-PinnedSourceInputs` lansatorului. Folosiți `-ReuseFrom` cu directorul recipiselor admise. Comparați fazele de pregătire, reutilizare și execuție din `timing.json`, alături de plan și de recipisa finală. |
| Observația pilotului cu reluare | Măsurați comparația directă, `--pause` și `--resume` în procese separate, cu aceleași intrări v3. Folosiți căi externe noi pentru checkpoint la repetarea probei. Comparați observațiile directe și reluate și înregistrați durata fiecărui proces. |
| Recuperarea verdictului cu acces doar la citire | Pentru același candidat, aceeași sursă și același plan, comparați lansatorul determinist, graful neîntrerupt și ambele puncte de oprire. Înregistrați fiecare invocare, hash-ul recipisei și durata. Comparați verdictul, trimiterile la dovezi, grupurile selectate și identitățile probelor originale. Păstrați identitățile Extent și JUnit din dosarul de intrare. |

Raportați timpii verdictului cu acces doar la citire separat de calificare. Adoptarea recuperării pentru un set mai larg de comenzi cere aplicarea criteriilor pereche de mai sus pe întregul lor domeniu de execuție.


## Preflight Android

Lansatorul pentru APK semnat folosește implicit `-AdbCommandTimeoutSeconds 0`. Comenzile ADB se pot încheia și își pot goli fluxurile fără termen de execuție impus. O valoare pozitivă activează diagnosticarea cu limită de timp.

| Limită | Regulă de calificare |
|---|---|
| Comandă în execuție | Etapa rămâne în desfășurare până la ieșirea comenzii sau întreruperea de către operator. Citirile Git ale sursei și documentației și probele de capabilități ale lansatorului așteaptă și ele finalizarea. |
| Verificări funcționale | Pregătirea Android verifică observațiile care s-au încheiat. Controalele pentru pornire, API și afișaj, utilizatorul activ, așteptările scenariului și aserțiunile se aplică în continuare. |
| Valabilitatea dovezilor | Observațiile de preflight și publicare păstrează propriile ferestre de valabilitate. Durata unei comenzi în execuție nu prelungește valabilitatea unei observații. |

[Lansatorul responsive](../../../scripts/run-whist-responsive-sanity.ps1) rezervă dispozitivul și rulează [preflight-ul comun](../../../scripts/check-android-release-device.ps1) înainte să copieze sursele sau cache-ul Maven. [Lansatorul pentru APK semnat](../../../scripts/run-whist-signed-e2e.ps1) verifică transportul ADB selectat, deja conectat, imediat după rezervare și înainte de instalare sau interacțiune.

```powershell
$device = @{
    AdbExecutable=$AdbExecutable; Serial=$Serial; AdbServerSocket=$AdbServerSocket
    LeasePath=$LeasePath; LeaseId=$LeaseId; Receipt=(Join-Path $CandidateRun 'android-preflight.json')
    ExpectedApi=$ExpectedApi; ExpectedDisplayProfile=$ExpectedDisplayProfile
}
.\scripts\check-android-release-device.ps1 @device
```

| Control | Criteriu de acceptare |
| --- | --- |
| Rezervare și ADB | Rezervarea activă corespunde serialului și ID-ului. La E2E semnat, dispozitivul cerut trebuie să răspundă deja `device` prin serverul ADB selectat. |
| Boot | `sys.boot_completed` este exact `1`. |
| Profil | API-ul este numeric și corespunde valorii așteptate dacă este specificată. Pentru rezoluție și DPI se compară valorile efective în format `LĂȚIMExÎNĂLȚIME@DPI`, cu `Override` înainte de `Physical`. |

- Pentru un E2E semnat care schimbă starea jocului, folosiți backup cu restaurare verificată sau un utilizator Android secundar temporar. [Scriptul de izolare](../../../scripts/Invoke-AtfAndroidDisposableUser.ps1) cere pachetul absent înainte de instalare și chitanța de eliminare după test, folosind rezervarea existentă și păstrând utilizatorul original.
- APK-ul candidat și rădăcinile `whist.records.runRoot`, `atf.android.artifacts` și `atf.match.evidenceDir` trebuie să fie în afara checkout-ului. Testele refuză directoarele din proiect; instalarea temporară, exporturile de profil și joc, capturile și chitanțele rămân în dosarul extern al rulării. Copia APK-ului trimisă temporar pe Android se șterge după instalare, iar salvările private rămân în utilizatorul temporar până la eliminarea lui.

- Valorile așteptate vin din planul selecției; `ExpectedApi=0` și profilul gol cer observarea unor valori valide. În modul responsive, profilul descrie starea inițială, iar `Profiles` descrie matricea aplicată în scenariu.

- `android-preflight.json` păstrează rezultatul, observația UTC și cauza refuzului. Lansatorul responsive verifică din nou dispozitivul după Maven și păstrează a doua dovadă în `android-preflight-execution.json`.
- Pregătirea utilizatorului Android secundar colectează aceeași dovadă înainte de interacțiune și verifică valabilitatea ei înainte să creeze utilizatorul. Curățarea folosește în continuare identitatea lease-ului și a utilizatorului creat.
- Inventarele utilizatorilor Android acceptă terminatori LF și CRLF ai transportului. ID-urile duplicate, rândurile incomplete și serviciile indisponibile rămân refuzuri; normalizarea nu autorizează niciodată curățarea unui profil neidentificat.


## Recuperarea utilizatorului temporar

[Modulul de deținere](../../../scripts/AtfAndroidUserOwnership.ps1) persistă intenția înainte de `pm create-user` și ID-ul primit înaintea înregistrării pachetului. Implicit, jurnalul persistent este `.imp/local/android-ownership/<creationLeaseId>.json`, sub `WHIST_EVIDENCE_ROOT` sau rădăcina externă implicită a dovezilor. Păstrați jurnalul când eliminați staging-ul regenerabil.

[Componenta de preflight ADB simulată](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java) folosește un port controlat al procesului de producție ca să verifice ordinea apelurilor și să păstreze cauzele originale. Atribuie un timeout transportului ADB doar după ce proba limitată a lansatorului observă intrarea în fixture.

**Preluarea la pornirea E2E pe APK semnat**

- Dacă utilizatorul original a revenit în prim-plan înainte de prima aserțiune, verificați rezervarea activă, utilizatorul temporar existent și SHA-256 exact al APK-ului instalat. Readuceți același utilizator în prim-plan cel mult o dată, fără reinstalare sau creare de utilizator.
- Relansările aplicației vizează explicit utilizatorul temporar și se opresc dacă se schimbă utilizatorul din prim-plan. Un utilizator străin la pornire blochează fluxul. Aserțiunile de produs se execută o singură dată, iar acceptarea rezultatului cere curățare verificată.

| Stare | Acțiune sigură de recuperare |
|---|---|
| `CREATING` | Comparați numele generat cu lista observată a utilizatorilor; refuzați deținerea absentă sau ambiguă. |
| `CREATED` / `READY` | Cereți ID-ul și numele exacte, excludeți utilizatorii originali sau preexistenți, verificați starea pachetului original, apoi reveniți la acesta. |
| `REMOVING` / `REMOVED` | Confirmați eliminarea fără a repeta ștergerea încheiată; refuzați un ID reutilizat de alt utilizator. |

Obțineți o rezervare activă pentru același serial și calea originală a rulării înaintea recuperării. Indicați explicit jurnalul original dacă rezervarea diferă; recreați mai întâi directorul șters la aceeași cale externă. Lista utilizatorilor sau pachetelor imposibil de citit oprește curățarea fără a deduce absența.

`Invoke-AtfAndroidDisposableUser.ps1 -Phase Recover` cere `RunRoot`, `Serial`, `AdbExecutable`, `LeasePath`, `LeaseId` și `OwnershipJournal`. Consemnează ID-urile rezervărilor de creare și recuperare cu `applicationVerdict: NOT_RUN`; nu generează chitanțe de pregătire reușită sau curățare E2E reușită. Jurnalul păstrează erorile de pregătire și curățare; reluați pregătirea doar după confirmarea recuperării deținerii.

- APK-ul Android semnat a fost verificat cu profilul Owner inițial fără pachetele Whist. Profilul de test a fost deblocat, recuperarea a refăcut starea inițială sub aceeași rezervare, iar un profil nou a trecut toate cazurile de stocare. [Dovada profilului temporar](../../../release/android-storage-recovery/README.md#profilul-temporar)


## Reluarea unei calificări

```mermaid
flowchart LR
    PIN["Intrări fixate"] -->|delimitează| ADMIT{"Chitanță de etapă validă?"}
    ADMIT -->|Da| KEEP["Păstrează dovezile acceptate"]
    ADMIT -->|În așteptare| RUN["Execută etapa rămasă"]
    RUN -->|raportează| EXIT{"Încheiată și verificată?"}
    EXIT -->|Da| SEAL["Sigilează rezultatul"]
    EXIT -->|Eșuată sau întreruptă| RETRY["Păstrează diagnosticul · reia etapa"]
```

<details>
<summary><strong>Legendă — admiterea durabilă</strong></summary>

- Verificați din nou chitanța, identitatea sursei și octeții indicați înainte de reutilizare. Dacă se schimbă o intrare, reluați decizia de admitere.
- Sigilați o chitanță de succes doar după finalizarea etapei și trecerea controalelor. După o întrerupere, etapele rămase intră într-o încercare nouă.
- Pilotul opțional LangGraph pentru verdict verifică etapele consecutive deja acceptate. Supervizorul lui protejează deținerea și curățarea proceselor.

</details>

| Dovadă | Când se reutilizează | Când se repetă |
|---|---|---|
| Build și semnare | APK-ul și manifestul de intrări sunt identice, iar verificările de pachet și certificat corespund. | Schimbarea unei intrări de build cere un binar nou și verificarea impactului. |
| Componente | Folosiți dosarul publicat `reports/component` cu receipt-urile și originea lor, prin `-ReuseFrom`. Verificați deciziile pe grup. | Reexecutați grupurile afectate sau invalide. Guvernanța verifică și inventarul release-ului citit. |
| E2E semnat | Păstrați HTML-ul, verdictul, capturile, APK-ul, profilul și dovada de izolare din execuția originală. Confruntați și diferența scenariului înainte de reutilizare. | Rerulați fluxul afectat dacă s-au schimbat binarul, contractul, profilul ori scenariul relevant sau dacă lipsește o dovadă obligatorie. |

Pregătiți copia izolată și depozitul Maven privat înainte să rezervați dispozitivul. Dacă ați configurat cache-ul comun, Maven citește dependențele direct de acolo.

Verificați proveniența claselor compilate și validați captura și raportul la închiderea fiecărui flux. Păstrați referințele la loguri în dosarul extern și chitanțele originale de teardown.


## Rularea și reluarea unui flux pe APK semnat

- Alegeți grupurile din selecția calculată de RAG. Pregătiți un JSON extern cu `releaseVersion`, `groups` și `executionProfile`. Profilul conține `api` (număr), `displayProfile` și `responsiveProfiles` (matricea portrait, separată prin virgule).
- Folosiți aceeași valoare la `e2e.executionProfile` în planul RAG. Din 0.21.5, execuțiile E2E incluse în RAG cer acest profil și chitanțe v2. Dovezile v1 păstrează contractul ediției publicate.

```powershell
.\scripts\run-whist-signed-e2e.ps1 -CandidateDir $CandidateDir `
  -SourceRoot $SourceSnapshotDir -SelectionFile $AndroidSelectionJson `
  -RunRoot $FreshRunRoot -Group $SelectedGroup -ApkPath $ExternalApk `
  -AdbExecutable $AdbExecutable -Serial $Serial -AdbServerSocket $AdbServerSocket `
  -LeasePath $LeasePath -AdbCommandTimeoutSeconds 0

if (Test-Path -LiteralPath (Join-Path $FreshRunRoot 'evidence/e2e-result.json') -PathType Leaf) {
  node .\atf-tests\tools\apply-android-e2e.mjs $CandidateDir $FreshRunRoot
}
```

- Indicați APK-ul candidat deja semnat prin `-ApkPath` și selectați explicit dispozitivul ADB existent. Lansatorul confruntă SHA-256 al APK-ului cu manifestul `PREPARED` înainte să scrie `e2e-reuse.json`. Un rezultat compatibil produce `REUSE` înainte de Maven sau de rezervarea dispozitivului.
- Pentru `RUN`, folosiți staging și cache izolate. Lansatorul verifică perechile JAR/POM și metoda selectată din clasele compilate, apoi apelează Surefire doar pentru acea metodă.
- `-PrepareOnly` se oprește după verificarea compilării, fără Android. La reluare, furnizați directorul său prin `-PreparedFrom`. Reutilizarea cere aceeași amprentă a sursei, același hash APK și aceleași clase compilate și biblioteci.

- Execuția verifică exact cazul JUnit, trace-ul încheiat cu PASS și fiecare captură originală, inclusiv octeții din Extent. Verifică și chitanța de restaurare.
- Importul verifică din nou dosarul acceptat și actualizează manifestul candidatului `PREPARED`. Reluați doar grupurile cu `RUN`; importul le lasă celorlalte raportul și chitanța originale. După import rulați evaluatorul pentru dosarul întreg.


## Acceptanța APK-ului semnat

- Smoke-ul [WhistReleaseSmokeE2eTest](../../../atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistReleaseSmokeE2eTest.java) verifică pachetul instalat, pagina inițială și configurarea fără pornirea altei partide. [Acceptanța licitației](../../../atf-test-android/src/test/java/atf/android/e2e/release/README.md) are un domeniu separat: un prefix real de Whist românesc, recomandare, alegere manuală, dialog și contract restaurat.

| Selecție | Precondiție suplimentară | Criteriu de închidere |
|---|---|---|
| Home și configurare | APK-ul semnat instalat și hash confruntat | Controale vizibile, configurare accesibilă și revenire la pagina inițială. |
| Interfață comună | Utilizator secundar temporar sau backup verificat, cu același APK identificat | Schimbare RO/EN, numele profilului salvat și păstrat la schimbarea limbii și preferințe restabilite după relansare. Anularea profilului este acoperită de selecția de componente. |
| Licitație și restaurare | Rezervare exclusivă și chitanță de izolare, cu teardown verificat | Recomandarea legală rămâne neconfirmată; alegerea manuală supraviețuiește dialogului, iar contractul confirmat și scorurile publice se păstrează după oprirea procesului. |
| Istoric și afișaj | Profil și intrări explicite, cu aceeași identitate a binarului verificat | Coloane, marcaje și accesul la conținut conform diferenței de cod; fixture-urile Debug se disting de execuția APK-ului Release. |

Verificați identitatea APK-ului și limita de izolare a datelor înaintea primei schimbări a aplicației. Un E2E neexecutat rămâne `PENDING`. Auditul static verifică fișierul HTML, iar revizia interactivă verifică accesul și randarea lui.

Porniți lansatorul din rădăcina proiectului. Acesta pregătește copia externă și un depozit Maven privat.

```powershell
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History -ComponentRenderer fallback
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite Display
```

- **Istoric:** raportul suitei selectate conține toate comparațiile capturate; `WORKING_STATE.json` păstrează calea HTML-ului și selecția.
- **Display:** În lansatorul responsive, HTML-ul subsetului de istoric are populație proprie. Pentru raportul complet de componente și proveniență folosiți lansatorul de agregare.
- **Guvernanță:** folosiți [lansatorul izolat](../../governance/README.md#rulare-izolată) și controalele documentelor, frontierelor și livrării afectate. O modificare concurentă invalidează certificarea acelei copii.
- **Promovare:** un rezultat trecut aparține surselor executate. Sursele schimbate ulterior cer evaluarea diferenței și reverificarea relevantă, înaintea build-ului final.

[Strategia comună](../README.md) · [Selecțiile de display](../reporting/ATF_Display.md) · [Procesul livrării](../../platform/ATF_AndroidDelivery.md#procesul-unei-versiuni)


## Profiluri de lucru pentru reluare

Setați `$EvidenceRoot` la un director extern existent și `$Version` la versiunea candidatului. Din checkout-ul calificat, rezervați un subdirector pentru fișiere de lucru și directoare distincte pentru rapoarte, probe și încercările Android.

```powershell
$shortCommit = git rev-parse --short=12 HEAD
$run = Join-Path $EvidenceRoot "$Version-$shortCommit"
$scratch = Join-Path $run 'workspace'
New-Item -ItemType Directory -Path $scratch -Force | Out-Null
$env:TMP = $scratch
$env:TEMP = $scratch
```

Reluați aceeași identitate fixată și același spațiu de lucru verificat, într-un director de rezultate nou. Când se schimbă commitul, APK-ul sau inventarul de intrări, calificați noua identitate și reutilizați numai dovezile eligibile. Salvați verdictul și chitanța fiecărei etape lângă raportul ei.

| Profil de lucru | Pregătire | Condiție de reluare |
|---|---|---|
| Componente | Fixați manifestul surselor și inventarul dosarului activ. Păstrați depozitul Maven privat, clasele, classpath-ul și recipisele de etapă până la finalul livrării. | Refolosiți rapoartele prin planul selecției și hash-urile acceptate. Reutilizarea compilării cere verificarea sursei, claselor și octeților bibliotecilor, inclusiv ai dependențelor comune. |
| Android headless | Păstrați APK-ul semnat și hash-ul, dispozitivul și ruta ADB selectate, profilul API și display și calea rezervării. Dați fiecărei încercări un director propriu. | Reluați doar fluxurile fără dovezi admisibile. Verificați pornirea și afișajul înainte de fiecare flux executat. După întrerupere, confruntați rezervarea și deținerea înainte de a curăța utilizatorul temporar anterior. |
| Publicare | Păstrați verdictul, ID-ul draftului, jurnalul încărcării și hash-urile APK-ului și checksum-ului. | Reluați publicarea din același jurnal după ce reconciliați ID-ul și octeții încărcați. Verificați linkul de pe `main` și reînnoiți observația GitHub când expiră. |

Păstrați profilurile de lucru și cache-urile pe durata reluărilor. După publicare și reconstrucția verificată din Git, păstrați rapoartele finale, chitanțele, rețeta EOL aplicabilă și datele de învățare. Directoarele de build și cache-urile izolate se pot elimina. [Retenția după livrare](../../platform/ATF_ReleaseRetention.md#curățarea-locală-după-livrare)

### Limitele reutilizării și curățării

| Resursă | În timpul calificării | După livrarea verificată |
|---|---|---|
| Dovezi de componentă | Reutilizează numai grupurile admise prin hash-urile surselor, dependențelor și rapoartelor. Păstrează chitanțele și snapshot-urile originale, inclusiv starea sinceră a unei încercări parțial eșuate. | Păstrează rapoartele Extent canonice și toată proveniența necesară verificării lor; clasele compilate și cache-urile private de dependențe sunt regenerabile. |
| Profil de execuție | Lansatorul componentelor transmite `atf.test.run.scope=suite` și proprietățile raportării direct către JVM-ul responsabil. Preflight-ul refuză `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS` și `JDK_JAVA_OPTIONS` moștenite, inclusiv valori doar cu spații, înainte de staging sau Maven. | Păstrează profilul aplicat și diagnosticul său alături de auditul final; elimină lansatoarele temporare după documentarea mecanismului. |
| Dovezi native | Folosește o singură pregătire verificată prin `-PrepareOnly` și `-PreparedFrom`. Reutilizează un flux acceptat numai când APK-ul, sursele relevante, scenariul, profilul și capturile originale satisfac admiterea. | Păstrează identitatea APK-ului semnat, capturile inline și chitanțele de execuție și izolare. Cache-ul pregătirii nu este un rezultat de calificare. |
| Observații ale publicării | Finalizează schimbările payload-ului și publică commitul dovezilor înaintea colectării retenției. Reîmprospătează observațiile expirate sau invalidate fără reconstruirea APK-ului sau reluarea suitelor acceptate. | Păstrează jurnalul publicării, descărcarea verificată și verdictul final. O observație istorică demonstrează starea consemnată, nu disponibilitatea curentă pe GitHub. |
| Reconstrucție Git | Rezolvă local tagul calificat și verifică-i commitul înaintea testării reconstrucției surselor și payload-ului. | Păstrează proba Git și rețeta EOL. Șterge staging-ul numai după `cleanupEligible: true` și verificarea proiecției locale. |

Folosește chitanțele etapelor pentru duratele scurse și precizează dacă măsurătorile se suprapun. Când marcajele UTC și duratele monotone diferă, păstrează-le pe ambele și folosește `elapsedMs` pentru costul măsurat al etapei. Nu afirma o durată integrală sau un câștig de viteză pe baza unor măsurători incomplete ori suprapuse.

- Păstrează starea locală reținută de responsabil în `.imp`, sub rădăcina externă a dovezilor: materialul de semnare, configurația locală a dispozitivului, datele valoroase de învățare și chitanțele finale absente din Git. Curățarea trebuie să excludă acel director și fiecare descendent, inclusiv căile accesate prin linkuri.

- Sursele canonice și depozitul lor Git aparțin checkout-ului proiectului, nu unui director de build dispensabil. Păstrează munca necomisă înaintea refacerii unui checkout; un worktree vechi nu este cache până la inventarierea acelei munci.

### Snapshot Git și proiecția locală

Snapshot-ul surselor înregistrează commitul documentației române revizuite și ambele inventare de documente.

- Verificați că acel commit rămâne publicat în ascendența ramurii române.
- Editările ulterioare ale ramurii nu rescriu perechea imuabilă a release-ului; perechea engleză/română curentă are propria revizie.
- Respingeți textul sursă nerevizuit și traducerile nepublicate, păstrând reproductibilitatea livrării separată de întreținerea documentației.

Controlul Maven rulează separat probele de reconstrucție a surselor și probele de proiecție a ediției publicate. Fiecare proces Node păstrează același termen. Fixture-urile folosesc Git real și directoare izolate, inclusiv pentru octeți cu EOL mixt, payload modificat, editări locale și rotația ediției. [Reconstrucție](../../../atf-tests/tools/release-git-snapshot.test.mjs) · [Proiecție](../../../atf-tests/tools/local-release-sync.test.mjs)

### Reluarea etapelor validate

După întrerupere păstrați directorul încercării și zona de lucru. Lansați din același checkout fixat, cu aceleași `TMP` și `TEMP` ca la pregătire. Folosiți un director nou pentru următoarea încercare.

```powershell
& .\scripts\run-component-suites.ps1 -SourceRoot $ProjectRoot -RunRoot $NextAttempt `
  -ResumeFrom $InterruptedAttempt -PinnedSourceInputs $SourceInputs -Groups $RequiredGroups
```

| Etapă | Ce se validează și ce se reia |
|---|---|
| Identitatea reluării | Lansatorul confruntă amprentele sursei și ale dosarului de release, în copia de lucru și în checkout. Refuză schimbările de inventar și folosirea simultană a aceleiași copii. |
| Încercarea de reutilizare | Verifică ID-ul din proveniență, hash-ul planului original v3 și grupurile reutilizate înregistrate înainte de restaurarea dovezilor. |
| Maven | Fiecare selecție are o chitanță după execuție. Verificați chitanța compilării pentru clase, resurse și JAR-uri și reluați classpath-ul dacă rezolvarea a fost întreruptă. O copie fără manifest valid cere o nouă încercare. |
| Gradle | Fiecare task publică atomic checkpoint-ul după paritatea JUnit și Extent. Un HTML fără checkpoint valid poate explica o întrerupere. Taskul respectiv se rulează din nou. |
| Rapoarte | Rapoartele acceptate își păstrează octeții și proveniența. Selecțiile lipsă, incomplete, corupte sau eșuate rulează în directorul nou. |
| Pregătirea APK-ului semnat | Pregătiți clasele cu `-PrepareOnly` și transmiteți directorul prin `-PreparedFrom`. Verificați SHA‑256 al APK-ului și amprenta sursei înainte să refolosiți clasele și bibliotecile. Fiecare execuție folosește un director JUnit nou. |
| Fluxuri native | Dacă proba a fost produsă integral, importați-o cu `apply-android-e2e.mjs`. Planul refolosește rapoartele acceptate înaintea pregătirii Maven sau a accesului la dispozitiv. |

| Nivel | Verificare a licitației |
|---|---|
| Componentă de joc | Primele patru mâini cu o carte, rotația dealerului, trecerea la două cărți și checkpoint-ul scorului. Alegerea alternativă, prioritatea față de recomandare și persistența contractului se verifică și cu mai multe mărimi de mână. |
| Componentă de driver | Ierarhia XML și o notificare de realizări apărută după începerea derulării. Mock-ul ADB măsoară ordinea observațiilor și numărul de gesturi. |
| E2E pe APK | Recomandarea vizibilă, opțiunea alternativă, dialogul de scor și contractul păstrat după repornirea procesului. Se joacă o singură mână pregătitoare dacă licitația din deschidere este forțată. |


<a id="qualification-journal-failures"></a>

## Eșecurile jurnalului de calificare

[Responsabilul temporizării](../../../scripts/AtfQualificationTiming.ps1) înregistrează separat rezultatul comenzii și publicarea jurnalului. Un eșec de stocare nu poate înlocui excepția originală a comenzii sau transforma un jurnal incomplet în dovadă calificată.

- Eșecurile originale ale comenzii se propagă neschimbate. Atașamentele `ATF_QUALIFICATION_TIMING_FAILURES` păstrează fiecare excepție secundară și faza sa, inclusiv fazele imbricate.
- Eșecul publicării după acceptarea comenzii întrerupe în continuare operația. Codurile native rămân atașate în `ATF_NATIVE_EXIT_CODE`; acceptarea comenzii nu dovedește publicarea jurnalului.
- Înlocuirea atomică păstrează jurnalul anterior până la confirmarea documentului nou. Un fișier `.writing` rămas conține o observație nepromovată și necesită recuperare explicită, legată de sursă.
- Scriitorul injectabil aparține probelor controlate de componentă. Lansatoarele de producție folosesc scriitorul real pe disc; portul nu acordă autoritate de execuție sau calificare.

[Acoperirea de componentă](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/QualificationCostComponentTest.java) combină refuzul real pe disc cu erori de stocare controlate. Păstrează identitatea cauzelor, fazele și rezultatul existent; nu implică dispozitive sau praguri de timp.

### Admiterea observațiilor după o corecție de layout

Proba browser verifică răspunsurile HTTP și geometria randată în aceeași rulare. Leagă recipisa rezultatului de sursa testată și de profilul real de browser. Dovada APK–Chrome pe același dispozitiv leagă și APK-ul semnat, și checkpointul legal comun.

- Planul de release selectează fluxurile native din diff-ul sursei semnate. Modificările motorului comun selectează consumatorii nativi.
- Adaptorul browser are calificare proprie. Workflow-ul de structură a bibliotecilor intră în calificarea GitHub.
- LangGraph compară planul, recipisa și proveniența. O dovadă admisă își păstrează ruta la reluare. O dovadă lipsă sau neconformă revine la producătorul afectat. [Contractul reutilizării](ATF_ReleaseEvidence.md#reutilizarea-dovezilor-de-componentă)
- La o corecție Pages, proba motorului compilat acoperă reluarea înaintea probei APK–Chrome. Verdictul RAG folosește selecția Android calculată din diff, iar dosarul păstrează observațiile pereche în scopul lor declarat. [Fluxul Pages](../../platform/ATF_BrowserPresentation.md)
