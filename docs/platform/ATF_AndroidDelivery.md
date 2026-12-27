# Android delivery contract

## Overview

Delivery links pinned sources to APK identity and installation compatibility. Verify the declared version, produced binary and installed application separately.

## Responsibilities

```mermaid
flowchart LR
    SOURCE[Identified sources] -->|build in staging| BUILD[Gradle Android]
    BUILD -->|produce| APK[Signed APK]
    APK -->|checks| STATIC[Package and integrity]
    STATIC -->|allows installation| DEVICE[Installed application]
    STATIC -->|publish the checked binary| ASSET[Asset GitHub Release]
    ASSET -->|downloads and verifies hash| DEVICE
    DEVICE -->|check separately| UI[Android contracts]
```

<details>
<summary><strong>Legend: build and behavior</strong></summary>

- The build produces the binary; static checks verify the package, SDK levels, signature and alignment.
- Device verification refers to the SHA-256 of the APK actually installed.

</details>

<a id="android-release-flow"></a>

## From source to release

Build output and acceptance evidence have separate owners. JVM checks establish the exercised contract. Device and browser acceptance each need platform observations.

```mermaid
%%{init: {"theme":"neutral","themeVariables":{"fontSize":"15px"},"themeCSS":".edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":20,"padding":6},"sequence":{"mirrorActors":false,"messageMargin":24}}}%%
flowchart LR
    Gradle["Gradle"]
    APK["Android APK"]
    JVM["JVM components"]
    Maven["Maven ATF"]
    ReleaseTools["Release tools"]
    Platform["Android · Web"]
    Evidence["Assertions"]
    Gate["Qualification"]
    Dossier["Dossier"]
    Gradle -->|packages| APK
    Gradle -->|tests| JVM
    Maven -->|checks| Evidence
    JVM -->|comparisons| Evidence
    Maven -->|runs| ReleaseTools
    APK -->|candidate| Gate
    Platform -->|observations| Evidence
    Evidence -->|acceptance| Gate
    ReleaseTools -->|advises only| Gate
    Gate -->|records| Dossier
```

<details>
<summary><strong>Legend — what qualification establishes</strong></summary>

- Gradle builds the Android application and runs JVM checks.
- Maven adds the ATF modules, Android scenarios and project governance; browser probes follow their own adapter guide.
- Extent records assertions and diagnostics for the selected checks.
- A component result does not stand in for painted geometry or device behavior.
- RAG qualification relates the selected checks to source and candidate identity.
- The dossier retains APK provenance, qualification and download verification; it is the release record rather than a general project overview. [Qualification contract](../testing/ATF_ReleaseQualification.md)

</details>

## Delivery conditions

- Read package identity, SDK levels and version from the application's [Gradle configuration](../../whist-lab-app/app/build.gradle).
- Build an isolated external copy with identified dependencies.
- Check Java API availability on supported Android levels; `sourceCompatibility` does not provide missing platform methods. For newer APIs, declare `coreLibraryDesugaringEnabled` and pin `desugar_jdk_libs` in each module requiring isolated verification. Governance compares API usage with that configuration.
- Check integrity, signature, alignment and key compatibility for upgrade.
- Keep APK and checksum in `artifacts/<versionName>/`, next to the manifest and README. Store the evidence in the `reports` subdirectory. [Release catalog](../../artifacts/README.md) identifies the current version. Keep intermediate runs outside the checkout.
- Verify the installed binary before attributing scenario behavior to that delivery.
- Separate local builds from store distribution and distribution-key management.

## Signing and migration plan

```mermaid
flowchart LR
    OLD["Last distributed APK"] -->|inspect| KEY{"Previous signer usable?"}
    KEY -->|yes| UPGRADE["Same package and higher versionCode"]
    KEY -->|no| TRANSFER["Verified transfer to a fresh install"]
    UPGRADE -->|validate| PROFILE["API-specific upgrade and data recovery"]
    TRANSFER -->|validate| PROFILE
```

<details>
<summary><strong>Legend — signing identity and saved data</strong></summary>

- Record package, `versionCode`, `minSdk`, APK SHA-256 and certificate SHA-256. Use `apksigner verify --verbose --print-certs` on the last delivered APK. Recover the exact old key under controlled access if its signer is `Android Debug`. [Android app signing](https://developer.android.com/studio/publish/app-signing)
- Prepare the delivery key in protected storage with a test copy. The build receives explicit signing configuration and verifies its identity. Publish fingerprints and verification metadata.
- Retain the package and identify the signing lineage when qualifying a transparent upgrade. The fresh-install route needs a verified transfer from the installed version. Assess package and minimum SDK changes separately.
- Set the rotation threshold explicitly. `apksigner` defaults to the new key from API 33. Rotation from API 28 needs separate configuration and qualification. Earlier updates depend on the old signer, and APIs 24–27 lack v3 rotation. [apksigner options](https://developer.android.com/tools/apksigner)

</details>

| Android profile | Required verification before publication |
|---|---|
| API 24–27 | Upgrade from the published APK with a compatible signer. Verify clean installation and saved data retention. |
| API 28–32 | Verify upgrade, clean installation and the signer for the selected rotation threshold. |
| API 33 and later | Verify upgrade, clean installation, new signer and rotation history. |

- Prepare a saved match and an ongoing hand on the published version for each profile.
- Install the candidate, resume the match and compare preferences, score, history and the next legal action.
- Record the previous version, API, certificate fingerprints and installed APK hash.
- Block migration if a required profile is missing or saved data is lost. Qualify the exact distributed binary.

## Compatibility and qualification

Qualify compatibility with a new Android version separately from choosing `targetSdk`. The APK's SDK value does not prove installation, display or stability on that system.

| Level | What it checks | Limit |
|---|---|---|
| Build and package | Sources, dependencies, manifest, SDKs, signature and complete APK. | Does not execute the app on every supported system. |
| JVM components | Window models, geometry, persistence and rules, with controlled inputs. | Do not execute system callbacks or actual gestures. |
| Identified Android device | Installation, restoration, window behavior, interaction and stability of the actual binary. | Qualifies only the declared system and profile, with recorded limits. |

<a id="android-existing-api28"></a>

### Qualify on the existing API 28 device

```mermaid
flowchart LR
    ROUTE["Existing serial and ADB server"] -->|scopes| LEASE["Exclusive lease"]
    LEASE -->|admits| PROFILE["Boot · API 28 · effective display"]
    PROFILE -->|allows| USER["Owned disposable user"]
    APK["Signed APK and SHA-256"] -->|binds| USER
    USER -->|runs| FLOW["Selected flow and verified cleanup"]
```

<details>
<summary><strong>Legend — existing device and exact binary</strong></summary>

- Set `-Serial` and `-AdbServerSocket` to the attached device and its server. The signed flow checks that route before sending device mutations.
- Pass the already signed APK through `-ApkPath`. The selection pins API and display. The installed bytes must match the candidate.
- After interruption, preserve the original receipts and reconcile the owned user's journal before another attempt. The [signed runner command](../testing/execution/ATF_QualificationExecution.md#starting-and-resuming-a-game-on-the-signed-apk) covers incomplete flows.

</details>

## Distribution through GitHub

```mermaid
flowchart LR
    README["Main README APK link"] -->|resolves| INDEX["Version and manifest"]
    INDEX -->|prepared candidate| BRANCH["Pinned main branch file"]
    INDEX -->|published GitHub| ASSET["Direct release asset"]
    INDEX -->|published site| HTTPS["Verified HTTPS copy"]
    BRANCH -->|fetch| VERIFY["Received APK and checksum"]
    ASSET -->|fetch| VERIFY
    HTTPS -->|fetch| VERIFY
    VERIFY -->|check| RECEIPT["Download receipt"]
```

<details>
<summary><strong>Legend — the version, channel and received bytes</strong></summary>

- `currentVersion` selects the published edition. `candidateVersion` selects the announced test candidate. The main README exposes one APK link.
- The branch candidate uses `artifacts/candidate.json` with `PREPARED`, `artifactSource: MAIN_BRANCH` and anonymous access. Its guide, APK and checksum remain separate from published editions in the [release catalog](../../artifacts/README.md).
- A published GitHub asset or verified public copy has its own channel receipt. The README is the navigation entry point. The [release register](../../artifacts/README.md) binds the version, URL and integrity evidence.
- Check authenticated and anonymous access independently. A channel outcome applies to that channel only.

</details>

| Check | Acceptance criterion |
|---|---|
| Upload | Asset byte count and checksum match the signed APK. |
| Download | The declared channel returns the complete APK with matching size and SHA-256. Check the browser route separately when required. |
| Package | Every ZIP entry passes CRC. The manifest and app code are present. Verify signature and alignment independently. |
| Installation | Verify the complete copy with the expected package ID and compatible upgrade key. |

- Download to a temporary file. After checking the response, byte count and SHA-256, rename that file in the same directory.
- On failure, remove only that transfer’s temporary file. Keep its original cause and the declared channel open until verified.

## Separating access from Android transfer

- **Navigation.** The README opens the current GitHub release. Under **Assets**, select the APK, which is the same versioned file as the direct link.
- **Access:** HTTP 404 on a repository or asset is a separate access failure. Compare authenticated and anonymous requests; never claim successful Android transfer from failed HTTP access.
- **Native transfer:** an Android Download Manager test records system, access mode, status and reason, received bytes, SHA-256, CRC and PackageManager identity. Android must perform the network transfer; pushing a desktop-downloaded copy is not equivalent.
- **Credentials:** keep API tokens on the computer. A temporary authorized asset redirect can support the native test without a global device token; never retain its signed URL or query in docs or reports.
- **Signature:** on API 28, read archive signing information through both supported paths. Reject absent or unexpected signers and compare the exact certificate. Successful transfer cannot override signature-verifier failure.
- **Audit:** retain the transfer result JSON and test sources inline in Extent for the captured execution. Keep failed attempts separately as diagnostics; republishing evidence does not create a new execution or JUnit invocation.
- **Limit:** native transfer qualifies the file received on Android. The README → authentication → Assets → saved-file browser route requires a separate check. Remove the temporary test app and release the lease afterward.

<a id="whist-distribution-host-evidence"></a>

### Host verification of the signed Whist APK

The published Whist 0.34.0 Test APK passed a loopback transfer through the release client. Android SDK tools verified package identity, alignment and the pinned v2 signer on the received file.

| Boundary | Observed on the host |
|---|---|
| Access and transfer | The client refused the release lookup and asset 404 in separate runs. It also refused a short file, a SHA-256 mismatch and a ZIP entry CRC mismatch. |
| Request deadline | The client reported an HTTP request timeout before the delayed asset headers arrived. |
| Signature and cleanup | The received APK matched its expected signer. Controls refused a missing or mismatched signer, and transport failures removed only the partial files owned by the run. |

[Host transport and signer receipt](../../artifacts/qualification/android-distribution/evidence/host-qualification.json)

<a id="whist-distribution-native-evidence"></a>

### Native DownloadManager transfer of the Whist APK

On Android API 28, DownloadManager transferred the Whist 0.35.0 Test APK and its checksum. PackageManager verified the signer of the published Whist 0.35.1 APK using the local asset.

```mermaid
flowchart LR
    A["Public APK and checksum"] -->|requests via Android| B["DownloadManager"]
    F["Android loopback fixtures"] -->|serves controls| B
    B -->|opens owned downloads| C["Size, SHA-256 and ZIP CRC"]
    C -->|reads verified archive| D["PackageManager identity and signer"]
    D -->|records result| E["Receipt and cleanup"]
```

<details>
<summary><strong>Legend — access and transfer</strong></summary>

- Public access identifies the release endpoint. DownloadManager supplies the bytes for archive verification.
- PackageManager reads the signature from the downloaded archive.

</details>

| Check | Observation |
|---|---|
| DownloadManager · 0.35.0 | The APK (2,269,349 bytes) and its checksum (86 bytes) matched their pinned SHA-256 values. All 42 ZIP entries passed the CRC check. |
| PackageManager · 0.35.1 | The modern signer, certificate history and legacy signer returned the pinned fingerprint for `ro.whistlab.app`, version code 90. |
| Archive integrity · 0.35.1 | The local published asset matched its pinned size (2,269,345 bytes) and SHA-256. All 42 ZIP entries passed the CRC check. |
| DownloadManager · 0.35.1 | The checksum matched all 86 bytes and named the expected APK. The APK request reached its deadline after retries at 0 of 2,269,345 bytes. |
| Cleanup | The signer probe removed its APK copy. The stock and matrix runs restored the original package inventory and released their leases. |

The Android 9 watchdog stopped `system_server` when `installd.prepareAppProfile` blocked during user unlock. That stall also occurred with the original user in the foreground.

```mermaid
flowchart LR
    A["Create owned test user"] -->|boots| B["Background user"]
    B -->|unlocks| C["Installation of signed helper"]
    C -->|admits| D["Instrumentation under owned user"]
    D -->|releases| E["Owned user and lease"]
```

<details>
<summary><strong>Legend — test-user lifecycle</strong></summary>

- The launcher keeps the original user in the foreground throughout.
- Record boot ID and `system_server` PID for continuity. Verify the original package inventory during cleanup.

</details>

[Versioned launcher](../../atf-test-android/tools/README.md#whist-native-distribution) · [Native transfer receipt](../../artifacts/qualification/android-distribution/evidence/downloadmanager-qualification.json) · [Remaining controls](../feedback/ATF_Governance.md#native-acceptance-of-distribution)

[Android 9 archive parsing](https://android.googlesource.com/platform/frameworks/base/+/refs/tags/android-9.0.0_r47/core/java/android/content/pm/PackageManager.java#4809)

### Controlled DownloadManager responses

The loopback fixture serves a copy of the exact published APK to the same Android receive and archive checks.
The matrix records each case. Qualification requires the exact-APK control and all five expected rejections.

| Fixture | Original cause expected in Extent |
| --- | --- |
| HTTP 404 | `DOWNLOAD_MANAGER_FAILED_404` |
| Well-framed short APK | `APK_RESPONSE_LENGTH` |
| Changed bytes at the expected length | `APK_RESPONSE_SHA256` |
| Exact APK with a different expected certificate | `PACKAGE_MANAGER_CERTIFICATE_MISMATCH` |
| Accepted request with no response body | `DOWNLOAD_MANAGER_DEADLINE` |

- DownloadManager made the positive loopback request. The server wrote 1,998,848 of 2,269,345 bytes before a socket failure.
- DownloadManager recorded zero bytes and waited to retry. The background-user matrix reproduced the watchdog abort before any case returned.

## Process of a version

The [qualification guide](../testing/ATF_ReleaseQualification.md) owns test selection, HTML review and candidate preparation.

```mermaid
flowchart LR
    SOURCE["Pinned commit and version"] -->|build once| APK["Signed APK"]
    APK -->|review evidence| QUALIFIED["Qualified candidate"]
    QUALIFIED -->|attach exact APK and checksum| DRAFT["Draft for the source tag"]
    DRAFT -->|publish| RELEASE["Versioned release"]
    RELEASE -->|download and compare| DOSSIER["Verified dossier and links"]
```

<details>
<summary><strong>Legend — publication order</strong></summary>

- After `git fetch`, verify the source commit with `git merge-base --is-ancestor <commit> origin/<branch>`. The tag resolves to that exact commit.
- Pin the external build copy. Use the same signed APK for package checks, selected scenarios and distribution.
- Create a draft for the tag. Attach the APK and checksum and compare their identities with the delivery register. Prepare assets before promotion. [GitHub release management](https://docs.github.com/en/repositories/releasing-projects-on-github/managing-releases-in-a-repository)
- Publish the edition and mark it as latest. Ship binary corrections in a new version. [GitHub Releases](https://docs.github.com/en/repositories/releasing-projects-on-github/about-releases)
- Verify the declared download channel before updating the register, links and dossier. Project policy governs the retained dossier independently of GitHub’s repository settings.

</details>

## Maintenance releases

A maintenance release uses checks selected from the actual code diff. Version numbering alone never justifies fewer checks; rule, save, SDK or dependency changes can require additional qualification. Governance reads release snapshots and candidate metadata while keeping parallel work separate.

| Control | Minimum for patch | When it expands |
|---|---|---|
| Sources and build | Identified commit, external copy, `assembleRelease` and `lintVitalRelease`. | Changed dependencies, platform or build configuration. |
| Behavior | Components and regressions for the changed area, including relevant rejection cases. | Changed rules, scoring, persistence or AI policy; selection follows the affected contract. |
| Governance | Release layout and presentation, plus links and style for affected documents. | Architecture or contract changes add their owning controls. |
| APK | Identity, SDKs, CRC, signature, alignment, upgrade key compatibility and SHA-256. | Manifest, install or compatibility Android changed; add native smoke. |
| Interface | Geometry components and focused native sanity for the changed interaction when required. | New profiles or transitions require distinct acceptance; do not repeat a full match at every resolution automatically. |
| Distribution | Asset and checksum, followed by a download through the declared channel with matching size and SHA-256. | Channel or signing changes require renewed distribution checks. |

Selected tests must pass; a relevant failure blocks publication. Record missing native checks and reasons in the technical dossier, without inheriting prior APK qualification or adding diagnostic noise to the release page.

### Hand over the patch

1. Update `versionName` and increment `versionCode` in Gradle; pin the built commit. Compare relevant parallel source changes before publication.
2. Run the selected checks in external staging; prepare commands, JUnit results and logs for `artifacts/<versionName>/reports/`, with a short reading guide. Extent reports derive from actual executions; label historical references explicitly.
3. Place the audit copy of the signed APK `WhistLab-<versionName>.apk` and checksum in `artifacts/<versionName>/`; keep the current and immediately preceding edition. Archive older editions outside the active catalogue only after verifying their identities and hashes. The README links to the GitHub release asset. Use the retained copy to verify integrity.
4. Update the new version's manifest and README, `artifacts/index.json`, catalog and bullet-point notes against the previous version. Change generic guides only when their process or contract changes.
5. Run governance checks before publishing the tag and verified assets. Download the full APK from the advertised channel. Update the README links after verifying the version, size, SHA-256 and CRC. A versioned link identifies the qualified APK, while `releases/latest` does not pin its identity.

Keep draft metadata separately in `github-release-draft.json`; `github-release.json` describes actual publication. Draft URLs may contain `untagged`, so recheck published note links against canonical asset URLs after publication. Supply the tag and source commit explicitly and compare the response with APK identity.

Before creating a draft, the publication loader checks the new notes: one opening summary of at most 400 Unicode characters and separate change bullets of at most 300 characters each. Invalid notes stop before GitHub writes; published historical notes remain immutable. The [publication components](../../atf-tests/tools/publish-github-release.test.mjs) cover both languages and a hash-valid but editorially invalid candidate.

## Source and evidence commits

- **Sources:** the tag pins the qualified source commit. Compare all APK inputs, including new files; later documentation or evidence changes do not move the tag.
- **Evidence:** verify the actual download after publication and commit that evidence separately. Release notes pin this commit in `evidenceUrl`; metadata retains `sourceCommit` independently.
- **Linking:** The evidence commit exists before its hash is added to the release notes. A final commit records the link and the GitHub response. It does not attempt to refer to its own hash.
- **Audit identity:** [Release presentation governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) reads the index, manifest and direct report at the indicated commit. It compares the SHA-256 with the canonical report declared in the delivered dossier. If a rerun changes the canonical report, pin the new evidence commit in the release notes.
- **Closure:** After the final push, read the README on GitHub again and compare the exact URL with the downloaded asset. A local check alone cannot establish that the online document has been updated.

## Resumable publishing on GitHub

[Publication script](../../atf-tests/tools/publish-github-release.mjs) takes a candidate directory and its `READY_FOR_HUMAN_REVIEW` verdict.

- The manifest declares `PREPARED`, repository, access mode, canonical URL and hashes for the APK, checksum and notes.
- Push sources to `main` and the version tag to the qualified commit before invoking publication.
- Use `GH_TOKEN` or `GITHUB_TOKEN` in the process environment. Keep the publication run directory outside the project and candidate.

```powershell
node .\atf-tests\tools\publish-github-release.mjs publish $ProjectRoot $CandidateDir $VerdictFile $PublicationRun
```

Resume with the same qualified manifest, verdict and original run directory. Retain them until publication and retention checks finish.

- The `github-publication.json` journal binds commit, manifest hash, asset hashes and numeric draft/asset IDs. Persist intent before calls with potentially ambiguous outcomes.
- Atomic writes and `.lock` prevent concurrent publication in the same run directory. After a forced stop, check the recorded PID before removing a stale lock.

| Situation | Resume behavior |
|---|---|
| GitHub returns 422 during creation | Reread authenticated inventory. If no matching draft exists, correct the cause before retrying. |
| Connection lost during creation | Search every page by tag and manifest marker. If still uncertain, inspect authenticated inventory and resume once the draft is observable. After saving IDs, use those exact IDs. |
| Upload interrupted or returns 422 | Reread the asset, download and compare size and SHA-256. Different bytes stop publication. Remove an empty `starter` asset only by its recorded ID in the owned draft when the journal identifies that interrupted upload. |
| Promotion response lost | Reread the same release ID and verify published assets. Do not repeat confirmed promotion. |

Preserve the `atf-publication` HTML marker when adding the commit-pinned audit link. After promotion, push the updated catalog, manifests and README to `main`. [Rotation preflight](ATF_ReleaseRetention.md#download-verification-before-rotation) compares them against actual downloads.

## Folder of a version

[Release catalog](../../artifacts/README.md) retains the current and immediately previous editions in `artifacts/<versionName>/`. Each version's presentation and metadata link to `reports/`. [Retention policy](ATF_ReleaseRetention.md) defines replacement, archiving and explicitly requested GitHub reset.

| Entry point | Responsibility |
|---|---|
| `artifacts/index.json` | Schema 2 declares `currentVersion` and at most two `versions`, current first; primary links identify that version. |
| `artifacts/README.md` | Stable catalog and entry point to active delivery. |
| `artifacts/<versionName>/README.md` | Presents the edition, identified APK, state of handoff and links to metadata and reports. |
| `artifacts/<versionName>/reports/README.md` | Explains selected tests, reports, results and qualification limits. |
| Manifest and directory metadata | Bind `versionName`, tag, assets, checksums and notes; relative paths start at the version directory. |
| Reports, captures, results and logs in `reports/` | Retain identified executions, negative diagnostics and labeled copies; local links start at that subdirectory. |
| [Test strategy](../testing/ATF_TestingStrategy.md) | Owns shared selection principles independently of release versions. |

- Qualify the new external candidate before retiring editions older than the immediate predecessor. Update catalog and index after identity verification; canonical `artifacts/` retains both editions and their APKs.
- Move reports and supporting files together, compare hashes and repair active references. Preserve the meaning of captured absolute paths and historical commit URLs.
- The [artifacts catalog](../../artifacts/README.md) holds qualified dossiers. Keep builds and intermediate proof in the external run directory. [Retention](ATF_ReleaseRetention.md)
- Start release descriptions with a short summary and separate change bullets. Review them before sealing the manifest.
- GitHub Release notes link to the version README at an identified commit. Navigation updates neither move the tag nor replace the binary asset.

[Release-layout governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java) rejects unregistered files, excess active versions, missing metadata and divergent identities. Integrity and link checks complete this structural contract.

### Main link and download test

| Situation | Presentation and verification |
|---|---|
| Local candidate | Exact `artifacts/<versionName>/` directory link, `PREPARED` state and local APK; no claim of GitHub publication. |
| Asset published | Direct link `releases/download/<tag>/<apkName>`. The label, tag and file identify the same version. |
| Authenticated GitHub asset | `PUBLISHED` with `accessMode=AUTHENTICATED`; `authenticatedDownload` proves an account session through a RAG-approved channel. The API records HTTP 200; Browser MCP records completed download. Both verify URL, bytes, SHA-256 and CRC without retaining credentials. |
| Verified public copy | `PUBLISHED_SITE` with `accessMode=ANONYMOUS`; `publicDownload` verifies page, APK and checksum over HTTPS without credentials. |
| Complete copy | Successful response, exact size and SHA-256, valid ZIP CRC, Android manifest and application code. Never rename an error response to `.apk`. |
| Verified channel | Each receipt qualifies only its declared access mode. Authenticated success does not prove anonymous access; a public copy does not prove GitHub account permissions. |
| Unique identity | `currentVersion`, manifest, label, APK name and URL identify the same edition. Evidence of any previous version remains only audit references. |

Download under a temporary name and assign the final extension only after verification. On transition to `PUBLISHED`, replace the local link with the same version's distribution URL.

### Anonymous access and public route

1. After publishing, open the delivered README in a signed-out browser. Follow its APK link and download the APK and checksum without cookies, an Authorization header or a token. Compare the size and SHA-256 with `release-validation.json` and the published checksum.
2. On HTTP 404, check repository, README, release page and asset separately. Compare anonymous and owner-session responses. If the profile or other public repositories are also inaccessible, retain URLs, UTC time, HTTP status and request IDs for [GitHub Support](https://docs.github.com/en/support/contacting-github-support/creating-a-support-ticket). One anonymous 404 does not establish the cause.
3. If GitHub remains inaccessible without signing in, publish the signed APK and checksum on a public HTTPS host controlled by the project. The stable APK URL ends in `/v<versionName>/WhistLab-<versionName>.apk` and contains no query string or fragment. If the GitHub README is also inaccessible, publish an identified copy on the public site and verify its link. Republish the copy when the download version or destination changes.
4. Record the declared mode in `artifacts/<versionName>/reports/distribution-verification.json`: `authenticatedDownload` for authenticated GitHub downloads or `publicDownload` for an anonymous site. The authenticated channel and its proof must match `release-tools/config/release-platform-rag-policy.json`. The API records `httpStatus=200`, and Browser MCP records `downloadCompleted=true` after the download completes. Compare the resulting file. Do not store cookies or authorization headers. Retain only verifiable metadata. Update the main link, regenerate the dossier integrity record and run governance. After the push, read the README again and download from that exact link again using the same access mode.

Run from the project root and supply the direct URL copied from the published README.

```powershell
$version = (Get-Content artifacts/index.json -Raw | ConvertFrom-Json).currentVersion
$expected = (Get-Content "artifacts/$version/release-validation.json" -Raw | ConvertFrom-Json).release
$downloadUrl = Read-Host 'URL-ul direct din README'
$payload = [IO.Path]::GetTempFileName()
try {
    $status = curl.exe -q --fail --location --silent --show-error --max-time 60 `
        --proto '=https' --proto-redir '=https' --output $payload --write-out '%{http_code}' -- $downloadUrl
    if ($LASTEXITCODE -ne 0 -or $status -ne '200') { throw "Download returned HTTP $status" }
    $bytes = (Get-Item -LiteralPath $payload).Length
    $sha256 = (Get-FileHash -LiteralPath $payload -Algorithm SHA256).Hash.ToLowerInvariant()
    if ($bytes -ne $expected.apkBytes -or $sha256 -ne $expected.apkSha256) {
        throw 'Downloaded APK differs from the manifest'
    }
    [pscustomobject]@{ HttpStatus = [int]$status; Bytes = $bytes; Sha256 = $sha256 }
} finally {
    Remove-Item -LiteralPath $payload
}
```

<a id="browser-download-qualification"></a>

#### Browser download qualification

The checks on 22 December 2026 covered the published APK and SHA-256 file. [Whist 0.34.0 release](https://github.com/crististefanita/whist/releases/tag/v0.34.0)

| Route | Observed result |
|---|---|
| Signed-out browser | Downloaded the APK and checksum file. The APK matched the checksum, and the link in the release notes opened the commit-pinned audit. |
| Anonymous HTTP | The release page and pinned audit returned `200`. Both direct download links returned `302`. |
| Authenticated GitHub API | Received the same APK and checksum bytes as the browser. The audit content matched the pinned commit. |

[Qualification receipt](../../artifacts/qualification/browser-download-audit/evidence/qualification.json) · [Pinned audit](https://github.com/crististefanita/whist/blob/2920b431e2f0dbde87c7f19860e469465488de28/artifacts/0.34.0/reports/README.md)

### Automatic distribution checks

| Control | Purpose and limit |
|---|---|
| [Link governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseArtifactLayoutGovernanceTest.java) | Same version in catalog, label and APK; rejects ambiguous `latest`, Raw/blob links, competing downloads, old README APKs and retired directories. |
| [Download components](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/ApkDownloadComponentTest.java) | Real loopback HTTP: complete download, 404, text masquerading as APK, truncation, excess bytes, wrong SHA-256 or CRC, divergent metadata and credentials not forwarded across origins. ZIP fixtures do not qualify Android installation. |
| [Identity selection](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/DownloadSelectionComponentTest.java) | Prior-version success does not qualify the current candidate's download. Byte counts are read exactly without lossy conversion. |
| [Live acceptance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/download/PublishedApkDownloadAcceptanceTest.java) | Explicit GitHub download with version, bytes, SHA-256, CRC and Extent verdict. Targets only `currentVersion`; missing publication yields HTTP 404 and FAIL without falling back to an older APK. |

With available dependencies in an external copy, run components without GitHub access:

```powershell
mvn -B -o -pl atf-tests -am '-Dtest=ReleaseArtifactLayoutGovernanceTest,ApkDownloadComponentTest,DownloadSelectionComponentTest' '-Dsurefire.failIfNoSpecifiedTests=false' test
```

After publication, check the current APK via separate network sample:

```powershell
mvn -B -o -pl atf-tests -am '-Dtest=PublishedApkDownloadAcceptanceTest' '-Dsurefire.failIfNoSpecifiedTests=false' '-Datf.release.download.enabled=true' '-Datf.release.download.scope=current' test
```

- **Channel:** read tokens from `GH_TOKEN` or `GITHUB_TOKEN`, never arguments, YAML or reports. The test neither publishes nor installs the app.
- **Scope:** only `atf.release.download.scope=current` is accepted. Identity and size come from the current manifest, including `PREPARED`; the test checks actual publication.
- **Report:** `atf.release.download.report-directory` requires an absolute path and defaults to TMP. Publication failures remain FAIL without inheriting an older subset's PASS.
- **Offline suite:** normal governance excludes `release-download-live`; explicitly select network acceptance without treating its omission as a pass.

- **Inventory: ** structured index, folders and catalogue form the same population checked.
- **Qualification:** structure checks and [release-note asset binding](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) are separate controls. Their success does not prove channel access, full Git provenance or report autonomy.

### Integrity of files and results

[Integrity governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseIntegrityGovernanceTest.java) reads the APK and active dossier without modifying them. It compares canonical path, size, SHA-256 and checksum, reads every ZIP entry for CRC, and rejects duplicate names or unsafe paths.

| Verified link | Contract |
|---|---|
| Manifest–payload | `integrity.files` lists every payload file, size and SHA-256, excluding the manifest itself. Added, removed or modified files invalidate the observation. |
| Manifest–JUnit | Each group declares exactly its retained XMLs. Recount cases, require unique class/name identity, and compare XML attributes with declared totals. |
| Manifest–audited HTML | Audited groups declare canonical HTML and an execution receipt. Recount invocations, comparisons and verdicts under their owner; do not retain parallel XML reporting for the same selection. The schema distinguishes older, unmigrated results. |
| Qualified result | Actual cases and zero failures, errors or omissions are required; an empty container does not invent tests. A zero-failure header does not hide an item `failure`, `error` or `skipped`. |
| Manifest–inputs | The source-input file is hash-inventoried; declared fingerprint and commit agree, and paths and hashes are valid and unique. |

Record hashes explicitly after finalizing payload files:

```powershell
node atf-tests/tools/record-release-integrity.mjs
```

- **Recording:** the tool selects the indexed version, verifies inventory stability and updates `integrity`. `observedUtc` records byte observation, not a new test execution, verdict or publication state.
- **Git:** the [`text` attribute](https://git-scm.com/docs/gitattributes) is disabled by `.gitattributes` throughout `release`. Governance checks the effective attribute of each payload, including local overrides; before push, Git object bytes must match the manifest.
- **Verification:** run governance after recording. Rehashing cannot make failed JUnit results or a corrupt APK valid.
- **Limits:** CRC and SHA-256 prove local integrity separately from APK signing, binary-manifest identity, reproducible build and published-commit identity. This inventory does not by itself compare the full external archive or live-source population.
- **Catalog:** validate section boundaries before resolving the current entry; diagnose missing or reversed headings. A version in the general table does not replace its link in the current section.

## Presentation of a version

The release page addresses users. Keep three bullet-based sections and link to the audit dossier:

| Section | Content |
|---|---|
| Download | Browser login, APK direct link and version checksum. |
| Improvements compared to the previous version | Confirmed changes for the published binary with the version of comparison identified. |
| Documentation | The link to reports and provenance in an identified commit. |

- **Opening summary:** new publications begin with one paragraph of at most 400 Unicode characters. Keep each confirmed change in a separate bullet of at most 300 characters; validate this layout before creating a GitHub draft.
- **Comparison:** when differences from the previous version are unverified, use **Overview** and describe only known capabilities. Do not invent history; collect the next release's changes during development.
- **Audit:** counts, technical verdicts, untested-device limits and distribution diagnostics belong in the evidence dossier. Link to them without overloading product presentation.

[Presentation governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) compares notes with assets and catalog: bullets, APK destination, checksum, audit link and declared comparison or explicit overview. Negative cases cover Raw links, wrong versions, missing comparison baseline and test diagnostics in product notes.

## New Android window and versions

[Android documentation](https://developer.android.com/develop/ui/views/layout/edge-to-edge) describes edge-to-edge behavior for apps targeting SDK 35 or later on Android 15 and newer. [WindowContent](../../whist-lab-app/app/src/main/java/ro/whistlab/app/window/WindowContent.java) separates inset protection from window measurement:

| Code | Implemented behaviour |
|---|---|
| `protect`, API 35+ | Adds system bars, cutouts and IME to original padding and consumes the insets. Stored base padding prevents accumulation on repeated application. |
| `widthDp` / `heightDp`, API 30+ | Measures the current window excluding bars and cutouts regardless of visibility. IME is not subtracted here; root protection has its own path. |
| Previous systems | Measurement uses platform configuration; the protection listener is not installed by this class before API 35. |

[Window components](../../whist-lab-app/app/src/test/java/ro/whistlab/app/window/WindowPaddingComponentTest.java) verify arithmetic and layout budgets. [Native acceptance](../feedback/ATF_Android.md#native-acceptance-on-android-17) checks the actual viewport, gestures, three-button navigation, clipping and keyboard; the JVM model cannot establish those results.

## Memory and Diagnosis on Android 17

[Android 17 / API 37](https://developer.android.com/about/versions/17/behavior-changes-all) applies memory limits even to apps targeting older versions. Identify limiter involvement through `ApplicationExitInfo`, `REASON_OTHER` and a description containing `MemoryLimiter:AnonSwap`.

- Identify the APK, system, table profile and application status of the same execution.
- Record baseline memory and its evolution during resume and across hand sizes; AI search cost and responsiveness require their own measurements.
- Correlate exit reasons with Android runtime logs, process identity and execution interval. An isolated code or message is insufficient.
- Preserve system acceptance limits and explicitly record incomplete diagnosis. JVM calculations do not qualify Android process memory.

## Data restoration

1. Export existing application saves before intervention.
2. Check the integrity of the export prior to installation, reset or cleaning.
3. Treat reading error as error without interpreting it as data absence.
4. Verify restoration and schema compatibility before removing the backup.
5. State limits for missing migration information explicitly.

[Application build](../../whist-lab-app/README.md) · [Android testing](../testing/ATF_Android.md) · [Score history](../game/ATF_ScoreHistory.md)
