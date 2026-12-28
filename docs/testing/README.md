# Testarea Whist Lab

## Pe scurt

Pornește de la riscul pentru un contract Whist. [Strategia de testare](ATF_TestingStrategy.md) stabilește selecția și acceptanța. Folosește indexul pentru probele executabile și dovezi.

## Alegerea verificării

### Contracte și niveluri de testare

| Întrebare | Ghid |
|---|---|
| Ce modul deține testul și ce nivel este declarat? | [Matricea modul × nivel de testare](ATF_TestingStrategy.md#matrice-detaliată-modul--nivel-de-testare) |
| Ce graniță aparține nivelului unitar, de componentă, de integrare sau E2E? | [Arhitectura testelor](execution/ATF_Architecture.md) |
| Ce selecție rulez pentru schimbarea mea? | [Colecții și comenzi](execution/ATF_Collections.md) |
| Cum justific o decizie AI fără mâinile adverse reale? | [Componente și oracole](components/ATF_AiComponents.md) |
| Cum transfer lecțiile către alt joc sau un produs nou? | [Lecții, mock-uri și adaptoare](../learning/ATF_PolicyEvolution.md#lecții-transferabile-către-alte-jocuri-și-produse) |
| Cum verific regulile și scorul unei partide? | [Verificarea jocului](components/ATF_Gameplay.md) |

### Execuție și calificare

| Întrebare | Ghid |
|---|---|
| Cum pregătesc și controlez dispozitivul? | [Testarea Android](ATF_Android.md) |
| În ce ordine pregătesc testele și dovezile unui release? | [Calificare pas cu pas](ATF_ReleaseQualification.md) |
| Cum pregătesc, compilez, reiau și reutilizez o colecție? | [Executarea colecțiilor](execution/ATF_CollectionExecution.md) |
| Ce dovezi rămân valabile pentru o livrare modificată? | [Selectarea și admiterea dovezilor](execution/ATF_ReleaseEvidence.md) |
| Cine deține checkpointurile și recuperarea calificării? | [Executarea calificării](execution/ATF_QualificationExecution.md) |

### Prezentare și dovezi

| Întrebare | Ghid |
|---|---|
| Cum verific geometria, derularea și capturile? | [Profiluri de ecran](reporting/ATF_Display.md) |
| Unde aparțin testele prezentării comune și ale adaptoarelor? | [Core și matrice detaliată modul × nivel](ATF_TestingStrategy.md#granițe-gradle-și-browser) |
| Ce pot verifica despre display fără emulator? | [Componente display](components/ATF_DisplayComponents.md) |
| Cum verific jocul, geometria și gesturile în browser? | [Componentele adaptorului și Playwright](../platform/ATF_BrowserPresentation.md#verificare) |
| Cum refolosesc APK și Web aserțiunile fazelor pentru fiecare loc? | [Continuitatea comună a mesei](components/ATF_TableContinuity.md) |
| Cum compar APK-ul instalat cu Chrome pe același Android? | [Procedura verificării pereche](../platform/ATF_BrowserPresentation.md#paired-device-evidence) · [Criterii de acceptanță deschise](../feedback/ATF_Platform.md#web-adapter-qualification) |
| Cum verific istoricul de scor în Android și Web? | [Contractul istoricului de scor și dovezile de pe dispozitiv](../game/ATF_ScoreHistory.md) |
| Unde aparțin verificările pure și dovezile de componentă ale raportării? | [Calificarea raportării](execution/ATF_CollectionExecution.md#reporting-qualification) |
| Cum auditez componentele Gradle fără raportări paralele? | [Captură și colecții Gradle](components/ATF_GradleComponents.md) |

## Deciziile de testare

- <a id="de-la-proprietate-la-rezultat"></a>[De la proprietate la rezultat](ATF_TestingStrategy.md#de-la-proprietate-la-rezultat)
- <a id="strategia-comună"></a>[Strategia comună](ATF_TestingStrategy.md#strategia-comună)
- <a id="transferul-verificărilor"></a>[Transferul verificărilor](ATF_TestingStrategy.md#transferul-verificărilor)
- <a id="ce-înseamnă-verificat"></a>[Ce înseamnă verificat](ATF_TestingStrategy.md#ce-înseamnă-verificat)
- <a id="rezultate-pe-versiuni"></a>[Rezultate pe versiuni](ATF_TestingStrategy.md#rezultate-pe-versiuni)
- <a id="prezentarea-comună-și-proprietatea-testelor"></a>[Prezentarea comună și proprietatea testelor](ATF_TestingStrategy.md#prezentarea-comună-și-proprietatea-testelor)
