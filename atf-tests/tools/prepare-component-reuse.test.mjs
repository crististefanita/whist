import {runFixtureProcess} from './fixture-process.mjs';
import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import test from 'node:test';
import {atfDependencyPolicyPath, atfOwnershipPath, componentEvidenceScope} from './component-evidence-scope.mjs';
import {componentInputMap, digest, inputFingerprint, matchesPublishedComponent, publishedComponentBindings} from './evaluate-release-rag.mjs';
import {prepareComponentReuse} from './prepare-component-reuse.mjs';

const groups = ['atf-tests', 'whist-lab-app-display'];
const inputManifest = 'source-inputs.json';
const runReceipt = 'source-component-run.json';
const provenanceReceipt = 'source-provenance.json';
const reusePlan = 'component-reuse.json';
const extent = '<html><img src="data:image/png;base64,AA=="></html>';

test('the identified qualification workflow affects framework governance but not product compilation', () => {
  const workflow = '.github/workflows/whist-components.yml';
  const previous = new Map([[workflow, 'a'.repeat(64)]]), current = new Map([[workflow, 'b'.repeat(64)]]);
  const independent = ['atf-validation', 'atf-test-android', 'whist-lab-app-rules', 'whist-lab-app-atf-card-table-ui',
    ...['achievements', 'bidding', 'commands', 'display', 'history'].map(key => 'whist-lab-app-' + key)];
  for (const group of independent) {
    assert.equal(componentEvidenceScope(group, current, previous).decision, 'REUSE', group);
    for (const critical of ['.github/workflows/unknown.yml', 'whist-lab-app/app/src/main/java/Unknown.java']) {
      const result = componentEvidenceScope(group, new Map([...current, [critical, 'c'.repeat(64)]]), previous);
      if (critical.endsWith('Unknown.java') && ['atf-validation', 'atf-test-android', 'whist-lab-app-rules', 'whist-lab-app-atf-card-table-ui'].includes(group)) continue;
      assert.equal(result.decision, 'RUN', group + ': ' + critical);
    }
    assert.equal(componentEvidenceScope(group, new Map([...current, ['pom.xml', 'c'.repeat(64)]]), previous).decision,
      group.startsWith('whist-lab-app-') ? 'REUSE' : 'RUN', group + ': Maven aggregation has separate ownership');
  }
  assert.equal(componentEvidenceScope('atf-tests', current, previous).decision, 'RUN');
  assert.equal(componentEvidenceScope('unknown-group', current, previous).decision, 'RUN');
});

test('Web-only artifacts preserve independent native and API evidence while critical or unknown changes still rerun', () => {
  const changed=new Map([['atf-ui-browser/lib/browser-build.json','a'.repeat(64)],
    ['atf-ui-browser/lib/atf-ui-browser-1.2.3.jar','b'.repeat(64)],['atf-ui-browser/src/main/web/table.css','c'.repeat(64)]]);
  for(const group of ['atf-validation','atf-test-android','whist-lab-app-rules','whist-lab-app-atf-card-table-ui',
    ...['achievements','bidding','commands','display','history'].map(key=>'whist-lab-app-'+key)]) {
    assert.equal(componentEvidenceScope(group,changed,new Map()).decision,'REUSE',group);
    for(const critical of ['lib/atf-reporting-changed.jar','unclassified/input.bin'])
      assert.equal(componentEvidenceScope(group,new Map([...changed,[critical,'d'.repeat(64)]]),new Map()).decision,'RUN',group+': '+critical);
    assert.equal(componentEvidenceScope(group,new Map([...changed,['pom.xml','d'.repeat(64)]]),new Map()).decision,
      group.startsWith('whist-lab-app-') ? 'REUSE' : 'RUN',group+': Maven aggregation has separate ownership');
  }
  assert.equal(componentEvidenceScope('atf-tests',changed,new Map()).decision,'RUN');
  assert.equal(componentEvidenceScope('unregistered-suite',changed,new Map()).decision,'RUN');
  for(const [group,file] of [['atf-validation','atf-validation/src/main/Api.java'],
    ['atf-test-android','atf-test-android/src/main/Transport.java'],
    ['whist-lab-app-atf-card-table-ui','whist-lab-app/atf-card-table-ui/src/main/Widget.java'],
    ['whist-lab-app-display','whist-lab-app/app/src/main/Screen.java']])
    assert.equal(componentEvidenceScope(group,new Map([...changed,[file,'e'.repeat(64)]]),new Map()).decision,'RUN',group);
});
const inputs = [
  {path: 'README.md', sha256: 'a'.repeat(64)},
  {path: 'whist-lab-app/app/src/main/Screen.java', sha256: 'b'.repeat(64)}
];
const componentRun = {kind: 'live-source-components', apkQualification: false};
const writeJson = (root, name, value) => fs.writeFile(path.join(root, name), JSON.stringify(value));
const read = (root, name) => fs.readFile(path.join(root, name));

async function fixture(t, options = {}) {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'whist-component-reuse-test-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const previous = await fs.mkdir(path.join(root, 'previous')).then(() => path.join(root, 'previous'));
  const target = await fs.mkdir(path.join(root, 'target')).then(() => path.join(root, 'target'));
  const previousInputs = options.previous ?? inputs;
  await writeJson(previous, inputManifest, previousInputs);
  await writeJson(target, inputManifest, options.current ?? previousInputs);
  const original = {...componentRun, sourceFingerprint: digest(await read(previous, inputManifest)),
    inputCount: previousInputs.length, inputManifest};
  if (options.release) {
    const rows = [{path: 'artifacts/index.json', sha256: 'd'.repeat(64)}];
    await writeJson(previous, 'release-inputs.json', rows);
    await writeJson(target, 'release-inputs.json', options.release === 'changed'
      ? [...rows, {path: 'artifacts/extra.json', sha256: 'e'.repeat(64)}] : rows);
    original.releaseInputManifest = 'release-inputs.json';
    original.releaseFingerprint = digest(await read(previous, original.releaseInputManifest));
  }
  await writeJson(previous, provenanceReceipt, original);
  const provenanceSha256 = digest(await read(previous, provenanceReceipt));
  const results = [];
  for (const module of options.groups ?? groups) {
    await fs.mkdir(path.join(previous, module));
    const receipt = {...componentRun, tests: 1, outcomes: {PASS: 1}, coverageErrors: [], containerFailures: [],
      provenanceSha256, reportSha256: digest(extent)};
    results.push({module, exitCode: module === options.failed ? 1 : 0, receipt});
    await writeJson(previous, module + '/execution.json', receipt);
    await fs.writeFile(path.join(previous, module, 'component-report.html'), extent);
  }
  await writeJson(previous, runReceipt, {...original, provenanceReceiptSha256: provenanceSha256, sourceStable: true,
    status: options.failed ? 'FAIL' : 'PASS', results});
  return {root, previous, target, provenanceSha256};
}

const fixtureAttempt = 'e1790d60-210c-4c3b-a595-b2e17d3afe42';
const nextAttempt = '847f3a5a-b27b-4e31-b68d-5c096d2d6106';

test('component reuse reads dependency policy and ownership from the pinned candidate', async t => {
  const group = 'atf-tests-provenance';
  const changed = 'atf-tests/tools/controlled-reader.mjs';
  const policy = JSON.stringify({schemaVersion: 2, javaRoots: [], scriptRoots: []});
  const ownership = await fs.readFile(new URL('../../' + atfOwnershipPath, import.meta.url));
  const previousInputs = [
    {path: atfDependencyPolicyPath, sha256: digest(policy)}, {path: atfOwnershipPath, sha256: digest(ownership)},
    {path: changed, sha256: 'a'.repeat(64)}
  ];
  const candidateInputs = [...previousInputs.slice(0, 2), {path: changed, sha256: 'b'.repeat(64)}];
  const {root, previous, target} = await fixture(t, {groups: [group], previous: previousInputs, current: candidateInputs});
  const run = JSON.parse(await read(previous, runReceipt));
  const receipt = run.results[0].receipt;
  receipt.suite = JSON.parse(ownership).collections.find(row => row.group === group).suite;
  receipt.invocations = [{id: 'pinned-dependency-control', outcome: 'PASS'}];
  receipt.junitIdentitySha256 = digest(JSON.stringify(receipt.invocations));
  await writeJson(previous, group + '/execution.json', receipt);
  await writeJson(previous, runReceipt, run);
  const sourceRoot = path.join(root, 'staged');
  await fs.mkdir(path.join(sourceRoot, 'config'), {recursive:true});
  await fs.writeFile(path.join(sourceRoot, atfDependencyPolicyPath), policy);
  await fs.writeFile(path.join(sourceRoot, atfOwnershipPath), Buffer.concat([ownership, Buffer.from('\n')]));

  const [decision] = await prepareComponentReuse(target, previous, [group], {sourceRoot});
  assert.equal(decision.decision, 'RUN', decision.reason);
  const [dependency] = decision.dependencyEvidence;
  assert.equal(dependency.path, changed);
  assert.equal(dependency.reason, 'DEPENDENCY_OWNERSHIP_HASH');
  assert.equal(dependency.status, 'CONSERVATIVE');
  assert.deepEqual((await fs.readdir(target)).sort(), [reusePlan, inputManifest]);
  console.log('The staged policy was read; foreign staged ownership blocked copying original evidence.');
});

async function boundOrigin(t) {
  const group = 'whist-lab-app-display';
  const {previous, target} = await fixture(t, {groups: [group]});
  const provenance = JSON.parse(await read(previous, provenanceReceipt));
  await writeJson(previous, provenanceReceipt, {...provenance, componentReuseAttempt: fixtureAttempt});
  const provenanceSha256 = digest(await read(previous, provenanceReceipt));
  const plan = {schemaVersion: 3, attempt: {id: fixtureAttempt, provenanceSha256}, decisions: [{group, decision: 'RUN'}]};
  await writeJson(previous, reusePlan, plan);
  const run = JSON.parse(await read(previous, runReceipt));
  run.provenanceReceiptSha256 = provenanceSha256;
  run.componentReusePlanSha256 = digest(await read(previous, reusePlan));
  run.reusedGroups = [];
  run.results[0].receipt.provenanceSha256 = provenanceSha256;
  await writeJson(previous, group + '/execution.json', run.results[0].receipt);
  await writeJson(previous, runReceipt, run);
  await writeJson(target, provenanceReceipt, {...provenance, componentReuseAttempt: nextAttempt});
  return {previous, target, group, provenanceSha256, run, plan};
}

test('bound component reuse publishes the new attempt and preserves the original plan bytes', async t => {
  const {previous, target, group, provenanceSha256} = await boundOrigin(t);
  const [decision] = await prepareComponentReuse(target, previous, [group]);
  assert.equal(decision.decision, 'MATCH');
  const produced = JSON.parse(await read(target, reusePlan));
  assert.equal(produced.schemaVersion, 3);
  assert.deepEqual(produced.attempt, {id: nextAttempt, provenanceSha256: digest(await read(target, provenanceReceipt))});
  assert.deepEqual(await read(target, `snapshots/${provenanceSha256}/${reusePlan}`), await read(previous, reusePlan));
  process.stdout.write('Bound reuse retained the original plan bytes and emitted a new attempt.\n');
});

test('bound component reuse refuses changed or foreign plans before copying any reports', async t => {
  const {previous, target, group, run, plan} = await boundOrigin(t);
  await fs.appendFile(path.join(previous, reusePlan), '\n');
  await assert.rejects(prepareComponentReuse(target, previous, [group]), /COMPONENT_REUSE_PLAN_CHECKSUM/);
  await writeJson(previous, reusePlan, {...plan, attempt: {...plan.attempt, id: nextAttempt}});
  await writeJson(previous, runReceipt, {...run, componentReusePlanSha256: digest(await read(previous, reusePlan))});
  await assert.rejects(prepareComponentReuse(target, previous, [group]), /COMPONENT_REUSE_ATTEMPT_BINDING/);
  assert.deepEqual((await fs.readdir(target)).sort(), [inputManifest, provenanceReceipt]);
  process.stdout.write('Changed plan bytes and a newly hashed foreign attempt were rejected before report copying.\n');
});

test('recovery preserves sealed attempt reports and rejects missing, altered or foreign lineage', async t => {
  const group='whist-lab-app-display', observations=[];
  for(const mode of ['valid','changed','missing','duplicate','traversal','population']) {
    const {previous,target}=await fixture(t,{groups:[group]});
    const files={'README.md':'# Recovery\n\n[Original](attempts/original-report.html)\n',
      'attempts/original-report.html':'<html>original rejected attempt</html>',
      'attempts/retry-report.html':'<html>retry observations</html>',
      'attempts/original-checkpoint.json':'{"original":"checkpoint"}'};
    const artifacts=[];
    for(const [file,body] of Object.entries(files)) {
      await fs.mkdir(path.dirname(path.join(previous,group,file)),{recursive:true});
      await fs.writeFile(path.join(previous,group,file),body);artifacts.push({path:file,sha256:digest(body)});
    }
    const receipt=JSON.parse(await read(previous,group+'/execution.json'));
    receipt.invocations=[{id:'controlled-invocation',outcome:'PASS'}];
    receipt.recovery={schemaVersion:1,originalCheckpointSha256:digest(files['attempts/original-checkpoint.json']),reusedInvocationIds:[],executedInvocationIds:['controlled-invocation'],artifacts};
    if(mode==='changed') await fs.appendFile(path.join(previous,group,'attempts/retry-report.html'),'altered');
    if(mode==='missing') await fs.unlink(path.join(previous,group,'attempts/original-report.html'));
    if(mode==='duplicate') artifacts.push({...artifacts[0]});
    if(mode==='traversal') artifacts[0].path='../foreign.html';
    if(mode==='population') receipt.recovery.reusedInvocationIds=['controlled-invocation'];
    await writeJson(previous,group+'/execution.json',receipt);
    const run=JSON.parse(await read(previous,runReceipt));run.results[0].receipt=receipt;await writeJson(previous,runReceipt,run);
    const [decision]=await prepareComponentReuse(target,previous,[group]);
    assert.equal(decision.decision,mode==='valid'?'MATCH':'INVALID',mode);
    if(mode==='valid') for(const [file,body] of Object.entries(files)) assert.equal((await read(target,group+'/'+file)).toString(),body,file);
    else await assert.rejects(fs.access(path.join(target,group)));
    observations.push(mode+': '+decision.decision);
  }
  process.stdout.write('Recovery artifact observations: '+observations.join('; ')+'\n');
});

test('identical inputs preserve the original bytes and a single snapshot across reuse runs', async t => {
  const {root, previous, target, provenanceSha256} = await fixture(t);
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['MATCH', 'MATCH']);
  const snapshots = await fs.readdir(path.join(target, 'snapshots'));
  assert.deepEqual(snapshots, [provenanceSha256]);
  for (const file of [inputManifest, provenanceReceipt, runReceipt]) {
    assert.deepEqual(await read(target, 'snapshots/' + provenanceSha256 + '/' + file), await read(previous, file));
  }
  const next = path.join(root, 'next');
  await fs.mkdir(next);
  await writeJson(next, inputManifest, inputs);
  const chained = await prepareComponentReuse(next, target, groups);
  assert.deepEqual(chained, results);
  for (const group of groups) {
    for (const file of ['execution.json', 'component-report.html']) {
      assert.deepEqual(await read(next, group + '/' + file), await read(previous, group + '/' + file));
    }
  }
});

test('the current published release admits reuse for an exact Android version-only build edit', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'whist-version-reuse-test-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const previous = path.join(root, 'artifacts', '0.22', 'reports', 'component');
  const target = path.join(root, 'next-run');
  const source = path.join(root, 'pinned-source');
  const build = 'whist-lab-app/app/build.gradle';
  const oldText = 'android {\n    versionCode 45\n    versionName "0.22"\n    targetSdk 36\n}\n';
  const candidateText = oldText.replace('versionCode 45', 'versionCode 46').replace('0.22', '0.22.1');
  const documentationEdition = 'config/documentation-editions.json';
  const oldRows = [{path: build, sha256: digest(oldText)},
    {path: documentationEdition, sha256: 'a'.repeat(64)}];
  const currentRows = [{path: build, sha256: digest(candidateText)},
    {path: documentationEdition, sha256: 'b'.repeat(64)}];
  await fs.mkdir(previous, {recursive: true});
  await fs.mkdir(path.join(source, path.dirname(build)), {recursive: true});
  await fs.mkdir(target, {recursive: true});
  await fs.writeFile(path.join(source, build), candidateText);
  await writeJson(previous, inputManifest, oldRows);
  await writeJson(target, inputManifest, currentRows);
  await writeJson(path.join(root, 'artifacts', '0.22'), 'release-validation.json', {
    release: {versionName: '0.22', versionCode: 45}, qualification: {state: 'PASS'}, publication: {state: 'PUBLISHED'}
  });
  const original = {...componentRun, sourceFingerprint: digest(await read(previous, inputManifest)),
    inputCount: oldRows.length, inputManifest};
  await writeJson(previous, provenanceReceipt, original);
  const provenanceSha256 = digest(await read(previous, provenanceReceipt));
  const report = '<html><img src="data:image/png;base64,AA=="></html>';
  const execution = {...componentRun, tests: 1, outcomes: {PASS: 1}, coverageErrors: [], containerFailures: [],
    provenanceSha256, reportSha256: digest(report)};
  await fs.mkdir(path.join(previous, 'whist-lab-app-display'));
  await writeJson(previous, runReceipt, {...original, provenanceReceiptSha256: provenanceSha256, sourceStable: true,
    status: 'PASS', results: [{module: 'whist-lab-app-display', exitCode: 0, receipt: execution}]});
  await writeJson(previous, 'whist-lab-app-display/execution.json', execution);
  await fs.writeFile(path.join(previous, 'whist-lab-app-display/component-report.html'), report);

  const decisions = await prepareComponentReuse(target, previous, ['whist-lab-app-display'], {sourceRoot: source});
  assert.equal(decisions[0].decision, 'REUSE');
  assert.equal(decisions[0].reason, 'RAG_GATE_ONLY');
  assert.deepEqual(decisions[0].alwaysEvaluatedRagChecks, ['DOCUMENTATION_EDITIONS']);
  assert.equal(JSON.parse(await read(target, 'component-reuse.json')).comparison.androidVersionMetadataOnly, true);

  const secondTarget = await fs.mkdir(path.join(root, 'older-origin')).then(() => path.join(root, 'older-origin'));
  const group = 'whist-lab-app-display';
  const olderRows = [{path: build, sha256: digest(oldText.replace('targetSdk 36', 'targetSdk 35'))}, oldRows[1]];
  const older = {...original, sourceFingerprint: digest(JSON.stringify(olderRows))};
  const originId = digest(JSON.stringify(older));
  const origin = path.join(previous, 'snapshots', originId);
  await fs.mkdir(origin, {recursive: true});
  await writeJson(origin, inputManifest, olderRows);
  await writeJson(origin, provenanceReceipt, older);
  const olderExecution = {...execution, provenanceSha256: originId};
  await writeJson(origin, runReceipt, {...older, provenanceReceiptSha256: originId, sourceStable: true,
    status: 'PASS', results: [{module: group, exitCode: 0, receipt: olderExecution}]});
  await writeJson(previous, reusePlan, {schemaVersion: 2, decisions: [{group, componentEvidenceOrigin: originId}]});
  await writeJson(previous, group + '/execution.json', olderExecution);
  await writeJson(secondTarget, inputManifest, currentRows);
  const scoped = await prepareComponentReuse(secondTarget, previous, [group], {sourceRoot: source});
  assert.equal(scoped[0].decision, 'RUN');
  assert.deepEqual(scoped[0].affectedInputs, [build]);
});

test('a later candidate retains an admitted Android receipt from the staged published release', async t => {
  const group = 'whist-lab-app-display', build = 'whist-lab-app/app/build.gradle';
  const baseBuild = 'android {\n    versionCode 45\n    versionName "0.22"\n    targetSdk 36\n}\n';
  const nextBuild = baseBuild.replace('versionCode 45', 'versionCode 46').replace('"0.22"', '"0.22.1"');
  const docs = 'config/documentation-editions.json';
  const oldRows = [{path: build, sha256: digest(baseBuild)}, {path: docs, sha256: 'a'.repeat(64)}];
  const nextRows = [{path: build, sha256: digest(nextBuild)}, {path: docs, sha256: 'b'.repeat(64)}];
  const {root, previous, target} = await fixture(t, {groups: [group], previous: oldRows, current: nextRows});
  const source = path.join(root, 'staged');
  const published = path.join(source, 'artifacts', '0.22');
  await fs.mkdir(path.join(source, path.dirname(build)), {recursive: true});
  await fs.mkdir(path.join(published, 'reports'), {recursive: true});
  await fs.writeFile(path.join(source, build), nextBuild);
  await writeJson(source, 'artifacts/index.json', {schemaVersion: 2, currentVersion: '0.22', versions: ['0.22', '0.21']});
  const sourceCommit = 'a'.repeat(40), input = 'reports/apk-inputs.json';
  const fingerprint = inputFingerprint(componentInputMap(oldRows));
  await writeJson(published, input, {sourceCommit, fingerprint, files: oldRows});
  const originalInputs = await read(published, input);
  await writeJson(published, 'release-validation.json', {
    release: {versionName: '0.22', versionCode: 45},
    qualification: {state: 'PASS'}, publication: {state: 'PUBLISHED'},
    source: {sourceCommit, workingTreeFingerprint: fingerprint, inputManifest: input},
    integrity: {files: [{path: input, sha256: digest(originalInputs), bytes: originalInputs.length}]}
  });
  const first = await prepareComponentReuse(target, previous, [group], {sourceRoot: source});
  assert.equal(first[0].decision, 'REUSE');

  const correctedRows = [nextRows[0], {...nextRows[1], sha256: 'c'.repeat(64)}];
  const continued = await fs.mkdir(path.join(root, 'continued')).then(() => path.join(root, 'continued'));
  await writeJson(continued, inputManifest, correctedRows);
  const resumed = await prepareComponentReuse(continued, target, [group], {sourceRoot: source});
  assert.equal(resumed[0].decision, 'REUSE');
  assert.equal(resumed[0].componentEvidenceOrigin, first[0].componentEvidenceOrigin);
  assert.deepEqual(await read(continued, group + '/execution.json'), await read(previous, group + '/execution.json'));
  assert.deepEqual(await read(continued, group + '/component-report.html'), await read(previous, group + '/component-report.html'));

  await fs.writeFile(path.join(published, input), Buffer.concat([originalInputs, Buffer.from('\n')]));
  const tampered = await fs.mkdir(path.join(root, 'tampered')).then(() => path.join(root, 'tampered'));
  await writeJson(tampered, inputManifest, correctedRows);
  const blocked = await prepareComponentReuse(tampered, target, [group], {sourceRoot: source});
  assert.equal(blocked[0].decision, 'RUN');
  assert.deepEqual(blocked[0].affectedInputs, [build]);
});

test('a later version inherits an archived execution only through its published group binding', () => {
  const group = 'whist-lab-app-display';
  const directory = 'reports/component/' + group + '/';
  const provenance = {sha256: digest('original provenance')};
  const origin = {provenance, sourceFingerprint: digest('original inputs')};
  const execution = {sha256: digest('original execution'), value: {tests: 7}};
  const report = digest('original Extent');
  const snapshot = 'reports/component/snapshots/' + provenance.sha256 + '/';
  const manifest = {publication: {state: 'PUBLISHED'}, qualification: {state: 'PASS', auditedGroups: {
    [group]: {tests: 7, failures: 0, errors: 0, skipped: 0, report: directory + 'component-report.html',
      componentEvidenceOrigin: provenance.sha256}
  }}, integrity: {files: [
    {path: directory + 'component-report.html', sha256: report},
    {path: directory + 'execution.json', sha256: execution.sha256},
    {path: snapshot + 'source-inputs.json', sha256: origin.sourceFingerprint},
    {path: snapshot + 'source-provenance.json', sha256: provenance.sha256}
  ]}};
  const binding = publishedComponentBindings(manifest)[group];
  assert.equal(matchesPublishedComponent(binding, origin, execution, report), true);
  assert.equal(matchesPublishedComponent(binding, {...origin, sourceFingerprint: digest('different inputs')}, execution, report), false);
  assert.equal(matchesPublishedComponent(binding, origin, execution, digest('different report')), false);
  assert.equal(matchesPublishedComponent(binding, origin, {...execution, sha256: digest('different execution')}, report), false);
  manifest.integrity.files.push(manifest.integrity.files[0]);
  assert.equal(publishedComponentBindings(manifest)[group], undefined);
});

test('a build configuration edit cannot borrow the version-only reuse exception', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'whist-nonmetadata-reuse-test-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const previous = path.join(root, 'artifacts', '0.22', 'reports', 'component');
  const target = path.join(root, 'next-run');
  const source = path.join(root, 'pinned-source');
  const build = 'whist-lab-app/app/build.gradle';
  const oldText = 'android {\n    versionCode 45\n    versionName "0.22"\n    targetSdk 36\n}\n';
  const candidateText = oldText.replace('versionCode 45', 'versionCode 46').replace('0.22', '0.22.1')
    .replace('targetSdk 36', 'targetSdk 35');
  const oldRows = [{path: build, sha256: digest(oldText)}];
  const currentRows = [{path: build, sha256: digest(candidateText)}];
  await fs.mkdir(previous, {recursive: true});
  await fs.mkdir(path.join(source, path.dirname(build)), {recursive: true});
  await fs.mkdir(target, {recursive: true});
  await fs.writeFile(path.join(source, build), candidateText);
  await writeJson(previous, inputManifest, oldRows);
  await writeJson(target, inputManifest, currentRows);
  await writeJson(path.join(root, 'artifacts', '0.22'), 'release-validation.json', {
    release: {versionName: '0.22', versionCode: 45}, qualification: {state: 'PASS'}, publication: {state: 'PUBLISHED'}
  });
  const original = {...componentRun, sourceFingerprint: digest(await read(previous, inputManifest)),
    inputCount: oldRows.length, inputManifest};
  await writeJson(previous, provenanceReceipt, original);
  const provenanceSha256 = digest(await read(previous, provenanceReceipt));
  const report = '<html><img src="data:image/png;base64,AA=="></html>';
  const execution = {...componentRun, tests: 1, outcomes: {PASS: 1}, coverageErrors: [], containerFailures: [],
    provenanceSha256, reportSha256: digest(report)};
  await fs.mkdir(path.join(previous, 'whist-lab-app-display'));
  await writeJson(previous, runReceipt, {...original, provenanceReceiptSha256: provenanceSha256, sourceStable: true,
    status: 'PASS', results: [{module: 'whist-lab-app-display', exitCode: 0, receipt: execution}]});
  await writeJson(previous, 'whist-lab-app-display/execution.json', execution);
  await fs.writeFile(path.join(previous, 'whist-lab-app-display/component-report.html'), report);

  const decisions = await prepareComponentReuse(target, previous, ['whist-lab-app-display'], {sourceRoot: source});
  assert.equal(decisions[0].decision, 'RUN');
  assert.equal(JSON.parse(await read(target, 'component-reuse.json')).comparison.androidVersionMetadataOnly, false);
});

test('editorial changes retain the independent suite and schedule the governance selection', async t => {
  const current = [{...inputs[0], sha256: 'c'.repeat(64)}, inputs[1]];
  const {previous, target} = await fixture(t, {current});
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['RUN', 'REUSE']);
  assert.deepEqual(results.map(row => row.affectedInputs), [['README.md'], []]);
  await assert.rejects(fs.stat(path.join(target, groups[0])), {code: 'ENOENT'});
});

test('documentation edition inventory changes use the mandatory RAG check without rerunning Maven groups', async t => {
  const pathName = 'config/documentation-editions.json';
  const previousInputs = [...inputs, {path: pathName, sha256: 'd'.repeat(64)}];
  const currentInputs = [...inputs, {path: pathName, sha256: 'e'.repeat(64)}];
  const {previous, target} = await fixture(t, {previous: previousInputs, current: currentInputs, release: 'same'});
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['REUSE', 'REUSE']);
  assert.deepEqual(results.map(row => row.affectedInputs), [[], []]);
  assert.deepEqual(results.map(row => row.alwaysEvaluatedRagChecks),
    [['DOCUMENTATION_EDITIONS'], ['DOCUMENTATION_EDITIONS']]);
  const plan = JSON.parse(await read(target, 'component-reuse.json'));
  assert.deepEqual(plan.decisions.map(row => row.alwaysEvaluatedRagChecks),
    [['DOCUMENTATION_EDITIONS'], ['DOCUMENTATION_EDITIONS']]);
});

test('only governance requires a matching release inventory for reuse', async t => {
  const {previous, target, provenanceSha256} = await fixture(t, {release: 'changed'});
  const decisions = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(decisions.map(row => row.decision), ['INVALID', 'MATCH']);
  assert.equal(decisions[0].reason, 'GOVERNANCE_RELEASE_SNAPSHOT_CHANGED');
  const original = 'snapshots/' + provenanceSha256 + '/release-inputs.json';
  assert.deepEqual(await read(target, original), await read(previous, 'release-inputs.json'));
});

test('a modified source file within the selection schedules fresh execution', async t => {
  const {previous, target} = await fixture(t, {current: [inputs[0]]});
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['RUN', 'RUN']);
  assert.deepEqual(results.map(row => row.affectedInputs), [[inputs[1].path], [inputs[1].path]]);
});

test('a failed task cannot be reused while a validated sibling can', async t => {
  const {previous, target} = await fixture(t, {failed: groups[0]});
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['INVALID', 'MATCH']);
});

test('a modified Extent or a receipt swapped across runs requires fresh execution', async t => {
  const {previous, target} = await fixture(t);
  await fs.appendFile(path.join(previous, groups[0], 'component-report.html'), '<!-- different -->');
  const file = groups[1] + '/execution.json';
  const receipt = JSON.parse(await read(previous, file));
  await writeJson(previous, file, {...receipt, provenanceSha256: '0'.repeat(64)});
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['INVALID', 'INVALID']);
  await assert.rejects(fs.stat(path.join(target, 'snapshots')), {code: 'ENOENT'});
});

test('a changed provenance document invalidates every linked receipt', async t => {
  const {previous, target} = await fixture(t);
  await fs.appendFile(path.join(previous, provenanceReceipt), '\n');
  const results = await prepareComponentReuse(target, previous, groups);
  assert.deepEqual(results.map(row => row.decision), ['INVALID', 'INVALID']);
});

test('the detached card-table suite can reuse consumer edits and invalidates its own code, resources and audit inputs', () => {
  const group = 'whist-lab-app-atf-card-table-ui';
  const original = new Map([['whist-lab-app/atf-card-table-ui/src/main/AndroidManifest.xml', 'original']]);
  for (const file of ['whist-lab-app/app/build.gradle', 'whist-lab-app/app/src/main/GameScreen.java',
    'whist-lab-app/game-core/src/main/Rules.java', 'config/gradle-app-collections.properties']) {
    const changed = new Map([...original, [file, 'new']]);
    assert.equal(componentEvidenceScope(group, changed, original).decision, 'REUSE', file);
    assert.equal(componentEvidenceScope('whist-lab-app-display', changed, original).decision, 'RUN', file);
  }
  for (const file of ['whist-lab-app/atf-card-table-ui/src/main/AndroidManifest.xml',
    'whist-lab-app/atf-card-table-ui/src/main/res/values/styles.xml',
    'whist-lab-app/atf-card-table-ui/src/test/SeatFactLayoutComponentTest.java',
    'whist-lab-app/test-audit/build.gradle', 'config/gradle-audit-collections.properties',
    'whist-lab-app/gradle/wrapper/gradle-wrapper.properties', 'lib/atf-reporting.jar', 'unknown-input']) {
    const changed = new Map([...original, [file, 'new']]);
    const scope = componentEvidenceScope(group, changed, original);
    assert.equal(scope.decision, 'RUN', file);
    assert.deepEqual(scope.affected, [file]);
  }
});

test('documentation and separate test-harness changes reuse unaffected Gradle game components', () => {
  const baseline = new Map([['whist-lab-app/app/src/main/GameScreen.java', 'unchanged']]);
  const unrelatedChanges = [
    'atf-test-android/src/test/java/atf/android/e2e/release/WhistReleaseBidE2eTest.java',
    'docs/testing/ATF_ReleaseQualification.md', 'artifacts/0.21.2/README.md', 'lib/README.Reporting.md',
    'atf-tests/tools/component-evidence-scope.mjs'
  ];
  for (const file of unrelatedChanges) {
    const changed = new Map([...baseline, [file, 'updated']]);
    for (const group of ['whist-lab-app-achievements', 'whist-lab-app-bidding', 'whist-lab-app-commands',
      'whist-lab-app-display', 'whist-lab-app-history']) {
      const scope = componentEvidenceScope(group, changed, baseline);
      assert.equal(scope.decision, 'REUSE', `${group}: ${file}`);
      assert.deepEqual(scope.affected, [], `${group}: ${file}`);
    }
    if (file.startsWith('atf-tests/'))
      assert.equal(componentEvidenceScope('whist-lab-app-atf-card-table-ui', changed, baseline).decision, 'REUSE');
  }
  const changedTest = new Map([...baseline, [unrelatedChanges[0], 'updated']]);
  assert.equal(componentEvidenceScope('atf-test-android', changedTest, baseline).decision, 'RUN');
  assert.equal(componentEvidenceScope('atf-validation', changedTest, baseline).decision, 'REUSE');
  for (const file of unrelatedChanges.slice(1)) {
    const changed = new Map([...baseline, [file, 'updated']]);
    assert.equal(componentEvidenceScope('atf-validation', changed, baseline).decision, 'REUSE', `atf-validation: ${file}`);
    assert.equal(componentEvidenceScope('atf-test-android', changed, baseline).decision, 'REUSE', `atf-test-android: ${file}`);
  }
  const appChanged = new Map([...changedTest, ['whist-lab-app/app/src/main/GameScreen.java', 'updated']]);
  assert.equal(componentEvidenceScope('whist-lab-app-display', appChanged, baseline).decision, 'RUN');
});

test('the disposable Android profile runner reruns its harness and governance without invalidating game components', () => {
  const baseline = new Map([['whist-lab-app/app/src/main/GameScreen.java', 'unchanged']]);
  const file = 'scripts/Invoke-AtfAndroidDisposableUser.ps1';
  const changed = new Map([...baseline, [file, 'updated']]);
  for (const group of ['whist-lab-app-achievements', 'whist-lab-app-bidding', 'whist-lab-app-commands',
    'whist-lab-app-display', 'whist-lab-app-history', 'whist-lab-app-atf-card-table-ui', 'atf-validation']) {
    const scope = componentEvidenceScope(group, changed, baseline);
    assert.equal(scope.decision, 'REUSE', `${group}: ${file}`);
    assert.deepEqual(scope.affected, [], `${group}: ${file}`);
  }
  assert.equal(componentEvidenceScope('atf-test-android', changed, baseline).decision, 'REUSE');
  for (const owned of ['atf-test-android/src/main/java/atf/android/AdbClient.java','atf-test-android/tools/AndroidDeviceSetup.psm1']) {
    assert.equal(componentEvidenceScope('atf-test-android', new Map([...baseline,[owned,'changed']]), baseline).decision,'RUN');
  }
  assert.equal(componentEvidenceScope('atf-tests', changed, baseline).decision, 'RUN');
});

test('the disposable Android runner imports its command module and records the original install state', async () => {
  const root = process.cwd();
  const runner = await fs.readFile(path.join(root, 'scripts/Invoke-AtfAndroidDisposableUser.ps1'), 'utf8');
  const module = await fs.readFile(path.join(root, 'atf-test-android/tools/AndroidDeviceSetup.psm1'), 'utf8');
  assert.match(runner, /Import-Module\s+\(Join-Path\s+\$PSScriptRoot\s+['"]\.\.\/atf-test-android\/tools\/AndroidDeviceSetup\.psm1['"]\)\s+-Force/);
  assert.match(runner, /Test-PackageInstalled\s+\$originalUser/);
  assert.match(runner, /\$value\s+-split\s+"`r\?`n"/);
  assert.match(runner, /'wm','dismiss-keyguard'/);
  assert.match(runner, /'input','swipe','540','1750','540','500','300'/);
  assert.match(runner, /isStatusBarKeyguard=false/);
  assert.match(runner, /'system','screen_off_timeout','2147483647'/);
  assert.match(runner, /Android relocked the disposable user during APK installation/);
  assert.match(runner, /Invoke-DeviceShell\s+-Arguments\s+@\('pm','install'.*\)\s+-TimeoutSeconds\s+120/);
  assert.match(runner, /originalPackageWasInstalledBefore/);
  assert.match(runner, /originalPackageStatePreserved=\$true/);
  assert.ok(runner.includes("$sourceRoot = [IO.Path]::GetFullPath((Join-Path $PSScriptRoot '..'))"));
  assert.ok(runner.includes("$run.StartsWith($sourceRootPrefix,[StringComparison]::OrdinalIgnoreCase)"));
  assert.ok(runner.includes("RunRoot must stay outside the ATF checkout"));
  assert.ok(runner.includes("$apkFullPath.StartsWith($sourceRootPrefix,[StringComparison]::OrdinalIgnoreCase)"));
  assert.ok(runner.includes("Candidate APK must stay outside the ATF checkout"));
  assert.ok(runner.includes("Invoke-DeviceShell @('rm','-f',$remoteApk) | Out-Null"));
  assert.match(module, /Export-ModuleMember\s+-Function[^\r\n]*Invoke-AtfAdbCommand/);
});

test('the first bound checkpoint can resume before Maven or Gradle dispatches a suite', async t => {
  const group = 'whist-lab-app-display', pending = 'whist-lab-app-bidding';
  const {root, previous, target} = await fixture(t, {release: true, groups: [group]});
  const provenance = JSON.parse(await read(previous, provenanceReceipt));
  await writeJson(target, provenanceReceipt, {...provenance, componentReuseAttempt: nextAttempt});
  const provenanceSha256 = digest(await read(target, provenanceReceipt));
  const planned = await prepareComponentReuse(target, previous, [group, pending]);
  assert.deepEqual(planned.map(row => row.decision), ['MATCH', 'INVALID']);
  const checkpoint = {...provenance, sourceStable: true, status: 'PASS', results: [],
    provenanceReceiptSha256: provenanceSha256, componentReusePlanSha256: digest(await read(target, reusePlan)),
    reusedGroups: [group]};
  await writeJson(target, 'component-checkpoint.json', checkpoint);

  const resumed = await fs.mkdir(path.join(root, 'resumed')).then(() => path.join(root, 'resumed'));
  for (const name of [inputManifest, 'release-inputs.json']) await fs.copyFile(path.join(target, name), path.join(resumed, name));
  const result = await prepareComponentReuse(resumed, target, [group, pending], {resume: true, fallbackRoot: previous});
  assert.deepEqual(result.map(row => row.decision), ['MATCH', 'INVALID']);
  assert.deepEqual(await read(resumed, group + '/component-report.html'), await read(previous, group + '/component-report.html'));
  await assert.rejects(fs.access(path.join(resumed, pending)), {code: 'ENOENT'});
  const runner = await fs.readFile(new URL('../../scripts/run-component-suites.ps1', import.meta.url), 'utf8');
  assert.match(runner, /Save-AtfComponentCheckpoint @\(\)[\s\S]*if \(\$groupsToRun.Count\)/);
});
test('after interruption only the completed successful suites are imported', async t => {
  const {previous, target, provenanceSha256} = await fixture(t, {release: true, failed: groups[1]});
  await fs.rename(path.join(previous, runReceipt), path.join(previous, 'component-checkpoint.json'));
  const selection = [...groups, 'atf-validation'];
  const result = await prepareComponentReuse(target, previous, selection, {resume: true});
  assert.deepEqual(result.map(row => row.decision), ['MATCH', 'INVALID', 'INVALID']);
  assert.deepEqual(await read(target, 'snapshots/' + provenanceSha256 + '/' + runReceipt),
    await read(previous, 'component-checkpoint.json'));
  await assert.rejects(fs.access(path.join(target, groups[1], 'execution.json')));
  await assert.rejects(fs.access(path.join(target, 'atf-validation')));
});

test('resume fills unattempted groups from the release without masking candidate failures or changes', async t => {
  const failed = 'atf-tests', passing = 'atf-validation', unchanged = 'whist-lab-app-display';
  const affected = 'whist-lab-app-bidding', interrupted = 'whist-lab-app-commands';
  const bid = 'whist-lab-app/app/src/main/java/ro/whistlab/app/bidding/BidPolicy.java';
  const current = [...inputs, {path: bid, sha256: digest('new bid policy')}];
  const {previous, target} = await fixture(t, {previous: current, release: true,
    groups: [failed, passing], failed});
  await fs.rename(path.join(previous, runReceipt), path.join(previous, 'component-checkpoint.json'));
  await fs.rename(path.join(previous, failed), path.join(previous, 'missing-original'));
  await fs.mkdir(path.join(previous, interrupted));
  await writeJson(previous, interrupted + '/invocation-checkpoint.json', {populationComplete: false});
  const release = await fixture(t, {release: true, groups: [failed, passing, unchanged, affected, interrupted]});

  const decisions = await prepareComponentReuse(target, previous, [failed, passing, unchanged, affected, interrupted],
    {resume: true, fallbackRoot: release.previous});
  assert.deepEqual(decisions.map(row => [row.decision, row.evidenceSource]), [
    ['INVALID', undefined], ['MATCH', undefined], ['REUSE', 'FALLBACK'], ['RUN', 'FALLBACK'], ['INVALID', undefined]
  ]);
  assert.deepEqual(decisions[3].affectedInputs, [bid]);
  assert.deepEqual(await read(target, unchanged + '/execution.json'), await read(release.previous, unchanged + '/execution.json'));
  assert.deepEqual(await read(target, unchanged + '/component-report.html'), await read(release.previous, unchanged + '/component-report.html'));
  assert.deepEqual(await read(target, 'snapshots/' + release.provenanceSha256 + '/' + provenanceReceipt),
    await read(release.previous, provenanceReceipt));
  assert.deepEqual(await read(target, passing + '/execution.json'), await read(previous, passing + '/execution.json'));
  await assert.rejects(fs.access(path.join(target, failed)), {code: 'ENOENT'});
  await assert.rejects(fs.access(path.join(target, interrupted)), {code: 'ENOENT'});
});

test('a Gradle checkpoint skips the validated task and reruns failed or interrupted siblings', async t => {
  const tasks = ['whist-lab-app-achievements', 'whist-lab-app-commands', 'whist-lab-app-rules'];
  const {previous, target} = await fixture(t, {release: true, groups: tasks, failed: tasks[1]});
  const checkpoint = JSON.parse(await read(previous, runReceipt));
  checkpoint.results = [checkpoint.results[0]];
  checkpoint.status = 'PASS';
  await writeJson(previous, 'component-checkpoint.json', checkpoint);
  await writeJson(previous, 'component-checkpoint.json.writing', {results: null});
  await fs.unlink(path.join(previous, runReceipt));
  const decisions = await prepareComponentReuse(target, previous, tasks, {resume: true});
  assert.deepEqual(decisions.map(row => row.decision), ['MATCH', 'INVALID', 'INVALID']);
  assert.deepEqual(decisions.filter(row => row.decision === 'INVALID').map(row => row.group), tasks.slice(1));
  assert.deepEqual(await read(target, tasks[0] + '/component-report.html'),
    await read(previous, tasks[0] + '/component-report.html'));
});

test('the interrupted run cannot be resumed with changed source or release evidence', async t => {
  const changedSources = [{...inputs[0], sha256: 'c'.repeat(64)}, inputs[1]];
  for (const options of [{release: true, current: changedSources}, {release: 'changed'}]) {
    const {previous, target} = await fixture(t, options);
    await fs.rename(path.join(previous, runReceipt), path.join(previous, 'component-checkpoint.json'));
    await assert.rejects(prepareComponentReuse(target, previous, groups, {resume: true}), /COMPONENT_RESUME_INPUTS_CHANGED/);
    assert.deepEqual((await fs.readdir(target)).sort(), ['release-inputs.json', inputManifest]);
  }
});

test('durable Maven preparation keeps compilation when classpath is interrupted and rejects changed classes', async t => {
  const root = await fs.mkdtemp(path.join(os.tmpdir(), 'whist-component-preparation-'));
  t.after(() => fs.rm(root, {recursive: true, force: true}));
  const script = path.join(root, 'observe.ps1');
  await fs.writeFile(script, [
    'param($Work, $Mode)',
    "$ErrorActionPreference='Stop'",
    '. (Join-Path $env:ATF_TEST_SCRIPTS AtfQualificationSnapshot.ps1)',
    '. (Join-Path $env:ATF_TEST_SCRIPTS AtfComponentResume.ps1)',
    '. (Join-Path $env:ATF_TEST_SCRIPTS AtfComponentMaven.ps1)',
    "$repo=Join-Path $Work 'maven-repository'",
    "$classpath=Join-Path $Work 'component-classpath.txt'",
    "if ($Mode -eq 'seal') {",
    "  New-Item -ItemType Directory -Path $repo,(Join-Path $Work 'project/demo/target/classes') | Out-Null",
    "  [IO.File]::WriteAllText((Join-Path $Work 'project/demo/target/classes/Probe.class'),'verified class')",
    "  Write-AtfComponentJson (Join-Path $Work 'component-maven.json') @{schemaVersion=1;identity='fixture';repo='maven-repository';classpathSha256=$null;buildFingerprint=(Get-AtfComponentMavenFingerprint $Work $repo @('demo'))}",
    "} elseif ($Mode -eq 'classpath') {",
    "  [IO.File]::WriteAllText($classpath,'classpath fixture')",
    "  $receipt=Get-Content (Join-Path $Work 'component-maven.json') -Raw | ConvertFrom-Json",
    "  $receipt.classpathSha256=(Get-FileHash -LiteralPath $classpath).Hash",
    "  Write-AtfComponentJson (Join-Path $Work 'component-maven.json') $receipt",
    '} else {',
    "  $previous=Read-AtfPreparedComponentMaven $Work 'fixture' @('demo')",
    "  if (!$previous) { 'RECOMPILE' } elseif ($previous.classpathReady) { 'REUSE_ALL' } else { 'REBUILD_CLASSPATH' }",
    '}'
  ].join('\n'));
  const run = mode => runFixtureProcess('pwsh', ['-NoProfile', '-NonInteractive', '-File', script, root, mode], {
    encoding: 'utf8', env: {...process.env, ATF_TEST_SCRIPTS: path.resolve(import.meta.dirname, '../../scripts')}
  }).trim();
  run('seal');
  assert.equal(run('resume'), 'REBUILD_CLASSPATH');
  run('classpath');
  assert.equal(run('resume'), 'REUSE_ALL');
  const receiptPath = path.join(root, 'component-maven.json');
  const receipt = JSON.parse(await fs.readFile(receiptPath, 'utf8'));
  await fs.writeFile(path.join(root, 'component-classpath.txt'), 'altered classpath');
  assert.equal(run('resume'), 'REBUILD_CLASSPATH');
  run('classpath');
  const sealedReceipt = JSON.parse(await fs.readFile(receiptPath, 'utf8'));
  for (const changed of [{...receipt, identity: 'foreign-source'}, {...receipt, repo: '../foreign-repository'},
    {...receipt, schemaVersion: 99}]) {
    await fs.writeFile(receiptPath, JSON.stringify(changed));
    assert.equal(run('resume'), 'RECOMPILE');
  }
  await fs.writeFile(receiptPath, '{interrupted receipt');
  assert.equal(run('resume'), 'RECOMPILE');
  await fs.unlink(receiptPath);
  assert.equal(run('resume'), 'RECOMPILE');
  await fs.writeFile(receiptPath, JSON.stringify(sealedReceipt));
  assert.equal(run('resume'), 'REUSE_ALL');
  await fs.writeFile(path.join(root, 'project/demo/target/classes/Probe.class'), 'modified class');
  assert.equal(run('resume'), 'RECOMPILE');
});

test('an editorial continuation carries original AI proof and executes only for AI-owned inputs or a missing original', async t => {
  const ai = 'whist-lab-app-ai', display = 'whist-lab-app-display';
  const owned = [
    'whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/IndependentPlayer.java',
    'scripts/run-component-suites.ps1',
    'whist-lab-app/gradle/component-audit.gradle',
    'lib/atf-reporting-1.0.jar'
  ];
  const catalog = 'config/atf-component-collections.json';
  const catalogHash = digest(await fs.readFile(new URL('../../' + catalog, import.meta.url)));
  const previous = [...inputs, {path: catalog, sha256: catalogHash},
    ...owned.map(file => ({path: file, sha256: 'c'.repeat(64)}))];
  const editorial = previous.map(row => row.path === 'README.md' ? {...row, sha256: 'e'.repeat(64)} : row);
  const {root, previous: origin, target, provenanceSha256} = await fixture(t, {
    groups: [ai, display], previous, current: editorial
  });
  const retained = await prepareComponentReuse(target, origin, [ai, display]);
  assert.deepEqual(retained.map(row => row.decision), ['REUSE', 'REUSE']);
  for (const relative of [ai + '/execution.json', ai + '/component-report.html']) {
    assert.deepEqual(await read(target, relative), await read(origin, relative));
  }
  assert.deepEqual(await read(target, 'snapshots/' + provenanceSha256 + '/' + provenanceReceipt),
    await read(origin, provenanceReceipt));

  const missing = await fs.mkdir(path.join(root, 'missing')).then(() => path.join(root, 'missing'));
  await writeJson(missing, inputManifest, editorial);
  await fs.unlink(path.join(origin, ai, 'execution.json'));
  const decisions = await prepareComponentReuse(missing, origin, [ai, display]);
  assert.deepEqual(decisions.map(row => row.decision), ['INVALID', 'REUSE']);
  assert.equal(decisions[0].reason, 'COMPONENT_ORIGINAL_MISSING:' + ai + '/execution.json');
  assert.deepEqual(await read(missing, display + '/execution.json'), await read(origin, display + '/execution.json'));

  const from = new Map(previous.map(row => [row.path, row.sha256]));
  for (const owner of owned) {
    const next = new Map(from).set(owner, 'f'.repeat(64));
    const selected = componentEvidenceScope(ai, next, from);
    assert.deepEqual(selected.affected, [owner]);
    assert.equal(selected.decision, 'RUN');
  }
});
