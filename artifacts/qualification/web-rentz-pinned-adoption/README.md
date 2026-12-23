# Rentz Web qualification of the pinned 0.6 package

## Overview

The normal Rentz component launcher ran from commit `8d6f8b0b981747c9de4843669fc5f671b0025224` using the runtime and test JARs already pinned at version 0.6. Gradle generated the achievement catalog from the checked-out Rentz rules.

## Evidence

| Check | Observed result |
| --- | --- |
| Artifact identity | The two JARs and their checksums matched the pinned manifest and the Rentz checkout. The verifier rejected a different source commit. |
| Shared viewport | The exported test JAR supplied the contract. Its 51 cases passed against the pinned runtime. |
| Rentz adapter | The normal launcher passed 10,187 checks covering native score and history projection, legal actions, turn order and checkpoint restoration. |

- The adoption audit reconciled 102 of the 103 manifest inputs. Two Web resources match the Git text after line-ending normalization.
- The Android source JAR from the same producer contains the exact `HistoryContent.java` bytes.
- The physical `Start-CardTableBrowser.ps1` recovered from the live Whist checkout has the SHA-256 recorded in the manifest. It has 44 CRLF and 35 LF line endings. The producer Git blob has 79 LF endings and the same text after normalization. The source inventory is now reconciled at 103 of 103 inputs.

- [Qualification receipt at adoption](evidence/qualification.json)
- [Launcher provenance receipt](evidence/launcher-provenance.json)
- [Web adapter library](../../../atf-ui-browser/README.md#adapter-library)
