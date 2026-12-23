# Uneltele laboratorului AI

## Pe scurt

Uneltele Node.js aparțin modulului JVM `ai-lab` și verifică datele sau mecanismele de învățare offline. Ele păstrează separat observația actorului, datele complete ale oracolului și rezultatele evaluării.

Implementarea și testele fiecărui mecanism stau împreună, grupate pe responsabilitate. Sarcina Gradle `:ai-lab:testTools` rulează testele locale; experimentele pe corpusuri externe se activează separat.

## Fluxul datelor

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    GAMES["Partide declarate"] -->|validează prin| CORPUS["Corpus"]
    CORPUS -->|alimentează| ANALYSIS["Diagnostic"]
    ANALYSIS -->|propune| MODEL["Model candidat"]
    MODEL -->|se califică prin| GATE["Protocol offline"]
```

<details>
<summary><strong>Legendă: analiză și promovare</strong></summary>

- Validatorul verifică regulile și scorul înaintea interpretării rezultatelor.
- Diagnosticul motivează o regulă sau un candidat; promovarea cere componente independente și evaluarea rezervată din protocol.

</details>

## Organizare

| Director | Responsabilitate |
|---|---|
| [corpus](corpus) | Schema partidelor, curatorul, analiza corpusului activ și extragerea exemplelor. |
| [patterns](patterns) | Descrierea onorurilor și calibrări descriptive pe date de dezvoltare. |
| [bidding](bidding) | Caracteristici, modele de licitare, generare controlată și șablonul Java identificat. |
| [learning](learning) | Compoziția loturilor și evaluarea protocoalelor ori arenei. |
| [diagnostics](diagnostics) | Divergențe, presiune contextuală și răspunsuri finite. |
| [qualification](qualification) | Criterii explicite pentru corecții locale și caracteristici candidate. |
| [testing](testing) | Constructor determinist de partide legale pentru componente, fără citirea arhivei. |

[Validatorul bazei candidatului](qualification/WhistCandidateSource.psm1) păstrează inventarul complet al surselor și verificarea copiei finale. [Contractul manifestului](../../../docs/testing/execution/ATF_Collections.md#identitatea-completă-a-bazei-candidatului) deține migrarea, hash-ul canonic și delimitarea dintre bază și candidat; componentele sale folosesc directoare temporare construite, fără partide arhivate.

[Registrul expunerii](qualification/whist-evaluation-registry.mjs) coordonează loturile între corpusuri și păstrează reluarea ca expunere cunoscută. [Contractul registrului](../../../docs/learning/ATF_EvaluationRegistry.md) definește identitatea, importul istoricului, blocarea și recuperarea după întrerupere.

- **Mecanism generic:** [intersecția intervalelor](qualification/half-open-interval.mjs) este pură și primește intervale întregi semi-deschise.
- **Adaptor de domeniu:** Whist păstrează spațiul distribuțiilor, validarea seed-urilor și persistența; [lecțiile transferabile](../../../docs/learning/ATF_PolicyEvolution.md#lecții-transferabile-către-alte-jocuri-și-produse) explică această graniță.

Curatorul și compozitorul loturilor pereche folosesc aceeași [pregătire privată și publicare exclusivă](qualification/atomic-directory.mjs). [Contractul publicării](../../../docs/learning/ATF_Corpus.md#publicarea-atomică-a-uneltelor) definește intrările imuabile, vizibilitatea directorului final, păstrarea erorilor și recuperarea explicită după o oprire brutală.

## Verificare

Din directorul `whist-lab-app` al unei copii temporare complete a proiectului, cu Java, Node.js și dependențele Gradle disponibile local:

```powershell
.\gradlew.bat -p algorithm-build :ai-lab:testTools --offline --no-daemon
```

Fixture-ul pentru lansarea colecțiilor folosește intrările fixate ale wrapperului și inventarul de surse. Fluxul normal rulează proba corpusului într-un proces Node cu heapul declarat în profil. [Calificarea pe Windows](../../../artifacts/qualification/whist-focus-selection/evidence/test-tools.json)

- **Rezolvare:** Gradle execută Node din rădăcina copiei proiectului. Importurile și resursele uneltelor se rezolvă față de fișierul care le deține; intrările CLI și destinațiile externe sunt declarate de apelant.
- **Date locale:** testele de [corpus](corpus/whist-corpus.test.mjs) și de [curator](corpus/whist-active-corpus.test.mjs) folosesc [partide construite](testing/legal-game-fixture.mjs), cu distribuire, licitații, joc legal și scor calculate separat de validator. Fișierele temporare aparțin testului. `--offline` cere separat dependențe Gradle disponibile local.
- **Reproductibilitate:** identitățile semantice ale înregistrărilor se păstrează la mutarea fizică a sursei. Capturile vechi se reproduc din copia lor identificată, iar directoarele externe nu sunt rescrise prin această organizare.

- **Straturile publicării:** [Testele unitare pure ale publicatorului](qualification/atomic-directory.test.mjs) verifică granițele sistemului de fișiere fără Extent. Componentele normale [pentru corpus și perechi](testing/corpus-publication.test.mjs) folosesc partide legale construite, comparații de octeți și eșecuri controlate cu o limită de heap Node de 128 MiB. O componentă separată cu 256 de înregistrări de arhivă generate rulează curatorul de producție sub limita de 256 MiB pentru old-space și înregistrează RSS-ul procesului, heap-ul eșantionat, parcurgerea, octeții copiați și publicarea. Suita primară de orchestrare publică aserțiunile și intrările adaptorului Java fără imagini.

[Modulul AI](../README.md) · [Protocolul](../../../docs/learning/README.md) · [Colecții](../../../docs/testing/execution/ATF_Collections.md)

## Limite și calificare

Datele construite califică mecanismul și refuzurile sale; nu sunt partide noi pentru demonstrarea progresului strategic. Replay-ul arhivei folosește intrarea separată din [contractul corpusului](../../../docs/learning/ATF_Corpus.md#utilizare), cu fișier și SHA-256 declarate. Nicio arhivă nu se selectează implicit în componente.

[Contractul sarcinii declarate](../../../docs/learning/ATF_Corpus.md#calificarea-sarcinii-declarate) deține verificările de volum și de reluare după întrerupere.

[Protocolul](../../../docs/learning/README.md) deține expunerea loturilor și promovarea. Notele și rezultatele unei evaluări rămân externe; registrul expunerii nu certifică automat celelalte unelte.
