# Reluarea RAG la publicarea identității rulării pe Windows

## Pe scurt

Coordonatorul LangGraph a rulat pe Windows dosarele Whist 0.34.0 arhivate, unul pregătit și unul blocat. Proba a oprit procesul responsabil imediat înainte și imediat după publicarea atomică a fișierului `run.json`. Sursele coordonatorului și ale verificatorului Java coincid în ambele ediții Whist.

## Dovezi

| Punct de oprire | Rezultat observat în ambele dosare |
| --- | --- |
| Înainte de publicare | Identitatea exista în zona de pregătire, iar fișierul final lipsea. Comanda de reluare a refuzat încercarea înainte de pornirea oricărei etape. |
| După publicare | Fișierul publicat avea aceiași octeți ca identitatea pregătită. Coordonatorul a refuzat reluarea concurentă și reinițializarea. |
| Prima reluare | Identitatea publicată a rămas aceeași. Admiterea, evaluarea și verificarea au rulat câte o dată și au păstrat verdictul original. |
| Redeschiderea rulării complete | Coordonatorul a reutilizat cele trei recipise și verdictul, cu zero etape pornite. |

Java a verificat câte 208 fișiere inventariate în fiecare dosar. Rapoartele Extent și rezultatele JUnit originale și-au păstrat identitatea. Ambele verdicte coincid cu rulările de control LangGraph și deterministe și nu au produs efecte asupra livrării.

- [Recipisa de calificare](evidence/qualification.json)
- [Pilotul de reluare LangGraph](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
