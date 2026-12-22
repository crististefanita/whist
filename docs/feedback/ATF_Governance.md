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

- **RAG-21 · P2 · 84/100.** Califică punctele de recuperare rămase și păstrează contractul de verificare executabil.
- [Contractul de execuție și recuperare](../testing/execution/ATF_QualificationExecution.md#orchestrare-și-poarta-de-adoptare-langgraph)

| Pentru închidere | Dovezi de acceptare |
| --- | --- |
| Acoperire | Verifică punctele de întrerupere suportate rămase, cu aceleași dosare READY și BLOCKED sigilate. [Dovezi de recuperare](../../release/whist-release-recovery/README.md) |
| Identitate și paritate | Confirmă identitățile originale ale rapoartelor și ale rezultatelor JUnit, acordul verdictelor, lipsa relansării etapelor admise și lipsa efectelor secundare duplicate pe matricea rămasă. |
| Verificarea finală | Admite planul exact și candidatul legate de verdictele READY și BLOCKED valide. Respinge dovezile alterate înainte de emiterea unei recipise de verificare reușită. [Poarta Java finală](../../release/whist-release-recovery/README.md#final-java-verification) |

Măsurătorile anterioare rămân disponibile pentru diagnosticarea regresiilor. [Dovezile istorice de durată](../../release/whist-release-recovery/README.md#uninterrupted-cost)
