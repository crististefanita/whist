const sha256 = /^[a-f0-9]{64}$/;
const attemptId = /^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;
const groupName = /^[a-z0-9][a-z0-9-]{0,79}$/;
const reusableDecisions = new Set(['MATCH', 'REUSE']);
const planDecisions = new Set([...reusableDecisions, 'RUN', 'INVALID']);

export function verifyComponentReuseBinding(plan, run, provenance) {
  const planValue = plan?.value;
  const attempt = planValue?.attempt;
  const expectedId = provenance?.value?.componentReuseAttempt;
  const expectedPlanHash = run?.componentReusePlanSha256;
  const usesAttemptBinding = planValue?.schemaVersion === 3 || attempt !== undefined
    || expectedId !== undefined || expectedPlanHash !== undefined;
  if (!usesAttemptBinding) {
    if (plan && planValue?.schemaVersion !== 2) throw Error('COMPONENT_REUSE_PLAN_SCHEMA');
    return;
  }
  if (!plan) throw Error('COMPONENT_REUSE_PLAN_REQUIRED');
  if (planValue?.schemaVersion !== 3) throw Error('COMPONENT_REUSE_PLAN_SCHEMA');
  if (typeof expectedId !== 'string' || !attemptId.test(expectedId) || attempt?.id !== expectedId
      || typeof provenance.sha256 !== 'string' || !sha256.test(provenance.sha256)
      || attempt.provenanceSha256 !== provenance.sha256 || run?.provenanceReceiptSha256 !== provenance.sha256) {
    throw Error('COMPONENT_REUSE_ATTEMPT_BINDING');
  }
  if (typeof expectedPlanHash !== 'string' || !sha256.test(expectedPlanHash) || expectedPlanHash !== plan.sha256) {
    throw Error('COMPONENT_REUSE_PLAN_CHECKSUM');
  }
  const decisions = planValue.decisions;
  if (!Array.isArray(decisions) || !decisions.length
      || decisions.some(row => typeof row?.group !== 'string' || !groupName.test(row.group) || !planDecisions.has(row.decision))
      || new Set(decisions.map(row => row.group)).size !== decisions.length) throw Error('COMPONENT_REUSE_PLAN_DECISIONS');

  const reused = decisions.filter(row => reusableDecisions.has(row.decision)).map(row => row.group);
  if (!Array.isArray(run.reusedGroups) || run.reusedGroups.length !== reused.length
      || reused.some((group, index) => run.reusedGroups[index] !== group)) throw Error('COMPONENT_REUSE_RUN_GROUPS');
}
