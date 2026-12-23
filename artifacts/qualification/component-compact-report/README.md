# Compact Extent companion for component reports

## Overview

Component publishers that use `GameReportSession` with Extent can opt in to an offline companion with `-Datf.game.report.presentation=compact`. It lives at `compact/<canonical SHA-256>/<report filename>` next to the canonical HTML.

## Evidence

- The production export reduced the fixture by 20,928 bytes. It shared 2 byte-identical bodies across 8 owner references and kept the nearly identical body separate.
- Offline Chromium opened both original checkpoint PNGs and verified every complete observation body, both comparison verdicts and their owners. Reconstruction recovered the canonical HTML byte for byte.
- Maven passed 16 publication contract tests in each presentation mode. The receipt records the refusal controls and reuse of the same output directory.

- [Qualification receipt](evidence/qualification.json)
- [Report handoff contract](../../../docs/testing/reporting/ATF_Handoff.md)

## Compact RAG handoff

The retained Whist 0.34.0 candidate reconstructed 40 HTML reports. The package stored 12,486 unique Extent text bodies for 20,962 references and saved 25,085,748 bytes across the complete dossier.

The RAG launcher admitted 221 restored files through its Java evidence gate against the original manifest. The instance preserves the original execution evidence and its owner.

[Compact handoff receipt](evidence/rag-handoff.json) · [RAG launcher contract](../../../release-tools/scripts/README.md#compact-candidate-handoff)

## Compact RAG publication

| Retained sample | Files in offline audit | Invocations restored byte for byte | Checkout savings for report projection |
|---|---:|---:|---:|
| 0.34.0 | 221 | 1,239 | 25,067,979 B |
| 0.33.8 | 167 | 1,235 | 25,109,313 B |

- RAG's Java evidence gate admitted all 221 restored files for 0.34.0 against the original manifest. The offline Git audit reproduced the canonical AutoGame report.
- The separate invocation projection would reduce both archive pairs by 55,985,795 B. The trial retained the original SHA-256 of every member.
- The combined 0.34.0 trial verified 1,410 files offline, retained the same AutoGame report, and used 52,845,859 fewer bytes.
- Projecting the retained reports added 84,770,371 B of Git objects in the isolated trial. The published historical dossiers therefore stay in their original representation.

[Publication qualification receipt](evidence/published-rag.json) · [Storage and audit contract](../../../docs/platform/ATF_ReleaseRetention.md#compact-published-evidence)
