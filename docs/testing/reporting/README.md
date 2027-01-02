# Arhitectura publicării rezultatelor

## Pe scurt

Consumatorul Whist Lab deține selecția testelor, semantica jocului și datele de intrare pentru publicare. Biblioteca de raportare transformă înregistrările de execuție într-o prezentare autonomă, păstrând verdictele evaluate și asocierea capturilor cu testele care le-au produs.

## Unde găsești ultimele rezultate consemnate

| Ce cauți | Dovada de consultat | Ce stabilește |
|---|---|---|
| Versiunea Android curentă | [Catalogul livrărilor](../../../artifacts/README.md) · [Versiunea curentă](../../../artifacts/index.json) | Pornește de la indexul rapoartelor versiunii active. Hash-ul APK-ului, recipisele componentelor și profilurile Android native identifică domeniul calificat. |
| Publicare și randare Web | [Dosarul Web](../../../artifacts/WEB/README.md) · [Inventarul rapoartelor](../../../artifacts/WEB/index.json) | Recipisa publicării identifică buildul distribuit. Fiecare raport identifică revizia validatorului, mediul de execuție și viewportul propriu. |
| Împachetarea Pages consemnată | [Acțiunea Pages #110](https://github.com/crististefanita/whist/actions/runs/48184274016) | Verificările de build și împachetare pentru acea publicare. |
| Paritatea APK și Web pe același Android | [Criteriile rămase pentru comparație](../../feedback/ATF_Platform.md#calificarea-pe-același-dispozitiv) | Urmărește acceptanța pe același dispozitiv Android. |

## Fluxul publicării

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
TEST["Test executat"] -->|capturează| RECEIPT["Înregistrări de<br/>execuție"]
SELECT["Politică de<br/>selecție"] -->|alege invocări| RECEIPT
RECEIPT -->|compune| CONSUMER["Publicator Whist"]
CONSUMER -->|apelează API| LIB["Bibliotecă de<br/>raportare"]
LIB -->|produce| HTML["HTML autonom"]
```

<details>
<summary><strong>Legendă și limite</strong></summary>

- Selecția și comparațiile aplicației aparțin consumatorului.
- Biblioteca păstrează verdictul, temporizarea și atașamentele primite; componenta de randare nu deduce un rezultat nou din text sau imagini.

</details>

## Contracte permanente

- Selectarea păstrează invocări întregi, toate eșecurile și inventarul omisiunilor.
- Așteptarea, valoarea observată și cauza originală rămân asociate aceleiași invocări.
- Capturile Android originale sunt încorporate PNG Base64 și aparțin punctului de control care le-a produs.
- Componentele, partidele simulate, reluarea și acțiunile Android au tipuri și limite distincte.
- Republicarea păstrează identitatea execuției originale; lipsa unui interval temporal rămâne explicită.
- Publică rezultatele și recipisele execuției în depozitul de dovezi configurat.

## Configurare și responsabilități

| Mecanism | Contract responsabil |
|---|---|
| Selecție, grupare și navigare | [Politica prezentării](ATF_Presentation.md) · [Calificarea resurselor](ATF_Presentation.md#consumer-resource-envelope) |
| Acțiuni, comparații și imagini | [Contractul Android](ATF_Android.md) |
| Afișarea și istoricul scorului | [Contractul afișării](ATF_Display.md) · [Istoricul scorului](../../game/ATF_ScoreHistory.md) |
| Execuție originală și republicare | [Măsurarea timpilor](ATF_PhaseTiming.md) |
| Înregistrare și acceptare pe scop | [Predarea rezultatelor](ATF_Handoff.md) |
| Integritate și acces la conținut | [Auditul publicării](ATF_Audit.md) |

Defectele de date de intrare se corectează în consumator; cerințele generice ale bibliotecii sunt direcționate prin [feedback](../../feedback/README.md). Identitatea binară se citește din configurația și proveniența livrării, fără versiuni sau rezultate copiate în acest ghid.

## Verificarea contractelor

| Întrebare | Verificare responsabilă |
|---|---|
| Sunt păstrate eșecurile și omisiunile declarate? | [Politica de selecție la unit](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionPolicyUnitTest.java) păstrează checkpointurile eșuate în toate modurile. [Contractul de captură](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) verifică selecția configurată și limitele. |
| Cum se împarte acoperirea Reporting între unit și componentă? | [Calificarea Reporting](../execution/ATF_CollectionExecution.md#reporting-qualification) leagă testele responsabile de comparația măsurată. |
| Valorile publicate corespund intrării? | [Testele unitare ale auditului HTML](../../../atf-tests/src/test/java/atf/tests/learning/LearningReportHtmlAuditUnitTest.java) verifică mutațiile câmpurilor și ale proprietarului. [Componenta raportului de învățare](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) verifică integritatea fragmentelor și respinge un punct de control preluat din altă invocare într-un raport randat. |
| Captura rămâne în punctul ei de control? | [Testul unitar PNG pe Android](../../../atf-test-android/src/test/java/atf/android/evidence/AndroidScreenshotEvidenceUnitTest.java) verifică numele și octeții originali. [Reluarea observației](../../../atf-tests/src/test/java/atf/tests/contracts/LegacyUiMediaReportContractTest.java) păstrează captura în raport, sub titlul punctului de control, și înregistrează zero aserții de joc. |
| Ce verificări refuză capturile Web înainte de publicare? | [Testele unitare de admitere a capturilor](../../../atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java) păstrează titlul și octeții PNG originali și refuză capturile lipsă, externe sau invalide. [Componenta de publicare Web](../../../atf-tests/src/test/java/atf/tests/reporting/browser/BrowserExtentPublicationComponentTest.java) verifică ordinea capturilor în Extent și confirmă că o captură externă nu lasă un raport HTML parțial. |
| Ce se întâmplă dacă publicarea refuză raportul pregătit? | [Testele unitare](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationRefusalUnitTest.java) acoperă eroarea de randare, refuzul verificatorului, limita de octeți, modificarea conținutului și o eroare de memorie simulată. [Componenta de publicare](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/ComponentPublicationComponentTest.java) verifică păstrarea raportului canonic la refuz și promovarea raportului valid. |
| Cum păstrează rapoartele dovezile? | [Testele unitare de prezentare](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java) păstrează valorile opționale originale și totalurile pentru FULL cu un proprietar. [Matricea de publicare](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) verifică comparațiile și PNG-urile originale în Extent pentru FULL cu doi proprietari și în HTML autonom pentru AUTO și SUMMARY. |
| Se poate publica pentru alt joc? | [Admiterea domeniului](../../learning/ATF_GameTransfer.md) cere adaptor semantic; existența API-ului generic nu stabilește sensul unui eveniment nou. |

[Verificarea focalizată](../../../atf-tests/README.md#verificare-focalizată) deține comanda de pornire. Contractele de date, structura HTML și interacțiunea în browser au calificări distincte; un rezultat static nu certifică navigarea interactivă.
