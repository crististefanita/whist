# Release catalog

## Overview

The catalog tracks the current Android edition and its immediate predecessor. A release is published only after its APK, source-bound evidence and diff-selected qualification pass the RAG process.

The [Web test dossier](WEB/README.md) has its own reports, publication snapshot and qualification scope.

## Current version

[0.30.3 — Android release](0.30.3/README.md) is published; the APK download and checksum passed complete verification.

## Previous version

[0.30.2 — Android release and evidence](0.30.2/README.md) is the immediately preceding published edition.

## Available versions

| Version | State | Dossier |
|---|---|---|
| 0.30.3 | Published; APK and checksum verified | [APK and evidence](0.30.3/README.md) |
| 0.30.2 | Previous published edition | [APK and evidence](0.30.2/README.md) |

## Publication and verification

Preparation, qualification and publication follow the [RAG process](../docs/testing/ATF_ReleaseQualification.md) and [Android guide](../docs/platform/ATF_AndroidDelivery.md). Technical details and checksums belong in each edition's manifest.

## Reading the audit

| What to verify | Evidence for the current Android release |
|---|---|
| Download and identity | [Signed APK and release notes](0.30.3/README.md) · [SHA-256](0.30.3/WhistLab-0.30.3.apk.sha256) · [Download receipt](0.30.3/reports/distribution-verification.json) · [Release manifest](0.30.3/release-validation.json) |
| Component behavior | [Component collection table](0.30.3/reports/README.md#component-collections) records the route, invocation count and Extent report for each suite. |
| Actual Android interaction | [Profile recovery](https://github.com/crististefanita/whist/blob/6d0e9f84466807bded895d9b16e0864a106cd54b/release/0.30.1/reports/README.md) · [Seven signed flows](https://github.com/crististefanita/whist/blob/7abc74d8dc66aac7c2a7dfeb9f27243abc9ebaaf/release/0.30.0/reports/README.md). |
| What qualified the release | [Full audit index](0.30.3/reports/README.md) · [RAG plan](0.30.3/reports/qualification-plan.json) · [Source input manifest](0.30.3/reports/apk-inputs.json) |

The [test strategy](../docs/testing/README.md) applies to every edition. This dossier records the signed build and its admitted evidence. Later source checks have their own execution receipts.

[Offline audit of a retained release](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifies the archived dossier and resolves a named Android flow to its original selector and report.

## Library adoption

[Reporting adoption](reporting-adoption/README.md) retains the verification of the package Whist consumes, with its original source and digests.

## CI reports

The [component workflow](../.github/workflows/whist-components.yml) retains the Extent report and its execution receipt together in `artifacts/runs`.

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).
