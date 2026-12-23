# Dovezile recuperării consumatorului de rapoarte

## Pe scurt

Dosarul consemnează publicarea verificată după eșecul procesului consumator pe o intrare selectată peste limita declarată de comparații.

## Recuperarea consumatorului

Proba RPT-03 conține 3.072 de comparații, peste limita declarată de 2.048. Rendererul Extent la versiunea fixată a epuizat heapul de 128 MiB al JVM-ului izolat în etapa `RENDER_AND_FINALIZE`. HTML-ul canonic și XML-ul JUnit original de la Surefire și-au păstrat octeții.

Un JVM nou cu un heap de 384 MiB a folosit același jurnal de capturi, a verificat toate comparațiile, corpurile integrale și PNG-ul original încorporat, apoi a promovat HTML-ul complet. Recipisa identifică ambele procese, eșecul intenționat al testului sursă și raportul final prin SHA-256.

- [Recipisa de recuperare a consumatorului](evidence/consumer-recovery.json)
