# Gradle components and their audit

## Overview

Gradle separates isolated units, audited components and optional platform observations. Tests own their oracles; the test-only [audit bridge](../../../whist-lab-app/test-audit/README.md) captures evaluated comparisons and the reporting library produces canonical English Extent reports.

## Responsibilities and levels

| Owner | Primary selection | Boundary |
|---|---|---|
| Portable presentation | `:card-table-core:test` | Geometry, content, text roles, hand feedback and deterministic effects; no Android or browser startup. |
| Isolated units | `:card-table-core:unitTest` | Viewport thresholds, trump text fitting, normalization, immutable snapshots and invalid inputs; JUnit only, without Extent or reporting dependencies. |
| Android renderer | `:card-table-android:testDebugUnitTest` | Native adapter contracts and source ownership; real widgets require separate instrumentation. |
| Whist projections | Application component collections and browser contracts | Shared game content, setup, achievements and checkpoint codecs from `whist-presentation`. |
| Game engine | `:game-core:releaseRulesComponents` and `:game-core:test` | Release rule components check bilingual Help and documented rules and scoring. The broader component collection covers session and checkpoint collaboration. |
| Engine units | `:game-core:unitTest` | Immutable work metrics, snapshot ownership and score arithmetic. Uses JUnit without Extent. Concurrent scope isolation stays in `:game-core:test`. |
| Independent player | `:ai-lab:test` | Public observations, legal decisions and policy isolation. |
| Audit support | `:test-audit:test` | Capture lifecycle, original verdicts, parameter identities and publication. |

The Android project's physical directory remains `atf-card-table-ui`; its Gradle identity is `card-table-android`. Core owns portable classes and neutral test fixtures. Web depends on core; the launcher builds module JARs from complete source roots rather than maintaining individual shared-source lists.

- The [application catalog](../../../config/gradle-app-collections.properties) assigns each package to one primary collection: `testDebugCommandsComponents`, `testDebugBiddingComponents`, `testDebugHistoryComponents`, `testDebugDisplayComponents` or `testDebugAchievementsComponents`. The original `testDebugUnitTest` delegates to these tasks without executing a duplicate population.
- For a method retry, resolve its package in the catalog and pass `--tests Class.method` to that collection's task. The aggregate delegates to every collection even when its own invocation has a filter.

- The history owner includes both model tests and the complete `src/rasterTest` population; `historyRasterTest` delegates to that owner. One Extent receipt therefore covers the state and rendered JVM contracts without a second raster execution.

## Context capture

```mermaid
sequenceDiagram
    participant F as Fixture
    participant T as Test
    participant K as Audit bridge
    participant R as Reporting
    F->>T: Declared preconditions and actual inputs
    T->>K: Independently evaluated expected and actual values
    K-->>T: Original verdict
    T->>R: Captured context, comparisons and measured duration
    R-->>T: Canonical English HTML
```

<details>
<summary><strong>Legend — capture does not repeat the operation</strong></summary>

- Record constructor, save and command arguments before evaluation.
- Capture expected and actual values once, preserving the original exception and verdict.
- A fixture or mock supplies declared conditions; it cannot invent a platform execution.

</details>

`GradleInputs.created` returns the supplied value while recording its inputs. `GradleInputs.fixture` records relevant case data before comparison. Evaluated assertions retain complete structured bodies rather than replacing them with a PASS summary.

## Reporting profile

Audited component and governance tasks produce one canonical Extent each. Isolated `unitTest` tasks keep JUnit diagnostics and do not create Extent. Continuity and display matrices have no screenshots; a separate rendered observation may carry an explicitly identified raster or inline E2E capture.

JUnit output is a temporary independent population oracle. The verifier reconciles exact invocation identities and outcomes against HTML; temporary XML is not delivered as another final report. The standard Overview belongs to Reporting and is not replaced with a custom evidence gallery.

## Acceptance and retention

### Exhaustive matrices with bounded audit inputs

The [matrix ledger](../../../whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/matrix/ExhaustiveMatrixChecks.java) evaluates every expected/actual pair and aggregates passing comparisons by named invariant.

| Boundary | Required contract |
|---|---|
| Preconditions | Record axes, deterministic setup and the independently expected population. |
| Coverage | Compare the expected population with the evaluated count; reject an empty scan or a swallowed mismatch. |
| Failure | Fail immediately with the location and complete expected/actual values of the first mismatch. |
| Identity | Preserve invocation identities and qualified report bytes; changed inputs produce new evidence. |
| Size | Measure decoded input bodies and comparison counts separately from shared embedded HTML resources. |
| Levels | Units verify isolated calculations without Extent; components retain audited adapter contracts, independent oracles, coverage and negative cases. |

The [layer catalog](../../../config/gradle-audit-collections.properties) declares every executable owner.

| Boundary | Enforced responsibility |
|---|---|
| Unit source | A `unit` entry uses `src/unitTest` or the explicit unit task that excludes its classes from component execution. Syntax-tree inspection rejects audit/reporting imports or calls. |
| Component source | An audited class in `src/test` remains a component even when it checks a small model. |
| Pure policies | Viewport boundaries and trump glyph fitting belong to core units. |
| Collaboration | Whist components combine viewport policy, seat layout, bidding targets and hand reservation. |
| Migration | Preserve original axes and assertions; pass shared contracts and negative controls before retiring duplicates. Do not repeat pure policy matrices in APK and Web. |

RAG records each validated task independently before starting the next task. Reuse requires unchanged relevant production inputs, transitive dependencies, tests, resources, toolchain and selection. A failed case is rerun after correction; unrelated valid collections remain reusable. [Checkpoint and reuse](../execution/ATF_QualificationExecution.md#resume-validated-steps)

## Rules, policies and memory

The default `:game-core:test` publishes Extent once at worker shutdown. JUnit invocations and audit evidence accumulate until publication, then a separate verifier checks case identities and outcomes. Class checkpoints remain available in the selections that request them. [Complete Gradle qualification](../../../artifacts/qualification/game-core-660/README.md)

Full offline games and combinatorial rule checks belong to component collections with legal setups and the real engine. AI learning and reserved evaluation lots are opt-in; a policy metric is distinct from a legal-game oracle.

| Process | Declared resource contract |
|---|---|
| Test worker | One worker runs all selected invocations. The default uncheckpointed `:game-core:test` has a 1,024 MiB heap for its final Extent render. The shared default is 512 MiB. |
| Report verifier | An independent process reconciles original JUnit with HTML. The default uncheckpointed `:game-core:test` uses a 768 MiB verifier heap for its complete report. The shared default is 384 MiB. |
| Component matrix | Aggregate exhaustive comparisons and the first precise mismatch; do not emit millions of PASS rows. |

## Execution and limits

Use an external build/cache directory. `whist.auditOutput` selects the evidence location and `whist.auditSource` identifies the source context. Group affected tasks in one Gradle invocation and retain task-level checkpoints.

[Testing strategy](../README.md) · [Module × level matrix](../ATF_TestingStrategy.md#detailed-module--test-level-matrix) · [Shared table continuity](ATF_TableContinuity.md) · [Current Web suites](../../../artifacts/WEB/README.md)

<a id="bounded-matrix-inputs"></a>

## Bounded matrix inputs

Passing matrices aggregate comparisons by invariant.

- Preserve every original loop, case identity and independent oracle; assert the planned population independently.
- Freeze mutable fixture context before evaluation and publish it completely on the first mismatch.
- Record, fine-layout, animation and pixel matrices remain components, without product or rendered-fixture images; pixel checks still execute against their in-memory or file-round-tripped rasters.
- Isolated units retain JUnit diagnostics without Extent.
- Preserve numeric overload semantics using the original widened primitive type. Count matrix pairs and separately asserted invalid-input cases independently.
