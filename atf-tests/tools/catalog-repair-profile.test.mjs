import assert from 'node:assert/strict';
import test from 'node:test';
import {catalogRepairClosure,catalogRepairDecision,catalogRepairProfilePath,publishedSourceSeal,readCatalogRepairProfile,reviewPublishedMethods} from './catalog-repair-profile.mjs';
import {readRecoveryArtifacts} from './component-recovery-artifacts.mjs';
import {digest} from './source-input-identity.mjs';

test('method review binds the test declaration and observes added and removed inputs before dispatch', () => {
  const owner = 'atf.tests.Fixture';
  const declaration = 'atf-tests/src/test/java/atf/tests/Fixture.java';
  const methodInputs = {[owner]: {isolated: ['fixture.json'], catalog: ['release/**']}};
  const before = new Map([[declaration, '1'], ['fixture.json', '2'], ['release/old.json', '3']]);
  const after = new Map([[declaration, '1'], ['fixture.json', '2'], ['release/new.json', '4']]);
  assert.deepEqual(reviewPublishedMethods(methodInputs, before, after).map(row => row.changed),
    [[], ['release/new.json', 'release/old.json']]);
  after.set(declaration, '5');
  assert.deepEqual(reviewPublishedMethods({[owner]: {isolated: ['fixture.json']}}, before, after)[0].changed, [declaration]);
  assert.throws(() => reviewPublishedMethods({[owner]: {isolated: ['missing.json']}}, before, after), /METHOD_INPUT_MISSING/);
});

test('catalog scope admits only signed inventory bytes and decides observers independently of the checkpoint',()=>{
  const inputs=new Map([['fixture.java','a'.repeat(64)]]);
  const suite='atf.tests.suites.components.AtfDocumentationComponentSuite';
  const owner='atf.tests.Fixture';
  const rules={[owner]:{reuse:'all',affected:['readsCatalog']}};
  const profile={schemaVersion:1,suite,closureSha256:catalogRepairClosure(inputs),rules};
  const bytes=Buffer.from(JSON.stringify(profile));
  inputs.set(catalogRepairProfilePath,digest(bytes));
  const read=readCatalogRepairProfile(bytes,inputs);
  const identity=method=>'[engine:junit-jupiter]/[class:'+owner+']/[method:'+method+'()]';
  assert.equal(catalogRepairDecision(read,{id:identity('fixture'),outcome:'PASS'}),'REUSE_PASS');
  assert.equal(catalogRepairDecision(read,{id:identity('readsCatalog'),outcome:'PASS'}),'RUN_AFFECTED');
  assert.equal(catalogRepairDecision(read,{id:identity('fixture'),outcome:'FAIL'}),'RUN_FAIL');
  assert.throws(()=>readCatalogRepairProfile(Buffer.from(JSON.stringify({...profile,rules:{}})),inputs),/PROFILE_HASH/);
  assert.throws(()=>readCatalogRepairProfile(bytes,new Map([...inputs,['fixture.java','b'.repeat(64)]])),/COMPONENT_CATALOG_REPAIR_PROFILE/);
});

test('a published rotation admits only original evidence and the reviewed invocation decisions',async ()=>{
  const json=value=>Buffer.from(JSON.stringify(value));
  const hash=value=>digest(value);
  const suite='atf.tests.suites.components.AtfDocumentationComponentSuite';
  const owner='atf.tests.Fixture';
  const id=name=>'[engine:junit-jupiter]/[class:'+owner+']/[method:'+name+'()]';
  const invocations=['fixture','readsCatalog','failed'].map(name=>({id:id(name),outcome:name==='failed'?'FAIL':'PASS'}));
  const previous={sourceFingerprint:hash('old source'),releaseFingerprint:hash('old catalog'),includeReleasePayload:true};
  const current={releaseFingerprint:hash('rotated catalog'),includeReleasePayload:true};
  const files=new Map([
    ['README.md',hash('reviewed editorial content')],
    ['fixture.java',hash('reviewed fixture')],
  ]);
  const source={sourceSet:files,provenance:{value:current}};
  const checkpoint=json({suite,sourceContext:previous,invocations});
  const report=Buffer.from('original report');
  const rules={[owner]:{reuse:'all',affected:['readsCatalog']}};
  const seal=json({status:'PASS',schemaVersion:1,collections:[{group:'atf-tests-documentation',invocations:3,
    checkpointSha256:hash(checkpoint),reportSha256:hash(report)}]});
  source.releaseInputs=new Map([['release/0.29.7/reports/component/invocation-originals.json',hash(seal)]]);
  const policy=json({schemaVersion:1,suite,closureSha256:catalogRepairClosure(files),rules,
    publishedRotation:{schemaVersion:1,baselineVersion:'0.29.7',previousSourceSha256:previous.sourceFingerprint,
      previousReleaseSha256:previous.releaseFingerprint,currentReleaseSha256:current.releaseFingerprint,
      currentSourceSeal:publishedSourceSeal(files),checkpointSha256:hash(checkpoint),reportSha256:hash(report),rules}});
  files.set(catalogRepairProfilePath,hash(policy));
  const originalCheckpoint='attempts/original-checkpoint.json';
  const originalReport='attempts/original-report.html';
  const proposal='attempts/source-repair.json';
  const decisions=invocations.map((row,index)=>({id:row.id,decision:['REUSE_PASS','RUN_AFFECTED','RUN_FAIL'][index]}));
  const receipt={schemaVersion:1,kind:'COMPONENT_PUBLISHED_DOCUMENTATION_REUSE',decisions,
    checkpointSha256:hash(checkpoint),reportSha256:hash(report),profileBase64:policy.toString('base64'),
    publishedSealBase64:seal.toString('base64')};
  const artifacts=new Map([
    [originalCheckpoint,checkpoint], [originalReport,report], [proposal,json(receipt)],
    ['README.md',Buffer.from('overview')], ['attempts/retry-report.html',Buffer.from('retry')]
  ]);
  const verify=(reused=[id('fixture')])=>readRecoveryArtifacts({invocations,
    recovery:{schemaVersion:1,originalCheckpointSha256:hash(artifacts.get(originalCheckpoint)),
      artifacts:[...artifacts].map(([path,bytes])=>({path,sha256:hash(bytes)})),
      reusedInvocationIds:reused,executedInvocationIds:invocations.map(row=>row.id).filter(value=>!reused.includes(value))}},
    async path=>artifacts.get(path),source);
  assert.equal((await verify()).length,5);
  await assert.rejects(verify([id('fixture'),id('readsCatalog')]),/SOURCE_REPAIR_DECISIONS/);
  artifacts.set(originalReport,Buffer.from('foreign report'));
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_BINDING/);
  artifacts.set(originalReport,report);
  artifacts.set(proposal,json({...receipt,publishedSealBase64:Buffer.from('{}').toString('base64')}));
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_ORIGINALS/);
  artifacts.set(proposal,json(receipt));
  current.releaseFingerprint=hash('foreign catalog');
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_BINDING/);
  current.releaseFingerprint=hash('rotated catalog');
  files.set('README.md',hash('unreviewed editorial content'));
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_BINDING/);
});
