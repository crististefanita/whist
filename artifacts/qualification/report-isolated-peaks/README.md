# Isolated Extent rendering and navigation

## Overview

The same fixed input runs in fresh JVMs with one terminal publication or three intermediate full-document writes followed by the same publication. A fresh offline Chromium process opens the standalone HTML and performs the navigation separately.

## Evidence

The fixture includes 12 invocation owners and 2,304 full values of 4,096 characters each. All 12 comparisons, including a deliberate mismatch, and all values are checked after navigation.

Each arm ran 3 times. Values are medians of sampled peaks. Chromium measures the dedicated browser tree from a blank tab through local file loading and opening three invocation cards.

| Measurement | Terminal publication only | Three intermediate writes and terminal publication |
|---|---:|---:|
| JVM heap used | 957.5 MiB | 204.1 MiB |
| JVM process working set | 1,032.2 MiB | 319.4 MiB |
| Chromium tree working set | 389.1 MiB | 391.7 MiB |
| Intermediate staging written per run | 0 MB | 18.52 MB |

Both arms preserved the same visible owners, verdicts and full values offline. Terminal-only publication avoids three intermediate full-document writes and has a higher sampled publisher peak in this profile.

Browser working-set ranges overlap. The largest interval between Windows samples was 1.116 s.

The two production Gradle profiles have their own measurements. [Production report qualification](../report-production-peaks/README.md)

- [Qualification receipt](evidence/qualification.json)
- [Reporting resource contract](../../../docs/testing/reporting/ATF_Presentation.md#consumer-resource-envelope)
