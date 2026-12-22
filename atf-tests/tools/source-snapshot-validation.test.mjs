import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {digest, regularFile, sourceSnapshotFileProblems} from './evaluate-release-rag.mjs';

async function fixture(t) {
  const root = await fs.realpath(await fs.mkdtemp(path.join(os.tmpdir(), 'rag-source-snapshot-')));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  await fs.mkdir(path.join(root, 'nested', 'regular'), {recursive: true});
  return root;
}

test('the exact source bytes are verified and problems stay in manifest order', async t => {
  const root = await fixture(t);
  const relative = 'nested/regular/source.bin';
  const file = path.join(root, relative);
  const bytes = Buffer.alloc(300 * 1024, 71);
  const sha256 = digest(bytes);
  await fs.writeFile(file, bytes);
  assert.deepEqual(await sourceSnapshotFileProblems(root, [{relative, sha256}]), [undefined]);

  bytes[bytes.length - 1] = 72;
  await fs.writeFile(file, bytes);
  await fs.writeFile(path.join(root, 'nested', 'file-as-parent'), 'regular file');
  const checks = [
    {relative, sha256},
    {relative: 'nested/missing.bin', sha256},
    {problem: `Duplicate source-manifest entry: ${relative}`},
    {relative: 'nested/file-as-parent/child.bin', sha256},
    {relative: 'nested/regular', sha256},
    {relative, sha256: digest(bytes)}
  ];
  const problems = await sourceSnapshotFileProblems(root, checks);
  assert.equal(problems[0], `Hash mismatch for ${relative}: manifest=${sha256}, source=${digest(bytes)}`);
  assert.match(problems[1], /^Missing or inaccessible source nested\/missing\.bin: ENOENT:/);
  assert.equal(problems[2], checks[2].problem);
  assert.equal(problems[3], 'Missing or inaccessible source nested/file-as-parent/child.bin: INVALID_FILE:nested/file-as-parent/child.bin');
  assert.equal(problems[4], 'Missing or inaccessible source nested/regular: INVALID_FILE:nested/regular');
  assert.equal(problems[5], undefined);
});

test('a same-root indirect directory is rejected even when its resolved contents match', async t => {
  const root = await fixture(t);
  const ordinary = 'nested/regular/source.txt';
  const indirect = 'nested/link/source.txt';
  const contents = 'same file inside the source root';
  const sha256 = digest(Buffer.from(contents));
  await fs.writeFile(path.join(root, ordinary), contents);
  await fs.symlink(path.join(root, 'nested', 'regular'), path.join(root, 'nested', 'link'),
    process.platform === 'win32' ? 'junction' : 'dir');
  assert.equal(await fs.realpath(path.join(root, indirect)), await fs.realpath(path.join(root, ordinary)));
  await assert.rejects(regularFile(root, indirect), /INVALID_FILE:nested\/link\/source\.txt/);
  const problems = await sourceSnapshotFileProblems(root, [{relative: ordinary, sha256}, {relative: indirect, sha256}]);
  assert.deepEqual(problems, [undefined, 'Missing or inaccessible source nested/link/source.txt: INVALID_FILE:nested/link/source.txt']);
});
