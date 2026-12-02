# Qualification execution and recovery

## Overview

The runner owns staging, preflight, invocation checkpoints and recovery. The RAG evaluator consumes the resulting evidence; it does not execute or publish the candidate.

- [Entry guide](ATF_ReleaseQualification.md)

## Orchestration and the LangGraph adoption gate

The production RAG path is deterministic: Git inventory selects owners, the PowerShell runner stages and executes only missing or invalidated suites, receipts checkpoint accepted work, and the Node evaluator reads the completed dossier. LangGraph is not a production dependency or a verdict engine. Its official model adds explicit nodes and checkpoint boundaries; it does not make Maven or Gradle compilation faster, and a resumed node may repeat work from its start.

Operational controls:

- Both qualification launchers prepare the configured `WHIST_EVIDENCE_ROOT` before staging and reject a root inside the source checkout. Node fixtures also create a missing configured parent themselves, so direct and RAG-launched tests have the same filesystem precondition.
- `AtfRagGovernanceSuite` has a closed selection contract for schema admission, provenance, Android/GitHub preflight, diff selection, launcher isolation, report integrity and publication sealing. Its contract test rejects missing gates and unrelated/live distribution checks.
- The runner requires one Extent HTML, copies it to `component-extent.html`, and records its byte count and SHA-256 in `governance-report-manifest.json`. JUnit sidecars remain available for invocation diagnostics.
- Component reuse currently operates at the declared selection boundary. If a selection fails, a passing isolated rerun does not replace its failed group receipt; rerun the complete selection or keep qualification blocked. Selective JUnit recovery requires a source-bound reconciliation receipt and a new Extent report that links the original failure and retry outcomes without rewriting either report.
- Before resuming a persisted graph, read and validate its run ID and source fingerprint. Reject a mismatch without consuming the pending checkpoint or entering a side-effecting node.

```mermaid
flowchart LR
    DIFF[Git diff and pinned inputs] -->|pins| SELECT[Diff ownership]
    SELECT -->|checks| REUSE[Verify prior receipt]
    SELECT -->|selects| RUN[PowerShell stage runner]
    REUSE -->|verifies| IMPORT[Reuse original evidence]
    REUSE -->|rejects| RUN
    RUN -->|checkpoints| CHECKPOINT[Hash-bound invocation checkpoint]
    IMPORT -->|preserves| DOSSIER[Release evidence dossier]
    CHECKPOINT -->|binds| DOSSIER
    DOSSIER -->|evaluates| RAG[Read-only Node evaluator]
    RAG -->|presents| REVIEW[Human review]
    PILOT[Optional LangGraph shadow] -.->|coordinates| RUN
```

<details>
<summary>Legend — execution and decision ownership</summary>

- The selector chooses owners from source changes.
- The runner owns execution and checkpoint writes.
- RAG owns only the cited readiness calculation; human review owns promotion.
- A LangGraph pilot may coordinate existing commands, but it cannot create evidence, change the verdict, sign or publish.

</details>

- Inject an interruption at each stage and prove identical test selection, original report/JUnit identities and no repeated side effects.
- Verify the graph cannot change a read-only verdict, sign an APK or publish a release.
- Compare the same recovery cases with the existing runner; require at least 20% lower median recovery time and no more than 5% overhead on uninterrupted runs.

Until those thresholds are demonstrated, LangGraph remains an optional evaluation. [LangGraph workflow reference](https://docs.langchain.com/oss/javascript/langgraph/thinking-in-langgraph).


## Maven preparation boundaries

[Snapshot recovery](../../scripts/AtfComponentResume.ps1) owns source identity and checkpoint persistence; [Maven admission](../../scripts/AtfComponentMaven.ps1) owns compiled outputs, dependencies and classpath verification.

The component launcher composes these checks. A valid compilation survives an interrupted or altered classpath, but changed classes or a foreign, missing or malformed receipt require a new preparation. Tests exercise both decisions without Maven or a device.


## Snapshot and preflight before Maven

<a id="early-release-metadata"></a>

### Early release metadata

After source-control admission, both qualification entry points check metadata before source inventory, copying or Maven. [Metadata inspection](../../atf-tests/tools/release-metadata-preflight.mjs) verifies catalog identities and guide destinations, the active E2E decision, canonical flow inventory, paths, counts and execution-profile shape without opening APKs or report HTML.

- The existing documentation CLI applies the same editorial rules as governance to `release/README.md`; original diagnostics are retained in `release-editorial.json`. Full document and publication-note governance remains mandatory later.
- `release-metadata.json` binds JSON inputs and release-index bytes. A staged recheck rejects changed metadata before Maven, including a valid but different release index.
- Metadata `PASS` is explicitly not qualification. Original component results, report hashes, payload bytes and final RAG admission remain authoritative; a focused diagnostic cannot replace a failed primary group.

The [component launcher](../../scripts/run-component-suites.ps1) and [governance launcher](../../scripts/run-atf-governance.ps1) use the [same snapshot preparation](../../scripts/AtfQualificationSnapshot.ps1). Maven compiles and checks the same temporary copy. Published-evidence checks read historical Git objects at the specified commit rather than that checkout's live files.

[Temporary-directory preflight](../../atf-tests/tools/qualification-temp-root.mjs) runs before capability/version probes, creating the run directory, copying sources or invoking Maven. The same order applies to the shared component and governance launchers and to the `release-tools` Java gate; an invalid `TMP`/`TEMP` must not leave JVM performance data or other files in the rejected checkout path.

- `TMP`, `TEMP` and the system-selected temporary directory must resolve to existing external directories.
- Check both declared paths and physical destinations after resolving links. A checkout in any ancestor, including a worktree `.git` file, produces `QUALIFICATION-TEMP-IN-CHECKOUT`.
- A non-existent, relative or inaccessible path produces `QUALIFICATION-TEMP-INVALID`.
- On Windows, keep the configured external root shallow and short to leave room for nested JVM, JUnit and PowerShell paths. Treat this as path hygiene only: it does not correct a fixture with missing module inputs or a mock executable that violates the launcher contract. The configured path remains machine-local, and the launcher still validates its physical location.
- The governance launcher places Maven and Surefire temporary files under the isolated workspace (`maven-temp`) and restores the caller's `TEMP`/`TMP` afterward. The component launcher scopes Maven compile, classpath resolution and each suite to directories under the external run workspace, restoring the caller's `TEMP`/`TMP` after each process. Set `WHIST_QUALIFICATION_TEMP_ROOT` to keep both workspaces on a chosen disk.

| Moment | Control and proof |
| --- | --- |
| Pinning | `source-inputs.json` identifies build sources. `release-inputs.json` separately inventories every retained `release/` file, including catalog and dossiers. |
| Before Maven | [Artifact preflight](../../atf-tests/tools/check-release-artifacts.mjs) compares APK names, bytes and SHA-256 with catalog and `.sha256` files. `release-preflight.log` records observed identities or rejection causes. |
| Closure | Compare copy and checkout inventories again. Any added, changed or deleted input invalidates the result; the receipt names its location and path. |

Registered release dossiers are immutable inputs: do not edit a published version's report index to add current navigation. Add links to the root release catalog or the new candidate dossier, then qualify that candidate's exact bytes.

`-PinnedSourceInputs` links the launch to the list used for selection. A change between plan and execution stops the process before Maven. The `release/` fingerprint shall be kept separately so that the evidence file does not fall into the APK source's fingerprint.

- The [signing source boundary](../../release-tools/.atf-signing/README.md) excludes local private material from source identity and staging. The same Git revision must reconstruct with identical inputs with or without a local key.
- Public certificate identity remains source input. Unrelated additions stay visible and invalidate a pinned source list.
- [Component controls](../../atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java) verify reconstruction, private-key rotation, forged manifests and indirect paths.


## Qualification timeline

| Entry point | Measured ranges |
|---|---|
| Launcher `timing.json` | Snapshot and preflight, cache preparation, Maven compilation, suites or shared Gradle launch, report checks, Android preparation and restoration. |
| Receipt beside HTML | Extent generation and HTML audit in JVM and Android; Gradle includes session completion and audit. |
| RAG verdict and GitHub observation | Each gate, inventory, download, hashing and publication comparison. |
| [Measured command](../../scripts/Measure-AtfReleaseCommand.ps1) | Build APK, signing, push, publication or audit executed separately. The control block returns a single numerical output code. |

Each stage records UTC start and end, monotonic duration and outcome. `REUSED` and `NOT_RUN` carry reasons and zero execution time. For parallel processes, the [timeline assembler](../../atf-tests/tools/assemble-release-timeline.mjs) computes the union of observed intervals and reports gaps separately.

The timeline shall keep the difference between the monotone duration and the UTC interval of the same stage.

```powershell
.\scripts\Measure-AtfReleaseCommand.ps1 -Stage apk.build -TimingFile $BuildTiming -Command {
  & $GradleLauncher --offline :app:assembleRelease | Out-Host
  $LASTEXITCODE
}
node .\atf-tests\tools\assemble-release-timeline.mjs $ProjectRoot $TimelineFile @TimingReceipts
```

Choose the receipts of the same qualification, including the RAG verdict. The timeline does not deduce durations for missing phases. [Verification before cleaning](../platform/ATF_ReleaseRetention.md#local-cleaning-after-delivery)


## Preflight Android

The ADB command deadline starts after its process is launched; shell startup is a separate launcher boundary. Controlled components use the private process port to verify wait, termination, drain and disposal order, preserving original exit diagnostics. The actual-launcher timeout fixture publishes a readiness signal under its own deadline, so fixture startup failure cannot masquerade as a transport refusal.

The [responsive launcher](../../scripts/run-whist-responsive-sanity.ps1) acquires the lease and runs [shared preflight](../../scripts/check-android-release-device.ps1) before copying Maven sources or cache. Signed-APK selections use the same check immediately after leasing, before installation, backup or interaction.

```powershell
$device = @{
    AdbExecutable=$AdbExecutable; Serial=$Serial; AdbServerSocket=$AdbServerSocket
    LeasePath=$LeasePath; LeaseId=$LeaseId; Receipt=(Join-Path $CandidateRun 'android-preflight.json')
    ExpectedApi=$ExpectedApi; ExpectedDisplayProfile=$ExpectedDisplayProfile
}
.\scripts\check-android-release-device.ps1 @device
```

| Control | Acceptance criterion |
| --- | --- |
| Lease and ADB | Active lease matches serial and lease ID. ADB reports `device` through the requested route within each command's timeout. |
| Boot | `sys.boot_completed` is exactly `1`. |
| Profile | API is numeric and matches the requested value when specified. Compare effective resolution and density as `WIDTHxHEIGHT@DPI`, preferring `Override` over `Physical`. |

- Signed E2E that changes game state requires verified backup/restore or a temporary secondary Android user. The [isolation script](../../scripts/Invoke-AtfAndroidDisposableUser.ps1) requires Whist absent in the fresh user and verified removal afterward, under the same active lease; it preserves the original user.
- APK and `whist.records.runRoot`, `atf.android.artifacts` and `atf.match.evidenceDir` must stay outside the checkout. Installation files, profile/game exports, captures and receipts belong to the external run directory. Remove the device's temporary APK after installation; private saves stay in the disposable user until removal.

- The expected values come from the selection plan; `ExpectedApi=0` and the empty profile require the observation of valid values. In responsive mode, the profile describes the initial state and `Profiles` describes the matrix applied in the scenario.

- `android-preflight.json` keeps the result, UTC observation and the cause of the refusal. The responsive launcher rechecks the device after Maven and restores the second evidence in `android-preflight-execution.json`.
- Temporary-user preparation checks preflight freshness before creation. Durable cleanup verifies the creation identity and active recovery lease separately; it never treats recovery as a passing application test.
- Android user inventories accept LF and CRLF transport line endings. Duplicate IDs, incomplete rows and unavailable services remain refusals; normalization never authorizes cleanup of an unidentified profile.


## Disposable-user recovery

The [ownership helper](../../scripts/AtfAndroidUserOwnership.ps1) stores creation intent before `pm create-user` and the returned ID before package registration. By default, the durable journal is `.imp/local/android-ownership/<creationLeaseId>.json` under `WHIST_EVIDENCE_ROOT` or the default external evidence root. Keep that journal when removing regenerable staging.

| State | Safe recovery action |
|---|---|
| `CREATING` | Match the generated name against the observed user list; reject absent or ambiguous ownership. |
| `CREATED` / `READY` | Require the exact ID and name, exclude original and pre-existing users, verify original package state, then switch back. |
| `REMOVING` / `REMOVED` | Confirm removal without repeating a completed deletion; reject an ID reused by another user. |

Acquire an active lease for the same serial and original run path before recovery. Pass the original journal explicitly if the recovery lease differs; recreate a deleted run directory at that exact external path first. An unreadable user or package list stops cleanup without inferring absence.

`Invoke-AtfAndroidDisposableUser.ps1 -Phase Recover` requires `RunRoot`, `Serial`, `AdbExecutable`, `LeasePath`, `LeaseId` and `OwnershipJournal`. It records creation and recovery lease IDs with `applicationVerdict: NOT_RUN`; it does not generate successful readiness or E2E-cleanup receipts. The journal preserves preparation and cleanup failures; rerun preparation only after ownership recovery is confirmed.


## Resume a qualification

| Evidence | When re-used | When repeated |
|---|---|---|
| Build and signing | Identical APK and input manifest, with matching package and certificate checks. | Changed build inputs require a new binary and impact evaluation. |
| Components | Supply original `reports/component` receipts and provenance through `-ReuseFrom`; inspect group decisions. | Rerun affected or invalid groups; governance also checks the retained release inventory. |
| Signed E2E | Preserve original HTML, verdict, captures, APK, profile and isolation receipts; compare scenario differences before reuse. | Rerun affected flows after relevant binary, contract, profile or scenario changes, or missing mandatory evidence. |

Prepare isolated staging and Maven cache before leasing the device. Verify compiled-class provenance and validate each flow's captures and report on completion. Keep external run journals and original teardown receipts.


## Starting and resuming a game on the signed APK

- Choose groups from the selection calculated by RAG. Prepare an external JSON with `releaseVersion`, `groups` and `executionProfile`. The profile contains `api` (number), `displayProfile` and `responsiveProfiles` (matrix portrait, separated by comma).
- Use the same value at `e2e.executionProfile` in RAG plan. Since 0.21.5, E2E executions included in RAG require this profile and receipts v2. Evidence v1 keeps the contract of the published edition.

```powershell
.\scripts\run-whist-signed-e2e.ps1 -CandidateDir $CandidateDir `
  -SourceRoot $SourceSnapshotDir -SelectionFile $AndroidSelectionJson `
  -RunRoot $FreshRunRoot -Group $SelectedGroup -ApkPath $ExternalApk

node .\atf-tests\tools\apply-android-e2e.mjs $CandidateDir $FreshRunRoot
```

- The launcher writes `e2e-reuse.json` before Maven or device leasing. Compatible evidence produces `REUSE` and ends the command.
- For `RUN`, Maven compiles in isolated staging and cache. The launcher compares JAR/POM pairs and the selected compiled method, then invokes Surefire for that method only.
- Option `-PrepareOnly` stops after compiling check without Android.

- Execution verifies the exact JUnit case, PASS trace, original captures and Extent bytes. Check the restoration receipt as well.
- Import revalidates the accepted dossier and updates the `PREPARED` manifest. Resume only `RUN` groups; preserve other groups' original reports and receipts. Then evaluate the whole candidate.


## Acceptance of signed APK

- [WhistReleaseSmokeE2eTest](../../atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistReleaseSmokeE2eTest.java) verifies the installed package, home and configuration without starting a match. [Bidding acceptance](../../atf-test-android/src/test/java/atf/android/e2e/release/README.md) separately checks a real Romanian-Whist prefix, recommendation, manual choice, dialog and restored contract.

| Selection | Additional precondition | Closure criterion |
|---|---|---|
| Home and configuration | Signed APK installed with verified hash | Visible controls, accessible settings and return home. |
| Common interface | Temporary secondary user or backup checked with same identified APK | Language RO/EN, cancellation without saving, name preserved between languages and re-established preferences after relaunch. |
| Bidding and restoration | Exclusive booking and isolation receipt with teardown checked | The legal recommendation remains unconfirmed; manual choice survives dialogue and the confirmed contract and public scores are maintained after the process has stopped. |
| History and display | Explicit profile and inputs with the same verified binary identity | Columns, markers and content access selected by the diff; distinguish Debug fixtures from Release execution. |

Verify APK identity and data isolation before changing application state. Unexecuted E2E stays `PENDING`. Static HTML audit verifies the file; interactive review verifies access and rendering.

From the project root, the launcher prepares external staging and a private Maven cache:

```powershell
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History -ComponentRenderer fallback
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite Display
```

- **History:** the selected suite report captures every comparison; `WORKING_STATE.json` records HTML path and selection.
- **Display:** responsive-launcher HTML covers only its historical subset. Use aggregation for complete component coverage and provenance.
- **Governance:** use the [isolated launcher](../governance/README.md#isolated-execution). Concurrent changes invalidate that copy's attestation.
- **Promotion:** past results belong to executed sources. Later source changes require diff evaluation and relevant rechecks before the final build.

[Common strategy](README.md) · [Display selections](ATF_Display.md) · [Delivery process](../platform/ATF_AndroidDelivery.md#process-of-a-version)


## Work profiles for resumption

Set `$EvidenceRoot` to an existing external directory and `$Version` to the candidate version. From the qualified checkout, reserve separate working, report, evidence and device-test directories.

```powershell
$shortCommit = git rev-parse --short=12 HEAD
$run = Join-Path $EvidenceRoot "$Version-$shortCommit"
$scratch = Join-Path $run 'workspace'
New-Item -ItemType Directory -Path $scratch -Force | Out-Null
$env:TMP = $scratch
$env:TEMP = $scratch
```

Resume the same identity in the same directory. Use a new one when commit, APK or input inventory changes. Keep each stage's verdict and receipt beside its report.

| Work profile | Preparation | Resume condition |
|---|---|---|
| Components | Pin sources and active release inventory; retain isolated Maven cache, classes, classpath and stage receipts until delivery completes. | Reuse reports through selection and accepted hashes; compilation reuse also verifies sources, classes and libraries. |
| Headless Android | Retain signed APK, requested API/display profile, selection and lease path. Give each test its own run directory and temporary user. | Run only flows lacking valid APK, snapshot, selection and profile evidence. Recheck boot, active window and clean profile; after host restart, verify lease and profile before cleanup. |
| Publication | Retain verdict, draft ID, upload journal and APK/checksum hashes. | Resume the same journal after reconciling IDs and uploaded bytes. Check the `main` link and refresh expired GitHub observations. |

Retain work profiles and caches during reruns. After verified publication and Git reconstruction, preserve final reports, receipts, required EOL recipe and learning data. Regenerable build directories and isolated caches can then be removed. [Post-delivery retention](../platform/ATF_ReleaseRetention.md#local-cleaning-after-delivery)

### Reuse and cleanup boundaries

| Resource | During qualification | After verified delivery |
|---|---|---|
| Component evidence | Reuse only groups admitted by the source, dependency and report hashes. Keep their original receipts and snapshots, including the honest status of a partially failed attempt. | Keep canonical Extent reports and all provenance needed to verify them; compiled classes and private dependency caches are regenerable. |
| Runtime profile | The component launcher passes `atf.test.run.scope=suite` and its reporting properties directly to the owning JVM. Its preflight rejects inherited `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS` and `JDK_JAVA_OPTIONS`, including whitespace values, before staging or Maven. | Keep the applied profile and its diagnosis with the final audit; remove temporary launchers once their mechanism is documented. |
| Native evidence | Use one verified preparation through `-PrepareOnly` and `-PreparedFrom`. Reuse an accepted flow only when APK, relevant sources, scenario, profile and original captures satisfy admission. | Keep signed-APK identity, inline captures, execution and isolation receipts. A preparation cache is not a qualification result. |
| Publication observations | Finish payload edits and push the evidence commit before collecting retention. Refresh expired or invalidated observations without rebuilding the APK or rerunning accepted suites. | Keep the publication journal, verified download and final verdict. A historical observation proves its recorded state, not current GitHub availability. |
| Git reconstruction | Resolve the qualified tag locally and verify its commit before testing source and payload reconstruction. | Preserve the Git proof and EOL recipe. Delete staging only after `cleanupEligible: true` and verified local projection. |

Use stage receipts for elapsed durations and state whether measurements overlap. When UTC timestamps and monotonic durations diverge, preserve both and use `elapsedMs` for measured stage cost. Do not claim an end-to-end duration or a speedup from incomplete or overlapping measurements. [Launcher boundaries](../feedback/ATF_Governance.md#qualification-of-claims-and-launchers)

- Keep owner-retained local state in `.imp` under the external evidence root: signing material, local device configuration, valuable learning data and final receipts absent from Git. Cleanup must exclude that directory and every descendant, including paths reached through links.

- Canonical sources and their Git repository belong to the project checkout, not a disposable build directory. Preserve uncommitted work before recovering a checkout; an old worktree is not a cache until that work is accounted for.

### Snapshot Git and local projection

The source snapshot records its reviewed Romanian documentation commit as well as both document inventories.

- Verify that the pinned commit remains published in the Romanian branch ancestry.
- Later branch edits do not rewrite the immutable release pair; the current English/Romanian pair has its own review.
- Reject unreviewed source prose and unpublished translation commits while keeping release reproducibility separate from ongoing documentation maintenance.

Maven checks source reconstruction and the published release projection separately. Each Node test uses the same bounded executor; fixtures use real Git and isolated directories for mixed EOL, changed payload, local edits and release rotation. [Reconstruction](../../atf-tests/tools/release-git-snapshot.test.mjs) · [Projection](../../atf-tests/tools/local-release-sync.test.mjs)

### Resume validated steps

After interruption, retain the run directory and workspace. Resume from the same pinned checkout with the same `TMP` and `TEMP` used during preparation. Give the next attempt a new output directory.

```powershell
& .\scripts\run-component-suites.ps1 -SourceRoot $ProjectRoot -RunRoot $NextAttempt `
  -ResumeFrom $InterruptedAttempt -PinnedSourceInputs $SourceInputs -Groups $RequiredGroups
```

| Step | What validates and what resumes |
|---|---|
| Resume identity | Compare source and release fingerprints in workspace and checkout. Reject changed inventories and concurrent use of one workspace. |
| Maven | Persist a receipt after each selection. Verify compiled classes, resources and JARs before resuming an interrupted run; missing or invalid compilation provenance requires fresh preparation. |
| Gradle | Persist an atomic checkpoint after each task passes JUnit/Extent parity. HTML without its checkpoint can diagnose interruption but does not authorize reuse; rerun that task. |
| Reports | Preserve accepted report bytes and provenance. Run missing, incomplete, corrupt or failed selections in the new directory. |
| Signed-APK preparation | Compile with `-PrepareOnly` and reuse through `-PreparedFrom`. Verify APK SHA-256 and source fingerprint before reusing classes or libraries; each execution gets a fresh JUnit directory. |
| Native flows | Import complete evidence through `apply-android-e2e.mjs`. Admission checks accepted reports before Maven preparation or device access. |

| Level | Bid verification |
|---|---|
| Game component | Opening four one-card hands, dealer rotation, transition to two cards and score checkpoint. Check alternate choices, recommendation precedence and confirmed-contract persistence across hand sizes. |
| Driver component | XML hierarchy and an achievement notification after the run starts. Mock ADB verifies observation order and gesture counts. |
| APK E2E | Visible recommendation, alternate choice, score dialog and contract preserved after restart. Play at most one preparatory hand when the opening bid is forced. |


<a id="qualification-journal-failures"></a>

## Qualification journal failures

The [timing owner](../../scripts/AtfQualificationTiming.ps1) records command outcome separately from journal publication. A storage failure cannot replace the original command exception or turn an incomplete journal into qualified evidence.

- Original command failures propagate unchanged. Attached `ATF_QUALIFICATION_TIMING_FAILURES` retain each secondary exception and its phase, including nested phases.
- A publication failure after an accepted command still fails the operation. Native exit codes remain attached as `ATF_NATIVE_EXIT_CODE`; command acceptance does not prove journal publication.
- Atomic replacement preserves the previous journal until the new document is committed. A remaining `.writing` file records an unpromoted observation and requires explicit, source-bound recovery.
- The injectable writer belongs to controlled component probes. Production launchers use the real filesystem writer; the port grants no execution or qualification authority.

[Component coverage](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/QualificationCostComponentTest.java) combines actual filesystem refusal with controlled storage errors. It preserves cause identity, phase ownership and existing output; no device or timing threshold is involved.
