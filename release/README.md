# Release catalog

## Overview

The catalog tracks the current Android edition and its immediate predecessor. A release is published only after its APK, source-bound evidence and diff-selected qualification pass the RAG process.

The [Web test dossier](WEB/README.md) has its own reports, publication snapshot and qualification scope.

## Current version

[0.28.0 — Android release](0.28.0/README.md) is published; the APK download and checksum passed complete verification.

## Previous version

[0.27.0 — Android release and evidence](0.27.0/README.md) is the immediately preceding published edition.

## Available versions

| Version | State | Dossier |
|---|---|---|
| 0.28.0 | Published; APK and checksum verified | [APK and evidence](0.28.0/README.md) |
| 0.27.0 | Previous published edition | [APK and evidence](0.27.0/README.md) |

## Publication and verification

Preparation, qualification and publication follow the [RAG process](../docs/testing/ATF_ReleaseQualification.md) and [Android guide](../docs/platform/ATF_AndroidDelivery.md). Technical details and checksums belong in each edition's manifest.

## Reading the audit

| What to verify | Evidence for the current Android release |
|---|---|
| Download and identity | [Signed APK and release notes](0.28.0/README.md) · [SHA-256](0.28.0/WhistLab-0.28.0.apk.sha256) · [Download receipt](0.28.0/reports/distribution-verification.json) · [Release manifest](0.28.0/release-validation.json) |
| Component behavior | [Component suite index](0.28.0/reports/component/README.md) links each Extent to its execution receipt. |
| Actual Android interaction | For 0.28.0, the source diff selected zero Android flows. The [0.27.0 Android E2E index](0.27.0/reports/e2e/README.md) keeps the previous edition’s flows, captures and original source provenance. |
| What qualified the release | [Full audit index](0.28.0/reports/README.md) · [RAG plan](0.28.0/reports/qualification-plan.json) · [Source input manifest](0.28.0/reports/apk-inputs.json) |

The [test strategy](../docs/testing/README.md) applies to every edition. This dossier records the signed build and its admitted evidence. Later source checks have their own execution receipts.

[Offline audit of a retained release](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifies the archived dossier and resolves a named Android flow to its original selector and report.
