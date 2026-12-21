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

Derularea pe mai multe rânduri, traversarea focusului și celelalte configurații rămân de calificat.

- [Recipisa istoricului nativ](evidence/qualification.json)
- [Contractul widgeturilor de scor și istoric](../../whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md#rentz-native-history)
- [Acceptanța rămasă la consumatori](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)
