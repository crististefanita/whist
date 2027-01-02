# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

[Whist Lab 0.38.0 publicat și dovezile calificării](../../artifacts/0.38.0/README.md) · [Calificarea locală înainte de publicare](../../artifacts/qualification/release-rag-0380.json)

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferența Hard, calibrarea pe date observate, progresul strategic și transferul la al doilea adaptor. |
| [Android și Web](ATF_Platform.md) | Istoricul și navigarea nativă, afișarea comună a mesei și comparațiile APK–Chrome. [Verificarea offline a originalelor Web](../../artifacts/qualification/whist-web-acceptance/README.md) |

## ToDo-uri prioritizate

Tabelul ordonează criteriile de acceptanță după scor. Criteriile iOS sunt amânate și vor fi reevaluate la reluarea lucrului pe iOS.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| UI-02 | P1 | 95 | Încheie acceptanța pe dispozitiv pentru 5 locuri / 10 cărți și 3 locuri / 17 cărți. Califică grila fixă pe următorul APK semnat, cu font implicit. Verifică toate opțiunile, confirmarea centrată sub grilă și derularea orizontală limitată la mână. [Registru](ATF_Platform.md#compact-bidding-controls) |
| WEB-07 | P1 | 92 | Compară setările, Realizările, „Joacă din nou” și redeschiderea în EN și RO, cu fontul implicit, în APK și Chrome pe același dispozitiv Android. [Registru și dovezi desktop](ATF_Platform.md#calificarea-pe-același-dispozitiv) |
| WEB-16 | P1 | 90 | Verifică contrastul conturului activ de paginare din Realizări, al rezumatului scorului și al anteturilor de coloană. [Registru și dovezi pereche](ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea și memoria pe un dispozitiv identificat. [Registru](ATF_Platform.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Verifică ancorele, rotunjirea și lizibilitatea cărților și recalifică derularea limitată la mână pe APK-ul Oh Hell publicat. Verifică ținta și spațierea comenzii „Automat” pe APK compact, la dimensiunea implicită a textului. [Registru și dovezi desktop](ATF_Platform.md#shared-card-interface) · [Acoperirea mâinii](../../artifacts/qualification/web-compact-android/README.md#dense-hand-test-coverage) · [Whist și Oh Hell pe APK-ul semnat 0.38.0](../../artifacts/qualification/web-compact-android/README.md#signed-0380-local-android) · [Mâna completă la licitația Oh Hell pe APK-ul semnat 0.38.0](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed) |
| AI-01 | P1 | 50 | Calibrează Hard pe jocuri înregistrate independent și verifică politicile adverse rămase. Confirmă forța strategică pe distribuții independente rezervate, cu adversari reprezentativi. [Dovada de dezvoltare Hard la două cărți](../../artifacts/qualification/hard-two-card-calibration/README.md#hard-self-play) · [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| IOS-01 | P2 | 1 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](ATF_iOS.md#ios-conformance-parity) |

<a id="achievements-human-calibration"></a>

### P2 · Ordinea și pragurile realizărilor

Validează ordinea și pragurile cu jucători umani în RO și EN. [Protocolul de calibrare](../game/ATF_Achievements.md#human-calibration)

## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.

Consemnează propunerile de schimbare a testelor legate de surse în [registrul de guvernanță](../governance/ATF_TestChangeProposals.md).
