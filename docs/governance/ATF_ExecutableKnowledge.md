# Distributed Executable Knowledge Architecture

## Overview

This baseline scores how people and Codex can reach the same responsible source, execute the smallest useful proof and find its retained evidence. Each axis uses an ordinal scale from 0 to 5. The maximum is 30 per assessed scope.

## Scale and evidence

| Score | Observed evidence |
| --- | --- |
| 0 | Absent in the verified scope. |
| 1 | Implicit or incomplete. |
| 2 | Documented in part. The reader still reconstructs a step manually. |
| 3 | Usable on a representative route with a bounded, observable result. |
| 4 | Repeatable on primary routes with explicit ownership and checked proof. |
| 5 | Governed end to end on the examined routes, including relevant boundary checks. |

Discovery above 3 requires a task trace showing Codex selecting the owner, composing the necessary inputs and following the proof. A query, link inventory or executable selector is evidence for a narrower capability. Scores use committed files and retained evidence for the stated scope.

## ATF repository baseline

The comparison covers 13 ATF repositories available locally. It uses the local remote-tracking main revision where available and a committed revision otherwise. The Atlas orientation and the J8 evidence directory are supporting resources outside the repository count.

| Repository | README-first | Locality | Links | Discovery | Verification | Simplicity | Total | Evidence and remaining gap |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| `ATF_AI` [`c0400957`](https://github.com/crististefanita/ATF_AI/blob/c040095772fe47b0598687ffc05ef9aa4593d5fb/atf-atlas/intake/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Atlas maps owners, evidence and intake checks. Broader task-to-proof traces would substantiate discovery across consumers. |
| `atf_CS` [`db1ff652`](https://github.com/crististefanita/atf_CS/blob/db1ff6522824c821f8fb5b5931f4ba3963585b35/docs/governance/RAG.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Native retrieval checks pin citations and keep the Shop verdict separate. The LangGraph review is still scoped to captured evidence. |
| `atf_j0` [`9da0a894`](https://github.com/crististefanita/atf_j0/blob/9da0a8940396d70f32f8c31325bda618ad674cd4/docs/execution/ATF_Workspace_Synchronization.md) | 4 | 5 | 4 | 3 | 5 | 3 | 24/30 | Owner READMEs and versioned provenance support the published libraries. Cross-repository synchronization and discovery still require explicit handling. |
| `atf_j1` [`816d18d3`](https://github.com/crististefanita/atf_j1/blob/816d18d30d35f67820ec8022676e10acd39babfd/atf-test-auto-ex/docs/execution/README.md) | 4 | 4 | 3 | 2 | 4 | 3 | 20/30 | AutoEx and Shop own separate selectors and visible evidence. Repository-wide contextual selection remains mostly a reader workflow. |
| `atf_j2` [`6d22f649`](https://github.com/crististefanita/atf_j2/blob/6d22f6496de6bce87e6788a7161cec5ddbc5e04a/atf-test-eventuate/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Eventuate, JDBC and publication have explicit owners and test routes. The retrieval pilot is bounded to captured mock evidence. |
| `atf_j3` [`94639657`](https://github.com/crististefanita/atf_j3/blob/9463965793cacf17dfa4a4e8230ae157e18dc8e2/docs/assessment/ATF_Speech_Rag_Review.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Speech review checks admitted citations and separates transcription proof from platform delivery. Cross-route selection remains bounded. |
| `atf_j4` [`1cece5a7`](https://github.com/crististefanita/whist/blob/1cece5a7d763169b8c7914b87f85eaf5c70b64cb/config/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Source owners, selectors and published dossiers bind claims to files and reports. Semantic owner routing is explicitly mapped for a limited set of mechanisms. |
| `atf_j5` [`8d6f8b0b`](https://github.com/crististefanita/rentz/blob/8d6f8b0b981747c9de4843669fc5f671b0025224/docs/rentz/verification/ATF_TestMatrix.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | The Rentz matrix separates engine, adapters and delivery. The evidence review pilot and shared browser package still have their own adoption scope. |
| `atf_j6` [`f5cace3d`](https://github.com/crististefanita/atf_j6/blob/f5cace3d9e9bb43a800d984a6e84243507a0f52d/docs/governance/README.md) | 3 | 3 | 3 | 2 | 4 | 3 | 18/30 | Hold’em has factual documentation checks and an APK receipt. Choosing proofs across engine, browser and publication is largely manual. |
| `atf_j7` [`b7e02dc7`](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md) | 4 | 4 | 4 | 3 | 5 | 4 | 24/30 | Chess binds producer ownership to exact selectors and proof boundaries. The test matrix and owner navigation provide a strong route for contextual discovery. |
| `atf_j8` [`7d3fe0e4`](https://github.com/crististefanita/atf_j8/blob/7d3fe0e48dc7bea963bac087e7770e029afc1671/docs/RAG.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Cited retrieval and native evidence review are explicit. The captured-evidence path keeps its own scope, and task-level adoption needs more traces. |
| `atf_py` `513e471d` | 4 | 3 | 4 | 3 | 4 | 4 | 22/30 | Python keeps a small pytest route and Git citations with a replay proof. More owner-local entry points would reduce reliance on central guides. `docs/RAG.md` |
| `atf_ts` [`bb3bd9f4`](https://github.com/crististefanita/atf_ts/blob/bb3bd9f448715709a07a158d51bdbc28205634dc/atf-rag/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | TypeScript workspaces keep retrieval, native hooks and Java reporting boundaries visible. The LangGraph replay covers a bounded evidence workflow. |

## Whist responsibility baseline

Four Maven owners, nine Gradle owners and one launcher owner are scored separately. The six imported libraries are assessed at their integration boundary in Whist. The iOS host and bridge are deferred.

| Owner | README-first | Locality | Links | Discovery | Verification | Simplicity | Total | Evidence and remaining gap |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| [atf-validation](../../atf-validation/README.md) | 4 | 5 | 4 | 3 | 4 | 4 | 24/30 | JSON clauses lead to exact cases. AI grounding and comparison still need equally direct entries. |
| [atf-test-android](../../atf-test-android/README.md) | 4 | 4 | 4 | 3 | 5 | 3 | 23/30 | Admission, cleanup and evidence handoff cross the native module and the root scripts. |
| [release-tools](../../release-tools/README.md) | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 | Several launcher generations and dossiers make the recovery entry depend on the exact delivery stage. |
| [atf-tests](../../atf-tests/README.md) | 4 | 3 | 4 | 3 | 4 | 3 | 21/30 | Collections are explicit. The first entry routes reporting more directly than some other audit roles. |
| [scripts](../../scripts/README.md) | 4 | 3 | 4 | 3 | 4 | 3 | 21/30 | Launchers declare their scope. Several recovery and evidence contracts still need assembly from separate guides. |
| [app](../../whist-lab-app/app/src/main/java/ro/whistlab/app/README.md) | 4 | 4 | 4 | 3 | 5 | 3 | 23/30 | The app owns native orchestration. Widget evidence still depends on the admitted signed artifact and the relevant native flow. |
| [game-core](../../whist-lab-app/game-core/README.md) | 4 | 5 | 4 | 3 | 5 | 4 | 25/30 | Rules and legal moves can be verified in focused suites. Rule-specific routes can bring the retained examples closer to their owner. |
| [whist-presentation](../../whist-lab-app/whist-presentation/README.md) | 3 | 4 | 3 | 2 | 3 | 4 | 19/30 | The nearest executable checks are downstream. Its README needs direct routes per projection to the observing suites. |
| [card-table-core](../../whist-lab-app/card-table-core/README.md) | 4 | 5 | 4 | 3 | 4 | 4 | 24/30 | Shared presentation lives with its owner. The route from each reusable contract to its consumer evidence is incomplete. |
| [card-table-android](../../whist-lab-app/atf-card-table-ui/README.md) | 3 | 4 | 4 | 3 | 4 | 4 | 22/30 | The baseline README mixed the Gradle name with the source directory. The owner commands were corrected in this delivery. |
| [card-table-web](../../atf-ui-browser/README.md) | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 | Build, widget and Pages proofs have separate scopes. Choosing between the local driver and published bundle still needs scope context. |
| [card-table-names](../../whist-lab-app/card-table-names/README.md) | 4 | 5 | 3 | 3 | 4 | 5 | 24/30 | A compact owner defines name rules. Its observing cases belong to downstream consumers. |
| [ai-lab](../../whist-lab-app/ai-lab/README.md) | 4 | 4 | 4 | 3 | 4 | 3 | 22/30 | Runs have explicit development and reserved scopes. Independent qualification needs admitted registry custody. |
| [test-audit](../../whist-lab-app/test-audit/README.md) | 4 | 4 | 3 | 2 | 4 | 4 | 21/30 | The audits are executable. A task starting at a changed contract needs a closer route to the exact audit selection. |

| Adopted integration | README-first | Locality | Links | Discovery | Verification | Simplicity | Total |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [atf-core](../../lib/README.Core.md) `1.0.0-c6` | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-reporting](../../lib/README.Reporting.md) `1.0.0-j35` | 4 | 4 | 5 | 3 | 5 | 3 | 24/30 |
| [atf-console](../../lib/README.Console.md) `1.0.0-c3` | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-mock](../../lib/README.Mock.md) `1.0.0-m3` | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-test-kit](../../lib/README.TestKit.md) `1.0.0-k6` | 4 | 4 | 4 | 3 | 4 | 4 | 23/30 |
| [atf-governance-kit](../../lib/README.Governance.md) `1.0.0-g20` | 4 | 4 | 5 | 3 | 5 | 4 | 25/30 |

## Chess calibration and parallel improvements

On Windows, the ownership spot check passed 52 cases and found one stale reader fixture. The conservative selector used all seven groups for the reader without a seal. A second control with a sealed reader selected the three expected groups. The fixture alignment remains open.

Chess makes the path from the source owner to the exact selector visible in one matrix. The prerequisites and retained report scope are part of the same route. [Chess executable test matrix](https://github.com/crististefanita/chess/blob/b7e02dc7a32403ca54ce3980194127d761de176c/atf-tests/test-matrix.md)

- Extend the existing test-layer and capability checks to runnable commands in the owner READMEs. The Whist testing guide already routes owners to the right layer. [Whist testing guide](../testing/ATF_TestingGuide.md)
- Capture real task traces in parallel across a product owner and a retrieval owner. Compare the selected inputs and proof with the declared scope before extending any orchestrator. [Whist execution and recovery](../testing/execution/ATF_QualificationExecution.md)
- This delivery corrected the stale module name in the Android owner READMEs. The documented Gradle project is `:card-table-android` and the source directory is `atf-card-table-ui`. Offline Gradle discovery listed all three documented tasks under `:card-table-android`. [Android owner](../../whist-lab-app/atf-card-table-ui/README.md)
