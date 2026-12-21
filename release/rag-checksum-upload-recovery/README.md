# RAG-21 · Reia încărcarea sumei de control acceptate

## Pe scurt

- Transportul simulat a acceptat fișierul cu suma de control, iar răspunsul s-a pierdut înainte de promovarea ciornei.
- Procesul de publicare reconciliază jurnalul și fișierele acceptate de transport înainte de promovare. [Decizii la întreruperea livrării](../../docs/testing/execution/ATF_QualificationExecution.md#delivery-interruption-evidence)
- Ambele ediții au folosit dosarele originale sigilate pentru 0.34.0, pregătit și blocat.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Dosar blocat | A fost refuzat înaintea oricărei cereri către transport. |
| Jurnal întrerupt | A păstrat încărcarea sumei de control în așteptare, ID-ul ciornei și ambele fișiere acceptate. |
| Prima reluare | A verificat octeții originali ai ambelor fișiere și a promovat o singură dată. ID-urile publicării și ale fișierelor au rămas aceleași. |
| Redeschiderea după finalizare | A făcut opt citiri și zero scrieri. |
| Probe originale | Cele 208 fișiere de dovadă și recipisele anterioare și-au păstrat hash-urile. |

Rămân deschise calificarea în procese separate după pierderea confirmării creării ciornei și adoptarea pe gazde reprezentative.

- [Recipisa de calificare](evidence/qualification.json)
