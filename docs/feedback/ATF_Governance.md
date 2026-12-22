# Governance feedback

## Overview

Track the remaining distribution acceptance. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native transfer | P2 | Replace the operator-managed launch with a versioned opt-in adapter. It reads the candidate identity and uses its own Android permissions. Qualify one actual Android transfer. | [Android transfer contract](../platform/ATF_AndroidDelivery.md#separating-access-from-android-transfer) |

- **Native adapter controls.** Exercise the Android path with separate access and transfer results. Check HTTP 404, truncation, wrong SHA-256 or CRC, absent or mismatched certificates and timeouts.
- **Native evidence and cleanup.** Retain original comparisons, causes, durations and sources in Extent. Keep signed redirect URLs out of the evidence and remove only resources owned by the run.

[Host verification](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) covers the exact published Whist APK, the request deadline before response headers and the signer comparison. The Android transfer and its device-side controls remain open.

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)
