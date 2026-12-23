# Dovezile privind durata rotației rapoartelor

## Pe scurt

Proba măsoară verificarea catalogului din depozit și predarea rapoartelor la rotația Whist de la 0.33.8 la 0.34.0. Folosește versiunile publicate ale catalogului și dovezile originale păstrate.

## Dovezi

Verificarea catalogului din depozit a durat 48 ms înainte de rotație și 44 ms pe catalogul curent. Exportul și importul raportului Android selectat au durat 1.280 ms și 1.255 ms. Sunt măsurători individuale pe o singură gazdă Windows.

Java a verificat câte 208 fișiere în fiecare dosar. HTML-ul raportului și XML-ul JUnit și-au păstrat hashurile originale. Recipisa identifică intrările, duratele și hashurile rezultatelor.

- [Recipisa de măsurare a rotației](evidence/qualification.json)
- [Contractul dovezilor de livrare](../../../docs/testing/execution/ATF_ReleaseEvidence.md)
