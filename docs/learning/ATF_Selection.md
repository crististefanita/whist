# Selecția focalizată pentru învățare

## Pe scurt

Selecția focalizată reduce volumul de analiză la jocurile care aduc lecții distincte despre licitare și carte. Algoritmul, criteriile și validatoarele aparțin proiectului; selecția concretă și rezultatele ei sunt date externe.

## Mecanisme și stadiu

Selecția datelor pentru analiză are mecanisme distincte, cu statut explicit:

| Mecanism | Implementare și limită |
|---|---|
| Corpus activ | [whist-active-corpus](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs): deduplicare a urmelor, origini protejate, acoperire ponderată prin raritate și schimburi cu progres strict, în bugetul declarat. |
| Exemple de diagnostic | [whist-casebook](../../whist-lab-app/ai-lab/tools/corpus/whist-casebook.mjs): selectează câștiguri și regresii pe familie, plus erori de contract pe mărimea mâinii; din partidele alese extrage primele observații eligibile ale actorului după mărime și tipul deciziei. |
| Subset focalizat după categorii | [Selectorul focalizat](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus-focus.mjs) verifică un subset al manifestului de dezvoltare declarat, impune acoperirea minimă pentru fiecare lecție și consultă registrul de evaluare. |

```mermaid
flowchart LR
    ARCH[Partide development] -->|curatează| ACTIVE[Manifest activ]
    RUN[Invocări development] -->|selectează motive| CASE[Casebook]
    ARCH -->|furnizează partidele| CASE
    CASE -->|proiectează| OBS[Observații publice]
```

<details>
<summary><strong>Legendă: varietatea datelor și corectitudinea deciziei</strong></summary>

- Curatorul produce corpusul activ, iar casebook-ul consumă separat invocări și partide de dezvoltare declarate.
- Ambele păstrează proveniența; categoriile și exemplele extrase nu sunt acoperire de cod și nu etichetează o acțiune drept optimă.

</details>

## Selectarea unui subset după categorii

Furnizați SHA-256 pentru `manifest.json` părinte, criteriile JSON și un director de ieșire nou. Selectorul folosește spațiul de distribuții pentru Whist românesc la patru jucători. Fiecare criteriu declară `lesson` și `minimumGames`, calculate pe distribuții cu seed distinct și urme deduplicate.

```text
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs focus <active-folder> <manifest-sha256> <criteria.json> <fresh-output>
```

De exemplu, `{"schemaVersion":1,"criteria":[{"lesson":"independent/2/exact/zero/void","minimumGames":1}]}` cere o distribuție eligibilă pentru acea lecție.

Selectorul citește seedul și numărul de jucători din manifestul părinte sigilat înainte să deschidă jocurile. Regenerați manifestele vechi care nu conțin aceste câmpuri cu [utilitarul pentru corpusul activ](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs).

Selectorul verifică inventarul de dezvoltare și octeții jocurilor față de manifestul părinte. Consultă registrul comun de evaluare și refuză loturile rezervate sau acoperirea insuficientă înainte de publicare. Rezultatul păstrează octeții jocurilor selectate, hashurile pentru manifestul părinte, criterii și registru, precum și acoperirea măsurată.

[Calificarea selectorului focalizat](../../release/whist-focus-selection/README.md)

## Categorii de diagnostic

- Rolul politicii, mărimea mâinii și sensul diferenței dintre licitat și câștigat.
- Poziția în licitație, dezechilibrul mesei și necesarul individual.
- Numărul de atuuri, lipsurile de culoare, secvențele și ieșirile legale.
- Consecințele pentru punctele de bază și seria configurată.
- Prima diferență observabilă dintre două politici pe aceeași distribuție și același loc.

## Invariante de proces

- [Corpusul](ATF_Corpus.md) deține partiția, identitatea, hash-urile și replay-ul independent înaintea analizei.
- [Publicarea atomică a uneltelor](ATF_Corpus.md#publicarea-atomică-a-uneltelor) păstrează private selecțiile parțiale și refuză destinațiile existente fără a schimba criteriile selecției.
- [Componentele AI](../testing/components/ATF_AiComponents.md) dețin martorul legal, proiecția actorului și așteptarea justificată.
- [Protocolul offline](README.md#ciclul-de-îmbunătățire) deține înghețarea, lotul rezervat și promovarea.

Selecția pentru învățare și [selecția pentru prezentare](../testing/reporting/ATF_Presentation.md) au scopuri diferite. Alegerea unor exemple într-un HTML nu modifică populația executată, corpusul activ sau statutul datelor rezervate.
