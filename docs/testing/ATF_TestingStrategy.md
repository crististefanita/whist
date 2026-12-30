# Testing Strategy

<!-- atf-testing-strategy-owner -->

## Overview

[Testing index and executable selections](README.md)

| What do you need? | Where to start |
|---|---|
| Find a test for bidding, play, scoring or resume | [Product capabilities and evidence](#capability-evidence) |
| Identify a module and its executable levels | [Module × test level matrix](#detailed-module--test-level-matrix) |
| Select affected collections and verify reused evidence | [Selections and reuse](#selection-and-reuse) |
| Qualify an Android delivery or Web deployment | [Android testing](ATF_Android.md) · [Browser verification](../platform/ATF_BrowserPresentation.md#verification) |
| Audit a retained Android flow | [Offline release audit](../platform/ATF_ReleaseRetention.md#offline-retained-release-audit) |
| Verify native iOS behavior in the local simulator | [iOS engineering scope](../../ios/README.md). iOS release qualification remains parked. |

## From property to result

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    CONTRACT["Property"] -->|bounds| LEVEL["Minimum level"]
    LEVEL -->|selects| SUITE["Cases and resources"]
    SUITE -->|checks through| ORACLE["Independent oracle"]
    ORACLE -->|justifies| RESULT["Result and limits"]
```

<details>
<summary><strong>Legend: expectations precede presentation</strong></summary>

- The test derives expectations from a rule, invariant or independent implementation.
- Publication preserves captured results without rerunning the game or oracle.

</details>

<details>
<summary><strong>Policy changes, publication and new games</strong></summary>

A policy change adds [reserved assessment](../learning/README.md) after domain regressions. A change of publication requires [results audit](reporting/ATF_Audit.md), and reorganisation shall be verified by [Governance](../governance/README.md).

For another game, [admission of domain](../learning/ATF_GameTransfer.md) requires confirmed rules, permitted observation and oracle before the first components. The Whist collections and their mock retain the domain for which they were built; the new adapter qualifies for its own states and transitions.

</details>

## Common strategy

This guide owns the common test strategy. Area guides explain its application and test READMEs define selections and prerequisites; releases use the same strategy.

### Test levels

| Level | Boundary and inputs | Minimum evidence | Limits |
| --- | --- | --- | --- |
| Unit | One calculation or policy; typed examples, controlled time and independently derived expectations. | JUnit verdict for the rule and boundary. | Collaboration across modules or platform rendering. |
| Component | A public module or adapter boundary; real local implementation with controlled collaborators, legal fixtures and negative cases. | Controlled input, expected and observed values, and a refusal case. | A newly installed app or a live browser journey. |
| Integration | Real collaboration between modules, physical binaries or execution and publication infrastructure. | Execute the real boundary with the qualified dependencies and retain the result. | Every variant of an already isolated component contract. |
| E2E | A user command through the rendered application to its observable effect and persistence. | Use a named Android or browser profile. Retain the original receipt and essential captures. | Exhaustive rule, policy or geometry coverage. |

Choose the environment after the level. Component checks may launch Git, Node or a controlled subprocess. E2E observes a user action on the rendered application and preserves its outcome.

Before a platform probe, identify the APK or Web build and record the clean starting state. [Android testing](ATF_Android.md) · [Browser verification](../platform/ATF_BrowserPresentation.md#verification)

| Change | Main verification | Required completion |
|---|---|---|
| Rule, score or persistence | Unit checks for deterministic rules and calculations. Component checks for interactions and negative cases. | Use the smallest reproducible position or checkpoint, including one just before final scoring. |
| Geometry and display | Components for boundaries, intersections, centers and extreme populations. | Native sanity on distinct risk profiles: minimum/maximum hand, table seats and bidding. |
| Navigation or interaction | Component checks with fixtures and shared adapters for state and screen matrices. | One existing short E2E where the real platform transition matters. |
| Serialization and publication | Format contracts, negative evidence and offline replica. | The result identity, the Extent rendering and the availability of fallback shall be qualified separately. |
| Documentation and archiving | Governance, local links and integrity of the evidence moved. | Separately check the published version address and presentation snapshots. |

Components use an oracle independent of the calculation under test. Replay reads an existing trace and preserves its identity; republishing is not a new Android execution.

The selection follows the observable risk. [Display matrix](reporting/ATF_Display.md#minimum-matrix-by-risk) keeps geometric variations in the components and adds Android for font, gestures and actual composition; a new combination is added when it can distinguish a defect.

- **Isolation:** build in TMP and keep intermediate runs in the configured external store; native scenarios require exclusive reservation, an explicit initial state and data restoration.
- **Audit:** bind each verdict to sources, dependencies and executed binaries; checkpoints retain actions, expected/observed values, assertions and captures appropriate to the test level.
- **Rendering:** compare steps, disclosures and images with the trace; distinguish static inspection from actual browser interaction.
- **Limits:** an omitted test, incomplete diagnosis or publication failure remains explicit in the result file; it is not converted into functional PASS.

### Transfer of checks

- Identify the property and inputs that can falsify it.
- Run the matrix on the actual component implementation. Add a negative check for every refusal you transfer.
- Keep the minimal representative transition that genuinely crosses the platform boundary. Play up to two hands and use a legal prepared checkpoint for closing scores, final standings and Play again. [Transfer matrix](execution/ATF_Architecture.md#moving-the-checks-from-e2e-to-components)

## Detailed module × test level matrix

### Maven declarations

- `✅` means that live executable classes declare that level, directly or through a composed annotation.
- `—` means that no such executable declaration exists. It does not request an artificial suite or imply missing coverage.
- [Matrix governance](../../atf-tests/src/test/java/atf/tests/governance/source/TestLayerGovernanceTest.java) compares these rows with the JDK-parsed source inventory and rejects missing, duplicated or incorrect module entries.

<!-- atf-maven-level-matrix -->

| Module | Unit | Component | Integration | E2E | Owner and primary purpose |
|---|---|---|---|---|---|
| `atf-validation` | ✅ | ✅ | — | — | [Validation](../../atf-validation/README.md): public rule and evidence oracles; no application dependency. |
| `atf-test-android` | ✅ | ✅ | ✅ | ✅ | [Android verification](../../atf-test-android/README.md): clocks, ADB adapters, observations, report integration and installed-app journeys. |
| `release-tools` | — | ✅ | — | — | [Release tools](../../release-tools/README.md): root resolution, RAG admission, exact evidence hashes and release operation adapters. |
| `atf-tests` | ✅ | ✅ | ✅ | — | [ATF verification](../../atf-tests/README.md): binary consumers, adapter contracts, source/documentation governance and release qualification; the reporting owner captures screenshot-free browser continuity traces in Extent. |

<!-- /atf-maven-level-matrix -->

Each executable Maven class owns exactly one level. Suite classes describe selections; helpers, fixtures and publishers are not additional test invocations. The [syntax contract](../governance/README.md#test-declarations) defines how nested classes and composed annotations are inspected without running application code.

### Gradle and browser boundaries

These rows describe executable boundaries, not Maven annotations. Source-set ownership determines the reporting contract; the word “unit” in Android's host task name does not turn its component cases into isolated units.

| Module | Unit | Component | Integration | E2E | Ownership and executable selection |
|---|---|---|---|---|---|
| `whist-lab-app/card-table-core` | ✅ | ✅ | — | — | `unitTest` checks viewport thresholds, glyph fitting, normalization and snapshot ownership; `test` owns portable models, combined geometry, text roles and negative controls. [Core](../../whist-lab-app/card-table-core/README.md) |
| `whist-lab-app/atf-card-table-ui` | — | ✅ | ✅ | — | `testDebugUnitTest` checks native adapter contracts. Focused instrumentation qualifies real widgets separately; no full resolution E2E matrix. [Android renderer](../../whist-lab-app/atf-card-table-ui/README.md) |
| `atf-ui-browser` | ✅ | ✅ | ✅ | ✅ | Isolated frame, suit-role and viewport units; shared Java projection and controlled DOM/clock components; one explicit short browser sanity flow checks wiring. [Web renderer](../platform/ATF_BrowserPresentation.md#verification) |
| `whist-lab-app/whist-presentation` | — | ✅ | — | — | Game-specific portable projection; existing APK/Web component providers preserve catalog, checkpoint and presentation case identities. |
| `whist-lab-app/app` | — | ✅ | — | — | Commands, bidding, display, history and achievement primary tasks test Whist projections and lifecycle without a device. Installed-app journeys are owned by Maven's Android E2E module. |
| `whist-lab-app/game-core` | ✅ | ✅ | — | — | Search work accounting and score arithmetic at unit level. Rule and checkpoint collaboration at component level. AI learning has separate opt-in collections. |
| `whist-lab-app/ai-lab` | — | ✅ | — | — | Independent player and offline policy comparisons on legal fixtures and reserved deals. |
| `whist-lab-app/test-audit` | — | ✅ | — | — | Capture, evaluated assertions and report/JUnit reconciliation; test-only dependency. |
| `atf-ui-browser/pages` | — | ✅ | — | — | Static-host engine and browser storage boundary through the owning Maven adapter collection; no native iOS acceptance. |
| `atf-ui-browser/whist` | — | ✅ | — | — | Whist Web engine, projection and storage contracts through Maven adapter components. |
| `whist-lab-app/card-table-names` | — | — | — | — | Shared naming vocabulary checked through game-core consumers; no independent source suite is declared. |
| `whist-lab-app/ios-bridge` | — | ✅ | — | — | Portable JVM state/checkpoint contracts and Android human-advice regression; native iOS release delivery remains parked. |
| `ios/` | ✅ | ✅ | — | ✅ | Host staging/admission units, one shared conformance driver in the real WebKit Worker, independent translated-engine reference components, one two-hand native journey and short matched-checkpoint rendering acceptance. Paired Android display acceptance remains unqualified. [Native scope](../../ios/README.md) |

| Shared responsibility | Executable contract |
|---|---|
| Module mapping | Android maps to the existing `atf-card-table-ui` directory; Web maps to `atf-ui-browser`. Java packages remain stable. |
| Neutral fixtures | Core's immutable logical observations and continuity oracle contain no game rules. Whist supplies legal schedules and public projections. |
| Unit output | Isolated `unitTest` cases keep JUnit diagnostics without Extent. |
| Component output | Capture preconditions and evaluated expected/actual comparisons in canonical Extent; no continuity pictures. |
| Component matrix | Resolution, density, text scale, language, legal hand sizes, actors and winners. |
| E2E selection | One explicit sanity flow and one readable viewport, at most two hands and four normal captures; preserve the first failure separately. |
| Admission and publication | Reject matrices or long plans before startup, then reconcile actual rounds and image references before HTML publication. |
| Rendering limit | Equal policy plans do not qualify native font painting. [Continuity and adapter contract](components/ATF_TableContinuity.md) |

### Consumed binary libraries

<details>
<summary><strong>Consumer checks and ownership limits</strong></summary>

| Library | Local verification | Ownership limit |
|---|---|---|
| Core | Public API and binary identity through Maven consumers. | Producer unit/component suites are outside the local reactor. |
| Reporting | Captured inputs, original comparisons, English Extent structure and exact invocation coverage. | HTML presence alone does not prove interactive readability or a fresh application journey. |
| Console | Consumer integration and diagnostics. | Consumer tests do not replace the producer's source tests. |
| Mock | Consumer behavior with deliberately controlled boundaries. | Mocked outcomes remain explicit inputs, never fabricated live evidence. |
| Test Kit | Layer, assertion and suite contracts through local consumers. | The versioned JAR/POM pair defines the local dependency. |

</details>

The [binary library index](../../lib/README.md) owns versions and provenance. Shared UI source modules remain in this checkout; exported AAR/JAR consumers verify the same delivered bytes and test archive instead of copying producer sources.

<a id="capability-evidence"></a>

## Product capabilities and evidence

Start with a player-visible behavior. Each row links to the smallest existing check that can prove the stated boundary.

| Capability | Level and task | Existing proof | Evidence |
| --- | --- | --- | --- |
| Setup and variants · Defaults and retained choices for the selected game profile | Component · `:app:testDebugDisplayComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/screens/MatchSetupComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Bids · Legal recommendation and manual selection at each seat | Component · `:app:testDebugBiddingComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/bidding/HumanBidMatrixComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Play · Following suit, mandatory trump and trick winner | Component · `:game-core:quickRegressionTest` | [Source case](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/RomanianWhistRulesTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| AutoGame · Automatic play stops at the current hand’s score | Component · `:app:testDebugCommandsComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/AutoGameHandComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Scoring · Exact bonus and symmetric penalty across legal outcomes | Unit · `:game-core:unitTest` | [Source case](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/scoring/RomanianScoringUnitTest.java) | [JUnit output](execution/ATF_Collections.md#offline-execution-from-the-project-root) |
| History · Played hands preserve known score outcomes and unknown legacy values | Component · `:app:testDebugHistoryComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryOutcomeComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Resume · A saved checkpoint restores bidding, mid-trick and final scores | Component · `:game-core:regressionSessionTest` | [Source case](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/session/GameSessionTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Achievements · A restored hand cannot award progress twice | Component · `:app:testDebugAchievementsComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/achievements/WhistContractAchievementsComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |
| Final standings · Ranking and replay follow the completed match checkpoint | Component · `:app:testDebugCommandsComponents` | [Source case](../../whist-lab-app/app/src/test/java/ro/whistlab/app/persistence/GamePersistenceRankingComponentTest.java) | [Component receipts](components/ATF_GradleComponents.md#acceptance-and-retention) |

<a id="one-trick-proof"></a>

### One trick from decision to display

Read the trick outcome at three layers. The Android component verifies the collection state before rendering.

| Stage | What the existing check establishes |
| --- | --- |
| Public information | [Policy observation](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/ai/information/BlindPolicyObservationTest.java) checks that the policy sees the actor’s hand and public seat state. |
| Legal card and winner | [Game rules](../../whist-lab-app/game-core/src/test/java/ro/whistlab/core/rules/GameRulesTest.java) check following suit and winner selection with and without trump. |
| Visible result state | [Android trick collection](../../whist-lab-app/app/src/test/java/ro/whistlab/app/lifecycle/CompletedTrickOwnershipComponentTest.java) checks that the collection retains each card and the engine’s winner. |

### Score, history and resume

| Level | Verification boundary |
|---|---|
| Unit | `:game-core:unitTest` verifies score arithmetic with an independent expectation and JUnit output. |
| Component | Restore a controlled legal checkpoint and compare the named player's bid, tricks, hand points and cumulative total with explicit expected values. Check wrong-seat, wrong-total and stale-hand inputs. Extent retains the input, comparisons and verdict without screenshots. |
| E2E | Observe the real score or resume route and one representative visible value. Reuse an existing hand or a legal late-game checkpoint, with at most two played hands. |

<a id="shared-presentation-and-test-ownership"></a>
<a id="ui-three-module-plan"></a>

## Shared Android–Web contracts

`card-table-core` carries portable contracts and the bulk of display component combinations. Android and Web adapters own rendering and platform observations; Whist owns legal cases and public projections.

| Property | Common component proof | Remaining platform acceptance |
|---|---|---|
| Table placement and scaling | Shared placement policies with explicit available regions, text scale and legal player/card populations; verify containment and fixed seats across phases. | Native insets, adaptive browser viewport and actual font measurements. |
| Card feedback and collection | Same gesture sequence, rejected/recommended card and cancellation cases; controlled time verifies event order. | Touch targets, rendered card faces and intermediate animation frames. |
| Profile and resumed game | Real codec, legal engine checkpoints, cancellation, invalid inputs and idempotent restoration. | Storage reopening and platform lifecycle callbacks through visible controls. |
| Bidding and score history | Shared rule inputs, manual selection, total score, series markers and localized models. | The visible confirmation, readable final rows and accessible controls. |

Use the [adapter contract](components/ATF_DisplayComponents.md) to identify the same cases on both platforms. Sharing expected values without exercising each adapter is insufficient; comparing a mock screenshot with another mock does not establish rendered parity.

<a id="selection-and-reuse"></a>

## Selections, reuse and test-change admission

1. Use the real Git diff and the [executable dependency model](execution/ATF_CollectionExecution.md#executable-dependency-selection) to identify changed paths and their collection owners.
2. Review protected test changes against their exact base and paths. Admit the source declarations of positive and negative proof selectors before copying sources or dependency caches and before Maven.
3. Require one unambiguous declared instance `void @Test` method in component scope. Dynamic factories/templates, parameterized/repeated tests, overloads and unresolved annotation composition are not static proof selectors. See [selector admission](../governance/ATF_TestChanges.md#early-source-control-admission).
4. Compile once for the required controls, then reconcile actual JUnit discovery and outcomes with each declared selector. Source eligibility does not authorize missing, skipped or failing invocations.
5. Reuse only admitted evidence for unchanged owners and preserve the original invocation identities and report bytes. Reassess documentation-only drift against both snapshots. Preserve a failed aggregate and its original cause.
   Original source-control proofs may continue across admitted editorial commits without changing their execution identity; current documentation governance still runs. [Proof continuation](../governance/ATF_TestChanges.md#editorial-continuation-of-original-proofs)
6. Execute missing or invalidated collections and publish their comparisons with a new source-bound receipt. The read-only RAG evaluator decides whether the required population is qualified.

Primary suites own disjoint populations. Focused selections retain their primary parents; running a case through both entry points does not create two unique cases. The [suite catalog](../../config/atf-test-suites.json) and [component-owner inventory](../../config/atf-component-collections.json) are executable inputs, not historical result lists.

## What does it mean checked

| Verdict | Evidence | Limit |
|---|---|---|
| Execution | Actual cases evaluated the contract and relevant refusals, preserving the original cause and cleanup. | A green test does not prove that all its comparisons have been published. |
| Published data | Captured invocations and comparisons remain with their correct owner, including the inputs and observations needed to understand them. | The presence in HTML does not prove that the data are accessible in the report interface. |
| Rendering | HTML identified by hash is checked detached: folding sections, last row, navigation and full image when there is. | The report review does not reexecute the application or the oracle. |

The [audit contract](reporting/ATF_Audit.md) owns these checks. Each run verdict declares its scope; static inspection or a probe of one owner does not qualify the entire interactive tree.

<details>
<summary><strong>Invocation counting, reports and closure</strong></summary>

- **Population:** class, method and parameterized invocation identify a case; assertions, checkpoints and played hands are distinct units.
- **Overlap:** running a class individually and through a suite, or publishing the same selection in Extent and fallback, does not add unique cases.
- **Reporting:** component selections and E2E publish aggregate Extent reports on the suite or stated purpose, with comparisons captured during the test. JUnit results and captures are part of the selection audit without replacing the comparison data; unit tests remain a separate category.
- **Closure:** reconcile executed and requested selections; a missing case, an abort or a relevant omission is explained prior to the qualification.

</details>

## Results on versions

| Entry point | Responsibility |
|---|---|
| Strategy and matrix | Minimum level, risk selection, owner and acceptance conditions. |
| Test README | Selected classes or suites, prerequisites, controls and interpretation of the result. |
| [Published Android release](../../artifacts/README.md#reading-the-audit) | Candidate APK, qualified component selections, real Android flows and original or reused execution receipts. |
| [Web dossier](../../artifacts/WEB/README.md) | Browser components, short delivery observations and the separate status of platform parity. |
| Live-source run | Results for the tested commit, fixture and adapter. The run receipt identifies its scope independently of the published release. |

A canonical report is an identified selection. Focused suites are declared subsets of primary selection; the same invocation executed through multiple entries is counted once in the single population.

<details>
<summary><strong>Evidence navigation, retention and delivery</strong></summary>

- **Navigation:** component and E2E have distinct entries to canonical HTMLs of the selections.
- **Content:** unit results use JUnit. Component Extent keeps inputs and expected/observed values without screenshots. Short E2E uses inline Base64 captures for the selected observation points. Audit data retains its identity and provenance.
- **Retention:** remove separate copies after data reconciliation and detached-HTML verification. Unique unmigrated data blocks final acceptance and remains explicitly identified.

- **Version:** [Release catalog](../../artifacts/README.md) links results, captures and limits; this guide keeps the generic strategy. History follows [retention policy](../platform/ATF_ReleaseRetention.md).

- **Process:** [delivery index](../../artifacts/index.json) selects the active dossier. The [delivery contract](../platform/ATF_AndroidDelivery.md#folder-of-a-version) owns its structure and publication.

</details>

## Execution and audit

- Configure [external evidence and temporary roots](../../scripts/README.md) before launching [collections and commands](execution/ATF_Collections.md). Keep build output, profiles and snapshots in those roots.
- Reconcile JUnit invocations with the captured comparisons. Publish separate canonical English Extent reports for component and E2E selections. Reserve inline images for focused E2E observations and preserve original failure causes.
- Record the count, hashes, elapsed time, failures and reuse decisions in the external audit. An archived journal preserves the original result. A new interaction needs an execution receipt.

[Test architecture](execution/ATF_Architecture.md) · [Reporting contract](reporting/ATF_Audit.md) · [Release qualification](ATF_ReleaseQualification.md) · [Quality governance](../governance/README.md)
