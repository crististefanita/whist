# Feedback Whist Lab

## Pe scurt

Priorități deschise și criterii de închidere. [Dosarul versiunii curente](../../artifacts/README.md)

## Registre active

| Arie | Responsabilitate și criterii |
|---|---|
| [Jucători AI](ATF_Ai.md) | Inferența Hard, calibrarea pe date observate, progresul strategic și transferul la al doilea adaptor. |
| [Platforme și interfață comună](ATF_Platform.md) | Calificare pe Android și în browser, cu criterii pentru componentele comune. |
| [Guvernanță](ATF_Governance.md) | Dovezile de publicare, verificarea prin browser și distribuția nativă. |

## ToDo-uri prioritizate

Tabelul ordonează criteriile de acceptanță după scor. Criteriile iOS sunt amânate și vor fi reevaluate la reluarea lucrului pe iOS.

### Praguri de acceptanță și cercetare

| ID | Prioritate | Scor | Criteriu de închidere |
|---|---:|---:|---|
| RPT-04 | P1 | 96 | Rulează ca teste unitare verificările pure de raportare în calificarea normală. Păstrează dovezile de componentă pentru Android, fișiere și publicare, apoi măsoară reducerea pe un APK semnat reconstruit. [Registru](ATF_Governance.md#release-evidence-footprint) |
| WEB-07 | P1 | 92 | Extinde la text mărit în RO/EN verificarea setărilor, Realizărilor, a acțiunii „Joacă din nou” și a redeschiderii pe același dispozitiv APK–Chrome. [Registru](ATF_Platform.md#calificarea-pe-același-dispozitiv) |
| WEB-16 | P1 | 90 | Extinde comparația APK–Chrome pe același Android și diagnosticele widgeturilor la profilurile compacte și cu text mărit. [Registru](ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) |
| AND-03 | P1 | 89 | Califică navigarea sistemului API 37, reluarea, textul mărit și memoria pe un dispozitiv identificat. [Registru](ATF_Android.md#acceptanță-nativă-android-17) |
| UI-01 | P1 | 86 | Califică în Whist configurațiile standard rămase pentru interfața comună, cu verificări de ancore, rotunjiri și lizibilitate a cărților. [Registru](ATF_Platform.md#shared-card-interface) |
| AI-01 | P1 | 50 | Calibrează Hard pe jocuri înregistrate independent și verifică politicile adverse rămase. Confirmă forța strategică pe distribuții independente rezervate, cu adversari reprezentativi. [Registru](ATF_Ai.md#lacune-și-limite-de-calificare) |
| IOS-01 | P2 | 1 | Califică suprafețele pereche rămase, animația intermediară și viewport-ul inițial al mâinilor dense pe iOS și Android. [Registru](ATF_iOS.md#ios-presentation-parity) |
| IOS-02 | P2 | 1 | Califică perechile funcționale și de randare rămase, păstrând rolurile observațiilor și proveniența dovezilor reutilizate. [Registru](ATF_iOS.md#ios-conformance-parity) |

<a id="achievements-human-calibration"></a>

### P2 · Ordinea și pragurile realizărilor

Validează ordinea și pragurile cu jucători umani în RO și EN. [Protocolul de calibrare](../game/ATF_Achievements.md#human-calibration)

## Responsabilitatea schimbării

[Regulile de feedback și închidere](../governance/ATF_Documentation.md#feedback-and-closure) definesc trierea, promovarea contractelor stabile și păstrarea dovezilor.

Consemnează propunerile de schimbare a testelor legate de surse în [registrul de guvernanță](../governance/ATF_TestChangeProposals.md).
