# Rentz · Editarea nativă a numelui pe Android

## Pe scurt

Proba consemnează editarea unui nume obișnuit, salvarea și redeschiderea imediată în APK-ul semnat Rentz 0.36.6. APK-ul corespunde manifestului publicat, iar consumatorul din tag folosește AAR-ul comun UI 0.3.

## De la editare la valoarea afișată

Observația nativă urmărește valoarea vizibilă într-un utilizator Android temporar, la profil standard.

```mermaid
flowchart LR
    DIALOG["Dialogul de nume Rentz"] -->|dă focus| FIELD["Editor nativ"]
    FIELD -->|editează| NAME["Nume cu diacritice"]
    NAME -->|salvează| STATE["Eticheta jucătorului"]
    STATE -->|redeschide dialogul| VIEW["Același nume afișat"]
```

<details>
<summary><strong>Legendă — editare și redeschidere</strong></summary>

- Proba folosește APK-ul publicat și verificat și observă editorul prin accesibilitatea Android.
- Numele salvat se verifică în eticheta jucătorului și în valoarea afișată la redeschiderea dialogului.
- Recipisele de restaurare leagă sesiunea temporară de dispozitiv și configurația originală a profilului Owner.

</details>

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| APK publicat | Rentz 0.36.6, `ro.rentzlab.app`, cu SHA-256 și semnatarul verificate față de dosarul publicării. |
| Profil standard | Android API 28, 1080 × 1920 la 440 dpi, cu utilizator temporar și interfața implicită în engleză. |
| Editare și redeschidere | Proba a salvat `Ștefan`, iar editorul nativ afișa valoarea la redeschidere. Rularea originală s-a oprit la verificarea focusului automat după salvare. |
| Restaurarea dispozitivului | Recipisele de curățare și de recuperare a serviciului de pachete confirmă profilul Owner, inventarul aplicațiilor și configurația afișajului originale. |

Repornirea procesului și traseul complet al tastaturii virtuale rămân de calificat.

- [Recipisa observației](evidence/qualification.json)
- [Contractul UI Android comun](../../whist-lab-app/atf-card-table-ui/README.md)
- [Verificările active ale consumatorilor](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)
