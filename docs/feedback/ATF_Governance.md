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
- Use the qualified interruption matrix to reproduce the delivery recovery checks. [Execution flows](../testing/execution/ATF_QualificationExecution.md#orchestration-and-the-langgraph-adoption-gate)

| To close | Acceptance evidence |
| --- | --- |
| Coverage | Repeat separate-process delivery recovery with matched ready and blocked dossiers on other representative hosts. |
| Identity and parity | Corroborate original report and JUnit identities, verdict agreement, and zero repeated dispatches of accepted stages or duplicate side effects on the remaining matrix. |
| Performance | Reduce the observed variation in input binding and common evaluation, then repeat both orders on representative hosts. Keep the source manifest, file validation and independent inventory timings with each pair. The [adoption thresholds](../testing/execution/ATF_QualificationExecution.md#adoption-criteria) apply to uninterrupted overhead and median recovery time. [Repeated source evaluation on BLOCKED](../../release/whist-release-recovery/README.md#blocked-repeated-source-evaluation) |
