# Governance feedback

## Overview

Track the remaining distribution acceptance. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native transfer qualification | P2 | Complete the Android APK transfer and verify its SHA-256, CRC and pinned signer. Exercise HTTP 404, truncation, bad integrity, signer failure and timeout, with the original causes, durations and sources retained in Extent. | [Native transfer receipt](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Host controls](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)
