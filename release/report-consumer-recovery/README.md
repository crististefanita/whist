# Report consumer recovery evidence

## Overview

This dossier records verified report publication after a failed consumer process on a selected input above the declared comparison envelope.

## Consumer recovery

The selected RPT-03 fixture contains 3,072 comparisons, above the declared comparison limit of 2,048. The pinned Extent renderer exhausted the 128 MiB heap of the isolated JVM during `RENDER_AND_FINALIZE`. The canonical HTML and the original Surefire JUnit XML kept their exact bytes.

A fresh JVM with a 384 MiB heap used the same captured journal, verified all comparisons, full bodies and the original inline PNG, and promoted the complete HTML. The receipt identifies both processes, the original intentional test failure and the final report by SHA-256.

- [Consumer recovery receipt](evidence/consumer-recovery.json)
