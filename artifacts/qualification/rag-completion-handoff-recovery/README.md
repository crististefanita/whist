# Reluarea predării RAG pe Windows

## Pe scurt

Coordonatorul LangGraph a procesat pe Windows dosarele Whist 0.34.0 arhivate, unul pregătit și unul blocat. Proba a oprit procesul responsabil imediat după publicarea atomică a recipisei locale de finalizare, înainte să confirme operația.

## Dovezi

| Verificare | Rezultat în ambele dosare |
| --- | --- |
| Verdict sigilat | Java a admis câte 208 fișiere inventariate în fiecare dosar. Verdictul și recipisele 01–03 erau deja sigilate. |
| Întrerupere | Recipisa finală exista pe disc, cu aceiași octeți ca fișierul pregătit. Arborele de procese s-a închis înainte de reluare. |
| Reluare | Recipisa și-a păstrat SHA-256 și identitatea fișierului. Coordonatorul a reutilizat cele trei recipise de etapă și a lansat zero comenzi de etapă și zero publicări suplimentare. |

Proba califică predarea locală pentru ambele verdicte consultative. Intrările arhivate și rapoartele originale își păstrează identitatea.

- [Recipisa de calificare](evidence/qualification.json)
- [Pilotul de reluare LangGraph](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)

<a id="rag-paired-prefix-and-completion"></a>

## Reluarea în pereche și finalizarea locală

Coordonatoarele determinist și LangGraph au reluat aceleași dosare Whist 0.34.0 sigilate, READY și BLOCKED, după ambele etape acceptate. Fiecare rulare a verificat și întreruperea înainte de publicarea atomică a confirmării locale.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    ADMIT["Recipisa 01"] -->|reia| CHAIN["Lanț sigilat"]
    CHAIN -->|se oprește| ABSENT["Recipisă absentă"]
    CHAIN -->|publică| DONE["O confirmare"]
    ABSENT -->|reia| DONE
```

<details>
<summary><strong>Legendă — etapele acceptate și publicarea</strong></summary>

- Redeschiderea la punctul de oprire a verificat recipisa 01 și a lansat zero etape. Reluarea după fiecare etapă acceptată a executat doar următoarea etapă lipsă.
- Verificarea Java finală a trecut 19 controale per caz. Cele patru rezultate au coincis cu verdictele arhivate și au păstrat identitățile Extent și JUnit originale.
- La întreruperea reală, confirmarea finală lipsea. Reluarea a publicat o singură dată octeții pregătiți. Repetarea reluării a păstrat octeții și a lansat zero etape.

</details>

| Punct verificat | Observație în toate cele patru cazuri |
| --- | --- |
| Admitere | Java a admis 208 fișiere inventariate. Un proces separat a redeschis recipisa acceptată, octet cu octet. |
| Evaluare și verificare | Au rulat o singură evaluare și o singură verificare Java finală. Recipisele acceptate și octeții verdictului au fost păstrați. |
| Finalizare locală | Oprirea a precedat publicarea atomică. Reluarea normală a creat o singură confirmare cu octeții pregătiți și a lansat zero comenzi de etapă. |

[Dovada reluării în pereche și a finalizării](evidence/paired-prefix-and-completion.json)
