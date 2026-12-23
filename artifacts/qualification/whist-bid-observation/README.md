# Verificarea independentă a ultimei oferte în Whist românesc

## Pe scurt

Regula românească interzice ultima ofertă dacă totalul licitațiilor ar deveni egal cu numărul de cărți al mâinii. Calificarea compară sesiunea reală cu o așteptare independentă și cu un control care acceptă orice ofertă din interval.

## Dovezi

| Ofertă la o mână de patru cărți | Sesiunea reală și sesiunea restaurată |
| --- | --- |
| Ultima ofertă de 2 după 0, 1, 1 | Respinsă cu starea completă a sesiunii intactă. Mock-ul a acceptat oferta. |
| Ultima ofertă de 1 sau 3 după 0, 1, 1 | Acceptată, cu trecere la joc la totalul 3 sau 5. |
| A treia ofertă de 2 cu totalul 4 | Acceptată, cu licitația în curs. |

Sesiunea reală a acceptat și oferta legală de 1 după refuz. Ipoteza că un jucător nou înțelege de ce oferta este indisponibilă rămâne de verificat prin observație umană.

Rularea Gradle normală, offline, a trecut toate cele 23 de teste selectate pentru reguli, sesiune și checkpointuri.

- [Recipisa de calificare](evidence/qualification.json)
- [Lecții care se transferă](../../../docs/learning/ATF_GameTransfer.md#lecții-care-se-transferă)
