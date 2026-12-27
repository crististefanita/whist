# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Acceptanța distribuției

| Perimetru | Prioritate | Criteriu de închidere | Responsabilitate și dovezi |
| --- | --- | --- | --- |
| <a id="descărcarea-prin-browser"></a>Descărcare prin browser cu autentificare obligatorie | P2 | Deschide o versiune care cere autentificare. În browserul autentificat, descarcă APK-ul și fișierul SHA-256, verifică octeții și deschide auditul la commitul indicat în notele versiunii. Înregistrează separat răspunsurile anonime și restricțiile locale ale browserului. | [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) |
| <a id="acceptanța-nativă-a-distribuției"></a>Transferul și refuzurile pe Android | P2 | Finalizează transferul APK-ului public prin DownloadManager. Treci controlul loopback cu APK-ul exact și verifică în Extent HTTP 404, APK-ul scurt, amprenta greșită, refuzul semnatarului și expirarea. | [Dovada transferului nativ](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Controalele pe gazdă](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Dosarul versiunii active](../../artifacts/README.md)
