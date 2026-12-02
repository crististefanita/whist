# Static analysis and reviewed code quality

## Overview

Native analyzers supply source-level and bytecode observations. Governance protects their identities, input scope and evidence integrity; an analyzer finding is a review candidate, not an executed test or an automatic defect verdict.

## Tools and responsibilities

| Tool | Maintained contract | Evidence boundary |
|---|---|---|
| Checkstyle | Plugin 3.6.0, engine 14.5.0; eight explicit checks, production and tests | Wildcard, redundant and unused imports; multiple statements, braces, empty statements, fall-through and equals/hashCode pairing. |
| PMD | Plugin 3.28.0; best practices, design, error-prone code, multithreading and performance | Source observations retain rule, location and explanation. The unconfigured coupling default is replaced with the same rule configured for quality helpers. |
| CPD | The pinned PMD plugin; 100 tokens, identifiers and literals retained | Duplication locations require review: independent algorithms, test oracles and fixtures may intentionally repeat code. |
| SpotBugs | Plugin 4.10.5.0; Max effort, Low threshold, production and test bytecode | Class-resolution and processing failures make the analysis incomplete. |
| ArchUnit | 1.5.1, test scope only | Compiled Maven production outputs follow the same forbidden dependency namespaces as source governance; a real invalid and repaired fixture protects the rule. |

The [parent profile](../../pom.xml) declares the native producers. [Policy admission](../../atf-tests/src/main/java/atf/tests/quality/StaticQualityPolicy.java) rejects changed versions, missing test scope, suppressed processing errors and unreviewed exclusions. Ordinary governance checks this contract; report generation is explicitly selected.

## From source to repair

```mermaid
flowchart LR
    SOURCE["Frozen source inventory"] -->|compiles once| JVM["Owned bytecode"]
    SOURCE -->|analyzes| TOOLS["Checkstyle / PMD / CPD"]
    JVM -->|analyzes| BUGS["SpotBugs / ArchUnit"]
    TOOLS -->|preserves| REPORT["Original native reports"]
    BUGS -->|preserves| REPORT
    REPORT -->|grounds| REVIEW["Review and bounded repair"]
    REVIEW -->|verifies| TEST["Affected unit/component cases"]
```

<details>
<summary>Legend — observations and executed tests</summary>

- Native XML remains the original analyzer evidence, with invocation, input identities and processing diagnostics.
- Components exercise invalid and repaired contracts in Extent without screenshots; unit matrices remain outside Extent.
- A repair requires a relevant regression and a new observation for the changed source; earlier results keep their original identity.
- Counts and priorities inform review; they are not a quality percentage or a substitute for understanding the code.

</details>

## Scope and limits

- The maintained audit compiles and analyzes Maven production/test sources, including engine, AI and browser roots explicitly bridged by build-helper.
- The adapter records original paths and Maven main/test roles without changing canonical source ownership; ArchUnit inspects compiled production outputs.
- The broader Java source governor checks every declared Maven and Gradle root.
- Standalone Gradle artifacts and unbridged game-test, presentation and Android source sets require a separate scope extension. [Open scope](../feedback/ATF_Governance.md#native-static-analysis)
- Missing or stale reports, foreign files, mismatched inventories, missing classes and producer failures make analysis incomplete.
- Complete execution can retain findings. A reviewed defect or justified pattern retains its native rule, location, rationale and responsible owner.
- Blanket suppression, silent exclusions and deleted independent expectations are not repairs.

## Isolated audit command

Use PowerShell 7, JDK 21, Maven and Git. Choose a new external run directory and an external Maven repository dedicated to cooperating quality runs. Paths are caller configuration, not project constants.

```powershell
.\scripts\run-code-quality.ps1 -RunRoot $auditRun -MavenRepository $qualityCache
```

- The [launcher](../../scripts/run-code-quality.ps1) snapshots source inputs without private signing material, compiles once, runs focused quality components and generates native reports.
- The [process adapter](../../scripts/AtfCodeQualityProcess.ps1) owns each Maven JVM, UTF-8 argument transport, external temporary files, logs, heap budget and deadline; it does not set global JVM injection variables.
- A cooperating cache lock prevents concurrent quality producers from replacing the same snapshot dependencies.

| Artifact | Interpretation |
|---|---|
| `source-inputs.json` | Exact frozen input paths and SHA-256 values, separate from generated output. |
| `quality-audit.json` | Source commit, declared scope, producer outcomes and native report hashes; incomplete execution remains explicit. |
| Per-phase invocation and logs | Exact goals, heap, deadline, exit code and elapsed duration. |
| `native/` | Original per-module XML and independent admission; findings are not converted into JUnit cases. |
| `components/` | Extent evidence for executed quality-governance components. |

The native reader checks full Checkstyle and CPD file inventories, SpotBugs main/test bytecode and summary counts, processing diagnostics and source identity boundaries. PMD lists files with findings rather than clean inputs; its scope relies on the admitted configuration, frozen source inventory and completed producer. Tool/plugin versions and their resolved artifacts must be retained for review; a successful process with missing evidence is insufficient.

## Review and maintenance

1. Establish native execution and its exact source/input scope.
2. Prioritize correctness, resource ownership and concurrency before broad style changes.
3. Keep independent algorithm implementations and test expectations distinct when reviewing duplication.
4. Repair the smallest confirmed defect; preserve behavior with an independent component or unit oracle.
5. Rerun only affected tests and producers when their source, configuration and dependencies remain unchanged.
6. Promote stable rules to this guide and remove demonstrated completed feedback criteria.

[Governance index](README.md) · [Package responsibilities](ATF_Packages.md) · [Testing strategy](../testing/ATF_TestingGuide.md)
