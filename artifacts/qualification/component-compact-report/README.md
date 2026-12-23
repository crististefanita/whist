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
