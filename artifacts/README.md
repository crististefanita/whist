# Catalogul release-urilor

## Pe scurt

Catalogul urmărește ediția Android curentă și predecesoarea imediată. Un release se publică numai după ce APK-ul, dovezile legate de sursă și calificarea selectată prin diff trec procesul RAG.

[Dosarul de teste Web](WEB/README.md) are propriile rapoarte, propriul snapshot de publicare și propriul perimetru de calificare.

## Versiunea curentă

[0.31.1 — Release Android](0.31.1/README.md) este publicat; descărcarea APK-ului și checksum-ul au trecut verificarea completă.

## Versiunea precedentă

[0.31.0 — Release Android și dovezi](0.31.0/README.md) este ediția publicată imediat precedentă.

## Versiuni disponibile

| Versiune | Stare | Dosar |
|---|---|---|
| 0.31.1 | Publicat; APK și checksum verificate | [APK și dovezi](0.31.1/README.md) |
| 0.31.0 | Ediția publicată precedentă | [APK și dovezi](0.31.0/README.md) |

## Publicare și verificare

Pregătirea, calificarea și publicarea urmează [procesul RAG](../docs/testing/ATF_ReleaseQualification.md) și [ghidul Android](../docs/platform/ATF_AndroidDelivery.md). Detaliile tehnice și checksum-urile aparțin manifestului fiecărei ediții.

## Parcurgerea auditului

| Ce verifici | Dovezi pentru release-ul Android curent |
|---|---|
| Descărcare și identitate | [APK semnat și note de release](0.31.1/README.md) · [SHA-256](0.31.1/WhistLab-0.31.1.apk.sha256) · [Recipisa descărcării](0.31.1/reports/distribution-verification.json) · [Manifestul release-ului](0.31.1/release-validation.json) |
| Comportamentul componentelor | [Tabelul colecțiilor de componente](0.31.1/reports/README.md#colecții-de-componente) arată decizia, numărul de invocări și raportul Extent al fiecărei suite. |
| Interacțiunea reală pe Android | [Planul de mentenanță](0.31.1/reports/qualification-plan.json) nu selectează fluxuri pentru APK-ul curent. |
| Ce a calificat release-ul | [Indexul complet al auditului](0.31.1/reports/README.md) · [Planul RAG](0.31.1/reports/qualification-plan.json) · [Manifestul intrărilor sursă](0.31.1/reports/apk-inputs.json) |

[Strategia de testare](../docs/testing/README.md) se aplică fiecărei ediții. Acest dosar păstrează build-ul semnat și dovezile admise pentru el. Verificările ulterioare pe sursă au propriile recipise de execuție.

[Auditul offline al unei versiuni păstrate](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifică dosarul arhivat și găsește selectorul și raportul original al unui flux Android indicat.

## Adoptarea bibliotecilor

[Adoptarea Reporting](reporting-adoption/README.md) păstrează verificarea pachetului folosit de Whist, cu sursa și hash-urile originale.

[Adoptarea Governance Kit](governance-legend-adoption/README.md) păstrează verificarea legendelor și identitatea pachetului g20.

## Rapoarte CI

[Fluxul de componente](../.github/workflows/whist-components.yml) păstrează împreună raportul Extent și recipisa rulării în `artifacts/runs`.

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).
