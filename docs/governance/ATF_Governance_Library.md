# Governance library — distribution and acceptance

## Overview

The shared library separates mechanism from policy: maintain an algorithm fix once while each project verifies its own requirements. The [binary guide](../../lib/README.Governance.md) describes the coordinate and integration.

| Layer | Shared | Local |
|---|---|---|
| Documentation | Structure, style, prose, diagrams and links | Language, inventory and approved exceptions |
| Sources | Lexical models and structural facts | Module graph and application rules |
| Acceptance | Required inputs and actionable diagnostics | JUnit wrappers and suite selection |
| Distribution | Identified JAR/POM and versioned guide | Integration and loaded-binary verification |

## Verification flow

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { font-size: 15px !important; line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; font-weight: 400 !important; line-height: 1.2 !important; } .edgeLabel .labelBkg, .edgeLabel p { background: transparent !important; } .edgeLabel foreignObject { transform: translateY(-18px); overflow: visible; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":16,"padding":10,"diagramPadding":16}}}%%
flowchart LR
    Policy["Local profile"] -->|configures| Scan["Governance Kit<br/>shared rules"]
    Input["Explicit inventory"] -->|supplies| Scan
    Scan -->|explains| Finding["Findings + hints"]
    Finding -->|informs| Wrapper["Local JUnit wrapper"]
    Wrapper -->|verifies| Verdict["Verdict + evidence"]
```

<details>
<summary><strong>Legend — responsibilities and result</strong></summary>

- Arrows follow data: inventory and profile enter the algorithm; findings reach the local test.
- The library describes the violation and repair; the wrapper decides the verdict with local requirements.
- The diagram describes governance, rather than application scenario execution.

</details>

<details>
<summary><strong>References — contract sources</strong></summary>

- The [project POM](../../pom.xml) declares bootstrap and delivered versions.
- The [integration guide](../../lib/README.Governance.md) separates shared mechanisms from local ownership.

</details>

## Boundaries and customization

This project consumes the binary and retains native JUnit wrappers. Do not copy library sources or producer tests into the project.

- The profile explicitly declares language and orientation requirements; an absent root must not select a smaller rule set.
- Modules, releases, thresholds and approved exceptions belong to the project. Application rules and evidence authority remain with the consumer.
- A wrapper may add documented checks. It must not drop required rules, hide violations or treat an empty inventory as success.

<a id="source-analysis-and-native-policy"></a>

## Source analysis and native policy

One canonical required inventory enters one syntax-only compiler task. The context captures source text once and preserves physical paths, UTF-16 positions and diagnostics; it closes after the check.

| Shared mechanism | Verified contract | Local profile |
|---|---|---|
| Inventory and Java facts | Literal Maven roots, canonical files and AST facts from the same batch | Declared modules, Gradle roots and explicit exclusions |
| Source rules | Imports, package–path, namespaces, spacing and exact package membership reviews | Limit eight, documented exceptions and a blank before the next declaration's leading comments |
| Test facts | Declarations, composed annotations and literal selectors without loading classes | TestKit markers, JUnit identities and suite ownership |
| Implementation ownership | Detection of old local engines and renamed copies | Exact compatibility facades with actual common API delegation |

Native checks retain the same oracles. Elapsed time and memory are separate observations; a faster result cannot justify a smaller inventory. [Package governance](source/ATF_Packages.md) owns local thresholds, while the [test module](../../atf-tests/README.md) retains native selections.

## Distribution and portability

Physical pairs in `lib/` and published POMs retain transitive dependencies. Bootstrap runs from the project root using relative paths; it requires no neighboring checkout or personal directory.

For parallel consumer runs, use distinct owned Maven local repositories through `-Dmaven.repo.local`. With a shared cache, finish bootstrap before native JVMs start and serialize reinstalls; Windows can lock loaded JARs.

| Control | Required evidence | Failure to detect |
|---|---|---|
| Identity | Coordinate and SHA-256 for JAR/POM | Altered pair or wrong version |
| Loading | Class origin and loaded-binary hash | Source class or another cached binary |
| Inputs | Explicit, real, nonempty inventory | Wrong root, missing file, duplicate or escape |
| Coverage | Required IDs and discovered JUnit tests | Omitted rule or empty test selection |
| Compatibility | Bad and repaired fixtures in native wrappers | Changed verdict or lost diagnostic |

## Verification and limits

- The `JavaSourceFacts.references` projection contains identifiers and member selections; method-reference names require the exposed AST or `codeOnly`.
- The wrapper retains its local rule and negative fixture for the syntax it governs.

Run local wrappers after installing the distributed pair. A producer report does not count as this project executing its tests.

Historical evidence retains its original inputs and limits. A POM or documentation change requires fresh verification of that scope; recalculating hashes is not reexecution.

<details>
<summary><strong>Commands — Maven preparation</strong></summary>

```powershell
mvn -B -ntp validate
```

Then use the governance selection documented in the local module README. Use component checks for component properties rather than E2E execution.

</details>

<a id="enrolled-quality-report-policy"></a>

## Enrolled quality-report policy

The committed quality tools reuse shared secure XML, namespace and counter facts.

- `NativeQualityReports` retains Whist’s exact bytecode enrollment, class-level SpotBugs locations and flattened CPD observations. The shared audit profile associates findings with source lines.
- `MavenQualitySources` keeps the reviewed build-helper phases and enrolled bridge roots while reusing shared inventory and path admission.

Original negative/repair fixtures remain the acceptance oracle.

The immutable Console c3 and Mock m3 publications retain their original Core c5 POM declarations. The consumer permits only the explicitly reviewed c5-to-c6 substitutions for these exact owner coordinates; unknown owners, later versions and reverse substitutions fail. Physical pair and native provenance checks remain mandatory.

Whist decides which collections must run when a source changes.

- After moving a reader into the library, check which files each collection uses and update the dependency topology and reader seals together.
- A topology change requires all seven component collections to run. [Selection rules and required evidence](../testing/execution/ATF_CollectionExecution.md).
