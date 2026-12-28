# Whist pe Android compact

## Pe scurt

APK-ul semnat Whist 0.35.2 și Chrome 101 au folosit același Android API 28 în portret, la 720 × 1280 și 360 dpi (320 dp), cu scara implicită a textului. Ambii clienți au jucat ultima carte legală din aceeași stare la patru locuri, în EN și RO.

## Scor și istoric

```mermaid
flowchart LR
    Play["Ultima carte legală"] -->|încheie| Score["Foaia finală de scor"]
    Score -->|deschide| History["Istoric · mâna 24"]
    History -->|derulează orizontal| Total["Ultimul total · Chrome"]
    Total -->|închide| Score
```

<details>
<summary><strong>Legendă pentru gesturi și dovezi</strong></summary>

- Valorile de referință verifică licitația, levatele, punctele mâinii și totalul de pe foaia finală.
- Derularea tactilă verticală ajunge la mâna 24. În Chrome, derularea orizontală dezvăluie ultimul total. Închide revine la același checkpoint.
- Recipisa înregistrează separat zona vizibilă compactă și dimensiunile capturilor originale.

</details>

- Cele cinci coloane de scor încap. Checkpointul final și numărul de decontări rămân identice după Închide.
- APK-ul afișează licitațiile și totalurile finale la mâna 24. Acestea coincid cu valorile din DOM-ul Chrome.
- În Chrome, derularea tactilă orizontală dezvăluie complet ultimul total al mâinii 24 în ambele limbi. Valoarea afișată coincide cu cea din APK-ul semnat și cu referința de joc.
- [Recipisa derulării orizontale](evidence/compact-horizontal.json) leagă perechile PNG/XML dinainte și de după gest, pozițiile de derulare, textul vizibil și scorul păstrat după Închide.
- [Recipisa compactă](evidence/compact-score-history.json) leagă APK-ul, browserul, JAR-ul, capturile sincronizate PNG/XML și cele opt imagini originale din Extent.
- [Referința la profil normal](../web-android-normal-diagnostics/README.md#foaia-de-scor-și-istoricul-pe-același-android) folosește aceeași stare de joc validă.
- [Acceptanța Web rămasă](../../../docs/feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) păstrează celelalte widgeturi și profiluri.
- Proba compactă inițială a folosit utilizatori temporari separați. Retestarea orizontală a folosit un singur utilizator temporar pentru ambele aplicații pe același Android. Fiecare rulare a restaurat contul Owner și afișajul inițial.
