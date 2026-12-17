import {componentInputMap,digest} from './source-input-identity.mjs';
import {catalogPathOf, catalogPrefix} from './git-snapshot-blobs.mjs';
import {isDeepStrictEqual} from 'node:util';

export const releaseToolsSuite = 'atf.release.tools.ReleaseToolsComponentSuite';
export const catalogRepairProfilePath = 'config/atf-catalog-repair-profile.json';
const suite = 'atf.tests.suites.components.AtfDocumentationComponentSuite';
const excluded = new Set([catalogRepairProfilePath,'config/documentation-editions.json','config/atf-component-reader-seals.json']);
const repairSources = new Set(['SourceRepairSelection.java','CatalogNavigationRepair.java']);
const draftLayoutSelectors = new Set([
  'atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java',
  'atf-tests/tools/catalog-repair-profile.mjs',
  'atf-tests/src/main/java/atf/tests/documentation/policy/DocumentationContentPolicy.java',
  'docs/platform/ATF_BrowserPresentation.md',
  'docs/testing/execution/ATF_QualificationExecution.md',
  'atf-tests/src/test/java/atf/tests/governance/documentation/release/ReleaseEvidenceRetentionGovernanceTest.java',
  'lib/README.Reporting.md',
  'docs/governance/ATF_TestChangesBaseline.md'
]);
const dependencyPolicyPath = 'config/atf-component-dependencies.json';
const validNames = values => Array.isArray(values) && values.every(value=>typeof value==='string' && /^[\w$]+$/u.test(value))
  && new Set(values).size===values.length;

export function catalogRepairClosure(inputs) {
  const relevant=[...inputs.keys()].filter(file=>!file.endsWith('.md') && !excluded.has(file)
    && !repairSources.has(file.split('/').at(-1)));
  return digest(relevant.sort().map(file=>file+'\t'+inputs.get(file)+'\n').join(''));
}

export function readCatalogRepairProfile(bytes,inputs) {
  if(digest(bytes)!==inputs.get(catalogRepairProfilePath)) throw Error('COMPONENT_CATALOG_REPAIR_PROFILE_HASH');
  const profile=JSON.parse(bytes);
  if(profile.schemaVersion!==1 || profile.suite!==suite || profile.closureSha256!==catalogRepairClosure(inputs))
    throw Error('COMPONENT_CATALOG_REPAIR_PROFILE');
  validateRules(profile.rules);
  return profile;
}

function validateRules(rules) {
  if(!rules || Array.isArray(rules) || typeof rules!=='object' || !Object.keys(rules).length)
    throw Error('COMPONENT_CATALOG_REPAIR_PROFILE_RULE');
  for(const [owner,rule] of Object.entries(rules)) {
    if (!/^(?:[\w$]+\.)+[\w$]+$/u.test(owner) || !validNames(rule?.affected)
        || (rule.reuse!=='all' && !validNames(rule.reuse))) throw Error('COMPONENT_CATALOG_REPAIR_PROFILE_RULE');
  }
}

export function publishedSourceSeal(inputs) {
  return digest([...inputs.keys()].sort()
    .filter(name=>name!==catalogRepairProfilePath && name!=='config/documentation-editions.json')
    .map(name=>name+'\t'+inputs.get(name)+'\n').join(''));
}

export function reviewPublishedMethods(methodInputs, before, after) {
  const paths = [...new Set([...before.keys(), ...after.keys()])];
  const changes = paths.filter(file => before.get(file) !== after.get(file)).sort();
  return Object.entries(methodInputs).flatMap(([owner, methods]) => Object.entries(methods).map(([method, inputs]) => {
    const module=owner.startsWith('atf.release.tools.')?'release-tools':'atf-tests';
    const declaration = module+'/src/test/java/'+owner.replaceAll('.','/')+'.java';
    if (!before.has(declaration) || !after.has(declaration) || !Array.isArray(inputs) || !inputs.length
        || inputs.some(input => typeof input !== 'string' || !/^[\w./-]+(?:\/\*\*)?$/u.test(input)
          || input.startsWith('/') || input.split('/').includes('..'))) throw Error('COMPONENT_METHOD_INPUTS: ' + owner + '#' + method);
    const observed = [declaration, ...inputs];
    const matches = (file, input) => input.endsWith('/**') ? file.startsWith(input.slice(0, -2)) : file === input;
    if (observed.some(input => !paths.some(file => matches(file, input))))
      throw Error('COMPONENT_METHOD_INPUT_MISSING: ' + owner + '#' + method);
    return {owner, method, inputs: observed, changed: changes.filter(file => observed.some(input => matches(file, input)))};
  }));
}

export function readRotationReview(bytes, inputs) {
  const profile = readCatalogRepairProfile(bytes, inputs);
  return {suite: profile.suite, review: validateRotationReview(profile.publishedRotation, inputs)};
}

function validateRotationReview(review, inputs) {
  if (review?.schemaVersion !== 1 || !/^0\.\d+\.\d+$/u.test(review.baselineVersion ?? '')
      || review.currentSourceSeal !== publishedSourceSeal(inputs)
      || [review.previousSourceSha256, review.previousReleaseSha256, review.currentReleaseSha256,
        review.checkpointSha256, review.reportSha256].some(value => !/^[a-f0-9]{64}$/u.test(value ?? ''))) {
    throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_BINDING');
  }
  validateRules(review.rules);
  return review;
}

export function readPublishedRotation(bytes, original, source, checkpointSha256, reportSha256, sealBytes, group) {
  const document = readCatalogRepairProfile(bytes, source.sourceSet);
  if (group === 'release-tools' ? original.suite !== releaseToolsSuite
    : original.suite === releaseToolsSuite || group !== undefined
      && (!/^atf-tests(?:-[a-z]+)?$/u.test(group) || group === 'atf-tests-documentation')) {
    throw Error('COMPONENT_PUBLISHED_GROUP');
  }
  const review = validateRotationReview(group === undefined ? document.publishedRotation : document.publishedGroups?.[group], source.sourceSet);
  const reviewedSuite = group === undefined ? document.suite : review.suite;
  const prior=original.sourceContext;
  const current=source.provenance.value;
  if(typeof reviewedSuite!=='string' || reviewedSuite!==original.suite
      || prior?.includeReleasePayload!==true || current.includeReleasePayload!==true
      || review.previousSourceSha256!==prior.sourceFingerprint || review.previousReleaseSha256!==prior.releaseFingerprint
      || review.currentReleaseSha256!==current.releaseFingerprint
      || review.checkpointSha256!==checkpointSha256 || review.reportSha256!==reportSha256
      || typeof checkpointSha256!=='string' || typeof reportSha256!=='string')
    throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_BINDING');
  const release=source.releaseInputs instanceof Map ? source.releaseInputs : componentInputMap(source.releaseInputs?.value);
  verifyPublishedLibraries(prior.libraries,current.libraries,document,source.sourceSet,release,review.baselineVersion);
  const originals=review.originals??'invocation-originals';
  if(!['invocation-originals','invocation-inherited'].includes(originals)) throw Error('COMPONENT_PUBLISHED_ORIGINALS_KIND');
  const sealPath=catalogPrefix(catalogPathOf(release))+review.baselineVersion+'/reports/component/'+originals+'.json';
  if(digest(sealBytes)!==release.get(sealPath)) throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_ORIGINALS');
  const seal=JSON.parse(sealBytes);
  const groups=seal.collections?.filter(row=>row.group===(group ?? 'atf-tests-documentation'));
  if(seal.status!=='PASS' || seal.schemaVersion!==1 || groups?.length!==1
      || groups[0].invocations!==original.invocations?.length || groups[0].checkpointSha256!==checkpointSha256
      || groups[0].reportSha256!==reportSha256
      || (groups[0].sourceFingerprint!==undefined && groups[0].sourceFingerprint!==prior.sourceFingerprint)
      || (groups[0].releaseFingerprint!==undefined && groups[0].releaseFingerprint!==prior.releaseFingerprint)
      || (groups[0].provenanceSha256!==undefined && groups[0].provenanceSha256!==original.provenanceSha256))
    throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_ORIGINALS');
  return {suite:reviewedSuite,rules:review.rules};
}

function verifyPublishedLibraries(before,after,document,inputs,release,baseline) {
  const rowsEqual=(left,right)=>Array.isArray(left) && Array.isArray(right)
    && isDeepStrictEqual(left.map(row=>({...row})),right.map(row=>({...row})));
  if(rowsEqual(before,after)) return;
  const oldJar='lib/atf-reporting-1.0.0-j34.jar', newReporting='lib/atf-reporting-1.0.0-j35.jar';
  if(Array.isArray(before) && Array.isArray(after) && before.filter(row=>row.path===oldJar).length===1
      && after.filter(row=>row.path===newReporting).length===1
      && rowsEqual(before.filter(row=>row.path!==oldJar),after.filter(row=>row.path!==newReporting))) {
    verifyReportingAdoption(document.reportingAdoption,baseline,after.find(row=>row.path===newReporting),inputs,release);
    return;
  }
  const kit=row=>/^lib\/atf-governance-kit-1\.0\.0-g\d+\.jar$/u.test(row?.path??'');
  if(!Array.isArray(before) || !Array.isArray(after) || before.filter(kit).length!==1 || after.filter(kit).length!==1
      || !rowsEqual(before.filter(row=>!kit(row)),after.filter(row=>!kit(row))))
    throw Error('COMPONENT_PUBLISHED_LIBRARIES');
  const proof=Buffer.from(document.governanceAdoption??'','base64');
  if(digest(proof)!==release.get('artifacts/governance-legend-adoption/verification.json'))
    throw Error('COMPONENT_PUBLISHED_GOVERNANCE_ADOPTION');
  const adoption=JSON.parse(proof), selected=after.find(kit);
  const {path:jar,sha256}=selected, pom=jar.replace(/\.jar$/u,'.pom');
  if(adoption.schema!=='atf.governance.legend-markup.v1' || !(adoption.editions?.main?.cases>0)
      || !(adoption.editions?.main_RO?.cases>0) || adoption.package?.jar!==jar || adoption.package?.pom!==pom
      || adoption.package.jarSha256!==sha256 || inputs.get(jar)!==sha256 || adoption.package.pomSha256!==inputs.get(pom))
    throw Error('COMPONENT_PUBLISHED_GOVERNANCE_ADOPTION');
}

function verifyReportingAdoption(proof,baseline,selected,inputs,release) {
  function verified(file, encoded) {
    const bytes=Buffer.from(encoded??'','base64');
    if(digest(bytes)!==release.get('artifacts/'+baseline+'/reports/diagnostics/'+file))
      throw Error('COMPONENT_PUBLISHED_REPORTING_ADOPTION: '+file);
    return JSON.parse(bytes);
  }
  const bridge=verified('live-reconciliation.json',proof?.bridge);
  const control=verified('reporting-j35/result.json',proof?.control);
  const {path:jar,sha256}=selected, pom=jar.replace(/\.jar$/u,'.pom');
  const pair=bridge.reporting?.package;
  if(bridge.kind!=='WHIST_LIVE_RECONCILIATION' || bridge.status!=='PASS'
      || control.kind!=='WHIST_REPORTING_J35_LIVE_INTEGRATION' || control.status!=='PASS'
      || control.sourceCommit!==bridge.editions?.en?.target || control.tests!==bridge.reporting?.tests
      || !Number.isSafeInteger(control.tests) || control.tests<1 || control.reports?.length!==6
      || pair?.jar!==jar || pair?.pom!==pom || pair?.jarSha256!==sha256
      || inputs.get(jar)!==sha256 || !/^[a-f0-9]{64}$/u.test(pair?.pomSha256??'') || inputs.get(pom)!==pair.pomSha256
      || bridge.reporting.proofSha256!==digest(Buffer.from(proof.control,'base64')))
    throw Error('COMPONENT_PUBLISHED_REPORTING_ADOPTION: qualification');
}

export function readDraftCorrection(bytes, original, source, checkpointSha256, reportSha256, previousInventory, changes, group) {
  const document = readCatalogRepairProfile(bytes, source.sourceSet);
  const review = document.draftCorrection;
  const prior = original.sourceContext, current = source.provenance.value;
  const binding=group ? review?.groups?.[group] : review;
  if (![1,2].includes(review?.schemaVersion) || (group ? binding?.suite : document.suite)!==original.suite
      || prior?.releaseFingerprint!==current.releaseFingerprint || prior?.includeReleasePayload!==true || current.includeReleasePayload!==true
      || digest(previousInventory)!==prior.sourceFingerprint
      || review.previousSourceSha256!==prior.sourceFingerprint || review.currentSourceSeal!==publishedSourceSeal(source.sourceSet)
      || binding.checkpointSha256!==checkpointSha256 || binding.reportSha256!==reportSha256)
    throw Error('COMPONENT_DRAFT_CORRECTION_BINDING');
  validateRules(binding.rules);
  const before=componentInputMap(JSON.parse(previousInventory));
  const after=source.sourceSet;
  if (before.size!==after.size || [...before.keys()].some(path=>!after.has(path))) throw Error('COMPONENT_DRAFT_CORRECTION_DIFF');
  if (review.schemaVersion===2) {
    verifyLayoutChanges(review,changes,before,after);
    return {suite:original.suite,rules:binding.rules};
  }
  if (!/^atf\.tests\.governance\.documentation(?:\.[\w$]+)+$/u.test(review.owner ?? '')
      || !review.rules[review.owner]?.affected.includes(review.method)
      || !group && !original.invocations.some(row=>row.id.endsWith('/[class:'+review.owner+']/[method:'+review.method+'()]')))
    throw Error('COMPONENT_DRAFT_CORRECTION_OWNER');
  const declaration='atf-tests/src/test/java/'+review.owner.replaceAll('.','/')+'.java';
  const allowed=new Set([declaration,catalogRepairProfilePath,'config/atf-component-reader-seals.json','config/documentation-editions.json']);
  const controls='docs/feedback/ATF_Governance.md';
  if(review.addControlPath===true) allowed.add(controls);
  if(review.addControlPath===true && prior.sourceFingerprint==='1e235fcf6f70066636555134312788c7718558127f9aa053e858b0ba9876a291'){
    allowed.add('atf-tests/src/test/java/atf/tests/execution/recovery/CatalogNavigationRepair.java');
    allowed.add('atf-tests/tools/catalog-repair-profile.mjs');
    allowed.add('atf-tests/src/test/java/atf/tests/execution/recovery/InvocationRecovery.java');
    allowed.add('atf-tests/tools/component-recovery-artifacts.mjs');
  }
  const changed=[...before.keys()].filter(path=>before.get(path)!==after.get(path));
  if (!changed.includes(declaration) || changes.length!==changed.length || changed.some(path=>!allowed.has(path))
      || changes.some(row=>!changed.includes(row.path) || row.previousSha256!==before.get(row.path)))
    throw Error('COMPONENT_DRAFT_CORRECTION_DIFF');
  return {suite:original.suite,rules:binding.rules};
}

function verifyLayoutChanges(review, changes, before, after) {
  const bad=path=>{throw Error('COMPONENT_DRAFT_LAYOUT: '+path);};
  const {layoutEdits,selectorUpdates,topologyUpdate}=review;
  const record=value=>value && typeof value==='object' && !Array.isArray(value);
  if(!record(layoutEdits) || !Object.keys(layoutEdits).length&&!record(topologyUpdate) || !record(selectorUpdates)) bad('scope');
  const exact=[...before.keys()].filter(path=>before.get(path)!==after.get(path));
  const paths=new Map(changes.map(row=>[row.path,row]));
  if(paths.size!==changes.length || paths.size!==exact.length
      || [...Object.keys(layoutEdits),...Object.keys(selectorUpdates)].some(path=>!paths.has(path))
      || Boolean(record(topologyUpdate))!==paths.has(dependencyPolicyPath)) bad('scope');
  for(const path of exact) {
    const row=paths.get(path);
    if(row?.previousSha256!==before.get(path) || row?.currentSha256!==after.get(path)) bad(path);
    if(Object.hasOwn(layoutEdits,path) && /^(?:docs|lib)\/[\w./-]+\.md$/u.test(path)) {
      const original=Buffer.from(row.beforeBase64??'','base64');
      if(digest(original)!==row.previousSha256) bad(path);
      const source=original.toString('utf8');
      const newline=source.includes('\r\n')?'\r\n':'\n';
      const lines=source.split(newline);
      const edits=layoutEdits[path];
      if(!Array.isArray(edits)||!edits.length) bad(path);
      for(const {line,items} of edits) {
        const index=lines.indexOf(line);
        if(index<0 || index!==lines.lastIndexOf(line) || !Array.isArray(items) || items.length<2
            || items.some(item=>typeof item!=='string' || !/^\S(?:[^\r\n]*\S)?$/u.test(item))
            || line!==items.join(' ') || /^[#>|-]/u.test(line) || line.includes('`')) bad(path);
        lines[index]=items.map(item=>'- '+item).join(newline);
      }
      if(digest(lines.join(newline))!==row.currentSha256) bad(path);
    } else if(path===dependencyPolicyPath) {
      const {previous,current}=topologyUpdate;
      const original=Buffer.from(row.beforeBase64??'','base64');
      const from='"topologySha256": "'+previous+'"', to='"topologySha256": "'+current+'"';
      const source=original.toString('utf8');
      if(![previous,current].every(value=>typeof value==='string' && /^[a-f0-9]{64}$/u.test(value))
          || previous===current || digest(original)!==row.previousSha256 || !source.includes(from)
          || digest(source.replaceAll(from,to))!==row.currentSha256) bad(path);
    } else if(draftLayoutSelectors.has(path)) {
      const update=selectorUpdates[path];
      if(update?.previousSha256!==row.previousSha256 || update?.currentSha256!==row.currentSha256) bad(path);
    } else if(!excluded.has(path)) bad(path);
  }
}

export function catalogRepairDecision(profile,row) {
  if(row.outcome!=='PASS') return 'RUN_'+row.outcome;
  const segments=row.id.split('/').map(segment=>/^\[([^:\]\[]+):([^\]\[]+)\]$/u.exec(segment));
  if(segments.some(segment=>!segment)) return 'RUN_UNREVIEWED';
  let last=segments.length-1;
  if(segments[last][1]==='test-template-invocation') {
    if(last===0 || segments[last-1][1]!=='test-template') return 'RUN_DISCOVERY';
    last--;
  } else if(segments[last][1]!=='method') return 'RUN_DISCOVERY';
  if(last===0 || segments[last-1][1]!=='class') return 'RUN_UNREVIEWED';
  const owner=segments[last-1][2], signature=segments[last][2], paren=signature.indexOf('(');
  if(paren<=0 || !Object.hasOwn(profile.rules,owner)) return 'RUN_UNREVIEWED';
  const method=signature.slice(0,paren), rule=profile.rules[owner];
  if(rule.affected.includes(method)) return 'RUN_AFFECTED';
  return rule.reuse==='all' || rule.reuse.includes(method) ? 'REUSE_PASS' : 'RUN_UNREVIEWED';
}
