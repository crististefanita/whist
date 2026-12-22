import assert from 'node:assert/strict';
import { spawnSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { copyFile, mkdir, mkdtemp, readdir, readFile, rm, writeFile } from 'node:fs/promises';
import { dirname, join } from 'node:path';
import { tmpdir } from 'node:os';
import { fileURLToPath } from 'node:url';
import { test } from 'node:test';
import { admitEvidence, compareRecordedReuse, planRoutes } from './shadow.mjs';
import { executeReleaseFlow, shouldPrefetchResumeGraph } from './release-recovery.mjs';
import { releaseRecoveryInputs } from './release-recovery-inputs.mjs';

test('release identity binds the manifest and enclosed plan to the same candidate inventory', async t => {
  const fixture = await mkdtemp(join(tmpdir(), 'whist-release-inputs-'));
  t.after(() => rm(fixture, { recursive: true, force: true }));
  const root = join(fixture, 'run');
  const project = join(fixture, 'project');
  const candidate = join(fixture, 'candidate');
  const source = join(fixture, 'source');
  const pilot = join(project, 'release-tools/src/test/resources/langgraph-shadow');
  const launcher = join(project, 'release-tools/scripts/Invoke-ReleaseRag.ps1');
  for (const dir of [root, pilot, dirname(launcher), join(candidate, 'reports'), source]) {
    await mkdir(dir, { recursive: true });
  }
  for (const name of ['release-recovery.mjs', 'release-recovery-inputs.mjs', 'release-recovery-supervision.mjs',
    'release-recovery-supervisor.ps1', 'release-recovery-job.cs', 'checkpoint.mjs', 'package-lock.json']) {
    await copyFile(fileURLToPath(new URL(name, import.meta.url)), join(pilot, name));
  }
  await writeFile(launcher, 'controlled launcher');
  const git = (...args) => {
    const result = spawnSync('git', args, { cwd: project, encoding: 'utf8' });
    assert.equal(result.status, 0, result.stderr);
  };
  git('init', '-q');
  git('remote', 'add', 'origin', 'https://example.invalid/prepared-editions');
  git('add', '--all');
  git('-c', 'user.name=Fixture', '-c', 'user.email=fixture@example.invalid', '-c', 'commit.gpgsign=false',
    'commit', '-qm', 'Controlled release inputs');
  const manifest = join(candidate, 'release-validation.json');
  const plan = join(candidate, 'reports/qualification-plan.json');
  const external = join(fixture, 'external-plan.json');
  await writeFile(manifest, '{"release":"controlled"}');
  await writeFile(plan, '{"plan":"inside"}');
  await writeFile(external, '{"plan":"outside"}');
  await writeFile(join(source, 'fixture.txt'), 'controlled source');
  const largeBytes = Buffer.alloc(512 * 1024 + 17, 0x31);
  largeBytes.fill(0x5b, 256 * 1024);
  largeBytes[largeBytes.length - 1] = 0xfe;
  const candidateBinary = join(candidate, 'reports', 'large.bin');
  const sourceBinary = join(source, 'large.bin');
  await writeFile(candidateBinary, largeBytes);
  await writeFile(sourceBinary, largeBytes);
  await writeFile(join(source, 'zero-bytes.txt'), '');
  await mkdir(join(source, 'nested', 'left'), { recursive: true });
  await mkdir(join(source, 'nested', 'right'), { recursive: true });
  await writeFile(join(source, 'nested', 'right', 'second.txt'), 'second nested input');
  await writeFile(join(source, 'nested', 'left', 'first.txt'), 'first nested input');
  const sha256 = value => createHash('sha256').update(value).digest('hex');
  const binding = async file => (await releaseRecoveryInputs({ root, project, candidate, source, plan: file })).binding;
  const manifestSha256 = sha256(await readFile(manifest));
  const planSha256 = sha256(await readFile(plan));
  const first = await binding(plan);
  assert.equal(first.manifestSha256, manifestSha256);
  assert.equal(first.planSha256, planSha256);
  assert.equal(first.projectOriginSha256, sha256('https://example.invalid/prepared-editions'));
  assert.equal(first.candidateSha256, sha256(JSON.stringify([
    ['release-validation.json', manifestSha256],
    ['reports/large.bin', sha256(largeBytes)],
    ['reports/qualification-plan.json', planSha256]
  ])));
  assert.equal(first.sourceSha256, sha256(JSON.stringify([
    ['fixture.txt', sha256('controlled source')],
    ['large.bin', sha256(largeBytes)],
    ['nested/left/first.txt', sha256('first nested input')],
    ['nested/right/second.txt', sha256('second nested input')],
    ['zero-bytes.txt', sha256('')]
  ])));
  const outside = await binding(external);
  assert.equal(outside.candidateSha256, first.candidateSha256);
  assert.equal(outside.planSha256, sha256(await readFile(external)));
  const denied = join(source, 'nested', 'right', 'private.keystore');
  await writeFile(denied, 'synthetic input for the private-path guard');
  await assert.rejects(binding(plan), /RELEASE_RECOVERY_INPUT_NOT_A_PUBLIC_SNAPSHOT/);
  await rm(denied);
  const flow = { root, binding: first, deterministic: true, stopAfter: 'admit-evidence', execute: async () => ({ exitCode: 0 }) };
  await executeReleaseFlow(flow);
  const changedBytes = Buffer.from(largeBytes);
  changedBytes[changedBytes.length - 1] ^= 1;
  await writeFile(sourceBinary, changedBytes);
  const sourceChanged = await binding(plan);
  assert.notEqual(sourceChanged.sourceSha256, first.sourceSha256);
  assert.equal(sourceChanged.candidateSha256, first.candidateSha256);
  await assert.rejects(executeReleaseFlow({ ...flow, resume: true, binding: sourceChanged, stopAfter: undefined,
    execute: async () => assert.fail('Changed source bytes must not dispatch any stage') }), /belongs to different inputs/);
  await writeFile(sourceBinary, largeBytes);
  await writeFile(candidateBinary, changedBytes);
  const payloadChanged = await binding(plan);
  assert.notEqual(payloadChanged.candidateSha256, first.candidateSha256);
  assert.equal(payloadChanged.sourceSha256, first.sourceSha256);
  await assert.rejects(executeReleaseFlow({ ...flow, resume: true, binding: payloadChanged, stopAfter: undefined,
    execute: async () => assert.fail('Changed payload bytes must not dispatch any stage') }), /belongs to different inputs/);
  await writeFile(candidateBinary, largeBytes);
  git('remote', 'set-url', 'origin', 'https://example.invalid/published-editions');
  const rerouted = await binding(plan);
  assert.equal(rerouted.projectCommit, first.projectCommit);
  assert.equal(rerouted.projectRefs, first.projectRefs);
  assert.notEqual(rerouted.projectOriginSha256, first.projectOriginSha256);
  await assert.rejects(executeReleaseFlow({ ...flow, resume: true, binding: rerouted, stopAfter: undefined,
    execute: async () => assert.fail('A changed origin must not dispatch any stage') }), /belongs to different inputs/);
  git('remote', 'set-url', 'origin', 'https://example.invalid/prepared-editions');
  assert.deepEqual(await binding(plan), first);
  await writeFile(plan, '{"plan":"changed"}');
  const changed = await binding(plan);
  assert.notEqual(changed.candidateSha256, first.candidateSha256);
  assert.notEqual(changed.planSha256, first.planSha256);
  await rm(manifest);
  const options = { root, project, candidate, source, plan };
  let pilotVerifications = 0;
  await assert.rejects(releaseRecoveryInputs(options, () => { pilotVerifications++; }),
    /RELEASE_RECOVERY_INVENTORY_MEMBER/);
  assert.equal(pilotVerifications, 1, 'The pilot may initialize while the external inventory is checked');
  await writeFile(join(pilot, 'checkpoint.mjs'), 'changed pilot');
  git('add', '--all');
  git('-c', 'user.name=Fixture', '-c', 'user.email=fixture@example.invalid', '-c', 'commit.gpgsign=false',
    'commit', '-qm', 'Foreign release pilot');
  await assert.rejects(releaseRecoveryInputs(options, () => assert.fail('A foreign pilot must not start loading')),
    /RELEASE_RECOVERY_PILOT_DIFFERS/);
});

test('only an intact pending resume with the same pilot can prefetch the graph', async t => {
  const root = await mkdtemp(join(tmpdir(), 'whist-resume-prefetch-'));
  t.after(() => rm(root, { recursive: true, force: true }));
  const pilot = { projectCommit: 'same checkout', pilot: ['verified bytes'] };
  const calls = [];
  const receipt = { verdict: 'BLOCKED', exitCode: 2, verdictSha256: 'a'.repeat(64) };
  const options = { root, binding: { ...pilot, sourceSha256: 'pinned source' },
    execute: async stage => {
      calls.push(stage);
      return stage === 'admit-evidence' ? { exitCode: 0 } : receipt;
    },
    graphRunner: async ({ pending, dispatch }) => {
      for (const stage of pending) await dispatch(stage);
    }
  };
  await executeReleaseFlow({ ...options, stopAfter: 'evaluate' });
  assert.equal(await shouldPrefetchResumeGraph({ root }, pilot), true);
  assert.equal(await shouldPrefetchResumeGraph({ root, stopAfter: 'evaluate' }, pilot), false);
  assert.equal(await shouldPrefetchResumeGraph({ root, publishCompletion: true }, pilot), false);
  assert.equal(await shouldPrefetchResumeGraph({ root }, { ...pilot, pilot: ['changed bytes'] }), false);

  const first = join(root, '01-admit-evidence.json');
  const accepted = await readFile(first);
  await writeFile(first, '{}');
  await assert.rejects(shouldPrefetchResumeGraph({ root }, pilot), /Invalid shadow checkpoint/);
  await rm(first);
  await assert.rejects(shouldPrefetchResumeGraph({ root }, pilot), /RELEASE_RECOVERY_RECEIPT_GAP/);
  await writeFile(first, accepted);

  await assert.rejects(executeReleaseFlow({ ...options, resume: true, verifyReceipt: async () => {
    throw new Error('Rejected external stage evidence');
  } }), /Rejected external stage evidence/);
  assert.deepEqual(calls, ['admit-evidence', 'evaluate']);

  await executeReleaseFlow({ ...options, resume: true });
  assert.equal(await shouldPrefetchResumeGraph({ root }, pilot), false);
  assert.deepEqual((await executeReleaseFlow({ ...options, resume: true })).executed, []);
  assert.deepEqual(calls, ['admit-evidence', 'evaluate', 'verify-verdict']);
});

for (const [verdict, exitCode] of [['READY_FOR_HUMAN_REVIEW', 0], ['BLOCKED', 2]]) {
  test(`coordinator parity preserves the ${verdict} receipt through both boundaries`, async t => {
    const roots = await Promise.all(['langgraph', 'deterministic'].map(mode => mkdtemp(join(tmpdir(), `whist-${mode}-`))));
    t.after(() => Promise.all(roots.map(root => rm(root, { recursive: true, force: true }))));
    const stages = ['admit-evidence', 'evaluate', 'verify-verdict'];
    const verdictReceipt = { verdict, exitCode, verdictSha256: 'a'.repeat(64) };
    for (const [index, root] of roots.entries()) {
      const commands = [];
      const verified = [];
      const options = { root, binding: { evidence: 'same controlled input' }, deterministic: index === 1,
        verifyReceipt: async stage => { verified.push(stage); },
        execute: async stage => {
          commands.push(stage);
          return stage === stages[0] ? { exitCode: 0 } : verdictReceipt;
        } };
      const first = await executeReleaseFlow({ ...options, stopAfter: stages[0] });
      assert.deepEqual(verified.splice(0), stages.slice(0, 1));
      await assert.rejects(executeReleaseFlow({ ...options, deterministic: !options.deterministic, resume: true }),
        /belongs to different inputs/);
      assert.deepEqual(commands, stages.slice(0, 1));
      const firstReplay = await executeReleaseFlow({ ...options, resume: true, stopAfter: stages[0] });
      assert.equal(firstReplay.status, 'PAUSED');
      assert.deepEqual(firstReplay.reused, [stages[0]]);
      assert.deepEqual(firstReplay.executed, []);
      assert.deepEqual(firstReplay.receipts, first.receipts);
      assert.deepEqual(verified.splice(0), [stages[0]]);
      const second = await executeReleaseFlow({ ...options, resume: true, stopAfter: stages[1] });
      assert.deepEqual(verified.splice(0), stages.slice(0, 2));
      assert.equal(first.receipts[0].sha256, second.receipts[0].sha256);
      assert.deepEqual(second.executed, stages.slice(1, 2));
      const secondReplay = await executeReleaseFlow({ ...options, resume: true, stopAfter: stages[1] });
      assert.equal(secondReplay.status, 'PAUSED');
      assert.equal(secondReplay.verdict, verdict);
      assert.deepEqual(secondReplay.executed, []);
      assert.deepEqual(secondReplay.receipts, second.receipts);
      assert.deepEqual(verified.splice(0), stages.slice(0, 2));
      await assert.rejects(executeReleaseFlow({ ...options, resume: true, stopAfter: stages[0] }),
        /RELEASE_RECOVERY_STOP_ALREADY_ACCEPTED/);
      assert.deepEqual(verified.splice(0), []);
      const third = await executeReleaseFlow({ ...options, resume: true });
      assert.deepEqual(verified.splice(0), stages);
      assert.deepEqual(third.executed, stages.slice(2));
      assert.equal(third.receipts[1].sha256, second.receipts[1].sha256);
      const replay = await executeReleaseFlow({ ...options, resume: true, publishCompletion: true });
      assert.deepEqual(verified.splice(0), stages);
      assert.equal(replay.verdict, verdict);
      assert.deepEqual(replay.receipts, third.receipts);
      assert.deepEqual(replay.reused, stages);
      assert.deepEqual(replay.executed, []);
      const completion = join(root, 'completed-replay.json');
      const original = await readFile(completion);
      assert.deepEqual(await executeReleaseFlow({ ...options, resume: true, publishCompletion: true }), replay);
      assert.deepEqual(await readFile(completion), original);
      const envelope = JSON.parse(original);
      const payload = JSON.parse(envelope.payload);
      payload.tuple.executed = ['evaluate'];
      envelope.payload = JSON.stringify(payload);
      envelope.payloadSha256 = createHash('sha256').update(envelope.payload).digest('hex');
      await writeFile(completion, JSON.stringify(envelope));
      await assert.rejects(executeReleaseFlow({ ...options, resume: true, publishCompletion: true }),
        /RELEASE_RECOVERY_COMPLETION_DIFFERS/);
      await writeFile(completion, original);
      const middle = join(root, '02-evaluate.json');
      const accepted = await readFile(middle);
      await writeFile(middle, '{}');
      verified.length = 0;
      await assert.rejects(executeReleaseFlow({ ...options, resume: true, publishCompletion: true }));
      assert.deepEqual(verified, [], 'a corrupt middle receipt must fail before reading external evidence');
      await rm(middle);
      await assert.rejects(executeReleaseFlow({ ...options, resume: true, publishCompletion: true }),
        /RELEASE_RECOVERY_RECEIPT_GAP/);
      assert.deepEqual(verified, [], 'a receipt gap must fail before reading external evidence');
      await writeFile(middle, accepted);
      assert.deepEqual(await executeReleaseFlow({ ...options, resume: true, publishCompletion: true }), replay);
      assert.deepEqual(verified, stages);
      assert.deepEqual(commands, stages);
    }
  });
}

const sourceFingerprint = 'a'.repeat(64);
const releaseFingerprint = 'b'.repeat(64);
const attemptId = '9711e798-8cfe-4814-8574-616434ffad04';
const secondAttemptId = 'a85a581a-62b7-4e2b-a302-3cfedcc9a5d7';
const cli = fileURLToPath(new URL('shadow.mjs', import.meta.url));
const fixtureRoot = fileURLToPath(new URL('.fixture-', import.meta.url));

const decide = (group, decision) => ({ group, decision });
const fixturePlan = {
  schemaVersion: 2,
  decisions: [
    decide('atf-tests', 'MATCH'),
    decide('release-tools', 'REUSE'),
    decide('atf-tests-reporting', 'RUN'),
    decide('atf-tests-provenance', 'INVALID')
  ]
};
const fixtureReceipt = {
  schemaVersion: 2,
  kind: 'live-source-components',
  sourceFingerprint,
  qualificationContext: { sourceSha256: sourceFingerprint },
  reusedGroups: ['atf-tests', 'release-tools']
};

function evidence(data, bytes = JSON.stringify(data)) {
  return { data, bytes, sha256: createHash('sha256').update(bytes).digest('hex') };
}

function boundEvidence(id = attemptId) {
  const provenance = evidence({
    schemaVersion: fixtureReceipt.schemaVersion,
    kind: fixtureReceipt.kind,
    sourceFingerprint,
    qualificationContext: fixtureReceipt.qualificationContext,
    releaseFingerprint,
    componentReuseAttempt: id
  });
  const plan = evidence({
    ...fixturePlan, schemaVersion: 3, attempt: { id, provenanceSha256: provenance.sha256 }
  });
  const receipt = evidence({
    ...fixtureReceipt,
    status: 'PASS',
    releaseFingerprint,
    provenanceReceiptSha256: provenance.sha256,
    componentReusePlanSha256: plan.sha256
  });
  return { plan, receipt, provenance };
}

async function fixture(t, plan = fixturePlan, receipt = fixtureReceipt) {
  const directory = await mkdtemp(fixtureRoot);
  t.after(() => rm(directory, { recursive: true, force: true }));
  const inputs = ['component-reuse.json', 'source-component-run.json'];
  const paths = inputs.map(name => join(directory, name));
  const bytes = [plan, receipt].map(value => JSON.stringify(value));
  await Promise.all(paths.map((path, index) => writeFile(path, bytes[index])));
  const invoke = (...args) => spawnSync(process.execPath, [cli, ...args], { cwd: directory, encoding: 'utf8' });
  const run = () => invoke(...paths);
  const verifyReadOnly = async () => {
    assert.deepEqual((await readdir(directory)).sort(), inputs);
    assert.deepEqual(await Promise.all(paths.map(path => readFile(path, 'utf8'))), bytes);
  };
  return { run, verifyReadOnly, bytes, directory, paths, invoke };
}

test('observes mixed decisions and retains the exact input hashes without writing evidence', async t => {
  const { run, verifyReadOnly, bytes } = await fixture(t);
  const result = run();
  assert.equal(result.status, 0, result.stderr);
  assert.match(result.stderr, /unbound legacy evidence, read-only diagnostic/);
  const observation = JSON.parse(result.stdout);
  assert.equal(observation.kind, 'WHIST_LANGGRAPH_SHADOW_OBSERVATION');
  assert.deepEqual(observation.expectedReuse, fixtureReceipt.reusedGroups);
  assert.deepEqual(observation.plannedRuns, ['atf-tests-reporting', 'atf-tests-provenance']);
  assert.deepEqual(observation.recordedReuse, observation.expectedReuse);
  assert.deepEqual(observation.comparison, {
    status: 'MATCH', missingReuse: [], unexpectedReuse: [], orderDiffers: false
  });
  assert.deepEqual(observation.inputs, {
    reusePlanSha256: createHash('sha256').update(bytes[0]).digest('hex'),
    runReceiptSha256: createHash('sha256').update(bytes[1]).digest('hex'),
    recordedSourceFingerprint: sourceFingerprint
  });
  await verifyReadOnly();
});

test('reports changed reuse membership as a diagnostic difference', () => {
  const receipt = { ...fixtureReceipt, reusedGroups: ['atf-tests', 'atf-tests-reporting'] };
  const routes = planRoutes({ plan: fixturePlan });
  assert.deepEqual(compareRecordedReuse({ receipt, ...routes }).comparison, {
    status: 'DIFFERENT',
    missingReuse: ['release-tools'],
    unexpectedReuse: ['atf-tests-reporting'],
    orderDiffers: false
  });
});

test('detects changed order even when the groups agree', () => {
  const receipt = { ...fixtureReceipt, reusedGroups: [...fixtureReceipt.reusedGroups].reverse() };
  const routes = planRoutes({ plan: fixturePlan });
  assert.deepEqual(compareRecordedReuse({ receipt, ...routes }).comparison, {
    status: 'DIFFERENT', missingReuse: [], unexpectedReuse: [], orderDiffers: true
  });
});

test('accepts a failed run receipt when its recorded routing still agrees', () => {
  const { plan, receipt, provenance } = boundEvidence();
  const failed = { ...receipt.data, status: 'FAIL' };
  assert.equal(admitEvidence(plan, evidence(failed), provenance, true).legacy, false);
  assert.equal(compareRecordedReuse({ receipt: failed, ...planRoutes({ plan: plan.data }) }).comparison.status, 'MATCH');
});

for (const [name, plan, receipt, diagnostic] of [
  ['unknown decision', { ...fixturePlan, decisions: [decide('atf-tests', 'SKIP')] },
    fixtureReceipt, /Unknown reuse decision/],
  ['duplicate group', { ...fixturePlan, decisions: [fixturePlan.decisions[0], fixturePlan.decisions[0]] },
    fixtureReceipt, /Duplicate planned groups/],
  ['old schema', { ...fixturePlan, schemaVersion: 1 }, fixtureReceipt, /schema version 2/],
  ['inconsistent source', fixturePlan, { ...fixtureReceipt, sourceFingerprint: 'b'.repeat(64) },
    /source-consistent/]
]) {
  test(`rejects ${name} during pure admission`, () => {
    assert.throws(() => admitEvidence(evidence(plan), evidence(receipt)), diagnostic);
  });
}

test('rejects partial, foreign and rewritten attempt evidence during pure admission', () => {
  const { plan, receipt, provenance } = boundEvidence();
  const foreign = boundEvidence(secondAttemptId);
  assert.deepEqual(admitEvidence(plan, receipt, provenance, true), {
    legacy: false,
    inputs: {
      reusePlanSha256: plan.sha256,
      runReceiptSha256: receipt.sha256,
      recordedSourceFingerprint: sourceFingerprint,
      componentReuseAttempt: attemptId,
      sourceProvenanceSha256: provenance.sha256
    }
  });
  assert.throws(() => admitEvidence(plan, receipt), /same complete component reuse attempt/);
  assert.throws(() => admitEvidence(evidence({ ...plan.data, attempt: undefined }), receipt, provenance),
    /same complete component reuse attempt/);
  assert.throws(() => admitEvidence(evidence({ ...plan.data, attempt: { ...plan.data.attempt, id: attemptId.toUpperCase() } }),
    receipt, provenance), /same complete component reuse attempt/);
  assert.throws(() => admitEvidence(plan, receipt, foreign.provenance), /same complete component reuse attempt/);
  assert.throws(() => admitEvidence(plan, foreign.receipt, provenance), /does not bind this source provenance/);
  const wrongDigest = evidence({ ...plan.data, attempt: { id: attemptId, provenanceSha256: 'c'.repeat(64) } });
  const rewrittenReceipt = evidence({ ...receipt.data, componentReusePlanSha256: wrongDigest.sha256 });
  assert.throws(() => admitEvidence(wrongDigest, rewrittenReceipt, provenance), /plan does not bind these source provenance bytes/);
  assert.throws(() => admitEvidence(evidence(plan.data, `${plan.bytes}\n`), receipt, provenance),
    /run receipt does not bind these component reuse plan bytes/);
  assert.throws(() => admitEvidence(plan, evidence({ ...receipt.data, componentReusePlanSha256: undefined }), provenance),
    /run receipt does not bind these component reuse plan bytes/);
});

test('legacy evidence cannot replay and mixed legacy/bound evidence is refused', () => {
  const plan = evidence(fixturePlan);
  const receipt = evidence(fixtureReceipt);
  const bound = boundEvidence();
  assert.equal(admitEvidence(plan, receipt).legacy, true);
  assert.throws(() => admitEvidence(plan, receipt, undefined, true), /requires a bound component reuse plan/);
  assert.throws(() => admitEvidence(plan, bound.receipt, bound.provenance), /legacy plan cannot be combined/);
  assert.throws(() => admitEvidence(evidence({ ...fixturePlan, attempt: null }), receipt), /legacy plan cannot be combined/);
});

async function replayFixture(t) {
  const { plan, receipt, provenance } = boundEvidence();
  const artifacts = await fixture(t, plan.data, receipt.data);
  const checkpoint = join(artifacts.directory, 'resume.json');
  const provenancePath = join(artifacts.directory, 'source-provenance.json');
  await writeFile(provenancePath, provenance.bytes);
  const replay = (mode, file = checkpoint) => artifacts.invoke(mode, file, ...artifacts.paths, provenancePath);
  const run = () => artifacts.invoke(...artifacts.paths, provenancePath);
  return { ...artifacts, run, replay, checkpoint, provenancePath, provenance: provenance.bytes };
}

function assertRefused(result, diagnostic) {
  assert.equal(result.status, 1, result.stderr);
  assert.match(result.stderr, diagnostic);
  assert.equal(result.stdout, '');
}

test('resumes in a new process at comparison and preserves the paused checkpoint', async t => {
  const artifacts = await replayFixture(t);
  const planned = artifacts.replay('--pause');
  assert.equal(planned.status, 0, planned.stderr);
  assert.equal(JSON.parse(planned.stdout).next, 'compareRecordedReuse');
  const checkpoint = await readFile(artifacts.checkpoint, 'utf8');
  assertRefused(artifacts.replay('--pause'), /EEXIST/);
  const resumed = artifacts.replay('--resume');
  assert.equal(resumed.status, 0, resumed.stderr);
  assert.equal(resumed.stdout, artifacts.run().stdout);
  assert.equal(await readFile(artifacts.checkpoint, 'utf8'), checkpoint);
  assert.deepEqual(await Promise.all(artifacts.paths.map(path => readFile(path, 'utf8'))), artifacts.bytes);
  assert.equal(await readFile(artifacts.provenancePath, 'utf8'), artifacts.provenance);
  assert.deepEqual((await readdir(artifacts.directory)).sort(), [
    'component-reuse.json', 'resume.json', 'source-component-run.json', 'source-provenance.json'
  ]);
});

test('rejects changed input bytes and a corrupt checkpoint before producing a comparison', async t => {
  const artifacts = await replayFixture(t);
  const planned = artifacts.replay('--pause');
  assert.equal(planned.status, 0, planned.stderr);
  const checkpoint = await readFile(artifacts.checkpoint, 'utf8');
  await writeFile(artifacts.paths[0], `${artifacts.bytes[0]}\n`);
  assertRefused(artifacts.replay('--resume'), /run receipt does not bind these component reuse plan bytes/);
  assert.equal(await readFile(artifacts.checkpoint, 'utf8'), checkpoint);

  await writeFile(artifacts.paths[0], artifacts.bytes[0]);
  const foreign = boundEvidence(secondAttemptId);
  await writeFile(artifacts.paths[0], foreign.plan.bytes);
  await writeFile(artifacts.paths[1], foreign.receipt.bytes);
  await writeFile(artifacts.provenancePath, foreign.provenance.bytes);
  assertRefused(artifacts.replay('--resume'), /different inputs or pilot code/);
  assert.equal(await readFile(artifacts.checkpoint, 'utf8'), checkpoint);
  await writeFile(artifacts.paths[0], artifacts.bytes[0]);
  await writeFile(artifacts.paths[1], artifacts.bytes[1]);
  await writeFile(artifacts.provenancePath, artifacts.provenance);

  const altered = JSON.parse(checkpoint);
  altered.payload += ' ';
  await writeFile(artifacts.checkpoint, JSON.stringify(altered));
  assertRefused(artifacts.replay('--resume'), /Invalid shadow checkpoint/);

  const payload = JSON.parse(altered.payload);
  payload.tuple.checkpoint.channel_values.expectedReuse.reverse();
  altered.payload = JSON.stringify(payload);
  altered.payloadSha256 = createHash('sha256').update(altered.payload).digest('hex');
  const alteredBytes = JSON.stringify(altered);
  await writeFile(artifacts.checkpoint, alteredBytes);
  assertRefused(artifacts.replay('--resume'), /saved routing state differs/);
  assert.equal(await readFile(artifacts.checkpoint, 'utf8'), alteredBytes);
});

test('rejects checkpoint paths inside a checkout', async t => {
  const artifacts = await replayFixture(t);
  await writeFile(join(artifacts.directory, '.git'), 'gitdir: other-checkout');
  assertRefused(artifacts.replay('--pause'), /must be outside any Git checkout/);
  assert.ok(!(await readdir(artifacts.directory)).includes('resume.json'));
});
