# Release catalog

## Overview

`artifacts/` is the project's delivery and evidence catalog. The Android dossiers cover the current edition and its immediate predecessor. Publication requires a signed APK and source-bound evidence admitted by RAG.

- [Web test dossier](WEB/README.md) holds Web reports and the publication snapshot.
- [Qualification evidence](qualification/README.md) holds retained checks that belong outside an individual Android or Web dossier.

## Current version

[0.39.0 — Android release](0.39.0/README.md) is published. The APK and checksum passed download verification.

## Previous version

[0.38.0 — Android release and evidence](0.38.0/README.md) is the immediately preceding published edition.

[Archived 0.37.0 dossier](https://github.com/crististefanita/whist/blob/a7841dfab8db8acc90aef846809abe2a51c52516/artifacts/0.37.0/README.md)

[Archived 0.36.1 dossier](https://github.com/crististefanita/whist/blob/8eea49489634c5278ea07ca447424f5b52db2215/artifacts/0.36.1/README.md)

[Archived 0.36.0 dossier](https://github.com/crististefanita/whist/blob/a956783f8874b5e174a1fdce5e360130b03ee3b8/artifacts/0.36.0/README.md)

[Archived 0.33.8 dossier](https://github.com/crististefanita/whist/blob/3643840fc6e3bd0800ef25f89e3ae29500758c78/artifacts/0.33.8/README.md)

[Archived 0.35.1 dossier](https://github.com/crististefanita/whist/blob/fc12655851de4a33545e954f024dfcb7e889ae53/artifacts/0.35.1/README.md)

[Archived 0.34.0 dossier](https://github.com/crististefanita/whist/blob/f509e3cd72d2aeffb8bec43df4c08250e22d6594/artifacts/0.34.0/README.md)

[Archived 0.35.0 dossier](https://github.com/crististefanita/whist/blob/a1406843478c8f58e7527c26473ca7af1ce9aafe/artifacts/0.35.0/README.md)

## Available versions

| Version | State | Dossier |
|---|---|---|
| 0.39.0 | Published, with APK and checksum verified | [APK and evidence](0.39.0/README.md) |
| 0.38.0 | Previous published edition | [APK and evidence](0.38.0/README.md) |

## Publication and verification

Preparation, qualification and publication follow the [RAG process](../docs/testing/ATF_ReleaseQualification.md) and [Android guide](../docs/platform/ATF_AndroidDelivery.md). Technical details and checksums belong in each edition's manifest.

## Reading the audit

| What to verify | Evidence for the current Android release |
|---|---|
| Download and identity | [Signed APK and release notes](0.39.0/README.md) · [SHA-256](0.39.0/WhistLab-0.39.0.apk.sha256) · [TEST · authenticated download verified](0.39.0/reports/distribution-verification.json) · [Release manifest](0.39.0/release-validation.json) |
| Component behavior | [Component collection table](0.39.0/reports/README.md#component-collections) records the route, invocation count and Extent report for each suite. |
| Actual Android interaction | [Verified flows](0.39.0/reports/README.md#signed-android-flows) · [APK–Chrome compact](qualification/web-compact-android/README.md#compact-three-seat-0380) |
| What qualified the release | [Full audit index](0.39.0/reports/README.md) · [RAG plan](0.39.0/reports/qualification-plan.json) · [Source input manifest](0.39.0/reports/apk-inputs.json) |

The [test strategy](../docs/testing/README.md) applies to every edition. This dossier records the signed build and its admitted evidence. Later source checks have their own execution receipts.

[Offline audit on `origin/main`](../docs/platform/ATF_ReleaseRetention.md#offline-retained-release-audit) verifies the retained dossier shared by both editions and opens the original Android selector and report.

The compact store shares theme assets across component templates and restores the original HTML byte for byte. New dossiers keep invocation evidence under `reports/component/` in a shared body store. Historical dossiers retain the `invocation-originals.tar.gz` and `invocation-inherited.tar.gz` named by their manifests. [Storage and recovery](../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence) · [Storage measurement for 0.36.0](qualification/component-report-storage-0360.json)

Component recovery publishes the accepted report and its recovery receipts. Intermediate attempts stay in external staging. [Recovery evidence](../docs/testing/reporting/ATF_Handoff.md#component-release-recovery)

## Library adoption

[Reporting adoption](reporting-adoption/README.md) retains the verification of the package Whist consumes, with its original source and digests.

[Governance Kit adoption](governance-legend-adoption/README.md) preserves the legend verification and g20 package identity.

## CI reports

The [component workflow](../.github/workflows/whist-components.yml) retains the Extent report and its execution receipt together in `artifacts/runs`.

The [shared report storage check](../.github/workflows/report-artifacts.yml) verifies the destinations in the [project profile](../config/atf-report-artifacts.json).
