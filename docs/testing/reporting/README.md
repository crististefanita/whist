# Arhitectura publicării rezultatelor

## Pe scurt

Consumatorul Whist Lab deține selecția testelor, semantica jocului și datele de intrare pentru publicare. Biblioteca de raportare transformă înregistrările de execuție într-o prezentare autonomă, păstrând verdictele evaluate și asocierea capturilor cu testele care le-au produs.

## Unde găsești ultimele rezultate consemnate

| Ce cauți | Dovada de consultat | Ce stabilește |
|---|---|---|
| Versiunea Android curentă | [Catalogul livrărilor](../../../artifacts/README.md) · [Versiunea curentă](../../../artifacts/index.json) | Pornește de la indexul rapoartelor versiunii active. Hash-ul APK-ului, recipisele componentelor și profilurile Android native identifică domeniul calificat. |
| Publicare și randare Web | [Dosarul Web](../../../artifacts/WEB/README.md) · [Inventarul rapoartelor](../../../artifacts/WEB/index.json) | Recipisa publicării identifică buildul distribuit. Fiecare raport identifică revizia validatorului, mediul de execuție și viewportul propriu. |
| Ultima publicare Pages consemnată | [Acțiunea Pages #110](https://github.com/crististefanita/whist/actions/runs/48184274016) | Înregistrează pachetul publicat și verificările de împachetare pe commitul fluxului. Dosarul Web păstrează traseele originale din browser. |
| Paritatea APK și Web pe același Android | [Limitele dosarului Web](../../../artifacts/WEB/README.md) | Comparația deschisă se urmărește separat de emularea mobilă în browserul desktop, verificările componentelor portabile și fluxurile APK-ului semnat. |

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
- Rezultatele și referințele lor sunt publicate în depozitul extern configurat.

## Configurare și responsabilități

| Mecanism | Contract responsabil |
|---|---|
| Selecție, grupare și navigare | [Politica prezentării](ATF_Presentation.md) · [Calificarea resurselor](ATF_Presentation.md#consumer-resource-envelope) |
| Acțiuni, comparații și imagini | [Contractul Android](ATF_Android.md) |
| Execuție originală și republicare | [Măsurarea timpilor](ATF_PhaseTiming.md) |
| Înregistrare și acceptare pe scop | [Predarea rezultatelor](ATF_Handoff.md) |
| Integritate și acces la conținut | [Auditul publicării](ATF_Audit.md) |

[Politica de prezentare](ATF_Presentation.md) definește volumul și selecția datelor de intrare. [Contractul Android](ATF_Android.md) definește relația acțiune–observație–comparație, iar [predarea rezultatelor](ATF_Handoff.md) definește publicarea atomică.

Defectele de date de intrare se corectează în consumator; cerințele generice ale bibliotecii sunt direcționate prin [feedback](../../feedback/README.md). Identitatea binară se citește din configurația și proveniența livrării, fără versiuni sau rezultate copiate în acest ghid.

## Verificarea contractelor

| Întrebare | Verificare responsabilă |
|---|---|
| Sunt păstrate eșecurile și omisiunile declarate? | [EvidenceSelectionContractTest](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) verifică selecția, limitele și configurația capturată. |
| Valorile publicate corespund intrării? | [LearningRunReportContractTest](../../../atf-tests/src/test/java/atf/tests/learning/LearningRunReportContractTest.java) confruntă valorile și mutațiile deliberate. |
| Captura rămâne în punctul ei de control? | [AndroidInlineScreenshotReportContractTest](../../../atf-tests/src/test/java/atf/tests/contracts/AndroidInlineScreenshotReportContractTest.java) verifică PNG-ul inline, inclusiv observația fără aserții inventate. |
| Se poate publica pentru alt joc? | [Admiterea domeniului](../../learning/ATF_GameTransfer.md) cere adaptor semantic; existența API-ului generic nu stabilește sensul unui eveniment nou. |

[Verificarea focalizată](../../../atf-tests/README.md#verificare-focalizată) deține comanda de pornire. Contractele de date, structura HTML și interacțiunea în browser au calificări distincte; un rezultat static nu certifică navigarea interactivă.

- [Contractele afișării](ATF_Display.md)
