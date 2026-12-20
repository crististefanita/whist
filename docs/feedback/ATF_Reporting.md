# Calificarea publicării și a predării rezultatelor

## Pe scurt

Extinde calificarea memoriei la profiluri reprezentative de producție și califică compactarea fără pierderea auditului. [Contractele de raportare și publicare](../testing/reporting/README.md)

## RPT-BOUNDED-REPORT-HEAP — finalizare sigură pentru suite mari

**RPT-03 · P1 · 90/100.** Extinde [măsurătorile izolate în Extent](../../release/report-isolated-peaks/README.md) la profiluri de producție reprezentative din [limitele de intrare ale consumatorului](../testing/reporting/ATF_Presentation.md#consumer-resource-envelope).

| Responsabil | Criteriu de închidere |
|---|---|
| Biblioteca Reporting | Califică reducerea scrierilor integrale în fluxurile acceptate ale bibliotecii. Verifică efectul asupra vârfurilor la randare și navigare pentru profiluri reprezentative de producție. |

[Contractul publicării verificate](../testing/reporting/ATF_Audit.md#publicarea-verificată-a-componentelor)

## RPT-EXTENT-REPEATED-PAYLOAD — compactare fără pierderea auditului

**P2 · compactarea HTML-ului de componentă fără reducerea dovezilor.** Payload-urile identice pot crește dimensiunea și timpul de navigare al raportului. Profilarea exactă aparține dosarului extern al execuției; criteriul urmărește mecanismul de compactare și păstrarea auditabilității. Capabilitățile reutilizabile urmează [rutarea comună](README.md#responsabilitatea-schimbării).

- [ ] Profilul compact de producție trebuie să păstreze proprietarul, comparația, verdictul, corpul integral accesibil și captura încorporată a checkpointului în același HTML offline. Nu eliminați valori și nu mutați conținutul în ZIP, JSON ori fișiere externe.
- [ ] Expuneți un sumar de dimensiune pe categorie și o opțiune de prezentare configurabilă. Preview-ul se poate scurta, dar corpul integral și criteriul PASS/FAIL rămân verificabile.

Măsurarea justifică investigarea reducerii redundanței; nu dovedește că toate corpuri similare au același sens. Referințele se pot unifica numai pentru payload-uri identice, iar verdictul nu poate depinde de modul compact.
