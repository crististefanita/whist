import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {fileURLToPath} from 'node:url';
import {runFixtureProcess} from './fixture-process.mjs';

const repository = fileURLToPath(new URL('../../', import.meta.url));
const codec = path.join(repository, 'atf-tests/tools/compact-report-store.mjs');
const reportPath = 'reports/component/fixture/component-report.html';
const digest = value => createHash('sha256').update(value).digest('hex');

async function fixture(t, version = '0.34.0') {
  const parent = await fs.realpath(os.tmpdir());
  const root = await fs.mkdtemp(path.join(parent, 'compact-rag-launcher-'));
  t.after(async () => {
    const actual = await fs.realpath(root);
    assert.equal(actual, root);
    assert.equal(path.dirname(actual), parent);
    await fs.rm(actual, {recursive: true, force: true});
  });
  const project = path.join(root, 'project');
  const candidate = path.join(root, 'canonical candidate'), store = path.join(root, 'compact candidate');
  const source = path.join(root, 'source'), restore = path.join(root, 'restored candidates');
  const plan = path.join(root, 'release plan.json'), verdict = path.join(root, 'RAG verdict.json');
  const trace = path.join(root, 'gate-trace.jsonl');
  async function write(relative, contents) {
    const file = path.join(project, relative);
    await fs.mkdir(path.dirname(file), {recursive: true});
    await fs.writeFile(file, contents);
  }
  for (const relative of [
    'release-tools/scripts/Invoke-ReleaseRag.ps1',
    'release-tools/scripts/Resolve-ReleaseToolsProject.ps1',
    'scripts/AtfSigningSourcePolicy.ps1'
  ]) {
    await write(relative, await fs.readFile(path.join(repository, relative)));
  }
  await write('pom.xml', '<project/>\n');
  await write('artifacts/index.json', '{}\n');
  await write('release-tools/config/release-platform-rag-policy.json', '{}\n');
  // The renamed fixture project delegates restoration to the actual production codec.
  await write('atf-tests/tools/compact-report-store.mjs', [
    "import {spawnSync} from 'node:child_process';",
    "const child = spawnSync(process.execPath, [" + JSON.stringify(codec) + ", ...process.argv.slice(2)], {stdio:'inherit'});",
    "if (child.error) throw child.error;",
    "process.exitCode = child.status ?? 1;"
  ].join('\n'));
  await write('release-tools/scripts/Invoke-ReleaseToolsJavaGate.ps1', [
    'function Invoke-ReleaseToolsJavaGate([string]$Root, [string[]]$Arguments, [string]$Maven) {',
    "  $folder = if ($Arguments[0] -ceq 'verify-evidence') { $Arguments[1] } else { $Arguments[2] }",
    "  $manifest = (Get-FileHash -LiteralPath (Join-Path $folder 'release-validation.json')).Hash.ToLowerInvariant()",
    "  $report = (Get-FileHash -LiteralPath (Join-Path $folder '" + reportPath + "')).Hash.ToLowerInvariant()",
    "  Add-Content -LiteralPath $env:ATF_COMPACT_RAG_TRACE -Encoding utf8 -Value ([ordered]@{gate=$Arguments[0];candidate=$folder;manifest=$manifest;report=$report} | ConvertTo-Json -Compress)",
    '}'
  ].join('\n'));
  await write('atf-tests/tools/evaluate-release-rag.mjs', [
    "import {appendFileSync,readFileSync,writeFileSync} from 'node:fs';",
    "import {createHash} from 'node:crypto';",
    "import path from 'node:path';",
    "const argument = name => process.argv[process.argv.indexOf(name) + 1];",
    "const candidate = argument('--candidate-dir');",
    "const digest = name => createHash('sha256').update(readFileSync(path.join(candidate,name))).digest('hex');",
    "appendFileSync(process.env.ATF_COMPACT_RAG_TRACE, JSON.stringify({gate:'evaluate',candidate,manifest:digest('release-validation.json'),report:digest(" + JSON.stringify(reportPath) + ")})+'\\n');",
    "writeFileSync(argument('--output'), '{}\\n');"
  ].join('\n'));
  const body = JSON.stringify({result: 'verified original bytes '.repeat(20)});
  const occurrence = '<pre class="json-code atf-observation-body" tabindex="0">' + body + '</pre>';
  const theme = '<style data-atf-inline="font-awesome.min.css">.icon { color: red; }</style>';
  const rows = '<div class="step">A report step</div>\r\n'.repeat(160);
  const report = Buffer.from('<html><head>' + theme + '</head><body>\r\n' + rows
    + occurrence.repeat(3) + '\r\n</body></html>\r\n');
  const manifest = Buffer.from(JSON.stringify({release: {versionName: version}, integrity: {
    schemaVersion: 1, kind: 'OBSERVED_PAYLOAD_HASHES', files: [{path: reportPath, bytes: report.length, sha256: digest(report)}]
  }}) + '\r\n');
  await fs.mkdir(path.dirname(path.join(candidate, reportPath)), {recursive: true});
  await fs.writeFile(path.join(candidate, reportPath), report);
  await fs.writeFile(path.join(candidate, 'release-validation.json'), manifest);
  for (const folder of [source, restore]) await fs.mkdir(folder);
  await fs.writeFile(plan, '{}\n');
  const launcher = path.join(project, 'release-tools/scripts/Invoke-ReleaseRag.ps1');
  return {
    project, candidate, store, restore, verdict, report, manifest, version,
    pack(mode = 'pack') {
      runFixtureProcess(process.execPath, [codec, mode, '--candidate', candidate, '--output', store], {fixture: 'compact-rag-launcher-pack'});
    },
    run(input, flags = []) {
      return runFixtureProcess('pwsh', ['-NoProfile', '-File', launcher, '-ProjectRoot', project,
        '-CandidateDirectory', input, '-SourceDirectory', source, '-PlanFile', plan, '-VerdictFile', verdict, ...flags],
      {fixture: 'compact-rag-launcher', env: {...process.env, ATF_COMPACT_RAG_TRACE: trace}});
    },
    async observed() {
      const bytes = await fs.readFile(trace, 'utf8').catch(error => {
        if (error.code === 'ENOENT') return '';
        throw error;
      });
      return bytes.trim().split(/\r?\n/).filter(Boolean).map(line => JSON.parse(line));
    }
  };
}

function expectedGates(candidate, report, manifest) {
  return ['verify-evidence', 'evaluate', 'verify-rag'].map(gate =>
    ({gate, candidate, manifest: digest(manifest), report: digest(report)}));
}

for (const mode of ['pack', 'pack-published']) {
  test('the RAG launcher restores the same versioned candidate for all gates (' + mode + ')', async t => {
    const data = await fixture(t);
    data.pack(mode);
    const result = JSON.parse(data.run(data.store, ['-RestoreRoot', data.restore]));
    assert.equal(result.kind, 'ATF_COMPACT_REPORT_RESTORE');
    assert.equal(path.basename(result.output), data.version);
    const run = path.dirname(result.output);
    assert.equal(path.dirname(run), data.restore);
    assert.match(path.basename(run), /^rag-candidate-[a-f0-9]{32}$/u);
    assert.notEqual(result.output, data.store);
    assert.equal(result.manifestSha256, digest(data.manifest));
    assert.deepEqual(JSON.parse(await fs.readFile(result.output + '.restore.json', 'utf8')), result);
    assert.deepEqual(await fs.readFile(path.join(result.output, 'release-validation.json')), data.manifest);
    assert.deepEqual(await fs.readFile(path.join(result.output, reportPath)), data.report);
    assert.deepEqual(await data.observed(), expectedGates(result.output, data.report, data.manifest));
  });
}

test('an unsafe manifest version cannot become a restore path', async t => {
  const data = await fixture(t, '../outside');
  data.pack();
  assert.throws(() => data.run(data.store, ['-RestoreRoot', data.restore]),
    error => /RAG_REPORT_RESTORE_VERSION_INVALID/.test(error.stderr));
  assert.deepEqual(await data.observed(), []);
  assert.deepEqual(await fs.readdir(data.restore), []);
  await assert.rejects(fs.stat(data.verdict), {code: 'ENOENT'});
});

test('the legacy RAG flow passes the original candidate to all gates', async t => {
  const data = await fixture(t);
  data.run(data.candidate);
  assert.deepEqual(await data.observed(), expectedGates(data.candidate, data.report, data.manifest));
  assert.deepEqual(await fs.readdir(data.restore), []);
});

test('a tampered compact report store fails before Maven admission or evaluation', async t => {
  const data = await fixture(t);
  data.pack();
  const pool = path.join(data.store, 'report-bodies.bin');
  const bytes = await fs.readFile(pool);
  assert.ok(bytes.length > 0);
  bytes[0] ^= 1;
  await fs.writeFile(pool, bytes);
  assert.throws(() => data.run(data.store, ['-RestoreRoot', data.restore]),
    error => /RAG_REPORT_RESTORE_FAILED/.test(error.stderr));
  assert.deepEqual(await data.observed(), []);
  assert.deepEqual(await fs.readdir(data.restore), []);
  await assert.rejects(fs.stat(data.verdict), {code: 'ENOENT'});
});

test('compact restore staging is refused inside the project', async t => {
  const data = await fixture(t);
  data.pack();
  assert.throws(() => data.run(data.store, ['-RestoreRoot', data.project]),
    error => /RELEASE_TOOLS_OUTPUT_MUST_BE_EXTERNAL/.test(error.stderr));
  assert.deepEqual(await data.observed(), []);
});
