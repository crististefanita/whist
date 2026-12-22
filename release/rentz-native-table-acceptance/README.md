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
- Pentru acceptanța nativă rămâne de observat debifarea manuală în RO în timp ce aceeași mână este activă. [Criteriile UIX06 rămase](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)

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
- Debifarea manuală în timpul unei mâini active în RO rămâne deschisă.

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

Proba rămâne `BLOCKED` pentru debifarea manuală în aceeași mână.

- [Recipisa disponibilității și a probei native](evidence/rentz-ro-device-readiness.json)
