# Android Whist Lab infrastructure and tests

## Overview

The module brings together the ADB adapter, the capture and timing of Android, reusable audits and the Whist Lab scenarios. Local components and flows on the device have explicit selections; each check distinguishes command, observation and independent comparison.

Infrastructure owns execution and capture; the scenario owns action meaning and expected outcomes. APK build, installation and interaction acceptance have separate contracts.

## Flow and responsibilities

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    SCENARIO["Scenario"] -->|sends| DRIVER["UI adapter"]
    DRIVER -->|runs through| ADB["AdbClient"]
    DRIVER -->|captures| TRACE["Observation and<br/>time"]
    ORACLE["Independent oracle"] -->|compares| TRACE
    TRACE -->|feeds| PUBLISH["Consumer<br/>publication"]
```

<details>
<summary><strong>Legend: infrastructure and domain</strong></summary>

- The ADB adapter retains each bounded command’s result.
- The UI adapter interprets observed state, the oracle checks the scenario’s property, and Reporting receives typed publication data.

</details>

## Organisation of sources

| Area | Contract |
|---|---|
| [AdbClient](src/main/java/atf/android/AdbClient.java) | Explicit device, maximum duration, text or binary outputs. |
| [TableViewportAudit](src/main/java/atf/android/whist/evidence/TableViewportAudit.java) | Compare one observation of the table; E2E and components use the same oracle, with real or simulated data. |
| [Capture](src/main/java/atf/android/evidence/AndroidScreenshotEvidence.java) and [timing](src/main/java/atf/android/evidence/timing) | Original PNG, monotonic clock, intervals and serialization. |
| [Whist audits](src/main/java/atf/android/whist/evidence) | Pure checks and publication of the external index. |
| [Scenarios and oracles](src/test/java/atf/android/e2e) | Navigation, state extraction, actors and game comparisons. |
| [Interpretation of the hierarchy](src/test/java/atf/android/e2e/driver/hierarchy) | `HierarchyDocument` decodes XML and coordinates; `CardLabelText` keeps the card notation, and `CardHierarchy` interprets the accessible hand, edge and legality. |
| [Flow support](src/test/java/atf/android/e2e/support) | Control points, partial log and individual or aggregated publication. |

[POM](pom.xml) adds the engine and independent player sources only to the test source set. The `responsive-sanity` profile uses the narrow selection declared in the POM; normal configuration remains the input for the complete set of components.

## Running contract checks

- Each command has identified device and maximum duration; the success of the transport and semantic transition have distinct verdicts.
- The XML interpretation receives one observation and does not command the device. The decoder rejects `DOCTYPE` declarations; generic and card selectors use the same node model and normalization.
- The full PNG and the hierarchy belong to the same checkpoint checked.
- UIAutomator logical coordinates are mapped at the PNG raster observed prior to pixel comparisons. [DisplayRaster](src/main/java/atf/android/evidence/DisplayRaster.java) requires exact active physical or logical dimensions, without tolerance for cropping or arbitrary scaling.
- The phase clock starts before the first action and keeps the partial intervals at failure.
- The execution, capture, log and publication shall keep separate time axes.
- The index and results shall be written externally; [contract of publication](../docs/testing/reporting/ATF_Handoff.md) defines their identity and acceptance.

## Verification without device

From an isolated copy with the project POM, selected libraries and a dedicated Maven cache:

```powershell
mvn -B -pl atf-test-android -am '-Dtest=AndroidUnitSuite,AndroidComponentSuite' '-Dsurefire.failIfNoSpecifiedTests=false' '-Datf.android.enabled=false' test
```

| Collection | Contract verified |
|---|---|
| [AndroidComponentSuite](src/test/java/atf/android/suites/AndroidComponentSuite.java) | All Maven components of the adapter with controlled observations and without device. |
| [AndroidUiFlowTimingComponentSuite](src/test/java/atf/android/e2e/support/AndroidUiFlowTimingComponentSuite.java) | Flow timing through component checks. |
| [AndroidDisplayComponentSuite](src/test/java/atf/android/suites/AndroidDisplayComponentSuite.java) | Profiles, parsing, geometry and synthetic raster; Maven profile `display-components` excludes the compilation of AI algorithms. |

For the separate overlapping-process probe and its host scope, see the [consumer qualification](../artifacts/qualification/android-adapter-concurrency/README.md).

The launcher’s `-ComponentsOnly` option selects the display collection without the device. The [display-component guide](../docs/testing/components/ATF_DisplayComponents.md) defines simulated inputs, controlled defects and verification limits.

The [checkpoint transaction](../docs/testing/reporting/ATF_Android.md#checkpoint-transaction) separates coordination, encoding and journal commit. Units verify format and fields without Extent; components verify refusal, retry and standalone HTML without a device.

## Android flows

[Android guide](../docs/testing/ATF_Android.md) defines the device, exclusive booking, activation and initial status. [Screen matrix](../docs/testing/reporting/ATF_Display.md) holds the profiles, controlled distributions and optional game flow; [game verification](../docs/testing/components/ATF_Gameplay.md) holds the rules and score.

For a short visual check, `-TableViewportOnly` selects the maximum hand,
complete trick and bidding with selection. `-Profiles` limits the matrix;
images and hierarchies are kept in Extent without a full match.

```powershell
pwsh -NoProfile -File .\scripts\run-whist-responsive-sanity.ps1 -TableViewportOnly -Profiles '720x1280@360'
```

Runner requires PowerShell 7 (`pwsh`), because the ADB process adapter uses
`ProcessStartInfo.ArgumentList`. Builds and reports remain in documented
external temporary locations.

Geometric oracle and nodes have different limits to visibility in the PNG and observed interaction. The compact table requires the hand, trick and all boxes simultaneously without vertical scroll; the check of pixels and native acceptance remain distinct from the simulated observations.

## Test levels

- **Unit:** monotonic clock and serialization of the intervals.
- **Component:** ADB controlled, captures, oracles, geometry and publication.
- **E2E:** new actions in the identified and installed application under the device reservation.

[Test architecture](../docs/testing/execution/ATF_Architecture.md) separates the level, collection, environment and publication. The resumption of a journal retains its original execution; the acceptance of new interactions requires a new scenario on the device.

## Auditable component reports

[The suite of history](src/test/java/atf/android/suites/AndroidHistoryComponentSuite.java) is a JVM entry without SDK or device. [Component Guide](../docs/testing/components/ATF_DisplayComponents.md#reporting-of-historical-components) holds the selection, output in TMP and modes Extent/fallback.

- The reusable capture and publication support is in [evidence.component](src/main/java/atf/android/evidence/component); Kit holds JUnit protocol and comparisons and Reporting holds rendering.
- Liaison with JUnit metadata remains in [AndroidComponentAudit](src/test/java/atf/android/component/AndroidComponentAudit.java), without XML JUnit parsing for rebuilding assertions.
- Kit is a compilation dependency for captured models used in the main; the Android adapter does not introduce JUnit types directly into its main sources.
- The `history-components` profile compiles only this frontier. Profiles `display-components` and `responsive-sanity` select execution; do not remove from compilation the classes indirectly required by the suite.

## Interaction mechanisms

| Mechanism | Question verified | Owner |
|---|---|---|
| Passive wait | Did the required state appear before the deadline? | `UiStateAwaiter`, fresh reads and a monotonic clock. |
| Capture | Hierarchy and PNG belong to the current observation? | `UiDeviceCapture`, with transfer and measured range. |
| Transport | Has the command ended, including draining output streams? | `AdbClient` and `CommandProcess`, with one deadline. |

The driver composes these mechanisms and records the actions. Components control processes, clocks and observations; the native scenario qualifies the device and interaction separately.

| Contract changed | Verification without device |
|---|---|
| First observation and expiry of the wait | [AndroidUiDriverComponentTest](src/test/java/atf/android/e2e/driver/AndroidUiDriverComponentTest.java), with a controlled clock and reads. |
| Capture, transfer and interval | [AndroidUiDriverCaptureTimingTest](src/test/java/atf/android/e2e/driver/AndroidUiDriverCaptureTimingTest.java), with processes and files controlled. |
| Start, finish, drain and clean | [CommandProcessComponentTest](src/test/java/atf/android/process/CommandProcessComponentTest.java), with controlled local processes. |

Transport, intervals and capture data may support another application. The card selectors, table interpretation and score check keep the Whist semantics; [Transfer to another game](../docs/learning/ATF_GameTransfer.md) requires adaptor and own oracle.

<details>
<summary><strong>Contract of passive waiting and diagnosis of expiry</strong></summary>

## Waiting for state

[UiStateAwaiter](src/test/java/atf/android/e2e/driver/waiting/UiStateAwaiter.java)
shares one loop for passive waits. The driver shall provide the condition,
polling interval and diagnostic; reading produces a fresh hierarchy.

| Contract | Behaviour |
|---|---|
| First observation | Evaluate the condition before sleeping, including when the deadline is already expired. |
| Retry | The monotonic clock checks the deadline between attempts; each ADB read retains its own termination contract. |
| Diagnostic | Expiration uses the last observed hierarchy; error or interruption is not replaced by success or resumption. |
| Navigation | Loops closing menus or activating controls remain distinct; passive waiting does not introduce actions. |

Components use a controlled clock and pauses without an emulator or
host-performance thresholds. [Package governance](../docs/governance/source/ATF_Packages.md)
delimit the mechanism for interaction and capture of evidence.

</details>

<details>
<summary><strong>Contract of transport, capture and process cleaning</strong></summary>

## Isolated transport execution

[Driver UI](src/test/java/atf/android/e2e/driver/AndroidUiDriver.java) keep
interactions and the action journal. [Capture](src/test/java/atf/android/e2e/driver/UiDeviceCapture.java)
holds the transfer of the hierarchy and PNG, retries and closure of the
measured interval. A hierarchy left over from another screen or prior PNG cannot demonstrate
success of current capture; interruption retains the cause and thread interrupt status.

[AdbClient](src/main/java/atf/android/AdbClient.java) delegates [execution of the process](src/main/java/atf/android/process/CommandProcess.java) with a single monotonic deadline for starting, finishing and output draining. The interruption shall retain the thread interrupt status and the reading errors must not be converted into success.

- Native blocking operations use daemon threads independently of the virtual-thread scheduler.
- The wait shall observe both streams so that one blocked output does not conceal the error of the other; an error already observed takes precedence over the generic expiry diagnosis.

Transport components use controlled local processes. [Acceptance of Android](../docs/testing/ATF_Android.md) checks the behaviour on the device separately; publication of a valid capture has its own contract.

- Fixture readiness is a preparation precondition. A child marker precedes interruption or tree-cleanup observations; preparation does not consume a newly declared transport interval.
- Controlled clock components compare completion just before expiry with a blocked drain at the exact deadline. The package-owned clock port leaves the public production facade on the monotonic system clock.
- Watchdogs bound fixture preparation and asynchronous cleanup acknowledgements. They are distinct from transport budgets and do not qualify latency; a faster or slower test machine cannot redefine the expiry oracle.

- The failure requires that the process and the observed descendants be stopped while the parent is active.
- Flow closure does not block the caller; a process created after the start-up is cleaned when it becomes available.
- The errors in cleaning are added to the original cause; a descendant removed before it can be observed has no identity guaranteed by API Java.

- Each text stream has a 4 MiB limit, and binary stdout has a 32 MiB limit. Exceeding a limit reports the stream and configured limit.
- Capture checks the PNG signature, complete chunks, CRCs and the final `IEND` chunk before publication. [Component proof](../docs/governance/ATF_TestChangesBaseline.md#verified-controls)

[Package responsibilities](../docs/governance/source/ATF_Packages.md) hold the rules for extracting mechanisms without changing the identity and order of scenarios.

</details>

## Test catalogue

[Inputs and responsibilities of tests](src/test/README.md) explains the selection, preconditions and interpretation of the result, through the same common strategy for all deliveries.
