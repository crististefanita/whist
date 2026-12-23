# Reluarea RAG la recipisa de admitere pe Windows

## Pe scurt

Pilotul LangGraph pe Windows a reluat dosarul păstrat din versiunea 0.34.0 cu două variante controlate. O variantă a dat verdictul „pregătit pentru revizuire”, iar cealaltă verdictul „blocat”.

## Dovezi

| Punct de întrerupere | Rezultat în ambele cazuri |
| --- | --- |
| Înainte de publicarea atomică a recipisei 01 | Verificatorul Java terminase admiterea, iar recipisa era pregătită pentru publicare. Calea finală lipsea la întrerupere. Reluarea a repetat admiterea o singură dată și a publicat recipisa 01. |
| După publicarea atomică a recipisei 01 | Calea finală conținea octeții pregătiți pentru publicare. Reluarea a reutilizat acei octeți și a lansat doar evaluarea și verificarea verdictului. |
| Reluarea dosarului complet | Cele trei recipise au fost reutilizate fără lansarea vreunei etape. Verdictul consultativ a coincis cu cel de control pentru fiecare intrare. |

- Verificatorul Java a validat toate cele 208 fișiere inventariate în ambele cazuri.
- Raportul Extent canonic, raportul Extent nativ și dovezile JUnit native și-au păstrat identitățile originale.

- [Recipisa de calificare](evidence/qualification.json)
- [Pilotul de reluare LangGraph](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
