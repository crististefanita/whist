# Reluarea RAG după publicarea recipisei de evaluare pe Windows

## Pe scurt

Pe Windows, pilotul LangGraph a rulat dosarul păstrat din versiunea 0.34.0 în variantele pregătită și blocată. Proba a oprit procesul coordonator imediat după publicarea atomică a fișierului `02-evaluate.json`.

## Dovezi

| Pas | Rezultat în ambele probe |
| --- | --- |
| Oprire controlată după publicare | Recipisa pregătită și cea publicată aveau aceiași octeți. Admiterea și verdictul evaluatorului erau prezente, iar recipisa și jurnalul verificării lipseau. |
| Prima reluare | Pilotul a reutilizat recipisele 01 și 02 și aceiași octeți ai verdictului. Singura etapă executată a fost verificarea Java. |
| Redeschiderea jurnalului complet | Cele trei recipise au fost reutilizate. Pilotul a lansat zero etape. |

Verdictele pregătit și blocat au coincis cu probele de control păstrate. Admiterea refăcută a verificat toate cele 208 fișiere inventariate, iar rapoartele Extent și dovezile JUnit originale și-au păstrat identitățile înregistrate.

- [Recipisa de calificare](evidence/qualification.json)
- [Pilotul de reluare LangGraph](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
