# RAG-21 APK upload recovery after a lost response

## Overview

The publication logic from both Whist editions ran against a persistent simulated transport on Windows. The ready and blocked dossiers came from the original sealed 0.34.0 evidence.

## Evidence

| Check | Observed result |
| --- | --- |
| Blocked | Qualification refused the dossier before any transport request or delivery effect. |
| Interrupted Ready | The transport accepted the APK and then dropped the response, before the checksum sidecar or promotion. |
| Restart | A new Node process reused the accepted APK identity, sent its checksum sidecar once and completed the simulated draft promotion. There were zero duplicate effects. |
| Original evidence | The 208 original proof files kept the same checksums before and after the probe in each edition. |

- [Qualification receipt](evidence/qualification.json)
- [Qualification and recovery](../../../docs/testing/execution/ATF_QualificationExecution.md)
