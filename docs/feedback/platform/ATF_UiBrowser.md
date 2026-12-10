# Calificarea adaptorului Web

## Pe scurt

[Documentația adaptorului](../../../atf-ui-browser/README.md) explică parcursul APK, JAR și Pages. Registrul urmărește comparația pe același dispozitiv Android.

[Planul comun în trei module](ATF_CardUi_Extraction.md#ui-three-module-plan) deține extragerea și matricea principală de afișaj. [Contractul sanity pereche](../../testing/components/ATF_TableContinuity.md#rolurile-sanity-pereche) guvernează tranzițiile esențiale, rolurile ordonate și bugetele capturilor; acceptanța afișajului pe același dispozitiv rămâne separată.

## Calificarea pe același dispozitiv

- **Înălțimea fracționară a viewport-ului.** Contractul de afișare definește normalizarea la întregi și coordonatele viewport-ului vizibil. [Contractul de afișare](../../testing/components/ATF_DisplayComponents.md)
- **Sanity înregistrat în browser.** Emularea mobilă Edge a trecut două mâini în RO la 393 × 819, cu font rădăcină de 16 px și scara viewport-ului vizual de 1,25. Recipisa identifică sursa și browserul originale. [Recipisa originală](../../../release/WEB/e2e/table-sanity/execution.json)

Acceptanța în Chrome Android pe același dispozitiv rămâne deschisă; emularea mobilă pe desktop nu închide această limită.

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Cel mult două mâini românești 1–8–1 cu patru locuri, de la același checkpoint legal în APK și Chrome pe Android. | Compară mutările legale, actorul, ultima carte și colectarea, scorul și istoricul cu ajustări. Verifică setările, Realizările, Joacă din nou și reluarea după redeschidere în RO/EN, cu text normal și mărit. |
| WEB-11 | Mâna maximă în Chrome Android la 360 × 800 și 414 × 896, cu text mărit. | Confirmă accesul la toate cele 17 cărți, inclusiv la A, K, Q, J și `10`. Compară glifele în mână, pe masă și la colectare, inclusiv în browser fără `font-variant-emoji`. Componenta comună verifică și text-presentation pentru fiecare pereche rang/simbol, atât în mână, cât și în forma compactă de pe masă; aceasta nu înlocuiește acceptanța redării native în Chrome. |

### Dovezi rămase pe API 28

| Pas | Dovadă de păstrat |
|---|---|
| Verificarea intrărilor | APK-ul 0.27.0 arhivat corespunde hash-ului din manifest. Refolosește fluxurile Android pe APK-ul semnat și proba Web arhivată în domeniile lor originale. [Dosar APK](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/README.md) · [Dosar Web](../../../release/WEB/README.md) |
| Admiterea dispozitivului | Confirmă ruta serverului de la runner, serialul așteptat în starea `device`, pornirea completă și API 28. Consemnează profilul de afișaj și folosește același utilizator temporar pentru ambii clienți. [Preflight Android](../../../scripts/check-android-release-device.ps1) |
| Compararea traseelor lipsă | Încarcă același checkpoint legal în ambii clienți. Refolosește rolurile ordonate pentru licitație, joc, scor și revenirea controlului. Măsoară viewport-ul real și textul mărit în RO și EN. Folosește cazul legal de mână lungă pentru verificarea distinctă cu 17 cărți. [Planul sanity](../../../config/table-sanity-plan.json) · [Checkpoint-uri de test](../../../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json) |
| Publicarea observației pereche | Înregistrează același hash de checkpoint, dispozitiv și profil de afișaj pentru ambele părți. Păstrează hash-ul APK-ului, versiunea Chrome, limba, scara textului, comparațiile ordonate și capturile aferente în `paired-android.json` și Extent. [Publicator](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

Folosiți același profil util și documentați densitatea, scara textului, limba, versiunea browserului și hash-ul APK-ului. Comparați geometria după zonele rezervate sistemului. Înregistrați separat rotunjirea marginilor, măsurarea fonturilor și zonele interactive. [Matricea de afișaj](../../testing/reporting/ATF_Display.md)

Deciziile AI, seriile și Jocul la 0 se extind prin componente cu oracol de domeniu. Oracolul de continuitate fără capturi verifică mâini consecutive de 8, 5 și 1 carte pentru trei până la șase locuri, respinge deplasarea de un pixel într-o mână ulterioară și nu acceptă depunerea AI drept dovadă pentru eliminarea unei cărți din mâna jucătorului. Capturile și interacțiunile fizice rămân în selecția vizuală. [Strategia de testare](../../testing/README.md)

- Atașați capturile native și Web inline în Extent, împreună cu distribuirea, comenzile și comparațiile.
- Selectați tranzițiile pentru proba pe dispozitiv pe baza verificărilor deja disponibile. Componenta de continuitate rulează sub responsabilul de raportare și capturează transcriptul Node TAP original în Extent, fără capturi de ecran. [Componente și Playwright](../../platform/ATF_BrowserPresentation.md#verificare)

## Adoptarea pachetului comun

| ID | Lucrare rămasă | Criteriu de închidere |
|---|---|---|
| WEB-15 | Distribuirea rămâne amânată până la acceptanța completă Whist Web. | Închideți lacunele afișajului Whist Web înaintea împachetării ori distribuirii către Rentz/Hold’em. Cereți activarea explicită a chenarelor măsurate și controale negative prin care împrumutarea temei păstrează geometria anterioară. Apoi calificați aceiași octeți de execuție/teste în consumatori fără modificarea artefactelor Android; păstrați imuabile pachetele admise. |

## WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100 · Încadrarea proporțională calibrată după APK și contractele portabile sunt disponibile; acceptanța APK/browser pe același dispozitiv rămâne deschisă.**

Whist partajează politicile native ale locurilor, cărților și animațiilor. Păstrați această graniță și calificați independent randările fizice.

- [Politica viewport-ului](../../../atf-ui-browser/src/main/web/viewport.mjs) derivă o singură încadrare proporțională din înălțimea, lățimea și conținutul logic necesar. [Adaptorul DOM](../../../atf-ui-browser/src/main/web/surface-fit.mjs) încadrează meniurile și dialogurile, paginează conținutul lung și urmărește deplasările tastaturii. Pachetele publicate rămân imuabile.
- Rolurile tipografice explicite și [componentele native/Web](../../../atf-ui-browser/tests/ro/cardtable/browser/WhistSurfaceContract.java) guvernează chenarele, cărțile, comenzile și banda rezervată etichetei acțiunii. Suprapunerile colectării și schimbările AutoGame nu trebuie să declanșeze callback-uri de încadrare.

**Comportament cerut**

| Suprafață | Contract |
|---|---|
| Scalare | Aplicați o singură încadrare măsurată pentru întreaga scenă, inclusiv textul din chenare, cărțile, antetul, ajutorul, listele și tabelele de scor. Normalizați coordonatele APK prin densitate și spațiul rezervat sistemului. Folosiți dimensiunile CSS utile reale pe telefon și măriți o referință calibrată după APK pe desktop. Păstrați proporțiile fonturilor și conținutul complet. |
| Depășirea spațiului | Încadrați licitarea, jocul, meniurile și dialogurile în înălțimea utilă. Paginați regulile, grupele de realizări și clasamentele, păstrând textul, câmpurile, navigarea și alegerile manuale. Numai istoricul scorului poate derula vertical în propriul panou. |
| Locuri și etichete de acțiune | Păstrați chenarele fixe de la licitare până la joc și colectare, inclusiv între mâini de mărimi diferite. Verificați valorile necunoscute și cu două cifre, chenarele de sus la patru jucători și cele de jos la cinci. Rezervați banda localizată de acțiune în ambele faze și verificați suprapunerile cu licitațiile, chenarele și mâna jucătorului în variantele cu trei jucători. |
| Mână densă | Păstrați gestul orizontal și accesul la prima și ultima carte dintr-o mână de 17 cărți, cu indici lizibili. |
| Date de încadrare | Selectați politica nativă după înălțimea utilă și măsurați spațiul intrinsec al scenei. Tratați separat rezervarea minimă a tablei, spațiul alocat și limitele elementelor poziționate absolut. Păstrați înălțimea intrinsecă a etichetelor și izolați-le de CSS-ul vechi pentru mai multe rânduri. Păstrați urma eșecului când corectați un validator. |

[Contractul comun al fazelor](../../testing/components/ATF_TableContinuity.md) deține combinațiile legale pentru 3–6 jucători, fiecare actor și fiecare câștigător, prin adaptoare native/Web. Păstrați matricea fără poze în componente și puține parcursuri E2E ilustrate; acceptanța fizică nativă rămâne separată.

**Dovezi reutilizabile**

| Strat | Acoperire |
|---|---|
| Componente HTTP și motor | [Verificările suprafeței](../../../atf-ui-browser/tests/responsive-surface.test.mjs) acoperă dialoguri cu înălțime fixă, paginare, izolarea callback-urilor, etichete localizate și text 1.0×/1.3×. [Verificările cu motor real](../../../atf-ui-browser/tests/responsive-game.mjs) păstrează aceeași mână la redimensionare și schimbarea limbii. |
| Componente de geometrie | [Măsurarea intrinsecă la schimbarea actorului](../../../atf-ui-browser/tests/seat-handoff.test.mjs) acoperă chenarele pregătite/montate și ancorele inferioare moștenite. [Trasarea fazelor](../../../atf-ui-browser/tests/table-continuity.test.mjs) acoperă 3–6 locuri și mâini consecutive de 8, 5 și 1 carte, inclusiv deplasarea chenarelor într-o mână ulterioară și proprietarul cărții jucate. Extent păstrează transcriptul TAP original fără capturi. |
| Componente de ciclu de viață | [Proprietarul mâinii](../../../atf-ui-browser/tests/hand-lifecycle.test.mjs) și [geometria întârziată](../../../atf-ui-browser/tests/layout-delivery.test.mjs) izolează callback-urile expirate, inclusiv terminarea fonturilor înaintea geometriei. |
| E2E ilustrat | [Dosarul Web](../../../release/WEB/README.md) păstrează un parcurs reprezentativ scurt, cu verificări înainte și după depunere, treceri AI–om și aserțiuni pentru chenare, rândurile de date și fețele cărților depuse. |

**Acceptanță rămasă**

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Confirmați că opțiunile moștenesc tipografia valorii selectate, dialogurile aplică scara textului o singură dată, iar celulele separă licitatul, levatele, punctele mâinii și totalul. |
| Paginare și desenare | Verificați conturul compact, contrastul și închiderea efectivă în ambele limbi și în stările activă/inactivă. Păstrați Înapoi/Înainte distincte de Închide. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Deschideți același checkpoint salvat și meniurile principal/configurare în APK și Chrome pe același Android. Folosiți un profil compact, RO/EN și text normal/mărit. Adăugați un profil desktop. Includeți în Extent viewport-ul, densitatea, identitatea browserului/APK-ului, textul, limitele, verdictele derulării și datele vizibile ale jocului, cu imagini inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |

Folosiți tipografia explicită și limitele derivate din viewport din Chess Web ca referințe de proiectare, păstrând motorul și responsabilitatea adaptoarelor Whist. WEB-07 și WEB-11 rămân criterii distincte de flux și glife.
