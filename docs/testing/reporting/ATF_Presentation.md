# Politica prezentării rezultatelor de joc

## Pe scurt

O politică imutabilă controlează selecția AUTO, SUMMARY și FULL și limitele prezentării. Consumatorul pregătește datele; biblioteca binară furnizează API-urile, tabelele, secțiunile pliabile și vizualizatorul capturilor.

## Configurația capturată la început

| Configurație | Responsabilitate |
|---|---|
| `config/game-evidence.yml` | Selecția și limitele specifice consumatorului; cale explicită prin `atf.evidence.policy`. |
| [`config/atf.yaml`](../../../config/atf.yaml) | Previzualizarea comparațiilor și bugetul conținutului; cale explicită prin `atf.report.config`. |
| `EvidencePolicy` și `GameReportConfiguration` | Rezolvarea configurației o singură dată pentru publicare. |

Fiecare publicare folosește configurația capturată, inclusiv după o editare ulterioară a fișierului YAML. Adaptorul cere previzualizări de 240 de caractere și un buget pozitiv pentru corpuri. [GameReportConfiguration](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportConfiguration.java) · [Testul unitar al instantaneului de politică](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPresentationUnitTest.java)

Cheile necunoscute ori duplicate, documentele multiple, tipurile invalide, depășirile numerice și limitele nepozitive sunt refuzate la încărcare. Valorile implicite se consultă în [configurația efectivă](../../../config/game-evidence.yml).

```mermaid
flowchart LR
    CONFIG[Configurație capturată] -->|controlează| SELECT[Selecția invocărilor]
    INPUT[Înregistrări originale] -->|alimentează| SELECT
    SELECT -->|păstrează comparații complete| GROUP[Grupuri și fragmente]
    GROUP -->|transmite prin API| HTML[Prezentare autonomă]
```

<details>
<summary><strong>Legendă: selecție și completitudine</strong></summary>

- Selecția decide ce invocări sunt prezentate și declară omisiunile.
- Gruparea păstrează toate comparațiile obligatorii ale invocărilor selectate, cu identitatea și verdictul original.

</details>

## Modurile de prezentare

| Mod | Invocări păstrate | Context și prezentare |
|---|---|---|
| AUTO | Toată populația furnizată în limitele incluzive; altfel exemple complete deterministe, rezultate diferite de PASS și verificări obligatorii. | Context opțional în bugetul capturat și toate comparațiile selectate. |
| SUMMARY | Exemple complete reușite, rezultate diferite de PASS și verificări obligatorii. | Omite contextul opțional și amprentele; declară inventarul original, păstrat și omis. |
| FULL | Toate invocările și punctele de control furnizate. | Bugetele rămân active; diagnosticul preselectat și observația opțională cerută sesiunii au comportamente distincte, definite mai jos. |

Colecțiile marcate explicit pentru păstrare completă se păstrează conform politicii în fiecare mod. Modul de prezentare nu extinde populația furnizată de producător și nu execută jocul sau oracolul.

## Grupare și conținut integral

| Suprafață | Contract |
|---|---|
| Comparații | Grupuri native cu cel mult `rowsPerGroup` rânduri; continuările indică intervalul original. |
| Verdict de fragment | Derivat din rândurile păstrate; fragmentul terminal păstrează și rezultatul grupului furnizat explicit. |
| Valori lungi | Previzualizare nativă de 240 de caractere și acces la valorile complete, asociate grupului original. |
| Observații | Cel mult `fieldsPerGroup` rânduri; valorile lungi păstrează conținutul complet. |
| TEXT | Părți ordonate, cu preferință pentru sfârșitul de linie și păstrarea CR/LF, Unicode și entităților literale. |
| JSON | Documente complete la limite de obiect sau tablou; un element indivizibil peste buget este refuzat. |
| Capturi Android | PNG integral original, asociat punctului de control; selecția nu înlocuiește ori decupează imaginea. |
| Observație fără comparații | API-ul explicit pentru materiale atașate, fără aserțiuni de domeniu inventate. |
| Raport compact | Exportul opțional folosește referințe interne pentru textele de observație identice octet cu octet. [Exportul compact](ATF_Handoff.md#livrabil-compact-și-excepții) |

Fiecare fragment JSON este un document complet. Formele numerice originale se păstrează prin formatare și fragmentare; lipsa ori reordonarea unei părți invalidează completitudinea.

## Date opționale și refuzul publicării

Caracterul opțional este declarat de apelant. Numele fișierului sau eticheta nu transformă intrările comparate, cauzele și capturile în date dispensabile.

| Etapă | Comportament implementat |
|---|---|
| [EvidenceSelection](../../../atf-tests/src/main/java/atf/tests/learning/EvidenceSelection.java) | Deduplică amprentele diagnostice, păstrează înregistrări întregi în buget și declară omisiunile inclusiv în FULL; SUMMARY le omite. |
| [GameReportPresentation](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportPresentation.java) | Pentru observații opționale solicitate sesiunii: AUTO omite ce nu încape, SUMMARY omite contextul, iar FULL refuză depășirea bugetului. |
| [GameReportSession](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportSession.java) | Rezervă contextul deja selectat înaintea scenariilor și verifică limita cumulativă; rezervarea nu reface selecția. |
| [GameReportPhase](../../../atf-tests/src/main/java/atf/tests/reporting/GameReportPhase.java) | Păstrează INCOMPLETE la refuz, inclusiv când apelantul interceptează eroarea înaintea închiderii. |

Referințele diagnostice externe sunt inventariate și omise din HTML; informația obligatorie rămâne încorporată. Conținutul se măsoară în unități UTF-16, iar marcajele HTML adaugă volum: bugetul textului nu este o limită totală de fișier sau de memorie.

[EvidenceSelectionContractTest](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java) verifică selecția înaintea sesiunii. [GameReportPublicationContractTest](../../../atf-tests/src/test/java/atf/tests/reporting/GameReportPublicationContractTest.java) verifică publicarea și refuzul ei; cele două contracte nu se confundă.

## Selecție și compoziție cu resurse delimitate

Selecția citește o singură copie defensivă a fiecărei invocări și o validează înainte să derive un descriptor privat. Sortarea folosește ID-urile și familiile capturate, fără copierea repetată a înregistrării; intrările selectate păstrează obiectele originale și hash-urile octeților în ordinea furnizată.

| Etapă | Responsabilitate și limită |
|---|---|
| Proiecția populației | Validează fiecare înregistrare, respinge ID-urile duplicate, numără comparațiile și contextul integral și adună duratele capturate cu aritmetică verificată. |
| Selecția invocărilor întregi | Păstrează orice rezultat non-PASS, colecție completă configurată și control obligatoriu; alege exemplele reușite după primele ID-uri din fiecare familie, fără ca intrările obligatorii să consume locurile exemplelor. |
| Diagnostic opțional | Serializează amprentele numai pentru intrările selectate, deduplică înregistrările identice în ordinea primei apariții și aplică bugetele de elemente/caractere înregistrărilor întregi. Valorile obligatorii ale comparațiilor, cauzele eșecurilor și contextul rămân independente. |
| Compoziție | Verifică din nou hash-urile fișierelor capturate la încărcare; rendererul real și oracolul HTML păstrează proprietarii, valorile, rezultatele, duratele și inventarul complet al omisiunilor. |

[Profilul de resurse](../../../config/report-selection-profile.json) declară populațiile selectorului, amestecurile, heap-ul procesului copil și limita de timp. [Componentele auditabile](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionComponentTest.java) compară populații literale independente și inspectează o compoziție reală mică, inclusiv refuzul surselor și contextelor schimbate; nu cer capturi de ecran.

[Matricile unitare](../../../atf-tests/src/test/java/atf/tests/learning/selection/EvidenceSelectionUnitTest.java) acoperă combinațiile și limitele exacte fără Extent. Contorul copiilor măsoară copiile defensive ale înregistrărilor, nu octeții alocați; măsurătorile selectorului izolat nu stabilesc vârfurile de memorie ale rendererului, costul navigării în browser ori performanța în afara profilului declarat.

## Implementare și verificare

Compoziția datelor se află în sursele principale ale [modulului de integrare](../../../atf-tests/README.md). Întreținerea componentei generice de randare se direcționează prin [responsabilitățile comune](../../feedback/README.md).

[Verificarea publicării](ATF_Audit.md) confruntă identitatea, valorile, ordinea și accesul la conținut. [Contractele Android](ATF_Android.md) disting publicarea unui jurnal de o interacțiune nouă pe dispozitiv.

## Navigarea și costul rapoartelor mari

Consumatorul controlează populația și contextul, iar biblioteca deține pregătirea și randarea HTML-ului. Acest ghid stabilește contractul observabil al consumatorului, fără a promite un algoritm intern de optimizare a bibliotecii.

```mermaid
flowchart LR
    SELECT[Selecție declarată] -->|publică| HTML[Conținut pe scop]
    HTML -->|expune prin navigare| VISIBLE[Valori și capturi]
    VISIBLE -->|permite| AUDIT[Revizie interactivă]
```

<details>
<summary><strong>Legendă: inputul și randarea au proprietari diferiți</strong></summary>

- Selecția păstrează invocări întregi și omisiuni explicite.
- Schimbarea proprietarului afișat, deschiderea unui grup sau a unei capturi trebuie să păstreze accesul la conținutul complet; implementarea generică și optimizarea ei se califică la responsabilul bibliotecii.

</details>

### Mecanisme

- Limitați diagnosticul opțional prin politica capturată și păstrați comparațiile obligatorii ale invocărilor selectate.
- Măsurați separat generarea, deschiderea și operațiile de navigare pe un input identificat.
- Confruntați valorile, ordinea și proprietarul capturilor după interacțiune.
- Verificați revenirea din vizualizator fără pierderea contextului cititorului.

<a id="consumer-resource-envelope"></a>

### Măsurarea profilurilor declarate ale consumatorului

| Măsurătoare | Limită |
|---|---|
| Compoziție | Declararea comparațiilor, a corpurilor integrale și a imaginilor inline pe firul de publicare. |
| Închiderea sesiunii | Finalizarea pe firul de publicare, inclusiv randarea și generarea navigării în bibliotecă. |
| Verificarea artefactului | Confruntarea independentă a eșecurilor selectate, a valorilor complete și a dovezilor inline în HTML-ul produs. |

- Profilurile izolate variază independent numărul comparațiilor, mărimea corpurilor, densitatea eșecurilor și numărul capturilor, apoi le combină într-un singur caz.
- Recipisa măsoară octeții alocați de firul de publicare și consemnează duratele etapelor existente.
- Vârfurile cumulative de heap descriu JVM-ul izolat. Navigarea în browser și vârfurile de memorie ale etapelor interne ale bibliotecii cer măsurători proprii. [Matricea profilurilor](../../../config/report-heap-profile.json) · [Componenta de măsurare](../../../atf-tests/src/test/java/atf/tests/reporting/acceptance/heap/ReportHeapComponentTest.java)
- Două profiluri de componente Gradle compară scrierea periodică și publicarea la închidere. Dosarul consemnează vârfurile de memorie la randare și la navigare. [Calificarea rapoartelor de producție](../../../artifacts/qualification/report-production-peaks/README.md)

O probă cu date fixe măsoară randarea finală cu rendererul Extent declarat într-un JVM nou și deschide HTML-ul generat într-un arbore Chromium separat, fără rețea. Controlul adaugă trei scrieri integrale intermediare înaintea aceleiași publicări finale. [Măsurătorile izolate](../../../artifacts/qualification/report-isolated-peaks/README.md)

Controlul raportului eșantionat păstrează eșecul original și confirmă inventarul omisiunilor în HTML. Cazul negativ șterge doar identificatorul omis și păstrează comparațiile originale. [Componenta de selecție și omisiuni](../../../atf-tests/src/test/java/atf/tests/learning/EvidenceSelectionContractTest.java)

### Guvernanța performanței

[Auditul publicării](ATF_Audit.md) deține controalele de date și revizia interactivă. Un audit structural reușit nu certifică timpul sau lizibilitatea în browser; problema generică de randare se direcționează prin [feedback](../../feedback/README.md).
