# Release Tools

## Overview

`release-tools` owns release policy, signing continuity, verdict admission and delivery adapters. Shared ATF modules supply test execution, Android observations and report rendering.

```mermaid
flowchart LR
    SOURCE["Pinned source"] -->|Gradle builds| APK["Verified signed APK"]
    SOURCE -->|diff selects| JVM["Affected components"]
    APK -->|binds| ANDROID["Required Android checks"]
    APK -->|identifies candidate| EVIDENCE["Candidate dossier"]
    JVM -->|records results| EVIDENCE
    ANDROID -->|records results| EVIDENCE
    EVIDENCE -->|Java verifies inputs| RAG["Node evaluator"]
    RAG -->|Java verifies verdict| HUMAN["Human review"]
    HUMAN -->|approves ready candidate| PUBLISH["GitHub publication"]
    PUBLISH -->|verify downloaded bytes| SYNC["Verified local release projection"]
```

<details>
<summary><strong>Legend — responsibility boundaries</strong></summary>

- The build adapter verifies signing continuity before the signed APK enters qualification.
- Java `verify-evidence` checks paths, byte counts and SHA-256 against the manifest. Traversal, links and private signing material block admission.
- Node selects evidence by diff and writes a read-only verdict. Java `verify-rag` binds it to the candidate, source and plan.
- The gate admits `READY_FOR_HUMAN_REVIEW` and `BLOCKED`. The operator reviews a ready candidate before approving promotion and publication.
- PowerShell adapters invoke the build, admission, publication, download and local synchronization contracts. The evaluator's verdict stays intact.

</details>

## Module map

| Area | Owner |
|---|---|
| Maven implementation | `src/main/java/atf/release/tools` |
| Component and rejection tests | `src/test/java/atf/release/tools` |
| Release operation adapters | [scripts](scripts/README.md) |
| Release RAG policy | [config](config/README.md) |
| Public signing contract and ignored local identity | [.atf-signing](.atf-signing/README.md) |
| Shared suite, source and governance ownership | [config](../config) at project root |
| Shared diff selector, evidence engines and test/report tooling | [atf-tests/tools](../atf-tests/tools/README.md) |
| Cross-module suite, governance and Android launchers | [root scripts](../scripts/README.md) |
| Delivered APK and release evidence | [artifacts/](../artifacts/README.md) |

- The release policy has one owner under this module; Android preflight and qualification read that same file.
- `release-tools/` owns release-specific decisions and operator commands. Root `scripts/` owns runners used across modules, `atf-tests/tools/` owns reusable test/evidence engines, and root `config/` owns shared suite and source governance.
- These dependencies are referenced once, not copied into a second implementation. Game, Android-device, shared-UI and reporting modules keep their existing owners.

## Ownership boundary

| Concern | Owner | What stays outside `release-tools/` |
|---|---|---|
| Release policy, advisory gates, signing continuity and operator actions | `release-tools/` | No duplicate policy or private-key implementation. |
| Suite selection, external staging, resume/checkpoint and shared launcher preflight | Root `scripts/` and root `config/` | These coordinate all ATF domains, not only release work. |
| Reusable diff selection, evidence parsing, provenance, publication protocol and test utilities | `atf-tests/tools/` | The release adapters invoke the tested shared engines. |
| Android app/device flows, game logic and Extent rendering | Their existing ATF modules | No release-specific fork or duplicated suite. |

The checkout remains the complete runnable project. `release-tools/` is the release workflow owner, not a detached copy of ATF infrastructure.

## Entry points

| Operation | Adapter | Boundary |
|---|---|---|
| APK build and certificate continuity | `scripts/Build-SignedReleaseApk.ps1` → `scripts/Invoke-ReleaseToolsJavaGate.ps1` | Pinned external source snapshot, preserved identity, external output. |
| RAG evaluation and independent verdict admission | `scripts/Invoke-ReleaseRag.ps1` → `scripts/Invoke-ReleaseToolsJavaGate.ps1` | Read-only inputs; output outside source and candidate; human review required. |
| GitHub release publication | `scripts/Publish-GithubRelease.ps1` | Qualified candidate and RAG verdict; resumable journal outside the checkout. |
| Remote release and asset downloads | `scripts/Verify-GithubReleaseDownload.ps1` | Authenticated observation of the two catalogued releases and exact downloaded bytes. |
| Local release synchronization | `scripts/Sync-LocalRelease.ps1` | Published Git payload, post-publication verdict and verified release projection. |

Use `-ProjectRoot` or `ATF_PROJECT_ROOT` when the checkout is not the script's detected root. The selected root must contain the reactor POM, active release policy and catalog at `artifacts/index.json`. Relative paths are resolved from the selected project, never from a developer-specific drive.

- Start with the shared root runner. It identifies affected collections, validates external roots, stages pinned sources and produces source-bound receipts.
- Build the signed APK and collect the required Android evidence for those exact bytes.
- Invoke `Invoke-ReleaseRag.ps1` when the candidate dossier, plan and receipts are ready.

The component test source root has its own short catalogue at [src/test](src/test/README.md), linked to the shared testing strategy.

## Signing identity

- The existing private test-edition keystore was moved byte-for-byte into `release-tools/.atf-signing/`; it was not regenerated.
- Only its public certificate, fingerprint, guide and ignore file enter Git or source inventories. The local keystore and backups remain ignored.
- The APK adapter verifies the local signing bytes and the produced APK against the pinned public fingerprint. A missing or changed identity and linked signing paths fail closed; the adapter never creates or substitutes a key.
- The test certificate is not a production-managed key. Release manifests preserve the declared test-distribution channel and certificate identity.

## Tests and qualification

`ReleaseToolsComponentSuite` is the primary component selection. It covers portable root resolution, exact-byte evidence admission, RAG binding, negative paths and the no-side-effect review boundary. Changes in this module select its Maven component group and release-tools governance; they do not by themselves select game-flow E2E.

```powershell
pwsh -NoProfile -File .\scripts\run-component-suites.ps1 -Groups release-tools
```

The group publishes one source-bound Extent report and JUnit reconciliation through the configured reporting owner. Component comparisons and rejection reasons are captured in Extent.
