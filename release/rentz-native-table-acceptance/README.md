# Rentz · Ordinea mesei și o mutare legală pe Android

## Pe scurt

APK-ul Rentz 0.36.6 publicat și semnat a rulat prima mână Tricks la o masă cu patru locuri. Observația a folosit profilul standard Android API 28 la 1080 × 1920 și 440 dpi, cu interfața în engleză și Auto play debifat.

## Ordinea locurilor în sens orar

```mermaid
flowchart LR
    Y["You · Jos"] -->|precedă| I["Ion · Stânga"]
    I -->|precedă| L["Luca · Sus"]
    L -->|precedă| R["Lia · Dreapta"]
    R -->|revine la| Y
```

<details>
<summary><strong>Legendă — locuri și rândul la joc</strong></summary>

- Săgețile urmăresc ordinea fizică observată în sens orar, de la jucătorul uman aflat jos.
- După deschiderea levatei, indicatorul PLAYING a trecut de la You la Ion, iar cele patru locuri și-au păstrat poziția.
- Dovada leagă capturile PNG de dinainte și de după atingerea unică, plus o imagine ulterioară fără alte atingeri ale jucătorului.

</details>

## Mutarea legală

| Observație | Înainte de atingere | Imediat după |
| --- | --- | --- |
| Mâna jucătorului | 8 cărți, inclusiv 9♠ | 7 cărți, cu 9♠ scoasă din mână |
| Levata | Goală | 9♠ este singura carte din centru |
| Locul activ | You, jos | Ion, în stânga |

- Captura ulterioară a păstrat aceleași locuri și șapte cărți în mâna jucătorului.
- Instrumentul de ierarhie Android a raportat lipsa nodului rădăcină. La pornire, interfața de sistem a răspuns după acțiunea standard Wait.
- Dispozitivul a revenit la profilul Owner după eliminarea utilizatorului temporar.

- [Recipisa mesei native](evidence/qualification.json)
- [Verificarea interfeței comune](../../whist-lab-app/atf-card-table-ui/README.md#native-table-verification)
- [Acceptanța rămasă la consumatori](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)

<a id="rentz-native-header-autogame"></a>

## Antetul comun și AutoGame în Rentz

APK-ul Rentz 0.36.6 semnat a afișat antetul comun și controlul AutoGame pe Android API 28, la patru locuri, cu profil standard de ecran și text.

```mermaid
flowchart LR
    H["Prima mână salvată"] -->|deschide| EN["Masă în engleză"]
    EN -->|bifează| EC["AutoGame bifat în EN"]
    EC -->|debifează| EN
    EN -->|reia în RO| RO["Masă în română"]
    RO -->|bifează| RC["Joc automat bifat în RO"]
    RC -->|încheie mâna| S["Revizuirea mâinii încheiate"]
```

<details>
<summary><strong>Legendă — controalele afișate și dovezile</strong></summary>

- PNG și XML în EN confirmă bifarea și debifarea, cu Hand 1/32 și Tricks vizibile în antet.
- RO reia aceeași mână cu Mâna 1/32, Levate și Joc automat. Bifarea se vede în PNG. Următoarea captură XML consemnează încheierea mâinii.
- Revizuirea mâinii păstrează progresul și contractul, iar controlul dispare.

</details>

- [Recipisa antetului și a controlului AutoGame din Rentz](evidence/header-autogame.json)

### Legarea AutoGame în limba română

- Șapte verificări ale APK-ului semnat Rentz 0.36.6 urmăresc apelul de debifare. Acesta readuce descrierea de pornire, oprește AutoGame, anulează delegarea umană în așteptare și redesenează masa. [Recipisa verificării binare](evidence/header-autogame-ro-wiring.json)
- Tranziția manuală este documentată în [calificarea în aceeași mână](#rentz-ro-autogame-cycle).

<a id="rentz-ro-autogame-manual-off-attempt"></a>

### Încercarea de debifare manuală în română

```mermaid
flowchart LR
    A["Prima încercare"] -->|se oprește în| P["Selectorul de limbă"]
    B["Reluarea corectată"] -->|revine la| H["Owner înainte de joc"]
    P -->|eliberează profilul de test| R["Restaurare verificată"]
    H -->|eliberează profilul de test| R
```

<details>
<summary><strong>Legendă — încercările pe Android standard</strong></summary>

- Selectorul de limbă a oprit prima încercare. La reluare, Android a părăsit profilul de test înainte de selectarea limbii.
- Ambele profiluri temporare au fost eliminate, iar starea inițială a profilului Owner a fost verificată.
- Încercările s-au încheiat înainte de observarea debifării în mâna activă.

</details>

- [Recipisa încercării native și a restaurării](evidence/header-autogame-ro-attempt.json)

<a id="rentz-ro-android-readiness"></a>

### Disponibilitatea Android și reluarea probei Rentz RO

O singură acțiune „Wait” în SystemUI a închis dialogul. Emulatorul Android API 28 autorizat a trecut verificarea de disponibilitate de 65 de secunde și a deschis APK-ul Rentz 0.36.6 semnat într-un profil temporar.

```mermaid
flowchart LR
    W["Wait în SystemUI"] -->|închide dialogul| A["Lansator stabil timp de 65 de secunde"]
    A -->|admite proba RO la patru locuri| H["Mâna 1/32 activă"]
    H -->|înregistrează atingerea de bifare| T["Observație nativă"]
    T -->|pierde prim-planul Rentz| B["Debifare manuală oprită"]
```

<details>
<summary><strong>Legendă — reluarea probei native Rentz RO</strong></summary>

- PNG și XML arată `Mâna 1/32`, `Levate` și controlul `Joc automat` debifat înainte de atingere.
- Android UiAutomation a raportat `null root node` după prima atingere. Prim-planul a trecut la detaliile aplicației din Android, iar verificarea de prim-plan a împiedicat debifarea manuală.
- Închiderea probei a eliminat profilul temporar și a confirmat restaurarea stării anterioare a profilului Owner.

</details>

Proba s-a oprit înainte de confirmarea debifării în aceeași mână.

- [Recipisa disponibilității și a probei native](evidence/rentz-ro-device-readiness.json)

<a id="rentz-ro-foreground-qualification"></a>

## Prim-planul Rentz după atingerea de bifare

ActivityManager a atribuit aplicației Messaging deschiderea anterioară a ecranului cu detalii despre Google Play Services în profilul Android temporar. Inițializarea profilului oprește acum Messaging împreună cu celelalte pachete din fundal.

```mermaid
flowchart LR
    M["Solicitarea anterioară de la Messaging"] -->|a deschis| A["Detalii despre Google Play Services"]
    D["Profil temporar deținut de probă"] -->|oprește Messaging| R["Rentz RO ajunge la prima mână"]
    R -->|primește atingerea protejată| T["Atingere pe controlul Joc automat"]
    T -->|păstrează Rentz în prim-plan| F["Aceeași activitate la 0,17 s și 0,52 s"]
    F -->|captura nativă ulterioară arată| S["Punctajul mâinii"]
```

<details>
<summary><strong>Legendă — izolarea pachetelor și dovada prim-planului</strong></summary>

- Prima reluare s-a oprit la o solicitare separată de detalii ale aplicației, de la Nexus Launcher, înainte de pornirea Rentz. A doua a ajuns la mâna activă și a întâlnit un nod rădăcină nul înaintea atingerii.
- Verificarea focalizată a folosit APK-ul Rentz 0.36.6 semnat, la patru locuri, pe profilul standard Android API 28. Fereastra, activitatea reluată, utilizatorul temporar și procesul aplicației au coincis la ambele observații.
- Primul PNG după atingere arăta încă controlul Joc automat debifat. O captură ulterioară arăta punctajul mâinii, iar verificarea de siguranță a oprit a doua atingere.

</details>

ActivityManager nu a înregistrat deschideri sau reluări ale ecranului de detalii în proba focalizată. Închiderea probei a restaurat inventarul profilului Owner și a eliberat rezervarea.

O încercare ulterioară surprinde ambele tranziții. [Calificarea PNG și XML în aceeași mână](#rentz-ro-autogame-cycle)

- [Recipisa prim-planului și a restaurării](evidence/rentz-ro-foreground-qualification.json)

<a id="rentz-ro-autogame-cycle"></a>

## Bifarea și debifarea Joc automat în aceeași mână Rentz RO

APK-ul Rentz 0.36.6 semnat a rulat pe Android API 28 la patru locuri, cu profilul standard de ecran. Ambele atingeri au fost observate în prima mână activă Levate, în română.

```mermaid
flowchart LR
    O["Mână activă RO · Joc automat debifat"] -->|bifare| C["Aceeași mână · Joc automat bifat"]
    C -->|debifare| U["Aceeași mână · Joc automat debifat"]
    O -->|înregistrează perechea| E["PNG nativ și XML de accesibilitate"]
    C -->|înregistrează perechea| E
    U -->|înregistrează perechea| E
```

<details>
<summary><strong>Legendă — captură și acceptanță nativă</strong></summary>

- Fiecare PNG este încadrat de două observații XML de accesibilitate. Mâna, contractul, fereastra și controlul activ au coincis în toate cele trei etape. Primul și ultimul PNG sunt identice octet cu octet.
- Adaptorul de test a folosit Android UiAutomation pentru arborele de accesibilitate și captura nativă a APK-ului semnat. Fiecare fișier exportat a fost verificat față de amprenta de pe dispozitiv.
- Proba a rulat într-un profil temporar. Închiderea a restaurat inventarul profilului Owner și a eliberat rezervarea.

</details>

- [Recipisa calificării PNG și XML în aceeași mână](evidence/rentz-ro-autogame-cycle.json)

<a id="rentz-native-achievement-notice"></a>

## Dialogul de realizări la încheierea mâinii

APK-ul Rentz 0.36.6 semnat a afișat panoul de progres la realizări după prima mână jucată manual, la patru locuri, în engleză și la scara Android standard. Prima mână completă a fost deblocată, iar progresul pentru trei contracte a devenit 1/3. Închiderea lui a păstrat vizibile aceleași patru scoruri.

[Dovada dialogului nativ de realizări Rentz](evidence/rentz-native-achievement-notice.json)
