# Rentz · Editarea nativă a numelui pe Android

## Pe scurt

Pe APK-ul semnat Rentz 0.36.6, proba urmărește tastarea unui nume cu tastatura Android standard, salvarea și recitirea în alt proces al aplicației. APK-ul corespunde manifestului publicat, iar consumatorul din tag folosește AAR-ul comun UI 0.3.

## De la editare la valoarea afișată

Diagrama urmărește introducerea nativă și cele două căi de recitire într-un utilizator Android temporar.

```mermaid
flowchart LR
    DIALOG["Dialogul de nume Rentz"] -->|dă focus| FIELD["Editor nativ"]
    FIELD -->|deschide| IME["Tastatură virtuală"]
    IME -->|atingeri pe taste| TYPED["Textul introdus este vizibil"]
    TYPED -->|salvează| STATE["Eticheta jucătorului salvată"]
    STATE -->|redeschide dialogul| VIEW["Același nume afișat"]
    STATE -->|se păstrează la| COLD["Oprire forțată"]
    COLD -->|proces nou| VIEW
```

<details>
<summary><strong>Legendă — tastare, salvare și repornire</strong></summary>

- Atingerile pe tastatura standard vizibilă introduc text în editorul nativ. Salvarea actualizează eticheta jucătorului.
- Repornirea are loc după ce PID-ul aplicației a dispărut. Dialogul din procesul nou afișează numele salvat.
- Observația cu diacritice urmează calea distinctă de editare prin accesibilitate.

</details>

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| APK publicat | Rentz 0.36.6, `ro.rentzlab.app`, cu SHA-256 și semnatarul verificate față de dosarul publicării. |
| Profil standard | Android API 28, 1080 × 1920 la 440 dpi, cu utilizator temporar și interfața implicită în engleză. |
| Editare și redeschidere | Proba a salvat `Ștefan`, iar editorul nativ afișa valoarea la redeschidere. Rularea originală s-a oprit la verificarea focusului automat după salvare. |
| Tastatură virtuală | LatinIME a primit `A`, `n`, `a` prin atingeri pe tastele vizibile. Editorul gol a afișat `Ana` după cele trei atingeri și din nou după salvare și redeschidere. |
| Repornirea procesului | PID-ul `27606` a dispărut după oprirea forțată. Procesul nou `29317` a afișat `Ana` în eticheta salvată și în dialogul redeschis. Captura PNG și ierarhia XML arată aceeași valoare. |
| Restaurarea dispozitivului | Recipisa de curățare confirmă profilul Owner, inventarul aplicațiilor și afișajul originale. Utilizatorul temporar a fost șters, iar rezervarea dispozitivului a fost eliberată. |

Traseul Rentz prin tastatura standard acoperă tastarea obișnuită cu litere latine. Editarea Unicode anterioară are o dovadă separată.

- [Recipisa calificării native](evidence/cold-restart-and-keyboard.json)
- [Recipisa editării și redeschiderii inițiale](evidence/qualification.json)
- [Contractul UI Android comun](../../whist-lab-app/atf-card-table-ui/README.md)
- [Verificările active ale consumatorilor](../../docs/feedback/platform/ATF_CardUi_Extraction.md#priorități-și-condiții-de-închidere)
