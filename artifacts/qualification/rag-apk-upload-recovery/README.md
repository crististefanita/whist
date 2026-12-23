# RAG-21 · Reluarea încărcării APK după pierderea răspunsului

## Pe scurt

Logica de publicare din ambele ediții Whist a rulat pe Windows, cu un transport simulat și persistent. Dosarul pregătit și cel blocat au provenit din dovezile originale sigilate pentru 0.34.0.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Dosar blocat | Calificarea a respins dosarul înaintea oricărei cereri către transport sau a oricărui efect de livrare. |
| Întreruperea dosarului pregătit | Transportul a acceptat APK-ul, apoi a pierdut răspunsul înaintea încărcării sumei de control și a promovării. |
| Reluare | Un proces Node nou a reutilizat identitatea APK-ului acceptat, a trimis o singură dată fișierul cu suma de control și a încheiat promovarea simulată. Nu au apărut efecte duplicate. |
| Dovezi originale | Cele 208 fișiere originale de dovadă au păstrat aceleași sume de control înainte și după probă în fiecare ediție. |

- [Recipisa de calificare](evidence/qualification.json)
- [Calificare și recuperare](../../../docs/testing/execution/ATF_QualificationExecution.md)
