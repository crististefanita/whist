# Feedback pentru guvernanță

## Pe scurt

Urmărește acceptanța rămasă pentru distribuție și dovezile versiunilor publicate. Controalele adoptate sunt în [ghidurile de guvernanță](../governance/README.md).

## Acceptanța distribuției

| Perimetru | Prioritate | Criteriu de închidere | Responsabilitate și dovezi |
| --- | --- | --- | --- |
| <a id="descărcarea-prin-browser"></a>Descărcare prin browser cu autentificare obligatorie | P2 | Deschide o versiune care cere autentificare. În browserul autentificat, descarcă APK-ul și fișierul SHA-256, verifică octeții și deschide auditul la commitul indicat în notele versiunii. Înregistrează separat răspunsurile anonime și restricțiile locale ale browserului. | [Calificarea prin browser](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Acces anonim](../platform/ATF_AndroidDelivery.md#accesul-anonim-și-ruta-publică) |
| <a id="acceptanța-nativă-a-distribuției"></a>Semnatarul și refuzurile pe Android | P2 | Verifică semnatarul fixat prin PackageManager pe Android. Exercită HTTP 404, trunchierea, integritatea greșită, eșecul identificării semnatarului și expirarea transferului, cu erorile originale în Extent. | [Dovada transferului nativ](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Controalele pe gazdă](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Verificările distribuției](../platform/ATF_AndroidDelivery.md#verificări-automate-ale-distribuției) · [Dosarul versiunii active](../../artifacts/README.md)

## Dimensiunea dovezilor de publicare

<a id="release-evidence-footprint"></a>

- **Închis în 0.35.1.** Calificarea normală a trecut toate cele opt cazuri unitare `GameEvidenceBodies`, dintre care șapte mutate din suita de componente. 86 → 80 invocări de componentă. Raportul HTML canonic ocupă cu 93.930 B mai puțin, iar recipisa execuției de componentă cu 1.828 B mai puțin. [Măsurătoarea publicată](../../artifacts/0.35.1/reports/rpt04-measurement.json)
- **Urmează.** Mută în suita unitară cazurile deterministe `ReportTextValueMatcher` pentru valori complete, spații în JSON, entități HTML și respingerea potrivirilor parțiale. Păstrează aceleași aserțiuni în calificarea normală și compară rulări echivalente.
- **Acoperire de componentă.** Păstrează în suitele de componente cazurile care exercită operații pe fișiere, procese, publicarea și Android. Păstrează capturile Android admise lângă scenariile lor. Înregistrează comparațiile exacte pentru modificările rapoartelor sintetice fără a păstra datele de test complete.
- Închide următoarea etapă după ce calificarea normală execută aserțiunile mutate, iar dosarul semnat compact se restaurează și se verifică offline. Măsoară separat catalogul păstrat și pachetele Git.

[Contractul de retenție](../platform/ATF_ReleaseRetention.md) · [Strategia de testare](../testing/README.md)
