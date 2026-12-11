import {digest} from './source-input-identity.mjs';

const hash=/^[0-9a-f]{64}$/;
const allowed=new Set(['README.md','attempts/original-report.html','attempts/retry-report.html','attempts/original-checkpoint.json','attempts/source-repair.json']);

export function recoveryArtifactRows(execution) {
  if(execution.recovery===undefined) return [];
  const recovery=execution.recovery;
  if(recovery?.schemaVersion!==1 || !hash.test(recovery.originalCheckpointSha256??'')
      || !Array.isArray(recovery.artifacts) || !recovery.artifacts.length
      || !Array.isArray(recovery.reusedInvocationIds) || !Array.isArray(recovery.executedInvocationIds)) throw Error('COMPONENT_RECOVERY_SCHEMA');
  const ids=[...recovery.reusedInvocationIds,...recovery.executedInvocationIds];
  if(new Set(ids).size!==ids.length || ids.length!==execution.invocations?.length
      || execution.invocations.some(row=>!ids.includes(row.id))) throw Error('COMPONENT_RECOVERY_POPULATION');
  const seen=new Set();
  for(const artifact of recovery.artifacts) {
    if(!artifact || !allowed.has(artifact.path) || seen.has(artifact.path) || !hash.test(artifact.sha256??'')) throw Error('COMPONENT_RECOVERY_ARTIFACT');
    seen.add(artifact.path);
    if(artifact.path==='attempts/original-checkpoint.json' && artifact.sha256!==recovery.originalCheckpointSha256) throw Error('COMPONENT_RECOVERY_CHECKPOINT');
  }
  if(!seen.has('README.md') || !seen.has('attempts/original-checkpoint.json')
      || recovery.executedInvocationIds.length && !seen.has('attempts/retry-report.html')) throw Error('COMPONENT_RECOVERY_ARTIFACT_MISSING');
  return recovery.artifacts;
}

export async function readRecoveryArtifacts(execution,read,source) {
  const result=[];
  for(const artifact of recoveryArtifactRows(execution)) {
    const bytes=await read(artifact.path);
    if(digest(bytes)!==artifact.sha256) throw Error('COMPONENT_RECOVERY_ARTIFACT_HASH');
    result.push({...artifact,bytes});
  }
  const repair=result.find(row=>row.path==='attempts/source-repair.json');
  if(repair) verifySourceRepair(execution,result,repair,source);
  return result;
}

function verifySourceRepair(execution,artifacts,repair,source) {
  const receipt=JSON.parse(repair.bytes);
  const original=JSON.parse(artifacts.find(row=>row.path==='attempts/original-checkpoint.json').bytes);
  const decisions=receipt.decisions;
  if(receipt.schemaVersion!==1 || receipt.kind!=='COMPONENT_SOURCE_REPAIR'
      || receipt.previousSourceSha256!==original.sourceContext?.sourceFingerprint
      || receipt.currentSourceSha256!==source?.sourceFingerprint
      || receipt.previousSourceSha256===receipt.currentSourceSha256
      || !Array.isArray(receipt.changes) || !receipt.changes.length
      || new Set(receipt.changes.map(row=>row.path)).size!==receipt.changes.length
      || receipt.changes.some(row=>!hash.test(row.previousSha256) || row.previousSha256===row.currentSha256
        || row.currentSha256!==source.sourceSet.get(row.path)
        || !['JAVA_BLANK_LINES','REVIEWED_GOVERNANCE_INPUT'].includes(row.scope))
      || !Array.isArray(decisions) || !Array.isArray(original.invocations)
      || decisions.length!==original.invocations.length || decisions.length!==execution.invocations.length) {
    throw Error('COMPONENT_SOURCE_REPAIR_BINDING');
  }
  const admitted=new Set(execution.recovery.reusedInvocationIds);
  for(const [index,row] of original.invocations.entries()) {
    const actual=decisions[index];
    const expected=row.outcome==='PASS' ? ['REUSE_PASS','RUN_UNREVIEWED','RUN_DISCOVERY'] : ['RUN_'+row.outcome];
    if(actual?.id!==row.id || !expected.includes(actual.decision)
        || admitted.has(row.id)!==(actual.decision==='REUSE_PASS')) throw Error('COMPONENT_SOURCE_REPAIR_DECISIONS');
  }
}
