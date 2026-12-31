# Card Table Core

## Pe scurt

Contracte portabile de prezentare pentru jocuri de cărți. Acest modul Java deține geometria, conținutul, rolurile textului, feedbackul mâinii și temporizarea colectării. Codul de producție nu depinde de Android, DOM, stocare, motorul jocului sau raportare.

## Limitele responsabilităților

```mermaid
flowchart LR
    Game[Proiecția jocului] -->|furnizează conținut| Core[card-table-core]
    Core -->|oferă contracte| Android[card-table-android]
    Core -->|oferă contracte| Web[card-table-web]
    Android -->|randează| APK[APK]
    Web -->|randează| Browser[Browser]
```

<details>
<summary><strong>Legendă — contracte și randare</strong></summary>

- Jocul deține acțiunile legale, punctajul și proiecțiile publice.
- Core deține modelele și calculele independente de platformă.
- Adaptoarele aplică unitățile, măsurătorile, intrarea și ciclul de viață rendererului propriu; planurile egale nu demonstrează egalitatea pixelilor desenați.
- [Geometria comună a mâinii](src/main/java/ro/cardtable/ui/hand/HandLayoutMetrics.java) păstrează spațierea de la opt cărți pentru orice mână mai mare, la aceeași lățime disponibilă. Când cărțile depășesc zona lor, adaptorul derulează mâna pe orizontală și păstrează masa fixă.

</details>

## Construire și compatibilitate

Proiectul Gradle este `:card-table-core`; `-Pcardui.only=core` selectează construirea și suportul de audit fără aplicarea unui plugin Android. Pachetele Java rămân stabile, astfel încât consumatorii nativi și browser să păstreze tipurile publice. Adaptorul Android păstrează directorul fizic existent și publică o dependență către core.

Folosiți directorul extern de construire și cache-urile configurate în proiect. [Execuție și căi](../../scripts/README.md)

## Verificare

| Set de surse | Responsabilitate | Rezultat |
|---|---|---|
| `src/main/java` | Modele, geometrie, tipografie și efecte deterministe. | JAR de execuție. |
| `src/test/java` | Contracte publice de componentă, precondiții, comparații și controale negative. | Extent canonic reconciliat cu JUnit; fără poze de continuitate. |
| `src/testFixtures/java` | Măsurători imuabile și oracol neutru de continuitate; fără importuri din joc sau raportare. | JAR de fixture-uri pentru componentele adaptoarelor. |
| `src/unitTest/java` | Praguri de viewport, potrivirea textului din atu, proprietatea snapshoturilor și [spațierea de la opt cărți în mâinile mai lungi](src/unitTest/java/ro/cardtable/ui/hand/HandLayoutMetricsTest.java). | Diagnostice JUnit; fără Extent. |

Rulați `:card-table-core:test` pentru componente și `:card-table-core:unitTest` pentru unitare. `:card-table-core:check` le selectează pe ambele.

- Axele politicilor izolate și potrivirea glifelor rămân în unitare; matricile geometriei combinate, rolurilor textului, locurilor și furnizorilor jocului aparțin componentelor.
- Adaptoarele refolosesc aceste contracte publice, fără să dubleze calculele pure.
- E2E de platformă păstrează doar parcursuri scurte de navigare și interacțiune.

[Matrice modul × nivel](../../docs/testing/ATF_TestingStrategy.md#matrice-detaliată-modul--nivel-de-testare) · [Contractul comun al mesei](../../docs/testing/components/ATF_TableContinuity.md) · [Dovezi Web curente](../../artifacts/WEB/README.md)
