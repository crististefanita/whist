# Compact Extent companion for component reports

## Overview

Component publishers that use `GameReportSession` with Extent can opt in to an offline companion with `-Datf.game.report.presentation=compact`. It lives at `compact/<canonical SHA-256>/<report filename>` next to the canonical HTML.

## Evidence

- The production export reduced the fixture by 20,928 bytes. It shared 2 byte-identical bodies across 8 owner references and kept the nearly identical body separate.
- Offline Chromium opened both original checkpoint PNGs and verified every complete observation body, both comparison verdicts and their owners. Reconstruction recovered the canonical HTML byte for byte.
- Maven passed 16 publication contract tests in each presentation mode. The receipt records the refusal controls and reuse of the same output directory.

- [Qualification receipt](evidence/qualification.json)
- [Report handoff contract](../../../docs/testing/reporting/ATF_Handoff.md)
