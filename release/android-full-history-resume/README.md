# Istoricul Android complet și reluarea partidei active

## Pe scurt

APK-ul Whist semnat și instalat a fost verificat pe Android API 28 în portret, cu text la dimensiunea implicită. Proba a reluat prin meniul aplicației o partidă de test legală de Whist românesc la patru locuri, cu interfața în engleză.

## Dovezi

- Dialogul nativ a afișat 92 de celule încheiate și patru în curs, cu trei cărți jucate în mâna 24. Salvarea a fost identică octet cu octet înainte de ieșirea din activitate, după oprirea ei și în noul proces al aplicației.
- Ultima carte a fost jucată prin comanda aplicației. Dialogul final a afișat toate cele 96 de celule din 24 de mâini, cu 28 de contracte îndeplinite și 68 ratate. Proba a derulat dialogul nativ la fiecare deschidere.
- Dovezile păstrate includ șase PNG-uri, arborii de accesibilitate și salvările din timpul și de la finalul partidei. Recipisa leagă dimensiunile și hashurile de APK-ul semnat și de ambele ediții ale sursei.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul istoricului](../../docs/game/ATF_ScoreHistory.md)

<a id="whist-native-history-scroll-and-focus"></a>

## Derularea și accesibilitatea istoricului nativ Whist

APK-ul Whist Test 0.34.0 semnat a încheiat zece mâini de Whist românesc la patru locuri, în engleză, pe Android API 28 cu profilul standard.

```mermaid
flowchart LR
    SCORE["Scorul mâinii 10"] -->|deschide| HISTORY["Istoric la primul rând"]
    HISTORY -->|derulează la| ROWS["Rânduri din program"]
    ROWS -->|mută focusul la| FOCUS["Celulă din mâna 4"]
    ROWS -->|închide la| SCORE
    SCORE -->|deschide| RULES["Detalii de punctaj"]
    RULES -->|revine la| SCORE
```

<details>
<summary><strong>Legendă — derularea, focusul și traseele ecranelor</strong></summary>

- O glisare verticală a deplasat uniform cu 164 px cele 32 de grupuri de scor vizibile, cu antetele Cards, B și P și legenda fixe. Proba a reconciliat toate cele 40 de celule confirmate. Ultimul rând din program a afișat mâna 24 în așteptare.
- Evenimentul Android și citirea independentă a focusului au indicat aceeași celulă a jucătorului You din mâna 4. Închiderea a păstrat toate cele patru scoruri ale mâinii 10. Redeschiderea a creat un istoric nou de la primul rând.
- Whist deschide detaliile de punctaj din pagina de scor. Proba semnată anterioară acoperă premiile de serie confirmate, cu aceleași surse de scor și proiecție în APK-ul verificat. [Dovezile semnate pentru serii](../web-paired-play-history/README.md)
- Opt capturi PNG native corespund instantaneelor XML care le încadrează. În Hold’em 0.20.0, istoricul acțiunilor este registrul nativ de pariuri, identificat prin APK-ul publicat și sursa de referință.

</details>

[Dovada calificării native UIX05](evidence/uix05-native-history.json)
