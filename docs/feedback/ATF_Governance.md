# Governance feedback

## Overview

Track open work on distribution and release evidence. See the [governance guides](../governance/README.md) for the adopted controls.

## Distribution acceptance

| Boundary | Priority | Closure criterion | Owner and evidence |
| --- | --- | --- | --- |
| <a id="download-via-browser"></a>Browser download requiring sign-in | P2 | Open a release that requires sign-in. In an authenticated browser, download the APK and SHA-256 file, verify the bytes and open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. | [Browser qualification](../platform/ATF_AndroidDelivery.md#browser-download-qualification) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) |
| <a id="native-acceptance-of-distribution"></a>Native signer and rejection checks | P2 | Verify the pinned signer through PackageManager on Android. Exercise HTTP 404, truncation, integrity mismatch, signer failure and timeout, with the original causes retained in Extent. | [Native transfer receipt](../platform/ATF_AndroidDelivery.md#whist-distribution-native-evidence) · [Host controls](../platform/ATF_AndroidDelivery.md#whist-distribution-host-evidence) |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Active release dossier](../../artifacts/README.md)

## Release evidence footprint

<a id="release-evidence-footprint"></a>

- **Completed in 0.35.1.** Normal qualification passed all eight `GameEvidenceBodies` unit cases, including seven moved from the component suite. 86 → 80 component invocations. The canonical HTML report is 93,930 bytes smaller and the component execution receipt is 1,828 bytes smaller. [Published measurement](../../artifacts/0.35.1/reports/rpt04-measurement.json)
- **Next.** Move the deterministic `ReportTextValueMatcher` cases for complete values, JSON whitespace, HTML entities and rejected partial matches into the unit suite. Keep the same assertions in normal qualification and compare equivalent runs.
- **Component coverage.** Keep cases that exercise file I/O, processes, publication and Android in their component suites. Keep admitted Android captures with their scenarios. Record precise comparisons for synthetic report mutations without retaining full fixtures.
- Close the next slice once normal qualification executes the moved assertions and the compact signed dossier restores and verifies offline. Measure the retained catalog and the Git pack separately.

[Retention contract](../platform/ATF_ReleaseRetention.md) · [Test strategy](../testing/README.md)
