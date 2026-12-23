# RAG-21 · Recuperarea asistată după oprirea livrării cu jurnalul blocat

## Pe scurt

Proba Windows a rulat comanda de publicare din ambele ediții Whist în procese separate, cu un transport simulat și persistent. A folosit dosarele originale sigilate pentru 0.34.0, pregătit și blocat.

## Dovezi

| Verificare | Rezultat observat |
| --- | --- |
| Dosar blocat | Calificarea l-a respins înaintea oricărei cereri către transport. |
| Livrare întreruptă | Procesul copil a fost oprit după ce transportul simulat a acceptat promovarea, înainte de confirmare. Fișierul de blocare a păstrat exact aceiași octeți. |
| Acces exclusiv | Un alt proces a fost refuzat înainte de accesul la transport. Operatorul a verificat că blocarea aparținea procesului terminat și a eliminat fișierul rămas în fixture. |
| Reluare și reverificare | Două procese noi au recuperat același ID de publicare și octeții originali ai APK-ului și ai fișierului cu suma de control, cu zero scrieri duplicate. |
| Dovezi originale | Cele 208 fișiere originale de dovadă și recipisele existente și-au păstrat sumele de control. |

Rămân deschise celelalte întreruperi de livrare, recuperarea pe alte gazde reprezentative și pragurile de adoptare.

- [Recipisa de calificare](evidence/qualification.json)
- [Calificare și recuperare](../../../docs/testing/execution/ATF_QualificationExecution.md)
