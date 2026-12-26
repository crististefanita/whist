# Governance feedback

## Overview

Track open work on distribution and release evidence. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native transfer qualification | P2 | Complete the Android APK transfer and verify its SHA-256, CRC and pinned signer. Exercise HTTP 404, truncation, bad integrity, signer failure and timeout, with the original causes, durations and sources retained in Extent. | [Native transfer receipt](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Host controls](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)

## Release evidence footprint

<a id="release-evidence-footprint"></a>

- Measure the tracked catalog and the Git pack separately. Record the payload difference for the same release scope.
- Keep the signed APK, checksum, release and source receipts, admitted component results and required native proof. Link retired qualification evidence to its immutable commit and keep intermediate reports in the external RAG workspace.
- Record the exact comparison as a compact result when testing mutations of synthetic reports. Keep original Android captures with their admitted scenarios.
- Move pure checks to the unit suite once normal qualification executes the same assertions and keeps their results. Retain component evidence for Android, files and publication boundaries.
- Close after RAG rebuilds a signed APK with a smaller retained payload that passes offline restoration.

[Retention contract](../platform/ATF_ReleaseRetention.md) · [Test strategy](../testing/README.md)
