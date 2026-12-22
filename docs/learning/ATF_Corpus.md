# Game corpus contract

## Overview

The corpus supplies recorded games for replay, selection and offline analysis. The repository owns the schemas and validators, and the configured external store holds the games and manifests. The [evaluation registry](ATF_EvaluationRegistry.md) separately records reserved and exposed seed ranges.

## Data model

Replay takes a game file and an explicit expected SHA-256. For archived entries, use the digest from the source manifest.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    SOURCE["Game file"] -->|check| GATE{"Digest and rules"}
    GATE -->|accept| GAME["Validated game"]
    GATE -->|reject| STOP["Replay refused"]
    GAME -->|project| OBS["Actor observation"]
```

<details>
<summary><strong>Legend — replay and visibility</strong></summary>

- The replay tool compares the expected digest with the file bytes. The independent validator then checks the complete game, including card ownership, legal moves and scoring.
- An actor observation contains that seat’s hand and the public prefix at the decision. Exporting observations for training separately requires the `development` partition.
- A digest binds the bytes. The manifest and registry document provenance and eligibility.

</details>

| Entity | Contract |
|---|---|
| Game | Identity, partition, rule profile, policies and hand order. |
| Hand | Dealer, deal, trump and turn-up card, ordered bids, tricks and closing score. |
| Observation | Actor’s hand and public actions available at the decision. |
| Manifest | Selected files and their digests, parent identity and purpose. |
| Evaluation registry | Partition assignments and a record of exposed seed ranges. |

## Partitions and integrity

| Partition | Permitted use |
|---|---|
| `development` | Analysis and adjustment. Ordinary learning uses the configured active manifest. |
| `heldout` | Assessment of a frozen candidate. Record exposure in the registry before using the lot. |
| `reference` | Compatibility checks. Claims about playing strength require a dedicated evaluation lot. |

- Verify identities, partitions, paths and declared digests before use.
- Count repeated deals or traces once when assessing independence.
- Store the seed as an exact decimal string to preserve Java `long` precision.

<a id="independently-recorded-games"></a>

### Independently recorded games

| Admission step | Evidence to retain |
|---|---|
| Identify the recording | Keep the original file and its source-supplied digest, game identity, capture method, rules and who or what controlled each seat. Record the partition separately from source provenance. |
| Check prior exposure | Compare source identities and canonical deal and trace identities against the corpus and exposed evaluation lots. Count repeated material once. |
| Replay the game | Use archive replay to verify the deal, ordered bids, every play and scoring. Reject inconsistent actions or outcomes before building a forecast. |
| Compare the forecasts | At the submitted bid, give both estimators the same acting hand and public prefix. Derive the exact-contract label from the independently replayed trick count. |

The archive replay check establishes rules and input integrity. Cohort admission also needs independently documented origin and exposure history.

## Usage

| Task | Entry point |
|---|---|
| Locate the archive and active pointer | [Corpus configuration](../../config/learning-corpus.json) |
| Verify a file and replay its rules and score | [Archive replay](../../whist-lab-app/ai-lab/tools/corpus/whist-archive-replay.mjs) and [game validator](../../whist-lab-app/ai-lab/tools/corpus/whist-corpus.mjs) |
| Check the current development manifest | [Active curator](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) |
| Decide which games to select and how to assess policies | [Selection criteria](ATF_Selection.md) and [evaluation protocol](README.md) |

```powershell
$gamePath = Read-Host 'External replay JSON file'
$expectedSha256 = Read-Host 'SHA-256 declared in the source manifest'
node whist-lab-app/ai-lab/tools/corpus/whist-corpus-cli.mjs replay $gamePath $expectedSha256
node whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs verify-current
```

- Gradle exposes the same replay as `:ai-lab:replayArchive` with `-Pwhist.archive.file` and `-Pwhist.archive.sha256`. Invoke it explicitly for retained data. It runs outside `check`.
- The default components build [local legal fixtures](../../whist-lab-app/ai-lab/tools/testing/legal-game-fixture.mjs) independently of the validator. Operations on retained data use the external archive.

## Atomic tool publication

The [active curator](../../whist-lab-app/ai-lab/tools/corpus/whist-active-corpus.mjs) and [paired-batch composer](../../whist-lab-app/ai-lab/tools/learning/whist-learning-batches.mjs) share the [directory publisher](../../whist-lab-app/ai-lab/tools/qualification/atomic-directory.mjs). Both supply an existing parent and a fresh destination outside immutable inputs.

```mermaid
%%{init: {"themeVariables":{"fontSize":"15px"},"themeCSS":".nodeLabel, .nodeLabel p { line-height: 1.35 !important; } .edgeLabel, .edgeLabel p { font-size: 12px !important; } .node rect { rx: 6px; ry: 6px; }","flowchart":{"curve":"linear","nodeSpacing":24,"rankSpacing":32,"padding":8,"diagramPadding":16}}}%%
flowchart LR
    CLAIM["Exclusive claim"] -->|build| STAGE["Private stage"]
    STAGE -->|verify and rename| OUTPUT["Published result"]
    STAGE -->|on error| CLEAN["Owned cleanup"]
```

<details>
<summary><strong>Legend — ownership and visibility</strong></summary>

- The exclusive claim coordinates cooperating writers. The private stage is a sibling of the final directory on the same filesystem.
- The builders sync their files and write the manifest last. The publisher checks the claim, stage ownership and destination absence again before rename.
- Readers accept only the complete final directory. The cleanup path preserves the primary error and records cleanup errors.

</details>

| Situation | Required behavior |
|---|---|
| Pre-existing path | Refuse an occupied destination, including empty directories and links. Canonical path checks also refuse aliases into immutable inputs. |
| Input identity | Preserve original game and invocation bytes, digests, pair population and recorded failures. Result identities come from the inputs. |
| Handled error | Remove only the owned stage and the original claim. Preserve a result that was already published if later cleanup fails. |
| Hard stop | Verify the writer has exited, the destination is absent, the claim and stage still have their recorded ownership, and the original input bytes match. Remove only that exact stage and claim, then restart from the original inputs. Claims have no automatic expiry. |

The visibility guarantee covers cooperating writers and directory promotion on one filesystem. Power-loss durability and concurrent hostile path replacement are outside that contract.

The [publication components](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java) generate games locally, compare source and published hashes independently, inject write and rename faults, and verify hard-stop recovery for both tools. Recovery rechecks the exact claim and source hashes. The composer also checks invocation bytes and the complete pair population.

<details>
<summary><strong>Deterministic set-cover probe</strong></summary>

- Run 100, 1,000 and 5,000 unique synthetic traces after a 128-entry warm-up. Require 64/64 lesson coverage within a cap of 100 games.
- Record serialized input bytes, selected count, forward/reverse selection hashes, elapsed time and retained JavaScript heap after explicit garbage collection.
- The child declares a 128 MiB heap and a 60-second timeout. Retained heap measures live allocations after collection. Archive I/O, publication and hard-stop recovery are covered by separate components.

</details>

## Declared-workload qualification

The [versioned workload profile](../../whist-lab-app/ai-lab/tools/qualification/corpus-workload-profile.json) declares archive population, distinct seeds, seat counts, series rules, active cap and byte, heap, RSS and time budgets. The [workload components](../../atf-tests/src/test/java/atf/tests/learning/publication/CorpusPublicationComponentTest.java) build legal fixtures independently and run the production validator and curator.

1. Require one distinct semantic trace per record.
2. Traverse, validate, select, copy and publish. Interrupt and recover the same operation on the same immutable archive.
3. Reconcile inventory, source and copied digests, the heldout sentinel, the published directory and recovered selection.
4. Record the profile digest, actual bytes, initial curation time and the retry time after the owned cleanup.

The report distinguishes three measurements.

- The filesystem port observes file write, sync and promotion during the initial run. Remaining curation time includes reads, validation and selection.
- The report keeps the larger of the two per-process RSS peaks, including fixture preparation. The child heap has a separate launch budget.
- Qualification applies to the declared synthetic workload and its budgets. Provenance and playing strength have their own evidence.
