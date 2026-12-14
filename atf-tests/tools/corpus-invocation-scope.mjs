import fs from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {catalogRepairDecision, publishedSourceSeal, reviewPublishedMethods} from './catalog-repair-profile.mjs';
import {catalogPathOf, catalogPrefix} from './git-snapshot-blobs.mjs';
import {referenceIndex} from './atf-dependency-references.mjs';
import {scriptReferences} from './atf-script-references.mjs';
import {applyEol} from './git-snapshot-eol.mjs';
import {componentInputMap, digest} from './source-input-identity.mjs';

const group = 'atf-tests-orchestration';
const suite = 'atf.tests.suites.components.AtfOrchestrationComponentSuite';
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
  const packages = [...new Set([...before.keys(), ...after.keys()])]
    .filter(file => /^lib\/atf-(?:reporting|test-kit)-[\w.-]+\.(?:jar|pom)$/u.test(file)).sort();
  const inputs = Object.fromEntries(Object.entries(methods).map(([method, entry]) => [method, [...shared, ...packages, ...closure(entry)]]));
  const comparable = new Map(before);
  const declarationBytes = Buffer.from(source(declaration));
  const normalized = ['LF', 'CRLF'].some(kind => digest(applyEol(declarationBytes, {kind})) === before.get(declaration));
  const lineEndingOnly = normalized && before.get(declaration) !== after.get(declaration);
  if (lineEndingOnly) comparable.set(declaration, after.get(declaration));
  const rows = reviewPublishedMethods({[corpusOwner]: inputs}, comparable, after);
  const affected = rows.filter(row => row.changed.length).map(row => row.method);
  return {owner: corpusOwner, lineEndingOnly: lineEndingOnly ? [declaration] : [], rows, rule: {affected, reuse: rows.filter(row => !row.changed.length).map(row => row.method)}};
}

export function bindPublishedCorpusReview({baselineVersion, originalRoot, currentSource, currentRelease, read}) {
  if (!/^0\.\d+\.\d+$/u.test(baselineVersion)) throw Error('CORPUS_SCOPE_BASELINE');
  const parse = bytes => JSON.parse(bytes.toString('utf8').replace(/^\uFEFF/, ''));
  const release = componentInputMap(parse(currentRelease));
  const sealPath = catalogPrefix(catalogPathOf(release)) + baselineVersion + '/reports/component/invocation-originals.json';
  const sealBytes = read(sealPath);
  if (digest(sealBytes) !== release.get(sealPath)) throw Error('CORPUS_SCOPE_ORIGINALS_SEAL');
  const seal = parse(sealBytes);
  const rows = seal.collections?.filter(row => row.group === group);
  if (seal.schemaVersion !== 1 || seal.status !== 'PASS' || rows?.length !== 1) throw Error('CORPUS_SCOPE_ORIGINALS_SEAL');
  const original = rows[0];
  const evidence = (file, sha256) => {
    const bytes = fs.readFileSync(path.join(originalRoot, group, file));
    if (digest(bytes) !== sha256) throw Error('CORPUS_SCOPE_ORIGINAL: ' + file);
    return bytes;
  };
  const checkpoint = parse(evidence('invocation-checkpoint.json', original.checkpointSha256));
  evidence('component-report.html', original.reportSha256);
  evidence('source-provenance.json', original.provenanceSha256);
  const priorSource = fs.readFileSync(path.join(originalRoot, 'source-inputs.json'));
  const priorRelease = fs.readFileSync(path.join(originalRoot, 'release-inputs.json'));
  const context = checkpoint.sourceContext;
  if (checkpoint.schemaVersion !== 1 || checkpoint.kind !== 'COMPONENT_INVOCATION_CHECKPOINT'
      || checkpoint.suite !== suite || checkpoint.provenanceSha256 !== original.provenanceSha256
      || checkpoint.invocations?.length !== original.invocations || context?.includeReleasePayload !== true
      || context.sourceFingerprint !== original.sourceFingerprint || context.sourceFingerprint !== digest(priorSource)
      || context.releaseFingerprint !== original.releaseFingerprint || context.releaseFingerprint !== digest(priorRelease)) {
    throw Error('CORPUS_SCOPE_ORIGINAL_CONTEXT');
  }
  const analysis = reviewCorpusInvocations(componentInputMap(parse(priorSource)), currentSource, read);
  const review = {schemaVersion: 1, suite, baselineVersion, previousSourceSha256: context.sourceFingerprint,
    previousReleaseSha256: context.releaseFingerprint, currentSourceSeal: publishedSourceSeal(currentSource),
    currentReleaseSha256: digest(currentRelease), checkpointSha256: original.checkpointSha256,
    reportSha256: original.reportSha256, rules: {[corpusOwner]: analysis.rule}};
  const prefix = '/[class:' + corpusOwner + ']/[method:';
  const invocations = checkpoint.invocations.filter(row => row.id.includes(prefix));
  const parameter = '(atf.android.evidence.component.ComponentInputs)]';
  const expected = Object.keys(methods).sort().map(method => prefix + method + parameter);
  if (JSON.stringify(invocations.map(row => row.id.slice(row.id.indexOf(prefix))).sort()) !== JSON.stringify(expected)) {
    throw Error('CORPUS_SCOPE_ORIGINAL_METHODS');
  }
  const decisions = invocations.map(row => ({id: row.id, prior: row.outcome, decision: catalogRepairDecision(review, row)}));
  return {kind: 'CORPUS_PUBLISHED_INVOCATION_REVIEW', group, ...analysis, review, decisions,
    provenanceSha256: original.provenanceSha256, archiveSha256: seal.sha256};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const args = process.argv.slice(2);
    const root = fileURLToPath(new URL('../../', import.meta.url));
    const read = file => fs.readFileSync(path.join(root, file));
    const inventory = file => componentInputMap(JSON.parse(fs.readFileSync(file, 'utf8').replace(/^\uFEFF/, '')));
    if (args[0] === '--published' && args.length === 5) {
      const [, baselineVersion, originalRoot, sourceFile, releaseFile] = args;
      console.log(JSON.stringify(bindPublishedCorpusReview({baselineVersion, originalRoot,
        currentSource: inventory(sourceFile), currentRelease: fs.readFileSync(releaseFile), read}), null, 2));
    } else if (args.length === 2) {
      const [prior, current] = args;
      const review = reviewCorpusInvocations(inventory(prior), inventory(current), read);
      console.log(JSON.stringify({kind: 'CORPUS_INVOCATION_SCOPE', ...review}, null, 2));
    } else {
      throw Error('Use <original-source> <candidate-source> or --published <version> <original-root> <candidate-source> <candidate-catalog>');
    }
  } catch (error) { console.error(error.message); process.exitCode = 1; }
}
