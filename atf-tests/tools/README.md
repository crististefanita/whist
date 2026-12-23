# Entry tools for publication

## Overview

These Node.js tools belong to the reporting consumer and to the delivery governance. They validate the identity of the captured records, select full claims and record the integrity of the fixed file without recalculating the outcome of the game.


```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":22,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24,"wrap":true}}}%%
flowchart LR
    Source["Source snapshot"] -->|selects| Plan["Qualification plan"]
    Plan -->|declares checks| Evaluate["RAG evaluator"]
    Receipts["Candidate and<br/>receipts"] -->|reconciles| Evaluate
    Evaluate -->|writes| Verdict["READY / BLOCKED"]
```

<details>
<summary><strong>Legend — ownership and verification boundary</strong></summary>

- The selector derives required checks from identified inputs; the evaluator reconciles the plan, source, candidate and collected evidence.
- It writes a decision for review, rather than executing a missing Android journey or granting publication authority.
- The commands below retain separate input and output locations.

</details>

## Contract and verification

[whist-report-input.mjs](whist-report-input.mjs) has the selection and inventory of the native population. [Its tests](whist-report-input.test.mjs) checks duplicate identities, contradictory sources, omissions and the preservation of declared failures.

From the root of the project:

```powershell
node --test atf-tests/tools/whist-report-input.test.mjs
```

The selected data remains the same objects evaluated in the declared order. [Presentation policy](../../docs/testing/reporting/ATF_Presentation.md) and [publication audit](../../docs/testing/reporting/ATF_Audit.md) define the subsequent stages.

## Registration of delivery integrity

[record-release-integrity.mjs](record-release-integrity.mjs) reads the active version of the index and records the size and SHA-256 for all its files without the self-referential manifest. Refuse symbolic paths and change of inventory or manifest during preparation; writing uses a temporary file and atomic replacement.

```powershell
node atf-tests/tools/record-release-integrity.mjs
```

`--project <root>` and `--version <version>` allow an explicit root and edition. The tool does not perform tests and does not promote qualification; [Java verifier](../src/test/java/atf/tests/governance/documentation/release/integrity/ReleaseIntegrity.java) checks bytes and JUnit outcomes separately. [Manifest components](../src/test/java/atf/tests/governance/documentation/release/integrity/ManifestIntegrityComponentTest.java) exercise the actual launcher on temporary files, including paths with spaces and diacritics.

<a id="compact-report-store"></a>

## Compact report storage

Use the [compact store](compact-report-store.mjs) to retain a sealed candidate in an external dossier. Pack to a fresh directory. The store keeps the original manifest and one copy of each identical Extent observation text body per SHA-256 across the candidate's HTML reports.

```powershell
node ./atf-tests/tools/compact-report-store.mjs pack --candidate $candidate --output $compact
```

The [RAG launcher](../../release-tools/scripts/README.md#compact-candidate-handoff) restores and verifies the canonical files before admission. [Storage tests](compact-report-store.test.mjs)

<a id="published-report-store"></a>

## Published report storage and offline audit

| Step | Verified output |
|---|---|
| `prepare-compact` | External projection of a `PREPARED` dossier and its exact `READY_FOR_HUMAN_REVIEW` manifest. The command runs offline. |
| `pack-published` | Compact format of the sealed qualification audit or final edition for Git staging in `artifacts/<version>/`. |
| `audit-retained-release` | Verification of the logical inventory from a pinned Git ref, with the tagged source and optional signed-flow evidence. |
| `restore-published` | Canonical files in a fresh external directory. The supplied manifest, file paths and SHA-256 values match exactly. |

The published projection keeps `release-validation.json`, ordinary files, and HTML locators at their report links. `reports/compact/` holds the templates, index and a single pool with one copy per SHA-256 of each eligible observation body. Git audit reconstructs the original report bytes before checking the manifest. [Preparation and delivery adapter](../../release-tools/scripts/README.md#compact-publication) · [Publication tests](compact-publication.test.mjs)

Run the [integrity recorder](record-release-integrity.mjs) on the canonical dossier before packing. After a publication-state or receipt change, record the final canonical integrity and pack that edition to a fresh directory.

```powershell
node ./atf-tests/tools/compact-report-store.mjs pack-published --candidate $sealedDossier --output $compactEdition
node ./atf-tests/tools/audit-retained-release.mjs --repo . --ref origin/main --version $version --flow signed-release-smoke
node ./atf-tests/tools/compact-report-store.mjs restore-published --store ./artifacts/$version --output $restored
```

- Seal the ordinary files. Pack the extracted sources and their receipts, stage the generated files under `reports/component/`, and refresh candidate integrity before RAG.
- The body index reuses identical bytes already declared in the dossier and stores one copy of each remaining body. Historic archives remain readable in their original dossiers. [Invocation storage](invocation-body-store.mjs)

```powershell
node ./atf-tests/tools/invocation-body-store.mjs pack --candidate $candidate --output $invocationStore `
    --originals $originals --originals-seal $originalsSeal
node ./atf-tests/tools/invocation-body-store.mjs restore --candidate $restored --output $restoredInvocations
```

Use the paired `--inherited` and `--inherited-seal` options for inherited evidence. Restore invocation members from the canonical dossier with a new external output path.

## Candidate RAG evaluation

The [selector](plan-release-tests.mjs) compares the pinned inventory with the last relevant published source in the catalog. It generates the selection plan and required E2E groups before the build; the [evaluator](evaluate-release-rag.mjs) recomputes selection and reconciles the plan, manifest, payload and APK snapshot. [Selection command](../../docs/testing/execution/ATF_ReleaseEvidence.md#selection-of-diff-tests)

- [Scope suite](component-evidence-scope.mjs) determines when an execution can be reused. For Gradle collections, the documentation and entries exclusively of Maven or Android E2E do not invalidate the proof of the application; sources, compilation configuration, dependencies and unknown pathways require new selection. [Preparation of evidence](prepare-component-reuse.mjs) and the evaluator use the same checks for receipts and hashes. The component launcher uses this preparation when requested.
- Native E2E receipts may be readmitted after verification-only changes only when the APK bytes, Android runtime inputs and scenario inputs remain identical. This allowlist includes test-only governance sources plus the component dependency and reader-seal catalogs; application sources and Android scenarios still require fresh E2E. The original execution receipt, source identity and report remain unchanged.
- The version policy sets out Maven and Gradle mandatory groups. Each group has its own Extent and Receipt.

```powershell
$ProjectRoot = (Get-Location).Path
node .\atf-tests\tools\evaluate-release-rag.mjs `
  --project-root $ProjectRoot `
  --candidate-dir $CandidateDir `
  --source-root $SourceSnapshotDir `
  --plan-file $QualificationPlan `
  --output $VerdictFile
```

The JSON verdict cites paths, SHA-256 and JSON Pointer/line. It embeds UTF-8 plan bytes as Base64 in `qualificationPlan.contentBase64`; the hash preserves plan identity for review without another temporary copy. The only write is `$VerdictFile`, outside all inputs.

- Code `0` means `READY_FOR_HUMAN_REVIEW`; `2` means `BLOCKED`; `1` indicates invalid entry or invocation.
- Human review requires hash-bound receipts for components, APK build, identity and signing.
- The published status also requires a download receipt in the declared access mode. For GitHub, the retention of the two editions, including tags and assets. [Collection command](../../docs/testing/ATF_ReleaseQualification.md#retention-on-github-after-publication)
- [Per-flow plan](prepare-android-e2e.mjs) and the evaluator use the same checks for HTML, PNG and receipts. [Import](apply-android-e2e.mjs) imports new evidence into the pinned candidate. [The contract of the launcher](../../docs/testing/execution/ATF_QualificationExecution.md#starting-and-resuming-a-game-on-the-signed-apk)
- Unexecuted E2E remains `NOT_RUN`; changing a user flow requires passing E2E Extent groups.

The evaluator reconciles the complete snapshot inventory with the manifest. Operator review checks the Git index, promotion tree and publication; the contract and oracles are in [release qualification](../../docs/testing/ATF_ReleaseQualification.md) and [evaluator's regression](../../docs/testing/ATF_ReleaseQualification.md#evaluator-regression-tests).

[Integration module](../README.md) · [AI lab](../../whist-lab-app/ai-lab/README.md)

## Measurement and reproduction

- [Chronology](assemble-release-timeline.mjs) combines process receipts and keeps the overlapping intervals. [Qualification procedure](../../docs/testing/execution/ATF_QualificationExecution.md#qualification-timeline)
- [Git verifier](verify-release-git-snapshot.mjs) compares inventory and bytes, including EOL, and checks the payload published prior to cleaning. [Retention contract](../../docs/platform/ATF_ReleaseRetention.md#local-cleaning-after-delivery)

- For a separate checkout, option `--local-release` synchronizes only the current edition after the check of the verdict, tag and payload in Git. [Synchronisation procedure](../../docs/platform/ATF_ReleaseRetention.md#synchronisation-of-local-file-with-current-version)
