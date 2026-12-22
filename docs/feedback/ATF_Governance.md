# Governance feedback

## Overview

Track the remaining distribution and orchestration acceptance. See the [governance guides](../governance/README.md) for the adopted controls.

## Download via browser

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Authenticated browser verification depends on an operator and a working GitHub session. | After publication, verify the version URL, received file and SHA-256, then open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. |

[Distribution checks](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) · [Anonymous access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) · [Active release dossier](../../artifacts/README.md)

## Native acceptance of distribution

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Native transfer evidence includes sources in Extent, but launching it still requires an operator-managed temporary operation. | Version a native adapter that reads candidate identity, owns its Android permissions and separates access from transfer. Inject 404, truncation, wrong hash or CRC, absent or mismatched certificates and timeouts. Keep original comparisons, causes and durations, omit signed redirects, and remove only owned resources. Qualify one native transfer for delivery. |

[Android transfer evidence](../platform/ATF_AndroidDelivery.md#separating-access-from-android-transfer)

## LangGraph shadow pilot

- **RAG-21 · P2 · 84/100.** Qualify the remaining recovery boundaries and keep the verification contract executable.
- [Execution and recovery contract](../testing/execution/ATF_QualificationExecution.md#orchestration-and-the-langgraph-adoption-gate)

| To close | Acceptance evidence |
| --- | --- |
| Coverage | Exercise the remaining supported interruption points with the same sealed READY and BLOCKED dossiers. [Recovery evidence](../../release/whist-release-recovery/README.md) |
| Identity and parity | Corroborate original report and JUnit identities, verdict agreement, and zero repeated dispatches of accepted stages or duplicate side effects on the remaining matrix. |
| Final verification | Admit the exact plan and candidate bound to valid READY and BLOCKED verdicts. Refuse altered evidence before emitting a successful verification receipt. [Final Java gate](../../release/whist-release-recovery/README.md#final-java-verification) |

Prior timing studies remain available for diagnosing regressions. [Historical timing evidence](../../release/whist-release-recovery/README.md#uninterrupted-cost)
