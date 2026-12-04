import assert from 'node:assert/strict';
import {test} from 'node:test';
import {verifyComponentReuseBinding} from './component-reuse-binding.mjs';
import {digest} from './source-input-identity.mjs';

const firstAttempt = 'aba827c0-6fe7-4e84-b91d-5dbe09d6c6d6';
const otherAttempt = 'bbf26db1-218b-4ce8-9189-6d3ac4bb477a';

const document = (value, ending = '\n') => ({value, sha256: digest(JSON.stringify(value) + ending)});

function fixture(id = firstAttempt) {
  const provenance = document({
    schemaVersion: 2, kind: 'live-source-components', componentReuseAttempt: id,
    sourceFingerprint: 'a'.repeat(64), releaseFingerprint: 'b'.repeat(64)
  });
  const plan = document({
    schemaVersion: 3, attempt: {id, provenanceSha256: provenance.sha256}, decisions: [
      {group: 'release-tools', decision: 'MATCH'},
      {group: 'atf-tests-provenance', decision: 'REUSE'},
      {group: 'atf-tests', decision: 'RUN'},
      {group: 'atf-validation', decision: 'INVALID'}
    ]
  });
  const run = {
    schemaVersion: 2, componentReusePlanSha256: plan.sha256, provenanceReceiptSha256: provenance.sha256,
    reusedGroups: ['release-tools', 'atf-tests-provenance']
  };
  return {plan, run, provenance};
}

test('admits exact plan bytes for the attempt and preserves legacy receipts', () => {
  const {plan, run, provenance} = fixture();
  verifyComponentReuseBinding(plan, run, provenance);

  const archived = document({schemaVersion: 2, decisions: plan.value.decisions});
  const legacyProvenance = document({schemaVersion: 2, sourceFingerprint: 'a'.repeat(64)});
  const legacyRun = {schemaVersion: 2, provenanceReceiptSha256: legacyProvenance.sha256, reusedGroups: run.reusedGroups};
  verifyComponentReuseBinding(archived, legacyRun, legacyProvenance);
  verifyComponentReuseBinding(null, legacyRun, legacyProvenance);
});

test('requires a plan when either receipt declares attempt binding', () => {
  const {run, provenance} = fixture();
  assert.throws(() => verifyComponentReuseBinding(null, run, provenance), /COMPONENT_REUSE_PLAN_REQUIRED/);
  assert.throws(() => verifyComponentReuseBinding(null, {}, provenance), /COMPONENT_REUSE_PLAN_REQUIRED/);
  assert.throws(() => verifyComponentReuseBinding(null, run, document({})), /COMPONENT_REUSE_PLAN_REQUIRED/);
});

test('refuses other attempt plans even when the source and release match', () => {
  const {run, provenance} = fixture();
  const foreign = fixture(otherAttempt);
  assert.equal(foreign.provenance.value.sourceFingerprint, provenance.value.sourceFingerprint);
  assert.equal(foreign.provenance.value.releaseFingerprint, provenance.value.releaseFingerprint);
  assert.throws(() => verifyComponentReuseBinding(foreign.plan, {
    ...run, componentReusePlanSha256: foreign.plan.sha256
  }, provenance), /COMPONENT_REUSE_ATTEMPT_BINDING/);
});

test('refuses changed plan bytes, including editorial whitespace', () => {
  const {plan, run, provenance} = fixture();
  for (const tampered of [
    document(plan.value, '\n\n'),
    document({...plan.value, decisions: plan.value.decisions.slice(1)})
  ]) {
    assert.throws(() => verifyComponentReuseBinding(tampered, run, provenance), /COMPONENT_REUSE_PLAN_CHECKSUM/);
  }
});

test('refuses version downgrade or partially present attempt identity', () => {
  const {plan, run, provenance} = fixture();
  const downgrade = document({schemaVersion: 2, decisions: plan.value.decisions});
  assert.throws(() => verifyComponentReuseBinding(downgrade, run, provenance), /COMPONENT_REUSE_PLAN_SCHEMA/);
  assert.throws(() => verifyComponentReuseBinding(plan, run, document({
    ...provenance.value, componentReuseAttempt: null
  })), /COMPONENT_REUSE_ATTEMPT_BINDING/);
  assert.throws(() => verifyComponentReuseBinding(plan, {
    ...run, provenanceReceiptSha256: 'c'.repeat(64)
  }, provenance), /COMPONENT_REUSE_ATTEMPT_BINDING/);
  assert.throws(() => verifyComponentReuseBinding(plan, {
    ...run, componentReusePlanSha256: null
  }, provenance), /COMPONENT_REUSE_PLAN_CHECKSUM/);
});

test('refuses incomplete, out-of-order or incompatible reuse populations', () => {
  const {plan, run, provenance} = fixture();
  for (const reusedGroups of [null, ['release-tools'], ['atf-tests-provenance', 'release-tools'], ['atf-tests']]) {
    assert.throws(() => verifyComponentReuseBinding(plan, {...run, reusedGroups}, provenance), /COMPONENT_REUSE_RUN_GROUPS/);
  }
  const duplicate = document({...plan.value, decisions: [...plan.value.decisions, plan.value.decisions[0]]});
  assert.throws(() => verifyComponentReuseBinding(duplicate, {
    ...run, componentReusePlanSha256: duplicate.sha256
  }, provenance), /COMPONENT_REUSE_PLAN_DECISIONS/);
});
