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
| Acoperire | Repetă recuperarea livrării, în procese separate, pe alte gazde reprezentative, cu dosare pregătite și blocate. |
| Identitate și paritate | Confirmă identitățile originale ale rapoartelor și ale rezultatelor JUnit, acordul verdictelor, lipsa relansării etapelor admise și lipsa efectelor secundare duplicate pe matricea rămasă. |
| Performanță | Redu variația observată la legarea intrărilor și în evaluatorul comun, apoi repetă ambele ordini pe gazde reprezentative. Păstrează pentru fiecare pereche timpii manifestului sursă, ai validării fișierelor și ai inventarului independent. [Pragurile de adoptare](../testing/execution/ATF_QualificationExecution.md#criterii-de-adoptare) se aplică supracostului integral și timpului median de recuperare. [Evaluarea repetată a sursei pe BLOCKED](../../release/whist-release-recovery/README.md#blocked-repeated-source-evaluation) |
