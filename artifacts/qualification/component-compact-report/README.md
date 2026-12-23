# Raport Extent compact pentru rezultatele componentelor

## Pe scurt

Publicatoarele de componente care folosesc `GameReportSession` cu Extent pot genera un HTML offline prin `-Datf.game.report.presentation=compact`. Fișierul se află lângă raportul canonic, la `compact/<SHA-256 canonic>/<numele raportului>`.

## Dovezi

- Exportul din fluxul de producție a redus proba cu 20.928 de octeți. A partajat 2 texte identice octet cu octet prin 8 referințe și a păstrat separat textul aproape identic.
- Chromium a deschis offline ambele PNG-uri originale și a verificat textele integrale, ambele verdicte de comparație și asocierea cu fiecare observație. Reconstrucția a recuperat HTML-ul canonic octet cu octet.
- Maven a trecut 16 teste ale contractului de publicare în fiecare mod. Recipisa consemnează controalele de refuz și reutilizarea aceluiași director de ieșire.

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul predării rapoartelor](../../../docs/testing/reporting/ATF_Handoff.md)
