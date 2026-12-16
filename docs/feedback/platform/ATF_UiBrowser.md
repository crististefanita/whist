# Calificarea adaptorului Web

## Pe scurt

[Documentația adaptorului](../../../atf-ui-browser/README.md) explică parcursul APK, JAR și Pages. Registrul urmărește comparația pe același dispozitiv Android.

[Planul comun în trei module](../../testing/ATF_TestingGuide.md#ui-three-module-plan) deține extragerea și matricea principală de afișaj. [Contractul sanity pereche](../../testing/components/ATF_TableContinuity.md#rolurile-sanity-pereche) guvernează tranzițiile esențiale, rolurile ordonate și bugetele capturilor; acceptanța afișajului pe același dispozitiv rămâne separată.

## Calificarea pe același dispozitiv

Acceptanța în Chrome Android pe același dispozitiv rămâne deschisă; emularea mobilă pe desktop nu închide această limită.

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Cel mult două mâini românești 1–8–1 cu patru locuri, de la același checkpoint legal în APK și Chrome pe Android. | Compară mutările legale, actorul, ultima carte și colectarea, scorul și istoricul cu ajustări. Verifică setările, Realizările, Joacă din nou și reluarea după redeschidere în RO/EN, cu text normal și mărit. |

**Blocaj la reluare.** Cu aceeași salvare, Chrome rămâne la Toma cu zero acțiuni. APK-ul înregistrează licitația 0 și dă controlul jucătorului. Comparați punctajul și istoricul după validarea trecerii la jucător.

### Dovezi pereche pentru WEB-07 pe API 28

| Pas | Dovadă de păstrat |
|---|---|
| Verificarea intrărilor | Înregistrează APK-ul semnat ales și hash-ul manifestului. Admite dovezile arhivate pentru APK și browser în limitele lor originale. [Catalogul artefactelor](../../../artifacts/README.md) · [Dosarul Web](../../../artifacts/WEB/README.md) |
| Admiterea dispozitivului | Confirmă ruta serverului de la runner, serialul așteptat în starea `device`, pornirea completă și API 28. Consemnează profilul de afișaj și folosește același utilizator temporar pentru ambii clienți. [Preflight Android](../../../scripts/check-android-release-device.ps1) |
| Compararea traseelor lipsă | Încarcă același checkpoint legal în ambii clienți. Refolosește rolurile ordonate pentru licitație, joc, scor și revenirea controlului. Măsoară viewportul real și textul mărit în RO și EN. [Planul sanity](../../../config/table-sanity-plan.json) · [Checkpointuri de test](../../../whist-lab-app/ios-bridge/src/test/resources/android-ios-parity.json) |
| Publicarea observației pereche | Înregistrează același hash de checkpoint, dispozitiv și profil de afișaj pentru ambele părți. Păstrează hash-ul APK-ului, versiunea Chrome, limba, scara textului, comparațiile ordonate și capturile aferente în `paired-android.json` și Extent. [Publicator](../../../atf-ui-browser/tests/Publish-BrowserExtent.ps1) |

[Matricea afișajului](../../testing/reporting/ATF_Display.md) definește profilurile și normalizarea. Păstrează capturile originale APK și Chrome pentru același checkpoint pe dispozitiv.

## Adoptarea pachetului comun

| ID | Lucrare rămasă | Criteriu de închidere |
|---|---|---|
| WEB-15 | Distribuirea rămâne amânată până la acceptanța completă Whist Web. | Închideți lacunele afișajului Whist Web înaintea împachetării ori distribuirii către Rentz/Hold’em. Cereți activarea explicită a chenarelor măsurate și controale negative prin care împrumutarea temei păstrează geometria anterioară. Apoi calificați aceiași octeți de execuție/teste în consumatori fără modificarea artefactelor Android; păstrați imuabile pachetele admise. |

## WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** [Prezentarea Browser](../../platform/ATF_BrowserPresentation.md) deține încadrarea unică, tipografia, paginarea și dovezile de componentă. Folosește același checkpoint legal și compară randarea efectivă în APK și Chrome pe Android. [Observațiile Web păstrate](../../../artifacts/WEB/README.md)

Transportul de layout JVM acceptă acum profilul lat măsurat. Comparațiile rămase de mai jos acoperă APK-ul Android și Chrome pe același dispozitiv. [Limita de layout și dovada Edge](../../platform/ATF_BrowserPresentation.md#transportul-de-layout-și-viewporturile-late)

**Acceptanță rămasă**

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Confirmați că opțiunile moștenesc tipografia valorii selectate, dialogurile aplică scara textului o singură dată, iar celulele separă licitatul, levatele, punctele mâinii și totalul. |
| Paginare și desenare | Verificați conturul compact, contrastul și închiderea efectivă în ambele limbi și în stările activă/inactivă. Păstrați Înapoi/Înainte distincte de Închide. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Deschideți același checkpoint salvat și meniurile principal/configurare în APK și Chrome pe același Android. Folosiți un profil compact, RO/EN și text normal/mărit. Adăugați un profil desktop. Includeți în Extent viewport-ul, densitatea, identitatea browserului/APK-ului, textul, limitele, verdictele derulării și datele vizibile ale jocului, cu imagini inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |
