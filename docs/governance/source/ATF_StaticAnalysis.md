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
| ArchUnit | 1.5.1 | Compiled production classes follow the same namespace boundaries as source governance. A real compiled regression protects the rule. |

The [parent profile](../../../pom.xml) declares the native producers. [Policy admission](../../../atf-tests/src/main/java/atf/tests/quality/StaticQualityPolicy.java) rejects changed versions, missing test scope, suppressed processing errors and unreviewed exclusions. Ordinary governance checks this contract; report generation is explicitly selected.

## Shared decoder and Whist policy

The selected Governance Kit decodes native analyzer schemas, versions, producer errors, finding locations and duplicate occurrences. Whist retains its reviewed enrollment and presentation rules.

- Checkstyle and CPD must include exactly the admitted source inventory; SpotBugs must include exactly the declared bytecode roots.
- SpotBugs keeps its class-level location with line zero. CPD retains each original occurrence and the 100-token minimum.
- Local diagnostics retain the `QUALITY-*` identity and owner guide. Findings remain observations; incomplete producers cannot qualify analysis.

Local implementations still validate Maven build-helper eligibility and decode the Gradle compiler inventory. They reuse shared secure XML, source inventory and canonical path admission; project source-set mappings remain Whist policy.

### Verify the shared rule configuration

The Governance Kit tools bundle supplies the Checkstyle and PMD rules.

- Whist uses `atf.tests.quality` as its PMD package.
- The check reports the file and first differing line in `config/quality`. Review the difference before running either analyzer.

<details>
<summary><strong>Check the profile from the Whist project root</strong></summary>

Verify `atf-governance-kit-1.0.0-g2-t4-tools.zip` against SHA-256 `1d5bd6d084ecccc89728392f58061c895123a89d5ea63be3b8b9cc1d5839bb25`. Extract it to an external directory and set `ATF_GOVERNANCE_TOOLKIT` to that directory.

```powershell
node (Join-Path $env:ATF_GOVERNANCE_TOOLKIT 'tools/quality/rulesets.mjs') check config/quality atf.tests.quality
```

The qualification control changed only the PMD package. The comparator identified `pmd.xml` and accepted the restored configuration.

</details>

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
<summary><strong>Legend — observations and executed tests</strong></summary>

- Native XML remains the original analyzer evidence, with invocation, input identities and processing diagnostics.
- Components exercise invalid and repaired contracts in Extent without screenshots; unit matrices remain outside Extent.
- A repair requires a relevant regression and a new observation for the changed source; earlier results keep their original identity.
- Counts and priorities inform review; they are not a quality percentage or a substitute for understanding the code.

</details>

## Scope and limits

- The maintained audit compiles and analyzes Maven production/test sources, including engine, AI and browser roots explicitly bridged by build-helper.
- The adapter records original paths and Maven main/test roles without changing canonical source ownership; ArchUnit inspects compiled production outputs.
- The broader Java source governor checks every declared Maven and Gradle root.
- The Gradle adapter admits JVM main, test, fixture and custom source sets. It inventories Android production variants, local tests, instrumented test classes and host raster classes from their compile tasks. Browser Playwright contracts are compiled by the Maven bridge.
- Android debug and release have separate bytecode scopes where they compile the same class name. SpotBugs keeps Android compiler dependencies first, then appends the selected JDK runtime and records its provider and module-image hashes.
- The Gradle inventory records authored Java, generated compiler inputs and class directories with their task identity. Standalone TeaVM entry points keep their own build perimeter.
- Missing or stale reports, foreign files, mismatched inventories, missing classes and producer failures make analysis incomplete.
- Complete execution can retain findings. A reviewed defect or justified pattern retains its native rule, location, rationale and responsible owner.
- Blanket suppression, silent exclusions and deleted independent expectations are not repairs.

## Isolated audit command

Use PowerShell 7, JDK 21, Maven and Git. Choose a new external run directory and an external Maven repository dedicated to cooperating quality runs. Paths are caller configuration, not project constants.

<details>
<summary><strong>Run the isolated Maven audit</strong></summary>

```powershell
.\scripts\run-code-quality.ps1 -RunRoot $auditRun -MavenRepository $qualityCache
```

</details>

- The [launcher](../../../scripts/run-code-quality.ps1) snapshots source inputs without private signing material, compiles once, runs focused quality components and generates native reports.
- The [process adapter](../../../scripts/AtfCodeQualityProcess.ps1) owns each Maven JVM, UTF-8 argument transport, external temporary files, logs, heap budget and deadline; it does not set global JVM injection variables.
- A cooperating cache lock prevents concurrent quality producers from replacing the same snapshot dependencies.

| Artifact | Interpretation |
|---|---|
| `source-inputs.json` | Exact frozen input paths and SHA-256 values, separate from generated output. |
| `quality-audit.json` | Source commit, declared scope, producer outcomes and native report hashes; incomplete execution remains explicit. |
| Per-phase invocation and logs | Exact goals, heap, deadline, exit code and elapsed duration. |
| `native/` | Original per-module XML and independent admission; findings are not converted into JUnit cases. |
| `components/` | Extent evidence for executed quality-governance components. |

The native reader checks full Checkstyle and CPD file inventories, SpotBugs main/test bytecode and summary counts, processing diagnostics and source identity boundaries. PMD lists files with findings rather than clean inputs; its scope relies on the admitted configuration, frozen source inventory and completed producer. Tool/plugin versions and their resolved artifacts must be retained for review; a successful process with missing evidence is insufficient.

## Gradle audit without a device

Configure the Android SDK for the declared platform, an external Gradle user home and a Maven cache containing the pinned Java reader dependencies. Use a new external run directory.

<details>
<summary><strong>Run the Gradle audit without a device</strong></summary>

```powershell
.\scripts\run-gradle-code-quality.ps1 -RunRoot $auditRun -GradleUserHome $gradleCache -MavenRepository $qualityCache -AndroidSdk $androidSdk
```

</details>

- The [Gradle launcher](../../../scripts/run-gradle-code-quality.ps1) freezes the same source inventory and compiles owned tasks with the pinned wrapper.
- The task graph admits compilation and its prerequisites. It rejects test execution, APK packaging, installation and signing.
- The compiler inventory, tool classpath, native XML and admission receipts remain beside the run metadata. Keep the report bytes with their source, bytecode and dependency identities.
- Set the bounded per-process limit with `-PhaseTimeoutSeconds`. Allow extra time for a cold Gradle bootstrap and compile on constrained workers.
- Use [test coverage](../ATF_TestCoverage.md) to review which test layer executes a decision and which assertions protect it.

## Review and maintenance

1. Establish native execution and its exact source/input scope.
2. Prioritize correctness, resource ownership and concurrency before broad style changes.
3. Keep independent algorithm implementations and test expectations distinct when reviewing duplication.
4. Repair the smallest confirmed defect. Test immutable snapshots and caller ownership at unit level. Keep cross-thread isolation, fixture replays and fragment reconstruction in components.
5. Compare the original and repaired native XML using the same tool version and equivalent source and compilation scopes. Record the cases that justify retained observations.
6. Reuse earlier checks for unaffected source, configuration and dependencies.
7. Promote stable rules to this guide and remove demonstrated completed feedback criteria.

[Governance index](../README.md) · [Package responsibilities](ATF_Packages.md) · [Testing strategy](../../testing/ATF_TestingGuide.md)
