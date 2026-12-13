import {componentInputMap,digest} from './source-input-identity.mjs';

export const catalogRepairProfilePath = 'config/atf-catalog-repair-profile.json';
const suite = 'atf.tests.suites.components.AtfDocumentationComponentSuite';
const excluded = new Set([catalogRepairProfilePath,'config/documentation-editions.json','config/atf-component-reader-seals.json']);
const repairSources = new Set(['SourceRepairSelection.java','CatalogNavigationRepair.java']);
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
    const declaration = `atf-tests/src/test/java/${owner.replaceAll('.', '/')}.java`;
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
  const review = profile.publishedRotation;
  if (review?.schemaVersion !== 1 || !/^0\.\d+\.\d+$/u.test(review.baselineVersion ?? '')
      || review.currentSourceSeal !== publishedSourceSeal(inputs)
      || [review.previousSourceSha256, review.previousReleaseSha256, review.currentReleaseSha256,
        review.checkpointSha256, review.reportSha256].some(value => !/^[a-f0-9]{64}$/u.test(value ?? ''))) {
    throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_BINDING');
  }
  validateRules(review.rules);
  return {suite: profile.suite, review};
}

export function readPublishedRotation(bytes, original, source, checkpointSha256, reportSha256, sealBytes) {
  const {suite, review} = readRotationReview(bytes, source.sourceSet);
  const prior=original.sourceContext;
  const current=source.provenance.value;
  if(suite!==original.suite
      || prior?.includeReleasePayload!==true || current.includeReleasePayload!==true
      || review.previousSourceSha256!==prior.sourceFingerprint || review.previousReleaseSha256!==prior.releaseFingerprint
      || review.currentReleaseSha256!==current.releaseFingerprint
      || review.checkpointSha256!==checkpointSha256 || review.reportSha256!==reportSha256
      || typeof checkpointSha256!=='string' || typeof reportSha256!=='string')
    throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_BINDING');
  const release=source.releaseInputs instanceof Map ? source.releaseInputs : componentInputMap(source.releaseInputs?.value);
  const sealPath=`release/${review.baselineVersion}/reports/component/invocation-originals.json`;
  if(digest(sealBytes)!==release.get(sealPath)) throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_ORIGINALS');
  const seal=JSON.parse(sealBytes);
  const groups=seal.collections?.filter(row=>row.group==='atf-tests-documentation');
  if(seal.status!=='PASS' || seal.schemaVersion!==1 || groups?.length!==1
      || groups[0].invocations!==original.invocations?.length || groups[0].checkpointSha256!==checkpointSha256
      || groups[0].reportSha256!==reportSha256) throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_ORIGINALS');
  return {suite,rules:review.rules};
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
