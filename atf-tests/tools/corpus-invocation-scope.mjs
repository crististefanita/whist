import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {reviewPublishedMethods} from './catalog-repair-profile.mjs';
import {referenceIndex} from './atf-dependency-references.mjs';
import {scriptReferences} from './atf-script-references.mjs';
import {applyEol} from './git-snapshot-eol.mjs';
import {componentInputMap, digest} from './source-input-identity.mjs';

export const corpusOwner = 'atf.tests.learning.publication.CorpusPublicationComponentTest';
const javaRoot = 'atf-tests/src/test/java/atf/tests/';
const declaration = javaRoot + 'learning/publication/CorpusPublicationComponentTest.java';
const lab = 'whist-lab-app/ai-lab/tools/';
const publication = 'testing/corpus-publication.test.mjs';
const methods = {
  completeCorpusAndPairedBatchesKeepIndependentOriginalByteHashes: publication,
  interruptedConcurrentAndFailedInputsCannotPublishOrEraseOriginals: publication,
  curatorSelectionScalesAcrossDeclaredVolumesWithinTheBoundedNodeHeap: 'corpus/whist-active-corpus.test.mjs',
  curatorTraversesAndPublishesGeneratedArchiveWithMeasuredResources: publication,
  declaredDistinctWorkloadQualifiesPublicationAndRecoveryWithinOneBudget: 'testing/corpus-workload.test.mjs',
  hardStoppedPublisherExcludesLiveWritersAndRecoversOnlyTheOriginalClaim: publication,
  curatorHardStopPreservesArchiveAndRecoversByExactClaimIdentity: publication,
  composerHardStopPreservesPairsAndRecoversByExactClaimIdentity: publication
};
const shared = [
  'pom.xml', 'atf-tests/pom.xml', 'atf-test-android/pom.xml',
  'lib/**',
  javaRoot + 'governance/documentation/release/rag/scope/NodeReleaseContracts.java',
  javaRoot + 'governance/support/GovernanceProject.java',
  javaRoot + 'reporting/GameReportAudit.java',
  'atf-test-android/src/main/java/atf/android/process/**'
];

export function reviewCorpusInvocations(before, after, read) {
  function source(file) {
    const bytes = read(file);
    if (!after.has(file) || digest(bytes) !== after.get(file)) throw Error('CORPUS_SCOPE_SOURCE: ' + file);
    return bytes.toString('utf8');
  }
  const tests = [...source(declaration).matchAll(/@Test\s+void\s+(\w+)\s*\(/g)].map(row => row[1]).sort();
  if (tests.join('\n') !== Object.keys(methods).sort().join('\n')) throw Error('CORPUS_SCOPE_METHODS');
  const index = referenceIndex(new Map(), after.keys());
  const closures = new Map();
  function closure(entry) {
    if (closures.has(entry)) return closures.get(entry);
    const files = new Set(), pending = [lab + entry];
    while (pending.length) {
      const file = pending.pop();
      if (files.has(file)) continue;
      files.add(file);
      if (!file.endsWith('.mjs')) continue;
      const {edges, patterns} = scriptReferences({path: file, text: source(file)}, index);
      if (patterns.length) throw Error('CORPUS_SCOPE_DYNAMIC_INPUT: ' + file);
      pending.push(...edges);
    }
    const result = [...files].sort();
    closures.set(entry, result);
    return result;
  }
  const inputs = Object.fromEntries(Object.entries(methods).map(([method, entry]) => [method, [...shared, ...closure(entry)]]));
  const comparable = new Map(before);
  const declarationBytes = Buffer.from(source(declaration));
  const normalized = ['LF', 'CRLF'].some(kind => digest(applyEol(declarationBytes, {kind})) === before.get(declaration));
  const lineEndingOnly = normalized && before.get(declaration) !== after.get(declaration);
  if (lineEndingOnly) comparable.set(declaration, after.get(declaration));
  const rows = reviewPublishedMethods({[corpusOwner]: inputs}, comparable, after);
  const affected = rows.filter(row => row.changed.length).map(row => row.method);
  return {owner: corpusOwner, lineEndingOnly: lineEndingOnly ? [declaration] : [], rows, rule: {affected, reuse: rows.filter(row => !row.changed.length).map(row => row.method)}};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const [prior, current, ...extra] = process.argv.slice(2);
    if (!prior || !current || extra.length) throw Error('Use <original-source-inputs.json> <candidate-source-inputs.json>');
    const root = fileURLToPath(new URL('../../', import.meta.url));
    const inventory = file => componentInputMap(JSON.parse(fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, '')));
    const review = reviewCorpusInvocations(inventory(prior), inventory(current), file => fs.readFileSync(path.join(root, file)));
    console.log(JSON.stringify({kind: 'CORPUS_INVOCATION_SCOPE', ...review}, null, 2));
  } catch (error) { console.error(error.message); process.exitCode = 1; }
}
