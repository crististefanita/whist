import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import fs from 'node:fs/promises';
import path from 'node:path';
import {test} from 'node:test';
import {checkout} from './release-git-fixture.mjs';
import {syncLocalRelease, verifyLocalRelease} from './local-release-sync.mjs';
import {recordIntegrity} from './record-release-integrity.mjs';
import {verifyGitSnapshot} from './verify-release-git-snapshot.mjs';
import {packPublishedReportStore, publishedReportPoolPath} from './compact-report-store.mjs';

test('materializes only the current published release and preserves bytes', async t => {
  const f = await checkout(t);
  const proof = await verifyGitSnapshot(f);
  const stagingParent = path.dirname(f.repository);
  const home = path.join(stagingParent, 'legacy with spaces');
  const destination = path.join(home, 'artifacts');
  await fs.mkdir(destination, {recursive: true});
  const git = (...args) => execFileSync('git', ['-c', 'user.name=Local release fixture',
    '-c', 'user.email=fixture@example.invalid', ...args], {cwd: home, stdio: 'pipe'});
  git('init', '-q', '-b', 'legacy');
  await fs.writeFile(path.join(home, 'work.txt'), 'tracked original');
  await fs.writeFile(path.join(destination, 'README.md'), 'old release');
  await fs.writeFile(path.join(destination, 'index.json'), '{"currentVersion":"0.19.1"}');
  git('add', '.');
  git('commit', '-qm', 'legacy worktree');
  await fs.writeFile(path.join(home, 'work.txt'), 'parallel work');
  const options = {...f, proof, destination, stagingParent};
  assert.equal((await syncLocalRelease(options)).status, 'SYNCED');
  assert.deepEqual((await fs.readdir(destination)).sort(), ['0.21.4', 'README.md', 'index.json']);
  assert.equal(await fs.readFile(path.join(home, 'work.txt'), 'utf8'), 'parallel work');
  assert.deepEqual(await fs.readFile(path.join(destination, '0.21.4', 'reports/report.html')),
    await fs.readFile(path.join(f.candidate, 'reports/report.html')));
  assert.equal((await syncLocalRelease(options)).status, 'UNCHANGED');
  await fs.writeFile(path.join(destination, '0.21.4', 'reports/report.html'), 'local notes');
  await assert.rejects(syncLocalRelease(options), /LOCAL_RELEASE_PAYLOAD_HASH/);
  assert.equal(await fs.readFile(path.join(destination, '0.21.4', 'reports/report.html'), 'utf8'), 'local notes');
});

test('a compact published candidate synchronizes canonical files and rejects an altered pool', async t => {
  const reportHtml = '<html><pre class="json-code atf-observation-body" tabindex="0">Retained report</pre></html>';
  const f = await checkout(t, {reportHtml});
  const proof = await verifyGitSnapshot(f);
  const stagingParent = path.dirname(f.repository);
  const compact = path.join(stagingParent, 'compact');
  await packPublishedReportStore(f.candidate, compact);
  const preparationRoot = path.join(stagingParent, 'preparation');
  const prepared = path.join(preparationRoot, 'artifacts', '0.21.4');
  await fs.mkdir(path.dirname(prepared), {recursive: true});
  await fs.rename(compact, prepared);
  await assert.rejects(recordIntegrity(preparationRoot, '0.21.4'), /RELEASE_INTEGRITY_RESTORE_COMPACT_FIRST/);
  assert.deepEqual(await fs.readFile(path.join(prepared, 'release-validation.json')),
    await fs.readFile(path.join(f.candidate, 'release-validation.json')));
  await fs.rename(prepared, compact);
  const destination = path.join(stagingParent, 'artifacts');
  const options = {...f, candidate: compact, proof, destination, stagingParent};
  assert.equal((await syncLocalRelease(options)).status, 'SYNCED');
  const report = path.join(destination, '0.21.4', 'reports/report.html');
  assert.equal(await fs.readFile(report, 'utf8'), reportHtml);
  assert.equal((await syncLocalRelease(options)).status, 'UNCHANGED');
  await fs.writeFile(path.join(compact, publishedReportPoolPath), 'changed');
  await assert.rejects(syncLocalRelease(options), /COMPACT_POOL/);
  assert.equal(await fs.readFile(report, 'utf8'), reportHtml);
});

test('refuses unpublished proof, a modified candidate, and unknown local data', async t => {
  const f = await checkout(t);
  const proof = await verifyGitSnapshot(f);
  const stagingParent = path.dirname(f.repository);
  const destination = path.join(stagingParent, 'artifacts');
  await fs.mkdir(destination);
  const options = {...f, proof, destination, stagingParent};
  await assert.rejects(syncLocalRelease({...options, proof: {...proof, cleanupEligible: false}}), /LOCAL_RELEASE_PUBLICATION_REQUIRED/);
  await assert.rejects(syncLocalRelease({...options, destination: path.dirname(f.candidate)}), /LOCAL_RELEASE_PERIMETER/);
  await fs.writeFile(path.join(f.candidate, 'reports/report.html'), 'tampered copy');
  await assert.rejects(syncLocalRelease(options), /LOCAL_RELEASE_PAYLOAD_HASH/);
  assert.deepEqual(await fs.readdir(destination), []);
  await fs.mkdir(path.join(destination, 'unrelated-empty-directory'));
  await assert.rejects(syncLocalRelease(options), /LOCAL_RELEASE_EXISTING_CHANGES/);
  assert.deepEqual(await fs.readdir(destination), ['unrelated-empty-directory']);
});

test('rotates the local copy to the next current edition', async t => {
  const old = await checkout(t);
  const next = await checkout(t, {version: '0.21.5'});
  const stagingParent = path.dirname(old.repository);
  const destination = path.join(stagingParent, 'artifacts');
  await syncLocalRelease({...old, proof: await verifyGitSnapshot(old), destination, stagingParent});
  const proof = await verifyGitSnapshot(next);
  assert.equal((await syncLocalRelease({...next, proof, destination, stagingParent})).status, 'SYNCED');
  assert.deepEqual((await fs.readdir(destination)).sort(), ['0.21.5', 'README.md', 'index.json']);
});

test('delivery completion requires the newest local edition, exact bytes and no extra version', async t => {
  const old=await checkout(t), next=await checkout(t,{version:'0.21.10'});
  const stagingParent=path.dirname(old.repository), destination=path.join(stagingParent,'artifacts');
  const prior=await verifyGitSnapshot(old), proof=await verifyGitSnapshot(next);
  assert.equal(proof.localReleaseRequired,true);assert.equal(proof.cleanupEligible,false);
  await syncLocalRelease({...old,proof:prior,destination,stagingParent});
  const inspect=()=>verifyLocalRelease({repository:next.repository,proof,destination});
  await assert.rejects(inspect,/LOCAL_RELEASE_NOT_CURRENT/);
  const installed=await syncLocalRelease({...next,proof,destination,stagingParent});
  assert.equal(installed.verification.status,'PASS');
  assert.equal((await inspect()).version,'0.21.10');
  assert.deepEqual((await fs.readdir(destination)).sort(),['0.21.10','README.md','index.json']);
  await fs.mkdir(path.join(destination,'0.21.9'));
  await assert.rejects(inspect,/LOCAL_RELEASE_MODIFIED_INVENTORY/);
  await fs.rmdir(path.join(destination,'0.21.9'));
  const report=path.join(destination,'0.21.10','reports/report.html');
  await fs.writeFile(report,'modified');
  await assert.rejects(inspect,/LOCAL_RELEASE_PAYLOAD_HASH/);
});
