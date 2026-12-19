# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție și orchestrare. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Descărcarea prin browser

[Contractul distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) separă proba API, descărcarea efectivă din browser și accesul anonim. Verificarea browserului și hash-ul fișierului primit se consemnează în [dosarul versiunii active](../../artifacts/README.md).

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba din browserul autentificat depinde de operator și de sesiunea GitHub disponibilă. | După publicare, verificați URL-ul versiunii, fișierul primit și SHA-256, apoi deschideți auditul de pe commitul din note. Înregistrați separat răspunsurile anonime și eventualele refuzuri locale ale browserului. |

Proba de transfer prin Android DownloadManager și verificarea certificatului aparțin dosarului versiunii efectiv testate. [Contractul transferului Android](../platform/ATF_AndroidDelivery.md#separarea-accesului-de-transferul-android) descrie datele necesare, iar [accesul anonim pe ruta publică](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) are propriul criteriu de închidere.

## Acceptanța nativă a distribuției

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba nativă este păstrată cu sursele în Extent, dar lansarea ei este încă o operație TMP a operatorului. | Adaptor opt-in versionat: citește identitatea candidatului, folosește permisiuni Android proprii și separă accesul de transfer. Componentele injectează 404, fișier scurt, hash/CRC greșit, certificat absent ori diferit și timeout; nu salvează redirectul semnat. Raportul păstrează comparațiile, eroarea și durata originale, iar cleanup-ul elimină doar resursele deținute. Un singur transfer Android califică livrarea; nu se multiplică pe rezoluțiile UI. |

## Pilot LangGraph în umbră

- **RAG-21 · P2 · 84/100.** Calificați punctele de întrerupere și pragurile de adoptare pe gazde reprezentative.
- În 0.34.0, reluarea după admiterea dovezilor și după evaluarea verdictului a păstrat recipisele originale, cu zero etape lansate. [Recipisa reluării](../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
- Aplică matricea de acceptanță etapelor de livrare rămase. [Fluxurile de execuție](../testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph)

| Pentru închidere | Dovezi de acceptare |
| --- | --- |
| Acoperire | Rulați în pereche lansatorul determinist și graful pe gazde și în puncte de întrerupere reprezentative, cu aceleași dovezi pentru dosare gata de revizie și dosare blocate. |
| Identitate și paritate | Pe gazdele reprezentative, confirmă identitățile originale ale rapoartelor și ale invocărilor JUnit, paritatea verdictului și absența efectelor repetate. |
| Recipise de etapă | Repetarea unei pauze sigilate trebuie să întoarcă aceleași recipise și zero etape lansate. Comparația pe gazde reprezentative rămâne deschisă. |
| Performanță | Măsoară separat admiterea intrărilor și execuția etapelor pe gazdele reprezentative. Respectă [pragurile de adoptare](../testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare). |
