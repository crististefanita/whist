# Platforme și integrarea bibliotecilor

<a id="consumul-bibliotecilor-comune"></a>

## Pe scurt

Whist livrează un APK Android și o aplicație de browser. Verificarea aplicației iOS native are un flux propriu în simulator. Reactorul Maven verifică acele contracte ale bibliotecilor comune pe care Whist le folosește.

## Ghiduri complementare

| La ce lucrezi? | Ghidul responsabil | Perimetru |
|---|---|---|
| APK Android | [Livrarea Android](ATF_AndroidDelivery.md) · [Verificarea accesului anonim](ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) | Build, publicare, instalare, salvări și diagnosticul HTTP 404. |
| Aplicație Web | [Prezentarea browserului](ATF_BrowserPresentation.md) · [Modulul de browser](../../atf-ui-browser/README.md) | Geometrie adaptivă, tipografie, ciclu de viață, transport, instalare și identitatea pachetului. |
| iOS nativ | [Perimetrul iOS local](ATF_iOSDelivery.md) · [Ghidul nativ](../../ios/README.md) | Pregătire, instalare și teste în simulator. Semnarea și distribuția rămân suspendate. |
| Biblioteci comune | [Contractele bibliotecilor](../../lib/README.md) · [Integrarea API-urilor](ATF_Integration.md) | Responsabilitățile producătorului și ale consumatorului, adaptoare, identitate binară și sincronizare. |
| Istoricul livrărilor | [Retenția release-urilor](ATF_ReleaseRetention.md) | Candidatul local, publicarea și retragerea versiunilor mai vechi. |

## Responsabilități

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PRODUCER["Producător"] -->|împachetează| PAIR["JAR și POM"]
    PAIR -->|identifică| LIB["Bibliotecă locală"]
    LIB -->|expune| API["Contract public"]
    ADAPTER["Consumatorul Whist"] -->|consumă| API
    CHECK["Acceptanță locală"] -->|verifică| LIB
```

<details>
<summary><strong>Legendă: implementare și acceptanță separate</strong></summary>

- Producătorul califică implementarea și testele native.
- Whist verifică octeții livrați și contractele pe care le consumă. Interacțiunea pe dispozitiv are verificări de acceptare proprii.

</details>

| Bibliotecă | Responsabilitate | Limită de dependență |
|---|---|---|
| Core | Contracte și mecanisme neutre comune | Nu deține regulile sau interfața Whist. |
| Reporting | Publicarea și randarea datelor evaluate | Consumă comparațiile și capturile originale; nu decide regulile jocului. |
| Console | Formatarea evenimentelor și proiecția ciclului JUnit | Legătura JUnit păstrează dependența opțională de Kit; consumatorul o declară când o folosește. |
| Mock | Înlocuirea deterministă a transportului HTTP și potrivirea exactă | Datele și catalogul de scenarii aparțin consumatorului; nu simulează motorul jocului. |
| Test Kit | Configurarea rulărilor și extensiile JUnit | Suitele și selecțiile Whist sunt definite în proiect. |
| Governance Kit | Verificări reutilizabile de documentație și surse | Whist deține perimetrul, politica și acceptanța JUnit. [Ghidul Governance Kit](../../lib/README.Governance.md) |

Console și Mock nu depind de Reporting, Validation sau modulele aplicației. POM-ul publicat fixează dependențele bibliotecii, independent de versiunea reactorului local.

## Identitate și integritate

- [POM-ul rădăcină](../../pom.xml) selectează coordonatele și versiunile efective.
- `lib` conține câte o pereche fizică JAR/POM pentru fiecare bibliotecă declarată, alături de indexul ghidurilor și manifestul de proveniență.
- [`library-provenance.json`](../../lib/library-provenance.json) păstrează hash-urile bibliotecilor, intrările producătorului, catalogul testelor native și referința acceptanței curente, lângă binarele distribuite.
- POM-ul încorporat în JAR coincide octet cu octet cu POM-ul publicat alăturat.
- Sursele paralele, versiunile suplimentare, perechile incomplete și depozitele imbricate sunt refuzate.
- Istoricul livrărilor și verificările concrete se păstrează în exterior, cu integritatea originală.

## Acceptanță și guvernanță

| Verificare | Contract local |
|---|---|
| [PlatformLibraryContractTest](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java) | Identitatea fizică, POM-uri independente, izolare și utilizarea fără încărcarea infrastructurii interzise. |
| [PlatformLibraryIntegrityTest](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java) | Refuzul artefactelor ori metadatelor alterate, inclusiv când un hash exterior a fost actualizat. |
| [CoreReportingConsumerContractTest](../../atf-tests/src/test/java/atf/tests/publishing/CoreReportingConsumerContractTest.java) | Configurația și binarele comune efectiv încărcate. |
| [LibraryReadmeExamplesIntegrationTest](../../atf-tests/src/test/java/atf/libraries/LibraryReadmeExamplesIntegrationTest.java) | Fragmentele Java din ghidurile livrate, compilate și executate pe JAR-urile fizice; comparații nominale și refuzuri explicite. |
| [Suita de calitate](../../atf-tests/src/test/java/atf/tests/governance/AtfQualityGovernanceSuite.java) | Perimetru sursă, documentație, pachete și acceptanța bibliotecilor. |

Probele negative construiesc artefacte sintetice identificabile. Acceptanța fizică folosește JAR-urile reale și nu le înlocuiește cu clasele de producție compilate local.

## Construire și actualizare

| Activitate | Contract |
|---|---|
| Construire izolată | [Lansatorul guvernanței](../../scripts/run-atf-governance.ps1) pregătește o copie a surselor și un depozit Maven privat. `validate` instalează acolo perechile din `lib` înainte de rezolvarea dependențelor. [Configurarea cache-ului](../../scripts/README.md#precondiții-după-intrare) |
| Mediu de dezvoltare | POM-ul rădăcină și setările Maven definesc aceleași dependențe; Kit se declară explicit pentru adaptorul JUnit care îl necesită. |
| Actualizare | Candidat identificat, verificarea API-ului și acceptanță locală independentă; scenariile Android cer separat dispozitiv și stare inițială declarate. |

[Integrarea API-urilor](ATF_Integration.md) · [Arhitectura testării](../testing/execution/ATF_Architecture.md) · [Rutarea responsabilităților](../feedback/README.md)