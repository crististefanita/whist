# Good documentation practices

## Overview

Documentation explains a contract, its owner, and how to use or verify it. Current code, configuration, and tests define behaviour; proposals and unverified limits must be explicit.

## Responsibilities

```mermaid
flowchart LR
    SOURCE[Code, POM and tests] -->|defines| CONTRACT[Stable contract]
    CONTRACT -->|is explained by| DOC[Owning document]
    CHECK[Governance and review] -->|checks| DOC
    GAP[Open gap] -->|is tracked in| FEEDBACK[Feedback]
```

<details>
<summary><strong>Legend: source, contract and gap</strong></summary>

- Each stable rule has one owning document.
- Feedback records the remaining gap and its closure criterion; execution results are archived separately and do not automatically become contracts.

</details>

## Organisation of guidelines

- The docs root owns the area index; each area README explains its boundary and routes readers to the responsible guide.
- The group follows the reader's questions and responsibilities: game, decision, learning, testing, publication, platform, governance and feedback.
- The complementary guides of the same area stay together; a new subdirectory requires a distinct responsibility and several documents justifying it.
- Group documents by a distinct responsibility and reading path; split an area when its ownership becomes unclear, not to meet a file-count target.
- A new file appears when it holds a contract or a process of its own; a title or an additional example may remain a section.
- A guide covering two mechanisms states their boundaries and links to each owning contract.
- The priority index `docs/feedback/README.md` separates offline work packages from acceptance/research gates. IDs are unique across tracks, scores from 1–100 descend within each table, and local owner links include valid fragments; the [governance test](../../atf-tests/src/test/java/atf/tests/governance/documentation/feedback/FeedbackIndexGovernanceTest.java) checks every table and negative cases.


- [Mechanism ownership](../../config/documentation-ownership.json) assigns one owning guide to each extracted mechanism; entry guides link directly to their owners, and owners link back.
- `DOC-OWNER-CONFIG` rejects missing declarations for existing registries, duplicate JSON keys, non-integer schema versions and non-text identities; no partial plan is admitted. Diagnostics retain the reviewed policy/registry path and parser line.
- `DOC-OWNER-ROUTE` identifies a missing direct route. Ownership and local-link validation share URI decoding and checkout boundaries; external references cannot count as ownership or abort inspection, and valid encoded paths or fragments retain their meaning.
- Fenced or inline code examples cannot satisfy navigation.
- [Ownership components](../../atf-tests/src/test/java/atf/tests/governance/documentation/ownership/DocumentationOwnershipComponentTest.java) compare selected/full CLI diagnostics and deliberately remove routes or corrupt the registry.

The orientation name is `README.md`. Descriptive guides use `ATF_<PascalCase>.md`, with short names in the context of the area; language or profile is indicated only when they distinguish real contracts.

A completed backlog has no minimum row quota. Declare a fully empty register with `<!-- feedback:empty -->`; the marker cannot coexist with active rows or come from a fenced example. Select named IDs before work, retain exact closure evidence externally, and remove a parent gate only when its required verification level is met.

<a id="feedback-and-closure"></a>

## Feedback and closure

| Record | What it holds |
|---|---|
| [Feedback](../feedback/README.md) | Owner, priority, remaining gap and acceptance level. Identify whether the item is a demonstrated defect, a qualification gap or a research hypothesis. |
| Owning guide | Stable behavior or procedure, source references and verification boundary. Consolidate duplicate rules and update incoming links. |
| Release or run dossier | Exact source, test or device profile, original result and relevant rejection cases. |
| [Test-change controls](ATF_TestChanges.md) | Source-bound control IDs, reviewed bases, required proof and reconciliation. Keep these records until the control has been reconciled. |

Close the criterion when the expected behavior and relevant rejection cases meet the declared level on the identified source. Keep any open criteria in their owning register.

The feedback index links to verified results from the latest delivery. Feedback pages record findings, remaining acceptance criteria and closure evidence. Keep reusable procedures in their owning guides and source-bound declarations in the [test-change proposals register](ATF_TestChangeProposals.md) or the [reviewed baseline](ATF_TestChangesBaseline.md).

## Single contract and explicit stage

Each mechanism has only one guide responsible for definitions and full procedure. An index or neighbouring guide may provide a brief overview linked to the contract; formulas, inventories, and procedures stay with their owner.

| Status | Allowed claim |
|---|---|
| Implemented | Name the consumer, domain and limit in the current code. |
| Proposed | Specify the required mechanism, the owner and the qualification criterion; it remains distinct from the existing capability. |
| Qualified | Identify the actual level checked; the result and identity of the copy shall be kept externally. |

When statements conflict, check code and configuration, narrow the claim to the verified scope, and track the gap in feedback. A process requirement, a past structural test or a declaration field does not prove the implementation of the mechanism on its own.

## First screen

| Question | Visible content |
|---|---|
| What is it and what is it for? | Title and brief orientation. |
| Who owns the behaviour? | Owner, inputs, and limits. |
| How does it work? | The main relationship, by schematic, list or compact table. |
| How do I check it? | Test, command or observable criterion with its level. |
| Where can I read more? | Links to responsible documents and relevant sources. |

The purpose, responsibility and the main limit remain visible. The secondary details, the long exceptions and justifications may be in folding blocks.

<a id="main-readme"></a>

## Main README

The main README guides the reader to the product, source code and verification.

- Present the game with the direct APK download and the browser link. Identify the current APK as specified by the [public README contract](../testing/ATF_ReleaseQualification.md#public-readme-contract).
- Place the shared engine and platform map immediately after the game links. Use the module table to explain responsibilities and link to each owner. Keep the full build, qualification and publication workflow in the [delivery guide](../platform/ATF_AndroidDelivery.md#android-release-flow).
- After the map, provide a short local check and links to strategy, governance, and qualification. The rules of the game, the publication steps and the results have their own guides and folders.

Verify the map against the [Maven reactor](../../pom.xml), [Gradle modules](../../whist-lab-app/settings.gradle) and the configuration of each consuming module. Build declarations define the scope of test dependencies. [Map governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/factual/DocumentedModuleMapGovernanceTest.java) checks modules, direct dependencies and application edges for omissions, incorrect scopes and reversed relationships.

## Language, style and prose

- All Markdown documents use English on `main` and Romanian with diacritics on `main_RO`, at matching paths. Stable filenames and API identifiers retain their spelling. Keep heading levels, table shapes, diagram topology, link destinations and commands synchronized.
- Executable files remain identical between editions. Only the documentation language and pinned bilingual-review metadata vary; compare Git blob identities and check the documented Maven/Gradle map before publishing either edition.
- The titles, tables, diagrams and foldable summaries shall use the language of the document.
- Language checks classify visible prose; Markdown destinations, inline code and HTML anchor attributes remain technical data. Text inside or beside an anchor is still checked, and escaped markup remains visible prose.
- API identifiers, the quoted commands and labels shall be kept in accurate form.
- Use one main title, an `Overview` section in English or `Pe scurt` in Romanian, progressive headings and lists marked with `-`.
- A visible paragraph has at most three sentences; use a structure that makes responsibilities and comparisons easy to scan.
- Fonts and colors belong to the application that displays Markdown; documents use semantic structure without local CSS.
- Each block of code has its declared language, and each collapsible section has an explicit summary and balanced delimiters.

### Operational terminology

Describe the operation defined by the code: a directory contains files, a source snapshot pins inputs, an asset is a published download, and a receipt records an observation. A checksum establishes byte identity; it does not prove application behavior or public access.

The terminology rule rejects reviewed translation artifacts in visible English, including table cells and link labels. Technical literals, URLs and fenced examples keep their spelling. The same rule runs through the CLI and suite; editorial review still verifies meaning against code and Romanian documentation.

### Release presentation and original evidence

Release guides use the branch language at their canonical paths. Translating presentation does not change the APK, test results, source identity or canonical audit reports.

| Responsibility | Verification |
|---|---|
| Original publication text | `documentation-provenance.json` pins original document paths, byte lengths and SHA-256 to a Git commit |
| Translated presentation | Language governance checks every Markdown document, including table cells, link labels and diagram captions |
| Payload inventory | Re-observe hashes after presentation changes; preserve all qualification and binary facts |
| Romanian edition | Keep the same document structure and technical examples; verify the pinned EN/RO review |

## Shared algorithms and local accountability

[Governance Kit integration](ATF_Governance_Library.md) defines the pinned common library. The [local facade](../../atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java) retains consumer policy and preserves diagnostic identifiers and source positions.

| Owner | Contract |
|---|---|
| Shared library | Portable parsing, documentation rules, syntax facts and publication verification. |
| Local facade | Required documents, edition, release classification and canonical deduplication of CLI selections. |
| Local policy | The explicit `BULLET_ONLY` legend profile, release/APK/content checks, ownership and technical feedback completion markers. |
| Native wrappers | Original identities, malformed/missing-input controls, repairs and actual suite discovery. |

[Native adoption](../../atf-tests/src/test/java/atf/tests/governance/library/GovernanceLibraryAdoptionTest.java) verifies the loaded pair, independent standalone compiler bridge and absence of copied shared implementation.
## Diagrams and tables

- A diagram answers a question and uses short concepts with verbs on the edges.
- New flows and dependencies prefer left-right reading; states and time order use the appropriate form of relationship.
- Every Mermaid diagram is immediately followed by one closed `<details>` block without `open`; its explicit summary starts with **Legend** and names the scope.
- Explain relationships, ownership and proof limits with top-level `- ` bullets: one concise point per bullet, with indented continuation only for the same point.
- Keep prose paragraphs, tables, code examples and nested sections outside the legend; link to the owning guide or use a separate reference block for a long inventory.
- Apply this contract throughout the document inventory, including module READMEs and delivery indexes. Fenced Markdown examples remain examples, not rendered diagrams.
- Tables compare parallel information; two main tables have an explanation or a section of another role.
- A dependency map matches the POM files and distinguishes runtime, test, and optional dependencies.

| Diagnostic | Required correction |
|---|---|
| `DOC-DIAG-LEGEND` | Restore the immediate collapsed block, explicit summary and closing delimiter. |
| `DOC-DIAG-LEGEND-BULLETS` | Replace unstructured or empty legend content with concise responsibility and boundary bullets. |

[Diagram governance](../../atf-tests/src/test/java/atf/tests/governance/documentation/DocumentationDiagramGovernanceTest.java) scans the live inventory. [Parser regressions](../../atf-tests/src/test/java/atf/tests/governance/documentation/diagram/DocumentationLegendRulesUnitTest.java) cover syntax combinations; [CLI components](../../atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java) compare full and file-selected diagnostics without changing the source.

## Stable content and variable data

The values defined by the rules, the limits of the API and general teaching examples are part of the contract. Current results are kept externally; the evidence selected for a delivery enters into [release dossier](../platform/ATF_AndroidDelivery.md#folder-of-a-version), separate from generic guides.

- Active technical controls have their identity and reconciliation cycle; the closure of the feedback retains the control until its criterion is demonstrated.
- The identifier of a YAML control recognised by the scheme shall be technical and kept intact.
- The verification of project identifiers protects prose and other fields; an incomplete block or one that lacks the control schema does not receive this classification.
- Address `releases/latest` and the declared delivery destinations are only technical data in Markdown links: the tag page, APK and checksum come from the same [Typed identity](../../atf-tests/src/main/java/atf/tests/distribution/ApkDownloadTarget.java), selected by [project policy](../../config/atf-governance-policy.json). Visible label, other versions or repositories and query, fragment or suffix addresses remain verified. This classification does not prove download availability, remote publication, or APK integrity.

## Review and synchronization

The [documentation workflow](../../.github/workflows/whist-documentation-editions.yml) checks the current `main` and `main_RO` pair on either push. It compares both current inventories and their shared review record with the pinned pair. Publish the Romanian content first, then record the same review on both branches. An intermediate push can fail until the second branch arrives.

The notes in the Release page are a user presentation: download and changes in the bullets, followed by a link to evidence. [Delivery contract](../platform/ATF_AndroidDelivery.md#presentation-of-a-version) defines the confirmed differences from the previous version and the summary **Overview** used when the comparison is not established.

[Governance of presentation](../../atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleasePresentationGovernanceTest.java) validates this perimeter separately from the technical guides. The test details and the limits of the devices shall be kept in the record of the version.

1. Read source, configuration, test and responsible guide in their current state.
2. Classify information as a stable rule, proposal, gap, or execution result.
3. State the claim and its limit, linking to the source that defines it.
4. Check the destinations and fragments of the links, including after moves or consolidation.
5. Compare files again before writing and preserve concurrent changes.
6. Perform relevant checks and identify the validated root, inventory and sources.

Claim traceability follows `claim → live source → owning document → test or criterion → executed layer`. A valid path does not prove the meaning of the statement, and a structural test does not certify the interaction of Android.

## Documentation governance CLI

[Launcher](../../scripts/run-documentation-governance.ps1) accepts the explicit root of the project and one or more documents. Omitting `-File` checks the complete inventory. API Java and suite use the same [rules](../../atf-tests/src/main/java/atf/tests/documentation/DocumentationGovernance.java).

<details>
<summary><strong>Check selected files with the documentation CLI</strong></summary>

```powershell
.\scripts\run-documentation-governance.ps1 -ProjectRoot $ProjectRoot -File @(
    'README.md', 'docs/governance/ATF_Documentation.md'
) -Json
```

</details>

- The paths are relative to the project. The inventory includes every Markdown file outside generated directories. Explicit selection rejects external paths, indirect paths, and generated files.
- The launcher requires JDK 21, cached Jackson/SnakeYAML dependencies and the pinned Governance Kit/Core JARs in `lib/`. `-MavenCache` selects the local repository, and `-ScratchRoot` indicates an existing external directory for compilation. The launch uses the cache for reading and compiles only the necessary CLI sources.
- Option `-Json` maintains the code, file, line, finding, rule and remedy. The verdict is the same on the file regardless of the selection. Local links shall be validated in the context of the entire project.
- Exit code `0` means success, `2` means documentation violations, and `1` means invalid input or an execution error. [Fixture checks](../../atf-tests/src/test/java/atf/tests/governance/documentation/cli/DocumentationGovernanceCliComponentTest.java) cover diagnostic parity and rejected inputs.

Documentary verification includes structure, links, fragments, prose, style, diagrams, local editorial content and feedback rules. [Governance Suite](README.md#isolated-execution) also verifies claims that depend on sources, inventory of modules and delivery.

## Editorial verification and evaluation

[Local Suite](README.md) checks the structure, prose, style, diagrams, links and source perimeter. Local links should be resolved in checkout, including after a symbolic path is resolved. References to other projects shall use stable URLs.

For verifiable statements, use a table in the responsible guide and compare its values against the implementation. Keep one valid case and controlled mutations for incorrect values and missing or duplicated rows. [Documentation collection](../testing/execution/ATF_Collections.md) compares the [Whist score table](../game/README.md#score-and-series) with the engine.

- Compare the published English rules with English in-app help. The Romanian app help is verified against the Romanian test fixture and documented on `main_RO`.
- Check engine rules against independent data and expectations.
- Inject a controlled change of meaning and require a diagnostic identifying the affected statement.

| Editorial criterion | Maximum score |
|---|---:|
| Fitness to code and limits | 20 |
| Single responsibility and contract | 20 |
| Navigation and sustainability of links | 20 |
| Useful clarity and density | 20 |
| Verifiability | 20 |

The same grid applies to the whole revised set. Keep the score and its justification in the external audit; passing automated checks does not imply a perfect score or close a product acceptance criterion.

[Documentation index](../README.md) · [Change of tests](ATF_TestChanges.md) · [Responsibilities and gaps](../feedback/README.md)

## Library source notes

The six guides in `lib` may end with one marked canonical library-source note.
The source link provides navigation; the local POM, provenance and tests define
the consumed version and acceptance. Other project references remain subject
to the documentation policy.
