# Release qualification

## Overview

The candidate dossier holds the test plan, results and reports for a specific APK. Prepare it outside the checkout. The active dossier changes after qualification, under the [retention policy](../platform/ATF_ReleaseRetention.md).

The official repository branch is `main`. Push the qualified source there and tag the verified commit for the release.

## Mechanism map

| Decision | Owner | What it establishes |
|---|---|---|
| Which checks apply? | [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md) | A plan derived from the protected diff and an inventory of admissible results. |
| Can work continue after a stop? | [Qualification execution and recovery](execution/ATF_QualificationExecution.md) | The runner verifies staging, preflight and checkpoints before relaunching pending work. |
| Is the dossier ready for review? | [Platform evidence policy](../../release-tools/config/release-platform-rag-policy.json) | The read-only evaluator checks evidence provenance and issues its verdict. |
| Who publishes? | [Android delivery workflow](../platform/ATF_AndroidDelivery.md#android-release-flow) | The operator reviews the qualified dossier, publishes it and verifies access. |

## Order of checks

```mermaid
flowchart LR
    SOURCE["Pinned inputs"] -->|compare| DIFF["Protected diff"]
    DIFF -->|selects| JVM["Components"]
    SOURCE -->|feeds| BUILD["Gradle build"]
    BUILD -->|produces| APK["Identified APK"]
    APK -->|binds| NATIVE["Required Android checks"]
    DIFF -->|scopes| NATIVE
    JVM -->|provides| EVIDENCE["Evidence admission"]
    NATIVE -->|provides| EVIDENCE
    EVIDENCE -->|informs| REVIEW["Human review"]
```

<details>
<summary><strong>Legend — qualification and review</strong></summary>

- The component report verifies the selected JVM inputs and comparisons.
- Required Android checks verify interaction with the identified APK.
- Evidence admission checks the origin and result of each required proof. The operator decides on publication.

</details>

| Step | Selection and required result |
|---|---|
| 1. Diff | Pin the complete copied-source and library inventory in external staging. The [selector](execution/ATF_ReleaseEvidence.md#selection-of-diff-tests) identifies the baseline, changed paths and evidence required by affected flows. |
| 2. Components | Run the affected oracles and rejection checks. [Gradle components](components/ATF_GradleComponents.md) and the [history suite](components/ATF_DisplayComponents.md#reporting-of-historical-components) capture the context and comparisons. Each Gradle selection has its own Extent HTML report and receipt, published through `atf-reporting`. Temporary JUnit results are checked against the HTML before the temporary copies are removed. |
| 3. Reporting | Reconcile exact JUnit and HTML identities and outcomes per selection. Check original causes, aborts, missing captures and inline Base64 images. Keep XML as a temporary independent oracle; controlled failures qualify reporting and remain separate from product verdicts. |
| 4. HTML | Apply [minimum interactive revision](reporting/ATF_Audit.md#minimum-interactive-revision) to the HTML identified by hash; keep owners, controls and sample limits. |
| 5. APK | Reuse the signed candidate when its build inputs, binary and original verification match. Otherwise build the pinned external snapshot and verify version, SDKs, bytes, SHA-256, CRC, signature and alignment. Keep Debug and Release identities separate. |
| 6. Android | Use the [attached Android device](../platform/ATF_AndroidDelivery.md#android-existing-api28) and its exclusive lease. Run selected flows with missing or invalid evidence. Verify temporary-user cleanup and original-user preservation. E2E plays at most two hands and reaches late-game screens from a legal checkpoint. |
| 7. Handoff | Verify the relevant live sources, reports, executed tests, links and governance. Record the previously qualified release before replacing the active dossier and APK. |

<a id="qualified-catalog-context"></a>

## Qualified catalog context

Before execution, modern receipts pin `qualificationContext` in provenance, checkpoint and root run. Its identity is reconstructed from the source-manifest SHA-256, complete release-inventory SHA-256 and recorded hash of `artifacts/index.json`. Restart rejects missing or foreign context before reusing results.

Seal the candidate manifest, release notes and immutable audit commit before advancing the published branch. Evaluate the original qualification context first; after publication, observe the live catalog and downloads separately. Reconstruct the qualified source from Git and repeat the check from its saved recipe before deleting staging data.

| Moment | Contract |
|---|---|
| Qualification | Copied and live inventories match the pinned snapshot; actual drift or corrupt files block admission. |
| Reuse | Reports and receipts keep their original context; the new plan does not rewrite them. |
| Promotion and publication | Original context never becomes a current-catalog check; GitHub retention, links and downloaded hashes are verified separately. |
| Historical evidence | Remains explicitly without modern context; never invent a retrospective qualification identity. |

```mermaid
flowchart LR
    SNAP[Source and catalog snapshot] -->|pins| CONTEXT[Qualified identity]
    CONTEXT -->|binds| REPORT[Original reports]
    CONTEXT -->|verifies the same identity| RESUME[Restart]
    REPORT -->|preserves original observation| DELIVERY[Publication]
    DELIVERY -->|observes separately| LIVE[Live catalog, links and downloads]
```

<details>
<summary><strong>Legend: qualification and delivery have separate observations</strong></summary>

- A result describes the source and catalog observed during execution.
- Publication can add reports; earlier evidence is never relabeled as a current observation.

</details>

## Candidate dossier layout

| Entry | Canonical content |
|---|---|
| `README.md` | Steps in order, actual selections, status of each and links to results. |
| `qualification.json` | Selection inventory, commands, sources, hashes and limits; unexecuted stages remain `PENDING`, without inferred totals. |
| `component/` | The audited HTML of the suite and the qualified fallback, with inputs and comparisons captured during the test. |
| `e2e/` | Identified Android execution HTML; republished historical evidence preserves its original provenance. |
| `diagnostics/` | Only justified separate evidence: unmigrated JUnit results, signing, crash or rendering diagnostics. |

Do not duplicate PNG, XML or JSON already fully included in HTML after verifying bytes and offline access. Preserve required unique evidence and declare its reason; the [compact-handoff contract](reporting/ATF_Handoff.md#compact-handoff-and-exceptions) defines the boundary.

## Contract of reports by suite

Each executed primary component or E2E selection owns a canonical Extent report and an execution receipt. Unit selections retain JUnit results.

- The paths are unique: the component uses `reports/component/{group}/component-report.html`; E2E uses `reports/e2e/{suite}/report.html` and `execution.json` side by side.
- Short E2E reports embed PNG captures as Base64. Component reports keep their input and expected/observed comparisons without screenshots.
- Component and E2E reports have separate owners and invocation populations.
- Count unique unit/component invocations separately from signed-APK flow invocations. E2E totals do not belong in the component invocation census.

| Selection | Minimum receipt | Verified link |
|---|---|---|
| Maven or Gradle component | `execution.json` per group and common source receipts | The HTML hash, test counts and results, source provenance and inventory match the qualified manifest. |
| Android E2E | `execution.json` next to the suite HTML | The installed APK, version, commit and source fingerprint, protocol, results, Extent hash and inline PNG image count match the manifest and report. |

- The release manifest hashes HTML and its receipt separately.
- The evaluator rejects missing or duplicate files, unsafe paths, absent receipts and mismatched outcomes, hashes or provenance.
- `executionReceipt` links each E2E group to the receipt beside its report.
- JUnit XML remains temporarily independent; the final dossier does not keep a second report.
- The version dossier keeps its report captures inline as Base64.

## Release dossier README

Start with the main report and qualification status. Keep details schematic, with one source per result; link the README to its inventory and the [shared strategy](README.md) rather than duplicating generic rules.

| Section | Information required |
|---|---|
| Purpose and status | The property checked, the basis of the comparison and the actual status: preparation, completed execution or accepted qualification. |
| Identity | APK and hash when applicable, source and library identity, and observation time; a later fingerprint is not an original execution capture. |
| Opening | Direct canonical HTML link and reading order: context, invocation, input/action, comparison and capture. |
| Selections | The selection or command and the result of each selection, with the unit counted, errors and omissions. |
| Overlap | The class-suite relationship, parametrization, checkpoints and the same selection in two renderers; totals do not automatically add up. |
| Review | HTML hash, completed static and interactive checks, browser and inspected owners. |
| Separate evidence | For each file: specific reason, consumer or diagnostic question and identity; JUnit without captured comparisons remains within its limit. |
| Limits and next step | Unexecuted cases, source changes since execution and remaining build or promotion criteria. |

## Public README contract

The [catalog under `artifacts/`](../../artifacts/README.md) is the repository's sole delivery and evidence root. Keep source snapshots, build output and in-progress runs in the external staging directory.

- **Public README.** The main page advertises the current version and direct download. RAG verifies that the link identifies the binary by its manifest and evidence.
- **Candidate.** `artifacts/index.json` retains published editions and may declare `candidateVersion`. Check README consistency with `artifacts/candidate.json` in `PREPARED`. Use the [branch test channel](../platform/ATF_AndroidDelivery.md#distribution-through-github) for access before qualification.
- **Promotion.** Place the qualified manifest and evidence in `artifacts/<version>/`, update `currentVersion` and `versions`, and remove `candidateVersion`. A subsequent README link change affects the source fingerprint and requires reevaluation.
- **Retained checks.** Keep independent qualification receipts in [artifacts/qualification](../../artifacts/qualification/README.md), with their original execution identity. Candidate evidence stays with the candidate dossier.
- **Status:** `PENDING` means unexecuted; `SKIP` or abort records an actual invocation outcome. Preserve `FAIL` and publication errors with their qualification impact.
- **History:** label earlier evidence with its binary and purpose. Moving documents or updating a README does not qualify a new APK.
- **Correction:** retain original result provenance and identify the rechecked selection. Combining historical results does not create one new execution.

## Commands and boundaries

### Read-only RAG verdict

The launcher evaluates a sealed candidate against its pinned sources and JSON plan. The optional [Windows pilot](execution/ATF_QualificationExecution.md#rag-verdict-recovery) runs the same three stages.

```mermaid
flowchart LR
    INPUT["Sealed candidate + plan"] -->|feeds| ADMIT["Java evidence gate"]
    ADMIT -->|admits inputs| EVAL["Node evaluator"]
    EVAL -->|writes verdict bytes| VERIFY["Java verdict gate"]
    VERIFY -->|returns status| REVIEW["Release owner"]
```

<details>
<summary><strong>Legend — evidence, verdict and decision</strong></summary>

- The evidence gate verifies the dossier manifest and payload inventory.
- Node checks the pinned source snapshot and selected evidence. Each check records its source, SHA-256 and a JSON Pointer or line.
- Java verifies the resulting verdict against the candidate and source. The release owner controls promotion.

</details>

| Outcome | Meaning |
| --- | --- |
| `0` · `READY_FOR_HUMAN_REVIEW` | Java admitted a verdict whose required checks passed. |
| `2` · `BLOCKED` | Java admitted a verdict that identifies failed checks. Keep the verdict and the cited evidence. |
| Launcher or admission failure | Diagnose the failed stage from its output. Treat an output file as an accepted verdict only after Java verification. |

Write the verdict outside the checkout, candidate and source snapshot. It embeds the exact plan in UTF-8 Base64 as `qualificationPlan.contentBase64`.

Before publication, [audit admission](../../atf-tests/tools/publication-audit.mjs) reads the exact dossier commit through Git. A source-bound `QUALIFIED` snapshot retains passing evidence without claiming delivery; missing sources, another APK, changed report bytes and an indirect index stop before any GitHub mutation.

1. Seal APK and canonical-report hashes in the manifest before recording the qualified Git audit commit.
2. Create the immutable audit commit and use its URL in publication notes.
3. Seal final notes and presentation, evaluate RAG in the same pinned context and publish through the journal identity.

The plan declares version, channel (`LOCAL`, `TEST` or `PRODUCTION`), risk, platforms, component groups, flow-change status and a justified E2E decision.

The active policy parks iOS (`platforms.ios.status = PARKED`, `activeReleaseGate = false`). Release plans qualify Android only until a reviewed policy change enables a separately qualified native path.

### Reporting schema admission

- Qualification schema versions 1 and 2 may omit `qualification.reportSchema` only when every declared component and E2E report path is HTML.
- Version 3 and later must declare `ATF_EXTENT_HTML_INLINE_BASE64_V1`.
- `JUNIT_XML_ONLY`, an unknown value, a missing modern declaration or any non-HTML report path blocks readiness.
- JUnit XML is a temporary independent oracle; it cannot replace canonical Extent HTML.

The component contract is in [ReleaseRagProvenanceComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java); policy shape is protected by [ReleaseRagPlatformGovernanceTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseRagPlatformGovernanceTest.java). Existing release manifests are not rewritten to add the new field.

### Orchestration and the LangGraph adoption gate

- [Resume canonical qualification](execution/ATF_QualificationExecution.md#resume-a-qualification) with the runner’s durable admission checks.
- [Audit recorded component routing](execution/ATF_QualificationExecution.md#run-the-optional-component-routing-shadow) with the optional LangGraph shadow.
- [Resume the advisory verdict on Windows](execution/ATF_QualificationExecution.md#rag-verdict-recovery) with the opt-in stage recovery pilot.

### Evaluator regression tests

Node regression tests use the same bounded process executor as Git checks. Read output from process start and retain child diagnostics on failure. [Component coverage](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/scope/ComponentEvidenceScopeComponentTest.java)

Component tests run the evaluator against local fixtures. Each class owns one contract and uses the shared Node test launcher.

| Contract | Component test | What it checks |
|---|---|---|
| Provenance | [ReleaseRagProvenanceComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagProvenanceComponentTest.java) | Snapshot, the integrity of the payload, the citation of the plan and the re-use of component evidence. |
| Android | [ReleaseRagAndroidComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagAndroidComponentTest.java) | Signature, attaching E2E proof to APK and source, data isolation and flow selection. |
| GitHub | [ReleaseRagGithubComponentTest](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/rag/ReleaseRagGithubComponentTest.java) | Access mode, download identity and GitHub retention against simulated GitHub inventories. |

When moving a case, compare its Extent receipts by method, parameterized invocation index and outcome. Check that the new class accounts for the identity change and that the audited comparison count matches for each invocation.

## Candidate lifecycle

```mermaid
flowchart LR
    PINNED["Pinned source"] -->|build and verify| DOSSIER["Prepared dossier"]
    DOSSIER -->|failing gate| BLOCKED["Blocked"]
    BLOCKED -->|requalify the correction| PINNED
    DOSSIER -->|admitted evidence| READY["Ready for human review"]
    READY -->|operator reviews| APPROVED["Approved for publication"]
    APPROVED -->|publish and verify download| PUBLISHED["Published and verified"]
```

<details>
<summary><strong>Legend — candidate state and decision owner</strong></summary>

- The APK source snapshot is the reference for comparing suite inputs.
- RAG checks the selected evidence, receipts, hashes and provenance.
- The operator reviews `READY_FOR_HUMAN_REVIEW` before promotion. Publication retains the verified download URL and hash.

</details>

| Android group | Required evidence |
| --- | --- |
| `atf-validation`, `atf-test-android` and [ATF owner collections](execution/ATF_CollectionExecution.md#independent-atf-component-owners) | Each primary Maven suite has canonical Extent HTML and no FAIL, ERROR or SKIP. |
| `whist-lab-app-commands`, `whist-lab-app-bidding`, `whist-lab-app-history`, `whist-lab-app-display` | Each base Android collection has its own Extent HTML and receipt. Changes to jointly compiled inputs require reevaluation. |
| `whist-lab-app-achievements` | The collection introduced by `introducedComponentGroupsByPlatform`; `sinceReleaseVersion` makes it mandatory from the stated threshold. The report is separate, and JUnit XML alone does not satisfy the gate. |
| `whist-lab-app-atf-card-table-ui` | JVM suite for shared-UI contracts, introduced at `0.20.2`, with a separate Extent report and receipt. |
| Each selected group | Its own receipt and identical inputs within suite scope. `source-provenance.json` binds original inventory, execution and report. |

### Maven preparation boundaries

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#maven-preparation-boundaries).

### Snapshot and preflight before Maven

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#snapshot-and-preflight-before-maven).

<a id="early-release-metadata"></a>

#### Early release metadata

See [Qualification execution and recovery](execution/ATF_QualificationExecution.md#early-release-metadata).

### Selection of diff tests

See the owning contract: [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#selection-of-diff-tests).

#### Component ownership and evidence reuse

See [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#component-ownership-and-evidence-reuse).

### Visual contracts and mandatory flows

| Contract | Allowed change | Required component owners | Required native sanity |
|---|---|---|---|
| Game header typography | Numeric initializers of `TITLE_SP`, `PROGRESS_SP`, `BID_SUMMARY_SP` | `whist-lab-app-display` | `responsive-ui-sanity`, `signed-release-smoke` |
| Card rank typography | Numeric initializers of `INDEX_SIZE_SP`, `RANK_SCALE`, `INVERTED_SIZE_DP` | `whist-lab-app-display`, `whist-lab-app-atf-card-table-ui`, `whist-lab-app-card-table-core` | `responsive-ui-sanity`, `signed-release-auto-game`, `signed-release-smoke` |

See [source proof and evidence admission](execution/ATF_ReleaseEvidence.md#visual-contracts-and-mandatory-flows) for selection and fallback decisions.

### Re-use of component evidence

See the owning contract: [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#re-use-of-component-evidence).

### Native execution and validator provenance

See the owning contract: [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#native-execution-and-validator-provenance).

### Native samples and Android gates

See the owning contract: [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#native-samples-and-android-gates).

### Qualification timeline

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#qualification-timeline).

### Promotion, push and public download link

The read-only verdict neither commits nor publishes. After `READY_FOR_HUMAN_REVIEW`, the release owner completes each step separately:

1. Compare candidate inventory with qualified snapshots, including new files and exclusions; confirm same fingerprint and a clean Git tree containing exactly qualified sources.
2. Commit the sources and push the commit to `main`. Create the version tag on the verified commit. The build and the manifest must identify that commit and the same qualified APK.
3. Publish APK and checksum through the declared channel. For GitHub, use [resumable publication](../platform/ATF_AndroidDelivery.md#resumable-publishing-on-github) and retain its run journal. Update `artifacts/index.json`, catalog and main README so version and direct link identify the same artifact.
4. After the push, read the README from the repository, extract the link shown there and download the URL in the mode declared by `publication.accessMode`. For `AUTHENTICATED`, use a GitHub account with access and record only the fact that the download was authenticated, the URL, HTTP 200, byte count, SHA-256 and CRC. Do not retain the token or headers. For `ANONYMOUS`, download without cookies or authorization and record verification of the page and checksum separately.
5. Record publication and download evidence in the release dossier, commit and push the evidence, then read the README again and download from that exact link using the same declared access mode.

The [Android delivery guide](../platform/ATF_AndroidDelivery.md#source-and-evidence-commits) defines executable steps and distribution receipts. If a step cannot be verified, retain `PENDING` or `BLOCKED`; a local check alone cannot justify promotion.

From any directory, with the checkout selected by its module path or `ATF_PROJECT_ROOT`, and candidate, source, plan and verdict outside the checkout:

<details>
<summary><strong>Run RAG before promotion</strong></summary>

```powershell
pwsh -NoProfile -File .\release-tools\scripts\Invoke-ReleaseRag.ps1 `
  -ProjectRoot $ProjectRoot `
  -CandidateDirectory $CandidateDir `
  -SourceDirectory $SourceSnapshotDir `
  -PlanFile $QualificationPlan `
  -VerdictFile $VerdictFile
```

</details>

The adapter calls the existing Node evaluator and then the independent Java `RagAdvisoryGate`. It accepts only `READY_FOR_HUMAN_REVIEW` or `BLOCKED`; qualification, signing, promotion and publication remain separate operations.

- Variables identify the candidate version directory, pinned source root, JSON plan and new verdict file. Create its parent outside every input directory.
- `READY_FOR_HUMAN_REVIEW` confirms only the read evidence that has passed the checks implemented.
- The evaluator does not inspect the Git index. It compares the complete inventory at the pinned location with the manifest. Before promotion, the operator checks the commit and its tree.
- The verdict includes `DIFF_SCOPE`, with the identity of the basis and candidate, the rules applied by route and the resulting groups.
- `BLOCKED` shows failed checks and evidence hashes without applying an automatic correction.

### Retention on GitHub after publication

Before withdrawal, check [kept downloads and editions](../platform/ATF_ReleaseRetention.md#download-verification-before-rotation).

- Finish payload edits and push the final catalog and manifests before collection. The collector seals their bytes against local `origin/main`, requires the same remote commit and rechecks the seal after observation.
- Use `GH_TOKEN` or `GITHUB_TOKEN` with draft access. The collector reads all release pages, including drafts, plus every tag and asset.

<details>
<summary><strong>Collect GitHub retention evidence</strong></summary>

```powershell
node .\atf-tests\tools\collect-github-release-retention.mjs $ProjectRoot $GithubRetentionFile
```

</details>

- Pass that observation through `--github-retention-file $GithubRetentionFile`. `GITHUB_RETENTION` requires exactly the two indexed versions, tags at their declared source commits, and exact APK/checksum assets with matching name, URL, size and downloaded SHA-256.
- The collector writes the inventory in a new external file and reports deviations as `BLOCKED`. If access or collection fails, the diagnosis identifies the step, and the evaluator asks for a full observation.
- After the authorized withdrawal, collect a new observation and rerun the direct evaluation. For the Windows pilot, use the [new-run rule](execution/ATF_QualificationExecution.md#rag-verdict-recovery). [Retention process](../platform/ATF_ReleaseRetention.md#github-reset)

### Documentation editions

The release check expects English documentation on `main` and its Romanian counterpart on `main_RO`. It reads the English candidate commit and the published Romanian commit.

- Update both editions when a contract changes. Preserve document paths, heading levels, tables, diagram topology, executable examples and link destinations.
- For archived releases, preserve the files listed in the integrity manifest. Use `.en.md` or `.ro.md` companions for the other language when needed.
- Commit the two editions, fetch `main_RO`, and run the paired inspection below. After editorial review, record its `review` object in `config/documentation-editions.json`.
- The `DOCUMENTATION_EDITIONS` check blocks qualification when a counterpart is missing or the inventories differ from the reviewed hashes. Review changes to meaning against the owning code or test.

<details>
<summary><strong>Inspect and verify the documentation editions</strong></summary>

```powershell
git fetch origin main_RO
node atf-tests/tools/documentation-editions.mjs inspect . HEAD origin/main_RO
node atf-tests/tools/documentation-editions.mjs verify . HEAD
```

</details>

### Evidence freshness

See the owning contract: [Release evidence selection and admission](execution/ATF_ReleaseEvidence.md#evidence-freshness).

### Preflight Android

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#preflight-android).

### Disposable-user recovery

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#disposable-user-recovery).

### Resume a qualification

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#resume-a-qualification).

### Starting and resuming a game on the signed APK

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#starting-and-resuming-a-game-on-the-signed-apk).

### Acceptance of signed APK

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#acceptance-of-signed-apk).

## Work profiles for resumption

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#work-profiles-for-resumption).

### Reuse and cleanup boundaries

See [Qualification execution and recovery](execution/ATF_QualificationExecution.md#reuse-and-cleanup-boundaries).

### Snapshot Git and local projection

See [Qualification execution and recovery](execution/ATF_QualificationExecution.md#snapshot-git-and-local-projection).

### Resume validated steps

See [Qualification execution and recovery](execution/ATF_QualificationExecution.md#resume-validated-steps).

<a id="qualification-journal-failures"></a>

## Qualification journal failures

See the owning contract: [Qualification execution and recovery](execution/ATF_QualificationExecution.md#qualification-journal-failures).
