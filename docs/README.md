# Documentația Whist Lab

## Pe scurt

Documentația leagă regulile de Whist, politicile AI și dovezile folosite pentru verificarea schimbărilor. README-ul fiecărei arii trimite la ghidul care deține contractul.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Question["Întrebare sau<br/>schimbare"] -->|trimite| Game["Joc și motor"]
    Question -->|trimite| AI["AI și învățare"]
    Question -->|trimite| Platform["Platformă și<br/>livrare"]
    Game -->|verifică prin| Proof["Teste și raportare"]
    AI -->|verifică prin| Proof
    Platform -->|verifică prin| Proof
```

<details>
<summary><strong>Legendă — responsabilitate și limita verificării</strong></summary>

- Identifică aria care deține comportamentul schimbat.
- Urmează ghidul ei către cod, nivelul de testare și dovezi.

</details>

## Arii de documentație

| Arie | Întrebarea principală |
|---|---|
| [Joc](game/README.md) | Care sunt regulile, variantele, nivelurile și datele scorului? |
| [Jucători AI](ai/README.md) | Cum se transformă informația permisă într-o decizie? |
| [Învățare offline](learning/README.md) | Cum folosim corpusul, comparațiile și evaluarea rezervată? |
| [Testare](testing/README.md) | Ce nivel, colecție și oracol verifică schimbarea? [Matrice modul × nivel](testing/ATF_TestingStrategy.md#matrice-detaliată-modul--nivel-de-testare). |
| [Raportare](testing/reporting/README.md) | Cum păstrăm rezultatele și verificăm publicarea lor? |
| [Platformă](platform/README.md) | Cum integrăm bibliotecile binare, livrăm Android și verificăm adaptorul iOS local? |
| [Guvernanță](governance/README.md) | Cum menținem calitatea codului, documentelor și schimbărilor? |
| [Feedback](feedback/README.md) | Ce lacune sau calificări rămân deschise și cine le deține? |

## Trasee uzuale

| Ce s-a schimbat | Începe cu | Ce verifici |
|---|---|---|
| O regulă de joc | [Reguli și variante](game/README.md) | Verifică profilul variantei, motorul, testul independent și ajutorul bilingv. [Dovezi pe funcții](testing/ATF_TestingStrategy.md#capability-evidence) |
| O politică AI | [Evoluția politicilor](learning/ATF_PolicyEvolution.md) | Verifică informația permisă, modelul deciziei, regresia locală și protocolul de evaluare. |
| Un adaptor de joc | [Transferul către alt joc](learning/ATF_GameTransfer.md) | Verifică regulile domeniului, adaptorul și oracolul independent înainte de antrenare. |
| Un flux Android | [Verificarea Android](testing/ATF_Android.md) | Identifică APK-ul și compară dovezile de componentă și de pe dispozitiv pentru aceeași stare de joc. |
| Un candidat de livrare | [Calificarea livrării](testing/ATF_ReleaseQualification.md) | Verifică intrările fixate, dovezile și verdictul. [Pilotul de recuperare LangGraph](testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery) |
| O modificare de documentație | [Guvernanța documentației](governance/ATF_Documentation.md) | Verifică ghidul responsabil, legăturile și ambele ediții. |

## Surse și limite

| Document | Responsabilitate | Traseu de lectură |
|---|---|---|
| [README-ul proiectului](../README.md) | Acces la produs, arhitectură și responsabilitățile modulelor | Începe aici; urmează legătura spre modul sau zonă. |
| README-ul zonei | Limita zonei și harta ghidurilor sale | Alege mecanismul care deține întrebarea. |
| Ghidul mecanismului | Contracte, configurare, verificare și limite explicite | Urmează legăturile spre codul și testele curente. |
| [Indexul de feedback](feedback/README.md) | Lacune deschise și criterii observabile de închidere | Mută regulile finalizate în ghidul responsabil. |

[Bunele practici documentare](governance/ATF_Documentation.md) guvernează această ierarhie și legendele schematice. Rezultatele rulărilor și notele editoriale aparțin auditului, cu dovezile livrate indexate în `artifacts/`.
