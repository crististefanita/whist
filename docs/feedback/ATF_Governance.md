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

- **RAG-21 · P2 · 84/100.** Qualify interruption boundaries and production adoption thresholds on representative hosts.
- In 0.34.0, replay after evidence admission and verdict evaluation returned the original receipts with zero stage dispatches. [Replay receipt](../../artifacts/0.34.0/reports/diagnostics/rag/pause-replay.json)
- Apply the acceptance matrix to the remaining delivery stages. [Execution flows](../testing/execution/ATF_QualificationExecution.md#orchestration-and-the-langgraph-adoption-gate)

| To close | Acceptance evidence |
| --- | --- |
| Coverage | Pair deterministic and graph runs on representative hosts and interruption points, with the same evidence for ready and blocked dossiers. |
| Identity and parity | On representative hosts, corroborate the original report and JUnit identities, verdict agreement and zero repeated side effects. |
| Stage receipts | A repeated sealed pause must return the same receipts and dispatch zero stages. Comparison on representative hosts remains open. |
| Performance | Measure input admission and stage execution separately on representative hosts. Meet the [adoption thresholds](../testing/execution/ATF_QualificationExecution.md#adoption-criteria). |
