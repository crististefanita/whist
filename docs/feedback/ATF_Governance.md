# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Descărcarea prin browser

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Verificarea în browser a versiunilor care cer autentificare. | Deschideți versiunea publicată într-un browser cu o sesiune autentificată. Descărcați APK-ul și fișierul SHA-256, comparați suma APK-ului primit cu cea publicată și deschideți auditul de la commitul indicat în notele versiunii. Înregistrați separat răspunsurile anonime și restricțiile locale ale browserului. |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) · [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Dosarul versiunii active](../../artifacts/README.md)

## Acceptanța nativă a distribuției

| Prioritate | Lacună delimitată | Criteriu de închidere |
|---|---|---|
| P2 | Proba nativă este păstrată cu sursele în Extent, dar lansarea ei este încă o operație TMP a operatorului. | Adaptor opt-in versionat: citește identitatea candidatului, folosește permisiuni Android proprii și separă accesul de transfer. Componentele injectează 404, fișier scurt, hash/CRC greșit, certificat absent ori diferit și timeout; nu salvează redirectul semnat. Raportul păstrează comparațiile, eroarea și durata originale, iar cleanup-ul elimină doar resursele deținute. Calificați un singur transfer nativ pentru livrare. |

[Dovada transferului Android](../platform/ATF_AndroidDelivery.md#separarea-accesului-de-transferul-android)
