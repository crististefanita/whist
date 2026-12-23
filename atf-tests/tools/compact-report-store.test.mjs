import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {fileURLToPath} from 'node:url';
import {packReportStore, restoreReportStore} from './compact-report-store.mjs';
import {digest} from './source-input-identity.mjs';

const script = fileURLToPath(new URL('./compact-report-store.mjs', import.meta.url));
const indexName = 'compact-report-store.json';
const poolName = 'report-bodies.bin';
const manifestName = 'release-validation.json';
const body = value => '<pre class="json-code atf-observation-body" tabindex="0">' + value + '</pre>';
const one = 'reports/component/one/component-report.html';
const two = 'reports/e2e/two/report.html';
const json = value => JSON.stringify(value, null, 2) + '\n';

async function put(root, file, contents) {
  const target = path.join(root, file);
  await fs.mkdir(path.dirname(target), {recursive: true});
  await fs.writeFile(target, contents);
}

async function fixture(t) {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'atf-compact-report-test-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const candidate = path.join(root, 'candidate');
  const repeated = 'Început &amp; final\r\n';
  const content = new Map([
    [one, Buffer.from('<!doctype html>\r\n' + body(repeated) + body(repeated) + body('<b>formatted</b>'))],
    [two, Buffer.from('<!doctype html>\n' + body(repeated) + body('unique &lt; text') + body(''))],
    ['reports/summary.html', Buffer.from('<b>no observation bodies</b>')],
    ['README.md', Buffer.from('# Release\r\n')],
    ['outside.html', Buffer.from(body(repeated))],
    ['Whist.apk', Buffer.from([0, 0x80, 0xff])]
  ]);
  const manifest = {release: {versionName: '0.34.0'}, integrity: {schemaVersion: 1, kind: 'OBSERVED_PAYLOAD_HASHES',
    files: [...content].map(([file, bytes]) => ({path: file, bytes: bytes.length, sha256: digest(bytes)}))}};
  content.set(manifestName, Buffer.from(json(manifest)));
  for (const [file, contents] of content) await put(candidate, file, contents);
  return {root, candidate, content, manifest, store: path.join(root, 'store'), restored: path.join(root, 'restored')};
}

async function readIndex(store) {
  return JSON.parse(await fs.readFile(path.join(store, indexName), 'utf8'));
}

async function indexEdit(store, edit) {
  const index = await readIndex(store);
  await edit(index);
  await put(store, indexName, json(index));
}

async function noPublication(f, destination = f.restored) {
  await assert.rejects(fs.lstat(destination), {code: 'ENOENT'});
  assert.equal((await fs.readdir(f.root)).some(name => name.startsWith('.compact-report-')), false);
}

function cli(action, input, output) {
  return JSON.parse(execFileSync(process.execPath, [script, action, action === 'pack' ? '--candidate' : '--store',
    input, '--output', output], {encoding: 'utf8', windowsHide: true}));
}

test('normal CLI pools the same SHA across reports and restores the exact complete payload', async t => {
  const f = await fixture(t);
  const original = path.join(f.root, 'outside-hardlink-source');
  await fs.rename(path.join(f.candidate, 'outside.html'), original);
  await fs.link(original, path.join(f.candidate, 'outside.html'));
  await fs.mkdir(path.join(f.candidate, 'reports', 'empty'));
  const packed = cli('pack', f.candidate, f.store);
  assert.deepEqual({reports: packed.reports, references: packed.references, uniqueBodies: packed.uniqueBodies},
    {reports: 3, references: 4, uniqueBodies: 2});
  assert.equal(packed.status, 'PASS');
  assert.equal(packed.canonicalFiles, f.manifest.integrity.files.length);
  assert.equal(packed.manifestSha256, digest(f.content.get(manifestName)));
  const index = await readIndex(f.store);
  const shared = digest(Buffer.from('Început &amp; final\r\n'));
  assert.equal(index.bodies.filter(entry => entry.sha256 === shared).length, 1);
  assert.deepEqual(index.reports.find(row => row.path === one).references, [shared, shared, null]);
  assert.equal(index.reports.find(row => row.path === two).references[0], shared);
  assert.equal(packed.pooledBytes, Buffer.byteLength('Început &amp; final\r\nunique &lt; text'));
  assert.equal((await fs.readFile(path.join(f.store, 'payload', one), 'utf8')).includes('Început'), false);
  assert.deepEqual(await fs.readFile(path.join(f.store, 'payload', 'outside.html')), f.content.get('outside.html'));

  const restored = cli('restore', f.store, f.restored);
  assert.equal(restored.kind, 'ATF_COMPACT_REPORT_RESTORE');
  assert.equal(restored.manifestSha256, packed.manifestSha256);
  assert.equal(restored.status, 'PASS');
  for (const [file, bytes] of f.content) {
    assert.deepEqual(await fs.readFile(path.join(f.restored, file)), bytes, file);
    assert.deepEqual(await fs.readFile(path.join(f.candidate, file)), bytes, file);
  }
  await assert.rejects(restoreReportStore(f.store, f.restored), /COMPACT_OUTPUT_EXISTS/);
  await assert.rejects(packReportStore(f.candidate, path.join(f.candidate, 'store')), /COMPACT_OUTPUT_PERIMETER/);
});

test('rejects a changed, incomplete, unlisted, aliased or symbolic source before publication', async t => {
  await t.test('changed source digest', async t => {
    const f = await fixture(t);
    await put(f.candidate, one, 'mutated');
    await assert.rejects(packReportStore(f.candidate, f.store), /COMPACT_SOURCE_HASH/);
    await noPublication(f, f.store);
  });
  await t.test('manifest-declared file is absent', async t => {
    const f = await fixture(t);
    await fs.unlink(path.join(f.candidate, two));
    await assert.rejects(packReportStore(f.candidate, f.store), /COMPACT_MISSING_FILE/);
    await noPublication(f, f.store);
  });
  await t.test('unlisted file is present', async t => {
    const f = await fixture(t);
    await put(f.candidate, 'unexpected.html', 'unlisted');
    await assert.rejects(packReportStore(f.candidate, f.store), /COMPACT_UNEXPECTED_FILE/);
    await noPublication(f, f.store);
  });
  await t.test('an intermediate segment is a portable case alias', async t => {
    const f = await fixture(t);
    f.manifest.integrity.files[0].path = 'Reports/component/one/component-report.html';
    await put(f.candidate, manifestName, json(f.manifest));
    await assert.rejects(packReportStore(f.candidate, f.store), /COMPACT_PATH_ALIAS/);
    await noPublication(f, f.store);
  });
  await t.test('relative alias attempts to escape the output', async t => {
    const f = await fixture(t);
    f.manifest.integrity.files[0].path = 'reports/../outside.html';
    await put(f.candidate, manifestName, json(f.manifest));
    await assert.rejects(packReportStore(f.candidate, f.store), /UNSAFE_RELATIVE_PATH/);
    await noPublication(f, f.store);
  });
  await t.test('a symbolic directory is refused', async t => {
    const f = await fixture(t);
    await fs.symlink(path.join(f.candidate, 'reports'), path.join(f.candidate, 'link'),
      process.platform === 'win32' ? 'junction' : 'dir');
    await assert.rejects(packReportStore(f.candidate, f.store), /COMPACT_(UNEXPECTED_FILE|DIRECTORY)/);
    await noPublication(f, f.store);
  });
});

test('refuses incomplete or forged stores without exposing a partial restored directory', async t => {
  const cases = [
    ['unlisted store entry', /COMPACT_UNEXPECTED_FILE/, f => put(f.store, 'extra', 'unlisted')],
    ['missing report template', /COMPACT_MISSING_FILE/, f => fs.unlink(path.join(f.store, 'payload', one))],
    ['duplicated JSON key', /COMPACT_INDEX_FORMAT/, async f => {
      const file = path.join(f.store, indexName);
      const original = await fs.readFile(file, 'utf8');
      await fs.writeFile(file, original.replace('"schemaVersion": 1,', '"schemaVersion": 1,\n  "schemaVersion": 1,'));
    }],
    ['replaced manifest', /COMPACT_INDEX/, f => put(f.store, manifestName, JSON.stringify(f.manifest))],
    ['pool digest', /COMPACT_POOL/, async f => {
      const file = path.join(f.store, poolName), original = await fs.readFile(file);
      original[0] ^= 1;
      await fs.writeFile(file, original);
    }],
    ['duplicate SHA row', /COMPACT_BODY_INDEX/, f => indexEdit(f.store, index => index.bodies.push(index.bodies[0]))],
    ['overlapping span', /COMPACT_BODY_INDEX/, f => indexEdit(f.store, index => { index.bodies[1].offset -= 1; })],
    ['span with trailing data', /COMPACT_POOL_LAYOUT/, async f => {
      const pool = Buffer.concat([await fs.readFile(path.join(f.store, poolName)), Buffer.from('extra')]);
      await put(f.store, poolName, pool);
      await indexEdit(f.store, index => { index.pooledBytes = pool.length; index.poolSha256 = digest(pool); });
    }],
    ['reference to an unknown body', /COMPACT_BODY_REFERENCE/, f => indexEdit(f.store, index => {
      index.reports[0].references[0] = 'f'.repeat(64);
    })],
    ['extra owner reference', /COMPACT_REFERENCE_COUNT/, f => indexEdit(f.store, index => {
      index.reports[0].references.push(index.bodies[0].sha256);
    })],
    ['correct template hash but mismatched canonical bytes', /COMPACT_CANONICAL_HASH/, async f => {
      const target = path.join(f.store, 'payload', one);
      const physical = (await fs.readFile(target, 'utf8')).replace('doctype html', 'DOCTYPE html');
      await fs.writeFile(target, physical);
      await indexEdit(f.store, index => { index.reports[0].sha256 = digest(physical); });
    }],
    ['valid never referenced body', /COMPACT_ORPHAN_BODY/, async f => {
      const pool = await fs.readFile(path.join(f.store, poolName));
      const extra = Buffer.from('orphan escaped plain text');
      await indexEdit(f.store, async index => {
        const bodies = new Map(index.bodies.map(row => [row.sha256, pool.subarray(row.offset, row.offset + row.bytes)]));
        bodies.set(digest(extra), extra);
        let offset = 0;
        const values = [];
        index.bodies = [...bodies.keys()].sort().map(hash => {
          const value = bodies.get(hash), row = {sha256: hash, offset, bytes: value.length};
          offset += value.length;
          values.push(value);
          return row;
        });
        const changed = Buffer.concat(values);
        index.pooledBytes = changed.length;
        index.poolSha256 = digest(changed);
        await put(f.store, poolName, changed);
      });
    }]
  ];
  for (const [name, code, damage] of cases) await t.test(name, async t => {
    const f = await fixture(t);
    await packReportStore(f.candidate, f.store);
    await damage(f);
    await assert.rejects(restoreReportStore(f.store, f.restored), code);
    await noPublication(f);
  });
});
