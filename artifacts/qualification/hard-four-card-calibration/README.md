# Probabilitatea Hard după mărimea mâinii în Whist

<a id="probabilitatea-hard-în-whist-la-patru-și-cinci-cărți"></a>
<a id="probabilitatea-hard-în-whist-la-patrușase-cărți"></a>

## Pe scurt

Evaluarea verifică estimarea probabilității ca licitația înregistrată să coincidă cu numărul final de levate. Refolosește simulări înregistrate de Whist românesc standard la patru locuri.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":24,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    TRACE["Joc înregistrat"] -->|reia| ORACLE["Oracol de reguli"]
    ORACLE -->|fixează| PREFIX["Prefix public"]
    PREFIX -->|estimează| PAIR["Pereche estimări"]
    PAIR -->|evaluează| BRIER["Scor Brier"]
```

<details>
<summary><strong>Legendă — dovezi și estimări pereche</strong></summary>

- Oracolul de reguli verifică independent acțiunile înregistrate și numărul final de levate. Estimarea primește cărțile jucătorului și istoricul public din momentul licitației.
- Ambele estimări păstrează mecanismul de eșantionare și regula de oprire din producție. Controlul neutru dă ponderea 1 fiecărei ipoteze despre licitațiile anterioare.
- Scorul Brier măsoară media pătratelor erorilor de probabilitate pentru îndeplinirea exactă a contractului. Un scor mai mic e mai bun. Intervalul grupează diferențele după seed.

</details>

## Rezultate

- Fiecare rulare folosește 40 de trasee înregistrate cu aceleași opt seeduri deja expuse. Probele folosesc 16 distribuții distincte pentru fiecare mărime până la șapte cărți și 32 la opt cărți.
- Oracolul a verificat 60.416 acțiuni legale în 128 de partide. JVM a reprodus deciziile Normal și scorurile complete.
- Controalele au respins rezultate de levată, prefixe publice și valori ale suportului efectiv alterate.

Tabelul cuprinde pozițiile cu licitații anterioare. Masa Normal folosește patru politici Normal din producție. Masa mixtă folosește un Normal și trei politici lacome bazate pe date publice, cu patru rotații ale locurilor.

| Mărimea mâinii și dovada | Masă | Perechi de estimări | Brier Hard | Brier neutru | Diferență | Interval descriptiv de 95% |
| --- | --- | ---: | ---: | ---: | ---: | --- |
| <a id="mâini-de-patru-cărți"></a><a id="four-card-calibration"></a>[Patru cărți, mâinile 7 și 18](evidence/qualification.json) | Normal | 48 | 0,19874 | 0,20836 | −0,00961 | [−0,01729, −0,00150] |
| Patru cărți | Mixtă | 192 | 0,19692 | 0,20598 | −0,00905 | [−0,01459, −0,00193] |
| <a id="mâini-de-cinci-cărți"></a><a id="five-card-calibration"></a>[Cinci cărți, mâinile 8 și 17](evidence/five-card-qualification.json) | Normal | 48 | 0,20641 | 0,21248 | −0,00607 | [−0,01431, +0,00109] |
| Cinci cărți | Mixtă | 192 | 0,22037 | 0,22520 | −0,00483 | [−0,00997, +0,00023] |
| <a id="six-card-calibration"></a>[Șase cărți, mâinile 9 și 16](evidence/six-card-qualification.json) | Normal | 48 | 0,17148 | 0,16499 | +0,00649 | [+0,00241, +0,01127] |
| Șase cărți | Mixtă | 192 | 0,21194 | 0,21150 | +0,00044 | [−0,00510, +0,00721] |
| <a id="seven-card-calibration"></a>[Șapte cărți, mâinile 10 și 15](evidence/seven-card-qualification.json) | Normal | 48 | 0,22425 | 0,22795 | −0,00371 | [−0,00904, +0,00140] |
| Șapte cărți | Mixtă | 192 | 0,23637 | 0,23936 | −0,00299 | [−0,00763, +0,00121] |
| <a id="eight-card-calibration"></a>[Opt cărți, mâinile 11–14](evidence/eight-card-qualification.json) | Normal | 96 | 0,20370 | 0,21023 | −0,00653 | [−0,0124443, +0,0000016] |
| Opt cărți | Mixtă | 384 | 0,26424 | 0,26557 | −0,00133 | [−0,00407, +0,00140] |

- Înainte de prima licitație, toate perechile de estimări au coincis cu controlul neutru. Comparația a folosit 80 de perechi pentru fiecare mărime până la șapte cărți și 160 la opt cărți.
- Patru cărți. Intervalele pentru mâna 7 și pentru licitatorul Normal la masa mixtă includ zero. Medianele au fost de 64 de eșantioane pentru Hard și 32 pentru controlul neutru, cu oprirea anticipată din producție.
- Cinci cărți. Ambele intervale includ zero. Medianele au fost de 64 de eșantioane pentru Hard și 48 pentru controlul neutru la ambele mese, cu oprirea anticipată din producție.
- Șase cărți. Hard a avut un scor mai slab decât controlul neutru la masa cu patru politici Normal. Intervalul pentru masa mixtă include zero. Ambele rezultate descriu eșantionul de dezvoltare refolosit.
- Șapte cărți. Hard a avut un scor Brier observat mai mic la ambele mese. Ambele intervale descriptive includ zero.
- Opt cărți. Cele 640 de perechi acoperă toate cele patru mâini de opt cărți. Hard a avut un scor Brier observat mai mic la ambele mese, iar ambele intervale descriptive includ zero.

### Dovezi rămase

[Criteriile rămase pentru calibrare și forță de joc](../../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare) sunt în registrul de feedback AI.

[Admiterea partidelor înregistrate](../../../docs/learning/ATF_Corpus.md#independently-recorded-games) descrie verificările de proveniență, expunere și reluare.

<a id="recorded-play-admission"></a>

### Verificarea admiterii partidelor înregistrate

- Verificarea a reluat 24 de mâini dintr-o partidă Normal de dezvoltare. A reconciliat toate cele 96 de observații de la licitație, cu licitațiile ulterioare și rezultatul păstrate în afara observației jucătorului.
- Cele șase controale negative au fost respinse. Verificarea suprapunerii a identificat și o copie reetichetată după distribuțiile păstrate.
- Lotul verificat are zero partide independente admise. Calibrarea necesită un lot care poate fi reluat, cu sursa și istoricul expunerii verificate.

[Dovada verificării admiterii](evidence/recorded-play-admission.json)
