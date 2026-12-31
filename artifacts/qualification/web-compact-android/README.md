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

<a id="compact-widget-matrix"></a>

## Cititoare și widgeturi pe profil compact

```mermaid
flowchart LR
    Parent["Meniu sau setări"] -->|deschide| Reader["Cititor sau setări"]
    Reader -->|închide prin atingere| Parent
```

<details>
<summary><strong>Legendă pentru dovezile pereche</strong></summary>

- Fiecare limbă folosește APK-ul semnat și Chrome pe același Android compact.
- Recipisa înregistrează un PNG fizic, XML-ul de accesibilitate sau al DOM-ului și comanda tactilă de revenire.
- Rândurile mesei leagă starea de joc validă și trecerea observată la AI de cele două aplicații.

</details>

| Widget | EN / RO |
|---|---|
| Numele jucătorului | Deschis / Calificat |
| Reguli de joc | Calificat / Calificat |
| Clasamente | Calificat / Deschis |
| Realizări | Calificat / Calificat |
| Setări joc | Calificat / Calificat |
| Reguli și program | Calificat / Calificat |
| Trecere la AI · 3 locuri | Geometrie observată / Geometrie observată |
| Trecere la AI · 4 locuri | Calificat / Calificat |
| Trecere la AI · 5 locuri | Calificat / Calificat ([APK candidat](#compact-five-fresh)) |
| Trecere la AI · 6 locuri | Calificat / Calificat |

- Înainte de joc, starea identică la trei locuri afișează aceleași nume lizibile în APK și Chrome. Derularea mâinii de 17 cărți și trecerea la AI încă necesită o probă pereche.
- La cinci locuri în Coborâre și urcare, antetul din APK-ul semnat 0.35.2 este complet deasupra ecranului înainte și după joc, în EN și RO. Chrome afișează antetul. Ambele aplicații au jucat aceeași carte și au ajuns în aceeași stare de joc. [Dovada la cinci locuri](evidence/five-seat-header.json)
- În APK-ul semnat 0.35.2, titlul pe două rânduri din Whist românesc lung la șase locuri taie primii 62 px logici din detaliile mâinii și din chenarul atuului. Dovezile acoperă EN și RO înainte și după depunerea cărții.
- Recipisa identifică ambii utilizatori temporari când o pereche folosește sesiuni separate pe același boot Android, proces System Server și profil compact.

- [Recipisa widgeturilor compacte](evidence/compact-widgets.json) leagă măsurătorile și capturile originale PNG/XML.

<a id="compact-header-fix"></a>

## Corectarea antetului mesei compacte

APK-ul candidat păstrează titlul, detaliile mâinii și atuul în afara zonei derulabile a mesei. Comparația a folosit același Android compact la 720 × 1280 și 360 dpi, cu scara standard a textului, în EN și RO.

| Stare de joc | Observație pereche |
|---|---|
| Coborâre și urcare, cinci locuri | Cele trei zone ale antetului APK rămân complet vizibile înainte și după depunerea cărții legale. Chrome păstrează comenzile corespunzătoare vizibile. |
| Whist românesc lung, șase locuri | Titlul, detaliile mâinii și atuul rămân complet vizibile când titlul trece pe două rânduri. Ambele aplicații ajung la aceeași trecere de tură. |

[Recipisa corectării antetului](evidence/compact-header-fix.json) leagă APK-ul construit local și Chrome, amprentele PNG/XML originale și restaurarea profilului Android. Observațiile de mai sus despre versiunea 0.35.2 păstrează dovada defectelor inițiale.

Calificarea inițială a antetului a capturat Chrome la șase locuri și a folosit cadre Chrome anterioare la cinci. Calificarea de mai jos capturează ambele aplicații la cinci locuri în aceeași sesiune Android.

<a id="compact-five-fresh"></a>

## Comparația reluată la cinci locuri

APK-ul candidat și Chrome au folosit aceeași stare de joc Coborâre și urcare pe Android API 28, la 720 × 1280, 360 dpi și scară de text 100%. Ambele aplicații au jucat cartea legală 2♠ în EN și RO.

[Recipisa perechii](evidence/compact-five-fresh.json) leagă ambele limbi și ambele aplicații de capturile PNG/XML și consemnează restaurarea profilului Android.

<a id="compact-home-0361"></a>

## Meniul compact · APK semnat 0.36.1 și Chrome

[APK-ul semnat 0.36.1](https://github.com/crististefanita/whist/releases/tag/v0.36.1), Chrome 101 și buildul Android local de calificare au folosit același Android API 28 la 720 × 1280, 440 dpi și scara implicită a textului. Capturile sunt separate pentru EN și RO.

| Client | Primul ecran în EN și RO | Cititorul de reguli |
|---|---|---|
| APK semnat 0.36.1 | Se văd 33 din cei 132 px logici ai comenzii de reguli. | Se deschide prin atingere după derulare. |
| Chrome 101 | Încap toate cele șase comenzi și dedicația. Cea mai mică țintă activă măsoară 28,88 px CSS. | Se deschide prin atingere din primul ecran. |
| Build Android local de calificare | Încap toate cele șase comenzi și dedicația. Comanda de reguli păstrează ținta de 132 px logici. | Se deschide prin atingere din primul ecran. |

- [Recipisa pereche](evidence/signed-0361-compact-home.json) identifică APK-urile, Chrome, sursa Web și JAR-ul din cache. SHA-256 leagă fiecare pereche PNG și XML originală din dosarul de probe `web16-0361-menu`.
- PNG-urile fizice au 1080 × 1920. Măsurătorile folosesc profilul logic Android 720 × 1280 și viewportul CSS separat al Chrome.

[APK-ul semnat 0.37.0 și Chrome](../../0.37.0/reports/diagnostics/web16-compact-home.json) au trecut proba aceluiași meniu compact în EN și RO. Verificările de joc compact și de contrast rămân în registrul WEB-16. [Testele unitare pentru alegerea aspectului](../../../whist-lab-app/card-table-core/src/unitTest/java/ro/cardtable/ui/menu/HomeMenuLayoutTest.java)
