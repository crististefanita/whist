# Platforms and library integration

<a id="consumption-of-common-libraries"></a>

## Overview

Whist delivers an Android APK and a browser app. Native iOS engineering has a separate simulator workflow. The Maven reactor verifies the shared library contracts that Whist uses.

## Complementary guides

| What are you working on? | Owning guide | Scope |
|---|---|---|
| Android APK | [Android delivery](ATF_AndroidDelivery.md) · [Anonymous access verification](ATF_AndroidDelivery.md#anonymous-access-and-public-route) | Build, publication, installation, saved data and HTTP 404 diagnosis. |
| Web app | [Browser presentation](ATF_BrowserPresentation.md) · [Browser module](../../atf-ui-browser/README.md) | Responsive geometry, typography, lifecycle, transport, installation and package identity. |
| Native iOS | [Local iOS scope](ATF_iOSDelivery.md) · [Native guide](../../ios/README.md) | Simulator staging, installation and tests. Signing and distribution remain parked. |
| Shared libraries | [Library contracts and ownership](../../lib/README.md) · [Integration workflow](#library-integration) | Producer and consumer responsibilities, adapters, binary identity and synchronization. |
| Release history | [Release retention](ATF_ReleaseRetention.md) | Local candidate, publication and retirement of older versions. |

## Responsibilities

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    PRODUCER["Producer"] -->|packages| PAIR["JAR and POM"]
    PAIR -->|identifies| LIB["Local artifact"]
    LIB -->|exposes| API["Public contract"]
    ADAPTER["Whist consumer"] -->|consumes| API
    CHECK["Local acceptance"] -->|checks| LIB
    CHECK -->|exercises| ADAPTER
```

<details>
<summary><strong>Legend — producer and consumer responsibilities</strong></summary>

- The producer qualifies implementation and native tests.
- Whist verifies delivered bytes and the contracts it consumes. On-device interaction has its own acceptance checks.

</details>

| Library | Responsibility | Dependency limit |
|---|---|---|
| Core | Common neutral contracts and mechanisms | It doesn't own the rules or the Whist interface. |
| Reporting | Publication and rendering of evaluated data | Preserves original comparisons and captures; the consumer owns game verdicts. |
| Console | Event formatting and JUnit cycle projection | JUnit integration has an optional Kit dependency; consumers declare Kit when using that integration. |
| Mock | Deterministic HTTP transport replacement and exact matching | The data and the scenario catalogue belong to the consumer; they do not simulate the engine of the game. |
| Test Kit | Execution configuration and JUnit extensions | Whist suites and selections remain local. |
| Governance Kit | Reusable documentation and source checks | Whist owns its scope, policy and JUnit acceptance. [Governance Kit guide](../../lib/README.Governance.md) |

Console and Mock do not depend on Reporting, Validation or application modules. The published POM fixes the dependence of the library, independent of the local reactor version.

<a id="library-integration"></a>
<a id="integration-limit"></a>
<a id="principles"></a>

## Integration workflow

1. Identify the public API consumed and the dependency declared in the POM.
2. Use the published API types in the adapter and keep the game semantics with its owner.
3. Check an accepted case and an expected rejection using an independent consumer oracle.
4. Reconcile API changes with the configuration, loaded binary and affected adapters.
5. Route shared changes through [feedback](../feedback/README.md) and the [library source note](../../lib/README.md#shared-library-source). Qualify the contract Whist consumes against the delivered artifact.

The [publication audit](../testing/reporting/ATF_Audit.md) and the domain checks supply their own oracles.

## Identity and integrity

- [Root POM](../../pom.xml) selects the actual coordinates and versions.
- `lib` contains one physical JAR/POM pair per declared library, alongside the guide index and provenance manifest.
- [`library-provenance.json`](../../lib/library-provenance.json) records library hashes, producer inputs, the native-test catalog and the current acceptance reference beside the distributed binaries.
- The JAR-embedded POM matches the adjacent published POM byte for byte.
- Parallel sources, additional versions, incomplete pairs and nested artifact stores are rejected.
- Delivery records and concrete checks remain external, preserving original integrity.

## Acceptance and governance

| Verification | Contract local |
|---|---|
| [PlatformLibraryContractTest](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryContractTest.java) | Physical identity, independent POMs, isolation and use without prohibited infrastructure. |
| [PlatformLibraryIntegrityTest](../../atf-tests/src/test/java/atf/libraries/PlatformLibraryIntegrityTest.java) | Refusing altered artifacts or metadata, including when an external hash has been updated. |
| [CoreReportingConsumerContractTest](../../atf-tests/src/test/java/atf/tests/publishing/CoreReportingConsumerContractTest.java) | Configuration and artifacts actually loaded. |
| [LibraryReadmeExamplesIntegrationTest](../../atf-tests/src/test/java/atf/libraries/LibraryReadmeExamplesIntegrationTest.java) | Java examples extracted from delivered guides, compiled and executed against physical JARs with positive and negative cases. |
| [Quality suite](../../atf-tests/src/test/java/atf/tests/governance/AtfQualityGovernanceSuite.java) | Source perimeter, documentation, packages and library acceptance. |

Negative evidence builds identifiable synthetic artifacts. Physical acceptance uses real JARs and does not replace them with locally compiled production classes.

<a id="library-guide-verification"></a>
<a id="verification-of-examples-in-guides"></a>

### Run the library examples

`LibraryReadmeExamplesIntegrationTest` compiles the Java snippets from the five library guides with the physical JARs from `lib` first on the classpath. Each invocation uses its own temporary directory. The controls check compiler rejection and observable results.

Run the check from a complete isolated copy with JDK 21 and the [configured Maven repository](../../scripts/README.md#preconditions-after-entry).

```powershell
mvn -B -pl atf-tests -am '-Dtest=LibraryReadmeExamplesIntegrationTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

## Construction and update

| Activity | Contract |
|---|---|
| Isolated build | [Governance Launcher](../../scripts/run-atf-governance.ps1) prepares a source copy and a private Maven repository. `validate` installs the `lib` pairs there before resolving dependencies. [Cache setup](../../scripts/README.md#preconditions-after-entry) |
| Development environment | The root POM and the Maven settings define the same dependencies; Kit is explicitly declared for the JUnit adapter that requires it. |
| Update | Identify the candidate, verify the API and establish local acceptance independently; Android scenarios also require a reserved device and declared initial state. |

<a id="isolated-snapshot-identity"></a>
<a id="concurrent-changes"></a>

### Isolated snapshot identity

Record the isolated source copy, configuration and loaded library bytes together. Later checkout changes qualify against their own snapshot. Compare JAR and POM bytes even when the version label matches.

[Integration module](../../atf-tests/README.md) · [Test architecture](../testing/execution/ATF_Architecture.md) · [Publication of results](../testing/reporting/README.md)
