import assert from 'node:assert/strict';
import test from 'node:test';
import {catalogRepairClosure,catalogRepairDecision,catalogRepairProfilePath,publishedSourceSeal,readCatalogRepairProfile,readPublishedRotation,reviewPublishedMethods} from './catalog-repair-profile.mjs';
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
  const owner='atf.tests.governance.documentation.Fixture';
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

test('a published origin admits the verified governance kit adoption and rejects any other library change',()=>{
  const json=value=>Buffer.from(JSON.stringify(value));
  const row=version=>({path:`lib/atf-governance-kit-1.0.0-g${version}.jar`,sha256:digest(`g${version}`)});
  const [before,after]=[row(19),row(20)];
  const extra={path:'lib/atf-reporting-1.0.0-j34.jar',sha256:digest('reporting')};
  const pom=after.path.replace('.jar','.pom');
  const sourceSet=new Map([[after.path,after.sha256],[pom,digest('pom')]]);
  const suite='atf.tests.suites.components.AtfDocumentationComponentSuite';
  const prior={sourceFingerprint:digest('source'),releaseFingerprint:digest('release'),includeReleasePayload:true,libraries:[before,extra]};
  const current={releaseFingerprint:digest('candidate'),includeReleasePayload:true,libraries:[after,extra]};
  const rules={'atf.tests.Fixture':{reuse:['isolated'],affected:['legend']}};
  const checkpoint={suite,sourceContext:prior,invocations:[{id:'one',outcome:'PASS'}]};
  const checkpointSha256=digest(json(checkpoint)),reportSha256=digest('report');
  const seal=json({status:'PASS',schemaVersion:1,collections:[{group:'atf-tests-documentation',invocations:1,
    checkpointSha256,reportSha256,sourceFingerprint:prior.sourceFingerprint,releaseFingerprint:prior.releaseFingerprint}]});
  const proof=json({schema:'atf.governance.legend-markup.v1',editions:{main:{cases:31},main_RO:{cases:31}},
    package:{jar:after.path,pom,jarSha256:after.sha256,pomSha256:sourceSet.get(pom)}});
  const adoption='artifacts/governance-legend-adoption/verification.json';
  const releaseInputs=new Map([['artifacts/index.json',digest('index')],
    ['artifacts/0.31.0/reports/component/invocation-inherited.json',digest(seal)],[adoption,digest(proof)]]);
  const review={schemaVersion:1,baselineVersion:'0.31.0',originals:'invocation-inherited',previousSourceSha256:prior.sourceFingerprint,
    previousReleaseSha256:prior.releaseFingerprint,currentReleaseSha256:current.releaseFingerprint,
    currentSourceSeal:publishedSourceSeal(sourceSet),checkpointSha256,reportSha256,rules};
  const bytes=json({schemaVersion:1,suite,rules,closureSha256:catalogRepairClosure(sourceSet),publishedRotation:review,
    governanceAdoption:proof.toString('base64')});
  sourceSet.set(catalogRepairProfilePath,digest(bytes));
  const verify=()=>readPublishedRotation(bytes,checkpoint,{sourceSet,releaseInputs,provenance:{value:current}},checkpointSha256,reportSha256,seal);
  assert.deepEqual(verify().rules,rules);
  current.libraries=[after,{...extra,sha256:digest('other Reporting')}];
  assert.throws(verify,/PUBLISHED_LIBRARIES/);
  current.libraries=[after,extra];
  releaseInputs.set(adoption,digest('other receipt'));
  assert.throws(verify,/PUBLISHED_GOVERNANCE_ADOPTION/);
});

test('a Reporting adoption admits sealed consumer evidence and refuses a different package or receipt', () => {
  const json = value => Buffer.from(JSON.stringify(value));
  const version = '0.32.0';
  const base = 'artifacts/' + version + '/reports/';
  const row = build => ({path:'lib/atf-reporting-1.0.0-j' + build + '.jar', sha256:digest('jar' + build)});
  const [before, after] = [row(34), row(35)];
  const pom = after.path.replace('.jar','.pom');
  const sourceSet = new Map([[after.path,after.sha256],[pom,digest('pom')]]);
  const suite = 'atf.tests.suites.components.AtfDocumentationComponentSuite';
  const rules = {'atf.tests.Fixture':{reuse:['isolated'],affected:[]}};
  const prior = {sourceFingerprint:digest('source'),releaseFingerprint:digest('release'),includeReleasePayload:true,libraries:[before]};
  const current = {releaseFingerprint:digest('candidate'),includeReleasePayload:true,libraries:[after]};
  const original = {suite,sourceContext:prior,invocations:[{id:'one',outcome:'PASS'}]};
  const checkpointSha256 = digest(json(original));
  const reportSha256 = digest('report');
  const seal = json({status:'PASS',schemaVersion:1,collections:[{group:'atf-tests-documentation',invocations:1,checkpointSha256,reportSha256}]});
  const control = json({kind:'WHIST_REPORTING_J35_LIVE_INTEGRATION',status:'PASS',sourceCommit:'merge',tests:41,reports:Array(6).fill({})});
  const bridge = json({kind:'WHIST_LIVE_RECONCILIATION',status:'PASS',editions:{en:{target:'merge'}},reporting:{tests:41,
    proofSha256:digest(control),package:{jar:after.path,pom,jarSha256:after.sha256,pomSha256:sourceSet.get(pom)}}});
  const releaseInputs = new Map([['artifacts/index.json',digest('index')],[base+'component/invocation-originals.json',digest(seal)],
    [base+'diagnostics/live-reconciliation.json',digest(bridge)],[base+'diagnostics/reporting-j35/result.json',digest(control)]]);
  const review = {schemaVersion:1,baselineVersion:version,previousSourceSha256:prior.sourceFingerprint,
    previousReleaseSha256:prior.releaseFingerprint,currentReleaseSha256:current.releaseFingerprint,
    currentSourceSeal:publishedSourceSeal(sourceSet),checkpointSha256,reportSha256,rules};
  const bytes = json({schemaVersion:1,suite,rules,closureSha256:catalogRepairClosure(sourceSet),publishedRotation:review,
    reportingAdoption:{bridge:bridge.toString('base64'),control:control.toString('base64')}});
  sourceSet.set(catalogRepairProfilePath,digest(bytes));
  const verify = () => readPublishedRotation(bytes, original, {sourceSet,releaseInputs,provenance:{value:current}},checkpointSha256,reportSha256,seal);
  assert.deepEqual(verify().rules,rules);
  current.libraries = [after,{path:'lib/foreign.jar',sha256:digest('foreign')}];
  assert.throws(verify,/PUBLISHED_LIBRARIES/);
  current.libraries = [after];
  releaseInputs.set(base+'diagnostics/reporting-j35/result.json',digest('another receipt'));
  assert.throws(verify,/PUBLISHED_REPORTING_ADOPTION/);
});

test('a published rotation admits only original evidence and the reviewed invocation decisions',async ()=>{
  const json=value=>Buffer.from(JSON.stringify(value));
  const hash=value=>digest(value);
  const suite='atf.tests.suites.components.AtfDocumentationComponentSuite';
  const owner='atf.tests.Fixture';
  const id=name=>'[engine:junit-jupiter]/[class:'+owner+']/[method:'+name+'()]';
  const invocations=['fixture','readsCatalog','failed'].map(name=>({id:id(name),outcome:name==='failed'?'FAIL':'PASS'}));
  const previous={sourceFingerprint:hash('old source'),releaseFingerprint:hash('old catalog'),includeReleasePayload:true,libraries:[]};
  const current={releaseFingerprint:hash('rotated catalog'),includeReleasePayload:true,libraries:[]};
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
  source.releaseInputs=new Map([['artifacts/index.json',hash('catalog')], ['artifacts/0.29.7/reports/component/invocation-originals.json',hash(seal)]]);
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
  const foundationSuite='atf.tests.suites.AtfComponentSuite';
  const foundationCheckpoint=json({suite:foundationSuite,sourceContext:previous,invocations});
  const foundationSeal=json({status:'PASS',schemaVersion:1,collections:[{group:'atf-tests',invocations:3,
    checkpointSha256:hash(foundationCheckpoint),reportSha256:hash(report)}]});
  const document=JSON.parse(policy);
  document.publishedGroups={'atf-tests':{...document.publishedRotation,suite:foundationSuite,checkpointSha256:hash(foundationCheckpoint)}};
  const foundationPolicy=json(document);
  files.set(catalogRepairProfilePath,hash(foundationPolicy));
  source.releaseInputs.set('artifacts/0.29.7/reports/component/invocation-originals.json',hash(foundationSeal));
  artifacts.set(originalCheckpoint,foundationCheckpoint);
  artifacts.set(proposal,json({...receipt,kind:'COMPONENT_PUBLISHED_GROUP_REUSE',group:'atf-tests',
    checkpointSha256:hash(foundationCheckpoint),profileBase64:foundationPolicy.toString('base64'),
    publishedSealBase64:foundationSeal.toString('base64')}));
  assert.equal((await verify()).length,5);
  artifacts.set(proposal,json({...JSON.parse(artifacts.get(proposal)),group:'atf-tests-android'}));
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_BINDING/);
  artifacts.set(proposal,json({...JSON.parse(artifacts.get(proposal)),group:'atf-tests'}));
  files.set('README.md',hash('unreviewed editorial content'));
  await assert.rejects(verify(),/PUBLISHED_DOCUMENTATION_BINDING/);
  const draftOwner='atf.tests.governance.documentation.Fixture';
  const draftInvocations=invocations.map(row=>({...row,id:row.id.replace('[class:'+owner+']','[class:'+draftOwner+']')}));
  const declaration='atf-tests/src/test/java/'+draftOwner.replaceAll('.','/')+'.java';
  files.set(declaration,hash('corrected test body'));
  const draftBefore=new Map(files).set(declaration,hash('prior test body'));
  const previousInventory=json([...draftBefore].map(([path,sha256])=>({path,sha256})));
  const draftContext={...previous,sourceFingerprint:hash(previousInventory)};
  const draftCheckpoint=json({suite,sourceContext:draftContext,invocations:draftInvocations});
  const draftRules={[draftOwner]:{reuse:'all',affected:['readsCatalog']}};
  document.closureSha256=catalogRepairClosure(files);
  document.draftCorrection={schemaVersion:1,owner:draftOwner,method:'readsCatalog',rules:draftRules,
    previousSourceSha256:draftContext.sourceFingerprint,currentSourceSeal:publishedSourceSeal(files),
    checkpointSha256:hash(draftCheckpoint),reportSha256:hash(report)};
  const draftProfile=json(document);
  files.set(catalogRepairProfilePath,hash(draftProfile));
  current.releaseFingerprint=previous.releaseFingerprint;
  source.sourceFingerprint=hash('corrected candidate');
  artifacts.set(originalCheckpoint,draftCheckpoint);
  const draftReceipt={schemaVersion:1,kind:'COMPONENT_DRAFT_DOCUMENTATION_REUSE',profileBase64:draftProfile.toString('base64'),
    previousSourceSha256:draftContext.sourceFingerprint,currentSourceSha256:source.sourceFingerprint,
    previousInventoryBase64:previousInventory.toString('base64'),
    changes:[declaration,catalogRepairProfilePath].map(path=>({path,previousSha256:draftBefore.get(path),
      currentSha256:files.get(path),scope:'REVIEWED_GOVERNANCE_INPUT'})),
    decisions:decisions.map((row,index)=>({...row,id:draftInvocations[index].id}))};
  artifacts.set(proposal,json(draftReceipt));
  const verifyDraft=(reused=[draftInvocations[0].id])=>readRecoveryArtifacts({invocations:draftInvocations,
    recovery:{schemaVersion:1,originalCheckpointSha256:hash(draftCheckpoint),
      artifacts:[...artifacts].map(([path,bytes])=>({path,sha256:hash(bytes)})),reusedInvocationIds:reused,
      executedInvocationIds:draftInvocations.map(row=>row.id).filter(value=>!reused.includes(value))}},async path=>artifacts.get(path),source);
  assert.equal((await verifyDraft()).length,5);
  await assert.rejects(verifyDraft([draftInvocations[0].id,draftInvocations[1].id]),/SOURCE_REPAIR_DECISIONS/);
  current.releaseFingerprint=hash('foreign catalog');
  await assert.rejects(verifyDraft(),/DRAFT_CORRECTION_BINDING/);
});

test('the release-tools checkpoint binds its own suite and catalog entry', () => {
  const suite = 'atf.tests.suites.components.AtfDocumentationComponentSuite';
  const deliverySuite = 'atf.release.tools.ReleaseToolsComponentSuite';
  const owner = 'atf.release.tools.Fixture';
  const declaration = 'release-tools/src/test/java/atf/release/tools/Fixture.java';
  const input = 'release-tools/src/test/resources/fixture.mjs';
  const invocations = [
    {id:'[engine:junit-jupiter]/[class:'+owner+']/[method:stable()]',outcome:'PASS'},
    {id:'[engine:junit-jupiter]/[class:'+owner+']/[method:recovered()]',outcome:'FAIL'}
  ];
  const prior = {sourceFingerprint:digest('previous'),releaseFingerprint:digest('old release'),libraries:[],includeReleasePayload:true};
  const current = {releaseFingerprint:digest('catalog rotation'),includeReleasePayload:true,libraries:[]};
  const sourceSet = new Map([[declaration,digest('declaration')],[input,digest('input')]]);
  const original = {suite:deliverySuite,sourceContext:prior,invocations};
  const checkpointSha256 = digest(JSON.stringify(original)), reportSha256 = digest('original report');
  const rules = {[owner]:{reuse:['stable','recovered'],affected:[]}};
  const review = {schemaVersion:1,suite:deliverySuite,baselineVersion:'0.33.1',previousSourceSha256:prior.sourceFingerprint,
    previousReleaseSha256:prior.releaseFingerprint,currentReleaseSha256:current.releaseFingerprint,checkpointSha256,
    reportSha256,currentSourceSeal:publishedSourceSeal(sourceSet),rules};
  const profile = Buffer.from(JSON.stringify({schemaVersion:1,suite,rules,closureSha256:catalogRepairClosure(sourceSet),
    publishedGroups:{'release-tools':review}}));
  sourceSet.set(catalogRepairProfilePath,digest(profile));
  const seal = Buffer.from(JSON.stringify({status:'PASS',schemaVersion:1,collections:[
    {group:'release-tools',invocations:2,checkpointSha256,reportSha256}
  ]}));
  const context = {sourceSet,provenance:{value:current},releaseInputs:new Map([
    ['artifacts/index.json',digest('index')],
    ['artifacts/0.33.1/reports/component/invocation-originals.json',digest(seal)]
  ])};
  const read = (checkpoint, group) => readPublishedRotation(profile,checkpoint,context,checkpointSha256,reportSha256,seal,group);
  const admitted = read(original,'release-tools');
  assert.deepEqual(invocations.map(row=>catalogRepairDecision(admitted,row)),['REUSE_PASS','RUN_FAIL']);
  assert.throws(()=>read({...original,suite},'release-tools'),/COMPONENT_PUBLISHED_GROUP/);
  assert.throws(()=>read(original,'atf-tests'),/COMPONENT_PUBLISHED_GROUP/);
  const changed = new Map(sourceSet).set(input,digest('changed fixture'));
  assert.deepEqual(reviewPublishedMethods({[owner]:{stable:[input]}},sourceSet,changed)[0].changed,[input]);
});
