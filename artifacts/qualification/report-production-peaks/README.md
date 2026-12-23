# Extent peaks in production Gradle reports

## Overview

The pinned Extent library was measured in two offline Gradle test profiles. Each pair used the same tests and compared a flush after each class with publication at close through the existing bridge option `atf.gradle.audit.finalReportOnly`.

## Measured profiles

The arrows show periodic publication followed by terminal-only publication. Each mode kept the final rendering at close.

| Gradle profile | Tests per mode | Interim flush calls | Sampled JVM render peak (MiB) | Chromium navigation working-set peak (MiB) |
|---|---:|---:|---:|---:|
| `:ai-lab:test` | 11 | 1 → 0 | 43.3 → 43.1 | 310.6 → 419.9 |
| `:game-core:test` | 51 | 6 → 0 | 197.5 → 180.6 | 870.3 → 866.7 |

- Independent inspection matched JUnit identities and outcomes. Core audit values matched exactly. The AI check verified loader identity inside each worker and compared the declared set by membership, with both raw reports retained.
- Report render and browser navigation peaks are process samples from one pair per profile. Interim complete HTML was observed through staging, and the receipt gives the exact public flush count separately from filesystem event samples.
- Fresh offline Chromium processes opened the same owned observations in both variants. The core close peak rose from 150.6 to 180.6 MiB, even though its sampled render peak fell.
- These measurements cover the two declared component workloads. The separate qualification with embedded PNGs retains its own input and measurements.

## Gradle startup

- The Windows runs reused Gradle 9.6.1 and the existing dependency cache offline. The read-only probe opened all 341 distribution JARs.
- A single public Gradle Tooling API connection ran both modes sequentially in the installed distribution. The test workers and report directories were fresh for each mode.

- [Qualification receipt](evidence/qualification.json)
- [Report resource contract](../../../docs/testing/reporting/ATF_Presentation.md#consumer-resource-envelope)
- [Separate inline-PNG qualification](../report-isolated-peaks/README.md)
