import {digest} from './source-input-identity.mjs';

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
  if(profile.schemaVersion!==1 || profile.suite!==suite || profile.closureSha256!==catalogRepairClosure(inputs)
      || !profile.rules || Array.isArray(profile.rules) || typeof profile.rules!=='object' || !Object.keys(profile.rules).length)
    throw Error('COMPONENT_CATALOG_REPAIR_PROFILE');
  for(const [owner,rule] of Object.entries(profile.rules)) {
    if (!/^(?:[\w$]+\.)+[\w$]+$/u.test(owner) || !validNames(rule?.affected)
        || (rule.reuse!=='all' && !validNames(rule.reuse))) throw Error('COMPONENT_CATALOG_REPAIR_PROFILE_RULE');
  }
  return profile;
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
