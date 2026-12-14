import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {analyzeAtfDependencies, atfDependencyPolicyPath} from './atf-component-dependencies.mjs';
import {atfCollections} from './atf-component-ownership.mjs';
import {catalogRepairClosure, catalogRepairDecision, catalogRepairProfilePath, publishedSourceSeal,
  readPublishedRotation, reviewPublishedMethods} from './catalog-repair-profile.mjs';
import {componentInputMap, digest} from './source-input-identity.mjs';
import {applyEol} from './git-snapshot-eol.mjs';

const root=path.resolve(fileURLToPath(new URL('../..',import.meta.url)));
const parse=bytes=>JSON.parse(bytes.toString('utf8').replace(/^\uFEFF/,''));
const read=file=>fs.readFileSync(path.join(root,file));
const typed=new Set(['method','test-template','test-template-invocation']);
const inventories=['source-inputs.json','release-inputs.json'];
const originalNames=['invocation-originals','invocation-inherited'];
const adoptionPath='artifacts/governance-legend-adoption/verification.json';
const normalizePolicyPaths=inputs=>Object.fromEntries(Object.entries(inputs??{}).map(([owner,methods])=>
  [owner,Object.fromEntries(Object.entries(methods).map(([method,paths])=>[method,
    [...new Set(paths.map(file=>file.replace(/^release\//,'artifacts/')))]]))]));

function originInventory(dir, expected) {
  return inventories.map((name,index)=>{
    const bytes=fs.readFileSync(path.join(dir,name));
    assert.equal(digest(bytes),expected[index],name);
    return componentInputMap(parse(bytes));
  });
}

function testMethod(id) {
  const found=[...id.matchAll(/\[([^:\]\[]+):([^\]\[]+)\]/gu)];
  const method=found.findLast(segment=>typed.has(segment[1]) && segment[1]!=='test-template-invocation');
  const owner=found.findLast(segment=>segment[1]==='class');
  return owner && method ? {owner:owner[2],method:method[2].split('(')[0]} : null;
}

function originalEvidence(group,baseline,archiveRoot,schema,readRelease) {
  const seal=readRelease('artifacts/'+baseline+'/reports/component/'+schema+'.json');
  const receipt=parse(seal);
  assert.equal(receipt.status,'PASS');
  const row=receipt.collections.find(entry=>entry.group===group);
  if(!row) return null;
  const dir=schema==='invocation-originals'?archiveRoot:path.join(archiveRoot,row.provenanceSha256);
  const load=(name,expected)=>{
    const bytes=fs.readFileSync(path.join(dir,group,name));
    assert.equal(digest(bytes),expected,group+'/'+name);
    return bytes;
  };
  const checkpoint=parse(load('invocation-checkpoint.json',row.checkpointSha256));
  const provenance=parse(load('source-provenance.json',row.provenanceSha256));
  load('component-report.html',row.reportSha256);
  assert.deepEqual(checkpoint.sourceContext,provenance);
  assert.equal(checkpoint.provenanceSha256,row.provenanceSha256);
  assert.equal(checkpoint.populationComplete,true);
  assert.equal(checkpoint.invocations.length,row.invocations);
  assert.equal(checkpoint.containerFailures.length,0);
  return {seal,row,checkpoint,dir,group,schema};
}

function plan([sourceInput,releaseInput,originalRoot,inheritedRoot,output]) {
  assert(sourceInput&&releaseInput&&originalRoot&&inheritedRoot&&output,'Expected source and release inventories, extracted origins and an external output folder');
  const destination=fs.realpathSync(output);
  for(let dir=destination;;dir=path.dirname(dir)){
    if(fs.existsSync(path.join(dir,'.git'))) throw Error('PUBLISHED_REPAIR_OUTPUT_IN_CHECKOUT');
    if(dir===path.dirname(dir)) break;
  }
  const inputs=componentInputMap(parse(fs.readFileSync(sourceInput)));
  const releaseBytes=fs.readFileSync(releaseInput);
  const release=componentInputMap(parse(releaseBytes));
  const readRelease=file=>{
    const bytes=read(file);
    assert.equal(digest(bytes),release.get(file),file);
    return bytes;
  };
  const baseline=parse(readRelease('artifacts/index.json')).currentVersion;
  const adoption=release.has(adoptionPath)?readRelease(adoptionPath):null;
  const profile=parse(read(catalogRepairProfilePath));
  const policy=parse(read(atfDependencyPolicyPath));
  const classes=[...new Set(atfCollections.flatMap(({classes})=>classes))];
  const model=analyzeAtfDependencies(inputs,read,policy,classes.map(name=>({group:name,classes:[name]})));
  const overrides=normalizePolicyPaths(profile.reviewedMethodInputs);
  const after=new Map([...inputs,...release]);
  profile.closureSha256=catalogRepairClosure(inputs);
  profile.publishedGroups={};
  delete profile.publishedRotation;
  delete profile.draftCorrection;
  if(adoption) profile.governanceAdoption=adoption.toString('base64');
  else delete profile.governanceAdoption;
  const selected=new Map();
  for(const collection of atfCollections){
    const {group,suite,classes:declared}=collection;
    const evidence=originalNames.map((name,index)=>originalEvidence(group,baseline,index===0?originalRoot:inheritedRoot,name,readRelease)).find(Boolean);
    if(!evidence) continue;
    const {checkpoint,dir,row,schema}=evidence;
    assert.equal(checkpoint.suite,suite);
    const [oldSource,oldRelease]=originInventory(dir,[row.sourceFingerprint,row.releaseFingerprint]);
    const before=new Map([...oldSource,...oldRelease]);
    const changed=[...new Set([...before.keys(),...after.keys()])].filter(file=>before.get(file)!==after.get(file));
    const normalized=changed.filter(file=>oldSource.has(file)&&inputs.has(file)
      && /\.(?:java|mjs|js|ps1|psm1|json|xml|md|gradle|yml|properties)$/u.test(file)
      && ['LF','CRLF'].some(kind=>digest(applyEol(read(file),{kind}))===oldSource.get(file)));
    for (const file of normalized) before.set(file,after.get(file));
    const diff=changed.filter(file=>!normalized.includes(file)).sort();
    const affected=new Map(declared.map(owner=>[owner,[]]));
    for (const file of diff) for (const {group:owner} of model.explain(file)) affected.get(owner)?.push(file);
    const methodReviews=new Map(reviewPublishedMethods(overrides,before,after).map(row=>[row.owner+'#'+row.method,row.changed]));
    const rules={};
    const reasons={};
    for (const invocation of checkpoint.invocations){
      const identity=testMethod(invocation.id);
      if(!identity) continue;
      const {owner,method}=identity;
      const declaration=declared.find(name=>owner===name||owner.startsWith(name+'$'));
      if(!declaration) continue;
      const key=owner+'#'+method;
      const reviewed=methodReviews.get(key);
      const changes=[...(reviewed??affected.get(declaration))];
      const declarationPath='atf-tests/src/test/java/'+declaration.replaceAll('.','/')+'.java';
      if(diff.includes(declarationPath)&&!changes.includes(declarationPath)) changes.push(declarationPath);
      // These catalog readers inspect package coordinates, even though no JVM imports expose that input.
      if(/(?:PlatformLibraryIntegrity|GovernanceLibraryAdoption|DocumentationDiagramGovernance|DocumentationGovernanceCli)/u.test(declaration)) {
        changes.push(...diff.filter(file=>file.startsWith('lib/atf-governance-kit-')||file===adoptionPath));
      }
      const rule=rules[owner]??={reuse:[],affected:[]};
      const names=changes.length?rule.affected:rule.reuse;
      if(!names.includes(method)) names.push(method);
      reasons[key]=[...new Set(changes)].sort();
    }
    const binding={schemaVersion:1,suite,baselineVersion:baseline,previousSourceSha256:row.sourceFingerprint,
      previousReleaseSha256:row.releaseFingerprint,currentReleaseSha256:digest(releaseBytes),
      currentSourceSeal:publishedSourceSeal(inputs),checkpointSha256:row.checkpointSha256,reportSha256:row.reportSha256,
      originals:schema,rules};
    if(group==='atf-tests-documentation') profile.publishedRotation=binding;
    else profile.publishedGroups[group]=binding;
    selected.set(group,{...evidence,normalized,diff,reasons});
  }
  assert(selected.size,'No release invocation checkpoints matched the current component roster');
  const bytes=Buffer.from(JSON.stringify(profile,null,2)+'\n');
  inputs.set(catalogRepairProfilePath,digest(bytes));
  const groups={};
  for(const [group,{seal,row,checkpoint,normalized,diff,reasons}] of selected){
    const admitted=readPublishedRotation(bytes,checkpoint,{sourceSet:inputs,releaseInputs:release,
      provenance:{value:{includeReleasePayload:true,releaseFingerprint:digest(releaseBytes),
        libraries:[...inputs].filter(([file])=>/^lib\/.*\.jar$/u.test(file)).map(([path,sha256])=>({path,sha256}))}}},
      row.checkpointSha256,row.reportSha256,seal,group==='atf-tests-documentation'?undefined:group);
    const decisions=checkpoint.invocations.map(invocation=>({id:invocation.id,prior:invocation.outcome,
      decision:catalogRepairDecision(admitted,invocation),changed:reasons[testMethod(invocation.id)?.owner+'#'+testMethod(invocation.id)?.method]??[]}));
    const totals={};
    for(const row of decisions) totals[row.decision]=(totals[row.decision]??0)+1;
    groups[group]={totals,decisions,normalized,diff,sourceFingerprint:row.sourceFingerprint,checkpointSha256:row.checkpointSha256};
  }
  fs.writeFileSync(path.join(destination,'atf-catalog-repair-profile.json'),bytes,{flag:'wx'});
  fs.writeFileSync(path.join(destination,'published-invocation-plan.json'),JSON.stringify({baseline,groups},null,2)+'\n',{flag:'wx'});
  console.log(JSON.stringify({baseline,groups:Object.fromEntries(Object.entries(groups).map(([group,row])=>[group,row.totals]))}));
}

if(process.argv[1] && path.resolve(process.argv[1])===fileURLToPath(import.meta.url)) plan(process.argv.slice(2));
