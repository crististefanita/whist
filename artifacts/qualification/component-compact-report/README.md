# Raport Extent compact pentru rezultatele componentelor

## Pe scurt

Publicatoarele de componente care folosesc `GameReportSession` cu Extent pot genera un HTML offline prin `-Datf.game.report.presentation=compact`. Fișierul se află lângă raportul canonic, la `compact/<SHA-256 canonic>/<numele raportului>`.

## Dovezi

- Exportul din fluxul de producție a redus proba cu 20.928 de octeți. A partajat 2 texte identice octet cu octet prin 8 referințe și a păstrat separat textul aproape identic.
- Chromium a deschis offline ambele PNG-uri originale și a verificat textele integrale, ambele verdicte de comparație și asocierea cu fiecare observație. Reconstrucția a recuperat HTML-ul canonic octet cu octet.
- Maven a trecut 16 teste ale contractului de publicare în fiecare mod. Recipisa consemnează controalele de refuz și reutilizarea aceluiași director de ieșire.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul predării rapoartelor](../../../docs/testing/reporting/ATF_Handoff.md)

## Predarea compactă în RAG

Proba pe dosarul Whist 0.34.0 păstrat a reconstruit 40 de rapoarte HTML. Pachetul a stocat 12.486 de corpuri text Extent unice pentru 20.962 de referințe și a economisit 25.085.748 de octeți în întregul dosar.

Lansatorul RAG a admis prin verificatorul Java 221 de fișiere restaurate, pe baza manifestului original. Proba păstrează dovezile rulării originale și asocierea cu proprietarul lor.

[Recipisa predării compacte](evidence/rag-handoff.json) · [Contractul lansatorului RAG](../../../release-tools/scripts/README.md#compact-candidate-handoff)

## Publicarea compactă în RAG

| Dosar păstrat | Fișiere auditate offline | Invocări restaurate octet cu octet | Economie în checkout pentru rapoarte |
|---|---:|---:|---:|
| 0.34.0 | 221 | 1.239 | 25.067.979 B |
| 0.33.8 | 167 | 1.235 | 25.109.313 B |

- Poarta Java din RAG a admis toate cele 221 de fișiere restaurate din 0.34.0, verificate față de manifestul original. Auditul Git offline a refăcut raportul canonic AutoGame.
- Proiecția separată a invocărilor ar reduce ambele perechi de arhive împreună cu 55.985.795 B. Proba a păstrat SHA-256 original pentru fiecare fișier.
- Proba combinată pe 0.34.0 a verificat offline 1.410 fișiere, a păstrat același raport AutoGame și a folosit cu 52.845.859 de octeți mai puțin.
- Proiecția rapoartelor păstrate a adăugat 84.770.371 B de obiecte Git în proba izolată. Dosarele istorice publicate își păstrează forma originală.

[Recipisa calificării publicării](evidence/published-rag.json) · [Contractul de stocare și audit](../../../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence)
