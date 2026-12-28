# Feedback pentru platforme

## Pe scurt

Aici sunt criteriile de acceptanță Android și Web rămase deschise. [Ghidurile platformelor](../platform/README.md) descriu contractele de livrare și prezentare.

- [Verificări rămase pentru afișare și interfață pe Android](ATF_Android.md)
- [Interfața comună pentru jocuri de cărți](#shared-card-interface)
- [Paritatea iOS cu Android, amânată](ATF_iOS.md)
- [Calificarea adaptorului Web](#web-adapter-qualification)

<a id="shared-card-interface"></a>

## Interfața comună pentru jocuri de cărți

- **UIX01 · UIX02.** În Whist, compară ancorele, rotunjirile și lizibilitatea cărților pentru configurațiile native și Web rămase. În lansatorul Web desktop sunt calificate licitația și jocul la prima mână cu o carte și la prima mână cu opt cărți, la 3–6 locuri, plus câte o levată colectată în scenariile cu opt cărți. La patru și cinci locuri sunt calificate și licitația și jocul de la tastatură până la colectarea unei levate, în prima mână cu patru cărți. Probele acoperă EN și RO. [Dovada calificării](../../artifacts/qualification/whist-web-acceptance/README.md#standard-shared-card-layout) · [Verificările afișajului comun](../testing/components/ATF_DisplayComponents.md)
- **Controlul comun „Automat”.** În Whist, verifică zonele de atingere și spațiul controlului pe APK compact și cu text mărit în ambele limbi. [Contractul antetului](../../whist-lab-app/atf-card-table-ui/README.md#antetul-mesei)

[Contractul bibliotecii](../../whist-lab-app/atf-card-table-ui/README.md) · [Matricea afișajului](../testing/components/ATF_DisplayComponents.md) · [Calificarea pachetului Web](../../atf-ui-browser/README.md#package-for-adapters)

<a id="web-adapter-qualification"></a>

## Calificarea adaptorului Web

[Procedura de comparație APK și Chrome](../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Documentația adaptorului](../../atf-ui-browser/README.md) · [Planul comun de afișaj](../testing/ATF_TestingStrategy.md#ui-three-module-plan)

### Calificarea pe același dispozitiv

<a id="dovezi-pereche-pentru-web-07-pe-api-28"></a>

| ID | Probă rămasă | Criteriu de închidere |
|---|---|---|
| WEB-07 | Whist românesc 1–8–1 cu patru locuri pe același dispozitiv Android cu API 28 și text mărit în RO/EN. | Compară setările, Realizările, „Joacă din nou” și redeschiderea în APK și Chrome. Păstrează capturile originale. |

### WEB-16 Suprafața de joc responsivă și tipografia meniurilor

**P1 · 90/100.** Compară randarea în APK și Chrome pornind de la aceeași stare de joc validă. [Prezentarea browserului](../platform/ATF_BrowserPresentation.md) · [Verificarea geometriei și a transportului](../platform/ATF_BrowserPresentation.md#transportul-de-layout-și-viewporturile-late)

Referința Web desktop acoperă rolurile opțiunilor din configurare, regulile de punctare și valorile scorului la patru locuri, în EN și RO. [Calificare desktop](../../artifacts/qualification/whist-web-acceptance/README.md#desktop-score-text-roles)

APK-ul semnat Whist 0.35.2 și Chrome 101 afișează aceeași foaie de scor la patru locuri, în EN și RO, pe același Android la profil normal. Ambele deschid istoricul scorului, iar datele mâinii 24 au aceleași licitații și totaluri. După corecția de înălțime, derularea tactilă afișează ultimul rând în Chrome 101, iar Închide revine la aceeași foaie de scor. [Calificare APK–Chrome](../../artifacts/qualification/web-android-normal-diagnostics/README.md#foaia-de-scor-și-istoricul-pe-același-android)

- Același profil acoperă mâna 11 cu opt cărți, licitația 0 și depunerea unică a cărții 7♣ în ambele limbi. [Retestare cu opt cărți](../../artifacts/qualification/web-eight-card-android/README.md#eight-card-0352-retest)
- Pe Android compact (720 × 1280 la 360 dpi), APK-ul și Chrome afișează foaia finală de scor. Derularea tactilă verticală ajunge la mâna 24. În Chrome, derularea orizontală dezvăluie ultimul total, iar Închide revine la același scor în EN și RO. [Calificare compactă](../../artifacts/qualification/web-compact-android/README.md)
- Retestarea pe profil compact califică închiderea tactilă în ambele limbi pentru reguli de joc, realizări, setări joc, reguli și program. [Matricea widgeturilor](../../artifacts/qualification/web-compact-android/README.md#compact-widget-matrix)
- Probele mesei folosesc mâini dense valide și o carte jucată de om, urmată de trecerea la AI. Recipisa indică numărul de locuri pentru fiecare probă calificată.
- Înainte de joc, starea identică la trei locuri afișează aceleași nume lizibile în APK și Chrome. Derularea mâinii de 17 cărți și trecerea la AI încă necesită o probă pereche.
- Corectează antetul APK ieșit de pe ecran la cinci locuri în Coborâre și urcare. Stările de joc de dinainte și de după mutare coincid în ambele aplicații. [Dovada la cinci locuri](../../artifacts/qualification/web-compact-android/evidence/five-seat-header.json)
- În APK-ul semnat 0.35.2, titlul pe două rânduri din Whist românesc lung la șase locuri taie primii 62 px logici din detaliile mâinii și din chenarul atuului. Dovezile acoperă EN și RO înainte și după depunerea cărții.
- Recipisa identifică ambii utilizatori temporari când o pereche folosește sesiuni separate pe același boot Android, proces System Server și profil compact.

| Suprafață | Observație cerută |
|---|---|
| Geometrie și text | Înregistrați limitele vizibile și intervalele de derulare pe profiluri compacte și desktop. Includeți etichetele la trei locuri și mâinile dense. Comparați dimensiunea intrinsecă a chenarelor și spațiul rezervat de APK pentru titlu și chenare. Extindeți verificarea tipografiei opțiunilor, a scării textului în dialoguri și a valorilor distincte din scor la suprafețele și profilurile pereche rămase. |
| Paginare și desenare | Calificați închiderea cititoarelor compacte rămase în ambele limbi (numele jucătorului (EN), clasamente (RO)). Verificați conturul compact și contrastul. La 3–6 locuri comparați antetele, atuul, rândurile jucătorilor, textul randat, nodurile mâinii, poziția de derulare și fețele depuse la trecerile AI–om. |
| Comparație pe același dispozitiv | Extindeți comparația pe același Android la suprafețele compacte rămase și la profilul cu text mărit. Păstrați o referință desktop pentru aceste suprafețe. Includeți în Extent viewport-ul, densitatea, identitatea APK-ului și browserului, observațiile widgeturilor și capturile inline. |
| Verdict | Acceptanța nativă rămâne deschisă cât comparația pereche lipsește sau orice widget raportează eroare, chiar cu zero aserțiuni eșuate. Înregistrați identitatea APK-ului și a artefactului testului înainte de interpretare. |

[Indexul părinte](README.md).
