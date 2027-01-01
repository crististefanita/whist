# Unități izolate de prezentare

## Pe scurt

Rulați `:card-table-core:unitTest` pentru a verifica deciziile portabile izolate, fără pornirea Android sau a unui browser.

## Limita verificării

- Unitarele acoperă normalizarea snapshoturilor, proprietatea datelor imuabile și pragurile exacte de lățime pentru antet și etichetele jucătorilor. JUnit păstrează verdictele.
- [Matricea mâinilor dense](java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java) acoperă 9–17 cărți, șapte lățimi logice și șapte densități. Verifică spațierea de la opt cărți, înălțimea cărților în portret, încadrarea în ecran, indicii lizibili și expunerea completă a cărților de la ambele capete. [Geometria mâinii](java/ro/cardtable/ui/hand/HandGeometryTest.java) verifică rotunjirea și spațiul pentru ridicare.
- [Geometria regiunilor mesei](java/ro/cardtable/ui/table/TableGeometryTest.java) verifică 2.376 de aranjamente distincte, încadrarea, suprapunerile și poziția locului jucătorului. Display păstrează probele care compun masa cu licitația și tranzițiile între faze. Acoperă și arcul de șase locuri lângă o grilă lată de licitare și respingerea unei zone insuficiente pentru masă. Banda sigură de licitare și rotunjirea arcului advers sunt acoperite în 42 de aranjamente la patru locuri. Încadrarea regiunilor mesei este verificată în 300 de aranjamente existente cu text implicit. Display verifică masa montată în diferitele faze.
- [Încadrarea textului pentru atu](java/ro/cardtable/ui/table/TrumpTileTextFitTest.java) verifică spațiul pentru două rânduri, încadrarea valorilor și validarea măsurătorilor. Display păstrează probele pentru cartea redată și adaptoarele de joc.
- [Măsurarea locurilor](java/ro/cardtable/ui/seat/PlayerSeatMetricsTest.java) verifică poziția indicatoarelor pe mai multe rânduri, recalcularea dimensiunilor, spațiul rezervat și alinierea. Display păstrează verificările etichetelor localizate și ale schimbărilor de fază.
- [Geometria cărților jucate](java/ro/cardtable/ui/table/PlayedCardMetricsTest.java) verifică proporțiile, ferestrele joase, dimensiunile respinse și pozițiile standard ale cărților jucate la trei până la șase locuri. Display păstrează probele care compun levata și locurile.
- Componentele compară profilurile măsurate de aranjare și verifică în Extent comportamentul adaptoarelor de joc.
- Acceptanța pe platformă observă interfața redată.

Urmărește [strategia comună de testare](../../../../docs/testing/README.md) pentru selecție și raportare.
