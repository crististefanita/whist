# Selecția focalizată pentru învățare

## Pe scurt

Selecția focalizată reduce volumul de analiză la jocurile care aduc lecții distincte despre licitare și carte. Algoritmul, criteriile și validatoarele aparțin proiectului; selecția concretă și rezultatele ei sunt date externe.

## Mecanisme și stadiu

| Mecanism | Rol |
| --- | --- |
| [Corpus activ](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) | Deduplică urmele, păstrează originile protejate și prioritizează lecțiile rare în limita bugetului corpusului. |
| [Casebook](../../whist-lab-app/ai-lab/tools/corpus/whist-casebook.mjs) | Selectează câștiguri, regresii și erori mari de licitare pentru a ilustra decizii după mărimea mâinii. |
| [Selector focalizat](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus-focus.mjs) | Extrage din corpusul activ sigilat un subset care acoperă pragurile declarate pentru lecții. |

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":36,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    GAMES["Partide de<br/>dezvoltare"] -->|trec prin curator în| ACTIVE["Manifest activ<br/>sigilat"]
    ACTIVE -->|ancorează| FOCUS{"Selector<br/>focalizat"}
    RULES["Criterii și<br/>registru"] -->|impun limite| FOCUS
    FOCUS -->|publică| SUBSET["Subset și<br/>acoperire"]
    FOCUS -->|respinge| REFUSAL["Publicare<br/>oprită"]
    GAMES -->|furnizează partide| CASE["Casebook"]
    RUNS["Rulări de<br/>dezvoltare"] -->|furnizează rezultate| CASE
    CASE -->|extrage| OBS["Observații<br/>publice"]
```

<details>
<summary><strong>Legendă — traseele datelor și publicarea</strong></summary>

- Casebook-ul asociază rulările de dezvoltare încheiate cu partidele lor și păstrează observațiile publice ale actorului pentru analiză.
- Criteriile stabilesc pragurile lecțiilor. Registrul admite seedurile de dezvoltare, iar selectorul publică după atingerea fiecărui prag.
- Rezultatele păstrează identitatea surselor. Un exemplu intră în suita de regresie după verificarea independentă a așteptării.

</details>

## Selectarea unui subset după categorii

Selectorul folosește spațiul de distribuții pentru Whist românesc la patru jucători.

| Argument | Contract |
| --- | --- |
| `<active-folder>` | Corpusul activ de dezvoltare și fișierul său `manifest.json` sigilat. |
| `<manifest-sha256>` | SHA-256 al manifestului părinte. |
| `criteria.json` | Valori `lesson` distincte și un `minimumGames` întreg pozitiv pentru fiecare. |
| `<fresh-output>` | Calea unui director care încă nu există. |

```text
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs focus <active-folder> <manifest-sha256> <criteria.json> <fresh-output>
```

<details>
<summary>Exemplu de criteriu pentru o distribuție eligibilă</summary>

```json
{
  "schemaVersion": 1,
  "criteria": [{ "lesson": "independent/2/exact/zero/void", "minimumGames": 1 }]
}
```

</details>

### Admitere și publicare

- Verifică hashul manifestului părinte și octeții jocurilor. Manifestul consemnează seedul și numărul de jucători. Regenerează manifestele vechi cu [utilitarul pentru corpusul activ](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs).
- Folosește registrul de evaluare pentru a exclude seedurile rezervate. Numără seeduri și urme distincte pentru fiecare lecție. Acoperirea insuficientă oprește publicarea.
- Publică octeții originali ai jocurilor selectate, acoperirea și hashurile manifestului părinte, criteriilor și registrului.

[Calificarea selectorului focalizat](../../artifacts/qualification/whist-focus-selection/README.md)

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
