# Whist pe Android compact

## Pe scurt

APK-ul semnat Whist 0.35.2 și Chrome 101 au folosit același Android API 28 în portret, la 720 × 1280 și 360 dpi (320 dp), cu scara implicită a textului. Ambii clienți au jucat ultima carte legală din aceeași stare la patru locuri, în EN și RO.

## Scor și istoric

```mermaid
flowchart LR
    Play["Ultima carte legală"] -->|încheie| Score["Foaia finală de scor"]
    Score -->|deschide| History["Istoric · mâna 24"]
    History -->|revine| Score
```

<details>
<summary><strong>Legendă pentru gesturi și dovezi</strong></summary>

- Valorile de referință verifică licitația, levatele, punctele mâinii și totalul de pe foaia finală.
- Derularea tactilă verticală ajunge la mâna 24. Închide revine la același checkpoint.
- Recipisa înregistrează separat zona vizibilă compactă și dimensiunile capturilor originale.

</details>

- Cele cinci coloane de scor încap. Checkpointul final și numărul de decontări rămân identice după Închide.
- APK-ul afișează licitațiile și totalurile finale la mâna 24. Acestea coincid cu valorile din DOM-ul Chrome.
- Ultimul total depășește porțiunea vizibilă a tabelului din Chrome la poziția orizontală capturată. Verificarea vizibilității după derularea orizontală prin atingere rămâne deschisă în ambele limbi.
- [Recipisa compactă](evidence/compact-score-history.json) leagă APK-ul, browserul, JAR-ul, capturile sincronizate PNG/XML și cele opt imagini originale din Extent.
- [Referința la profil normal](../web-android-normal-diagnostics/README.md#foaia-de-scor-și-istoricul-pe-același-android) folosește aceeași stare de joc validă.
- [Acceptanța Web rămasă](../../../docs/feedback/ATF_Platform.md#web-16-suprafața-de-joc-responsivă-și-tipografia-meniurilor) păstrează celelalte widgeturi și profiluri.
- Reluările APK au folosit utilizatori temporari separați de rularea din browser, pe același boot Android și cu același proces System Server. Fiecare rulare a restaurat contul Owner și afișajul inițial.
