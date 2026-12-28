# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferența Hard, calibrarea pe date observate, progresul strategic și transferul la al doilea adaptor. |
| [Android](ATF_Android.md) | Istoricul scorului pentru alte configurații de locuri și text, afișarea mesei și navigarea de sistem. |
| [Web și interfață comună](ATF_Platform.md) | Comparații APK–Chrome și calificarea interfeței comune de cărți. |

## ToDo-uri prioritizate

Tabelul ordonează criteriile de acceptanță după scor. Criteriile iOS sunt amânate și vor fi reevaluate la reluarea lucrului pe iOS.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| WEB-07 | P1 | 92 | Extinde la text mărit în RO/EN verificarea setărilor, Realizărilor, a acțiunii „Joacă din nou” și a redeschiderii pe același dispozitiv APK–Chrome. [Registru](ATF_Platform.md#calificarea-pe-același-dispozitiv) |
| WEB-16 | P1 | 90 | Compară contururile și contrastul compact rămase și widgeturile APK–Chrome cu text mărit. Corectează decuparea detaliilor mâinii și a atuului în Whist românesc lung la șase locuri. Finalizează comparația etichetelor la trei locuri. Verifică derularea mâinii de 17 cărți și trecerea la AI la trei locuri. Verifică închiderea tactilă pentru numele jucătorului (EN), clasamente (RO). Compară trecerile la 5 locuri. [Registru](ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](ATF_Android.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Verifică ancorele, rotunjirea și lizibilitatea cărților pe configurațiile rămase pe APK și Web. [Registru](ATF_Platform.md#shared-card-interface) |
| AI-01 | P1 | 50 | Calibrează Hard pe jocuri înregistrate independent și verifică politicile adverse rămase. Confirmă forța strategică pe distribuții independente rezervate, cu adversari reprezentativi. [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| IOS-01 | P2 | 1 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](ATF_iOS.md#ios-conformance-parity) |

<a id="achievements-human-calibration"></a>

### P2 · Ordinea și pragurile realizărilor

Validează ordinea și pragurile cu jucători umani în RO și EN. [Protocolul de calibrare](../game/ATF_Achievements.md#human-calibration)

## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.

Consemnează propunerile de schimbare a testelor legate de surse în [registrul de guvernanță](../governance/ATF_TestChangeProposals.md).
