# Istoricul Android complet și reluarea partidei active

## Pe scurt

APK-ul Whist semnat și instalat a fost verificat pe Android API 28 în portret, cu text la dimensiunea implicită. Proba a reluat prin meniul aplicației o partidă de test legală de Whist românesc la patru locuri, cu interfața în engleză.

## Dovezi

- Dialogul nativ a afișat 92 de celule încheiate și patru în curs, cu trei cărți jucate în mâna 24. Salvarea a fost identică octet cu octet înainte de ieșirea din activitate, după oprirea ei și în noul proces al aplicației.
- Ultima carte a fost jucată prin comanda aplicației. Dialogul final a afișat toate cele 96 de celule din 24 de mâini, cu 28 de contracte îndeplinite și 68 ratate. Proba a derulat dialogul nativ la fiecare deschidere.
- Dovezile păstrate includ șase PNG-uri, arborii de accesibilitate și salvările din timpul și de la finalul partidei. Recipisa leagă dimensiunile și hashurile de APK-ul semnat și de ambele ediții ale sursei.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul istoricului](../../../docs/game/ATF_ScoreHistory.md)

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
- Opt capturi PNG native corespund instantaneelor XML care le încadrează.

</details>

[Dovada calificării native UIX05](evidence/uix05-native-history.json)

<a id="five-seat-native-history-marks"></a>

## Licitații de zero și marcaje de serie la cinci locuri

APK-ul Whist 0.34.0 semnat din canalul Test a deschis un checkpoint legal al mâinii 10 la cinci locuri pe Android API 28, în engleză, cu text la scara standard. Derularea orizontală nativă a expus ultima coloană de scor la fiecare deschidere.

| Loc | Licitat | Levate | Total `P` | Ajustare de serie |
|---:|---:|---:|---:|---:|
| 0 | 0 | 2 | −16 | −5 |
| 1 | 1 | 1 | 67 | +10 |
| 2 | 0 | 0 | 68 | +10 |
| 3 | 2 | 2 | 66 | +10 |
| 4 | 1 | 1 | 62 | +10 |

- La ambele deschideri, zero-ul ratat a avut o tăietură roșie și cifra lizibilă. Zero-ul îndeplinit a rămas lizibil și fără tăietură. Rasterul a măsurat 180 de pixeli ai tăieturii pentru zero-ul ratat și zero pentru cel îndeplinit.
- Toate cele cinci contururi au rămas în celulele `P` ale mâinii 10. Cele zece celule vecine din mâinile 9 și 11 au rămas nemarcate. Checkpointul admis a rămas identic după redeschidere.
- Patru capturi PNG originale cu XML pereche acoperă ambele poziții orizontale la fiecare deschidere. Recipisa leagă cele 34 de regiuni măsurate de APK, fixture și edițiile sursă.

[Dovada marcajelor la cinci locuri](evidence/five-seat-history-marks.json) · [Contractul istoricului](../../../docs/game/ATF_ScoreHistory.md)

<a id="six-seat-native-history-marks"></a>

## Licitații de zero și marcaje de serie la șase locuri

APK-ul Whist 0.34.0 semnat din canalul Test a reluat o salvare legală la șase locuri pe Android API 28, în portret, cu interfața în engleză și text la scara standard. La ambele deschideri, o glisare verticală a adus în cadru mâinile 10–12, iar derularea orizontală a afișat ultimele două locuri.

| Loc | Licitat | Levate | Total `P` | Ajustare de serie |
|---:|---:|---:|---:|---:|
| 0 | 0 | 2 | −17 | −5 |
| 1 | 1 | 1 | 71 | +10 |
| 2 | 0 | 0 | 67 | +10 |
| 3 | 2 | 2 | 70 | +10 |
| 4 | 0 | 0 | 69 | +10 |
| 5 | 1 | 1 | 67 | +10 |

- În mâna 11, cifra zero a licitației ratate a rămas lizibilă, iar tăietura a acoperit 180 de pixeli roșii. Cele două licitații de zero îndeplinite au rămas lizibile, cu zero pixeli de tăietură la ambele deschideri.
- La fiecare deschidere, cele șase contururi de serie au rămas în celulele `P` corespunzătoare, iar cele douăsprezece celule `P` din mâinile vecine au rămas nemarcate. Salvarea a rămas identică octet cu octet la închiderea și redeschiderea dialogului în aceeași sesiune.
- Patru capturi PNG originale cu XML pereche acoperă ambele poziții orizontale la fiecare deschidere. Recipisa leagă 42 de măsurători raster de APK, salvarea de test și edițiile sursei.

[Dovada marcajelor la șase locuri](evidence/six-seat-history-marks.json)

<a id="romanian-standard-history-marks"></a>

## Marcajele istoricului în română la text standard

APK-ul semnat Whist 0.35.1 Test a redeschis ambele checkpoint-uri în română, pe Android API 28 în portret, la text standard.

| Locuri | Mână | Contururi de serie în rând | Celule `P` vecine fără contur |
| ---: | ---: | ---: | ---: |
| 5 | 10 | 5 | 10 |
| 6 | 11 | 6 | 12 |

- La ambele deschideri, licitațiile de zero ratate au păstrat tăietura vizibilă, iar cele îndeplinite au rămas fără marcaj.
- La fiecare deschidere s-au capturat ambele poziții orizontale. XML-ul dinaintea și de după fiecare PNG confirmă celulele afișate, iar checkpoint-ul citit din aplicație corespunde celui admis.

[Recipisa calificării istoricului în română](evidence/romanian-standard-history-marks.json)

<a id="four-seat-current-native-history"></a>

## Istoricul scorului la patru locuri pe Whist 0.35.2

APK-ul semnat Whist 0.35.2 a reluat o partidă legală la patru locuri, în engleză și cu text normal, pe Android API 28. Un calcul separat a verificat toate cele 24 de mâini înainte de admiterea salvării.

| Observație nativă | Rezultat verificat |
| --- | --- |
| Prima și ultima mână | Licitația și totalul fiecărui loc au coincis cu valorile așteptate. Mâna 24 a afișat licitațiile și totalurile în așteptare până la jocul ultimei cărți. |
| Licitații de zero ratate și îndeplinite | Ambele licitații din mâna 9 au rămas lizibile. Licitația ratată a păstrat tăietura și după redeschidere. |
| Serii și separatoare | Cele patru laturi ale fiecărui contur ±5 au rămas în celula de puncte care a primit ajustarea. Penalizarea a lăsat un total pozitiv de 10. Separatoarele au măsurat șase pixeli în antete și în rândurile capturate. În mâna 14, conturul din dreapta a rămas continuu sub tenta barei de derulare. |
| Redeschidere și încheiere | Redeschiderea a păstrat salvarea. Jocul ultimei cărți a adăugat un rând, iar istoricul a afișat cele patru totaluri finale. |

[Recipisă compactă cu identitățile PNG și XML](evidence/four-seat-native-history-0.35.2.json) · [Contractul istoricului scorului](../../../docs/game/ATF_ScoreHistory.md)

<a id="four-seat-romanian-native-history"></a>

### Istoricul în română și marcajele de serie ±10

APK-ul semnat Whist 0.35.2 a reluat aceeași succesiune de mâini jucate legal la patru locuri, în română și la text normal, pe Android API 28. Un calcul independent a verificat ajustările ±10 înainte de admiterea salvării în profilul de test.

| Observație nativă | Rezultat verificat |
| --- | --- |
| Prima și ultima mână | Celulele L și P au afișat licitațiile și totalurile așteptate pentru toate locurile. Ultimul rând a păstrat licitațiile și totalurile în așteptare până la jucarea ultimei cărți. |
| Zero și valori negative | Tăietura a rămas vizibilă pe licitația de zero ratată din mâna 9, iar cea îndeplinită a rămas lizibilă. Capturile au păstrat și un total negativ și totalul zero din mâna 14. |
| Serii și separatoare | Cele patru laturi ale fiecărui contur ±10 au rămas în celula de puncte care a primit ajustarea. Penalizarea din mâna 9 a lăsat un total pozitiv de 5. În mâna 14, marginea din dreapta a rămas continuă sub tenta barei de derulare. Separatoarele au măsurat șase pixeli. |
| Redeschidere și încheiere | Redeschiderea a păstrat salvarea. Jucarea ultimei cărți a adăugat o singură dată rândul 24, iar istoricul a afișat toate cele patru totaluri finale. |

[Recipisa compactă a probei în română cu identitățile PNG și XML](evidence/four-seat-native-history-ro-0.35.2.json)

<a id="four-seat-standard-history-matrix"></a>

### Matricea limbilor și a seriilor la patru locuri, cu text normal

APK-ul semnat Whist 0.35.2 a rulat pe Android API 28, în portret, la 1080×1920, 440 dpi și text 100%.

| Limbă | Serii ±5 | Serii ±10 |
| --- | --- | --- |
| EN (B și P) | [EN ±5](#four-seat-current-native-history) | [EN ±10](evidence/four-seat-native-history-matrix-0.35.2.json) |
| RO (L și P) | [RO ±5](evidence/four-seat-native-history-matrix-0.35.2.json) | [RO ±10](#four-seat-romanian-native-history) |

- Cele două probe noi au verificat licitațiile și totalurile pentru 104 grupuri de celule în 14 perechi PNG și XML sincronizate.
- Mâna 9 a păstrat toate cele patru laturi ale contururilor și tăietura vizibilă pe licitația de zero ratată. După penalizare, totalul a rămas pozitiv, 10 la RO ±5 și 5 la EN ±10.
- În ambele probe, redeschiderea a păstrat cele 23 de mâini încheiate, iar mâna 24 a fost adăugată o singură dată.
