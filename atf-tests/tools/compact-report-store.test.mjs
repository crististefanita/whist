import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {fileURLToPath} from 'node:url';
import {auditRetainedRelease} from './audit-retained-release.mjs';
import {packPublishedReportStore, packReportStore, publishedReportIndexPath, publishedReportPoolPath,
  restoreReportStore, verifyPublishedReportStore} from './compact-report-store.mjs';
import {openReleaseGitPayload} from './release-git-payload.mjs';
import {digest, inputFingerprint} from './source-input-identity.mjs';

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
  return JSON.parse(execFileSync(process.execPath, [script, action, action.startsWith('pack') ? '--candidate' : '--store',
    input, '--output', output], {encoding: 'utf8', windowsHide: true}));
}

function git(directory, ...args) {
  return execFileSync('git', ['-C', directory, '-c', 'core.autocrlf=false', '-c', 'user.name=ATF test',
    '-c', 'user.email=atf-test@example.invalid', '-c', 'commit.gpgsign=false', ...args],
  {encoding: 'utf8', windowsHide: true}).trim();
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

test('published CLI keeps canonical non-report files and restores compacted reports byte for byte', async t => {
  const f = await fixture(t);
  const packed = cli('pack-published', f.candidate, f.store);
  assert.deepEqual({reports: packed.reports, references: packed.references, uniqueBodies: packed.uniqueBodies},
    {reports: 2, references: 4, uniqueBodies: 2});
  const index = JSON.parse(await fs.readFile(path.join(f.store, publishedReportIndexPath), 'utf8'));
  assert.equal(index.schemaVersion, 1);
  const shared = digest(Buffer.from('Început &amp; final\r\n'));
  assert.equal(index.bodies.filter(entry => entry.sha256 === shared).length, 1);
  assert.deepEqual(index.reports.find(row => row.path === one).references, [shared, shared, null]);
  assert.equal(index.reports.find(row => row.path === two).references[0], shared);
  assert.match(await fs.readFile(path.join(f.store, one), 'utf8'), /href="\.\.\/\.\.\/compact\/compact-report-store\.json"/);
  assert.match(await fs.readFile(path.join(f.store, one), 'utf8'), /restore-published/);
  assert.doesNotMatch(await fs.readFile(path.join(f.store, 'reports/compact/templates', one), 'utf8'), /Început/);
  for (const [file, bytes] of f.content) {
    if (file !== one && file !== two) assert.deepEqual(await fs.readFile(path.join(f.store, file)), bytes, file);
  }
  const verified = await verifyPublishedReportStore(f.store);
  assert.equal(verified.manifestSha256, packed.manifestSha256);
  assert.deepEqual(await verified.read(one), f.content.get(one));
  assert.deepEqual(await verified.read('Whist.apk'), f.content.get('Whist.apk'));
  const restored = cli('restore-published', f.store, f.restored);
  assert.equal(restored.manifestSha256, packed.manifestSha256);
  for (const [file, bytes] of f.content) assert.deepEqual(await fs.readFile(path.join(f.restored, file)), bytes, file);
});

test('component templates share exact theme assets and restore from Brotli', async t => {
  const f = await fixture(t);
  const second = 'reports/component/second/component-report.html';
  const css = '\n.icon { color: red; }\r\n';
  const scriptBody = '\nconst smaller = (a, b) => a < b;\r\n';
  const markup = '<style data-atf-inline="font-awesome.min.css">' + css + '</style>'
    + '<script data-atf-inline="spark-script.js">' + scriptBody + '</script>'
    + '<div class="step">A report step</div>\r\n'.repeat(240);
  for (const [file, contents] of [[one, Buffer.concat([Buffer.from(markup), f.content.get(one)])],
    [second, Buffer.from(markup + body('another result'))]]) {
    f.manifest.integrity.files = f.manifest.integrity.files.filter(row => row.path !== file);
    f.manifest.integrity.files.push({path: file, bytes: contents.length, sha256: digest(contents)});
    f.content.set(file, contents);
    await put(f.candidate, file, contents);
  }
  const manifest = Buffer.from(json(f.manifest));
  f.content.set(manifestName, manifest);
  await put(f.candidate, manifestName, manifest);

  await packPublishedReportStore(f.candidate, f.store);
  const index = JSON.parse(await fs.readFile(path.join(f.store, publishedReportIndexPath), 'utf8'));
  assert.equal(index.schemaVersion, 2);
  const assets = {'font-awesome': digest(css), 'spark-script': digest(scriptBody)};
  for (const file of [one, second]) {
    const report = index.reports.find(row => row.path === file);
    assert.deepEqual(report.assets, assets);
    assert.equal(report.encoding, 'br');
    assert.ok(report.bytes < f.content.get(file).length);
  }
  for (const sha of Object.values(assets)) assert.equal(index.bodies.filter(row => row.sha256 === sha).length, 1);
  assert.equal(index.reports.find(row => row.path === two).encoding, undefined);
  cli('restore-published', f.store, f.restored);
  for (const [file, bytes] of f.content) assert.deepEqual(await fs.readFile(path.join(f.restored, file)), bytes, file);

  const encoded = path.join('reports/compact/templates', one + '.br');
  const damaged = await fs.readFile(path.join(f.store, encoded));
  damaged[0] ^= 0xff;
  await put(f.store, encoded, damaged);
  await assert.rejects(verifyPublishedReportStore(f.store), /COMPACT_TEMPLATE_HASH/);
});

test('publication binds the independently verified manifest and reserves the storage paths', async t => {
  const f = await fixture(t);
  await assert.rejects(packPublishedReportStore(f.candidate, f.store, {expectedManifestSha256: '0'.repeat(64)}),
    /COMPACT_SOURCE_MANIFEST_CHANGED/);
  await noPublication(f, f.store);
  const reserved = 'reports/compact/other.html';
  f.manifest.integrity.files.push({path: reserved, bytes: 1, sha256: digest('X')});
  await put(f.candidate, reserved, 'X');
  await put(f.candidate, manifestName, json(f.manifest));
  await assert.rejects(packPublishedReportStore(f.candidate, f.store), /COMPACT_RESERVED_PATH/);
  await noPublication(f, f.store);
});

test('offline retained audit and Git reader verify compact editions and reject changed physical data', async t => {
  const f = await fixture(t);
  const repository = path.join(f.root, 'repo');
  await fs.mkdir(repository);
  git(repository, 'init', '--quiet');
  git(repository, 'commit', '--quiet', '--allow-empty', '--message', 'source');
  git(repository, 'tag', 'v0.34.0');
  const sourceCommit = git(repository, 'rev-parse', 'HEAD');
  const inputManifest = 'source-inputs.json';
  const sourceHash = digest('source contents');
  const fingerprint = inputFingerprint(new Map([['README.md', sourceHash]]));
  const inputs = json({sourceCommit, fingerprint, files: [{path: 'README.md', sha256: sourceHash}]});
  const apk = f.content.get('Whist.apk');
  Object.assign(f.manifest.release, {artifactKind: 'apk', apkRelativePath: 'Whist.apk', apkBytes: apk.length,
    apkSha256: digest(apk)});
  f.manifest.publication = {state: 'PUBLISHED'};
  f.manifest.source = {sourceCommit, inputManifest, workingTreeFingerprint: fingerprint};
  f.manifest.integrity.files.push({path: inputManifest, bytes: Buffer.byteLength(inputs), sha256: digest(inputs)});
  await put(f.candidate, inputManifest, inputs);
  await put(f.candidate, manifestName, json(f.manifest));
  const prefix = 'artifacts/0.34.0/';
  await put(repository, 'artifacts/index.json', json({schemaVersion: 2, currentVersion: '0.34.0',
    versions: ['0.34.0', '0.33.0']}));
  const store = path.join(repository, prefix);
  await packPublishedReportStore(f.candidate, store, {expectedManifestSha256: digest(json(f.manifest))});
  git(repository, 'add', '.');
  git(repository, 'commit', '--quiet', '--message', 'compact edition');
  const commit = git(repository, 'rev-parse', 'HEAD');
  const read = ref => openReleaseGitPayload(repository, ref, prefix, f.manifest.integrity.files, 'FIXTURE');
  const good = read(commit);
  assert.equal(good.storage, 'COMPACT_REPORTS');
  assert.deepEqual([...good.readMany([two, 'Whist.apk', one])],
    [two, 'Whist.apk', one].map(name => [name, f.content.get(name)]));
  for (const [file, bytes] of f.content) {
    if (file !== manifestName) assert.deepEqual(good.read(file), bytes, file);
  }
  assert.throws(() => good.read('reports/compact/report-bodies.bin'), /FIXTURE_UNDECLARED/);
  const audit = await auditRetainedRelease({repository, reference: commit});
  assert.equal(audit.status, 'PASS');
  assert.equal(audit.sourceCommit, sourceCommit);
  assert.equal(audit.manifestSha256, digest(json(f.manifest)));
  assert.equal(audit.verifiedFiles, f.manifest.integrity.files.length);

  for (const [name, expression, update] of [
    ['locator', /COMPACT_LOCATOR/, () => put(store, one, '<p>forged locator</p>')],
    ['pool', /COMPACT_POOL/, () => put(store, publishedReportPoolPath, 'altered pool')],
    ['index', /FIXTURE_INVENTORY/, () => fs.unlink(path.join(store, publishedReportIndexPath))],
    ['unexpected file', /FIXTURE_INVENTORY/, () => put(store, 'reports/extra.html', '<p>extra</p>')]
  ]) {
    await t.test(name, async () => {
      git(repository, 'checkout', '--quiet', '--detach', commit);
      await update();
      git(repository, 'add', '.');
      git(repository, 'commit', '--quiet', '--message', name);
      assert.throws(() => read(git(repository, 'rev-parse', 'HEAD')), expression);
    });
  }

  await t.test('manifest-sealed but unowned invocation body', async () => {
    git(repository, 'checkout', '--quiet', '--detach', commit);
    await fs.rename(store, path.join(f.root, 'original-compact'));
    const body = Buffer.from('unowned invocation evidence');
    const sha256 = digest(body);
    const orphan = 'reports/component/invocation-bodies/' + sha256;
    await put(f.candidate, orphan, body);
    f.manifest.integrity.files.push({path: orphan, bytes: body.length, sha256});
    await put(f.candidate, manifestName, json(f.manifest));
    await packPublishedReportStore(f.candidate, store);
    git(repository, 'add', '.');
    git(repository, 'commit', '--quiet', '--message', 'orphan invocation evidence');
    const reference = git(repository, 'rev-parse', 'HEAD');
    assert.deepEqual(read(reference).read(orphan), body);
    await assert.rejects(auditRetainedRelease({repository, reference}), /INVOCATION_STORE_ORPHAN_BODY/);
  });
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
