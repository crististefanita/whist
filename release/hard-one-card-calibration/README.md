# Probabilitățile Hard la Whist cu o carte

## Pe scurt

Observația compară estimarea Hard activă cu estimarea din aceeași poziție publică fără licitații. Domeniul este prima mână de o carte în Whist românesc la patru locuri, cu atu întors.

## De la licitație la rezultat măsurat

```mermaid
flowchart LR
    I["Aceleași distribuții fixate"] -->|arată| V["Oferte publice și carte proprie"]
    V -->|alimentează| H["Estimare Hard"]
    V -->|alimentează| B["Estimare fără licitații"]
    I -->|reluare independentă| T["Câștigător din jocul forțat"]
    H -->|se evaluează| S["Eroare Brier pereche"]
    B -->|se evaluează| S
    T -->|dă verdictul| S
```

<details>
<summary><strong>Legendă — calibrare la o carte</strong></summary>

- Fiecare dintre cele 256 de distribuții rulează cu Normal din motor și cu o regulă independentă de licitare după rang și atu.
- Cele două estimări primesc observația aceluiași loc. O reluare independentă verifică adevăratul câștigător din cele patru cărți jucate forțat.
- Compară eroarea pătratică a probabilității la locurile cu oferte anterioare. Reeșantionarea pe distribuții păstrează împreună observațiile corelate.

</details>

## Rezultate

| Politică de licitare | Hard | Bază | Diferență | Interval 95% |
| --- | ---: | ---: | ---: | --- |
| Normal din motor | 0,07567 | 0,07417 | +0,00150 | −0,00543 … +0,00872 |
| Regulă independentă de rang și atu | 0,07325 | 0,07417 | −0,00093 | −0,00811 … +0,00663 |

- Estimările au coincis înainte de prima ofertă. Ambele intervale pentru pozițiile cu oferte anterioare includ zero.
- Rezultatele stabilesc o referință reproductibilă pentru două politici simulate. Calibrarea pe jocuri înregistrate și forța strategică rămân deschise.

- [Recipisa calibrării](evidence/qualification.json)
- [Modelul de decizie](../../docs/ai/ATF_DecisionModel.md#hard-one-card-calibration)
- [Criteriile AI rămase](../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare)
