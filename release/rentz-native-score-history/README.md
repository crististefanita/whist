# Rentz · Istoricul nativ al scorului după încheierea mâinii

## Pe scurt

APK-ul Rentz 0.36.6 semnat a consemnat prima mână Tricks la o masă standard cu patru locuri. Istoricul în engleză a afișat valorile Rentz Δ și Σ prin widgetul nativ comun.

## De la mâna încheiată la istoricul redeschis

```mermaid
flowchart LR
    H["Mână Tricks încheiată"] -->|deschide istoricul| G["ScoreHistoryView nativ"]
    G -->|deschide detaliile| D["Detaliile mâinii"]
    D -->|revine la tabel| G
    G -->|închide la joc| R["Același punct de reluare"]
    R -->|redeschide istoricul| G
```

<details>
<summary><strong>Legendă — rândul confirmat și navigarea</strong></summary>

- În sursa publicată, RentzHistoryGrid extinde ScoreHistoryView și primește rânduri de la adaptorul jocului.
- Detaliile afișează aceleași puncte ca rândul din istoric. Închiderea și redeschiderea istoricului păstrează rândul și ordinea jucătorilor.
- Cele două ierarhii Android au octeți identici și includ valorile accesibile pentru Δ și Σ.

</details>

## Primul rând observat

| Jucător | Δ | Σ |
| --- | ---: | ---: |
| You | −10 | −10 |
| Radu | −10 | −10 |
| Vlad | −60 | −60 |
| Dinu | 0 | 0 |

[Derularea și focusul la șase locuri](#rentz-native-history-scroll-focus) extind acoperirea nativă.

- [Recipisa istoricului nativ](evidence/qualification.json)
- [Contractul widgeturilor de scor și istoric](../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md#rentz-native-history)
- [Acceptanța rămasă la consumatori](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)

<a id="rentz-native-history-scroll-focus"></a>

## Derulare orizontală și focus din tastatură la șase locuri

APK-ul Rentz 0.36.6 semnat a încheiat două mâini la o masă cu șase locuri, în engleză, pe profilul Android standard.

```mermaid
flowchart LR
    H["Două rânduri confirmate"] -->|glisează în tabel| S["Nora și Paul vizibili"]
    S -->|glisează antetul înapoi| H
    H -->|Tab| T["Focus pe rândul Tricks"]
    T -->|D-pad jos| W["Focus pe rândul Whist"]
    W -->|D-pad dreapta| C["Focus pe Δ/Σ 30/30 pentru You"]
```

<details>
<summary><strong>Legendă — derulare sincronizată și focus din tastatură</strong></summary>

- Două glisări în tabel au deplasat anteturile Alex și Lia și celulele lor cu aceiași 331 px, iar etichetele mâinilor au rămas fixe. O glisare pe antet a readus coloanele la pozițiile inițiale.
- Tab și săgețile au mutat focusul pe primul rând, pe al doilea și apoi pe celula cu perechea accesibilă 30/30 din al doilea rând.
- Închiderea a revenit la punctul confirmat al mâinii a doua, iar istoricul redeschis a păstrat ambele rânduri.

</details>

- [Recipisa derulării orizontale și a focusului din tastatură](evidence/scroll-focus.json)

<a id="rentz-native-history-accessibility-focus"></a>

## Focusul de accesibilitate și redeschiderea istoricului la patru locuri

APK-ul Rentz 0.36.6 semnat a rulat pe Android API 28, la patru locuri, în engleză și cu profilul standard de ecran. Primele două mâini încheiate, Levate și Dame, au furnizat rândurile reale din istoric.

```mermaid
flowchart LR
    H["Două rânduri din mâini încheiate"] -->|solicită focusul de accesibilitate| F["Rândul mâinii ulterioare"]
    F -->|deschide acțiunea rândului| D["Detaliile aceleiași mâini"]
    D -->|revine la| H
    H -->|se închide la| C["Același punct de joc confirmat"]
    C -->|redeschide istoricul| H
```

<details>
<summary><strong>Legendă — focusul de accesibilitate și identitatea rândului</strong></summary>

- Evenimentul Android de focus de accesibilitate și o citire separată a focusului au identificat ambele al doilea rând, `2 · Queens / Luca`.
- Acțiunea rândului a deschis detaliile mâinii a doua, cu Luca și cele patru perechi de scoruri. Revenirea și redeschiderea într-o fereastră nouă au păstrat ambele rânduri și toate cele opt perechi diferență și total.
- Fiecare dintre cele opt capturi PNG native este încadrată de două citiri XML de accesibilitate. Închiderea probei a restaurat inventarul profilului Owner și a eliberat rezervarea.

</details>

- [Recipisa focusului nativ și a redeschiderii](evidence/accessibility-focus-reopen.json)

<a id="rentz-native-history-vertical-restore"></a>

## Derularea verticală și revenirea din detalii

APK-ul Rentz 0.36.6 semnat a încheiat 15 mâini pe Android API 28, la patru locuri, în engleză și pe profilul standard.

```mermaid
flowchart LR
    SCORE[Scor confirmat] -->|deschide| TOP[Istoric la început]
    TOP -->|derulează| POSITION[Rânduri vizibile după glisare]
    POSITION -->|deschide după identitatea rândului| DETAIL[Detaliile mâinii]
    DETAIL -->|revine la| POSITION
    POSITION -->|închide la| SCORE
```

<details>
<summary><strong>Legendă — identitatea rândului și poziția verticală</strong></summary>

- O glisare verticală a deplasat rândul 3 cu 189 px. Continuarea derulării a făcut vizibil complet rândul 15.
- Revenirea din detaliile rândului `3 · Rentz / Teo` a restaurat pozițiile rândurilor în același dialog. Închiderea și redeschiderea au păstrat jocul confirmat și au deschis un nou istoric de la primul rând.
- Șapte capturi PNG native corespund instantaneelor XML care le încadrează. XML-ul detaliilor confirmă mâna aleasă, iar captura sa surprinde tranziția de ieșire. La final, inventarul original al profilului Owner a fost restaurat și rezervarea dispozitivului a fost eliberată.

</details>

[Dovada derulării verticale și a revenirii](evidence/vertical-restore.json)
