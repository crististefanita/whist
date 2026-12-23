# Hard și Normal pe perechi de partide Whist

## Pe scurt

Motorul JVM de producție a jucat 128 de partide complete de Whist românesc la patru locuri, în 64 de perechi cu distribuții identice în fiecare pereche. Planul a fixat opt seed-uri trase independent, cele patru locuri focale, două politici adverse, serii de +10 și −10 și jocul la zero dezactivat.

## Dovezi

| Rezultat | Observație |
| --- | --- |
| Puncte finale | Hard a câștigat în medie 37,28 puncte pe partidă. Intervalul descriptiv de 95% pe seed-uri a fost între 31,05 și 44,23 puncte. |
| Politici adverse | Câștigul mediu a fost de 44,38 puncte contra Normal și de 30,19 contra politicii greedy fixe. |
| Primul loc fără egalitate | Hard a terminat singur pe primul loc în 53 din 64 de partide. Normal a terminat singur pe primul loc în 22. |
| Audit independent | Auditul a verificat distribuțiile, legalitatea și scorul în 3.072 de mâini și 60.416 acțiuni. A respins o licitație finală ilegală și o carte jucată de două ori. |

Buildul Gradle offline păstrat a avut aceleași intrări de producție în ambele ediții. Comparația măsoară forța de joc în profilul JVM fixat. Calibrarea probabilităților, transferul la alte profiluri și costul pe dispozitiv cer dovezi proprii.

- [Recipisa de calificare](evidence/qualification.json)
- [Interpretarea evaluării offline](../../../docs/learning/README.md#interpretare)
