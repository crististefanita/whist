# Qualification execution and recovery

## Overview

The runner owns staging, preflight, invocation checkpoints and recovery. The RAG evaluator consumes the resulting evidence; it does not execute or publish the candidate.

- [Entry guide](../ATF_ReleaseQualification.md)

### Published and native evidence

| Input | Resume decision |
|---|---|
| Reader preflight | Verify the candidate topology and body seals before planning published invocations. |
| Published checkpoint | Admit the receipt, original report and capture identities. Execute changed, failed or missing observations. |
| Isolated governance probes | Check declared inputs for Git, launcher and generated document fixtures. Readers of the live catalog, guidance and feedback index keep their own selection. |
| Focused Android acceptance | Attach profiles and failures to the signed APK. Carry component results independently of native observations. |
| Completed LangGraph run | Verify the three stage receipts and read the sealed verdict. A successful replay dispatches zero stages. |

[Android acceptance](../ATF_Android.md#focused-android-acceptance) · [Checkpoint selection](ATF_CollectionExecution.md#reuse-published-documentation-observations)

### Resume an interrupted published repair

```mermaid
flowchart LR
    POLICY["Pinned topology and reader seals"] -->|admits selection| SEED
    BASE["Published checkpoint"] -->|seeds| SEED["Admitted PASS and pending IDs"]
    SEED -->|selects| RUN["Invocation runner"]
    RUN -->|records| SAVE["Invocation checkpoint"]
    SAVE -.->|resumes| RUN
    SAVE -->|binds| EXTENT["Reconciled Extent and receipt"]
```

<details>
<summary><strong>Legend — invocation evidence and resume</strong></summary>

- A stale topology or reader seal stops published selection before compilation or invocation dispatch.
- The solid path records the admitted population and each observed outcome.
- Resume reads the interrupted run's checkpoint and dispatches unresolved invocation IDs.
- The new checkpoint retains the original published checkpoint and report hashes.
- A draft report or a capture without a sealed outcome leaves its invocation pending.
- Corpus invocations read the reviewed source closure. An artifact-index rotation preserves their PASS captures. A changed corpus tool or workload profile selects its consumers.
- The release-tools checkpoint binds its own suite and catalog entry. An invocation with reviewed inputs can retain its original PASS. A changed input, a failure or a missing review selects the invocation for execution.
- Controlled inventory, documentation CLI and static-recovery probes read their declared implementations and generated fixtures. Catalog rotation alone preserves their PASS captures. Live inventory and real catalog checks keep their own inputs.
- Fixture-only review and recovery methods read temporary Git repositories and generated checkpoints. The report-copy control keeps its separate reader inputs.

</details>

## Orchestration and the LangGraph adoption gate

| Need | Path | Output |
| --- | --- | --- |
| Qualify a candidate | [Component runner](ATF_CollectionExecution.md), then the [deterministic RAG launcher](../../../release-tools/scripts/Invoke-ReleaseRag.ps1) | Canonical evidence and an advisory verdict. |
| Audit component routing | [Optional routing shadow](#run-the-optional-component-routing-shadow) | Ordered reuse comparison for one recorded attempt. |
| Resume verdict verification | [Opt-in Windows recovery pilot](#rag-verdict-recovery) | Advisory verdict with accepted stages reused. |

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    DIFF["Pinned Git diff"] -->|selects suites| RUN["Component runner"]
    RUN -->|assembles evidence| DOSSIER["Evidence dossier"]
    DOSSIER -->|feeds launcher| VERDICT["RAG verdict"]
    VERDICT -->|informs| REVIEW["Release owner"]
    RUN -.->|supplies run records| SHADOW["Routing shadow"]
    DOSSIER -.->|supplies inputs| PILOT["Windows pilot"]
    PILOT -.->|resumes stages| VERDICT
```

<details>
<summary><strong>Legend — qualification and pilot boundaries</strong></summary>

- Solid arrows trace qualification. PowerShell stages sources, runs the selected suites and admits reusable evidence.
- The dossier supplies the direct RAG sequence: Java `verify-evidence`, Node evaluation, then Java `verify-rag`.
- Dotted arrows show opt-in diagnostics. The routing shadow reads one completed attempt. The Windows pilot schedules the pending stages of the same RAG launcher.
- The release owner decides promotion. The verdict supplies evidence for that decision.

</details>

<details>
<summary><strong>Operational controls — workspace, suites and reports</strong></summary>

- Both qualification launchers prepare the configured `WHIST_EVIDENCE_ROOT` before staging and reject a root inside the checkout. Node fixtures create a missing configured parent for direct and RAG-launched tests.
- `AtfRagGovernanceSuite` covers schema, provenance, Android/GitHub preflight, diff selection, launcher isolation, report integrity and publication sealing. Its contract rejects missing gates and unrelated or live distribution checks.
- The runner copies the required RAG Extent HTML to `component-extent.html` and records its bytes and SHA-256 in `governance-report-manifest.json`. The default `AtfQualityGovernanceSuite` records `NOT_REQUIRED` for that report contract.
- Reuse admits complete component selections. [Recovery within a Maven selection](ATF_CollectionExecution.md#recovery-within-a-maven-selection) reconciles original and retried invocation IDs against a sealed source-bound checkpoint. It renders a new Extent report and preserves both originals.

</details>

### Bind component reuse to an attempt

| Record | Binding checked by the runner |
| --- | --- |
| `source-provenance.json` | `-ReuseFrom` records a fresh GUID as `componentReuseAttempt`. |
| `component-reuse.json` v3 | The producer binds `attempt.id` and `attempt.provenanceSha256`. The runner hashes the exact plan bytes and compares the producer's SHA-256 before using a decision. |
| Run receipt and interrupted-run checkpoint | Both record `componentReusePlanSha256`. Restore checks the attempt, provenance, plan hash and ordered reused groups before copying evidence. |

The component launcher writes the first bound checkpoint before Maven or Gradle dispatch.

- **Resume.** An empty `results` list means execution has not started; it still binds the verified reuse plan and its carried owners. Resume these records with `-ResumeFrom`. The verdict pilot consumes the result after component qualification; its stage receipts own verdict replay.
- **Catalog navigation.** Catalog navigation runs before component dispatch. The verdict pilot reads the final Extent and the sealed invocation decisions. A changed candidate or catalog starts a fresh verdict attempt. [Catalog repair](ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)
- **Independent evaluation.** For an invocation-level catalog repair, evaluation reads the original checkpoint, the policy sealed in the source inventory and the reconciled Extent. Changing a test from execution to reuse in both summaries still fails the independent policy check. [Decision profile](ATF_CollectionExecution.md#select-invocations-after-a-catalog-navigation-repair)

### Run the optional component-routing shadow

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    INPUT["Attempt records"] -->|verifies binding| PLAN["planRoutes"]
    PLAN -->|passes routes| COMPARE["compareRecordedReuse"]
    PLAN -.->|saves on --pause| PAUSE["Native checkpoint"]
    PAUSE -.->|restores on --resume| COMPARE
    COMPARE -->|prints result| OUTPUT["Routing comparison"]
```

<details>
<summary><strong>Legend — routing and checkpoint scope</strong></summary>

- The records come from one completed component attempt. The shadow reads the plan, original run receipt and, for v3, the source provenance.
- `MATCH` and `REUSE` project reuse. `RUN` and `INVALID` project execution.
- The comparison checks group membership and order against the receipt’s `reusedGroups`.
- The dotted path saves a native LangGraph tuple after `planRoutes` and resumes at `compareRecordedReuse`.

</details>

| Input | Supported check |
| --- | --- |
| v3 plan, receipt and provenance from the same attempt | Verify the attempt binding. Print the input hashes, source fingerprint and attempt ID, with direct comparison and checkpoint replay available. |
| v2 plan and original receipt | Compare historical routing. Checkpoint replay requires the v3 binding. |
| Completed comparison | Exit `0` for agreement, `2` for a mismatch, or `1` when admission or observation fails. |

<details>
<summary><strong>Commands — install the pilot and compare routing</strong></summary>

Copy the [pilot and lockfile](../../../release-tools/src/test/resources/langgraph-shadow/) to a disposable directory outside the checkout. Use the records from one completed `-ReuseFrom` attempt.

```powershell
npm ci --prefix $PilotRoot --ignore-scripts --no-audit --no-fund
npm test --prefix $PilotRoot
$Shadow = Join-Path $PilotRoot 'shadow.mjs'
$Inputs = @('component-reuse.json', 'source-component-run.json', 'source-provenance.json') |
  ForEach-Object { Join-Path $RunRoot $_ }
node $Shadow @Inputs
```

</details>

### Pause and resume the shadow

| Command | What it verifies or saves |
| --- | --- |
| `--pause` | Run `planRoutes` and write the native tuple before comparison. Exit `0` confirms the save. |
| `--resume` | Verify the three input hashes, pilot, lockfile, attempt and saved routes. Restore the same thread, run only `compareRecordedReuse` and retain the original checkpoint. |
| Changed inputs or checkpoint | Stop on foreign provenance, altered state or an unexpected boundary. The LangGraph update stream confirms which node executes. |

<details>
<summary><strong>Commands — save and restore the routing checkpoint</strong></summary>

Use the v3 inputs and a new checkpoint path under an existing external directory. Publication uses a hard link to keep an existing checkpoint intact.

```powershell
node $Shadow --pause $Checkpoint @Inputs
node $Shadow --resume $Checkpoint @Inputs
```

[LangGraph checkpointers](https://docs.langchain.com/oss/javascript/langgraph/checkpointers)

</details>

<a id="rag-verdict-recovery"></a>

### Exercise recovery on the read-only RAG verdict

The component ownership catalog accepts its exact LF and CRLF checkout forms for dependency selection. Source and receipt admission still compare the original byte hashes. A catalog content change invalidates ownership reuse and the graph keeps the blocked verdict in the attempt history.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    RUN["Resume + pinned inputs"] -->|run.json exists| CHAIN["Receipt chain"]
    RUN -->|run.json missing| STOP["Refusal"]
    CHAIN -->|rejects drift or gaps| STOP
    CHAIN -->|schedules missing stages| PENDING["Pending stages"]
    PENDING -->|admits verdict| END["Advisory verdict"]
    CHAIN -->|full chain, zero graph dispatch| END
    PENDING -->|preserves output without receipt 02| OLD["Unadmitted verdict"]
```

<details>
<summary><strong>Legend — receipt chain and dispatch</strong></summary>

- The run starts from `run.json`. Receipts bind the stage, run ID and preceding record hash. A gap or changed receipt stops dispatch before external stage evidence is opened.
- LangGraph schedules from the first missing receipt. A complete chain returns the admitted verdict with zero graph dispatches and zero stage commands.
- Before receipt 02, recovery preserves an existing `verdict.json` as `unadmitted-verdict-*.json` and runs the evaluator. Receipt 02 and its exact verdict hash govern reuse.

</details>

<details>
<summary><strong>Checks — pinned identity and byte admission</strong></summary>

- Initialize a fresh external root explicitly. Resume requires the original `run.json`. Initialization refuses and preserves an existing identity.
- Resume rechecks input identities and stage logs, then the exact SHA-256 of the accepted verdict. Hashing and validation use the same bytes.
- The manifest and enclosed plan come from one candidate inventory. An external plan has its own hash. Resume reads the inventory again.
- The Windows supervisor serializes recovery and drains the previous process tree before retry. The release owners control suite execution, signing, promotion and publication.

</details>

<details>
<summary><strong>Evidence — qualified verdict checkpoints</strong></summary>

- The Windows identity probe interrupts immediately before and after atomic publication of `run.json` on ready and blocked dossiers. Resume refuses an absent identity, then runs stages 01–03 once from the published identity. The coordinator refuses concurrent recovery and reinitialization. A completed replay dispatches no stages. [Run identity recovery evidence](../../../release/rag-run-identity-recovery/README.md)
- The Windows admission probe covers ready and blocked dossiers on both sides of atomic receipt 01 publication. It retries unaccepted admission once, reuses the accepted receipt byte for byte and confirms zero stage dispatches on completed replay. [Admission recovery evidence](../../../release/rag-admission-recovery/README.md)
- The Windows recovery probe interrupts after the evaluator writes its verdict and before receipt 02 publication. It verifies retained bytes, reuse of admission, one evaluation retry and zero work on a completed replay for both ready and blocked dossiers. [Recovery qualification](../../../release/rag-preseal-recovery/README.md)
- The Windows evaluation probe stops immediately after receipt 02 is published. Recovery reuses admission, evaluation and the exact verdict bytes, then runs only verification for both the ready and blocked dossiers. A completed replay dispatches no stages. [Evaluation publication recovery evidence](../../../release/rag-evaluation-postseal/README.md)
- The Windows verification probe exercises ready and blocked dossiers on both sides of publication of receipt 03. Before publication it reuses 01 and 02 and repeats the unaccepted verification once. The completed chain reopens with zero stage commands. [Verification recovery evidence](../../../release/rag-verification-recovery/README.md)

</details>

| Accepted receipts on restart | Next stage in `Invoke-ReleaseRag.ps1` | Receipt written |
| --- | --- | --- |
| Identity only | `admit-evidence` runs Java `verify-evidence`. | `01-admit-evidence.json` |
| Through 01 | `evaluate` runs Node and writes `verdict.json`. | `02-evaluate.json` |
| Through 02 | `verify-verdict` runs Java `verify-rag` against those exact bytes. | `03-verify-verdict.json` |
| Through 03 | Return the admitted verdict. | Reuse the chain. |

| Exit | Meaning |
| --- | --- |
| `0` | Java admitted `READY_FOR_HUMAN_REVIEW`. |
| `2` | Java admitted `BLOCKED`. |
| `75` | The pause at `admit-evidence` or `evaluate` is sealed. Resuming at that boundary revalidates the prefix with zero dispatches. |
| `1` | The run was refused or a stage command failed. |

**Expired GitHub observation.** For a ready verdict that includes `GITHUB_RETENTION`, resume checks the observation deadline again. [Collect a fresh observation](../ATF_ReleaseQualification.md#retention-on-github-after-publication) and start a new external run if it expires. The observation file is part of the original run’s input binding.

<a id="restore-qualified-source-for-rag"></a>

#### Restore a published source snapshot

Use the retained release to replay RAG from a clean workspace. The [Git snapshot verifier](../../../atf-tests/tools/verify-release-git-snapshot.mjs) restores qualified files into a new external directory.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":8}}}%%
flowchart LR
    TAG["Qualified tag"] -->|reads Git blobs| CHECK["Verify exact bytes"]
    PLAN["Input inventory and EOL recipe"] -->|pins bytes| CHECK
    CHECK -->|admits all files| RESTORE["External source snapshot"]
    CHECK -->|detects mismatch| STOP["BLOCKED"]
```

<details>
<summary><strong>Legend — reconstruction from Git</strong></summary>

- Resolve the qualified tag locally before restoration. The tag pins the source commit and the inventory pins each file.
- The EOL recipe restores qualified line endings. A mismatch leaves the destination absent.
- The snapshot feeds the verdict pilot. The publication and retention checks still read the retained dossier.

</details>

| Run | Required inputs |
| --- | --- |
| New run | Use a clean project checkout and copy the pilot from that exact checkout with its locked SDK. Byte comparison covers line endings. |
| Resume | Keep the external run root and all input paths. Add `--resume`. |
| Published dossier | Add `--github-retention-file` with a fresh observation. Use `--maven` when Maven is outside the default path. |

<details>
<summary><strong>Commands — restore and resume the Windows pilot</strong></summary>

```powershell
$Verifier = Join-Path $ProjectRoot 'atf-tests/tools/verify-release-git-snapshot.mjs'
node $Verifier --repo $ProjectRoot --candidate $CandidateDir `
  --recipe (Join-Path $CandidateDir 'reports/diagnostics/source-reconstruction.json') `
  --restore-source $SourceSnapshotDir --output $SnapshotReceipt

$Recovery = Join-Path $PilotRoot 'release-recovery.mjs'
$RagInputs = @('--run-root', $VerdictRun, '--project-root', $ProjectRoot,
  '--candidate-dir', $CandidateDir, '--source-root', $SourceSnapshotDir,
  '--plan-file', $QualificationPlan, '--github-retention-file', $RetentionReceipt)
node $Recovery @RagInputs --stop-after admit-evidence
node $Recovery @RagInputs --resume --stop-after evaluate
node $Recovery @RagInputs --resume
node $Recovery @RagInputs --resume --publish-completion
```

</details>

After a completed replay, `--publish-completion` publishes `completed-replay.json` atomically. Repeating the request verifies the existing receipt and preserves its bytes. A different receipt blocks recovery. [Windows completion handoff qualification](../../../release/rag-completion-handoff-recovery/README.md)

<a id="delivery-interruption-evidence"></a>

#### Recover an interrupted delivery

Reopen the publication journal to reconcile accepted effects and complete pending delivery work. These Windows proofs use a persistent simulated transport.

```mermaid
flowchart LR
    START["Interrupted delivery"] -->|reopens| JOURNAL["Publication journal"]
    JOURNAL -->|available| RECONCILE["Reconcile accepted effects"]
    JOURNAL -->|stale lock| OPERATOR["Verify owner exit and clear lock"]
    OPERATOR -->|retries| JOURNAL
    RECONCILE -->|resumes pending work| VERIFY["Verify release and asset bytes"]
```

<details>
<summary><strong>Legend — delivery recovery</strong></summary>

- The journal binds the candidate and accepted effects. Recovery rechecks the release and asset identities before writing.
- A locked journal blocks transport calls until the operator verifies that the owner exited and clears its stale lock.

</details>

| Interruption boundary | Verified recovery |
| --- | --- |
| Draft created, acknowledgement lost | Find the existing draft in the authenticated release inventory, record its original ID and finish the pending uploads. [Draft creation recovery](../../../release/rag-draft-ack-recovery/README.md) |
| APK accepted | Reuse the accepted APK, upload the sidecar and promote the draft. [APK upload recovery](../../../release/rag-apk-upload-recovery/README.md) |
| Checksum sidecar accepted | Reuse the matching sidecar and finish promotion without sending it again. [Checksum upload recovery](../../../release/rag-checksum-upload-recovery/README.md) |
| Draft promoted | Read back the accepted release and both matching assets. [Promotion acknowledgement recovery](../../../release/rag-promotion-ack-recovery/README.md) |
| Journal remains locked | Verify the stopped process and clear the stale fixture lock before retry. [Assisted lock recovery](../../../release/rag-journal-lock-recovery/README.md) |

<details>
<summary><strong>Controls — pinned inputs and process recovery</strong></summary>

- The run pins the clean checkout HEAD, `origin/main` and `origin/main_RO`, the `origin` fetch-route hash, launcher and pilot bytes, candidate and source inventory, plan, Node version and Maven command. An absolute Maven path also pins the executable hash. A supplied GitHub observation is pinned too.
- The supervisor takes an exclusive `FileShare.None` lease on `execution.lock` and joins a named Windows Job Object before launching the worker. Windows releases the lease when its owner exits. A concurrent launch waits briefly for the lease.
- Set `origin` to the gateway exposing the prepared Romanian edition before the first stage. A route change makes a resume reject the receipts before dispatching stages.
- After forced termination, use `--resume` with that run and its pinned inputs. A receipt gap, changed input, altered log or altered verdict stops recovery before any pending stage command.
- For an archived comparison, keep the original verdict and timestamps. Current evaluation can produce a blocker when GitHub or Android evidence is stale.

</details>

### Reseal before the verdict

- The launcher selects against sealed inputs and admits captures from the published checkpoint.
- The LangGraph pilot compares routes and resumes the verdict after the last accepted receipt. A completed resume verifies the chain without stage commands.

### Corrections between attempts

- [Recovery after a correction](ATF_CollectionExecution.md#reviewed-draft-correction) records the invocation selection before the verdict.
- LangGraph checks accepted stage receipts. A sealed verdict can be reopened without running stage commands.

For the adoption comparison, start separate run roots with the same sealed inputs.

- LangGraph is the default. Use `--deterministic` for sequential coordination on Windows.
- The checkpoint preserves the mode on resume. Both modes use the same commands and receipt validator.

```mermaid
flowchart LR
    I["Same sealed dossier"] -->|binds| V["Verify pilot files"]
    V -->|unlocks| P["Seal the input inventory"]
    V -->|Fresh LangGraph run| S["Load the SDK"]
    P -->|Deterministic| C["Admit evidence, evaluate, verify verdict"]
    P -->|LangGraph| G["Graph coordination"]
    S -->|provides| G
    G -->|dispatches| C
    C -->|SHA-256| R["Stage receipts and verdict"]
    R -->|supports| A["Compare parity and elapsed time"]
```

<details>
<summary><strong>Legend — coordinator comparison</strong></summary>

- The two coordinators run the same three stage commands after input admission.
- A fresh LangGraph run loads the SDK alongside inventory hashing after the pilot files match the clean checkout. Stages wait for admission.
- Stage receipts bind the verdict and command effects to the sealed inputs.
- Use total elapsed time for the 5% threshold. Use input admission, time waiting for the SDK and stage timings to locate differences.

</details>

The producer verifies a fresh stage once before sealing it. The coordinator compares the outcome read from the receipt with the verified value. Each resume revalidates the accepted prefix against its evidence.

### Adoption criteria

- Keep the recovery receipt beside the selection summary.
- Use the stage receipts and invocation counts to trace admitted commands and tests.

| Condition | Required proof |
| --- | --- |
| Verified resume | Recheck run ID, source fingerprint and evidence receipts. Prove refusal before a pending command when evidence is invalid. |
| Interruption coverage | Exercise representative hosts and interruption points. Preserve suite selection and original report and JUnit identities, and detect repeated side effects. |
| Verdict parity | Compare ready and blocked dossiers through both paths with identical fresh inputs. Confirm accepted-stage reuse and keep promotion with the release owner. |
| Uninterrupted cost | Measure each run from process launch to exit on the same host, with fresh run roots and the same sealed inputs. Allow at most 5% overhead over the deterministic runner. |
| Recovery cost | Measure the full `--resume` process, from launch to exit, on the same host and checkpoint boundary. Compare the deterministic and LangGraph medians per dossier. Require a LangGraph median at least 20% lower. |

A resumed LangGraph node can re-enter from its beginning. These thresholds apply to any coordinator of real commands. [LangGraph workflow reference](https://docs.langchain.com/oss/javascript/langgraph/thinking-in-graph-api)

- [0.34.0 sealed pause replay](../../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
- [Windows recovery parity evidence](../../../release/whist-release-recovery/README.md)
- [Uninterrupted Windows cost observation](../../../release/whist-release-recovery/README.md#uninterrupted-cost)
- [Follow-up cost after overlapping SDK startup](../../../release/whist-release-recovery/README.md#verified-sdk-startup-cost)
- [Repeated source evaluation on BLOCKED](../../../release/whist-release-recovery/README.md#blocked-repeated-source-evaluation)
- [Input binding in a reserved window](../../../release/whist-release-recovery/README.md#blocked-input-binding-exclusive)
- [Source snapshot in a reserved window](../../../release/whist-release-recovery/README.md#blocked-source-snapshot-exclusive)
- [Input binding in the repeated reverse run](../../../release/whist-release-recovery/README.md#blocked-input-binding-recheck)
- [Post-evaluation recovery in separate processes](../../../release/whist-release-recovery/README.md#post-evaluation-process-recovery)
- [SDK overlap on a pending resume](../../../release/whist-release-recovery/README.md#resume-sdk-overlap)
- [Open decision and controlled proofs](../../feedback/ATF_Governance.md#langgraph-shadow-pilot)

## Maven preparation boundaries

On Windows, monitor completed receipts or allow delete sharing when reading a live invocation checkpoint. The writer retries an access-denied atomic move at most five times, with pauses totalling 250 ms. A persistent refusal keeps the last checkpoint and blocks collection admission.

[Snapshot recovery](../../../scripts/AtfComponentResume.ps1) owns source identity and checkpoint persistence; [Maven admission](../../../scripts/AtfComponentMaven.ps1) owns compiled outputs, dependencies and classpath verification.

The component launcher composes these checks. A valid compilation survives an interrupted or altered classpath, but changed classes or a foreign, missing or malformed receipt require a new preparation. Tests exercise both decisions without Maven or a device.


## Snapshot and preflight before Maven

<a id="early-release-metadata"></a>

### Early release metadata

After source-control admission, both qualification entry points check metadata before source inventory, copying or Maven. [Metadata inspection](../../../atf-tests/tools/release-metadata-preflight.mjs) verifies catalog identities and guide destinations, the active E2E decision, canonical flow inventory, paths, counts and execution-profile shape without opening APKs or report HTML.

- The existing documentation CLI applies the same editorial rules as governance to `artifacts/README.md`; original diagnostics are retained in `release-editorial.json`. Full document and publication-note governance remains mandatory later.
- `release-metadata.json` binds JSON inputs and release-index bytes. A staged recheck rejects changed metadata before Maven, including a valid but different release index.
- Metadata `PASS` is explicitly not qualification. Original component results, report hashes, payload bytes and final RAG admission remain authoritative; a focused diagnostic cannot replace a failed primary group.

The [component launcher](../../../scripts/run-component-suites.ps1) and [governance launcher](../../../scripts/run-atf-governance.ps1) use the [same snapshot preparation](../../../scripts/AtfQualificationSnapshot.ps1). Maven compiles and checks the same temporary copy.

- Both launchers use a private Maven repository for build outputs and read dependencies directly from the shared cache when configured.
- The governance launcher records the cache path and its SHA-256 fingerprint in `governance-result.json`. It checks the fingerprint again after Maven and rejects changes. [Cache setup](../../../scripts/README.md#preconditions-after-entry)
- Published-evidence checks read historical Git objects at the specified commit rather than that checkout's live files.

[Temporary-directory preflight](../../../atf-tests/tools/qualification-temp-root.mjs) runs before capability/version probes, creating the run directory, copying sources or invoking Maven. The same order applies to the shared component and governance launchers and to the `release-tools` Java gate; an invalid `TMP`/`TEMP` must not leave JVM performance data or other files in the rejected checkout path.

- `TMP`, `TEMP` and the system-selected temporary directory must resolve to existing external directories.
- Check both declared paths and physical destinations after resolving links. A checkout in any ancestor, including a worktree `.git` file, produces `QUALIFICATION-TEMP-IN-CHECKOUT`.
- A non-existent, relative or inaccessible path produces `QUALIFICATION-TEMP-INVALID`.
- On Windows, keep the configured external root shallow and short to leave room for nested JVM, JUnit and PowerShell paths. Treat this as path hygiene only: it does not correct a fixture with missing module inputs or a mock executable that violates the launcher contract. The configured path remains machine-local, and the launcher still validates its physical location.
- The governance launcher places Maven and Surefire temporary files under the isolated workspace (`maven-temp`) and restores the caller's `TEMP`/`TMP` afterward. The component launcher scopes Maven compile, classpath resolution and each suite to directories under the external run workspace, restoring the caller's `TEMP`/`TMP` after each process. Set `WHIST_QUALIFICATION_TEMP_ROOT` to keep both workspaces on a chosen disk.

| Moment | Control and proof |
| --- | --- |
| Pinning | `source-inputs.json` identifies build sources. `release-inputs.json` separately inventories every retained `artifacts/` file, including catalog and dossiers. |
| Before Maven | [Artifact preflight](../../../atf-tests/tools/check-release-artifacts.mjs) compares APK names, bytes and SHA-256 with catalog and `.sha256` files. `release-preflight.log` records observed identities or rejection causes. |
| Closure | Compare copy and checkout inventories again. Any added, changed or deleted input invalidates the result; the receipt names its location and path. |

Registered release dossiers are immutable inputs: do not edit a published version's report index to add current navigation. Add links to the root release catalog or the new candidate dossier, then qualify that candidate's exact bytes.

`-PinnedSourceInputs` links the launch to the list used for selection. A change between plan and execution stops the process before Maven. The `artifacts/` fingerprint shall be kept separately so that the evidence file does not fall into the APK source's fingerprint.

- The [signing source boundary](../../../release-tools/.atf-signing/README.md) excludes local private material from source identity and staging. The same Git revision must reconstruct with identical inputs with or without a local key.
- Public certificate identity remains source input. Unrelated additions stay visible and invalidate a pinned source list.
- [Component controls](../../../atf-tests/src/test/java/atf/tests/governance/support/SigningSourceIsolationComponentTest.java) verify reconstruction, private-key rotation, forged manifests and indirect paths.


## Qualification timeline

| Entry point | Measured ranges |
|---|---|
| Launcher `timing.json` | Snapshot and preflight, cache preparation, Maven compilation, suites or shared Gradle launch, report checks, Android preparation and restoration. |
| Receipt beside HTML | Extent generation and HTML audit in JVM and Android; Gradle includes session completion and audit. |
| RAG verdict and GitHub observation | Each gate, inventory, download, hashing and publication comparison. |
| [Measured command](../../../scripts/Measure-AtfReleaseCommand.ps1) | Build APK, signing, push, publication or audit executed separately. The control block returns a single numerical output code. |

Each stage records UTC start and end, monotonic duration and outcome. `REUSED` and `NOT_RUN` carry reasons and zero execution time. For parallel processes, the [timeline assembler](../../../atf-tests/tools/assemble-release-timeline.mjs) computes the union of observed intervals and reports gaps separately.

The timeline shall keep the difference between the monotone duration and the UTC interval of the same stage.

```powershell
.\scripts\Measure-AtfReleaseCommand.ps1 -Stage apk.build -TimingFile $BuildTiming -Command {
  & $GradleLauncher --offline :app:assembleRelease | Out-Host
  $LASTEXITCODE
}
node .\atf-tests\tools\assemble-release-timeline.mjs $ProjectRoot $TimelineFile @TimingReceipts
```

Choose the receipts of the same qualification, including the RAG verdict. The timeline does not deduce durations for missing phases. [Verification before cleaning](../../platform/ATF_ReleaseRetention.md#local-cleaning-after-delivery)

### Measure planning, components and pilot replay separately

Pin the baseline, candidate commit and source inventory for each comparison. Keep output files in a new external run directory. Record which runs have a warmed cache and which have fresh preparation.

```powershell
.\scripts\Measure-AtfReleaseCommand.ps1 -Stage rag.diff-plan -TimingFile $PlanTiming -Command {
  node .\atf-tests\tools\plan-release-tests.mjs $ProjectRoot $SourceSnapshotDir `
    $SourceInputs $Version $ScopeFile | Out-Host
  $LASTEXITCODE
}
```

| Measurement | Procedure |
|---|---|
| Actual diff planning | Use a pinned `source-inputs.json` and a new scope output. Keep the scope's baseline, candidate and selected groups beside the timing receipt. |
| Scoped component qualification | Pass the scope's component groups and `-PinnedSourceInputs` to the component launcher. Use `-ReuseFrom` with the admitted receipt directory. Compare `timing.json` phases for preparation, reuse and execution alongside the plan and final run receipt. |
| Paired pilot replay | Measure direct comparison, `--pause` and `--resume` in separate processes with the same v3 inputs. Use new external checkpoint paths for repeated samples. Compare the direct and resumed observations and record the time of each process. |
| Read-only verdict recovery | For the same candidate, source and plan, compare the deterministic launcher, uninterrupted graph and both stop boundaries. Record each invocation, receipt digest and elapsed duration. Compare verdict, citations, selected groups and the original evidence identities. Keep Extent and JUnit identities from the input dossier. |

Report read-only verdict timings separately from qualification. Adoption of broader command recovery requires the paired criteria above for its full execution scope.


## Preflight Android

The signed runner defaults to `-AdbCommandTimeoutSeconds 0`. ADB commands can finish and drain their output without an imposed execution deadline. A positive value enables bounded diagnostics.

| Boundary | Qualification rule |
|---|---|
| Running command | The phase stays in progress until the command exits or the operator interrupts it. Source and documentation Git reads and launcher capability probes also wait for completion. |
| Functional checks | Android readiness checks completed observations. Boot, API and display admission, foreground ownership, scenario waits and assertions still apply. |
| Evidence freshness | Preflight and publication observations keep their own validity windows. A live command's duration does not extend an observation's validity. |

The [responsive launcher](../../../scripts/run-whist-responsive-sanity.ps1) acquires the lease and runs [shared preflight](../../../scripts/check-android-release-device.ps1) before copying Maven sources or cache. The [signed runner](../../../scripts/run-whist-signed-e2e.ps1) checks the selected, already attached ADB transport immediately after leasing and before installation or interaction.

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
| Lease and ADB | Active lease matches the serial and lease ID. For signed E2E, the requested device must already report `device` through the selected ADB server. |
| Boot | `sys.boot_completed` is exactly `1`. |
| Profile | API is numeric and matches the requested value when specified. Compare effective resolution and density as `WIDTHxHEIGHT@DPI`, preferring `Override` over `Physical`. |

- Signed E2E that changes game state requires verified backup/restore or a temporary secondary Android user. The [isolation script](../../../scripts/Invoke-AtfAndroidDisposableUser.ps1) requires Whist absent in the fresh user and verified removal afterward, under the same active lease; it preserves the original user.
- APK and `whist.records.runRoot`, `atf.android.artifacts` and `atf.match.evidenceDir` must stay outside the checkout. Installation files, profile/game exports, captures and receipts belong to the external run directory. Remove the device's temporary APK after installation; private saves stay in the disposable user until removal.

- The expected values come from the selection plan; `ExpectedApi=0` and the empty profile require the observation of valid values. In responsive mode, the profile describes the initial state and `Profiles` describes the matrix applied in the scenario.

- `android-preflight.json` keeps the result, UTC observation and the cause of the refusal. The responsive launcher rechecks the device after Maven and restores the second evidence in `android-preflight-execution.json`.
- Temporary-user preparation checks preflight freshness before creation. Durable cleanup verifies the creation identity and active recovery lease separately; it never treats recovery as a passing application test.
- Android user inventories accept LF and CRLF transport line endings. Duplicate IDs, incomplete rows and unavailable services remain refusals; normalization never authorizes cleanup of an unidentified profile.


## Disposable-user recovery

The [ownership helper](../../../scripts/AtfAndroidUserOwnership.ps1) stores creation intent before `pm create-user` and the returned ID before package registration. By default, the durable journal is `.imp/local/android-ownership/<creationLeaseId>.json` under `WHIST_EVIDENCE_ROOT` or the default external evidence root. Keep that journal when removing regenerable staging.

The [mocked ADB preflight component](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/AndroidReleasePreflightComponentTest.java) uses a controlled production process port to check call order and retain original causes. Attribute a timeout to ADB transport only after the bounded launcher probe observes fixture entry.

**Startup handoff in signed E2E**

- If the original user has returned to the foreground before the first assertion, verify the active lease, the existing disposable user and the installed APK’s exact SHA-256. Restore that same user at most once without reinstalling or creating a user.
- Activity restarts target the owned user explicitly and stop if foreground ownership changes. A foreign user at startup blocks the flow. Product assertions run once, and verified cleanup is required to accept the result.

| State | Safe recovery action |
|---|---|
| `CREATING` | Match the generated name against the observed user list; reject absent or ambiguous ownership. |
| `CREATED` / `READY` | Require the exact ID and name, exclude original and pre-existing users, verify original package state, then switch back. |
| `REMOVING` / `REMOVED` | Confirm removal without repeating a completed deletion; reject an ID reused by another user. |

Acquire an active lease for the same serial and original run path before recovery. Pass the original journal explicitly if the recovery lease differs; recreate a deleted run directory at that exact external path first. An unreadable user or package list stops cleanup without inferring absence.

`Invoke-AtfAndroidDisposableUser.ps1 -Phase Recover` requires `RunRoot`, `Serial`, `AdbExecutable`, `LeasePath`, `LeaseId` and `OwnershipJournal`. It records creation and recovery lease IDs with `applicationVerdict: NOT_RUN`; it does not generate successful readiness or E2E-cleanup receipts. The journal preserves preparation and cleanup failures; rerun preparation only after ownership recovery is confirmed.

- Verified on a signed Android APK with Owner initially free of Whist packages. The owned user reached the unlocked state, recovery restored the Owner-only baseline under the same lease and a fresh user completed all storage cases. [Disposable-profile evidence](../../../release/android-storage-recovery/README.md#disposable-profile)


## Resume a qualification

```mermaid
flowchart LR
    PIN["Pinned inputs"] -->|scopes| ADMIT{"Stage receipt valid?"}
    ADMIT -->|Yes| KEEP["Preserve accepted evidence"]
    ADMIT -->|Pending| RUN["Run the pending stage"]
    RUN -->|reports| EXIT{"Completed and verified?"}
    EXIT -->|Yes| SEAL["Seal the result"]
    EXIT -->|Failed or interrupted| RETRY["Keep diagnostics · resume pending"]
```

<details>
<summary><strong>Legend — durable admission</strong></summary>

- Revalidate the recorded receipt, source identity and referenced bytes before reuse. An input change starts a new admission decision.
- Seal a passing receipt only after the stage completes and its checks pass. An interruption leaves pending work for a new attempt.
- The optional LangGraph verdict pilot checks its own accepted prefix. Its supervisor protects ownership and process cleanup.

</details>

| Evidence | When re-used | When repeated |
|---|---|---|
| Build and signing | Identical APK and input manifest, with matching package and certificate checks. | Changed build inputs require a new binary and impact evaluation. |
| Components | Supply original `reports/component` receipts and provenance through `-ReuseFrom`; inspect group decisions. | Rerun affected or invalid groups; governance also checks the retained release inventory. |
| Signed E2E | Preserve original HTML, verdict, captures, APK, profile and isolation receipts; compare scenario differences before reuse. | Rerun affected flows after relevant binary, contract, profile or scenario changes, or missing mandatory evidence. |

Prepare isolated staging and the private Maven repository before leasing the device. A configured shared cache supplies dependencies directly.

Verify compiled-class provenance and validate each flow's captures and report on completion. Keep external run journals and original teardown receipts.


## Starting and resuming a game on the signed APK

- Choose groups from the selection calculated by RAG. Prepare an external JSON with `releaseVersion`, `groups` and `executionProfile`. The profile contains `api` (number), `displayProfile` and `responsiveProfiles` (matrix portrait, separated by comma).
- Use the same value at `e2e.executionProfile` in RAG plan. Since 0.21.5, E2E executions included in RAG require this profile and receipts v2. Evidence v1 keeps the contract of the published edition.

```powershell
.\scripts\run-whist-signed-e2e.ps1 -CandidateDir $CandidateDir `
  -SourceRoot $SourceSnapshotDir -SelectionFile $AndroidSelectionJson `
  -RunRoot $FreshRunRoot -Group $SelectedGroup -ApkPath $ExternalApk `
  -AdbExecutable $AdbExecutable -Serial $Serial -AdbServerSocket $AdbServerSocket `
  -LeasePath $LeasePath -AdbCommandTimeoutSeconds 0

if (Test-Path -LiteralPath (Join-Path $FreshRunRoot 'evidence/e2e-result.json') -PathType Leaf) {
  node .\atf-tests\tools\apply-android-e2e.mjs $CandidateDir $FreshRunRoot
}
```

- Point `-ApkPath` to the already signed candidate and choose its existing ADB device explicitly. The launcher verifies the APK SHA-256 against the `PREPARED` manifest before writing `e2e-reuse.json`. A compatible result produces `REUSE` before Maven or device leasing.
- For `RUN`, use isolated staging and cache. The launcher verifies JAR/POM pairs and the selected compiled method, then invokes Surefire for that method only.
- `-PrepareOnly` stops after compilation checks without Android. For a retry, pass its directory through `-PreparedFrom`. Reuse requires the same source fingerprint and APK hash and matching compiled classes and libraries.

- Execution verifies the exact JUnit case, PASS trace, original captures and Extent bytes. Check the restoration receipt as well.
- Import revalidates the accepted dossier and updates the `PREPARED` manifest. Resume only `RUN` groups; preserve other groups' original reports and receipts. Then evaluate the whole candidate.


## Acceptance of signed APK

- [WhistReleaseSmokeE2eTest](../../../atf-test-android/src/test/java/atf/android/e2e/display/flow/WhistReleaseSmokeE2eTest.java) verifies the installed package, home and configuration without starting a match. [Bidding acceptance](../../../atf-test-android/src/test/java/atf/android/e2e/release/README.md) separately checks a real Romanian-Whist prefix, recommendation, manual choice, dialog and restored contract.

| Selection | Additional precondition | Closure criterion |
|---|---|---|
| Home and configuration | Signed APK installed with verified hash | Visible controls, accessible settings and return home. |
| Common interface | Temporary secondary user or backup checked with same identified APK | RO/EN language change, profile name saved and preserved across language change, and preferences restored after relaunch. Profile cancellation is covered by the component selection. |
| Bidding and restoration | Exclusive booking and isolation receipt with teardown checked | The legal recommendation remains unconfirmed; manual choice survives dialogue and the confirmed contract and public scores are maintained after the process has stopped. |
| History and display | Explicit profile and inputs with the same verified binary identity | Columns, markers and content access selected by the diff; distinguish Debug fixtures from Release execution. |

Verify APK identity and data isolation before changing application state. Unexecuted E2E stays `PENDING`. Static HTML audit verifies the file; interactive review verifies access and rendering.

Run the launcher from the project root. It prepares external staging and a private Maven repository.

```powershell
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite History -ComponentRenderer fallback
.\scripts\run-whist-responsive-sanity.ps1 -ComponentsOnly -ComponentSuite Display
```

- **History:** the selected suite report captures every comparison; `WORKING_STATE.json` records HTML path and selection.
- **Display:** responsive-launcher HTML covers only its historical subset. Use aggregation for complete component coverage and provenance.
- **Governance:** use the [isolated launcher](../../governance/README.md#isolated-execution). Concurrent changes invalidate that copy's attestation.
- **Promotion:** past results belong to executed sources. Later source changes require diff evaluation and relevant rechecks before the final build.

[Common strategy](../README.md) · [Display selections](../reporting/ATF_Display.md) · [Delivery process](../../platform/ATF_AndroidDelivery.md#process-of-a-version)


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

Resume the same pinned identity and verified workspace in a new attempt output directory. With a changed commit, APK or input inventory, qualify the new identity and use scoped reuse where eligible. Keep each stage's verdict and receipt beside its report.

| Work profile | Preparation | Resume condition |
|---|---|---|
| Components | Pin sources and active release inventory; retain the private Maven repository, classes, classpath and stage receipts until delivery completes. | Reuse reports through selection and accepted hashes. Compilation reuse also verifies sources, classes and library bytes, including any shared dependencies. |
| Headless Android | Retain the signed APK and hash, the selected device and ADB route, the API/display profile and the lease path. Give each attempt its own output directory. | Retry only flows without admissible evidence. Check boot and display before each attempted flow. After interruption, reconcile lease and ownership before cleaning up the previous disposable user. |
| Publication | Retain verdict, draft ID, upload journal and APK/checksum hashes. | Resume the same journal after reconciling IDs and uploaded bytes. Check the `main` link and refresh expired GitHub observations. |

Retain work profiles and caches during reruns. After verified publication and Git reconstruction, preserve final reports, receipts, required EOL recipe and learning data. Regenerable build directories and isolated caches can then be removed. [Post-delivery retention](../../platform/ATF_ReleaseRetention.md#local-cleaning-after-delivery)

### Reuse and cleanup boundaries

| Resource | During qualification | After verified delivery |
|---|---|---|
| Component evidence | Reuse only groups admitted by the source, dependency and report hashes. Keep their original receipts and snapshots, including the honest status of a partially failed attempt. | Keep canonical Extent reports and all provenance needed to verify them; compiled classes and private dependency caches are regenerable. |
| Runtime profile | The component launcher passes `atf.test.run.scope=suite` and its reporting properties directly to the owning JVM. Its preflight rejects inherited `JAVA_TOOL_OPTIONS`, `_JAVA_OPTIONS` and `JDK_JAVA_OPTIONS`, including whitespace values, before staging or Maven. | Keep the applied profile and its diagnosis with the final audit; remove temporary launchers once their mechanism is documented. |
| Native evidence | Use one verified preparation through `-PrepareOnly` and `-PreparedFrom`. Reuse an accepted flow only when APK, relevant sources, scenario, profile and original captures satisfy admission. | Keep signed-APK identity, inline captures, execution and isolation receipts. A preparation cache is not a qualification result. |
| Publication observations | Finish payload edits and push the evidence commit before collecting retention. Refresh expired or invalidated observations without rebuilding the APK or rerunning accepted suites. | Keep the publication journal, verified download and final verdict. A historical observation proves its recorded state, not current GitHub availability. |
| Git reconstruction | Resolve the qualified tag locally and verify its commit before testing source and payload reconstruction. | Preserve the Git proof and EOL recipe. Delete staging only after `cleanupEligible: true` and verified local projection. |

Use stage receipts for elapsed durations and state whether measurements overlap. When UTC timestamps and monotonic durations diverge, preserve both and use `elapsedMs` for measured stage cost. Do not claim an end-to-end duration or a speedup from incomplete or overlapping measurements.

- Keep owner-retained local state in `.imp` under the external evidence root: signing material, local device configuration, valuable learning data and final receipts absent from Git. Cleanup must exclude that directory and every descendant, including paths reached through links.

- Canonical sources and their Git repository belong to the project checkout, not a disposable build directory. Preserve uncommitted work before recovering a checkout; an old worktree is not a cache until that work is accounted for.

### Snapshot Git and local projection

The source snapshot records its reviewed Romanian documentation commit as well as both document inventories.

- Verify that the pinned commit remains published in the Romanian branch ancestry.
- Later branch edits do not rewrite the immutable release pair; the current English/Romanian pair has its own review.
- Reject unreviewed source prose and unpublished translation commits while keeping release reproducibility separate from ongoing documentation maintenance.

Maven checks source reconstruction and the published release projection separately. Each Node test uses the same bounded executor; fixtures use real Git and isolated directories for mixed EOL, changed payload, local edits and release rotation. [Reconstruction](../../../atf-tests/tools/release-git-snapshot.test.mjs) · [Projection](../../../atf-tests/tools/local-release-sync.test.mjs)

### Resume validated steps

After interruption, retain the run directory and workspace. Resume from the same pinned checkout with the same `TMP` and `TEMP` used during preparation. Give the next attempt a new output directory.

```powershell
& .\scripts\run-component-suites.ps1 -SourceRoot $ProjectRoot -RunRoot $NextAttempt `
  -ResumeFrom $InterruptedAttempt -PinnedSourceInputs $SourceInputs -Groups $RequiredGroups
```

| Step | What validates and what resumes |
|---|---|
| Resume identity | Compare source and release fingerprints in workspace and checkout. Reject changed inventories and concurrent use of one workspace. |
| Reuse attempt | Verify the provenance's attempt ID, the original v3 plan hash and the recorded reused groups before restoring evidence. |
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

The [timing owner](../../../scripts/AtfQualificationTiming.ps1) records command outcome separately from journal publication. A storage failure cannot replace the original command exception or turn an incomplete journal into qualified evidence.

- Original command failures propagate unchanged. Attached `ATF_QUALIFICATION_TIMING_FAILURES` retain each secondary exception and its phase, including nested phases.
- A publication failure after an accepted command still fails the operation. Native exit codes remain attached as `ATF_NATIVE_EXIT_CODE`; command acceptance does not prove journal publication.
- Atomic replacement preserves the previous journal until the new document is committed. A remaining `.writing` file records an unpromoted observation and requires explicit, source-bound recovery.
- The injectable writer belongs to controlled component probes. Production launchers use the real filesystem writer; the port grants no execution or qualification authority.

[Component coverage](../../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/metrics/QualificationCostComponentTest.java) combines actual filesystem refusal with controlled storage errors. It preserves cause identity, phase ownership and existing output; no device or timing threshold is involved.

### Admitting observations after a layout correction

The browser probe checks HTTP responses and rendered geometry in the same run. Bind the resulting receipt to the tested source and the actual browser profile. Same-device APK/Chrome evidence also binds the signed APK and the shared legal checkpoint.

- The release plan selects native flows from the signed source diff. Shared game-core changes select their native consumers.
- Browser adapters have their own qualification. The pinned library-layout workflow routes to GitHub governance.
- LangGraph compares the plan, execution receipt and provenance. Admitted evidence keeps its route on resume. Missing or mismatched evidence returns to the affected producer. [Reuse contract](ATF_ReleaseEvidence.md#re-use-of-component-evidence)
- For a Pages fix, the compiled engine probe covers Resume before APK–Chrome qualification. The RAG verdict uses the Android selection calculated from the diff. The dossier retains the paired observations within their declared scope. [Pages flow](../../platform/ATF_BrowserPresentation.md)
