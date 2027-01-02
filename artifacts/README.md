# Catalogul release-urilor

## Pe scurt

`artifacts/` este catalogul de livrare și dovezi al proiectului. Dosarele Android acoperă ediția curentă și predecesoarea imediată. Publicarea cere un APK semnat și dovezi legate de sursă, admise prin RAG.

- [Dosarul de teste Web](WEB/README.md) păstrează rapoartele Web și snapshotul de publicare.
- [Dovezile de calificare](qualification/README.md) păstrează verificările independente de dosarul unei ediții Android sau Web.

## Versiunea curentă

[0.39.0 — Release Android](0.39.0/README.md) este publicat. Descărcările APK-ului și ale checksum-ului au fost verificate.

## Versiunea precedentă

[0.38.0 — Release Android și dovezi](0.38.0/README.md) este ediția publicată imediat precedentă.

[Dosarul arhivat 0.37.0](https://github.com/crististefanita/whist/blob/a7841dfab8db8acc90aef846809abe2a51c52516/artifacts/0.37.0/README.md)

[Dosarul arhivat 0.36.1](https://github.com/crististefanita/whist/blob/8eea49489634c5278ea07ca447424f5b52db2215/artifacts/0.36.1/README.md)

[Dosarul arhivat 0.36.0](https://github.com/crististefanita/whist/blob/a956783f8874b5e174a1fdce5e360130b03ee3b8/artifacts/0.36.0/README.md)

[Dosarul arhivat 0.33.8](https://github.com/crististefanita/whist/blob/3643840fc6e3bd0800ef25f89e3ae29500758c78/artifacts/0.33.8/README.md)

[Dosarul arhivat 0.35.1](https://github.com/crististefanita/whist/blob/fc12655851de4a33545e954f024dfcb7e889ae53/artifacts/0.35.1/README.md)

[Dosarul arhivat 0.34.0](https://github.com/crististefanita/whist/blob/f509e3cd72d2aeffb8bec43df4c08250e22d6594/artifacts/0.34.0/README.md)

[Dosarul arhivat 0.35.0](https://github.com/crististefanita/whist/blob/a1406843478c8f58e7527c26473ca7af1ce9aafe/artifacts/0.35.0/README.md)

## Versiuni disponibile

| Versiune | Stare | Dosar |
|---|---|---|
| 0.39.0 | Publicat, cu APK și checksum verificate | [APK și dovezi](0.39.0/README.md) |
| 0.38.0 | Ediția publicată precedentă | [APK și dovezi](0.38.0/README.md) |

## Publicare și verificare

Pregătirea, calificarea și publicarea urmează [procesul RAG](../docs/testing/ATF_ReleaseQualification.md) și [ghidul Android](../docs/platform/ATF_AndroidDelivery.md). Detaliile tehnice și checksum-urile aparțin manifestului fiecărei ediții.

## Parcurgerea auditului

| Ce verifici | Dovezi pentru release-ul Android curent |
|---|---|
| Descărcare și identitate | [APK semnat și note de release](0.39.0/README.md) · [SHA-256](0.39.0/WhistLab-0.39.0.apk.sha256) · [TEST · descărcare autentificată verificată](0.39.0/reports/distribution-verification.json) · [Manifestul release-ului](0.39.0/release-validation.json) |
| Comportamentul componentelor | [Tabelul colecțiilor de componente](0.39.0/reports/README.ro.md#colecții-de-componente) arată decizia, numărul de invocări și raportul Extent al fiecărei suite. |
| Interacțiunea reală pe Android | [Fluxurile verificate](0.39.0/reports/README.ro.md#fluxuri-android-pe-apk-ul-semnat) · [APK–Chrome compact](qualification/web-compact-android/README.md#compact-three-seat-0380) |
| Ce a calificat release-ul | [Indexul complet al auditului](0.39.0/reports/README.ro.md) · [Planul RAG](0.39.0/reports/qualification-plan.json) · [Manifestul intrărilor sursă](0.39.0/reports/apk-inputs.json) |

[Strategia de testare](../docs/testing/README.md) se aplică fiecărei ediții. Acest dosar păstrează build-ul semnat și dovezile admise pentru el. Verificările ulterioare pe sursă au propriile recipise de execuție.

[Auditul offline pe `origin/main`](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifică dosarul păstrat comun celor două ediții și deschide selectorul și raportul Android original.

Depozitul compact partajează resursele temei între șabloanele componentelor și restaurează HTML-ul original octet cu octet. Dosarele noi păstrează dovezile de invocare sub `reports/component/`, într-un depozit comun. Dosarele istorice păstrează arhivele `invocation-originals.tar.gz` și `invocation-inherited.tar.gz` declarate în manifeste. [Stocare și recuperare](../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence) · [Măsurarea spațiului pentru 0.36.0](qualification/component-report-storage-0360.json)

Recuperarea componentelor publică raportul acceptat și recipisele de recuperare. Încercările intermediare rămân în zona temporară externă. [Dovezi de recuperare](../docs/testing/reporting/ATF_Handoff.md#component-release-recovery)

## Adoptarea bibliotecilor

[Adoptarea Reporting](reporting-adoption/README.md) păstrează verificarea pachetului folosit de Whist, cu sursa și hash-urile originale.

[Adoptarea Governance Kit](governance-legend-adoption/README.md) păstrează verificarea legendelor și identitatea pachetului g20.

## Rapoarte CI

[Fluxul de componente](../.github/workflows/whist-components.yml) păstrează împreună raportul Extent și recipisa rulării în `artifacts/runs`.

[Controlul comun pentru rapoarte](../.github/workflows/report-artifacts.yml) verifică destinațiile din [profilul proiectului](../config/atf-report-artifacts.json).
