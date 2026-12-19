# Governance feedback

## Overview

Track the remaining distribution and orchestration acceptance. See the [governance guides](../governance/README.md) for the adopted controls.

## Download via browser

[Distribution contract](../platform/ATF_AndroidDelivery.md#automatic-distribution-checks) distinguishes API checks, completed browser downloads and anonymous access. Record browser verification and the received file's hash in the [active release dossier](../../artifacts/README.md).

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Authenticated browser verification depends on an operator and a working GitHub session. | After publication, verify the version URL, received file and SHA-256, then open the audit at the commit linked in the release notes. Record anonymous responses and local browser restrictions separately. |

Android Download Manager transfer and certificate checks belong to the tested release dossier. [Android transfer contract](../platform/ATF_AndroidDelivery.md#separating-access-from-android-transfer) defines the required data; [anonymous public access](../platform/ATF_AndroidDelivery.md#anonymous-access-and-public-route) has a separate closure criterion.

## Native acceptance of distribution

| Priority | Bounded gap | Closure criterion |
|---|---|---|
| P2 | Native transfer evidence includes sources in Extent, but launching it still requires an operator-managed temporary operation. | Version a native adapter that reads candidate identity, owns its Android permissions and separates access from transfer. Inject 404, truncation, wrong hash or CRC, absent or mismatched certificates and timeouts. Keep original comparisons, causes and durations, omit signed redirects, and remove only owned resources. One native transfer qualifies delivery; do not repeat it for every UI resolution. |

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
