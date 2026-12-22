# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție și orchestrare. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Descărcarea prin browser

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba din browserul autentificat depinde de operator și de sesiunea GitHub disponibilă. | După publicare, verificați URL-ul versiunii, fișierul primit și SHA-256, apoi deschideți auditul de pe commitul din note. Înregistrați separat răspunsurile anonime și eventualele refuzuri locale ale browserului. |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) · [Dosarul versiunii active](../../artifacts/README.md)

## Acceptanța nativă a distribuției

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba nativă este păstrată cu sursele în Extent, dar lansarea ei este încă o operație TMP a operatorului. | Adaptor opt-in versionat: citește identitatea candidatului, folosește permisiuni Android proprii și separă accesul de transfer. Componentele injectează 404, fișier scurt, hash/CRC greșit, certificat absent ori diferit și timeout; nu salvează redirectul semnat. Raportul păstrează comparațiile, eroarea și durata originale, iar cleanup-ul elimină doar resursele deținute. Calificați un singur transfer nativ pentru livrare. |

[Dovada transferului Android](../platform/ATF_AndroidDelivery.md#separarea-accesului-de-transferul-android)

## Pilot LangGraph în umbră

- **RAG-21 · P2 · 84/100.** Calificați punctele de întrerupere și pragurile de adoptare pe gazde reprezentative.
- Folosește matricea punctelor de întrerupere calificate pentru a reproduce verificările de recuperare. [Fluxurile de execuție](../testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph)

| Pentru închidere | Dovezi de acceptare |
| --- | --- |
| Acoperire | Califică celelalte puncte de întrerupere și repetă recuperarea în procese separate, cu aceleași dosare READY și BLOCKED, pe gazde reprezentative. [Observația după evaluare pe VM Windows](../../release/whist-release-recovery/README.md#post-evaluation-process-recovery) |
| Identitate și paritate | Confirmă identitățile originale ale rapoartelor și ale rezultatelor JUnit, acordul verdictelor, lipsa relansării etapelor admise și lipsa efectelor secundare duplicate pe matricea rămasă. |
| Performanță | Confirmă supracostul ≤5% în ambele ordini ale fluxului integral și câștigul median ≥20% la recuperarea în procese separate, pentru fiecare gazdă, dosar și punct de întrerupere. Păstrează durata integrală și timpii etapelor comune. [Criterii de adoptare](../testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare) · [Reluarea fluxului integral pe VM Windows](../../release/whist-release-recovery/README.md#blocked-input-binding-recheck) |
