# Display verification through component tests

## Overview

The offline collection checks sizing policies, Android observation decoding, geometry and raster oracles. Controlled inputs remain explicit; installed-app acceptance keeps a narrow native verification.

## Architecture

```mermaid
flowchart LR
    MOCK[Controlled XML] -->|supplies| DECODE[Observation decoder]
    DEVICE[XML natively captured] -->|supplies| DECODE
    DECODE -->|design| SNAPSHOT[Geometric snapshot]
    SNAPSHOT -->|compares| ORACLE[Independent oracle]
    ORACLE -->|explain| RESULT[Comparison assessed]
```

<details>
<summary><strong>Legend: same verification path for simulated and captured data</strong></summary>

- The fixture describes measured regions without calling the application layout algorithm.
- The decoder consumes one XML document; E2E owns capture, while components own interpretation.

</details>

## What moves into the components

The [shared UI module](../../../whist-lab-app/atf-card-table-ui/README.md) owns JVM tests for menus, name editing, geometry and dependency boundaries. Whist retains adapter and table tests with independent oracles; native widgets and pixels require separate acceptance.

| Level | Controlled input | Owned checks | Owner |
|---|---|---|---|
| Integer geometry | Fractional CSS heights from zoom or browser controls | Floor a valid measured height once before compact-policy decisions and the integer Java boundary; malformed and non-positive input must retain an explicit error | Web geometry adapter |
| Visible coordinates | DOM rectangles and observed visual-viewport offsets | Compare positions relative to the visible viewport when zoom or the keyboard pans the layout viewport; retain raw offsets with the observation | Platform observation adapter |
| Application policies | Width, height, density, font, number of players and cards | Distribution of regions, minimum dimensions, available space, rounding and settings calculated | `app.table`, `app.hand`, `app.window` |
| Name and action | Measured or simulated text heights, box contents and equalized place | Full action above the name, reserved space between shifts, enlarged text without repeated scaling | `app.seat` |
| Trump | Glyph widths from [Android and Web fixture](../../../whist-lab-app/app/src/test/resources/whist-trump-text-fit.tsv) | Framing in the same box for card, symbol and text without trump, including enhanced font. [Reference palette](../../../whist-lab-app/app/src/test/resources/whist-trump-palette.properties) and geometry is kept when AutoPlay is activated and stopped and during trick collection | [TrumpTileMetrics](../../../whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/table/trump/TrumpTileMetrics.java) |
| History | Useful window, number of seats, density and font | Full spread width, minimum legible, headers aligned, vertical budget for legend and red diagonal limited to failed bids | `app.score` |
| Trick collection | Centers, actor, public history, clock, viewport and controlled scene events | Complete trick, convergence, pause/resume and exactly one cleanup; rebuild after resize, wait for dialogs to close and reject stale callbacks without mutating the match | `app.animation`, `app.lifecycle`, `app.navigation`, `app.presentation` |
| Observation decoding | XML and display profile | Semantic association, card faces, frames, title, trump and content window | [TableViewportObservation](../../../atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java) |
| Geometric oracle | Snapshot with injected defects | Number, completeness, capping, framing and absence of overlaps | [TableViewportAudit](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) |
| Oracle raster | Synthetic and logical coordinates | Change of scale, dominant colour, contrast and tolerances | [Components display](../../../atf-test-android/src/test/java/atf/android/e2e/display/component) |

## Mock contract

```mermaid
flowchart LR
    FIXTURE["Known XML and display profile"] -->|makes one controlled change| CASE["Valid or faulty observation"]
    CASE -->|decodes| DECODER["TableViewportObservation"]
    DECODER -->|returns measured bounds| AUDIT["TableViewportAudit"]
    RULES["Independent expected bounds"] -->|supplies comparison values| AUDIT
    AUDIT -->|records each check| VERDICT["Geometry and visibility verdict"]
```

<details>
<summary><strong>Legend: construction of a controlled observation</strong></summary>

- The fixture starts from a valid observation and introduces a defect in the region under test.
- The component driver rejects every device command and capture.
- Measured XML bounds and independently computed expectations meet only at the oracle.
- The native renderer owns fonts and pixels on the device.

</details>

| Risk | Representative test or source | What the comparison proves |
|---|---|---|
| Invalid or invisible observation | [Synthetic hierarchy](../../../atf-test-android/src/test/java/atf/android/e2e/display/component/SyntheticTableHierarchy.java) · [Parameterized matrix](../../../atf-test-android/src/test/java/atf/android/e2e/display/component/TableViewportObservationComponentTest.java) | Missing, duplicate, zero-sized and off-window regions fail. The decoder uses `android:id/content` where present and falls back to the declared profile for older captures. |
| Seat and action association | [PlayerSeatMetrics](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/seat/PlayerSeatMetrics.java) · [Observation decoder](../../../atf-test-android/src/test/java/atf/android/e2e/display/support/TableViewportObservation.java) | Bidding and play require the complete localized action, measured above the matching name. Pause requires zero active actions. Spacing checks use the union of the action and its seat. |
| Seat order | [Seat order component](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/table/TableSeatOrderComponentTest.java) | Names and cards follow the same circular order. Fixtures use the engine's first bid and trick for each variant and player count. The four-seat arc leaves room for the trick. |
| Card faces and rounding | [CardFaceMetrics](../../../whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/cards/CardFaceMetrics.java) · [Table geometry oracle](../../../atf-test-android/src/main/java/atf/android/whist/evidence/TableViewportAudit.java) | Held and played cards share the same portrait proportion. Compare every height and the last unobstructed width with a one-pixel tolerance. Overlap exposes only a strip in XML, so full face widths have independent component checks. The 13-card case at density 2.25 covers strip rounding and both fan edges. |
| Trump and input target | [TrumpIndicatorComponentTest](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/table/TrumpIndicatorComponentTest.java) | Check complete title and value regions for card, suit and no trump across locales. Keep the drawn outline separate from the touch target. |
| History measurement | [ScoreHistoryMeasure](../../../whist-lab-app/app/src/main/java/ro/whistlab/app/score/ScoreHistoryMeasure.java) · [HistoryViewportComponentTest](../../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/layout/HistoryViewportComponentTest.java) | Fit headers, signs, unknowns, long names and the last cell. Preserve the legend height through resizing and larger fonts. Reject invalid or overflowing measurements before layout and preserve a font-provider failure as the original cause. |
| Visible history evidence | [Legend audit](../../../atf-test-android/src/test/java/atf/android/e2e/records/legend/HistoryLegendAuditComponentTest.java) · [Profile selection](../../../atf-test-android/src/test/java/atf/android/e2e/records/legend/LegendProfilesComponentTest.java) · [Records dispatch](../../../atf-test-android/src/test/java/atf/android/e2e/records/RecordsRunContractComponentTest.java) | Reject empty or intersecting bounds and invalid profile configurations. Dispatch uses a fresh observation, one tap and a fresh read of the revealed region. |
| Totals and awards | `score.award` | Compare bid and running total with independent arithmetic, including zero, negative totals and a missing legacy prefix. Verify disabled and reversing streaks, the last qualifying hand and 3–6 seats after restoration. Draw the four-sided bonus or penalty rectangle only in cell `P`. |
| JVM rendering and restoration | `score.raster` | Compare all decoded PNG pixels before and after restoring a JSON checkpoint. Compare against a baseline without award marks to isolate the four sides and their colour. Preserve neighbouring pixels, and round 2.1 dp separators for each density. Verify the last one-card hand separately. |
| Android API compatibility | [Java API governance](../../../atf-tests/src/test/java/atf/tests/governance/source/android/AndroidJavaApiGovernanceTest.java) | Reject terminal `Stream.toList()` in Android sources and allow portable collectors. JVM execution and Android-binary compatibility have separate evidence. |

- A JVM renderer uses the product score projection with JVM fonts. Android supplies glyph measurements and the `SharedPreferences` storage port in native execution.
- JVM classpath order uses real dependencies ahead of equivalent SDK stubs. Preserve the classpath provenance and record bootstrap failures separately from UI assertions.

## Collections and commands

For a change limited to score history, restrict the JVM selection to `:app:testDebugUnitTest --tests 'ro.whistlab.app.score.ScoreHistory*Test' --tests 'ro.whistlab.app.score.layout.*'`. Use the display collection for changes shared with the table.

| Collection | Preconditions | Result |
|---|---|---|
| `AndroidDisplayComponentSuite` | Java 21, Maven and already available dependencies | JUnit XML for the full selection and Extent for the history pilot. Runs without ADB or Android SDK and checks the native execution plan as data. |
| `whist.displayComponents=true` | Java, Gradle and SDK Android for compilation | JVM components of the application; without installation or emulator. |
| `:app:historyRasterTest` | Full JDK, Gradle and SDK compiled application classes | Projection of totals and component images without graphics libraries in Android compilation. |

```mermaid
flowchart LR
    EVENTS["Controlled layout, frame and completion events"] -->|drive| SCENE["Collection scene port"]
    SCENE -->|serializes callbacks through| LIFECYCLE["Navigation and trick lifecycle"]
    LIFECYCLE -->|reads latest geometry after release| REBUILD["Replacement scene"]
    LIFECYCLE -->|releases once| COMPLETE["Score or resumed play"]
```

<details>
<summary><strong>Legend: collection and recovery under controlled time</strong></summary>

- The display selection covers the collection model, the `presentation` recovery queue, the `CompletedTrick*` window and static geometry.
- The scene port can deliver callbacks after cancellation or during registration. Components vary viewport dimensions for each winner at 3–6 seats.
- The score transition preserves the geometry budget. When dialogs overlap, the last valid closure allows the foreground scene to resume.
- The controlled clock proves event order. Native sanity checks the Android animator, timing and rendered pixels.

</details>

From the root of the project:

```powershell
pwsh -NoProfile -File .\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly
```

The launcher stages the Java sources required by the Android Maven profile, including `PlayerNames` from `card-table-names`. It records the staged input hashes in `source-snapshot.json`.

Point `-MavenRepository` at a [prepared shared cache](../../../scripts/README.md#preconditions-after-entry) to resolve third-party JARs directly in offline Maven. The run writes the reactor artifacts privately and verifies the ATF JAR hashes and the shared-cache fingerprint.

The cache-bootstrap regression holds a JAR open while setting up the private repository and checks that the original bytes and resolved ATF library hashes are preserved.

A temporary copy of the application with prepared dependencies:

```powershell
.\gradlew.bat :app:testDebugUnitTest -Pwhist.displayComponents=true --offline --no-daemon
```

Set `whist.historyRasterOutput` to an external directory to keep the score-history PNGs. With the property omitted, the tests use their own temporary directories.

```powershell
$historyRasterOutput = Join-Path ([IO.Path]::GetTempPath()) 'whist-history-raster'
.\gradlew.bat :app:historyRasterTest "-Pwhist.historyRasterOutput=$historyRasterOutput" --offline --no-daemon
```

- `historyRasterTest` renders the application projection with JVM fonts and legal fixtures. It compiles `src/rasterTest/java` on the JDK, and `check` runs both the raster collection and the Android JVM tests.
- The [score history contract](../../game/ATF_ScoreHistory.md) links the separate proofs from the installed APK.

## Reporting of historical components

[AndroidHistoryComponentSuite](../../../atf-test-android/src/test/java/atf/android/suites/AndroidHistoryComponentSuite.java) selects the legend oracles and profile plans. The invocation records component inputs and evaluated comparisons before HTML publication.

```mermaid
flowchart LR
    TEST["History component invocation"] -->|records inputs and comparisons| KIT["Component audit in Test Kit"]
    KIT -->|exports original observation and phase time| ADAPTER["Android component publisher"]
    ADAPTER -->|formats| EXTENT["Extent HTML"]
    ADAPTER -->|formats same data| FALLBACK["Fallback HTML"]
```

<details>
<summary><strong>Legend: one recorded invocation and two renderers</strong></summary>

- `ComponentAuditExtension` records phases, measured durations and the original cause. `TEST_BODY` requires an audited assertion.
- `ComponentInputs` supplies the XML and profile. `AuditedAssertions` preserves evaluated expected and actual values.
- The publisher uses `AssertionAuditReport.publishStep` with settings captured once. Publication uses the already recorded data and runs no tests.
- A JUnit identity links each nested or parameterized invocation to its original outcome.

</details>

| Owner | Contract |
|---|---|
| Test Kit | `ComponentAuditExtension` keeps the phases, duration and original cause; `TEST_BODY` requires an audited assertion. |
| Test | Use `AuditedAssertions` and declare inputs via `ComponentInputs`; the fixture is not presented as an Android capture. |
| Android adapter | [Composition](../../../atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentReports.java) captures settings once; [owner](../../../atf-test-android/src/main/java/atf/android/evidence/component/AndroidComponentRun.java) publishes full inputs and comparison in HTML. |
| Reporting | The `AssertionAuditReport.publishStep` binary API provides the standard folding group; Extent and fallback have the same comparisons captured. |

From a temporary checkout with a prepared private Maven repository:

```powershell
mvn -B -o -pl atf-test-android -am -Phistory-components '-Dtest=AndroidHistoryComponentSuite' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

| Report field | How to read it |
|---|---|
| Invocation | The `HistoryLegendAuditComponentTest` selector produces a class report. The suite sets `atf.test.run.scope=suite` and uses a single report owner. |
| File and renderer | The default directory is `%TEMP%/whist-component-reports`. Set `atf.android.component.report-directory` to an absolute path for another location. Set `atf.android.component.renderer=fallback` for fallback HTML, or use the default `extent`. |
| Captured values | The report retains XML and profile inputs in collapsible text bodies. Expected and actual values above the preview limit remain in the full observation after redaction. |
| Long bodies and time | Numbered sections preserve the full body beyond the display limit. The phase time comes from Test Kit. The report session starts when the HTML is published. |

### Families using the same audit

| Suite | Responsibility |
|---|---|
| `AndroidDisplayComponentSuite` | Geometry, hierarchy, screen plans, driver and fixtures of history. |
| `AndroidComponentSuite` | Primary input for all Maven components of the adapter, including the focused selections below. |
| `AndroidUiFlowTimingComponentSuite` | Trace, publication, read-only republication and separation of the time of publication execution. |
| `GameReportComponentSuite` | Consumer contracts for bodies, policies and reporting. |

The classes use audited assertions and [Aggregate launcher](../reporting/ATF_Audit.md#aggregation-of-components-on-live-source) only complete the adapter when there is no explicit one. Display, historical and timekeeping suites are focused selections; they do not gather over the primary entry population.

Gradle selection of the application, engine and graphic library uses [Gradle audit bridge](ATF_GradleComponents.md) and are not implicitly included in the Maven aggregate. Each task publishes its own canonical HTML and reconciles invocations with temporary JUnit results; the presence of another selection report does not qualify for audit.

- **Contract:** [Jupiter producer controls](../../../atf-test-android/src/test/java/atf/android/component/AndroidComponentReportContractTest.java) and [Gradle bridge controls](../../../whist-lab-app/test-audit/src/test/java/atf/gradle/audit/GradleAuditBridgeComponentTest.java) qualify shared ownership, original failures, aborted runs, missing assertions and full long values. [Producer qualification](../reporting/ATF_Audit.md#governed-producer-inventory) remains separate from historical execution migration.

- **Launcher:** `-ComponentsOnly -ComponentSuite History` and `-ComponentRenderer fallback` restrict selection; `Display` is implicit. The report appears in `component-reports` of the external run, and `WORKING_STATE.json` identifies the snapshot and scope.
- **Compilation:** Maven profiles select tests on execution; the broad profile does not omit the historical sources in compilation.

## Measured renderer observations

`AndroidSurfaceObservation` reads laid-out Views, visible rectangles and `TextView.Layout` lines. `BoardLayout.observeSurface` supplies the actual seat Views; the caller binds header, fact-row, trump and card content explicitly. It does not submit expected layout plans as observations.

Whist's `GameScreen.observeTable()` binds the mounted page through `WhistSurfaceObservation`.

- [`mountedWhistViewsSupplyCurrentHeaderTrumpAndCardBindings`](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java) checks the header, facts, trump and current private and public card indices through actual View tags on controlled Android Views and Layouts. Detached cards leave the observed surface.
- Missing or duplicate mandatory roles fail before measurement.
- Replacing or leaving the screen disposes its original owner. A repaint during capture must fail the final epoch check.
- A late first-draw callback returns before changing the replacement table's listener. The current callback starts collection only once.
- Detaching the current table removes both collection listeners and suspends the visible interval. A replacement resumes that interval on its first draw, and deliveries from the old table cannot affect it. [Android collection evidence](../../../artifacts/qualification/collection-interruption/README.md)
- [`missingDuplicateClippedAndDisposedWhistBindingsAreRejected`](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/nativeproof/WhistBindingComponentTest.java) uses controlled Android Views to verify `STALE_RENDER_OWNER` when the owner is disposed during capture. Later captures fail before reading Views. [Device acceptance](../reporting/ATF_Display.md) checks the real rendering separately. [Run both controlled cases directly](../../../atf-ui-browser/tests/whist-native-bindings.test.mjs).

The compact Android qualification follows three consecutive collections at six seats. The settled captures verify the credited winner and the return to manual play after each trick. [Three tricks and turn handoff on compact Android](../../../artifacts/qualification/web-compact-android/README.md#compact-six-seat-third-trick)

```mermaid
flowchart LR
    NATIVE["Android View and Layout"] -->|measure| PORT["RenderedSurface"]
    PORT -->|inspect| ORACLE["Visibility and continuity oracle"]
    DOM["Existing DOM measurements"] -->|compare geometry| GEOMETRY["SurfaceContinuity"]
    ORACLE -->|normalize measured frames| GEOMETRY
    EPOCH["Owner and revision ticket"] -->|admit| NATIVE
```

<details>
<summary><strong>Legend: observation and expectation remain independent</strong></summary>

- The portable observation retains pixel frames, visible regions, text-line bounds and ellipsis.
- Density normalizes continuity once.
- The oracle rejects clipped content even when the expected and actual frame plans are equal.

</details>

- Capture on the Android main thread after layout. Pending layout, hidden or foreign Views and missing text layout are explicit failures.
- Keep the original `SurfaceEpoch` ticket in delayed callbacks. Replacing or disposing an owner invalidates it; ownership is checked before and after reading Views.
- Units own normalization and invalid-value combinations without Extent. Components execute the production Android adapter against controlled API responses and retain the measured fields and original refusals, without screenshots.
- API compilation and controlled responses do not certify Android glyph ink, fallback fonts or a consumer APK. Native acceptance remains required for the identified device, language and font profile.

## What keeps the native check

[Native graphical components](../../../whist-lab-app/app/src/androidTest/README.md) checks the Android class drawing in a real parent, no activity or match. Distinguishing between JVM and E2E flows; the internal text shall be applied prior to the evaluation of the pixels of the markings.

| Property | Remaining check on Android |
|---|---|
| Font and glyph | Actual measurement, fallback, increased text, clipping and a legible capture. |
| Window | Effective consumption of the insets, keyboard, clipping and navigation of the system on the target API. |
| Interaction | Tap accepted, focus, hit testing, animation and transition observed. |
| Composition | The same state contains all the necessary regions in the real raster. |

A formula change first runs the components; a change of rendering or integration with the system adds [focused native sanity checks](../reporting/ATF_Display.md). The results are external and identify the sources verified.

### Release evidence

[Release audit](../../../artifacts/README.md#reading-the-audit) indexes the component reports and signed APK flows for the current release. The Android adapter, app display and app history selections retain their own execution receipts.

Signed APK receipts identify the build hash and display profile for each flow. The [paired Chrome comparison](../../feedback/ATF_Platform.md#web-adapter-qualification) has its own acceptance criteria.

## Frontier of reusable UI components

[atf-card-table-ui](../../../whist-lab-app/atf-card-table-ui/README.md) has its own components for geometry, menu, editing and visible table models. Source Guards shall refuse to import engines or sessions into joint production and tests.

| Shared | Whist integration, maintained in the Whist app |
|---|---|
| Proportions, centering, regions and spacing | The order of the engine actors and the legality of the card. |
| Ordered and immutable acts, markings and identities | Bidding, trump, trick, score and restoration. |
| Widgets and selection ports | Snapshot → projection, original command and lifecycle. |

Same Whist tests run before / after extraction with preserved sources and identities. The rules and projections belong to the adapter of each game; the Whist bid or score classes do not move into the common suite just to reuse the drawing.
