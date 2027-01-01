# Qualification evidence

## Overview

These dossiers retain scoped Android, Web, game and RAG observations across versions. Follow the [artifact catalog](../README.md) for a specific signed release or the Web test dossier.

## Find a dossier

| Area | Entry points |
|---|---|
| Android interaction | [Score history](android-full-history-resume/README.md) · [Trick collection](collection-interruption/README.md) · [Storage recovery](android-storage-recovery/README.md) |
| Whist rules and strategy | [Engine regression](whist-engine-regression/README.md) · [Hard calibration](hard-four-card-calibration/README.md) |
| Web and shared presentation | [Whist Web acceptance](whist-web-acceptance/README.md) · [APK and Chrome score history](../../docs/game/ATF_ScoreHistory.md#score-history-verification) · [Card table consumers](card-table-consumer-adoption/README.md) |
| Release and reporting workflow | [Release recovery](whist-release-recovery/README.md) · [Report consumer recovery](report-consumer-recovery/README.md) · [Local Android 0.38.0 qualification and RAG verdict](release-rag-0380.json) |
| Delivery checks | [Native APK distribution](../../docs/platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Browser download audit](browser-download-audit/evidence/qualification.json) |

<a id="reporting-png-conversion"></a>

### PNG conversion qualification

The comparison passed 28/28 before and 27/27 after moving PNG conversion coverage to the unit suite. [Published measurement](https://github.com/crististefanita/whist/blob/4be5ad30cc5111acce733fe3b33644b606aa38d5/artifacts/0.37.0/reports/diagnostics/reporting-shift-left.json)

## Historical paths

- Active dossiers use `artifacts/qualification/<dossier>/`. An archived dossier is linked from its owning acceptance record at the commit that preserves its receipts and captures.
- Resolve an original `release/<dossier>/` path from the commit named by its receipt. Signed release inventories retain their recorded source paths.
