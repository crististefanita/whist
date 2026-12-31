import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import {tmpdir} from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {auditWebArchive} from './audit-web-contrast-archive.mjs';
import {digest} from './source-input-identity.mjs';

const png = Buffer.from(
  'iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+a34QAAAAASUVORK5CYII=', 'base64');

async function createFixture(t, profile = 'scoped-root') {
  const temp = await fs.realpath(tmpdir());
  const root = await fs.mkdtemp(path.join(temp, 'web-archive-audit-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const run = path.join(root, 'run-02');
  await fs.mkdir(run);
  async function original(directory, file, bytes) {
    await fs.writeFile(path.join(directory, file), bytes);
    return {file, bytes: Buffer.byteLength(bytes), sha256: digest(bytes)};
  }
  async function report(file) {
    const {sha256} = await original(run, file, '{}');
    return {path: 'run-02/' + file, sha256};
  }

  const captures = [{
    phase: 'before',
    png: await original(run, 'capture.png', png),
    observation: await original(run, 'observation.json', '{}')
  }];
  const receipt = {
    sourceCommit: 'c'.repeat(40),
    scope: {viewportPx: [1, 1]},
    raw: {
      archive: {kind: 'retained-local-workspace', root, runId: 'run-02', originals: 4},
      browser: await report('result.json'), pixelAudit: await report('pixel-audit.json')
    },
    cases: [{language: 'en', kind: 'follow-suit', captures}]
  };
  if (profile === 'contrast') {
    Object.assign(receipt, {status: 'MEASURED_WITH_GAPS', feedback: 'WEB-16'});
  } else {
    Object.assign(receipt, {status: 'PASS_SCOPED', criterion: 'Desktop evidence'});
    receipt.raw.archive.originals = 6;
    receipt.cases[0].engine = await original(run, 'engine.json', '{}');
    const inRun = profile === 'scoped-run';
    const scenario = await original(inRun ? run : root, 'scenario.json', '{}');
    receipt.raw.scenario = inRun ? scenario : {path: scenario.file, sha256: scenario.sha256};
  }
  const receiptFile = path.join(root, 'receipt.json');
  const save = () => fs.writeFile(receiptFile, JSON.stringify(receipt));
  await save();
  return {root, run, receiptFile, receipt, save, original};
}

test('contrast archive keeps its original outcome fields and measurement status', async t => {
  const {receiptFile} = await createFixture(t, 'contrast');
  const result = await auditWebArchive(receiptFile);
  assert.equal(result.status, 'PASS');
  assert.equal(result.measurementStatus, 'MEASURED_WITH_GAPS');
  assert.equal(result.expectedOriginals, 4);
  assert.equal(result.verifiedOriginals, 4);
  assert.equal(result.verifiedDeclaredSizes, 2);
  assert.equal(result.verifiedPngDimensions, 1);
  assert.equal(result.results.some(row => row.context), false);
});

test('scoped evidence verifies the declared archive-level scenario and identifies originals by case', async t => {
  const {receiptFile, run} = await createFixture(t);
  const result = await auditWebArchive(receiptFile, run);
  assert.equal(result.status, 'PASS');
  assert.equal(result.measurementStatus, 'PASS_SCOPED');
  assert.equal(result.verifiedOriginals, 6);
  assert.equal(result.verifiedDeclaredSizes, 3);
  assert.equal(result.verifiedPngDimensions, 1);
  assert.deepEqual(result.results.find(row => row.file === 'capture.png').context,
    {case: 'en/follow-suit', phase: 'before', role: 'png'});
  assert.deepEqual(result.results.find(row => row.file === 'engine.json').context,
    {case: 'en/follow-suit', role: 'engine'});
});

test('a run-level scenario must come from the supplied run', async t => {
  const {root, run, receiptFile} = await createFixture(t, 'scoped-run');
  const good = await auditWebArchive(receiptFile);
  assert.equal(good.status, 'PASS');
  assert.equal(good.verifiedDeclaredSizes, 4);
  await fs.rename(path.join(run, 'scenario.json'), path.join(root, 'scenario.json'));
  const missing = await auditWebArchive(receiptFile);
  assert.equal(missing.status, 'FAIL');
  assert.deepEqual(missing.results.find(row => row.file === 'scenario.json'),
    {file: 'scenario.json', context: {role: 'scenario'}, status: 'UNAVAILABLE', reason: 'ENOENT'});
});

test('an original with the same name from a neighboring run reports its case and mismatch', async t => {
  const {root, run, receiptFile, original} = await createFixture(t);
  const neighboring = path.join(root, 'run-03');
  await fs.cp(run, neighboring, {recursive: true});
  await original(neighboring, 'observation.json', '{"neighboring":true}');
  await original(neighboring, 'engine.json', '{"neighboring":true}');
  const result = await auditWebArchive(receiptFile, neighboring);
  assert.equal(result.status, 'FAIL');
  assert.equal(result.verifiedOriginals, 4);
  assert.deepEqual(result.results.filter(row => row.status !== 'PASS').map(row => [row.file, row.status, row.context]), [
    ['observation.json', 'HASH_MISMATCH', {case: 'en/follow-suit', phase: 'before', role: 'observation'}],
    ['engine.json', 'HASH_MISMATCH', {case: 'en/follow-suit', role: 'engine'}]
  ]);
});

test('a hash match still requires any declared size and PNG viewport dimensions', async t => {
  const {receipt, receiptFile, save} = await createFixture(t);
  receipt.scope.viewportPx = [2, 1];
  receipt.cases[0].engine.bytes++;
  await save();
  const result = await auditWebArchive(receiptFile);
  assert.deepEqual(result.results.filter(row => row.status !== 'PASS').map(row => [row.file, row.status]), [
    ['capture.png', 'PNG_DIMENSIONS_MISMATCH'], ['engine.json', 'SIZE_MISMATCH']
  ]);
});

test('a receipt cannot choose another file or an ambiguous location for the scenario', async t => {
  const {receipt, receiptFile, save} = await createFixture(t);
  const sha256 = receipt.raw.scenario.sha256;
  for (const scenario of [{path: '../scenario.json', sha256}, {path: 'scenario.json', file: 'scenario.json', sha256}]) {
    receipt.raw.scenario = scenario;
    await save();
    await assert.rejects(auditWebArchive(receiptFile), /INVALID_ARCHIVE_SCENARIO/);
  }
});

test('the inventory rejects a foreign report path, duplicated original, and count mismatch', async t => {
  const {receipt, receiptFile, save} = await createFixture(t);
  receipt.raw.browser.path = 'run-03/result.json';
  await save();
  await assert.rejects(auditWebArchive(receiptFile), /UNEXPECTED_RUN_REPORT:result.json/);
  receipt.raw.browser.path = 'run-02/result.json';
  const engine = receipt.cases[0].engine;
  receipt.cases[0].engine = {...engine, file: 'observation.json'};
  await save();
  await assert.rejects(auditWebArchive(receiptFile), /INPUT_ROW_INVALID:observation.json/);
  receipt.cases[0].engine = engine;
  receipt.raw.archive.originals++;
  await save();
  await assert.rejects(auditWebArchive(receiptFile), /ARCHIVE_COUNT_MISMATCH/);
});
