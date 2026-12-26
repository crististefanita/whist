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

- **Prioritizează shift left.** Mută verificările deterministe pe valori din memorie în suita unitară. Execută aceleași aserțiuni în calificarea normală și păstrează selecția, rezultatele și recipisa legată de sursă.
- **Păstrează dovezile de la granițele sistemului.** Rapoartele de componentă surprind interacțiuni reprezentative cu Android, sistemul de fișiere, randarea și publicarea. Păstrează capturile Android originale lângă scenariile admise. Înregistrează comparațiile exacte pentru modificările rapoartelor sintetice fără a serializa întregul set de date.
- **Compară rulări echivalente.** Folosește același perimetru de calificare și numără separat invocările unitare și de componentă. Măsoară rapoartele canonice și publicate pentru fiecare APK reconstruit. Raportează separat catalogul celor două ediții și pachetele Git.
- Închide după ce dosarul semnat mai mic se restaurează și se verifică offline, iar aserțiunile mutate condiționează calificarea.

[Contractul de retenție](../platform/ATF_ReleaseRetention.md) · [Strategia de testare](../testing/README.md)
