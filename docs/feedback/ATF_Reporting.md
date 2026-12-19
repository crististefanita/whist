# Calificarea publicării și a predării rezultatelor

## Pe scurt

Califică vârfurile izolate ale bibliotecii, recuperarea publicării, conținutul repetat și costul rotației rapoartelor. [Contractele de raportare și publicare](../testing/reporting/README.md)

## RPT-BOUNDED-REPORT-HEAP — finalizare sigură pentru suite mari

**RPT-03 · P1 · 90/100.** [Profilurile declarate ale consumatorului](../testing/reporting/ATF_Presentation.md#consumer-resource-envelope) delimitează populația deja calificată. Biblioteca mai are nevoie de măsurători izolate și de o probă delimitată de recuperare.

| Responsabil | Criteriu de închidere |
|---|---|
| Biblioteca Reporting | Măsoară separat vârfurile de memorie la randare și navigare și demonstrează reducerea copierilor integrale repetate. |
| Consumator | Califică epuizarea memoriei sau întreruperea în rendererul real dincolo de profilurile declarate. Păstrează JUnit și HTML-ul canonic și califică o încercare nouă înainte de promovare. |

[Contractul publicării verificate](../testing/reporting/ATF_Audit.md#publicarea-verificată-a-componentelor)

## RPT-EXTENT-REPEATED-PAYLOAD — compactare fără pierderea auditului

**P2 · compactarea HTML-ului de componentă fără reducerea dovezilor.** Payload-urile identice pot crește dimensiunea și timpul de navigare al raportului. Profilarea exactă aparține dosarului extern al execuției; criteriul urmărește mecanismul de compactare și păstrarea auditabilității. Capabilitățile reutilizabile urmează [rutarea comună](README.md#responsabilitatea-schimbării).

- [ ] Profilul compact trebuie să păstreze fiecare owner, comparație, verdict și corp integral accesibil offline în același HTML. Nu eliminați valori și nu mutați conținutul în ZIP, JSON ori fișiere externe.
- [ ] Evaluați referințe interne content-addressed pentru corpuri byte-identice repetate. Fiecare invocare trebuie să afișeze conținutul integral corect; conținutul poate fi stocat o singură dată în HTML autonom.
- [ ] Păstrați capturile PNG inline Base64 și navigarea către checkpoint-ul original; optimizarea textului nu trebuie să altereze identitatea capturii sau asocierea ownerului.
- [ ] Expuneți un sumar de dimensiune pe categorie și o opțiune de prezentare configurabilă. Preview-ul se poate scurta, dar corpul integral și criteriul PASS/FAIL rămân verificabile.
- [ ] Calificați HTML-ul singur într-un director gol, cu payload-uri repetate, lungi, diferite și Base64. Confruntați byte-for-byte fiecare valoare vizibilă și verificați hash-ul raportului final.

Măsurarea justifică investigarea reducerii redundanței; nu dovedește că toate corpuri similare au același sens. Referințele se pot unifica numai pentru payload-uri identice, iar verdictul nu poate depinde de modul compact.

## Costul rotației rapoartelor

Măsoară separat verificările RAG pe catalogul real și predarea rapoartelor în timpul rotației, cu [cache-ul Maven comun](../../scripts/README.md#precondiții-după-intrare).

## Contractele responsabile

- [Predarea rezultatelor](../testing/reporting/ATF_Handoff.md) deține proveniența republicării, idempotența înregistrării și pointerele distincte pentru încercare și acceptanță.
- [Auditul publicării](../testing/reporting/ATF_Audit.md#calificarea-unui-producător) deține calificarea fiecărui producător, comparațiile originale, ultima valoare, capturile și controalele negative.
- [Contractul Android](../testing/reporting/ATF_Android.md) deține asocierea acțiune–observație–comparație și distincția dintre rezultatul funcțional și publicare.

[Retenție](../learning/ATF_Retention.md)
