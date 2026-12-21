# Release recovery parity on Windows

## Overview

This evidence covers deterministic and LangGraph recovery of the prepublication Whist 0.34.0 dossier on one identified Windows host. It pairs a genuine ready dossier with a controlled blocked variant.

## Evidence

Each coordinator resumes after the sealed evaluation and runs final Java verification once. A repeated completed run preserves the admitted receipts and dispatches no stages. The receipt binds the inputs, the two verdicts, the accepted report and JUnit identities, and the observed timings.

- [Recovery parity receipt](evidence/qualification.json)
- [Recovery contract and adoption criteria](../../docs/testing/execution/ATF_QualificationExecution.md#adoption-criteria)

<a id="uninterrupted-cost"></a>

## Uninterrupted cost on Windows

One Windows host ran each sealed dossier end to end through both coordinators. Both modes executed the same three stages once and agreed on the verdict.

| Dossier | Deterministic | LangGraph | Change vs. deterministic | Within 5% |
| --- | ---: | ---: | ---: | --- |
| Ready for review | 647.7 s | 749.8 s | +15.8% | No |
| Blocked (`DIFF_SCOPE`) | 167.0 s | 405.0 s | +142.5% | No |

- The table uses monotonic elapsed time. The receipt also records input admission, each stage and the separately observed UTC sequence.
- The first run included cold filesystem access and a verifier diagnostic.
- Adoption still requires representative hosts and recovery timing.

- [Uninterrupted run receipt](evidence/uninterrupted-adoption-observation.json)
