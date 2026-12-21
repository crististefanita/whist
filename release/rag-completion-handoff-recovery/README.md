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
- [Pilotul de reluare LangGraph](../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
