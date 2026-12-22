# Calificarea adaptorului Web

## Pe scurt

Registrul urmărește ce rămâne de calificat pentru APK și Chrome pe același dispozitiv. [Procedura de comparație APK și Chrome](../../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Documentația adaptorului](../../../atf-ui-browser/README.md) · [Planul comun de afișaj](../../testing/ATF_TestingGuide.md#ui-three-module-plan)

## Calificarea pe același dispozitiv

<a id="dovezi-pereche-pentru-web-07-pe-api-28"></a>

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Whist românesc 1–8–1 cu patru locuri pe același dispozitiv Android cu API 28 și text mărit în RO/EN. | Compară setările, Realizările, „Joacă din nou” și redeschiderea în APK și Chrome. Păstrează capturile originale. |

## WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** Compară randarea în APK și Chrome pornind de la aceeași stare de joc validă. [Prezentarea browserului](../../platform/ATF_BrowserPresentation.md) · [Verificarea geometriei și a transportului](../../platform/ATF_BrowserPresentation.md#transportul-de-layout-și-viewporturile-late)

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Confirmați că opțiunile moștenesc tipografia valorii selectate, dialogurile aplică scara textului o singură dată, iar celulele separă licitatul, levatele, punctele mâinii și totalul. |
| Paginare și desenare | Calificați închiderea cititoarelor pe profiluri compacte, în ambele limbi. Verificați conturul compact și contrastul. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Extindeți comparația pe același Android la profilurile compacte și cu text mărit și păstrați o referință desktop. Includeți în Extent viewport-ul, densitatea, identitatea APK-ului și browserului, observațiile widgeturilor și capturile inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |
