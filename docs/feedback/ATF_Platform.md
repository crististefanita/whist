# Feedback pentru Android și Web

## Pe scurt

Criterii de acceptanță pentru APK-ul instalat și Whist Web pe profiluri de afișare uzuale, cu dimensiunea implicită a textului. [Indexul de feedback](README.md) · [Ghidurile platformelor](../platform/README.md)

<a id="android-native-qualification"></a>

## Calificare nativă Android

[Testarea Android](../testing/ATF_Android.md) · [Contractul de afișare](../testing/reporting/ATF_Display.md)

### Istoricul scorului

Extinde [probele de istoric păstrate](../game/ATF_ScoreHistory.md#verificarea-mecanismului) la configurațiile de locuri rămase.

- Compară licitațiile și totalurile primei și ultimei mâini, inclusiv totaluri zero și negative. Verifică licitațiile de zero ratate și îndeplinite și asociază marcajele după redeschidere.
- Verifică toate cele patru laturi ale contururilor de bonus și penalizare, inclusiv o penalizare cu total pozitiv. Asociază fiecare contur cu propria celulă de puncte și păstrează cifrele și semnul lizibile.
- Compară alinierea separatoarelor de la antet până la ultimul rând cu [contractul de afișare](../testing/reporting/ATF_Display.md#antet-și-afișarea-scorului). Rotunjește o singură dată la pixelii dispozitivului.

### Calificarea modificărilor vizuale

| Suprafață | Verificare rămasă |
|---|---|
| Masă, cărți și atu | Compară intersecțiile din rasterul original al APK-ului cu limitele logice pe fiecare profil ales. Păstrează chenarele și etichetele de accesibilitate pentru carte întoarsă, culoare și lipsa atuului. |
| Tură și controale | Verifică etichetele EN și RO complete după schimbarea turei sau reluare. Cu insigna de tură activă, verifică numele configurate de lungime maximă în fiecare loc, cu acces la numele complet. Verifică separat conturul retras și ținta tactilă. |
| Istoric și accesibilitate | Verifică ordinea navigării asistate, etichetele valorilor necunoscute și negative și primul și ultimul element derulabil. Verifică titlul complet al dialogului, coloanele de la ambele capete și legenda. |

### Acceptanță nativă Android 17

**AND-03 · P1 · 89/100.** Califică geometria ferestrei, reluarea și memoria pe un dispozitiv API 37 identificat. Verifică navigarea prin gesturi și trei butoane, Back predictiv pentru ținta API 36+, decupajul, tastatura și câteva mâini. Păstrează hash-ul APK-ului, memoria și motivul terminării procesului. [Contractul livrării Android](../platform/ATF_AndroidDelivery.md)

<a id="shared-card-interface"></a>

## Interfața comună pentru jocuri de cărți

- **UIX01 · UIX02.** Compară ancorele, rotunjirile și lizibilitatea cărților pentru configurațiile Whist APK și Web rămase. Matricea desktop acoperă prima mână cu patru cărți la trei, patru, cinci și șase locuri, în EN și RO. [Calificare desktop](../../artifacts/qualification/whist-web-acceptance/README.md#standard-shared-card-layout) · [Indicii pentru cărțile permise](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-legal-card-feedback) · [Verificările afișajului comun](../testing/components/ATF_DisplayComponents.md)
- **Mâna în Oh Hell.** APK-ul local semnat 0.38.0, reconstruit, afișează cărțile pe toată înălțimea la licitația cu zece cărți pe Android compact. Confirmarea este accesibilă, iar derularea mâinii lasă cele cinci locuri și masa fixe. Recalifică descărcarea publicată când este disponibilă. [Calificare locală semnată](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed) · [Testele mâinilor dense](../../artifacts/qualification/web-compact-android/README.md#dense-hand-test-coverage)
- **Mâna de 13 cărți.** La prima tură manuală pe Android compact, APK-ul semnat local arată toate cele patru locuri și mâna pe toată înălțimea. Derularea orizontală ajunge la 10♦ complet vizibilă și revine la 2♠, cu toate locurile fixe. [Capturi pereche PNG și XML](../../artifacts/qualification/web-compact-android/README.md#thirteen-card-all-seats)
- **17 cărți la trei locuri.** Într-un joc normal Descending, APK-ul semnat local arată toate cele trei locuri și mâna pe toată înălțimea la prima tură manuală. Derularea orizontală ajunge la ambele capete și expune complet ultima carte. [Capturi pereche PNG și XML](../../artifacts/qualification/web-compact-android/README.md#seventeen-card-three-seat-android)
- **10 cărți la cinci locuri.** Într-un joc normal Descending, APK-ul semnat local arată toate cele cinci locuri și mâna pe toată înălțimea la prima tură manuală. Derularea orizontală ajunge la ambele capete și expune complet ultima carte. [Capturi pereche PNG și XML](../../artifacts/qualification/web-compact-android/README.md#ten-card-five-seat-android)
- **Trei levate la șase locuri.** APK-ul local semnat 0.38.0 a afișat toate locurile și mâna inițială pe Android compact, cu fontul implicit. După trei depuneri legale și colectări, tura manuală a revenit cu cinci cărți și un total de trei levate. [Capturi pereche PNG și XML](../../artifacts/qualification/web-compact-android/README.md#signed-0380-local-android)
- **Controlul comun „Automat”.** În Whist, verifică zonele de atingere și spațierea pe APK compact, la dimensiunea implicită a textului, în ambele limbi. [Contractul antetului](../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei) · [Ținta comenzii „Automat” și pauza în meniul desktop](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-autogame-menu-pause)

[Contractul bibliotecii](../../whist-lab-app/atf-card-table-ui/README.md) · [Matricea afișajului](../testing/components/ATF_DisplayComponents.md) · [Calificarea pachetului Web](../../atf-ui-browser/README.md#package-for-adapters)

<a id="compact-bidding-controls"></a>

### UI-02 Comenzile de licitație pe Android compact

**P1 · 95/100.** Revino la grila fixă de licitație pe profiluri Android compacte uzuale, cu font implicit.

- APK-ul 0.38.0 așază confirmarea lângă opțiuni și poate păstra banda derulabilă pentru cea mai mare mână din program.
- Folosește dimensiunile grilei compacte anterioare ca reper. Verifică prin atingere toate opțiunile legale și confirmarea.
- Derulează mâna orizontal în ambele direcții. Verifică dacă opțiunile, confirmarea, locurile și masa rămân fixe.

- Proba locală pe Android compact a trecut pentru 6 locuri / 8 cărți. Criteriile rămase sunt în index. [Dovada grilei fixe](../../artifacts/qualification/web-compact-android/README.md#native-fixed-compact-bid-grid)

[Așezarea comenzilor native](../../whist-lab-app/app/src/main/java/ro/whistlab/app/table/GameTablePanel.java) · [Zona de licitație Web](../../atf-ui-browser/src/main/web/bid-viewport.mjs) · [Dovada atingerii și a derulării mâinii](../../artifacts/qualification/web-compact-android/README.md#signed-0380-oh-hell-bidding-fixed)

<a id="web-adapter-qualification"></a>

## Calificarea adaptorului Web

[Procedura de comparație APK și Chrome](../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Documentația adaptorului](../../atf-ui-browser/README.md) · [Planul comun de afișaj](../testing/ATF_TestingStrategy.md#ui-three-module-plan)

### Calificarea pe același dispozitiv

<a id="dovezi-pereche-pentru-web-07-pe-api-28"></a>

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Whist românesc 1–8–1 cu patru locuri pe același dispozitiv Android cu API 28, la dimensiunea implicită a textului în RO/EN. | Compară setările, Realizările, „Joacă din nou” și redeschiderea în APK și Chrome. Păstrează capturile originale. |

[Dovada desktop păstrată](../../artifacts/qualification/web-navigation-reopen/README.md#desktop-enlarged-navigation) acoperă aceleași comenzi în EN și RO, inclusiv reluarea din checkpointul salvat într-un document nou.

### WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** Compară randarea în APK și Chrome pornind de la aceeași stare de joc validă. [Prezentarea browserului](../platform/ATF_BrowserPresentation.md) · [Verificarea geometriei și a transportului](../platform/ATF_BrowserPresentation.md#transportul-de-layout-și-viewporturile-late)

[Scor și istoric la profil normal](../../artifacts/qualification/web-android-normal-diagnostics/README.md#foaia-de-scor-și-istoricul-pe-același-android) · [Retestare cu opt cărți](../../artifacts/qualification/web-eight-card-android/README.md#eight-card-0352-retest) · [Dovezi compacte pentru istoric și widgeturi](../../artifacts/qualification/web-compact-android/README.md#compact-widget-matrix)

- APK-ul semnat 0.38.0 și Chrome au confirmat predarea turei la trei locuri în EN și RO pe același Android compact, cu font implicit. [Dovada pereche pe Android](../../artifacts/qualification/web-compact-android/README.md#compact-three-seat-0380)
- Pe desktop, Cancel în editorul de nume EN și Închide în Clasamente RO revin la meniul principal funcțional și redau focusul controlului inițial. [Referința închiderii pe desktop](../../artifacts/qualification/web-reader-paging/README.md#desktop-dismissal)
- APK-ul semnat 0.38.0 și Chrome au închis prin atingere editorul de nume EN și clasamentele RO, apoi le-au redeschis din meniul principal funcțional. [Dovada pereche a închiderii în Android](../../artifacts/qualification/web-reader-paging/README.md#android-dismissal-0380)
- Referința desktop pe profil normal urmărește cartea de atu, mâna cu pachetul complet fără atu și următoarea carte întoarsă. [Trecerea între stările de atu pe desktop](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-trump-handoff)
- Proba de contrast pe desktop, la profil normal, lasă deschise conturul comenzilor active de paginare din Realizări, rezumatul scorului și anteturile coloanelor. [Măsurători în EN și RO](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-normal-contrast)
- APK-ul candidat păstrează antetul, detaliile mâinii și atuul vizibile înainte și după depunerea cărții la cinci și șase locuri, în EN și RO. [Calificarea pereche a antetului](../../artifacts/qualification/web-compact-android/README.md#compact-header-fix)
- La cinci locuri, capturile noi ale APK-ului și Chrome în EN și RO folosesc aceeași sesiune Android compactă și aceeași stare de joc validă. [Calificarea la cinci locuri](../../artifacts/qualification/web-compact-android/README.md#compact-five-fresh)
- Reluările anterioare cu APK-ul semnat 0.36.0 s-au oprit în serviciile Android înainte de capturile de joc pe profilul compact. [Recipisa reluării cu APK semnat](../../artifacts/qualification/web-compact-android/evidence/signed-0360-compact-retry.json) · [Starea după repornire](../../artifacts/qualification/web-compact-android/evidence/signed-0360-post-restart-health.json) · [Recipisa ultimei verificări](../../artifacts/qualification/web-compact-android/evidence/signed-0360-latest-health.json)
- [Referința semnată 0.36.1 și remedierea locală](../../artifacts/qualification/web-compact-android/README.md#compact-home-0361) păstrează capturile originale.
- APK-ul semnat 0.37.0 și Chrome au afișat toate cele șase comenzi și dedicația la 720 × 1280 și 440 dpi, în EN și RO. Atingerea a deschis cititorul de reguli în ambii clienți. [Calificarea pe același Android](../../artifacts/0.37.0/reports/diagnostics/web16-compact-home.json)

| Suprafață | Verificare rămasă |
|---|---|
| Geometrie și text | Compară limitele vizibile, intervalele de derulare, spațiul rezervat titlului și chenarelor, tipografia opțiunilor și valorile scorului pe profilurile normal și compact, cu dimensiunea implicită a textului. Păstrează o referință desktop pentru acele suprafețe. [Dovada desktop a scorului](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-enlarged-score-roles) |
| Paginare și desenare | Verifică contururile și contrastul. La trecerile dintre jucători rămase compară antetele, atuul, rândurile jucătorilor, etichetele randate, poziția de derulare și fețele cărților depuse. |
| Dovezi pereche | Leagă în Extent capturile originale de viewport, densitate și identitățile APK-ului, browserului Chrome și artefactului testului. O comparație lipsă sau o eroare de widget păstrează acceptanța deschisă. |

[Indexul părinte](README.md).
