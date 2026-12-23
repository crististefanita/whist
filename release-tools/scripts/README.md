# Release operation adapters

## Overview

These scripts provide portable command entry points for release operations. They resolve the checkout from their own location or an explicit `-ProjectRoot` / `ATF_PROJECT_ROOT`, then delegate to the existing owner of each operation. They are the release workflow's commands; shared qualification and suite-launch commands remain in the root [scripts directory](../../scripts/README.md).

| Script | Delegated owner | Output rule |
|---|---|---|
| `Invoke-ReleaseRag.ps1` | `atf-tests/tools/evaluate-release-rag.mjs` and `RagAdvisoryGate` | Verdict outside all inputs; human review only. |
| `Invoke-ReleaseToolsJavaGate.ps1` | `release-tools` Java evidence, verdict and certificate gates | Maven build directory outside the checkout. A failed gate stops the caller. |
| `Build-SignedReleaseApk.ps1` | Android Gradle application module | Builds from a pinned source directory; APK and checksum outside the checkout. |
| `Publish-GithubRelease.ps1` | `atf-tests/tools/publish-github-release.mjs` | Fresh external compact dossier for preparation. The delivery modes use a separate external journal. |
| `Verify-GithubReleaseDownload.ps1` | `atf-tests/tools/collect-github-release-retention.mjs` | New observation file outside the project. |
| `Sync-LocalRelease.ps1` | `atf-tests/tools/verify-release-git-snapshot.mjs` | Receipt outside the repository; only verified published bytes are projected. |

RAG reads sealed inputs and writes an auditable recommendation for human review. The separate build, signing and delivery adapters each enforce their input and output boundaries and exit codes.

<a id="compact-candidate-handoff"></a>

## Compact candidate handoff

The [pack command](../../atf-tests/tools/README.md#compact-report-store) prepares the compact candidate in an external dossier. Point `-CandidateDirectory` at that store and use an existing external directory for `-RestoreRoot`.

```mermaid
flowchart LR
    STORE["Sealed compact candidate"] -->|reconstructs files| RESTORE["External restoration"]
    RESTORE -->|verifies size and SHA-256| MANIFEST["Original manifest"]
    MANIFEST -->|admits verified bytes| RAG["RAG and Java gates"]
```

<details>
<summary><strong>Legend — storage and admission</strong></summary>

- The store shares identical Extent text bodies across reports. Each restored file has the original path and bytes.
- The restore receipt identifies the working candidate and its manifest. The RAG verdict continues to describe the canonical evidence.

</details>

```powershell
./release-tools/scripts/Invoke-ReleaseRag.ps1 -CandidateDirectory $compact `
    -RestoreRoot $scratch -SourceDirectory $source -PlanFile $plan -VerdictFile $verdict
```

The launcher creates a fresh restored candidate and a sibling restore receipt. Keep the compact candidate and receipt for repeatable audit. The manifest identifies the canonical files in both storage layouts. [Launcher tests](../../atf-tests/tools/compact-report-rag-launcher.test.mjs)

<a id="compact-publication"></a>

## Compact GitHub publication

```mermaid
flowchart LR
    PREPARED["PREPARED and matching READY verdict"] -->|prepare-compact| STAGE["Compact external dossier"]
    STAGE -->|publish| ASSETS["GitHub APK and checksum"]
    PIN["Qualified audit commit"] -->|pinned evidence| ASSETS
    ASSETS -->|seal distribution receipts| FINAL["Final canonical dossier"]
    FINAL -->|pack-published| GIT["Edition in artifacts/"]
    GIT -->|audit offline| VERIFY["Verified canonical evidence"]
```

<details>

<summary><strong>Legend — preparation and delivery</strong></summary>

- `prepare-compact` binds the verdict to the original manifest and verifies the complete dossier. It runs offline and writes a fresh external directory.
- `publish` verifies the compact dossier and the pinned Git audit before opening its GitHub journal. `verify-rotation` repeats admission and checks both retained downloads.
- Record integrity on the canonical dossier after adding final receipts and state, before packing and staging the compact edition in `artifacts/`. [Projection and offline audit commands](../../atf-tests/tools/README.md#published-report-store)

</details>

```powershell
./release-tools/scripts/Publish-GithubRelease.ps1 -Mode prepare-compact `
    -QualifiedCandidate $candidate -VerdictFile $verdict -CompactOutputDirectory $projection
./release-tools/scripts/Publish-GithubRelease.ps1 -Mode publish `
    -QualifiedCandidate $projection -VerdictFile $verdict -ExternalJournalDirectory $journal
```

Review the verdict before delivery. Pass `-Mode verify-rotation` with the same dossier, verdict and journal after the final edition is sealed on `main`. [Publication boundary](../../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence)

## Qualification sequence

1. The shared root runner validates the checkout, temp/evidence roots, changed owners and pinned source inputs before tool capability probes, run-directory creation or staging.
2. The selected component and governance collections run through their existing owners and produce source-bound Extent/JUnit evidence in the external run dossier.
3. `Build-SignedReleaseApk.ps1` builds from pinned sources and verifies signing continuity. Run the required Android checks against the resulting APK.
4. `Invoke-ReleaseRag.ps1` validates the sealed evidence and plan, calls the shared read-only evaluator, then checks its verdict with the module's Java gate.
5. The operator reviews a `READY_FOR_HUMAN_REVIEW` candidate before publication. Download verification and local projection follow publication.

- Root `scripts/` owns the launchers shared by qualification, Android and the game laboratory.
- Root `config/` owns policy and executable inventories consumed by multiple modules.
- `atf-tests/tools/` owns reusable suite-selection and evidence engines used by other ATF owners.
- `release-tools/` depends on those interfaces and does not duplicate them.
