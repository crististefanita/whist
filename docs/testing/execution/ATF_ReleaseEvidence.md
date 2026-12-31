# Release evidence selection and admission

## Overview

Select the required owners from the protected diff, then admit original evidence against its inputs, runtime and freshness boundaries. Qualification and publication remain with the release entry guide.

- [Entry guide](../ATF_ReleaseQualification.md)

## Selection of diff tests

Calculate the selection before the build, from the snapshots copied by the inventory launchers.

- For a new version, the base is the current edition of `artifacts/index.json`.
- When reassessing a retained version, the base is the previous edition of the same catalogue.
- The base shall be published and qualified, with the inventory of sources linked by hash to the manifest.

The checked-in `main` snapshot is the release source of truth. Selection compares its pinned files with the latest published source inventory in `artifacts/index.json`; ownership is derived from declared module boundaries, not release labels or a manually chosen list.

### Component ownership and evidence reuse

A suite is reusable only when its original passing receipt, report and source inventory are valid and the complete set of inputs owned by that suite has the same hashes as the candidate. An unchanged module therefore does not rerun just because another module, documentation or an independent test harness changed.

```mermaid
flowchart LR
    DIFF[Candidate diff] -->|classify| OWNER{Known owner?}
    OWNER -->|single package| GROUP[Owning suite]
    OWNER -->|shared dependency| USERS[Dependent suites]
    OWNER -->|unknown path| ALL[All suites]
    GROUP -->|hash inputs| HASH{Inputs unchanged?}
    USERS -->|hash inputs| HASH
    ALL -->|fail closed| RUN[Run selected suites]
    HASH -->|valid evidence| REUSE[Reuse receipt and Extent]
    HASH -->|changed or stale| RUN
    RUN -->|bind report| SEAL[Candidate snapshot]
    REUSE -->|preserve provenance| SEAL
```

<details>
<summary><strong>Legend — suite ownership and evidence decisions</strong></summary>

- Each arrow names the decision it represents.
- Reuse still requires matching input hashes and a valid original receipt.

</details>

| Input boundary | Selection rule |
|---|---|
| App package declared in `config/gradle-app-collections.properties` | Run its owning collection and framework governance; keep other app collections reusable when their inputs match. |
| Shared game core, names, Android UI module, Gradle configuration or common library | Invalidate every suite that consumes that dependency. |
| Maven infrastructure, release policy, suite ownership or evidence tooling | Run the [ATF owner collections](ATF_CollectionExecution.md#independent-atf-component-owners); product suites remain eligible for reuse when their inputs are unchanged. |
| Markdown-only guides or release-dossier bytes | Run the editorial/payload owner and any declared rules or library-guide dependency; reuse other owners after hash verification. |
| `config/documentation-editions.json` inventory only | Record `DOCUMENTATION_EDITIONS` as an always-run RAG check; keep Maven component evidence reusable. Changes to the evaluator, policy or document content retain their existing ownership rules. |
| New, unknown or ambiguously owned path | Fail closed and run every component group. |
| `versionCode`/`versionName` only | Reuse product evidence only when the published baseline is qualified and exact reconstruction proves that replacing those two fields restores the original build-file hash. Governance still runs. |

Reuse is decided per suite, not per release. A passing run from another source fingerprint is insufficient: the original receipt must match the suite input hashes, Extent bytes, outcome counts and source provenance. Missing, failed, stale or mismatched evidence selects a fresh run.

The bilingual inventory is not a Maven suite input: every RAG evaluation checks it and records that gate beside each affected reuse decision. This keeps the documentation inventory governed without recompiling unrelated framework tests.

<details>
<summary><strong>Calculate the release test selection</strong></summary>

```powershell
$ProjectRoot = (Get-Location).Path
node .\atf-tests\tools\plan-release-tests.mjs $ProjectRoot $SourceSnapshotDir `
  $SourceInputsFile $ReleaseVersion $SelectionFile
```

</details>

Configure machine-specific paths per workstation and keep generated files outside the source tree.

- `WHIST_EVIDENCE_ROOT` selects the default report and archive root.
- `WHIST_QUALIFICATION_TEMP_ROOT` selects the isolated source, build and component-suite temporary workspace.
- `ANDROID_SDK_ROOT` or `ANDROID_HOME` identifies the Android SDK.
- If unset, evidence uses the current user's local application data and qualification uses the operating system's temporary root.
- Launchers reject a temporary root inside any checkout.

`$SourceInputsFile` is the JSON list from [Get-AtfSourceInputs.ps1](../../../scripts/Get-AtfSourceInputs.ps1), outside snapshot and checkout. `$SelectionFile` is a new external output file. The result lists added, modified and deleted paths, applied rules, mandatory suites and required E2E groups. [Selector rules](../../../atf-tests/tools/release-test-scope.mjs)

| Result | Action |
| --- | --- |
| RO/EN help | `HowToPlay.java` and related guide content run in the rules suite. Screen, navigation and engine-rule changes retain their flow gates. |
| Editorial change | Run governance and reuse compatible evidence for other suites. E2E can remain `NOT_RUN` with a reason. |
| Bidding change, table, score, profile or other identified flow | Select the native samples indicated in `requiredE2eGroups`. Component tests shall remain mandatory for their contracts. |
| Product path or unclassified shared entry | Select all the flow samples provided by the selector and check the component perimeter. |
| Android version increment | E2E exemption applies only if replacing exactly `versionName` and `versionCode` reproduces the published build-file hash. Check component evidence against its own inputs separately. Maintenance increments `y`; behavior or structural changes increment `x` and reset `y` to zero. Major `1` requires an explicit policy change. |

Browser unit sources stay in component qualification. An addition to `.gitattributes` qualifies as report storage maintenance only when removing the exact managed binary report rules reproduces the published SHA-256.

In the `schemaVersion: 2` qualification plan, keep `releaseVersion`, `scope`, `componentGroups` and `userFlowChanged` from the selection.

- Complete `channel`, `declaredPlatforms`, `changeRisk` and `e2e`. The plan may require further evidence.
- For `e2e.status: PASS`, list passing groups in `e2e.groups`, including every group required by the diff.
- The evaluator recomputes selection and rejects a different baseline, understated flow impact or missing group.

Use the calculated selection when launching the components. `$PreviousComponentEvidence` indicates the folder with the evidence available for reuse.

<details>
<summary><strong>Launch the selected component groups</strong></summary>

```powershell
$Selection = Get-Content -LiteralPath $SelectionFile -Raw | ConvertFrom-Json
.\scripts\run-component-suites.ps1 -SourceRoot $ProjectRoot -PinnedSourceInputs $SourceInputsFile `
  -Groups $Selection.componentGroups -ReuseFrom $PreviousComponentEvidence
```

</details>

`runComponentGroups` identifies affected suites against the published baseline. The launcher verifies each evidence group's original sources before deciding which groups actually run.


## Visual contracts and mandatory flows

The [visual contract registry](../../../atf-tests/tools/visual-change-contracts.mjs) narrows native selection only after verifying the source bytes before and after a change. Every changed path contributes its own required flows; the final selection is their union.

See the [active contract matrix](../ATF_ReleaseQualification.md#visual-contracts-and-mandatory-flows) for the exact component owners and native flows.

- [Source admission](../../../atf-tests/tools/visual-contract-sources.mjs) reconstructs the baseline from its pinned Git commit and verifies both SHA-256 values. Uniform checkout EOL conversion is admitted only when it reproduces the recorded baseline hash.
- All non-literal source text must remain equal. Added methods, expressions, changed names, missing owners, added or deleted contracts, invalid text and unavailable source bytes retain all native flow gates.
- Mixed bidding, persistence, scoring, profile and achievement changes add their existing flows. Unknown runtime files and changed binaries, including a repackaged AAR or JAR, retain the conservative selection.
- Component selection and evidence reuse keep their existing dependency boundaries. A `PROVEN` visual classification proves literal-change eligibility; it does not mark a native test as passed.

```mermaid
flowchart LR
    DIFF[Pinned diff] -->|verify bytes| PROOF[Literal proof]
    PROOF -->|select| VISUAL[Visual sanity]
    DIFF -->|unproven| FULL[Conservative flows]
    VISUAL -->|combine| UNION[Flow union]
    FULL -->|combine| UNION
    UNION -->|require| NATIVE[Signed APK evidence]
```

<details>
<summary><strong>Legend: selection and execution</strong></summary>

- Each path is classified independently.
- Verified constants select their component owners and signed-APK sanity; other changed paths retain their own mandatory flows.
- The evaluator recomputes the selection and rejects omitted native evidence even when all components pass.

</details>

[Component contracts](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/VisualContractScopeComponentTest.java) cover the literal proof, mixed changes, fallback decisions and the real planner with mock repositories. Native timing remains separate: `e2e.prepare-device`, `e2e.run.<group>` and `e2e.extent-evidence` record profile preparation, scenario execution and evidence validation; selection alone does not prove elapsed-time savings.


## Re-use of component evidence

The evaluator compares the added, deleted and modified files. [Scope suite](../../../atf-tests/tools/component-evidence-scope.mjs) determines what differences can affect the result.

- Governance checks the complete inventory.
- Shared-UI components have their own scope. Consumer-only changes can reuse the library report; library sources, tests, resources, compile configuration and audit bridge remain in scope.
- Independent Maven modules can reuse results after Android-UI-only or Web-only changes when dependencies are unchanged. Known native collections also exclude the separate browser module; governance still runs, and changes to their own inputs, JVM libraries or unknown paths require execution.
- Game Gradle collections follow jointly compiled code and configuration. Documentation and other-suite-only files do not invalidate them; unknown paths conservatively select `RUN`.

| Decision | Action |
|---|---|
| `MATCH` | Use execution with identical inventory. |
| `REUSE` | Keep original Extent HTML, receipt and execution fingerprint; every difference is outside suite scope. |
| `RUN` | Run the selection and inspect affected inputs in the decision. |
| `INVALID` | Recover original evidence or execute the selection if the Receipt, provenance or report cannot be validated. |

- `componentEvidenceOrigin` identifies the original `reports/component/snapshots/{id}/` directory. Retain `source-inputs.json`, `source-provenance.json`, `source-component-run.json` and, when declared, `release-inputs.json`.
- For a new candidate, the evaluator compares the catalog with the release inventory of `atf-tests-documentation` or the legacy monolithic `atf-tests` owner. Older provenance without that inventory can support other suites within their dependency boundaries.
- Extent HTML and `execution.json` retain canonical suite paths and belong to the candidate's integrity inventory.
- A partially failed aggregate run can supply passing groups when sources remain stable. Every mandatory group still needs its own valid evidence.
- The launcher accepts only catalog groups. `-ReuseFrom` takes a prior component run or `reports/component` directory with original receipts.
- `component-reuse.json` records decisions and snapshot IDs. Retain it with Extent, execution receipts and original snapshots. Set `componentEvidenceOrigin` per reused group and `androidComponentsReceipt` relative to `reports/component` for the Android-component gate. [Launcher contract](../../../scripts/README.md)

<a id="resume-with-the-published-baseline"></a>

### Resume with the published baseline

Use `-ResumeFrom $CandidateAttempt -ReuseFrom $PreviousComponentEvidence` with the same pinned candidate and catalog. The launcher checks the candidate attempt first and records `evidenceSource: FALLBACK` for groups evaluated against the second source.

```mermaid
flowchart LR
    START[Identical candidate snapshot] -->|inspect| STATE{Group evidence in candidate attempt}
    STATE -->|PASS and valid seal| KEEP[Carry original]
    STATE -->|Failed or partial| RETRY[Admit invocation checkpoint]
    STATE -->|Group absent| ARCHIVE[Check previous release against diff]
    ARCHIVE -->|PASS and unchanged inputs| KEEP
    ARCHIVE -->|Affected inputs or missing proof| RUN[Execute the selected group]
    RETRY -->|Admitted Maven captures| FAILS[Execute unresolved identities]
    RETRY -->|Runtime population still open| DISCOVER[Discover pending runtime cases]
    DISCOVER -->|Adds identities within admitted owners| FAILS
    RETRY -->|No invocation checkpoint| RUN
```

<details>
<summary><strong>Legend — Release and candidate evidence</strong></summary>

- An attempted group stays bound to its candidate result. A previous release PASS cannot replace its failure or partial captures.
- On an identical snapshot, [invocation recovery](ATF_CollectionExecution.md#invocation-recovery) keeps static PASS captures even when runtime case discovery was interrupted.
- For a version-only change, reconstruct the previous edition build exactly. When that edition already qualified older evidence, check the hashes of the origin inventory, provenance, execution receipt and report. The exception covers the Android version declaration only.
- The 0.28.0 checkpoint replay admitted eight Gradle groups with 686 cases from 0.27.0. Two candidate collections with failures stayed in the recovery selection.

</details>

<a id="post-publication-component-provenance"></a>

- A Reporting package change admits **reviewed methods** only after checking the archived live reconciliation, consumer control and JAR/POM hashes.
- Methods with changed inputs run.
- Methods without a reviewed input set run across this package change.
- A Reporting-only pin refreshes the Maven reporting consumers and the Gradle test-audit fixture.
- The renderer-neutral validation collection can carry its unchanged evidence.

### Component provenance after publication

- Evaluate component reuse with the dependency providers, policy and reader seals from the qualified source snapshot. Verify their bytes against the qualified source inventory before admitting the original receipts and reports.
- Apply the same source checks before and after publication. A later validator revision can verify earlier evidence against its qualified snapshot. A changed provider or reader in that snapshot stops reuse until the difference is resolved.
- Read live GitHub retention from the published catalog. The [published dossier seal](../../platform/ATF_ReleaseRetention.md#sealing-publication-before-inventory) checks the released payload separately from component provenance.


- LangGraph also pins the Git refs used by the verdict. Refresh the refs and check both editions before starting the graph. A changed ref requires a fresh evaluation of the same sealed evidence. Collect GitHub inventory immediately before the post-publication verdict.

## Native execution and validator provenance

Native reports retain their original APK, execution commit, source fingerprint, scenario and captures. The [source admission](../../../atf-tests/tools/android-e2e-provenance.mjs) separates those execution facts from the content-addressed revision of the running Node validator. Validation never relabels an old receipt with the current commit.

| Input family | Reuse boundary |
|---|---|
| APK and runtime | Identical APK SHA-256 and Android runtime input fingerprint; changed game sources, native binaries, resources or unknown inputs require a new flow. |
| Scenario | Flow selection, API, display profile, responsive matrix and shared native inputs remain identical. A change isolated to `AutoGameReleaseScenario.java` selects AutoGame and keeps the original receipts for other flows with the same APK. |
| Validator | Top-level Node modules under the release-tool directory have their own observed revision; changing them triggers validation, not native execution. An optional `validatorRevision` in the E2E request or plan pins that revision. |
| Extent report | The audit checks the name, expected value, observed value and outcome in the decoded HTML cells of the owning checkpoint. A changed value fails evidence admission. |
| Editorial metadata | Documentation and the bilingual review record can change without changing native runtime identity. |
| Web-only module | `atf-ui-browser/` stays outside the Android build graph. Its changes may preserve APK evidence only with identical APK bytes and unchanged native and scenario inputs. |
| Verification-only inputs | Maven `atf-tests/src/test/` and `atf-validation/src/test/`, plus the exact `config/atf-component-dependencies.json` reader policy, may change with identical APK bytes, unchanged native build inputs and unchanged scenarios. The validator records a separate admission and preserves original execution bytes and commit. Other configuration, binaries, runtime and unknown paths remain conservative. |
| Original evidence | Preserve receipt, report and isolation bytes. Each group owns `source-provenance.json`; groups share the original source-input document under its fingerprint. |

[Component contracts](../../../atf-tests/tools/android-e2e-runtime-scope.test.mjs) check the browser build boundary, input addition, modification and removal, and reject mixed native or unknown changes. Original fingerprint fields remain intact; the current validator records a separate `runtimeAdmission` with changed paths and the unchanged Android fingerprint. Diff-derived mandatory flow selection remains unchanged.

- The [AutoGame contract](../../../atf-tests/tools/android-e2e-provenance.test.mjs) checks the selected flow and original receipt bytes. `scenarioAdmission` records the changed path and affected flow.

New executions record that provenance automatically. For older schema-2 evidence, export from the original qualified directory into a fresh external run containing `e2e-request.json`, then import into the prepared candidate. The export preserves original bytes and flattens prior reuse to the first execution snapshot.

- `prepare-android-e2e.mjs export <original-edition> <external-run> <group>` prepares the bundle. `apply-android-e2e.mjs <prepared-candidate> <external-run>` validates and imports it. The normal planner and evaluator recheck runtime, scenario, validator pin, payload hashes and original captures; old evidence without sufficient provenance keeps the conservative `RUN` decision.

- `prepare-android-e2e.mjs inspect <edition> <external-run>` performs the same read-only admission for the request in that run. Its profile is a recorded-evidence consistency check; a new release still requires the profile selected by RAG. Missing snapshots, forged validator fingerprints, changed runtime or scenario inputs and damaged captures block reuse.


## Native samples and Android gates

User-visible flow changes require focused E2E for the affected flow. Achievement-catalog acceptance opens the signed APK screen, checks local progress and returns home; components retain threshold, replenishment and popup-persistence oracles.

- Platform gates require hash-linked receipts for components, APK build, identity and signature.
- Published qualification requires a verified download in the declared mode: `AUTHENTICATED` or `ANONYMOUS`.
- The [launcher capability probe](../../../scripts/AtfLauncherCapabilities.ps1) checks tool availability in component qualification. Unmapped scripts retain the conservative native selection.
- Unchanged flow: E2E can remain `NOT_RUN` with explicit justification.
- Changed flow: require passing E2E evidence for its selected groups.
- `NOT_RUN` never counts as a passing result.


## Evidence freshness

Freshness policy reads UTC timestamps with milliseconds and a `Z` suffix. Expiry occurs exactly at the deadline; missing, invalid or future timestamps block new actions.

| Evidence | Window | When a new observation is obtained |
|---|---|---|
| Android preflight | 5 minutes after successful ADB, boot and profile checks | Before protected actions when expired or when lease, serial, ADB route or requested profile changes. |
| Post-publication GitHub inventory | 15 minutes after stable branch, tag and asset rereads | On expiry or catalog, tag, release, asset or access changes. Collect a fresh observation. |
| GitHub rotation preflight | 5 minutes after download confirmation and branch/latest reread | Immediately before retirement; honor `expiresAtUtc` and repeat verification after state changes. |
| Hash-pinned artifacts and evidence | No time-only expiry | Reverify when bytes, sources, scenario or required identity changes. APKs, signatures, reports, captures and historical download receipts retain their audit value. |

The [executable policy](../../../release-tools/config/release-platform-rag-policy.json) defines these windows. RAG rechecks GitHub inventory freshness at the end of current evaluation; historical revalidation uses the original verdict and pinned evidence.

Measure repository catalog validation and report handoff in separate intervals. Bind both observations to the report and JUnit originals so elapsed time can be compared without changing the execution identity. [Report rotation timing evidence](../../../artifacts/qualification/report-rotation/README.md)

<a id="web-verdict-evidence"></a>

## Web verdict evidence

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    TAG["Publication receipt"] -->|pins publication| CHECK["Verify evidence binding"]
    PLAN["Original execution and runtime"] -->|pins observations| CHECK
    CHECK -->|admits the report| RESTORE["Browser verdict"]
    CHECK -->|detects mismatch| STOP["BLOCKED"]
```

<details>
<summary><strong>Legend — Web verdict and evidence</strong></summary>

- `OPEN` retains the historical publication and observations.
- `BROWSER_QUALIFIED` requires a sealed browser receipt for the primary E2E and passing original comparisons.
- A Web action timeout records a `FAIL` step. It keeps the original cause and the last available browser state, with the capture point identified.

</details>

| Evidence | Admission |
| --- | --- |
| Publication | Registered receipt with `PASS`, source commit and workflow run. Match the build ID when present. Qualified browser evidence also binds the URL. |
| Browser receipt | `WHIST_WEB_BROWSER_EXECUTION` schema 1 binds report ID, verdict, validator commit, report SHA-256 and publication receipt SHA-256. |
| Original execution | Seal the original steps and each expected and observed comparison. Record browser name, version, platform and mode. |

[Dossier verifier](../../../atf-tests/tools/web-release-dossier.mjs) · [Retained Web dossier](../../../artifacts/WEB/README.md)
