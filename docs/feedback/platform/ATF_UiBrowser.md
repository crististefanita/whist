# Calificarea adaptorului Web

## Pe scurt

[Documentația adaptorului](../../../atf-ui-browser/README.md) explică parcursul APK, JAR și Pages. Registrul urmărește comparația pe același dispozitiv Android.

[Planul comun în trei module](../../testing/ATF_TestingGuide.md#ui-three-module-plan) deține extragerea și matricea principală de afișaj. [Contractul sanity pereche](../../testing/components/ATF_TableContinuity.md#rolurile-sanity-pereche) guvernează tranzițiile esențiale, rolurile ordonate și bugetele capturilor; acceptanța afișajului pe același dispozitiv rămâne separată.

## Calificarea pe același dispozitiv

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Cel mult două mâini românești 1–8–1 cu patru locuri, pornite din același checkpoint APK–Chrome. | Compară ultima carte, colectarea și istoricul cu ajustări. Verifică setările, Realizările, Joacă din nou și redeschiderea în RO/EN, cu text normal și mărit. |

Reluarea din Pages avansează licitația automată a lui Toma până la decizia jucătorului. Proba de componentă păstrează același identificator al partidei și respinge o filă cu revizie veche. [Fluxul de reluare](../../platform/ATF_BrowserPresentation.md)

### Dovezi pereche pentru WEB-07 pe API 28

Califică proba WEB-07 rămasă pe API 28, urmând [procedura de comparație APK și Chrome](../../platform/ATF_BrowserPresentation.md#paired-device-evidence). Păstrează capturile originale pentru checkpointul comun și raportează comparațiile RO/EN rămase, cu text normal și mărit.

## Adoptarea pachetului comun

| ID | Lucrare rămasă | Criteriu de închidere |
|---|---|---|
| WEB-15 | Distribuirea rămâne amânată până la acceptanța completă Whist Web. | Închideți lacunele afișajului Whist Web înaintea împachetării ori distribuirii către Rentz/Hold’em. Cereți activarea explicită a chenarelor măsurate și controale negative prin care împrumutarea temei păstrează geometria anterioară. Apoi calificați aceiași octeți de execuție/teste în consumatori fără modificarea artefactelor Android; păstrați imuabile pachetele admise. |

## WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** [Prezentarea Browser](../../platform/ATF_BrowserPresentation.md) deține încadrarea unică, tipografia, paginarea și dovezile de componentă. Folosește același checkpoint legal și compară randarea efectivă în APK și Chrome pe Android. [Observațiile Web păstrate](../../../artifacts/WEB/README.md)

Pragul pe API 28 acoperă reluarea la patru locuri și două checkpointuri de scor. Pentru acceptanța rămasă, măsoară mâinile dense, opțiunile din configurare și paginarea pe profilurile din tabel. [Limita de layout și dovada Edge](../../platform/ATF_BrowserPresentation.md#transportul-de-layout-și-viewporturile-late)

**Acceptanță rămasă**

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Confirmați că opțiunile moștenesc tipografia valorii selectate, dialogurile aplică scara textului o singură dată, iar celulele separă licitatul, levatele, punctele mâinii și totalul. |
| Paginare și desenare | Verificați conturul compact, contrastul și închiderea efectivă în ambele limbi și în stările activă/inactivă. Păstrați Înapoi/Înainte distincte de Închide. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Deschideți același checkpoint salvat și meniurile principal/configurare în APK și Chrome pe același Android. Folosiți un profil compact, RO/EN și text normal/mărit. Adăugați un profil desktop. Includeți în Extent viewport-ul, densitatea, identitatea browserului/APK-ului, textul, limitele, verdictele derulării și datele vizibile ale jocului, cu imagini inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |
