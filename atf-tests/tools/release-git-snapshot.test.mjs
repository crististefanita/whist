import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import path from 'node:path';
import {test} from 'node:test';
import {inputFingerprint, strictJson} from './evaluate-release-rag.mjs';
import {checkout} from './release-git-fixture.mjs';
import {restoreGitSnapshot, verifyGitSnapshot} from './verify-release-git-snapshot.mjs';

test('a remote-only tag blocks before source reconstruction and resumes after local resolution', async t => {
  const f = await checkout(t, {mixed: true});
  const accepted = await verifyGitSnapshot(f);
  const source = f.git('rev-parse', 'refs/tags/v0.21.4');
  f.git('update-ref', 'refs/remotes/origin/tags/v0.21.4', source);
  f.git('tag', '-d', 'v0.21.4');
  const blocked = await verifyGitSnapshot({...f, prior: accepted});
  assert.equal(blocked.status, 'BLOCKED');
  assert.equal(blocked.cleanupEligible, false);
  assert.equal(blocked.reconstruction, 'NOT_RUN');
  assert.match(blocked.problems[0].reason, /GIT_SNAPSHOT_LOCAL_TAG_REQUIRED/);
  assert.ok(!blocked.timing.stages.some(stage => stage.stage === 'git-snapshot.reconstruction'));
  f.git('tag', 'v0.21.4', source);
  const resumed = await verifyGitSnapshot({...f, prior: accepted, qualifiedRoot: undefined});
  assert.equal(resumed.status, 'PASS');
  assert.equal(resumed.cleanupEligible, true);
  assert.deepEqual(resumed.endings, accepted.endings);
  assert.equal(resumed.publication.apkSha256, accepted.publication.apkSha256);
});

test('a tag on another commit is refused before reconstructing an invalid source', async t => {
  const f = await checkout(t, {contentChanged: true});
  f.git('tag', '-f', 'v0.21.4', 'HEAD');
  const blocked = await verifyGitSnapshot(f);
  assert.equal(blocked.reconstruction, 'NOT_RUN');
  assert.match(blocked.problems[0].reason, /GIT_SNAPSHOT_LOCAL_TAG_MISMATCH/);
  assert.ok(!blocked.timing.stages.some(stage => stage.stage === 'git-snapshot.reconstruction'));
});

test('annotated qualified tags resolve to the exact source commit', async t => {
  const f = await checkout(t);
  const source = f.git('rev-parse', 'refs/tags/v0.21.4');
  f.git('tag', '-d', 'v0.21.4');
  f.git('tag', '-a', '-m', 'qualified', 'v0.21.4', source);
  const verified = await verifyGitSnapshot(f);
  assert.equal(verified.status, 'PASS');
  assert.deepEqual(verified.publication.qualifiedTag, {ref: 'refs/tags/v0.21.4', commit: source});
});

test('compares original blob bytes despite edits in the live worktree', async t => {
  const f = await checkout(t);
  await fs.writeFile(path.join(f.repository, 'README.md'), 'parallel work');
  const withoutPublication = await verifyGitSnapshot({repository: f.repository, candidate: f.candidate});
  assert.equal(withoutPublication.status, 'PASS');
  assert.equal(withoutPublication.cleanupEligible, false);
  const verified = await verifyGitSnapshot(f);
  assert.equal(verified.reconstruction, 'GIT_EXACT');
  assert.equal(verified.cleanupEligible, true);
});

test('binds a mixed EOL recipe to the exact commit and reconstructs without the qualified directory', async t => {
  const f = await checkout(t, {mixed: true});
  const missing = await verifyGitSnapshot({...f, qualifiedRoot: undefined});
  assert.equal(missing.status, 'BLOCKED');
  const observed = await verifyGitSnapshot(f);
  assert.equal(observed.cleanupEligible, true);
  assert.equal(observed.endings[0].kind, 'MIXED');
  const replay = await verifyGitSnapshot({...f, qualifiedRoot: undefined, prior: observed});
  assert.deepEqual(replay.endings, observed.endings);
  assert.equal(replay.status, 'PASS');
  const changed = {...observed, endings: [{...observed.endings[0], crlfBits: 'Ag=='}]};
  const invalid = await verifyGitSnapshot({...f, qualifiedRoot: undefined, prior: changed});
  assert.equal(invalid.cleanupEligible, false);
  assert.equal(invalid.problems[0].reason, 'EOL_RECIPE_HASH');
});

test('refuses source-only, Git-only and changed content', async t => {
  const extra = await checkout(t, {sourceOnly: true}), changed = await checkout(t, {contentChanged: true});
  assert.equal((await verifyGitSnapshot(extra)).problems[0].reason, 'QUALIFIED_ONLY');
  assert.equal((await verifyGitSnapshot(changed)).problems[0].reason, 'GIT_BYTES_DIFFER');
  const manifest = (await strictJson(path.join(extra.candidate, 'release-validation.json'))).value;
  const input = (await strictJson(path.join(extra.candidate, manifest.source.inputManifest))).value;
  input.files = input.files.filter(row => row.path === 'README.md');
  input.fingerprint = inputFingerprint(new Map(input.files.map(item => [item.path, item.sha256])));
  manifest.source.workingTreeFingerprint = input.fingerprint;
  await fs.writeFile(path.join(extra.candidate, 'release-validation.json'), JSON.stringify(manifest));
  await fs.writeFile(path.join(extra.candidate, manifest.source.inputManifest), JSON.stringify(input));
  assert.equal((await verifyGitSnapshot(extra)).problems[0].reason, 'GIT_ONLY');
});

test('cleanup refuses a stale verdict or changed published report', async t => {
  const f = await checkout(t);
  const stale = {value: {...f.verdict.value, candidateManifestSha256: '0'.repeat(64)}};
  assert.equal((await verifyGitSnapshot({...f, verdict: stale})).problems[0].reason, 'CLEANUP_POSTPUBLICATION_VERDICT_MISMATCH');
  await fs.writeFile(path.join(f.candidate, 'reports/report.html'), '<html>tampered</html>');
  f.git('add', '.');
  f.git('commit', '-qm', 'changed report');
  f.git('update-ref', 'refs/remotes/origin/main', 'HEAD');
  const invalid = await verifyGitSnapshot(f);
  assert.equal(invalid.cleanupEligible, false);
  assert.match(invalid.problems[0].reason, /CLEANUP_GIT_PAYLOAD_HASH.*report.html/);
});

test('restores the qualified bytes from Git into a new external input directory', async t => {
  const f = await checkout(t, {mixed: true});
  const recipe = await verifyGitSnapshot(f);
  const destination = path.join(path.dirname(f.repository), 'restored');
  const inputs = {repository: f.repository, candidate: f.candidate, prior: recipe};
  const result = await restoreGitSnapshot(inputs, destination);
  assert.equal(result.status, 'PASS');
  assert.equal(result.inputCount, 2);
  assert.equal(result.cleanupEligible, false);
  assert.deepEqual((await fs.readdir(destination)).sort(), ['README.md', 'lib.txt']);
  assert.equal(await fs.readFile(path.join(destination, 'README.md'), 'utf8'), 'test\r\nSecond line\n');
  assert.equal(await fs.readFile(path.join(destination, 'lib.txt'), 'utf8'), 'lib\n');
  await assert.rejects(restoreGitSnapshot(inputs, destination), /RESTORE_TARGET_EXISTS/);
  await assert.rejects(restoreGitSnapshot(inputs, path.join(f.repository, 'owned')), /RESTORE_PERIMETER/);
});

test('a rejected reconstruction leaves no ready source directory', async t => {
  const f = await checkout(t, {contentChanged: true});
  const parent = path.dirname(f.repository), destination = path.join(parent, 'restored');
  const result = await restoreGitSnapshot({repository: f.repository, candidate: f.candidate}, destination);
  assert.equal(result.status, 'BLOCKED');
  assert.equal(result.problems[0].reason, 'GIT_BYTES_DIFFER');
  assert.ok(!(await fs.readdir(parent)).some(name => name === 'restored' || name.startsWith('.whist-sources-')));
});
