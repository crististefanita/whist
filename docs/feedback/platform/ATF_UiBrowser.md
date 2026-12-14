# Calificarea adaptorului Web

## Pe scurt

[Documentația adaptorului](../../../atf-ui-browser/README.md) explică parcursul APK, JAR și Pages. Registrul urmărește comparația pe același dispozitiv Android.

[Planul comun în trei module](ATF_CardUi_Extraction.md#ui-three-module-plan) deține extragerea și matricea principală de afișaj. [Contractul sanity pereche](../../testing/components/ATF_TableContinuity.md#rolurile-sanity-pereche) guvernează tranzițiile esențiale, rolurile ordonate și bugetele capturilor; acceptanța afișajului pe același dispozitiv rămâne separată.

## Calificarea pe același dispozitiv

- **Înălțimea fracționară a viewport-ului.** Contractul de afișare definește normalizarea la întregi și coordonatele viewport-ului vizibil. [Contractul de afișare](../../testing/components/ATF_DisplayComponents.md)
- **Sanity înregistrat în browser.** Emularea mobilă Edge a trecut două mâini în RO la 393 × 819, cu font rădăcină de 16 px și scara viewport-ului vizual de 1,25. Recipisa identifică sursa și browserul originale. [Recipisa originală](../../../artifacts/WEB/e2e/table-sanity/execution.json)

Acceptanța în Chrome Android pe același dispozitiv rămâne deschisă; emularea mobilă pe desktop nu închide această limită.

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Cel mult două mâini românești 1–8–1 cu patru locuri, de la același checkpoint legal în APK și Chrome pe Android. | Compară mutările legale, actorul, ultima carte și colectarea, scorul și istoricul cu ajustări. Verifică setările, Realizările, Joacă din nou și reluarea după redeschidere în RO/EN, cu text normal și mărit. |
| WEB-11 | Mâna maximă în Chrome Android la 360 × 800 și 414 × 896, cu text mărit. | Confirmă accesul la toate cele 17 cărți, inclusiv la A, K, Q, J și `10`. Compară glifele în mână, pe masă și la colectare, inclusiv în browser fără `font-variant-emoji`. Componenta comună verifică și text-presentation pentru fiecare pereche rang/simbol, atât în mână, cât și în forma compactă de pe masă; aceasta nu înlocuiește acceptanța redării native în Chrome. |

### Dovezi rămase pe API 28

| Pas | Dovadă de păstrat |
|---|---|
| Verificarea intrărilor | APK-ul 0.27.0 arhivat corespunde hash-ului din manifest. Refolosește fluxurile Android pe APK-ul semnat și proba Web arhivată în domeniile lor originale. [Dosar APK](https://github.com/crististefanita/whist/blob/cae48f0066938c380650195c3520ee4801522fa9/release/0.27.0/README.md) · [Dosar Web](../../../artifacts/WEB/README.md) |
| Admiterea dispozitivului | Confirmă ruta serverului de la runner, serialul așteptat în starea `device`, pornirea completă și API 28. Consemnează profilul de afișaj și folosește același utilizator temporar pentru ambii clienți. [Preflight Android](../../../scripts/check-android-release-device.ps1) |
| Compararea traseelor lipsă | Încarcă același checkpoint legal în ambii clienți. Refolosește rolurile ordonate pentru licitație, joc, scor și revenirea controlului. Măsoară viewport-ul real și textul mărit în RO și EN. Folosește cazul legal de mână lungă pentru verificarea distinctă cu 17 cărți. [Planul sanity](../../../config/table-sanity-plan.json) · [Checkpoint-uri de test](../../../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json) |
| Publicarea observației pereche | Înregistrează același hash de checkpoint, dispozitiv și profil de afișaj pentru ambele părți. Păstrează hash-ul APK-ului, versiunea Chrome, limba, scara textului, comparațiile ordonate și capturile aferente în `paired-android.json` și Extent. [Publicator](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

[Matricea afișajului](../../testing/reporting/ATF_Display.md) definește profilurile și normalizarea. Păstrează capturile originale APK și Chrome pentru același checkpoint pe dispozitiv.

## Adoptarea pachetului comun

| ID | Lucrare rămasă | Criteriu de închidere |
|---|---|---|
| WEB-15 | Distribuirea rămâne amânată până la acceptanța completă Whist Web. | Închideți lacunele afișajului Whist Web înaintea împachetării ori distribuirii către Rentz/Hold’em. Cereți activarea explicită a chenarelor măsurate și controale negative prin care împrumutarea temei păstrează geometria anterioară. Apoi calificați aceiași octeți de execuție/teste în consumatori fără modificarea artefactelor Android; păstrați imuabile pachetele admise. |

## WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** [Prezentarea Browser](../../platform/ATF_BrowserPresentation.md) deține încadrarea unică, tipografia, paginarea și dovezile de componentă. Folosește același checkpoint legal și compară randarea efectivă în APK și Chrome pe Android. [Observațiile Web păstrate](../../../artifacts/WEB/README.md)

**Acceptanță rămasă**

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Confirmați că opțiunile moștenesc tipografia valorii selectate, dialogurile aplică scara textului o singură dată, iar celulele separă licitatul, levatele, punctele mâinii și totalul. |
| Paginare și desenare | Verificați conturul compact, contrastul și închiderea efectivă în ambele limbi și în stările activă/inactivă. Păstrați Înapoi/Înainte distincte de Închide. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Deschideți același checkpoint salvat și meniurile principal/configurare în APK și Chrome pe același Android. Folosiți un profil compact, RO/EN și text normal/mărit. Adăugați un profil desktop. Includeți în Extent viewport-ul, densitatea, identitatea browserului/APK-ului, textul, limitele, verdictele derulării și datele vizibile ale jocului, cu imagini inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |

WEB-07 verifică fluxul pereche. WEB-11 verifică glifele și accesul la toate cărțile.
