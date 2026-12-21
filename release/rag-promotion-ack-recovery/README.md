# RAG-21 · Reluarea după pierderea confirmării promovării

## Pe scurt

Logica de publicare din ambele ediții Whist a rulat pe Windows, în procese Node separate, cu un transport simulat și persistent. Dosarul pregătit și cel blocat au provenit din dovezile originale sigilate pentru 0.34.0.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Dosar blocat | Calificarea l-a respins înaintea oricărei cereri către transport. |
| Dosar pregătit, întrerupt | Transportul a acceptat o singură promovare înainte să se piardă răspunsul. Jurnalul local încă aștepta confirmarea. |
| Două reluări în procese noi | Ambele au reconciliat același ID de publicare și octeții originali ai APK-ului și ai fișierului cu suma de control. Au trimis doar cereri GET, cu zero scrieri duplicate. |
| Dovezi originale | Cele 208 fișiere originale de dovadă și recipisele existente și-au păstrat sumele de control. |

Rămân deschise celelalte întreruperi de livrare, oprirea forțată cât timp jurnalul este blocat și pragurile de recuperare și adoptare pe gazde reprezentative.

- [Recipisa de calificare](evidence/qualification.json)
- [Calificare și recuperare](../../docs/testing/execution/ATF_QualificationExecution.md)
