# Probabilitatea Hard în Whist la patru și cinci cărți

## Pe scurt

Evaluarea refolosește simulări înregistrate de Whist românesc standard la patru locuri. La fiecare licitație înregistrată, verifică estimarea probabilității ca licitația să coincidă cu numărul final de levate. Proba acoperă mâinile 7 și 18 la patru cărți și mâinile 8 și 17 la cinci cărți.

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

- Eșantionul conține 16 distribuții distincte pentru fiecare mărime de mână, din 40 de partide înregistrate cu aceleași opt seeduri deja expuse.
- Oracolul a verificat 60.416 acțiuni legale în 128 de partide, iar JVM a reprodus deciziile Normal și scorurile complete.
- Controalele au respins rezultate de levată, prefixe publice și valori ale suportului efectiv alterate.

### Mâini de patru cărți

| Poziții cu licitații anterioare | Perechi de estimări | Brier Hard | Brier neutru | Diferență | Interval descriptiv de 95% |
|---|---:|---:|---:|---:|---|
| Patru politici Normal din producție | 48 | 0,19874 | 0,20836 | −0,00961 | [−0,01729, −0,00150] |
| Un Normal și trei politici lacome bazate pe date publice, patru rotații ale locurilor | 192 | 0,19692 | 0,20598 | −0,00905 | [−0,01459, −0,00193] |

- Toate cele 80 de estimări dinaintea primei licitații au coincis cu controlul neutru.

Intervalele pentru mâna 7 și pentru licitatorul Normal la masa mixtă includ zero. Mediana a fost de 64 de eșantioane pentru Hard și 32 pentru procedura neutră. Comparația include efectul opririi anticipate în această probă.

[Dovada calibrării la patru cărți](evidence/qualification.json)

<a id="five-card-calibration"></a>

### Mâini de cinci cărți

| Poziții cu licitații anterioare | Perechi de estimări | Brier Hard | Brier neutru | Diferență | Interval descriptiv de 95% |
|---|---:|---:|---:|---:|---|
| Patru politici Normal din producție | 48 | 0,20641 | 0,21248 | −0,00607 | [−0,01431, +0,00109] |
| Un Normal și trei politici lacome bazate pe date publice, patru rotații ale locurilor | 192 | 0,22037 | 0,22520 | −0,00483 | [−0,00997, +0,00023] |

- Ambele intervale includ zero. Toate cele 80 de perechi dinaintea primei licitații au coincis.
- Mediana la ambele tipuri de masă a fost de 64 de eșantioane pentru Hard și 48 pentru controlul neutru, cu oprirea anticipată din producție.

[Dovada calibrării la cinci cărți](evidence/five-card-qualification.json)

### Dovezi rămase

[Registrul AI](../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare) urmărește jocurile înregistrate independent, mâinile de șase până la opt cărți, politicile rămase și forța strategică pe distribuții rezervate.
