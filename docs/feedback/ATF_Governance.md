# Governance feedback

## Overview

Track open work on distribution. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native download and rejection checks | P2 | Qualify the public checksum and APK through DownloadManager. Complete the exact-APK loopback control, then verify HTTP 404, a short APK, a digest mismatch, signer rejection and timeout in Extent. | [Native transfer receipt](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Host controls](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)
