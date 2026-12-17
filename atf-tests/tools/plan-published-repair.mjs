import assert from 'node:assert/strict';
import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {buildAtfDependencyModel, atfDependencyPolicyPath} from './atf-component-dependencies.mjs';
import {atfCollections} from './atf-component-ownership.mjs';
import {catalogRepairClosure, catalogRepairDecision, catalogRepairProfilePath, publishedSourceSeal,
  readPublishedRotation, releaseToolsSuite, reviewPublishedMethods} from './catalog-repair-profile.mjs';
import {corpusOwner,reviewCorpusInvocations} from './corpus-invocation-scope.mjs';
import {governanceKitPinOnly} from './component-evidence-scope.mjs';
import {componentInputMap, digest} from './source-input-identity.mjs';
import {applyEol} from './git-snapshot-eol.mjs';

const root=path.resolve(fileURLToPath(new URL('../..',import.meta.url)));
const parse=bytes=>JSON.parse(bytes.toString('utf8').replace(/^\uFEFF/,''));
const read=file=>fs.readFileSync(path.join(root,file));
const typed=new Set(['method','test-template','test-template-invocation']);
const inventories=['source-inputs.json','release-inputs.json'];
const originalNames=['invocation-originals','invocation-inherited'];
const adoptionPath='artifacts/governance-legend-adoption/verification.json';
const rootLocator='atf-tests/src/test/java/atf/tests/governance/support/GovernanceProject.java';
const rootLocatorSha256='fd1727215bbac83624a56ecfe91a3a9045ae612f5b6da31d32f72de8744a8982';
const normalizePolicyPaths=inputs=>Object.fromEntries(Object.entries(inputs??{}).map(([owner,methods])=>
  [owner,Object.fromEntries(Object.entries(methods).map(([method,paths])=>[method,
    [...new Set(paths.map(file=>file.replace(/^release\//,'artifacts/')))]]))]));

function reviewedInputs(profile) {
  const methods=normalizePolicyPaths(profile.reviewedMethodInputs);
  for(const entry of profile.reviewedMethodSets??[]){
    assert(Array.isArray(entry.methods)&&entry.methods.length&&Array.isArray(entry.inputs)&&entry.inputs.length,
      'Reviewed method sets require selectors and inputs');
    const owner=methods[entry.owner]??={};
    for(const method of entry.methods){
      assert(!Object.hasOwn(owner,method),entry.owner+'#'+method+' has two reviews');
      owner[method]=entry.inputs;
    }
  }
  return methods;
}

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

function reviewedOwnerInputs(model,owner,before,after,changed) {
  const legacy=model.closures.get(owner);
  const locator=model.nodes.get(rootLocator);
  const sameLocator=locator && before.get(rootLocator)===after.get(rootLocator)
    && digest(locator.text.replaceAll('\r\n','\n'))===rootLocatorSha256
    && ['pom.xml','config/atf-governance-policy.json'].every(file=>before.has(file)&&after.has(file));
  if(!sameLocator) return changed.filter(file=>model.explain(file).some(row=>row.group===owner));
  const pending=[...legacy.parents].filter(([,parent])=>parent===null).map(([file])=>file);
  const reached=new Set(), patterns=[];
  while(pending.length){
    const file=pending.pop();
    if(reached.has(file)) continue;
    reached.add(file);
    const node=model.nodes.get(file);
    if(!node){
      if(/\.(?:java|m?js|ps1|psm1)$/u.test(file)) return changed.filter(name=>model.explain(name).some(row=>row.group===owner));
      continue;
    }
    patterns.push(...node.patterns);
    const projectMethods=[...node.text.matchAll(/\bGovernanceProject\s*(?:\.|::)\s*([\w$*]+)/gu)].map(match=>match[1]);
    // The reviewed locator checks existence only. Its unused documentation and source readers do not execute.
    const onlyLocates=projectMethods.length>0&&projectMethods.every(name=>name==='locateProjectRoot');
    for (const edge of node.edges) if(edge!==rootLocator||!onlyLocates) pending.push(edge);
  }
  return changed.filter(file=>reached.has(file)||patterns.some(pattern=>pattern.test(file)));
}

function plan([sourceInput,releaseInput,originalRoot,inheritedRoot,output]) {
  assert(sourceInput&&releaseInput&&originalRoot&&inheritedRoot&&output,'Expected source and release inventories, extracted origins and an external output folder');
  const destination=fs.realpathSync(output);
  for(let dir=destination;;dir=path.dirname(dir)){
    if(fs.existsSync(path.join(dir,'.git'))) throw Error('PUBLISHED_REPAIR_OUTPUT_IN_CHECKOUT');
    if(dir===path.dirname(dir)) break;
  }
  const inputs=componentInputMap(parse(fs.readFileSync(sourceInput)));
  const pinnedPolicy=read(atfDependencyPolicyPath);
  assert.equal(digest(pinnedPolicy),inputs.get(atfDependencyPolicyPath),'Dependency policy must match the pinned source');
  const ownership='config/atf-component-collections.json';
  assert.equal(digest(read(ownership)),inputs.get(ownership),'Collection owners must match the pinned source');
  const profile=parse(read(catalogRepairProfilePath));
  const overrides=reviewedInputs(profile);
  const releaseTools={group:'release-tools',suite:releaseToolsSuite,
    classes:Object.keys(overrides).filter(owner=>owner.startsWith('atf.release.tools.'))};
  const collections=[...atfCollections,releaseTools];
  const classes=[...new Set(collections.flatMap(({classes})=>classes))];
  const model=buildAtfDependencyModel(inputs,read,parse(pinnedPolicy),
    [...collections,...classes.map(name=>({group:name,classes:[name]}))]);
  const releaseBytes=fs.readFileSync(releaseInput);
  const release=componentInputMap(parse(releaseBytes));
  const readRelease=file=>{
    const bytes=read(file);
    assert.equal(digest(bytes),release.get(file),file);
    return bytes;
  };
  const baseline=parse(readRelease('artifacts/index.json')).currentVersion;
  const adoption=release.has(adoptionPath)?readRelease(adoptionPath):null;
  const reportingBridge='artifacts/'+baseline+'/reports/diagnostics/live-reconciliation.json';
  const reportingControl='artifacts/'+baseline+'/reports/diagnostics/reporting-j35/result.json';
  const reportingAdoption=release.has(reportingBridge) && release.has(reportingControl)
    ? {bridge:readRelease(reportingBridge).toString('base64'),control:readRelease(reportingControl).toString('base64')}
    : null;
  const after=new Map([...inputs,...release]);
  profile.closureSha256=catalogRepairClosure(inputs);
  profile.publishedGroups={};
  delete profile.publishedRotation;
  delete profile.draftCorrection;
  if(adoption) profile.governanceAdoption=adoption.toString('base64');
  else delete profile.governanceAdoption;
  if(reportingAdoption) profile.reportingAdoption=reportingAdoption;
  else delete profile.reportingAdoption;
  const selected=new Map();
  for(const collection of collections){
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
    const reportingChanged=diff.includes('lib/atf-reporting-1.0.0-j34.jar')
      && diff.includes('lib/atf-reporting-1.0.0-j35.jar');
    const affected=group==='release-tools'?new Map()
      : new Map(declared.map(owner=>[owner,reviewedOwnerInputs(model,owner,before,after,diff)]));
    const methodReviews=new Map(reviewPublishedMethods(overrides,before,after).map(row=>[row.owner+'#'+row.method,row.changed]));
    if(declared.includes(corpusOwner)) {
      // The corpus fixtures generate their own index.json. Only tracked source inputs feed this closure.
      const corpusBefore=new Map(oldSource);
      for(const file of normalized) corpusBefore.set(file,inputs.get(file));
      if(governanceKitPinOnly(inputs,oldSource)) corpusBefore.set('pom.xml',inputs.get('pom.xml'));
      for(const method of reviewCorpusInvocations(corpusBefore,inputs,read).rows)
        methodReviews.set(method.owner+'#'+method.method,method.changed);
    }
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
      if(group==='release-tools' && !reviewed) continue;
      const changes=[...(reviewed??affected.get(declaration))];
      // The certified package switch admits only methods with reviewed, byte-checked inputs.
      if(reportingChanged && !reviewed) changes.push('lib/atf-reporting-1.0.0-j35.jar');
      const declarationPath=(group==='release-tools'?'release-tools':'atf-tests')
        +'/src/test/java/'+declaration.replaceAll('.','/')+'.java';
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
