# Governance feedback

## Overview

Track open work on distribution. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native download and rejection checks | P2 | Verify the pinned signer on the APK delivered by DownloadManager. Exercise HTTP 404, truncation, integrity mismatch, signer failure and timeout, with the original causes retained in Extent. | [Native transfer receipt](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Host controls](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)
