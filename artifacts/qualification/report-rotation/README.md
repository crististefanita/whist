# Report rotation timing evidence

## Overview

This rehearsal measures repository catalog validation and report handoff during the rotation from Whist 0.33.8 to 0.34.0. It uses the actual published catalog versions and retained release evidence.

## Evidence

The repository catalog check took 48 ms before rotation and 44 ms on the current catalog. Export and import of the selected Android report took 1,280 ms and 1,255 ms. These are single observations on one Windows host.

Java verified 208 files in each dossier. The report HTML and JUnit XML kept their original hashes. The receipt identifies the inputs, timings and output hashes.

- [Rotation timing receipt](evidence/qualification.json)
- [Release evidence contract](../../../docs/testing/execution/ATF_ReleaseEvidence.md)
