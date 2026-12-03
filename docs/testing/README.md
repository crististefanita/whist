# Testarea Whist Lab

<!-- atf-testing-strategy-owner -->

## Pe scurt

Testarea separă corectitudinea unei reguli, colaborarea componentelor, calitatea politicii și interacțiunile randate pe Android și Web.
Nivelul exprimă limita verificată, iar colecția selectează cazurile și costul execuției.

## Alegerea verificării

### Contracte și niveluri de testare

| Întrebare | Ghid |
|---|---|
| Ce modul deține testul și ce nivel este declarat? | [Ghid de testare și matrice detaliată](ATF_TestingGuide.md) |
| Ce graniță aparține nivelului unitar, de componentă, de integrare sau E2E? | [Arhitectura testelor](ATF_Architecture.md) |
| Ce selecție rulez pentru schimbarea mea? | [Colecții și comenzi](ATF_Collections.md) |
| Cum justific o decizie AI fără mâinile adverse reale? | [Componente și oracole](ATF_AiComponents.md) |
| Cum transfer lecțiile către alt joc sau un produs nou? | [Lecții, mock-uri și adaptoare](../learning/ATF_PolicyEvolution.md#lecții-transferabile-către-alte-jocuri-și-produse) |
| Cum verific regulile și scorul unei partide? | [Verificarea jocului](ATF_Gameplay.md) |

### Execuție și calificare

| Întrebare | Ghid |
|---|---|
| Cum pregătesc și controlez dispozitivul? | [Testarea Android](ATF_Android.md) |
| În ce ordine pregătesc testele și dovezile unui release? | [Calificare pas cu pas](ATF_ReleaseQualification.md) |
| Cum pregătesc, compilez, reiau și reutilizez o colecție? | [Executarea colecțiilor](ATF_CollectionExecution.md) |
| Ce dovezi rămân valabile pentru o livrare modificată? | [Selectarea și admiterea dovezilor](ATF_ReleaseEvidence.md) |
| Cine deține checkpointurile și recuperarea calificării? | [Executarea calificării](ATF_QualificationExecution.md) |

### Prezentare și dovezi

| Întrebare | Ghid |
|---|---|
| Cum verific geometria, derularea și capturile? | [Profiluri de ecran](ATF_Display.md) |
| Unde aparțin testele prezentării comune și ale adaptoarelor? | [Core și matrice detaliată modul × nivel](ATF_TestingGuide.md#granițe-gradle-și-browser) |
| Ce pot verifica despre display fără emulator? | [Componente display](ATF_DisplayComponents.md) |
| Cum verific jocul, geometria și gesturile în browser? | [Componentele adaptorului și Playwright](../platform/ATF_BrowserPresentation.md#verificare) |
| Cum refolosesc APK și Web aserțiunile fazelor pentru fiecare loc? | [Continuitatea comună a mesei](ATF_TableContinuity.md) |
| Cum auditez componentele Gradle fără raportări paralele? | [Captură și colecții Gradle](ATF_GradleComponents.md) |

## De la proprietate la rezultat

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    CONTRACT["Proprietate"] -->|delimitează| LEVEL["Nivel minim"]
    LEVEL -->|selectează| SUITE["Cazuri și resurse"]
    SUITE -->|confruntă prin| ORACLE["Oracol independent"]
    ORACLE -->|justifică| RESULT["Rezultat și limite"]
```

<details>
<summary>Legendă: așteptarea precede prezentarea</summary>

- Testul stabilește așteptarea din regulă, invariant sau implementare independentă.
- Publicarea păstrează rezultatul capturat și nu repetă jocul ori oracolul.

</details>

O modificare de politică adaugă [evaluarea rezervată](../learning/README.md) după regresiile de domeniu. O modificare de publicare cere [auditul rezultatului](../reporting/ATF_Audit.md), iar reorganizarea se verifică prin [guvernanță](../governance/README.md).

Pentru un alt joc, [admiterea domeniului](../learning/ATF_GameTransfer.md) cere reguli confirmate, observație permisă și oracol înaintea primelor componente. Colecțiile Whist și un mock al lor păstrează domeniul pentru care au fost construite; adaptorul nou își califică propriile stări și tranziții.

## Strategia comună

Acesta este documentul normativ unic al strategiei de testare. Ghidurile tematice descriu aplicarea unui contract, iar README-urile testelor descriu selecțiile și precondițiile; toate se raportează la aceeași strategie, indiferent de release.

| Schimbare | Verificare principală | Completare necesară |
|---|---|---|
| Regulă, scor sau salvare | Teste unitare pentru reguli și calcule deterministe. Componente pentru interacțiuni și cazuri negative. | Folosește cea mai mică poziție reproductibilă sau un checkpoint, inclusiv înaintea scorului final. |
| Geometrie și display | Componente pentru limite, intersecții, centrare și populația extremă. | Sanity nativ pe profilurile care disting riscul: mână minimă/maximă, locuri la masă și licitare. |
| Navigare sau interacțiune | Componente cu date controlate și adaptoare comune pentru matricile de stare și afișaj. | Un E2E scurt existent când contează tranziția reală de platformă. |
| Serializare și publicare | Contracte de format, probe negative și replay offline. | Identitatea rezultatului, randarea Extent și disponibilitatea fallback-ului se califică separat. |
| Documentație și arhivare | Guvernanță, linkuri locale și integritatea dovezilor mutate. | Publicarea confruntă separat adresa versiunii și snapshot-ul notelor. |

Componentele folosesc un oracol independent de calculul verificat. Replay-ul citește trace-ul existent și păstrează identitatea lui; o republicare nu devine o nouă execuție Android.

Selecția urmează riscul observabil. [Matricea de afișaj](ATF_Display.md#matricea-minimă-după-risc) păstrează variațiile geometrice în componente și adaugă Android pentru font, gesturi și compoziția reală; o combinație nouă se adaugă când poate distinge un defect.

- **Izolare:** construiți în TMP și păstrați rulările intermediare în depozitul extern configurat; scenariile native cer rezervare exclusivă, stare inițială explicită și restaurarea datelor.
- **Audit:** fiecare verdict se leagă de surse, dependențe și binarul executat; checkpoint-ul păstrează acțiuni, așteptat/observat, aserții și captură, după nivelul verificării.
- **Randare:** confruntați pașii, secțiunile expandabile și imaginile cu trace-ul; consemnați distinct verificarea statică și interacțiunea efectivă în browser.
- **Limite:** un test omis, un diagnostic incomplet ori un eșec de publicare rămâne explicit în dosarul rezultatului; nu este transformat în PASS funcțional.

### Transferul verificărilor

- Identifică proprietatea și intrările care o pot infirma.
- Rulează matricea pe implementarea reală a componentei. Adaugă un control negativ pentru fiecare refuz pe care îl transferi.
- Păstrează tranziția reprezentativă minimă care trece efectiv prin platformă. Joacă cel mult două mâini și pornește dintr-un checkpoint legal pentru închiderea scorului, clasamentul final și Joacă din nou. [Matricea transferului](ATF_Architecture.md#mutarea-verificărilor-din-e2e-în-componente)

## Ce înseamnă verificat

| Verdict | Dovadă | Limită |
|---|---|---|
| Execuție | Cazurile reale au evaluat contractul și refuzurile relevante; cauza originală și curățarea sunt păstrate. | Un test verde nu dovedește că toate comparațiile sale au fost publicate. |
| Date publicate | Invocările și comparațiile capturate se regăsesc la proprietarul corect, cu inputul și observația necesare înțelegerii. | Prezența în HTML nu dovedește că datele sunt accesibile în interfața raportului. |
| Randare | HTML-ul identificat prin hash este verificat detașat: secțiuni pliabile, ultimul rând, navigare și imagine integrală când există. | Revizia raportului nu execută din nou aplicația sau oracolul. |

[Contractul auditului](../reporting/ATF_Audit.md) deține aceste verificări. În dosarul unei rulări, fiecare verdict își declară scopul; un control static sau o probă pe un singur proprietar nu califică implicit întregul arbore interactiv.

- **Populație:** clasa, metoda și invocarea parametrizată identifică un caz; aserțiunile, checkpoint-urile și mâinile jucate sunt unități distincte.
- **Suprapunere:** o clasă rulată individual, apoi prin suită, ori aceeași selecție în Extent și fallback nu adaugă automat alte cazuri unice.
- **Raportare:** selecțiile de componentă și E2E publică rapoarte Extent agregate pe suită sau scop declarat, cu comparațiile capturate în timpul testului. Rezultatul JUnit și capturile fac parte din auditul selecției, fără a substitui datele comparației; unitarele rămân o categorie distinctă.
- **Închidere:** selecția executată se confruntă cu selecția cerută; un caz dispărut, un abort sau o omisiune relevantă se explică înaintea calificării.

## Rezultate pe versiuni

| Intrare | Responsabilitate |
|---|---|
| Strategia și matricea | Nivelul minim, selecția după risc, proprietarul și condițiile de acceptare; fără rezultate ale unei execuții. |
| README-ul testelor | Clasele sau suitele selectate, precondițiile, comenzile și interpretarea rezultatului. |
| Dosarul release-ului | Identitățile efectiv verificate, rapoartele agregate și starea acoperirii fiecărei selecții. |

Un raport canonic reprezintă o selecție identificată. Suitele focalizate sunt submulțimi declarate ale selecției primare; aceeași invocare executată prin mai multe intrări se numără o singură dată în populația unică.

- **Navigare:** componenta și E2E au intrări distincte către HTML-urile canonice ale selecțiilor.
- **Conținut:** PNG-ul rămâne inline Base64; XML-ul sau JSON-ul necesar auditului este încorporat cu identitate și proveniență.
- **Retenție:** copia separată se elimină după confruntarea datelor și verificarea HTML-ului detașat. Datele unice încă nemigrate blochează acceptarea formei finale și rămân explicit identificate.

- **Versiune:** [catalogul livrărilor](../../release/README.md) trimite la rezultate, capturi și limite; acest ghid păstrează strategia generică. Istoricul urmează [politica de retenție](../platform/ATF_ReleaseRetention.md).

- **Proces:** [indexul livrărilor](../../release/index.json) selectează dosarul activ. [Contractul livrării](../platform/ATF_AndroidDelivery.md#dosarul-unei-versiuni) deține structura și publicarea; matricea de mai sus deține selecțiile executabile.

## Prezentarea comună și proprietatea testelor

`card-table-core` deține contractele portabile și majoritatea combinațiilor de afișaj ale componentelor. Adaptoarele Android și Web dețin randarea și observațiile platformei; Whist deține cazurile legale și proiecțiile publice.

`unitTest` folosește JUnit fără Extent. Componentele capturează precondiții, fixture-uri, controale negative și aserțiuni evaluate așteptat/observat în Extent, fără poze de continuitate. E2E păstrează doar navigarea și interacțiunea esențiale la un viewport lizibil, cel mult două mâini, cu puține capturi inline.

[Harta modulelor](../../README.md#harta-modulelor) · [Matricea executabilă modul × nivel](ATF_TestingGuide.md) · [Suite canonice curente](../../release/WEB/README.md)
