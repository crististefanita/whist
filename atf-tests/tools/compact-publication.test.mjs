import assert from 'node:assert/strict';
import {execFile} from 'node:child_process';
import fs from 'node:fs/promises';
import path from 'node:path';
import test from 'node:test';
import {fileURLToPath} from 'node:url';
import {promisify} from 'node:util';
import {packPublishedReportStore, publishedReportIndexPath, publishedReportPoolPath} from './compact-report-store.mjs';
import {digest} from './evaluate-release-rag.mjs';
import {readRecoveryArtifacts, recoveryArtifactRows} from './component-recovery-artifacts.mjs';
import {invocationStorePath, packInvocationBodyStore} from './invocation-body-store.mjs';
import {loadGithubPublication, prepareCompactGithubPublication} from './publish-github-release.mjs';
import {checkout} from './release-git-fixture.mjs';

const version = '0.35.0';
const repo = 'example/whist';
const publishCli = fileURLToPath(new URL('./publish-github-release.mjs', import.meta.url));
const exec = promisify(execFile);
const report = 'reports/report.html';
const secondReport = 'reports/component/second.html';
const body = 'a shared observation payload\n'.repeat(128);
const html = `<html><pre class="json-code atf-observation-body" tabindex="0">${body}</pre></html>\n`;
const write = async (directory, name, content) => {
  const file = path.join(directory, name);
  await fs.mkdir(path.dirname(file), {recursive: true});
  await fs.writeFile(file, content);
};

async function seal(directory, manifest, entries) {
  const files = new Map(manifest.integrity.files.map(row => [row.path, row]));
  for (const [name, content] of entries) {
    await write(directory, name, content);
    const bytes = Buffer.from(content);
    files.set(name, {path: name, bytes: bytes.length, sha256: digest(bytes)});
  }
  manifest.integrity.files = [...files.values()];
  const raw = Buffer.from(JSON.stringify(manifest) + '\n');
  await write(directory, 'release-validation.json', raw);
  return raw;
}

async function fixture(t) {
  const f = await checkout(t, {version});
  const fixtureRoot = path.dirname(f.repository);
  const candidate = path.join(fixtureRoot, 'prepared');
  const pinned = path.join(fixtureRoot, 'qualified-compact');
  const output = path.join(fixtureRoot, 'published-compact');
  const verdictFile = path.join(fixtureRoot, 'rag-verdict.json');
  const manifest = JSON.parse(await fs.readFile(path.join(f.candidate, 'release-validation.json')));
  const {apkName} = manifest.release;
  Object.assign(manifest.release, {artifactKind: 'apk', apkRelativePath: apkName});
  Object.assign(manifest.publication, {state: 'QUALIFIED', repository: repo, accessMode: 'ANONYMOUS', channel: 'TEST',
    targetUrl: `https://github.com/${repo}/releases/download/v${version}/${apkName}`});
  manifest.qualification = {state: 'PASS', auditedGroups: {'atf-tests': {report}}};
  await seal(f.candidate, manifest, [[report, html], [secondReport, html.replace('<html>', '<html lang="ro">')],
    ['reports/README.md', '[Extent](report.html)\n']]);
  await packPublishedReportStore(f.candidate, pinned);
  await fs.rename(f.candidate, candidate);
  await fs.cp(pinned, f.candidate, {recursive: true});
  f.git('add', '.');
  f.git('commit', '-qm', 'Compact qualified audit');

  manifest.publication.state = 'PREPARED';
  const verdict = {schemaVersion: 1, kind: 'ATF_RELEASE_RAG_VERDICT', verdict: 'READY_FOR_HUMAN_REVIEW',
    sourceCommit: manifest.source.sourceCommit, workingTreeFingerprint: manifest.source.workingTreeFingerprint,
    channel: 'TEST', releaseVersion: version};
  const prepare = async (extra = [], mutateVerdict = () => {}) => {
    const commit = f.git('rev-parse', 'HEAD');
    const link = `https://github.com/${repo}/blob/${commit}/artifacts/${version}/reports/README.md`;
    const raw = await seal(candidate, manifest, [['release-notes.md', `Whist qualification.\n\n## Changes\n- [Audit](${link})\n`], ...extra]);
    const next = {...verdict, candidateManifestSha256: digest(raw)};
    mutateVerdict(next);
    await fs.writeFile(verdictFile, JSON.stringify(next));
    return raw;
  };
  return {...f, prepared: candidate, output, verdictFile, prepare,
    pack: () => prepareCompactGithubPublication(f.repository, candidate, verdictFile, output)};
}

async function invocationFiles(f) {
  const root = path.dirname(f.prepared);
  const directory = path.join(root, 'invocation-originals');
  const sealFile = path.join(root, 'invocation-seal.json');
  const output = path.join(root, 'invocations-compact');
  const group = 'atf-tests';
  const json = value => JSON.stringify(value) + '\n';
  const source = json({files: ['source.txt']});
  const release = json({files: ['release.txt']});
  const provenance = json({group});
  const sourceContext = {sourceFingerprint: digest(source), releaseFingerprint: digest(release)};
  const provenanceSha256 = digest(provenance);
  const checkpoint = json({populationComplete: true, sourceContext, provenanceSha256, invocations: []});
  const members = new Map([['source-inputs.json', source], ['release-inputs.json', release], ['source-provenance.json', provenance],
    [group + '/source-provenance.json', provenance], [group + '/component-report.html', html],
    [group + '/execution.json', json({status: 'PASS'})], [group + '/invocation-checkpoint.json', checkpoint]]);
  await Promise.all([...members].map(([name, bytes]) => write(directory, name, bytes)));
  const manifest = JSON.parse(await fs.readFile(path.join(f.prepared, 'release-validation.json')));
  await fs.writeFile(sealFile, json({schemaVersion: 1, status: 'PASS', files: members.size, sourceCommit: manifest.source.sourceCommit,
    collections: [{group, invocations: 0, ...sourceContext, provenanceSha256, checkpointSha256: digest(checkpoint), reportSha256: digest(html)}]}));
  const storage = await packInvocationBodyStore({candidate: f.prepared, sources: {originals: {directory, seal: sealFile}}, output});
  assert.equal(storage.reusedMembers, 1);
  const names = ['invocation-body-store.json', 'invocation-originals.json',
    ...(await fs.readdir(path.join(output, 'invocation-bodies'))).map(name => 'invocation-bodies/' + name)];
  return Promise.all(names.map(async name => ['reports/component/' + name, await fs.readFile(path.join(output, name))]));
}

test('the guarded publisher keeps the exact manifest and admits the compact candidate and pinned audit offline', async t => {
  const f = await fixture(t);
  await f.prepare();
  const manifest = await f.prepare(await invocationFiles(f));
  const {stdout} = await exec(process.execPath, [publishCli, 'prepare-compact', f.repository, f.prepared, f.verdictFile, f.output]);
  const result = JSON.parse(stdout);
  assert.equal(result.manifestSha256, digest(manifest));
  assert.equal(result.uniqueBodies, 1);
  assert.equal(result.references, 2);
  assert.deepEqual(await fs.readFile(path.join(f.output, 'release-validation.json')), manifest);
  assert.equal(await fs.readFile(path.join(f.output, publishedReportPoolPath), 'utf8'), body);
  assert.match(await fs.readFile(path.join(f.output, report), 'utf8'), /Restore the edition/);
  assert.equal(await fs.readFile(path.join(f.prepared, report), 'utf8'), html);
  const index = JSON.parse(await fs.readFile(path.join(f.output, invocationStorePath)));
  assert.equal(index.sets.originals.find(row => row.path === 'atf-tests/component-report.html').from, report);

  const accepted = await loadGithubPublication(f.repository, f.output, f.verdictFile);
  assert.equal(accepted.identity.manifestSha256, digest(manifest));
  assert.equal(accepted.payloads.size, 2);

  await fs.unlink(path.join(f.output, publishedReportIndexPath));
  await assert.rejects(loadGithubPublication(f.repository, f.output, f.verdictFile), /compact|COMPACT/i);
});

test('the guarded publisher rejects BLOCKED, foreign manifest hashes, nested output and invocation archives', async t => {
  const f = await fixture(t);
  await f.prepare([], value => {value.verdict = 'BLOCKED';});
  await assert.rejects(f.pack(), /GITHUB_QUALIFICATION_MISMATCH/);
  await f.prepare([], value => {value.candidateManifestSha256 = 'a'.repeat(64);});
  await assert.rejects(f.pack(), /GITHUB_QUALIFICATION_MISMATCH/);
  await f.prepare();
  await assert.rejects(prepareCompactGithubPublication(f.repository, f.prepared, f.verdictFile,
    path.join(f.repository, 'compact-output')), /OUTPUT_MUST_BE_OUTSIDE_INPUTS/);
  await f.prepare([['reports/component/invocation-originals.json', '{"archive":"invocation-originals.tar.gz"}']]);
  await assert.rejects(f.pack(), /GITHUB_COMPACT_INVOCATION_STORE/);
  await f.prepare([['reports/component/invocation-originals.tar.gz', 'historical archive']]);
  await assert.rejects(f.pack(), /GITHUB_COMPACT_INVOCATION_ARCHIVE/);
  await assert.rejects(loadGithubPublication(f.repository, f.prepared, f.verdictFile), /GITHUB_COMPACT_INVOCATION_ARCHIVE/);
  await assert.rejects(fs.access(f.output), {code: 'ENOENT'});
});

test('the publisher rejects an invalid Git-pinned compact pool with an intact candidate', async t => {
  const f = await fixture(t);
  await write(f.candidate, publishedReportPoolPath, 'altered compact pool');
  f.git('add', '.');
  f.git('commit', '-qm', 'Altered pinned audit');
  await f.prepare();
  await f.pack();
  await assert.rejects(loadGithubPublication(f.repository, f.output, f.verdictFile), /GITHUB_AUDIT_PAYLOAD/);
});


const recoveryGroup = 'reports/component/atf-tests-reporting/';

function finalRecovery() {
  const invocations = [{id: 'retained', outcome: 'PASS'}, {id: 'retried', outcome: 'PASS'}];
  const checkpoint = JSON.stringify({invocations: [invocations[0], {...invocations[1], outcome: 'FAIL'}]});
  const readme = '# Recovered invocation evidence\n';
  const files = [['README.md', readme], ['recovery/original-checkpoint.json', checkpoint]];
  const execution = {invocations, recovery: {schemaVersion: 2, originalCheckpointSha256: digest(checkpoint),
    reusedInvocationIds: ['retained'], executedInvocationIds: ['retried'],
    attempts: {originalReportSha256: digest('original HTML'), retryReportSha256: digest('retry HTML')},
    artifacts: files.map(([path, bytes]) => ({path, sha256: digest(bytes)}))}};
  return {execution, files};
}

test('recovery v2 verifies the canonical checkpoint and accepts only digest-level attempt diagnostics', async () => {
  const {execution, files} = finalRecovery();
  const read = async name => Buffer.from(new Map(files).get(name));
  const options = {finalRelease: true};
  assert.deepEqual((await readRecoveryArtifacts(execution, read, undefined, options)).map(row => row.path),
    ['README.md', 'recovery/original-checkpoint.json']);
  const missing = structuredClone(execution);
  delete missing.recovery.attempts.retryReportSha256;
  assert.throws(() => recoveryArtifactRows(missing, options), /COMPONENT_RECOVERY_DIAGNOSTIC_DIGESTS/);
  const localLink = structuredClone(execution);
  localLink.recovery.attempts.retryReportPath = 'attempts/retry-report.html';
  assert.throws(() => recoveryArtifactRows(localLink, options), /COMPONENT_RECOVERY_DIAGNOSTIC_DIGESTS/);
  const unproven = structuredClone(execution);
  unproven.recovery.reusedInvocationIds = ['retried'];
  unproven.recovery.executedInvocationIds = ['retained'];
  await assert.rejects(readRecoveryArtifacts(unproven, read, undefined, options), /COMPONENT_RECOVERY_CHECKPOINT_POPULATION/);
  await assert.rejects(readRecoveryArtifacts(execution, async name => name.endsWith('checkpoint.json')
    ? Buffer.from('tampered checkpoint') : read(name), undefined, options), /COMPONENT_RECOVERY_ARTIFACT_HASH/);

  const legacy = structuredClone(execution);
  legacy.recovery.schemaVersion = 1;
  delete legacy.recovery.attempts;
  legacy.recovery.artifacts[1].path = 'attempts/original-checkpoint.json';
  legacy.recovery.artifacts.push({path: 'attempts/retry-report.html', sha256: digest('retry HTML')});
  assert.equal((await readRecoveryArtifacts(legacy, async name => Buffer.from(name.endsWith('checkpoint.json')
    ? files[1][1] : name.endsWith('.html') ? 'retry HTML' : files[0][1]))).length, 3);
  assert.throws(() => recoveryArtifactRows(legacy, options), /COMPONENT_RECOVERY_FINAL_SCHEMA/);
});

test('the publisher keeps final recovery proof and rejects attempt trees in physical, declared and pinned evidence', async t => {
  const f = await fixture(t);
  const {execution, files} = finalRecovery();
  const attempt = recoveryGroup + 'Attempts';
  const retiredReport = attempt + '/retry-report.html';
  await f.prepare([...files.map(([name, bytes]) => [recoveryGroup + name, bytes]),
    [recoveryGroup + 'execution.json', JSON.stringify(execution)]]);
  await fs.mkdir(path.join(f.prepared, attempt));
  await assert.rejects(f.pack(), /RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER/);
  await assert.rejects(loadGithubPublication(f.repository, f.prepared, f.verdictFile), /RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER/);
  await fs.rmdir(path.join(f.prepared, attempt));

  const packed = await f.pack();
  assert.equal(packed.status, 'PASS');
  assert.equal((await loadGithubPublication(f.repository, f.output, f.verdictFile)).identity.manifestSha256, packed.manifestSha256);
  await write(f.candidate, retiredReport, 'pinned intermediate report');
  f.git('add', '.');
  f.git('commit', '-qm', 'Pinned attempt diagnostics');
  await f.prepare();
  await assert.rejects(loadGithubPublication(f.repository, f.prepared, f.verdictFile), /RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER/);
  await f.prepare([[retiredReport, 'declared intermediate report']]);
  await assert.rejects(loadGithubPublication(f.repository, f.prepared, f.verdictFile,
    {allowLegacyArchives: true}), /RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER/);
});
