# Dovezi de calificare

## Pe scurt

Dosarele păstrează observații punctuale despre Android, Web, joc și RAG, de-a lungul versiunilor. Pentru o versiune semnată sau pentru dosarul de test Web, porniți din [catalogul artefactelor](../README.md).

## Alegerea unui dosar

| Arie | Puncte de acces |
|---|---|
| Interacțiune Android | [Istoricul punctajului](android-full-history-resume/README.md) · [Colectarea levatei](collection-interruption/README.md) · [Recuperarea stocării](android-storage-recovery/README.md) |
| Reguli și strategie Whist | [Regresia motorului](whist-engine-regression/README.md) · [Calibrarea nivelului Greu](hard-four-card-calibration/README.md) |
| Web și prezentare comună | [Acceptanța Whist Web](whist-web-acceptance/README.md) · [Istoricul scorului pe APK și Chrome](../../docs/game/ATF_ScoreHistory.md#score-history-verification) · [Consumatorii bibliotecii mesei](card-table-consumer-adoption/README.md) |
| Fluxul de publicare și raportare | [Recuperarea publicării](whist-release-recovery/README.md) · [Recuperarea consumatorului de rapoarte](report-consumer-recovery/README.md) · [Calificarea locală Android 0.38.0 și verdictul RAG](release-rag-0380.json) |
| Verificări de distribuție | [Distribuția nativă a APK-ului](../../docs/platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Auditul descărcării în browser](browser-download-audit/evidence/qualification.json) |

<a id="reporting-png-conversion"></a>

### Calificarea conversiei PNG

Comparația a trecut 28/28 înainte și 27/27 după mutarea verificării conversiei PNG în suita unitară. [Măsurarea publicată](https://github.com/crististefanita/whist/blob/4be5ad30cc5111acce733fe3b33644b606aa38d5/artifacts/0.37.0/reports/diagnostics/reporting-shift-left.json)

## Căi istorice

- Dosarele active folosesc `artifacts/qualification/<dosar>/`. Registrul care urmărește acceptanța trimite la commitul care păstrează recipisele și capturile dosarului arhivat.
- Deschideți o cale originală `release/<dosar>/` din commitul indicat de recipisă. Inventarele versiunilor semnate păstrează căile sursă înregistrate.
