# Project launchers

## Overview

- [Test-change control proofs](run-component-suites.ps1) run the declared offline selection and bind the proof to its commit. [Control evidence contract](../docs/governance/ATF_TestChanges.md#proof-of-verified-control)

- [Test-change governance](run-atf-governance.ps1) takes an explicit Git review base. [Diff contract](../docs/governance/ATF_TestChanges.md#checking-the-git-diff) defines coverage, expiry and rejection rules.

- [JVM inventory](run-jvm-inventory.ps1) checks a selected checkout. [CLI contract](../docs/governance/README.md#jvm-inventory-via-cli) defines the scope, exceptions and exit codes.

- [Android E2E isolation](Invoke-AtfAndroidDisposableUser.ps1) creates, unlocks and removes a temporary secondary user under the active device lease. A durable ownership journal supports interrupted preparation and recovery; the original user's package state is checked before and after cleanup. [Signed-APK acceptance](../atf-test-android/src/test/java/atf/android/e2e/release/README.md) defines the data boundary and reporting.

- [Maven and Gradle component aggregation](run-component-suites.ps1) compiles in isolated staging and runs the primary Maven suites, application collections and shared-UI JVM suite. Selected Gradle tasks share one launch; each selection keeps its own Extent HTML and receipt. [Audit contract](../docs/testing/reporting/ATF_Audit.md#aggregation-of-components-on-live-source) defines inventory, rejection rules and the boundary with APK qualification.

- For incremental qualification, `-SourceRoot` identifies the pinned snapshot and `-Groups` selects groups; omitting it selects all groups. `-ReuseFrom` points to prior component evidence. The launcher runs only affected groups or groups without valid evidence. [Reuse rule](../docs/testing/execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence)

- [Release tools](../release-tools/README.md) owns portable RAG, signing-continuity, publication, download and local-release adapters. Shared game, Android and component launchers remain in this directory.
- [Shared-UI AAR export](export-card-table-ui.ps1) builds a missing version from module inputs and Gradle tooling. A repeated export verifies the existing package manifest and hashes.

This directory coordinates operations across modules: checks, application builds and explicitly enabled Android scenarios. Algorithms, validators and tool tests remain in their owning modules.

- Launchers locate the project from their script path and prepare isolated working copies.
- Component groups are admitted against the live catalogs before staging.
- Release payload bytes are staged only for groups that declare a release snapshot; every run retains the complete release hash inventory and verifies live release bytes before and after execution.
- Results stay in the configured external evidence directory.

## Reading a component rerun

Use `component-reuse.json` for every group’s decision and `timing.json` for the cost. `-Groups` limits execution. A successful scoped run carries the admitted originals for the other groups too.

| Decision | Read the evidence |
|---|---|
| `REUSE` | Follow the recorded origin to the original execution receipt, Extent report and declared recovery artifacts. |
| `RUN` | Read `affectedInputs` to identify the changed inputs that belong to this group. |
| `INVALID` | Read the recorded error and the prior evidence path. A missing original requires a fresh run for that group. |

Before passing a continuation to `-ReuseFrom`, check the originals for the groups you expect to carry forward. Keep their source and dependency identities with the report. [Evidence contract](../docs/testing/execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence) · [Remaining reuse criteria](../docs/testing/execution/ATF_CollectionExecution.md#reviewed-draft-correction)

On an identical candidate snapshot, combine `-ResumeFrom` with `-ReuseFrom` to recover failed invocations and fill groups absent from the attempt using the previous release. The plan marks that second source as `FALLBACK`. [Recovery decision](../docs/testing/execution/ATF_ReleaseEvidence.md#resume-with-the-published-baseline)

<a id="ops-02"></a>

## Independent AI score component

Use `-Groups whist-lab-app-ai` for the offline score case. With `-ReuseFrom`, read the AI row in `component-reuse.json`. The AI group uses one exact selector in `:ai-lab:test` and emits the Gradle Extent report and execution receipt.

| Measure | Where to read it |
|---|---|
| Evidence admission | `components.reuse-check` in `timing.json` |
| Gradle launches | `gradleBatch` in `source-component-run.json`. `null` means zero launches for the batch. |
| Compilation | `:ai-lab:compileJava` and its work status in the Gradle task timing. |

Run the producer from the repository root with `$artifacts` set to an absolute directory you control. Then pass the same directory to the component launcher with `-AiScoreArtifactRepository $artifacts`.

```powershell
& ./whist-lab-app/gradlew.bat -p ./whist-lab-app/algorithm-build --offline `
  -Pwhist.independentScoreComponent=true "-Pwhist.ai.artifactRepository=$artifacts" `
  -Pwhist.ai.produceScoreArtifact=true :ai-lab:sealIndependentScoreArtifact
```

The producer seals the versioned JAR and POM alongside `producer.json` and the original Extent report. The consumer verifies those hashes and runs the same exact case against the binary. An admitted continuation carries the earlier report without launching Gradle.

For an editorial continuation, keep `component-reuse.json` and `source-component-run.json` together. The reuse plan records the original digests and the aggregate shows whether Gradle launched.

## Responsibilities

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    RUN["Launcher"] -->|select| MODULE["Owning module"]
    MODULE -->|execute| CHECK["Verification"]
    CHECK -->|keep| OUT["External result"]
```

<details>
<summary><strong>Legend: coordination and implementation</strong></summary>

- A launcher selects modules, parameters and resources.
- The engine owns game rules, the laboratory owns offline evaluation, Android infrastructure owns device interaction, and the reporting consumer owns delivered evidence.

</details>

## Choice of entry

| Operation | Entry and contract |
|---|---|
| Rules and offline evaluation | [run-whist-collection.ps1](run-whist-collection.ps1), with [collections and prerequisites](../docs/testing/execution/ATF_Collections.md). |
| Controlled games and perspectives | [AI lab](../whist-lab-app/ai-lab/README.md), with launchers `run-offline-*`. |
| Project quality | [run-atf-governance.ps1](run-atf-governance.ps1), with an [explicit scope](../docs/governance/README.md). |
| Signed Android qualification | [run-whist-signed-e2e.ps1](run-whist-signed-e2e.ps1) checks evidence per group and prepares Maven before acquiring the device lease. [Resume and import](../docs/testing/execution/ATF_QualificationExecution.md#starting-and-resuming-a-game-on-the-signed-apk) |
| Device scenarios | [Android guide](../docs/testing/ATF_Android.md) and [display matrix](../docs/testing/reporting/ATF_Display.md). |

## Where the tools are

- [AI lab](../whist-lab-app/ai-lab/tools/README.md): corpus, models, diagnosis and qualification of policies.
- [Android infrastructure](../atf-test-android/tools/README.md): replay and handoff of captured Android data.
- [Reporting consumer](../atf-tests/tools/README.md): validation and selection of published entries.

Check PowerShell syntax separately from execution. A device scenario requires an identified application and an exclusive lease; documenting its command does not prove device execution.

## Preconditions after entry

The component launcher uses [suite-local JVM options](AtfComponentJvm.ps1).

- Maven compilation, classpath resolution and Java suites use temporary folders under the external qualification workspace. The launcher restores the caller's `TEMP` and `TMP` after each invocation.
- Maven fixtures receive the run dossier through `WHIST_EVIDENCE_ROOT` and an isolated `WHIST_FIXTURE_DIAGNOSTICS` subfolder. The Android API component selection also receives the configured API 36 SDK; it fails preflight if that platform is absent.
- `@TempDir` fixtures and framework files do not fall back to Windows user Temp. Remove inherited `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS` and `JDK_JAVA_OPTIONS` before launch; the diagnostic names a variable but never prints its value.
- Normal suites and single or batched test-change proofs share this profile. Child JVMs do not inherit suite properties.

| Entry point | Resources and data required | What checks execution |
|---|---|---|
| `run-whist-collection.ps1` | Selected JDK, Gradle wrapper and JVM cache; protocol, candidate and corpus when required by the collection. | Validates the collection and identities, prepares the copy and calls Gradle with `--offline`; reports the exit code separately. |
| `run-documentation-governance.ps1` | JDK 21, cached Jackson dependencies and pinned Governance Kit/Core JARs in `lib/`. | [Editorial checks](../docs/governance/ATF_Documentation.md#documentation-governance-cli) for selected files or the full inventory. |
| `run-atf-governance.ps1` | JDK, executable Maven, POM files and JAR/POM pairs. | Checks APKs before Maven and compares source and release inventories. Defaults to `AtfQualityGovernanceSuite`; `-GovernanceSuite AtfRagGovernanceSuite` runs the bounded offline RAG, launcher, report-integrity and publication collection. Maven and Surefire temporary files stay in the external qualification workspace. On Windows, configure a short, shallow `WHIST_QUALIFICATION_TEMP_ROOT` for nested JVM/JUnit/PowerShell fixtures. The RAG run must export one canonical Extent HTML plus a SHA-256 manifest and JUnit sidecars. Only these two selectors are accepted. [Snapshot contract](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) · [RAG collection](../docs/testing/execution/ATF_QualificationExecution.md#orchestration-and-the-langgraph-adoption-gate) |
| `run-offline-*` | Tools and parameters declared by each script; some entries require explicit local paths. | Executes the selected protocol; script existence does not prove tool availability. |
| Android flow | ADB configuration, identified APK, lease and verified data isolation. | [Infrastructure contract](../atf-test-android/README.md) separates transport, commands and observations. |

- JVM collections do not require an emulator connection.
- Set `WHIST_MAVEN_SHARED_CACHE` to the absolute path of a prepared dependency repository to use Maven's read-only repository tail. Prepare it once from a verified Maven cache with release JARs, POMs and repository metadata. Published `atf.api` dependencies can use the shared cache. Keep reactor snapshots, locks and temporary files in private storage. The repository root contains `atf-shared-cache.json` with `{"schemaVersion":1,"kind":"ATF_MAVEN_DEPENDENCIES"}`. Maven reads the shared dependencies offline and writes reactor artifacts to each run's private repository. RAG governance fingerprints the shared JARs and POMs before and after each run and rejects changes. Update the shared repository between runs. An explicit cache parameter takes precedence and an ordinary Maven cache still uses isolated copying.
- POM descriptors and JARs for several versions can coexist in the cache. Check the reactor classpath and the plugin dependency graph to identify which versions Maven uses. Update the version pinned by the owning dependency or plugin to the latest compatible release and qualify it offline.
- The root Maven POM owns the shared Gson, Jackson, JUnit Jupiter, and JaCoCo versions. Gradle reads the relevant versions from that POM in `test-audit` and `game-core`. Confirm the selected versions in the test classpaths and coverage report.
- The shared launcher capability contract resolves required tools before version probes, validates Java 17+, Maven and Node runtimes, and checks Gradle's HTTPS distribution URL and SHA-256-pinned wrapper inputs before workspace or Maven preparation. Its implementation is `AtfLauncherCapabilities.ps1`; the [qualification register](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) records the contract and limits.
- Each applicable run stores `launcher-capabilities.json` with the consumed helper hash and observed paths.
- Android ADB transport readiness remains a separate, lease-bound check; an executable existing does not prove a reachable or booted device.
- Android process tests cover refusal, timeout, bounded termination and preserved cleanup causes without an emulator.

## Identity of execution

[Collection launcher](run-whist-collection.ps1) validates the candidate base and reserves the evaluation. [Coordination feedback](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) tracks remaining precondition and diagnostic differences.

- [Candidate-base contract](../docs/testing/execution/ATF_Collections.md#full-identity-of-candidate-base) validates the complete inventory, hashes and final copy, with explicit identity migration. Criteria stay separate from results; shared configuration does not accumulate completed experiment identities.

- [Shared registry](../docs/learning/ATF_EvaluationRegistry.md) serializes reservations and prevents duplicate evaluations across processes. Diagnostic launchers record learning reuse; a learning run does not qualify a release automatically.

## Maven preparation and snapshot recovery

[Snapshot recovery](AtfComponentResume.ps1) validates the original source and release inventories and writes atomic checkpoints. [Maven admission](AtfComponentMaven.ps1) independently checks the preparation identity, compiled classes, dependency bytes and classpath.

The launcher can reuse compilation after an interrupted classpath step; an altered classpath rebuilds only that step, while changed classes or a foreign, malformed or missing receipt require preparation again. Neither helper runs a game or changes a report verdict.

- `AtfComponentSelection.ps1` resolves and validates component selectors before creating the run directory or staging source. The [governance register](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) records the contract and limits.
- Its receipt decision is checked against the staged suite, Gradle and ownership catalogs.
- A release-owning group receives the full retained release tree; other explicit groups omit those payload bytes while keeping the complete release manifest, catalog identity, live drift checks and artifact preflight.
- Legacy `atf-tests` and the default all-groups selection keep full release staging. Resume rechecks the saved mode and refuses a group that needs payload absent from its original workspace.

## Private signing inputs

- [One source policy](AtfSigningSourcePolicy.ps1) admits only public signing metadata and skips private local entries before hashing.
- [Copying](Copy-AtfSourceInputs.ps1) validates the complete manifest, canonical paths and link-free source and destination ancestors before writing.
- Private entries are refused even in an old manifest. The [signing guide](../release-tools/.atf-signing/README.md) defines the public allowlist and policy limits.

## Browser toolchain preflight

- [Browser capability checks](AtfBrowserToolchain.ps1) run before Whist catalog generation, module compilation or Pages dependency resolution.
- Java, javac and jar must resolve to applications and report Java 17 or newer.
- Pages verifies Maven with a bounded version probe before preparation; executable presence alone is insufficient.

| Boundary | Meaning |
|---|---|
| Java tools | Bounded version probes qualify release support at the observed paths; the launcher invokes those resolved executables. |
| Maven | Run the resolved Maven command with `-version` through a bounded child process; dependency resolution, plugins, network and the actual Maven run remain separate checks. |
| Gradle | Validate the checked-in wrapper, HTTPS distribution URL, SHA-256 pin and wrapper-JAR digest before starting another process; the launcher still records the actual Gradle task result separately. |
| Process failure | Refuse missing tools, aliases/non-version responses, old Java versions, nonzero exits and timeouts. Stop only the owned child with a bounded recovery wait, dispose it and preserve primary plus cleanup causes. |
| Source identity | The receipt and availability/version diagnostics identify the consumed preflight source by SHA-256. This is not an APK, browser-rendering or release verdict. |

- The shared launcher capability contract resolves required tools before version probes and validates Java 17+, Maven and Node runtime versions, plus Gradle's HTTPS URL and SHA-256 wrapper pins. Its implementation is `AtfLauncherCapabilities.ps1`; the [qualification register](../docs/testing/execution/ATF_QualificationExecution.md#early-release-metadata) records the contract and limits.
- Each applicable run stores `launcher-capabilities.json` with the consumed helper hash and observed paths. Workspace or Maven preparation starts only after capability checks pass.
- Android ADB transport readiness remains a separate lease-bound check; an executable existing does not prove a reachable or booted device.
- Controlled components replace resolver/version responses and the private process port; no shell, browser, build or device is needed for rejection matrices. Actual launcher ordering and resolved-command bindings are checked separately from real Java availability.
