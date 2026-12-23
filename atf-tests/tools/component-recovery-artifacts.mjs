import {catalogRepairDecision,catalogRepairProfilePath,readCatalogRepairProfile,readDraftCorrection,readPublishedRotation} from './catalog-repair-profile.mjs';
import {isDeepStrictEqual} from 'node:util';
import {componentInputMap,digest} from './source-input-identity.mjs';
import {releaseVersionAtLeast} from './release-version.mjs';

const hash=/^[0-9a-f]{64}$/;
const legacyArtifacts=new Set(['README.md','attempts/original-report.html','attempts/retry-report.html','attempts/original-checkpoint.json','attempts/source-repair.json']);
const retainedArtifacts=new Set(['README.md','recovery/original-checkpoint.json','recovery/source-repair.json']);
const diagnosticDigests=new Set(['originalReportSha256','retryReportSha256']);
export const requiresFinalRecoveryEvidence=version=>releaseVersionAtLeast(version, '0.35.0');
export const isAttemptPath=file=>/(?:^|\/)attempts(?:\/|$)/iu.test(file);

export function requireFinalRecoveryPaths(version,files) {
  if(!requiresFinalRecoveryEvidence(version)) return;
  for(const file of files) {
    if(isAttemptPath(file)) throw Error('RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER:' + file);
  }
}

export function recoveryArtifactRows(execution, {finalRelease = false} = {}) {
  if(execution.recovery===undefined) return [];
  const recovery=execution.recovery;
  if(![1,2].includes(recovery?.schemaVersion) || !hash.test(recovery.originalCheckpointSha256??'')
      || !Array.isArray(recovery.artifacts) || !recovery.artifacts.length
      || !Array.isArray(recovery.reusedInvocationIds) || !Array.isArray(recovery.executedInvocationIds)) throw Error('COMPONENT_RECOVERY_SCHEMA');
  const retained=recovery.schemaVersion===2;
  if(finalRelease && !retained) throw Error('COMPONENT_RECOVERY_FINAL_SCHEMA');
  const ids=[...recovery.reusedInvocationIds,...recovery.executedInvocationIds];
  if(new Set(ids).size!==ids.length || ids.length!==execution.invocations?.length
      || execution.invocations.some(row=>!ids.includes(row.id))) throw Error('COMPONENT_RECOVERY_POPULATION');
  if(retained) {
    const attempts=recovery.attempts;
    if(!attempts || typeof attempts!=='object' || Array.isArray(attempts)
        || Object.entries(attempts).some(([field,value])=>!diagnosticDigests.has(field) || typeof value!=='string' || !hash.test(value))
        || (recovery.reusedInvocationIds.length && !attempts.originalReportSha256)
        || (recovery.executedInvocationIds.length && !attempts.retryReportSha256))
      throw Error('COMPONENT_RECOVERY_DIAGNOSTIC_DIGESTS');
  }
  const allowed=retained ? retainedArtifacts : legacyArtifacts;
  const checkpoint=(retained ? 'recovery/' : 'attempts/')+'original-checkpoint.json';
  const seen=new Set();
  for(const artifact of recovery.artifacts) {
    if(!artifact || !allowed.has(artifact.path) || seen.has(artifact.path) || !hash.test(artifact.sha256??'')) throw Error('COMPONENT_RECOVERY_ARTIFACT');
    seen.add(artifact.path);
    if(artifact.path===checkpoint && artifact.sha256!==recovery.originalCheckpointSha256) throw Error('COMPONENT_RECOVERY_CHECKPOINT');
  }
  if(!seen.has('README.md') || !seen.has(checkpoint)
      || (!retained && recovery.executedInvocationIds.length && !seen.has('attempts/retry-report.html'))) throw Error('COMPONENT_RECOVERY_ARTIFACT_MISSING');
  return recovery.artifacts;
}

export async function readRecoveryArtifacts(execution,read,source,options) {
  const result=[];
  for(const artifact of recoveryArtifactRows(execution,options)) {
    const bytes=await read(artifact.path);
    if(digest(bytes)!==artifact.sha256) throw Error('COMPONENT_RECOVERY_ARTIFACT_HASH');
    result.push({...artifact,bytes});
  }
  const retained=execution.recovery?.schemaVersion===2;
  const directory=retained ? 'recovery/' : 'attempts/';
  const repair=result.find(row=>row.path===directory+'source-repair.json');
  const checkpoint=result.find(row=>row.path===directory+'original-checkpoint.json');
  const original=retained || repair ? JSON.parse(checkpoint.bytes) : null;
  if(retained) {
    if(!Array.isArray(original?.invocations) || original.invocations.some(row=>typeof row?.id!=='string' || !row.id))
      throw Error('COMPONENT_RECOVERY_CHECKPOINT_POPULATION');
    const outcomes=new Map(original.invocations.map(row=>[row.id,row.outcome]));
    if(outcomes.size!==original.invocations.length || execution.recovery.reusedInvocationIds.some(id=>outcomes.get(id)!=='PASS'))
      throw Error('COMPONENT_RECOVERY_CHECKPOINT_POPULATION');
  }
  if(repair) {
    const reportSha256=retained ? execution.recovery.attempts.originalReportSha256
      : result.find(row=>row.path==='attempts/original-report.html')?.sha256;
    verifyRepair(execution,checkpoint,original,repair,reportSha256,source);
  }
  return result;
}

function verifyRepair(execution,checkpoint,original,repair,reportSha256,source) {
  const receipt=JSON.parse(repair.bytes);
  const decisions=receipt.decisions;
  let catalogProfile;
  if (receipt.kind==='COMPONENT_CATALOG_NAVIGATION_REPAIR') {
    catalogProfile=verifyCatalogRepair(receipt,original,source);
  } else if (receipt.kind==='COMPONENT_PUBLISHED_DOCUMENTATION_REUSE' || receipt.kind==='COMPONENT_PUBLISHED_GROUP_REUSE') {
    const publishedGroup=receipt.kind==='COMPONENT_PUBLISHED_GROUP_REUSE' ? receipt.group : undefined;
    if(receipt.schemaVersion!==1 || receipt.checkpointSha256!==checkpoint.sha256
        || !reportSha256 || receipt.reportSha256!==reportSha256
        || (receipt.kind==='COMPONENT_PUBLISHED_GROUP_REUSE' && typeof publishedGroup!=='string'))
      throw Error('COMPONENT_PUBLISHED_DOCUMENTATION_BINDING');
    catalogProfile=readPublishedRotation(Buffer.from(receipt.profileBase64,'base64'),original,source,
      checkpoint.sha256,reportSha256,Buffer.from(receipt.publishedSealBase64,'base64'),publishedGroup);
  } else {
    if (!['COMPONENT_SOURCE_REPAIR','COMPONENT_DRAFT_DOCUMENTATION_REUSE'].includes(receipt.kind)
        || receipt.schemaVersion!==1 || receipt.previousSourceSha256!==original.sourceContext?.sourceFingerprint
        || receipt.currentSourceSha256!==source?.sourceFingerprint
        || receipt.previousSourceSha256===receipt.currentSourceSha256
        || !Array.isArray(receipt.changes) || !receipt.changes.length
        || new Set(receipt.changes.map(row=>row.path)).size!==receipt.changes.length
        || receipt.changes.some(row=>!hash.test(row.previousSha256) || row.previousSha256===row.currentSha256
          || row.currentSha256!==source.sourceSet.get(row.path)
          || !['JAVA_BLANK_LINES','REVIEWED_GOVERNANCE_INPUT'].includes(row.scope)))
      throw Error('COMPONENT_SOURCE_REPAIR_BINDING');
    if (receipt.kind==='COMPONENT_DRAFT_DOCUMENTATION_REUSE') {
      if (!reportSha256) throw Error('COMPONENT_DRAFT_CORRECTION_REPORT');
      catalogProfile=readDraftCorrection(Buffer.from(receipt.profileBase64,'base64'),original,source,checkpoint.sha256,reportSha256,
        Buffer.from(receipt.previousInventoryBase64,'base64'),receipt.changes,receipt.group);
    }
  }
  if (!Array.isArray(decisions) || !Array.isArray(original.invocations)
      || decisions.length!==original.invocations.length || decisions.length!==execution.invocations.length) {
    throw Error('COMPONENT_SOURCE_REPAIR_BINDING');
  }
  const admitted=new Set(execution.recovery.reusedInvocationIds);
  for(const [index,row] of original.invocations.entries()) {
    const actual=decisions[index];
    const expected=catalogProfile ? [catalogRepairDecision(catalogProfile,row)]
      : row.outcome==='PASS' ? ['REUSE_PASS','RUN_UNREVIEWED','RUN_DISCOVERY'] : ['RUN_'+row.outcome];
    if(actual?.id!==row.id || !expected.includes(actual.decision)
        || admitted.has(row.id)!==(actual.decision==='REUSE_PASS')) throw Error('COMPONENT_SOURCE_REPAIR_DECISIONS');
  }
}

function verifyCatalogRepair(receipt,original,source) {
  const prior=original.sourceContext;
  const current=source?.provenance?.value;
  const bad=() => { throw Error('COMPONENT_CATALOG_REPAIR_BINDING'); };
  const hasProfile=source?.sourceSet?.has(catalogRepairProfilePath);
  if(receipt.schemaVersion!==(hasProfile?2:1) || receipt.sourceSha256!==prior?.sourceFingerprint
      || receipt.sourceSha256!==source?.sourceFingerprint || receipt.previousReleaseSha256!==prior?.releaseFingerprint
      || receipt.currentReleaseSha256!==current?.releaseFingerprint
      || receipt.previousReleaseSha256===receipt.currentReleaseSha256
      || prior.qualificationContext?.catalogSha256!==current.qualificationContext?.catalogSha256
      || !Array.isArray(receipt.changes) || receipt.changes.length!==2) bad();
  const raw=Buffer.from(receipt.previousInventoryBase64,'base64');
  if (digest(raw)!==receipt.previousReleaseSha256) bad();
  const before=componentInputMap(JSON.parse(raw));
  const after=source.releaseInputs instanceof Map ? source.releaseInputs : componentInputMap(source.releaseInputs?.value);
  if(before.size!==after.size || [...before.keys()].some(path=>!after.has(path))) bad();
  const changes=[...before.keys()].filter(path=>before.get(path)!==after.get(path)).sort();
  const [manifest,index]=receipt.changes;
  if (changes.length!==2 || manifest.path!==changes[0] || index.path!==changes[1]
      || !/^(?:artifacts|release)\/0\.\d+(?:\.\d+)?\/release-validation\.json$/u.test(manifest.path)
      || index.path!==manifest.path.replace('release-validation.json','reports/README.md')) bad();
  const exact=(row,side,inputs)=>{
    const bytes=Buffer.from(row[side+'Base64'],'base64');
    if(digest(bytes)!==row[(side==='before'?'previous':'current')+'Sha256'] || digest(bytes)!==inputs.get(row.path)) bad();
    return bytes;
  };
  const oldGuide=exact(index,'before',before), newGuide=exact(index,'after',after);
  const oldText=oldGuide.toString('utf8');
  if (oldText.includes('(../../../docs/testing/README.md)') ||
      newGuide.toString('utf8')!==oldText.replace(/[\r\n]+$/u,'')+'\n- [Shared testing strategy](../../../docs/testing/README.md)\n') bad();
  const originalManifest=JSON.parse(exact(manifest,'before',before));
  const correctedManifest=JSON.parse(exact(manifest,'after',after));
  if (originalManifest.release?.versionName!==manifest.path.split('/')[1]
      || originalManifest.integrity?.schemaVersion!==1 || originalManifest.integrity?.kind!=='OBSERVED_PAYLOAD_HASHES') bad();
  const rows=originalManifest.integrity.files.filter(row=>row.path==='reports/README.md');
  if(rows.length!==1 || rows[0].bytes!==oldGuide.length || rows[0].sha256!==digest(oldGuide)
      || !Number.isFinite(Date.parse(correctedManifest.integrity?.observedUtc))) bad();
  rows[0].bytes=newGuide.length;
  rows[0].sha256=digest(newGuide);
  originalManifest.integrity.observedUtc=correctedManifest.integrity.observedUtc;
  if(!isDeepStrictEqual(originalManifest,correctedManifest)) bad();
  if (hasProfile) {
    const profile=readCatalogRepairProfile(Buffer.from(receipt.profileBase64,'base64'),source.sourceSet);
    if(profile.suite!==original.suite) bad();
    return profile;
  }
}
