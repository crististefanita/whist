# RAG recovery at the verification receipt

## Overview

The retained Whist 0.34.0 dossier supplies a ready case and a blocked control. Each runs on the same Windows host around publication of verification receipt 03 in its local journal.

## Evidence

- Before publication, Java verification finished and the staged receipt was synced to disk. The interrupted run left 01 and 02 intact. Resume reused both and ran verification once.
- After atomically publishing receipt 03, the interrupted run left all three accepted receipts and the same verdict bytes. Reading and completing the sealed chain dispatches zero stages.
- The ready and blocked verdicts agree with the retained deterministic comparison. The probe preserves the original Extent and JUnit identities and records input admission separately from Java verification.

- [Qualification receipt](evidence/qualification.json)
- [Execution and recovery contract](../../../docs/testing/execution/ATF_QualificationExecution.md#rag-verdict-recovery)
