# Acceptanța Whist Web pe profilul standard

## Pe scurt

Sursele Whist au fost verificate prin lansatorul JVM local și prin buildul Pages compilat cu TeaVM. În ambele trasee a rulat Whist românesc, dificultate Normal, în engleză și la patru locuri, în Microsoft Edge la 1280 × 720, DPR 1 și zoom 100%.

```mermaid
flowchart LR
    SOURCE[Revizia surselor Whist] -->|rulează pe| JVM[Server JVM pentru browser]
    SOURCE -->|compilează prin TeaVM| PAGES[Site static Pages]
    JVM -->|execută| GAME[Sesiune Whist la patru locuri]
    PAGES -->|execută| GAME
    PAGES -->|publică| LIVE[Sesiune publică anonimă]
```

<details>
<summary><strong>Legendă — trasee executabile și dovezi</strong></summary>

- Ambele trasee locale au încheiat o mână manuală și una prin AutoGame. Istoricul a afișat licitațiile și totalurile confirmate pentru toate cele patru locuri.
- Închiderea istoricului și reluarea din meniul principal au păstrat a doua mână. După reîncărcare, traseul JVM a continuat direct, iar Pages a reluat prin opțiunea de reluare din meniu.
- Buildul Pages local a coincis octet cu octet cu versiunea publică pentru toate cele 28 de intrări din manifest. Sesiunea anonimă din browser a încheiat prima mână cu o licitație și o carte legale.

</details>

## Dovezi

| Verificare | Rezultat |
| --- | --- |
| JVM și TeaVM | Două mâini încheiate pe fiecare traseu. Jocul a revenit la comenzi manuale la mâna 3 în ambele sesiuni. |
| Contractele Pages | Au trecut șase verificări de navigare și șapte pentru adaptorul compilat. Browserul a încărcat workerul și motorul, cu zero cereri către API-ul de joc. |
| Pages public | Un browser anonim cu profil nou a încărcat buildul publicat, a afișat patru rânduri de scor confirmat și a salvat un punct de reluare local. |

- [Dovada acceptanței Whist Web](evidence/qualification.json)
- [Traseele de execuție Web](../../../atf-ui-browser/README.md#traseele-de-execuție-web)
- [Istoricul scorului pe desktop](../web-score-history-desktop/README.md)

<a id="standard-shared-card-layout"></a>

## Dispunerea standard a interfeței comune de cărți

| Profil | Scenarii | Rezultat |
| --- | --- | --- |
| Lansator JVM · Edge · 1920 × 1080 · DPR 1 · 100% | 3, 4, 5 și 6 locuri, în EN și RO. Licitație și joc în prima mână cu o carte. | Geometria comună a corespuns locurilor afișate. Ancorele au rămas fixe în ambele faze. Valoarea și suita cărții sunt vizibile integral în toate cele 16 capturi. |

[Dovada calificării dispunerii](evidence/standard-card-layout.json) · [Configurații rămase](../../../docs/feedback/ATF_Platform.md#shared-card-interface)
