# Catalogul release-urilor

## Pe scurt

Catalogul urmărește ediția Android curentă și predecesoarea imediată. Un release se publică numai după ce APK-ul, dovezile legate de sursă și calificarea selectată prin diff trec procesul RAG.

[Dosarul de teste Web](WEB/README.md) are propriile rapoarte, propriul snapshot de publicare și propriul perimetru de calificare.

## Versiunea curentă

[0.28.0 — Release Android](0.28.0/README.md) este publicat; descărcarea APK-ului și checksum-ul au trecut verificarea completă.

## Versiunea precedentă

[0.27.0 — Release Android și dovezi](0.27.0/README.md) este ediția publicată imediat precedentă.

## Versiuni disponibile

| Versiune | Stare | Dosar |
|---|---|---|
| 0.28.0 | Publicat; APK și checksum verificate | [APK și dovezi](0.28.0/README.md) |
| 0.27.0 | Ediția publicată precedentă | [APK și dovezi](0.27.0/README.md) |

## Publicare și verificare

Pregătirea, calificarea și publicarea urmează [procesul RAG](../docs/testing/ATF_ReleaseQualification.md) și [ghidul Android](../docs/platform/ATF_AndroidDelivery.md). Detaliile tehnice și checksum-urile aparțin manifestului fiecărei ediții.

## Parcurgerea auditului

| Ce verifici | Dovezi pentru release-ul Android curent |
|---|---|
| Descărcare și identitate | [APK semnat și note de release](0.28.0/README.md) · [SHA-256](0.28.0/WhistLab-0.28.0.apk.sha256) · [Recipisa descărcării](0.28.0/reports/distribution-verification.json) · [Manifestul release-ului](0.28.0/release-validation.json) |
| Comportamentul componentelor | [Indexul suitelor de componentă](0.28.0/reports/component/README.md) leagă fiecare Extent de recipisa sa de execuție. |
| Interacțiunea reală pe Android | Pentru 0.28.0, diff-ul sursei a selectat zero fluxuri Android. [Indexul E2E Android 0.27.0](0.27.0/reports/e2e/README.md) păstrează fluxurile, capturile și proveniența originală a ediției precedente. |
| Ce a calificat release-ul | [Indexul complet al auditului](0.28.0/reports/README.md) · [Planul RAG](0.28.0/reports/qualification-plan.json) · [Manifestul intrărilor sursă](0.28.0/reports/apk-inputs.json) |

[Strategia de testare](../docs/testing/README.md) se aplică fiecărei ediții. Acest dosar păstrează build-ul semnat și dovezile admise pentru el. Verificările ulterioare pe sursă au propriile recipise de execuție.

[Auditul offline al unei versiuni păstrate](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifică dosarul arhivat și găsește selectorul și raportul original al unui flux Android indicat.
