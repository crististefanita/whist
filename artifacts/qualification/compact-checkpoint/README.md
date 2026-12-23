# Checkpoint evidence in a detached compact report

## Overview

The probe builds an Extent report with two original Android checkpoint captures and synthetic comparison bodies. It measures internal references for repeated bodies in a detached HTML file.

## Evidence

Chromium opened each capture from its associated checkpoint and verified both PNGs, nine complete body values and both comparison verdicts. The detached HTML saved 19,853 bytes and the baseline fixture was restored byte for byte. The production path has its own qualification. [GameReportSession export](../component-compact-report/README.md)

- [Qualification receipt](evidence/qualification.json)
- [Report handoff contract](../../../docs/testing/reporting/ATF_Handoff.md)
