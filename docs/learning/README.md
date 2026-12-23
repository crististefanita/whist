# Învățarea și evaluarea offline

## Pe scurt

Fiecare candidat reprezintă o modificare identificată a licitării sau a alegerii cărții. Protocolul precizează rolul evaluat, sursele, familiile de adversari, profilul de scor și distribuțiile înaintea execuției.

[Laboratorul AI](../../whist-lab-app/ai-lab/README.md) deține uneltele și sursele experimentale. [Lansatoarele comune](../../scripts/README.md) selectează configurația și resursele execuției izolate.

## Alegerea ghidului

| Întrebare | Ghid | Rezultat |
|---|---|---|
| Cum îmbunătățesc o politică? | [Evoluția politicilor](ATF_PolicyEvolution.md) | O regresie focalizată și un candidat cu modificări explicite ale parametrilor. Recalcularea contextului mâinii păstrează parametrii acceptați. |
| Ce partide și intrări pot folosi? | [Corpusul](ATF_Corpus.md) | O partiție definită și integritatea verificată a intrărilor. |
| Ce observații merită păstrate? | [Selecția](ATF_Selection.md) | Lecții distincte pentru o analiză focalizată. |
| Cum compar două politici? | [Arena](ATF_Arena.md) | Rezultate pereche pe distribuție și loc la masă. |
| Ce intervale de evaluare au fost deja expuse? | [Registrul de evaluare](ATF_EvaluationRegistry.md) | Verificarea intervalului față de expunerea înregistrată. |
| Ce dovezi și date păstrez? | [Retenția](ATF_Retention.md) | Date externe cu scopul și proveniența înregistrate. |
| Ce pot transfera către alt joc? | [Transferul către alt joc](ATF_GameTransfer.md) | Contracte reutilizabile și criterii de acceptare pentru primul adaptor. |

## Etapele calificării

| Etapă | Ce se verifică |
|---|---|
| Diagnostic | Se extrage o observație publică dintr-o partidă de dezvoltare. Un contraexemplu trebuie justificat independent de rezultatul înregistrat. |
| Componentă | Se verifică legalitatea mutării, necesarul contractului, cartea întoarsă și cazurile în care concluzia încetează să fie valabilă. |
| Dezvoltare | Fiecare pereche folosește distribuții și locuri identice. Rezultatele se separă pe rol, familie de adversari și mărimea mâinii. |
| Evaluare rezervată | Sursele sunt înghețate înainte de deschiderea intervalului. Registrul extern păstrează intervalele utilizate. |
| Decizie | Se aplică pragurile declarate și cerința de progres strict. Rezultatele neutre și negative rămân disponibile. |

## Interpretare

- Comparația JVM dintre Hard și Normal din producție a folosit 64 de perechi de partide complete și a grupat incertitudinea pe seed. Dovezile tratează separat scorul, contractele exacte și interpretarea probabilităților. [Calificarea strategică pe profil](../../artifacts/qualification/hard-normal-strategy-pairs/README.md)
- Comparația suplimentară cu motorul JVM din producție a acoperit 48 de perechi împotriva unui adversar care își adaptează jocul la contract, cu distribuții înghețate pentru dezvoltare și toate cele patru locuri. [Lotul cu adversar adaptat la contract](../../artifacts/qualification/ai-hard-contract-aware-cohort/README.md)

- Un seed cu locurile rotite dă mai multe partide corelate.
- Contractele exacte, punctele și victoriile împărțite la egalitate se citesc separat.
- Numărul lumilor fezabile enumerate este o măsură a domeniului demonstrației. O probabilitate necesită și un model al distribuției lor.
- O alegere diferită poate schimba licitațiile și scorurile mâinilor ulterioare. Prima divergență trebuie identificată înainte de atribuirea câștigului.

## Reproducere

[Lansatorul colecțiilor](../../scripts/run-whist-collection.ps1) selectează turneul după schema protocolului și verifică sursele înghețate. [Ghidul comenzilor](../testing/execution/ATF_Collections.md#experimente-și-surse-înghețate) deține parametrii, modurile de suprapunere și precondițiile efective.

- O copie executată este identificată prin sursele și configurația capturate; o modificare live nu o recalifică retrospectiv.
- Reproducerea unei evaluări vechi folosește sursele ei păstrate și nu deschide o nouă evaluare neatinsă.
- [Registrul comun](ATF_EvaluationRegistry.md) confruntă intervalele și expunerea istorică independent de corpus. Dezvoltarea poate rejuca distribuții, iar continuarea păstrează identitatea; niciuna nu reprezintă un lot nou neatins.

## Reguli stabile și date de experiment

[Regulile și configurarea AI](../ai/ATF_RulesConfiguration.md) dețin inventarul manifestelor și efectul lor executabil. Codul, schema și parametrii versionați identifică mecanismul; partidele, selecțiile concrete și rezultatele aparțin depozitului extern.

[Contractul corpusului](ATF_Corpus.md) definește formatul și partițiile, iar [retenția](ATF_Retention.md) definește păstrarea provenienței. Modificarea numelui sau locației unei selecții nu face un lot expus din nou neatins.

## Ciclul de îmbunătățire

[Procedura de evoluție](ATF_PolicyEvolution.md) deține pașii și criteriile de ieșire. Această hartă orientează lectura; arena, componentele și colecțiile dețin contractele specializate.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    DIAG["Diagnostic de<br/>dezvoltare"] -->|formulează| RULE["Regulă generală"]
    RULE -->|verifică| TEST["Componentă<br/>independentă"]
    TEST -->|califică| FREEZE["Candidat înghețat"]
    FREEZE -->|compară| HELD["Lot rezervat"]
    HELD -->|informează| REVIEW["Revizie de<br/>promovare"]
```

<details>
<summary><strong>Legendă: protocolul precede evaluarea</strong></summary>

- Rolurile, adversarii, scorul, distribuțiile, bugetele și criteriile sunt declarate înaintea lotului rezervat.
- Rezultatul acestuia informează promovarea fără ajustarea retrospectivă a candidatului sau a pragurilor.

</details>

Pentru prima îmbunătățire, urmați [diagnosticul și regresia mică](ATF_PolicyEvolution.md#din-partidă-într-o-întrebare-precisă), apoi [compararea jocurilor](ATF_PolicyEvolution.md#cum-comparăm-jocurile) și [promovarea](ATF_PolicyEvolution.md#când-promovăm). Protocolul se stabilește înaintea evaluării rezervate.

O înfrângere localizează analiza, fără a demonstra singură o eroare. Mâinile complete sunt admise în auditul de după joc, în timp ce politica rămâne limitată la [observația permisă](../ai/ATF_DecisionModel.md#contractul-unei-decizii).

[Arena](ATF_Arena.md) · [Componente AI](../testing/components/ATF_AiComponents.md) · [Comenzi](../testing/execution/ATF_Collections.md)
