import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {fileURLToPath} from 'node:url';
import {invocationStorePath, packInvocationBodyStore, restoreInvocationBodyStore,
  verifyInvocationBodyStore} from './invocation-body-store.mjs';
import {digest} from './source-input-identity.mjs';

const script = fileURLToPath(new URL('./invocation-body-store.mjs', import.meta.url));
const component = 'reports/component/';
const knownReport = component + 'current/component-report.html';
const render = value => Buffer.from(JSON.stringify(value, null, 2) + '\n');
const report = Buffer.from('<html>identical across both invocation owners</html>');
const capture = render({name: 'shared capture body '.repeat(64)});
const hash = digest(capture);

async function put(root, name, bytes) {
  const file = path.join(root, name);
  await fs.mkdir(path.dirname(file), {recursive: true});
  await fs.writeFile(file, bytes);
}

async function members(root, prefix = '') {
  const result = [];
  for (const entry of await fs.readdir(path.join(root, prefix), {withFileTypes: true})) {
    const name = prefix + entry.name;
    if (entry.isDirectory()) result.push(...await members(root, name + '/'));
    else result.push(name);
  }
  return result.sort();
}

async function fixture(t) {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'atf-invocation-store-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const candidate = path.join(root, 'candidate');
  await put(candidate, knownReport, report);
  await put(candidate, 'release-validation.json', render({integrity: {files: [
    {path: knownReport, bytes: report.length, sha256: digest(report)}
  ]}}));
  const sources = {};
  for (const [set, group] of [['originals', 'atf-a'], ['inherited', 'atf-b']]) {
    const directory = path.join(root, set);
    const id = group + '#observation';
    const source = render([{path: 'source', sha256: hash}]);
    const release = render([{path: 'release', sha256: hash}]);
    const context = {sourceFingerprint: digest(source), releaseFingerprint: digest(release), scope: group};
    const provenance = render(context);
    const provenanceSha = digest(provenance);
    const base = set === 'inherited' ? provenanceSha + '/' : '';
    const checkpoint = render({populationComplete: true, provenanceSha256: provenanceSha, sourceContext: context,
      invocations: [{id, captureSha256: hash}]});
    const capturePath = base + group + '/captures/' + digest(id) + '.json';
    const input = {
      [base + 'source-inputs.json']: source,
      [base + 'release-inputs.json']: release,
      [base + 'source-provenance.json']: provenance,
      [base + group + '/source-provenance.json']: provenance,
      [base + group + '/component-report.html']: report,
      [base + group + '/execution.json']: render({group}),
      [base + group + '/invocation-checkpoint.json']: checkpoint,
      [capturePath]: capture
    };
    for (const [file, bytes] of Object.entries(input)) await put(directory, file, bytes);
    const seal = path.join(root, set + '.json');
    await put(root, path.basename(seal), render({schemaVersion: 1, status: 'PASS', files: Object.keys(input).length,
      sourceCommit: 'a'.repeat(40), collections: [{group, invocations: 1, sourceFingerprint: digest(source),
        releaseFingerprint: digest(release), provenanceSha256: provenanceSha, checkpointSha256: digest(checkpoint),
        reportSha256: digest(report)}]}));
    sources[set] = {directory, seal, input, capturePath};
  }
  return {root, candidate, sources, output: path.join(root, 'packed'), restored: path.join(root, 'restored')};
}

async function stage(f) {
  const proof = await packInvocationBodyStore(f);
  for (const file of await members(f.output)) {
    await put(f.candidate, component + file, await fs.readFile(path.join(f.output, file)));
  }
  return proof;
}

async function verify(f, readMany) {
  return verifyInvocationBodyStore({files: await members(f.candidate),
    read: file => fs.readFile(path.join(f.candidate, file)), readMany});
}

async function failsCleanly(f, regex) {
  await assert.rejects(restoreInvocationBodyStore({candidate: f.candidate, output: f.restored}), regex);
  await assert.rejects(fs.lstat(f.restored), {code: 'ENOENT'});
  assert.equal((await fs.readdir(f.root)).some(name => name.startsWith('.invocation-store-')), false);
}

test('normal invocation store shares identical bodies across both sets and reuses the tracked report', async t => {
  const f = await fixture(t);
  const proof = await stage(f);
  assert.deepEqual(proof.sets, ['inherited', 'originals']);
  assert.equal(proof.members, 16);
  assert.equal(proof.reusedMembers, 2);
  const bodies = path.join(f.candidate, component, 'invocation-bodies');
  assert.ok((await fs.stat(path.join(bodies, hash + '.br'))).size < capture.length);
  assert.deepEqual((await members(bodies)).filter(name => name.startsWith(hash)), [hash + '.br']);
  assert.equal((await members(f.output)).some(name => name.endsWith('.tar.gz')), false);
  assert.equal((await verify(f)).members, 16);
  const receipt = JSON.parse(execFileSync(process.execPath, [script, 'restore', '--candidate', f.candidate,
    '--output', f.restored], {encoding: 'utf8', windowsHide: true}));
  assert.equal(receipt.status, 'PASS');
  for (const [set, {input}] of Object.entries(f.sources)) {
    assert.deepEqual(await members(path.join(f.restored, set)), Object.keys(input).sort());
    for (const [file, bytes] of Object.entries(input)) {
      assert.deepEqual(await fs.readFile(path.join(f.restored, set, file)), bytes, file);
    }
  }
  await assert.rejects(restoreInvocationBodyStore({candidate: f.candidate, output: f.restored}), /INVOCATION_STORE_OUTPUT_EXISTS/);
});

test('accepts a legacy dossier through the separate audit path', async t => {
  const f = await fixture(t);
  await put(f.candidate, component + 'invocation-originals.json', render({archive: 'invocation-originals.tar.gz'}));
  await put(f.candidate, component + 'invocation-originals.tar.gz', Buffer.from('legacy bytes'));
  assert.equal(await verify(f), null);
});

test('verifies body locations in one ordered Git batch and rejects incomplete or reordered reads', async t => {
  const f = await fixture(t);
  await stage(f);
  let calls = 0;
  const readMany = names => {
    calls++;
    return Promise.all(names.map(async name => [name, await fs.readFile(path.join(f.candidate, name))]));
  };
  assert.deepEqual(await verify(f, readMany), await verify(f));
  assert.equal(calls, 1);
  await assert.rejects(verify(f, names => readMany(names.slice(1))), /INVOCATION_STORE_READ_INVENTORY/);
  await assert.rejects(verify(f, names => readMany(names.slice(0, -1))), /INVOCATION_STORE_READ_INVENTORY/);
});

test('refuses tampered extraction before publishing a compact store', async t => {
  const f = await fixture(t);
  await put(f.sources.originals.directory, f.sources.originals.capturePath, Buffer.from('different capture'));
  await assert.rejects(packInvocationBodyStore(f), /INVOCATION_STORE_MEMBER_SEAL/);
  await assert.rejects(fs.lstat(f.output), {code: 'ENOENT'});
});

test('refuses changed bodies or ordinary references and never exposes partial restores', async t => {
  const f = await fixture(t);
  await stage(f);
  await put(f.candidate, knownReport, Buffer.from('corrupt body reference'));
  await failsCleanly(f, /INVOCATION_STORE_BODY_HASH/);
  await put(f.candidate, knownReport, report);
  await put(f.candidate, component + 'invocation-bodies/' + hash + '.br', Buffer.from('corrupt stored body'));
  await failsCleanly(f, /INVOCATION_STORE_BODY_ENCODING/);
});

test('refuses injected bodies and competing archive storage', async t => {
  const f = await fixture(t);
  await stage(f);
  const extra = component + 'invocation-bodies/' + hash;
  await put(f.candidate, extra, capture);
  await failsCleanly(f, /INVOCATION_STORE_ORPHAN_BODY/);
  await fs.unlink(path.join(f.candidate, extra));
  await put(f.candidate, component + 'invocation-inherited.tar.gz', Buffer.from('old archive duplicate'));
  await failsCleanly(f, /INVOCATION_STORE_DUPLICATE_ARCHIVE/);
});

test('refuses a missing store and rejects a member path escape even when resealed', async t => {
  const f = await fixture(t);
  await stage(f);
  const indexFile = path.join(f.candidate, invocationStorePath);
  const indexBytes = await fs.readFile(indexFile);
  await fs.unlink(indexFile);
  await failsCleanly(f, /INVOCATION_STORE_ORPHAN_BODY/);
  const index = JSON.parse(indexBytes);
  index.sets.originals[0].path = '../escape';
  const sealName = component + 'invocation-originals.json';
  const seal = JSON.parse(await fs.readFile(path.join(f.candidate, sealName)));
  await put(f.candidate, invocationStorePath, render(index));
  await put(f.candidate, sealName, render({...seal, sha256: digest(render(index.sets.originals))}));
  await failsCleanly(f, /UNSAFE_RELATIVE_PATH/);
});

test('refuses a symlink candidate body and a path inside the input dossier', async t => {
  const f = await fixture(t);
  const target = path.join(f.root, 'outside-reports');
  await put(target, 'component-report.html', report);
  await assert.rejects(packInvocationBodyStore({...f, output: path.join(f.candidate, 'inside')}), /INVOCATION_STORE_OUTPUT_PERIMETER/);
  const localDirectory = path.dirname(path.join(f.candidate, knownReport));
  await fs.unlink(path.join(f.candidate, knownReport));
  await fs.rmdir(localDirectory);
  await fs.symlink(target, localDirectory, 'junction');
  await assert.rejects(packInvocationBodyStore(f), /INVOCATION_STORE_FILE/);
});
