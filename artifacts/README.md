# Catalogul release-urilor

## Pe scurt

Catalogul urmărește ediția Android curentă și predecesoarea imediată. Un release se publică numai după ce APK-ul, dovezile legate de sursă și calificarea selectată prin diff trec procesul RAG.

[Dosarul de teste Web](WEB/README.md) are propriile rapoarte, propriul snapshot de publicare și propriul perimetru de calificare.

## Versiunea curentă

[0.30.3 — Release Android](0.30.3/README.md) este publicat; descărcarea APK-ului și checksum-ul au trecut verificarea completă.

## Versiunea precedentă

[0.30.2 — Release Android și dovezi](0.30.2/README.md) este ediția publicată imediat precedentă.

## Versiuni disponibile

| Versiune | Stare | Dosar |
|---|---|---|
| 0.30.3 | Publicat; APK și checksum verificate | [APK și dovezi](0.30.3/README.md) |
| 0.30.2 | Ediția publicată precedentă | [APK și dovezi](0.30.2/README.md) |

## Publicare și verificare

Pregătirea, calificarea și publicarea urmează [procesul RAG](../docs/testing/ATF_ReleaseQualification.md) și [ghidul Android](../docs/platform/ATF_AndroidDelivery.md). Detaliile tehnice și checksum-urile aparțin manifestului fiecărei ediții.

## Parcurgerea auditului

| Ce verifici | Dovezi pentru release-ul Android curent |
|---|---|
| Descărcare și identitate | [APK semnat și note de release](0.30.3/README.md) · [SHA-256](0.30.3/WhistLab-0.30.3.apk.sha256) · [Recipisa descărcării](0.30.3/reports/distribution-verification.json) · [Manifestul release-ului](0.30.3/release-validation.json) |
| Comportamentul componentelor | [Tabelul colecțiilor de componente](0.30.3/reports/README.md#colecții-de-componente) arată decizia, numărul de invocări și raportul Extent al fiecărei suite. |
| Interacțiunea reală pe Android | [Recuperarea profilului](https://github.com/crististefanita/whist/blob/6d0e9f84466807bded895d9b16e0864a106cd54b/release/0.30.1/reports/README.md) · [Șapte fluxuri semnate](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/README.md). |
| Ce a calificat release-ul | [Indexul complet al auditului](0.30.3/reports/README.md) · [Planul RAG](0.30.3/reports/qualification-plan.json) · [Manifestul intrărilor sursă](0.30.3/reports/apk-inputs.json) |

[Strategia de testare](../docs/testing/README.md) se aplică fiecărei ediții. Acest dosar păstrează build-ul semnat și dovezile admise pentru el. Verificările ulterioare pe sursă au propriile recipise de execuție.

[Auditul offline al unei versiuni păstrate](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifică dosarul arhivat și găsește selectorul și raportul original al unui flux Android indicat.

## Adoptarea bibliotecilor

[Adoptarea Reporting](reporting-adoption/README.md) păstrează verificarea pachetului folosit de Whist, cu sursa și hash-urile originale.

## Rapoarte CI

[Fluxul de componente](../.github/workflows/whist-components.yml) păstrează împreună raportul Extent și recipisa rulării în `artifacts/runs`.

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).
