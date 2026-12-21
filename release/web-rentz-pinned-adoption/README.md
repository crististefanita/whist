# Rentz Web qualification of the pinned 0.6 package

## Overview

The normal Rentz component launcher ran from commit `8d6f8b0b981747c9de4843669fc5f671b0025224` using the runtime and test JARs already pinned at version 0.6. Gradle generated the achievement catalog from the checked-out Rentz rules.

## Evidence

| Check | Observed result |
| --- | --- |
| Artifact identity | The two JARs and their checksums matched the pinned manifest and the Rentz checkout. The verifier rejected a different source commit. |
| Shared viewport | The exported test JAR supplied the contract. Its 51 cases passed against the pinned runtime. |
| Rentz adapter | The normal launcher passed 10,187 checks covering native score and history projection, legal actions, turn order and checkpoint restoration. |

- The archive reconciles 102 of 103 manifest inputs. Two Web resources match the Git text after line-ending normalization.
- The Android source JAR from the same producer contains the exact `HistoryContent.java` bytes. The raw `Start-CardTableBrowser.ps1` input still needs provenance evidence.

- [Qualification receipt](evidence/qualification.json)
- [Web adapter library](../../atf-ui-browser/README.md#adapter-library)
