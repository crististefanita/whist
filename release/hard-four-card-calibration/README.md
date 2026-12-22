# Probabilitatea Hard în Whist la patru cărți

## Pe scurt

Evaluarea refolosește simulări înregistrate de Whist românesc standard la patru locuri. Pentru mâinile 7 și 18, cu câte patru cărți, măsoară dacă licitația făcută la fiecare prefix public înregistrat coincide cu numărul final de levate.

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

| Poziții cu licitații anterioare | Perechi de estimări | Brier Hard | Brier neutru | Diferență | Interval descriptiv de 95% |
|---|---:|---:|---:|---:|---|
| Patru politici Normal din producție | 48 | 0,19874 | 0,20836 | −0,00961 | [−0,01729, −0,00150] |
| Un Normal și trei politici lacome bazate pe date publice, patru rotații ale locurilor | 192 | 0,19692 | 0,20598 | −0,00905 | [−0,01459, −0,00193] |

- Toate cele 80 de estimări dinaintea primei licitații au coincis cu controlul neutru.
- Oracolul a verificat 60.416 acțiuni legale înregistrate în 128 de partide. Măsurarea a folosit 40 de urme, opt seed-uri deja expuse și 16 distribuții distincte.
- JVM a reprodus deciziile Normal înregistrate și scorurile complete. Controalele au respins rezultate de levată, prefixe publice și valori ale suportului efectiv alterate.

Intervalele pentru mâna 7 și pentru licitatorul Normal la masa mixtă includ zero. Mediana a fost de 64 de eșantioane pentru Hard și 32 pentru procedura neutră. Comparația include efectul opririi anticipate în această probă.

Jocul înregistrat independent, celelalte mărimi de mână și politici și forța pe distribuții rezervate rămân de evaluat.

- [Dovada calibrării la patru cărți](evidence/qualification.json)
- [Calibrarea la trei cărți](../hard-three-card-calibration/README.md)
- [Criteriile AI rămase](../../docs/feedback/ATF_Ai.md#lacune-și-limite-de-calificare)
