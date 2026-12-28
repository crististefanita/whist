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

Lansator JVM în Edge, 1920 × 1080, DPR 1 și 100%, la 3–6 locuri în EN și RO.

| Mână | Faze | Rezultat |
| --- | --- | --- |
| Prima mână cu o carte | Licitație și joc | Geometrie comună, locuri fixe și carte lizibilă în 16 capturi. [Dovadă](evidence/standard-card-layout.json) |
| Prima mână cu opt cărți | Licitație, joc și colectarea unei levate | Ancore fixe și 128 de indici lizibili în 16 capturi. Alte 8 capturi arată cărțile colectate, confirmate și de motor. [Dovadă](evidence/eight-card-layout-desktop.json) |

[Configurații rămase](../../../docs/feedback/ATF_Platform.md#shared-card-interface)
