# Qualification of local testing infrastructure

## Overview

Qualify Android-adapter concurrency, disposable-profile readiness and the remaining RAG cost observations.

## Test kit concurrency

[Shared support](../../lib/README.TestKit.md#purpose-and-integration) owns generic primitives and controlled tests. The consumer retains Android-adapter acceptance; transferring code does not qualify concurrency or close that criterion.

## Stability of process verification

### Disposable Android profile readiness

Controlled components qualify interruption and identity checks. Native profile acceptance remains open under the [release qualification contract](../testing/execution/ATF_QualificationExecution.md#disposable-user-recovery).

The [Display launcher](../../scripts/run-whist-responsive-sanity.ps1) needs to stage the `card-table-names` Java sources for `-ComponentsOnly`. Close this when the standard launcher compiles `PlayerNames` and publishes the Display suite. The suite passed in a separate offline Maven run with complete sources.

## RAG cost rating

Measure the remaining costs using the [shared Maven cache setup](../../scripts/README.md#preconditions-after-entry).

| Step | Remaining criterion |
|---|---|
| Android | Measure lease waiting, profile preparation, transport and scenario execution separately. Correlate the active window to attribute interference from another game correctly. [Android acceptance](platform/ATF_Android.md) |
| Reports | Measure live catalog checks and report handoff separately during rotation. [Reporting register](ATF_Reporting.md) |
