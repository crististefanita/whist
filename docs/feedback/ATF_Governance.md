# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție și dovezile versiunilor publicate. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Acceptanța distribuției

| Perimetru | Prioritate | Criteriu de închidere | Responsabilitate și dovezi |
| --- | --- | --- | --- |
| <a id="descărcarea-prin-browser"></a>Descărcare prin browser cu autentificare obligatorie | P2 | Deschide o versiune care cere autentificare. În browserul autentificat, descarcă APK-ul și fișierul SHA-256, verifică octeții și deschide auditul la commitul indicat în notele versiunii. Înregistrează separat răspunsurile anonime și restricțiile locale ale browserului. | [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) |
| <a id="acceptanța-nativă-a-distribuției"></a>Calificarea transferului nativ | P2 | Finalizează descărcarea APK-ului pe Android și verifică SHA-256, CRC și semnatarul așteptat. Verifică răspunsul HTTP 404, trunchierea, integritatea greșită, eșecul identificării semnatarului și expirarea transferului, cu dovezile originale în Extent. | [Dovada transferului nativ](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Controalele pe gazdă](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Dosarul versiunii active](../../artifacts/README.md)

## Dimensiunea dovezilor de publicare

<a id="release-evidence-footprint"></a>

- Măsoară separat catalogul urmărit în Git și pack-ul Git. Compară dimensiunile pentru același perimetru de calificare.
- Păstrează APK-ul semnat, suma de verificare, recipisele versiunii și ale sursei, rezultatele de componentă admise și probele native necesare. Leagă dovezile retrase de commitul lor și păstrează rapoartele intermediare în zona externă RAG.
- Înregistrează comparația exactă ca rezultat compact în testele care modifică rapoarte sintetice. Păstrează capturile Android originale lângă scenariile admise.
- Mută verificările pure în suita unitară când calificarea normală execută aceleași aserțiuni și păstrează rezultatele. Păstrează dovezile de componentă pentru granițele Android, de fișiere și de publicare.
- Închide după ce RAG reconstruiește un APK semnat cu un dosar mai mic, restaurat și verificat offline.

[Contractul de retenție](../platform/ATF_ReleaseRetention.md) · [Strategia de testare](../testing/README.md)
