# Unități izolate de prezentare

## Pe scurt

Rulați `:card-table-core:unitTest` pentru a verifica deciziile portabile izolate, fără pornirea Android sau a unui browser.

## Limita verificării

- Unitarele acoperă normalizarea snapshoturilor, proprietatea datelor imuabile și pragurile exacte de lățime pentru antet și etichetele jucătorilor. JUnit păstrează verdictele.
- [Matricea mâinilor dense](java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java) acoperă 9–17 cărți, șapte lățimi logice și șapte densități. Verifică spațierea de la opt cărți, indicii lizibili și expunerea completă a cărților de la ambele capete. [Geometria mâinii](java/ro/cardtable/ui/hand/HandGeometryTest.java) verifică rotunjirea și spațiul pentru ridicare.
- Componentele compară profilurile măsurate de aranjare și verifică în Extent comportamentul adaptoarelor de joc.
- Acceptanța pe platformă observă interfața redată.

Urmărește [strategia comună de testare](../../../../docs/testing/README.md) pentru selecție și raportare.
