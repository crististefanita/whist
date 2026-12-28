# Distributed Executable Knowledge Architecture

## Pe scurt

Această evaluare urmărește cum oamenii și Codex ajung la aceeași sursă responsabilă, rulează cea mai mică probă utilă și găsesc dovada păstrată. Fiecare criteriu are o notă ordinală de la 0 la 5. Maximul este 30 pentru fiecare perimetru evaluat.

## Scară și dovezi

| Notă | Dovadă observată |
| --- | --- |
| 0 | Absent în perimetrul verificat. |
| 1 | Implicit sau incomplet. |
| 2 | Documentat parțial. Cititorul reconstruiește încă manual un pas. |
| 3 | Utilizabil pe un traseu reprezentativ, cu un rezultat delimitat și observabil. |
| 4 | Repetabil pe traseele principale, cu proprietar explicit și probă verificată. |
| 5 | Guvernat cap-coadă pe traseele examinate, inclusiv prin verificări relevante de limită. |

Descoperirea peste 3 cere urma unei sarcini în care Codex selectează proprietarul, compune intrările necesare și urmărește proba. O interogare, un inventar de legături sau un selector executabil dovedesc o capacitate mai restrânsă. Notele folosesc fișiere păstrate în Git și dovezi ale perimetrului declarat.

## Evaluarea repo-urilor ATF

Comparația acoperă 13 repo-uri ATF disponibile local. Folosește revizia main urmărită local unde există și o revizie înregistrată în Git în rest. Atlas și directorul de dovezi pentru automatizarea UI reutilizabilă sunt resurse de sprijin. [Reviziile fixate și contractele proprietarilor](evidence/deka-baseline.json)

| Repo | README-first | Localitate | Legături | Descoperire | Verificare | Simplitate | Total | Dovadă și distanță rămasă |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| ATF Atlas [`c0400957`](https://github.com/crististefanita/ATF_AI/blob/c040095772fe47b0598687ffc05ef9aa4593d5fb/atf-atlas/intake/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Atlas leagă proprietarii, dovezile și verificarea la intrare. Descoperirea la consumatori are nevoie de trasee observate de la sarcină la probă. |
| Automatizare C# [`db1ff652`](https://github.com/crististefanita/atf_CS/blob/db1ff6522824c821f8fb5b5931f4ba3963585b35/docs/governance/RAG.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Testele native fixează citările și păstrează verdictul Shop separat. Revizia LangGraph are ca perimetru dovezile capturate. |
| Biblioteci Java publicate `9da0a894` | 4 | 5 | 4 | 3 | 5 | 3 | 24/30 | README-urile proprietarilor și proveniența pe versiuni susțin bibliotecile publicate. Sincronizarea între repo-uri și descoperirea încă cer pași expliciți. `docs/execution/ATF_Workspace_Synchronization.md` |
| Practice Shop și AutoEx `816d18d3` | 4 | 4 | 3 | 2 | 4 | 3 | 20/30 | AutoEx și Shop au selectori proprii și dovezi vizibile. Selecția contextuală în întregul repo depinde în mare parte de cititor. `atf-test-auto-ex/docs/execution/README.md` |
| Eventuate `6d22f649` | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Eventuate, JDBC și publicarea au proprietari și trasee de probă explicite. Pilotul de regăsire rămâne limitat la dovezile MOCK capturate. `atf-test-eventuate/README.md` |
| Speech Lab `94639657` | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Revizia Speech verifică citări admise și separă proba de transcriere de livrarea pe platforme. Selecția între trasee are încă perimetru limitat. `docs/assessment/ATF_Speech_Rag_Review.md` |
| Whist Lab [`1cece5a7`](https://github.com/crististefanita/whist/blob/1cece5a7d763169b8c7914b87f85eaf5c70b64cb/config/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Proprietarii surselor, selectorii și dosarele publicate leagă afirmațiile de fișiere și rapoarte. Rutarea semantică explicită acoperă încă un set limitat de mecanisme. |
| Rentz Lab [`8d6f8b0b`](https://github.com/crististefanita/rentz/blob/8d6f8b0b981747c9de4843669fc5f671b0025224/docs/rentz/verification/ATF_TestMatrix.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Matricea Rentz separă motorul, adaptoarele și livrarea. Pilotul de revizie și pachetul Web comun au criterii proprii de adoptare. |
| Hold’em Lab `f5cace3d` | 3 | 3 | 3 | 2 | 4 | 3 | 18/30 | Hold’em are verificări factuale ale documentației și o recipisă APK. Alegerea probelor între motor, browser și publicare rămâne în mare parte manuală. `docs/governance/README.md` |
| Chess Lab [`b7e02dc7`](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md) | 4 | 4 | 4 | 3 | 5 | 4 | 24/30 | Chess leagă proprietarul de selectorii exacți și de limita probei. Matricea de teste și navigarea la proprietar oferă un traseu solid pentru descoperire. |
| Automatizare UI Java reutilizabilă `7d3fe0e4` | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Regăsirea cu citări și revizia dovezilor native sunt explicite. Traseul pentru dovezi capturate își păstrează perimetrul, iar adoptarea la nivel de sarcină cere mai multe urme. `docs/RAG.md` |
| Automatizare Python `513e471d` | 4 | 3 | 4 | 3 | 4 | 4 | 22/30 | Python are un traseu pytest scurt și citări Git cu probă de reluare. Mai multe intrări locale ar reduce dependența de ghidurile centrale. `docs/RAG.md` |
| Automatizare TypeScript [`bb3bd9f4`](https://github.com/crististefanita/atf_ts/blob/bb3bd9f448715709a07a158d51bdbc28205634dc/atf-rag/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Workspace-urile TypeScript fac vizibile limitele regăsirii, ale hook-urilor native și ale raportării Java. Reluarea LangGraph acoperă un flux de dovezi delimitat. |

## Evaluarea responsabilităților Whist

Notele acoperă separat patru proprietari Maven, nouă proprietari Gradle și proprietarul lansatoarelor. Cele șase biblioteci importate sunt evaluate la integrarea lor în Whist. Gazda și puntea iOS sunt amânate.

| Proprietar | README-first | Localitate | Legături | Descoperire | Verificare | Simplitate | Total | Dovadă și distanță rămasă |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| [atf-validation](../../atf-validation/README.md) | 4 | 5 | 4 | 3 | 4 | 4 | 24/30 | Clauzele JSON duc la cazuri exacte. Grounding-ul AI și comparațiile au nevoie de intrări la fel de directe. |
| [atf-test-android](../../atf-test-android/README.md) | 4 | 4 | 4 | 3 | 5 | 3 | 23/30 | Admiterea, curățarea și predarea dovezilor traversează modulul nativ și scripturile de la rădăcină. |
| [release-tools](../../release-tools/README.md) | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 | Mai multe generații de lansatoare și dosare fac ca intrarea de recuperare să depindă de etapa exactă de livrare. |
| [atf-tests](../../atf-tests/README.md) | 4 | 3 | 4 | 3 | 4 | 3 | 21/30 | Colecțiile sunt explicite. Intrarea principală trimite mai direct la raportare decât la unele roluri de audit. |
| [scripts](../../scripts/README.md) | 4 | 3 | 4 | 3 | 4 | 3 | 21/30 | Lansatoarele își declară perimetrul. Unele contracte de recuperare și dovezi trebuie urmărite în ghiduri separate. |
| [app](../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md) | 4 | 4 | 4 | 3 | 5 | 3 | 23/30 | Aplicația deține orchestrarea nativă. Dovada widgeturilor depinde de artefactul semnat admis și de fluxul nativ relevant. |
| [game-core](../../whist-lab-app/game-core/README.md) | 4 | 5 | 4 | 3 | 5 | 4 | 25/30 | Regulile și mutările legale au suite focalizate. Traseele pe reguli pot apropia exemplele păstrate de proprietar. |
| [whist-presentation](../../whist-lab-app/whist-presentation/README.md) | 3 | 4 | 3 | 2 | 3 | 4 | 19/30 | Probele executabile sunt la consumatori. README-ul are nevoie de trasee directe de la fiecare proiecție la suita care o observă. |
| [card-table-core](../../whist-lab-app/card-table-core/README.md) | 4 | 5 | 4 | 3 | 4 | 4 | 24/30 | Prezentarea comună stă la proprietar. Traseul fiecărui contract reutilizabil către dovezile consumatorilor este încă incomplet. |
| [card-table-android](../../whist-lab-app/atf-card-table-ui/README.md) | 3 | 4 | 4 | 3 | 4 | 4 | 22/30 | README-ul de bază amesteca numele Gradle cu directorul sursă. Comenzile proprietarului au fost corectate în această livrare. |
| [card-table-web](../../atf-ui-browser/README.md) | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 | Buildul, widgeturile și Pages au probe cu perimetre distincte. Alegerea dintre lansatorul local și pachetul publicat cere încă informații despre scop. |
| [card-table-names](../../whist-lab-app/card-table-names/README.md) | 4 | 5 | 3 | 3 | 4 | 5 | 24/30 | Un proprietar restrâns definește regulile numelor. Cazurile care le observă aparțin consumatorilor. |
| [ai-lab](../../whist-lab-app/ai-lab/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Rulările au perimetre explicite de dezvoltare și evaluare rezervată. Calificarea independentă cere custodia admisă a registrului. |
| [test-audit](../../whist-lab-app/test-audit/README.md) | 4 | 4 | 3 | 2 | 4 | 4 | 21/30 | Auditurile sunt executabile. O sarcină pornită de la un contract schimbat are nevoie de un traseu mai direct la selecția exactă de audit. |

| Integrare adoptată | README-first | Localitate | Legături | Descoperire | Verificare | Simplitate | Total |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [atf-core](../../lib/README.Core.md) | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-reporting](../../lib/README.Reporting.md) | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 |
| [atf-console](../../lib/README.Console.md) | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-mock](../../lib/README.Mock.md) | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-test-kit](../../lib/README.TestKit.md) | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-governance-kit](../../lib/README.Governance.md) | 4 | 4 | 5 | 3 | 5 | 4 | 25/30 |

## Calibrare cu Chess și îmbunătățiri în paralel

- Proba punctuală de proprietate pe Windows a trecut 52 de cazuri și a găsit un fixture de cititor învechit.
- Proba punctuală inițială a găsit un cititor fără sigiliu în fixture-ul pentru selecție restrânsă. Contractul corectat folosește un cititor revizuit pentru selecție restrânsă, verifică separat fallback-ul pentru cititorul fără sigiliu și confirmă că dovezile neafectate păstrează aceiași octeți. [Calificarea selecției cititorilor](../../artifacts/qualification/deka-reader-fixture-repair/README.md)

Chess arată într-o singură matrice traseul de la proprietarul sursei la selectorul exact. Condițiile de pornire și perimetrul raportului păstrat fac parte din același traseu. [Matricea executabilă Chess](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)

- Extindem verificările existente pentru nivelurile testelor și capabilități la comenzile executabile din README-urile proprietarilor. Ghidul Whist trimite deja fiecare proprietar la nivelul de probă potrivit. [Strategia de testare Whist](../testing/ATF_TestingStrategy.md)
- Capturăm în paralel urme de sarcină la un proprietar de produs și la unul de regăsire. Comparăm intrările selectate și proba cu perimetrul declarat înainte de a extinde orchestrarea. [Execuție și recuperare în Whist](../testing/execution/ATF_QualificationExecution.md)
- Această livrare a corectat numele de modul învechit din README-urile Android. Proiectul Gradle documentat este `:card-table-android`, iar directorul sursă este `atf-card-table-ui`. Verificarea offline Gradle a enumerat toate cele trei sarcini documentate sub `:card-table-android`. [Proprietarul Android](../../whist-lab-app/atf-card-table-ui/README.md)
