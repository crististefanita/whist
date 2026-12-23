# Dovada checkpointului în raportul compact detașat

## Pe scurt

Proba generează un raport Extent cu două capturi Android originale și texte de comparație sintetice. Măsoară referințele interne pentru textele repetate într-un fișier HTML detașat.

## Dovezi

Chromium a deschis fiecare captură din checkpointul asociat și a verificat cele două PNG-uri, nouă texte integrale și ambele verdicte. Fișierul HTML detașat a economisit 19.853 de octeți, iar raportul de referință a fost reconstruit octet cu octet. Fluxul din producție are o calificare separată. [Exportul GameReportSession](../component-compact-report/README.md)

- [Recipisa de calificare](evidence/qualification.json)
- [Contractul predării rapoartelor](../../../docs/testing/reporting/ATF_Handoff.md)
