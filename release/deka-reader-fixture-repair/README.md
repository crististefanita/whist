# DEKA · Fixture-ul pentru selecția cititorilor

## Pe scurt

- Fixture-ul Whist urmează traseul Chess de la responsabilul sursei la selecția executabilă și dovezile păstrate.
- Fixture-ul inițial aștepta trei grupuri după schimbarea unui cititor fără sigiliu. Admiterea conservatoare le-a rulat pe toate șapte.
- Controlul cu sigiliu revizuit folosește un cititor admis și verifică selecția precisă și reutilizarea.

## Controale

| Control | Selecție așteptată |
| --- | --- |
| Schimbare doar de cod în cititorul Android | Trei grupuri rulează și patru reutilizează rapoartele originale. |
| Schimbare de cod și actualizarea sigiliului revizuit pentru cititorul de guvernanță a documentației | Aceleași trei grupuri rulează. Celelalte patru păstrează octeții originali ai rapoartelor Extent și ai recipiselor, inclusiv identitățile JUnit. |
| Schimbare de sigiliu fără cititor corespondent | Rulează toate cele șapte grupuri. |

<a id="concurrent-reader-selection"></a>

## Proba Maven concurentă

```mermaid
flowchart LR
    accTitle: Verifică selecția cititorilor când EN și RO rulează concurent
    accDescr: Cache-ul Maven comun alimentează ambele suite de proprietate, care înregistrează dovezi JUnit și Extent independente.
    CACHE["Cache Maven comun"] -->|alimentează| EN["Suita EN"]
    CACHE -->|alimentează| RO["Suita RO"]
    EN -->|înregistrează| EVIDENCE["JUnit și Extent"]
    RO -->|înregistrează| EVIDENCE
```

<details>
<summary><strong>Legendă — proba concurentă</strong></summary>

- Suitele Maven rulează offline pe intervale suprapuse și folosesc cache-ul comun în regim doar pentru citire.
- Selecția cititorilor revizuiți din RO folosește termenul standard de două minute. Selectorul și aserțiunile probei sunt păstrate.
- Recipisa leagă rezultatele suitelor complete de reviziile sursă și consemnează suprapunerea observată.

</details>

- [Calificarea Maven concurentă](evidence/maven-reviewed-reader-selection.json)

- [Recipisa de calificare](evidence/qualification.json)
- [Calificarea reutilizării documentației prin Maven](evidence/maven-documentation-reuse.json)
- [Arhitectura executabilă Whist](../../docs/governance/ATF_ExecutableKnowledge.md)
- [Matricea executabilă Chess](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)
