# Governance feedback

## Overview

Track the remaining distribution acceptance. See the [governance guides](../governance/README.md) for the adopted controls.

## Download via browser

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Browser verification for releases that require sign-in. | Open the published version in a signed-in browser. Download the APK and its SHA-256 file, compare the received APK with the checksum, and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) · [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Active release dossier](../../artifacts/README.md)

## Native acceptance of distribution

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Native transfer evidence includes sources in Extent, but launching it still requires an operator-managed temporary operation. | Version a native adapter that reads candidate identity, owns its Android permissions and separates access from transfer. Inject 404, truncation, wrong hash or CRC, absent or mismatched certificates and timeouts. Keep original comparisons, causes and durations, omit signed redirects, and remove only owned resources. Qualify one native transfer for delivery. |

[Android transfer evidence](../platform/ATF_AndroidDelivery.md#separating-access-from-android-transfer)
