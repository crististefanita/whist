# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Acceptanța distribuției

| Perimetru | Prioritate | Criteriu de închidere | Responsabilitate și dovezi |
| --- | --- | --- | --- |
| <a id="descărcarea-prin-browser"></a>Descărcare prin browser cu autentificare obligatorie | P2 | Deschide o versiune care cere autentificare. În browserul autentificat, descarcă APK-ul și fișierul SHA-256, verifică octeții și deschide auditul la commitul indicat în notele versiunii. Înregistrează separat răspunsurile anonime și restricțiile locale ale browserului. | [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) |
| <a id="acceptanța-nativă-a-distribuției"></a>Calificarea transferului nativ | P2 | Finalizează descărcarea APK-ului pe Android și verifică SHA-256, CRC și semnatarul așteptat. Verifică răspunsul HTTP 404, trunchierea, integritatea greșită, eșecul identificării semnatarului și expirarea transferului, cu dovezile originale în Extent. | [Dovada transferului nativ](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Controalele pe gazdă](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Dosarul versiunii active](../../artifacts/README.md)
