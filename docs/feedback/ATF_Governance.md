# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Acceptanța distribuției

| Perimetru | Prioritate | Criteriu de închidere | Responsabilitate și dovezi |
| --- | --- | --- | --- |
| <a id="descărcarea-prin-browser"></a>Descărcare prin browser cu autentificare obligatorie | P2 | Deschide o versiune care cere autentificare. În browserul autentificat, descarcă APK-ul și fișierul SHA-256, verifică octeții și deschide auditul la commitul indicat în notele versiunii. Înregistrează separat răspunsurile anonime și restricțiile locale ale browserului. | [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) |
| <a id="acceptanța-nativă-a-distribuției"></a>Transfer nativ | P2 | Înlocuiește lansarea gestionată de operator cu un adaptor versionat care se activează explicit. Adaptorul citește identitatea candidatului și folosește permisiuni Android proprii. Califică un transfer efectiv pe Android. | [Contractul transferului Android](../platform/ATF_AndroidDelivery.md#separarea-accesului-de-transferul-android) |

- **Controalele adaptorului nativ.** Verifică separat accesul și transferul pe Android. Acoperă răspunsul HTTP 404, fișierul trunchiat, SHA-256 sau CRC greșit, certificatul absent sau diferit și expirarea timpului de așteptare.
- **Dovezile native și curățarea.** Păstrează în Extent comparațiile, cauzele, duratele și sursele originale. Exclude din dovezi URL-urile de redirecționare semnate și elimină doar resursele deținute de rulare.

[Verificarea pe gazdă](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) acoperă APK-ul Whist publicat, expirarea cererii înainte de antete și comparația semnatarului. Transferul Android și controalele de pe dispozitiv rămân deschise.

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Dosarul versiunii active](../../artifacts/README.md)
