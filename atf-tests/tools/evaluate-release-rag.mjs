import {linksToTestingStrategy} from './release-report-navigation.mjs';
import {atfCollections, atfComponentGroups, hasAtfCollections, releaseSnapshotRequired} from './atf-component-ownership.mjs';
import {verifyQualificationContext} from './component-qualification-context.mjs';
import {verifyComponentReuseBinding} from './component-reuse-binding.mjs';
import {isAttemptPath, recoveryArtifactRows, readRecoveryArtifacts, requireFinalRecoveryPaths,
  requiresFinalRecoveryEvidence} from './component-recovery-artifacts.mjs';
import {componentInputMap, digest, inputFingerprint, safeRelative} from './source-input-identity.mjs';
export {componentInputMap, digest, inputFingerprint} from './source-input-identity.mjs';
import {createHash} from 'node:crypto';
import {createReadStream, lstatSync, realpathSync} from 'node:fs';
import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {isDeepStrictEqual} from 'node:util';
import {androidExecutionProfile, e2ePaths, scenarioFor, signedExecutionProfileSince} from './android-e2e-contract.mjs';
import {readE2eEvidence} from './android-e2e-evidence.mjs';
import {QualificationTiming} from './release-timing.mjs';
import {evidenceFreshness} from './release-evidence-freshness.mjs';
import {androidAppBuild, componentEvidenceScope, gameCoreBuild, rulesTestInputsBaseline} from './component-evidence-scope.mjs';
import {createAtfDependencySelection} from './atf-component-dependencies.mjs';
import {sourceCheckFiles, verifyDocumentationDrift} from './component-source-check.mjs';
import {deriveReleaseTestScope, gitAttributesPath, isOnlyAndroidVersionChange} from './release-test-scope.mjs';
import {readVisualContractSources} from './visual-contract-sources.mjs';
import {catalogVersions, expectedEdition, githubRetentionPolicy, githubRetentionProblems} from './github-release-retention.mjs';
import {catalogPathOf, catalogPrefix, commitId} from './git-snapshot-blobs.mjs';
import {verifyPublishedGithubDossiers} from './release-git-payload.mjs';
import {documentationEditionsPolicy, matchesDocumentationEditionsPolicy, verifyReviewedDocumentation} from './documentation-editions.mjs';

import {releaseVersionPattern as VERSION, releaseVersionAtLeast, releaseIncrementAllowed} from './release-version.mjs';
const HASH = /^[0-9a-f]{64}$/;
const COMMIT = /^[0-9a-f]{40}$/;
const STATUSES = new Set(['PASS', 'FAIL', 'BLOCKED', 'NOT_RUN', 'NOT_APPLICABLE', 'NOT_IMPLEMENTED']);
const REQUIRED_ANDROID_COMPONENT_GROUPS = [
  'atf-validation', 'atf-test-android', 'atf-tests',
  'whist-lab-app-bidding', 'whist-lab-app-commands',
  'whist-lab-app-display', 'whist-lab-app-history'
];

function componentGroupsRequiredForVersion(policy, platform, version) {
  const configuredBase = policy.ragEvaluator?.requiredComponentGroupsByPlatform?.[platform];
  const configuredIntroduced = policy.ragEvaluator?.introducedComponentGroupsByPlatform?.[platform];
  const base = Array.isArray(configuredBase) ? configuredBase : [];
  const introduced = Array.isArray(configuredIntroduced) ? configuredIntroduced : [];
  return [...new Set([...base, ...introduced
    .filter(item => item && releaseVersionAtLeast(version, item.sinceReleaseVersion))
    .map(item => item.group)])];
}

function componentRunRows(run) {
  const results = run?.results;
  return run?.kind === 'live-source-components' && Array.isArray(results)
      && results.length > 0 && results.every(row => typeof row?.module === 'string' && Number.isInteger(row.exitCode))
      && new Set(results.map(row => row.module)).size === results.length;
}

function stableComponentRun(run) {
  const results = run?.results;
  if (!componentRunRows(run) || run.sourceStable !== true) return false;
  return run.status === (results.every(row => row.exitCode === 0) ? 'PASS' : 'FAIL');
}

export function verifyComponentOrigin(inputs, run, provenance, inputManifest = 'source-inputs.json', sourceCheck) {
  const sourceSet = componentInputMap(inputs.value);
  const matchesInputs = receipt => receipt?.kind === 'live-source-components'
      && receipt.sourceFingerprint === inputs.sha256 && receipt.inputCount === sourceSet.size
      && receipt.inputManifest === inputManifest;
  if (!matchesInputs(run) || !componentRunRows(run)
      || !matchesInputs(provenance.value) || run.provenanceReceiptSha256 !== provenance.sha256)
    throw Error('The provenance receipt or root run does not match the input manifest.');
  if ([run, provenance.value].some(row => row.schemaVersion !== undefined && row.schemaVersion !== 1)
      && ![run, provenance.value].every(row => row.schemaVersion === 2 && row.qualificationContext
        && row.releaseInputManifest === 'release-inputs.json' && /^[a-f\d]{64}$/.test(row.releaseFingerprint ?? ''))) {
    throw Error('COMPONENT_CONTEXT_DECLARATION');
  }
  const readmission = stableComponentRun(run) ? null : verifyDocumentationDrift(inputs, run, provenance, sourceCheck);
  return {sourceSet, sourceFingerprint: inputs.sha256, run, provenance, ...(readmission ? {readmission} : {})};
}

export function verifyReleaseInputs(origin, document) {
  if (!document || ![origin.run, origin.provenance.value].every(receipt =>
    receipt.releaseInputManifest === 'release-inputs.json' && receipt.releaseFingerprint === document.sha256)) {
    throw Error('COMPONENT_RELEASE_SNAPSHOT_BINDING');
  }
  const files = componentInputMap(document.value);
  let catalog;
  try { catalog = catalogPathOf(files); }
  catch { throw Error('COMPONENT_RELEASE_SNAPSHOT_INVENTORY'); }
  if ([...files.keys()].some(file => !file.startsWith(catalogPrefix(catalog)))) {
    throw Error('COMPONENT_RELEASE_SNAPSHOT_INVENTORY');
  }
  origin.qualificationContext = verifyQualificationContext(origin, document);
  return files;
}

export function verifyComponentExecution(origin, name, execution, tests, reportHash) {
  const receipt = origin.run.results.find(row => row.module === name);
  if (hasAtfCollections(origin.sourceSet) && name.startsWith('atf-tests')) {
    const owner = atfCollections.find(row => row.group === name);
    if (!owner || execution?.suite !== owner.suite || !Array.isArray(execution.invocations)
        || execution.invocations.length !== tests
        || new Set(execution.invocations.map(row => row.id)).size !== tests
        || execution.invocations.some(row => row.outcome !== 'PASS')
        || execution.junitIdentitySha256 !== digest(JSON.stringify(execution.invocations))) {
      throw Error('ATF_COLLECTION_IDENTITY_MISMATCH');
    }
  }
  const countsPass = execution?.outcomes?.PASS === tests
      && (execution.outcomes?.FAIL ?? 0) === 0 && (execution.outcomes?.ERROR ?? 0) === 0 && (execution.outcomes?.SKIP ?? 0) === 0;
  const receiptPass = Number.isSafeInteger(tests) && tests > 0 && execution?.kind === 'live-source-components' && execution.apkQualification === false
      && execution.tests === tests && countsPass
      && Array.isArray(execution.coverageErrors) && execution.coverageErrors.length === 0
      && Array.isArray(execution.containerFailures) && execution.containerFailures.length === 0
      && execution.provenanceSha256 === origin.provenance.sha256
      && execution.reportSha256 === reportHash
      && receipt?.exitCode === 0 && isDeepStrictEqual(receipt.receipt, execution);
  if (!receiptPass) throw Error('The execution receipt, invocation count or Extent hash does not match the root run.');
  recoveryArtifactRows(execution);
}

export function publishedComponentBindings(manifest) {
  if (manifest.qualification?.state !== 'PASS'
      || !['PUBLISHED', 'PUBLISHED_SITE'].includes(manifest.publication?.state)
      || !Array.isArray(manifest.integrity?.files)) return {};
  const entries = manifest.integrity.files;
  const hash = file => {
    const matches = entries.filter(row => row.path === file);
    return matches.length === 1 && HASH.test(matches[0].sha256) ? matches[0].sha256 : undefined;
  };
  return Object.fromEntries(Object.entries(manifest.qualification.auditedGroups ?? {}).flatMap(([name, group]) => {
    const provenance = group.componentEvidenceOrigin;
    const directory = 'reports/component/' + name + '/';
    if (!/^[a-z0-9][a-z0-9-]{0,79}$/.test(name) || !HASH.test(provenance ?? '')
        || group.report !== directory + 'component-report.html' || !Number.isSafeInteger(group.tests) || group.tests < 1
        || group.failures !== 0 || group.errors !== 0 || group.skipped !== 0) return [];
    const report = hash(group.report), execution = hash(directory + 'execution.json');
    const origin = 'reports/component/snapshots/' + provenance + '/';
    const inputs = hash(origin + 'source-inputs.json');
    if (!report || !execution || !inputs || hash(origin + 'source-provenance.json') !== provenance) return [];
    return [[name, {provenance, inputs, execution, report, tests: group.tests}]];
  }));
}

export function matchesPublishedComponent(binding, origin, execution, reportSha256) {
  return Boolean(binding && binding.provenance === origin.provenance.sha256 && binding.inputs === origin.sourceFingerprint
    && binding.tests === execution.value.tests && binding.execution === execution.sha256 && binding.report === reportSha256);
}

// A small strict JSON reader keeps duplicate keys and trailing data from changing a receipt silently.
class StrictJsonReader {
  constructor(text) { this.text = text; this.at = 0; this.line = 1; this.lines = new Map(); }
  parse(lineDepth) {
    const value = this.value('', lineDepth); this.space();
    if (this.at !== this.text.length) throw Error('JSON_TRAILING_DATA');
    return {value, lines: this.lines};
  }
  space() { while (this.at < this.text.length && /\s/.test(this.text[this.at])) this.advance(); }
  advance() { if (this.text[this.at++] === '\n') this.line++; }
  string() {
    const start = this.at, startLine = this.line;
    if (this.text[this.at] !== '"') throw Error('JSON_STRING');
    this.advance();
    while (this.at < this.text.length) {
      const char = this.text[this.at];
      if (char === '"') { this.advance(); return {value: JSON.parse(this.text.slice(start, this.at)), line: startLine}; }
      if (char === '\\') { this.advance(); if (this.at >= this.text.length) break; this.advance(); continue; }
      if (char < ' ') throw Error('JSON_CONTROL_CHARACTER');
      this.advance();
    }
    throw Error('JSON_UNTERMINATED_STRING');
  }
  value(pointer, lineDepth) {
    this.space(); const char = this.text[this.at];
    if (char === '{') {
      this.advance(); this.space(); const object = Object.create(null); const seen = new Set();
      if (this.text[this.at] === '}') { this.advance(); return object; }
      while (true) {
        this.space(); const key = this.string();
        if (seen.has(key.value)) throw Error('JSON_DUPLICATE_KEY:' + key.value);
        seen.add(key.value); this.space();
        if (this.text[this.at++] !== ':') throw Error('JSON_COLON');
        const child = lineDepth > 0 ? pointer + '/' + key.value.replaceAll('~', '~0').replaceAll('/', '~1') : '';
        if (lineDepth > 0) this.lines.set(child, key.line);
        object[key.value] = this.value(child, lineDepth - 1); this.space();
        const next = this.text[this.at];
        if (next === '}') { this.advance(); return object; }
        if (next !== ',') throw Error('JSON_OBJECT_SEPARATOR');
        this.advance();
      }
    }
    if (char === '[') {
      this.advance(); this.space(); const array = [];
      if (this.text[this.at] === ']') { this.advance(); return array; }
      while (true) {
        array.push(this.value(lineDepth > 0 ? pointer + '/' + array.length : '', lineDepth - 1)); this.space();
        const next = this.text[this.at];
        if (next === ']') { this.advance(); return array; }
        if (next !== ',') throw Error('JSON_ARRAY_SEPARATOR');
        this.advance();
      }
    }
    if (char === '"') return this.string().value;
    const rest = this.text.slice(this.at);
    for (const [token, value] of [['true', true], ['false', false], ['null', null]]) {
      if (rest.startsWith(token)) { for (let i = 0; i < token.length; i++) this.advance(); return value; }
    }
    const number = rest.match(/^-?(?:0|[1-9][0-9]*)(?:\.[0-9]+)?(?:[eE][+-]?[0-9]+)?/);
    if (number) { for (let i = 0; i < number[0].length; i++) this.advance(); return Number(number[0]); }
    throw Error('JSON_VALUE');
  }
}

export const inlinePngCount = html => [...html.matchAll(/data:image\/png;base64,/g)].length;
const posix = value => value.split(path.sep).join('/');
function hasCredentialField(value) {
  if (!value || typeof value !== 'object') return false;
  return Object.entries(value).some(([key, child]) =>
    /authorization|token|cookie|password|secret|credential/i.test(key) || hasCredentialField(child));
}
function inside(root, relative) {
  const safe = safeRelative(relative), result = path.resolve(root, ...safe.split('/'));
  if (!result.startsWith(root + path.sep)) throw Error('PATH_ESCAPE:' + relative);
  return result;
}
function isWithin(parent, child) { return child === parent || child.startsWith(parent + path.sep); }
function lineCount(text) { return text.split('\n').length; }

export async function strictJson(file, {lineDepth = Infinity} = {}) {
  if ((await fs.lstat(file)).isSymbolicLink()) throw Error('JSON_SYMLINK:' + file);
  const bytes = await fs.readFile(file); const text = bytes.toString('utf8');
  const parsed = new StrictJsonReader(text).parse(lineDepth);
  return {value: parsed.value, lines: parsed.lines, bytes, sha256: digest(bytes), text};
}
function requireRegularSegment(entry, leaf, relative) {
  if (entry.isSymbolicLink() || (leaf ? !entry.isFile() : !entry.isDirectory())) throw Error('INVALID_FILE:' + relative);
}
export async function regularFile(root, relative) {
  const file = inside(root, relative), segments = safeRelative(relative).split('/');
  let current = root;
  for (let index = 0; index < segments.length; index++) {
    current = path.join(current, segments[index]);
    requireRegularSegment(await fs.lstat(current), index === segments.length - 1, relative);
  }
  const real = await fs.realpath(file);
  if (!isWithin(root, real)) throw Error('INVALID_FILE:' + relative);
  return file;
}

function snapshotRegularFile(root, relative) {
  const file = inside(root, relative), segments = safeRelative(relative).split('/');
  let current = root;
  // Avoid a thread-pool handoff for each segment. File reads still use the bounded async readers.
  for (let index = 0; index < segments.length; index++) {
    current = path.join(current, segments[index]);
    requireRegularSegment(lstatSync(current), index === segments.length - 1, relative);
  }
  if (!isWithin(root, realpathSync.native(file))) throw Error('INVALID_FILE:' + relative);
  return file;
}
export async function readApkArtifact(root, release) {
  const apkPath = release.apkRelativePath ?? release.apkName;
  const sidecarPath = apkPath + '.sha256';
  const bytes = await fs.readFile(await regularFile(root, apkPath));
  const sha256 = digest(bytes);
  if (bytes.length !== release.apkBytes || sha256 !== release.apkSha256) throw Error('APK_BYTES_OR_HASH:' + apkPath);
  const sidecar = await fs.readFile(await regularFile(root, sidecarPath));
  if (sidecar.toString('utf8').trim() !== sha256 + '  ' + path.posix.basename(apkPath)) throw Error('APK_CHECKSUM:' + sidecarPath);
  return {apk: {path: apkPath, bytes: bytes.length, sha256},
    sidecar: {path: sidecarPath, bytes: sidecar.length, sha256: digest(sidecar)}};
}

async function mapBounded(items, mapper) {
  const values = new Array(items.length);
  let next = 0;
  let failureIndex = items.length, failure;
  async function worker() {
    while (next < failureIndex) {
      const index = next++;
      try {
        values[index] = await mapper(items[index], index);
      } catch (error) {
        if (index < failureIndex) {
          failureIndex = index;
          failure = error;
        }
      }
    }
  }
  // Drain active checks and keep the first failure in input order.
  await Promise.all(Array.from({length: Math.min(4, items.length)}, () => worker()));
  if (failureIndex !== items.length) throw failure;
  return values;
}

export function sourceSnapshotFileProblems(source, sourceChecks) {
  return mapBounded(sourceChecks, async ({relative, sha256, problem}) => {
    if (problem !== undefined) return problem;
    try {
      const file = snapshotRegularFile(source, relative), actualHash = digest(await fs.readFile(file));
      if (actualHash !== sha256) return `Hash mismatch for ${relative}: manifest=${sha256}, source=${actualHash}`;
    } catch (error) { return `Missing or inaccessible source ${relative}: ${error.message}`; }
  });
}

async function inventory(root, ignoredDirectory, inspectPath = () => {}) {
  const found = [];
  async function visit(directory) {
    for (const entry of await fs.readdir(directory, {withFileTypes: true})) {
      const file = path.join(directory, entry.name);
      inspectPath(posix(path.relative(root, file)));
      if (entry.isSymbolicLink()) throw Error('SYMLINK:' + posix(path.relative(root, file)));
      if (entry.isDirectory()) {
        if (directory !== root || entry.name !== ignoredDirectory) await visit(file);
      }
      else if (entry.isFile()) found.push(posix(path.relative(root, file)));
      else throw Error('NON_REGULAR_ENTRY:' + posix(path.relative(root, file)));
    }
  }
  await visit(root); return found.sort();
}
export async function rejectAttemptDirectories(root) {
  await inventory(root, undefined, name => {
    if (isAttemptPath(name)) throw Error('RELEASE_ATTEMPTS_OUTSIDE_FINAL_DOSSIER:' + name);
  });
}

function addCheck(checks, code, pass, message, evidence = [], details = []) {
  const boundedDetails = details.length > 30
      ? [...details.slice(0, 30), `... ${details.length - 30} further details omitted; inspect the cited manifests.`]
      : details;
  checks.push({code, status: pass ? 'PASS' : 'BLOCKED', message, evidence, ...(boundedDetails.length ? {details: boundedDetails} : {})});
}
function summarizeListDiff(expected, actual, expectedLabel, actualLabel, limit = 30) {
  const expectedSet = new Set(expected), actualSet = new Set(actual);
  const differences = [
    ...expected.filter(value => !actualSet.has(value)).map(value => `${expectedLabel}-only: ${value}`),
    ...actual.filter(value => !expectedSet.has(value)).map(value => `${actualLabel}-only: ${value}`)
  ];
  return differences.length > limit
      ? [...differences.slice(0, limit), `... ${differences.length - limit} further differences omitted`]
      : differences;
}
function summarizeMapDiff(expected, actual, limit = 30) {
  const differences = [
    ...[...expected.keys()].filter(name => !actual.has(name)).map(name => `APK-source-only: ${name}`),
    ...[...actual.keys()].filter(name => !expected.has(name)).map(name => `component-source-only: ${name}`),
    ...[...expected.keys()].filter(name => actual.has(name) && actual.get(name) !== expected.get(name))
      .map(name => `SHA-256 mismatch: ${name} (APK=${expected.get(name)}, component=${actual.get(name)})`)
  ];
  return differences.length > limit
      ? [...differences.slice(0, limit), `... ${differences.length - limit} further differences omitted`]
      : differences;
}
function citation(file, sha256, jsonPointer = null, line = null) {
  return {path: file, sha256, ...(jsonPointer === null ? {} : {jsonPointer}), ...(line === null ? {} : {line})};
}

const scopePolicy = {
  selectionEntrypoint: 'atf-tests/tools/plan-release-tests.mjs',
  baseline: 'artifacts/index.json',
  sourceDiff: 'sha256-path-inventory',
  recomputedAtEvaluation: true,
  changedFlowRequiresSelectedE2e: true,
  componentOwnership: 'config/gradle-app-collections.properties',
  unchangedSuiteInputsMayReuse: true,
  dependencyChangesInvalidateConsumers: true,
  unknownInputsFailClosed: true,
  versionMetadataReuseRequiresExactReconstruction: true
};

export async function verifyGovernanceReleaseSnapshot(project, inputs) {
  if (!inputs) throw Error('COMPONENT_RELEASE_SNAPSHOT_REQUIRED');
  const releaseRoot = path.dirname(await regularFile(project, 'artifacts/index.json'));
  const paths = (await inventory(releaseRoot, 'runs')).map(file => 'artifacts/' + file);
  const differences = summarizeListDiff([...inputs.keys()], paths, 'receipt', 'catalog');
  if (differences.length) throw Error('COMPONENT_RELEASE_SNAPSHOT_CHANGED: ' + differences.join(', '));
  await mapBounded([...inputs], async ([file, expected]) => {
    const absolute = await regularFile(project, file);
    const hash = createHash('sha256');
    for await (const chunk of createReadStream(absolute, {highWaterMark: 1024 * 1024})) hash.update(chunk);
    if (hash.digest('hex') !== expected) throw Error('COMPONENT_RELEASE_SNAPSHOT_CHANGED: ' + file);
  });
}

async function sourceInventoryProblems(source, inputs) {
  const expected = [...inputs.keys()].sort(), actual = await inventory(source);
  return summarizeListDiff(expected, actual, 'manifest', 'snapshot');
}

async function readTestScope(project, source, version, candidateInputs, policy, selectDependencies) {
  const catalogFile = scopePolicy.baseline;
  const catalogDoc = await strictJson(await regularFile(project, catalogFile));
  const {currentVersion, versions} = catalogDoc.value;
  if (!VERSION.test(version) || catalogDoc.value.schemaVersion !== 2 || !Array.isArray(versions)
      || !versions.length || currentVersion !== versions[0] || new Set(versions).size !== versions.length
      || !versions.every((value, index) => VERSION.test(value)
        && (!index || releaseVersionAtLeast(versions[index - 1], value)))) throw Error('INVALID_RELEASE_CATALOG');
  const index = versions.indexOf(version);
  const newer = releaseVersionAtLeast(version, currentVersion) && !releaseVersionAtLeast(currentVersion, version);
  const baselineVersion = index >= 0 ? versions[index + 1] : newer ? currentVersion : undefined;
  if (!baselineVersion) throw Error('MISSING_BASELINE_FOR_VERSION:' + version);

  const directory = `artifacts/${baselineVersion}/`;
  const baselineFile = directory + 'release-validation.json';
  const baselineDoc = await strictJson(await regularFile(project, baselineFile));
  const baseline = baselineDoc.value;
  if (baseline.release?.versionName !== baselineVersion || baseline.qualification?.state !== 'PASS'
      || !['PUBLISHED', 'PUBLISHED_SITE'].includes(baseline.publication?.state)
      || !COMMIT.test(baseline.source?.sourceCommit ?? '')
      || baseline.source?.inputManifest !== 'reports/apk-inputs.json') throw Error('BASELINE_NOT_QUALIFIED:' + baselineVersion);

  const inputFile = directory + baseline.source.inputManifest;
  // This check cites only the top-level fingerprint in the inventory receipt.
  const baselineInputsDoc = await strictJson(await regularFile(project, inputFile), {lineDepth: 1});
  const previous = componentInputMap(baselineInputsDoc.value.files);
  const baselineFingerprint = inputFingerprint(previous);
  const entries = baseline.integrity?.files?.filter(entry => entry.path === baseline.source.inputManifest);
  if (entries?.length !== 1 || entries[0].bytes !== baselineInputsDoc.bytes.length
      || entries[0].sha256 !== baselineInputsDoc.sha256
      || baselineInputsDoc.value.sourceCommit !== baseline.source.sourceCommit
      || baselineInputsDoc.value.fingerprint !== baselineFingerprint
      || baseline.source.workingTreeFingerprint !== baselineFingerprint) throw Error('BASELINE_SOURCE_BINDING:' + baselineVersion);

  const buildPath = androidAppBuild;
  const buildText = candidateInputs.has(buildPath) && previous.has(buildPath) && candidateInputs.get(buildPath) !== previous.get(buildPath)
    ? await fs.readFile(await regularFile(source, buildPath), 'utf8') : null;
  const metadataOnly = isOnlyAndroidVersionChange(previous, candidateInputs, buildText, baseline.release, version, digest);
  const rulesBaselineSha256 = candidateInputs.has(gameCoreBuild)
    ? rulesTestInputsBaseline(candidateInputs, await fs.readFile(await regularFile(source, gameCoreBuild), 'utf8'), digest)
    : undefined;
  const groups = [...new Set([...componentGroupsRequiredForVersion(policy, 'android', version), ...atfComponentGroups(candidateInputs)])];
  if (!REQUIRED_ANDROID_COMPONENT_GROUPS.every(group => groups.includes(group))) throw Error('REQUIRED_COMPONENT_GROUPS_MISSING');
  const attributesText = previous.has(gitAttributesPath) && candidateInputs.has(gitAttributesPath)
      && previous.get(gitAttributesPath) !== candidateInputs.get(gitAttributesPath)
    ? await fs.readFile(await regularFile(source, gitAttributesPath), 'utf8') : null;
  const visualSources = await readVisualContractSources(project, source, baseline.source.sourceCommit, previous, candidateInputs);
  return {
    schemaVersion: 2, releaseVersion: version, catalogued: index >= 0,
    scope: {baselineVersion, baselineCommit: baseline.source.sourceCommit, baselineFingerprint,
      candidateFingerprint: inputFingerprint(candidateInputs)},
    ...deriveReleaseTestScope(previous, candidateInputs, groups, metadataOnly, visualSources, selectDependencies, rulesBaselineSha256, attributesText),
    ...(metadataOnly ? {androidVersionBaselineSha256: previous.get(buildPath),
      androidVersionComponentEvidence: publishedComponentBindings(baseline)} : {}),
    ...(rulesBaselineSha256 ? {rulesBaselineSha256} : {}),
    evidence: [citation(catalogFile, catalogDoc.sha256, '/versions', catalogDoc.lines.get('/versions')),
      citation(baselineFile, baselineDoc.sha256, '/source', baselineDoc.lines.get('/source')),
      citation(inputFile, baselineInputsDoc.sha256, '/fingerprint', baselineInputsDoc.lines.get('/fingerprint'))]
  };
}

export async function loadReleaseTestScope(project, source, version, rows) {
  const inputs = componentInputMap(rows);
  const differences = await sourceInventoryProblems(source, inputs);
  if (differences.length) throw Error('PINNED_SOURCE_INVENTORY: ' + differences.join(', '));
  for (const [relative, sha256] of inputs) {
    if (digest(await fs.readFile(await regularFile(source, relative))) !== sha256) throw Error('PINNED_SOURCE_HASH:' + relative);
  }
  const policy = (await strictJson(await regularFile(project, 'release-tools/config/release-platform-rag-policy.json'))).value;
  if (!isDeepStrictEqual({...policy.ragEvaluator?.testScope}, scopePolicy)) throw Error('RAG_TEST_SCOPE_POLICY');
  return readTestScope(project, source, version, inputs, policy, createAtfDependencySelection(source));
}

export async function loadGithubRetentionCatalog(project) {
  const read = async relative => {
    const doc = await strictJson(await regularFile(project, relative));
    return {value: doc.value, citation: citation(relative, doc.sha256, '/', 1)};
  };
  const catalog = await read(githubRetentionPolicy.catalog);
  const versions = catalogVersions(catalog.value);
  const editions = [], evidence = [catalog.citation];
  for (const version of versions) {
    const manifest = await read('artifacts/' + version + '/release-validation.json');
    editions.push(expectedEdition(version, manifest.value));
    evidence.push(manifest.citation);
  }
  const repository = editions[0].repository;
  if (editions.some(edition => edition.repository !== repository)) throw Error('RETENTION_REPOSITORY: catalog spans repositories');
  return {repository, catalogSha256: catalog.citation.sha256, editions, evidence};
}

export async function evaluateRelease({projectRoot, candidateDir, sourceRoot, planFile, outputFile, githubRetentionFile}) {
  const timing = new QualificationTiming();
  const project = await fs.realpath(projectRoot), candidate = await fs.realpath(candidateDir), source = await fs.realpath(sourceRoot);
  const out = path.resolve(outputFile), outParent = await fs.realpath(path.dirname(out));
  const output = path.join(outParent, path.basename(out));
  if ([project, candidate, source].some(root => isWithin(root, output))) throw Error('OUTPUT_MUST_BE_OUTSIDE_INPUTS');
  if (githubRetentionFile && await fs.realpath(githubRetentionFile).catch(() => path.resolve(githubRetentionFile)) === output) {
    throw Error('OUTPUT_MUST_BE_OUTSIDE_INPUTS');
  }
  if ((await fs.lstat(output).catch(error => error.code === 'ENOENT' ? null : Promise.reject(error)))?.isSymbolicLink()) throw Error('OUTPUT_SYMLINK');

  const checks = [];
  const recordCheck = (code, pass, message, sources, details) => {
    timing.checkpoint('rag.' + code.toLowerCase(), pass ? 'PASS' : 'BLOCKED');
    addCheck(checks, code, pass, message, sources, details);
  };
  const [manifestDoc, policyDoc, planDoc] = await Promise.all([
    strictJson(await regularFile(candidate, 'release-validation.json')),
    strictJson(await regularFile(project, 'release-tools/config/release-platform-rag-policy.json')),
    strictJson(planFile)
  ]);
  const manifest = manifestDoc.value, policy = policyDoc.value, plan = planDoc.value;
  const evidence = (pointer, doc = manifestDoc, relative = 'release-validation.json') =>
    [citation(relative, doc.sha256, pointer, doc.lines.get(pointer) ?? 1)];
  const planCitation = pointer => ({...citation('$report.qualificationPlan.contentBase64', planDoc.sha256, pointer,
    planDoc.lines.get(pointer) ?? 1), embedded: true, encoding: 'base64-utf8'});

  const releaseVersioning = policy.releaseVersioning;
  let currentReleasePattern = null;
  try {
    if (typeof releaseVersioning?.newReleasePattern === 'string') {
      currentReleasePattern = new RegExp(releaseVersioning.newReleasePattern);
    }
  } catch { /* Invalid policy is reported as a failed RAG_POLICY check below. */ }
  const releaseVersioningContract = releaseVersioning?.sinceRelease === '0.22.1'
      && releaseVersioning?.activeMajor === 0
      && releaseVersioning?.newReleaseFormat === '0.x.y'
      && releaseVersioning?.maintenanceIncrement === 'increase-y'
      && releaseVersioning?.featureOrContractIncrement === 'increase-x-and-reset-y-to-zero'
      && isDeepStrictEqual({...releaseVersioning?.transitionRules}, {
        maintenanceOrRefactor: 'patch-only', behaviorChange: 'minor-and-reset-patch',
        structuralOrReleaseChange: 'minor-and-reset-patch', majorReleaseRequires: 'explicit-policy-change'
      })
      && releaseVersioning?.stableMajorReservedUntil === '1.0.0'
      && releaseVersioning?.legacyTwoPartOrdering === '0.x-is-equivalent-to-0.x.0'
      && currentReleasePattern !== null
      && currentReleasePattern.test(releaseVersioning.sinceRelease);
  const policyContract = policy.schemaVersion === 1 && releaseVersioningContract
      && (!releaseVersionAtLeast(manifest.release?.versionName ?? '0.0.0', '0.21.10')
        || policy.localReleaseProjection?.entrypoint === 'atf-tests/tools/verify-release-git-snapshot.mjs'
          && policy.localReleaseProjection?.requiredOption === '--local-release'
          && policy.localReleaseProjection?.directory === 'artifacts'
          && policy.localReleaseProjection?.onlyCurrentPublishedVersion === true
          && policy.localReleaseProjection?.cleanupRequiresVerifiedProjection === true)
      && policy.ragEvaluator?.entrypoint === 'atf-tests/tools/evaluate-release-rag.mjs'
      && policy.releaseTools?.mavenModule === 'release-tools'
      && policy.releaseTools?.rootResolver === 'atf.release.tools.ReleaseProjectRoot'
      && policy.releaseTools?.advisoryRag?.entrypoint === 'release-tools/scripts/Invoke-ReleaseRag.ps1'
      && policy.releaseTools?.advisoryRag?.engine === policy.ragEvaluator.entrypoint
      && policy.releaseTools?.advisoryRag?.admissionGate === 'atf.release.tools.RagAdvisoryGate'
      && policy.releaseTools?.advisoryRag?.requiresHumanReview === true
      && policy.releaseTools?.advisoryRag?.maySign === false
      && policy.releaseTools?.advisoryRag?.mayPromote === false
      && policy.releaseTools?.advisoryRag?.mayPublish === false
      && policy.releaseTools?.evidenceGate === 'atf.release.tools.ReleaseEvidenceGate'
      && policy.releaseTools?.scripts?.apkBuildAndIdentity === 'release-tools/scripts/Build-SignedReleaseApk.ps1'
      && policy.releaseTools?.scripts?.javaGateExecutor === 'release-tools/scripts/Invoke-ReleaseToolsJavaGate.ps1'
      && policy.releaseTools?.scripts?.githubPublication === 'release-tools/scripts/Publish-GithubRelease.ps1'
      && policy.releaseTools?.scripts?.githubDownloadVerification === 'release-tools/scripts/Verify-GithubReleaseDownload.ps1'
      && policy.releaseTools?.scripts?.localReleaseSynchronization === 'release-tools/scripts/Sync-LocalRelease.ps1'
      && policy.releaseTools?.signing?.directory === 'release-tools/.atf-signing'
      && policy.releaseTools?.signing?.privateKeyIsLocalOnly === true
      && policy.releaseTools?.signing?.privateKeyInSourceInventory === false
      && policy.releaseTools?.signing?.certificateContinuityMustBeVerified === true
      && policy.releaseTools?.configuration?.policy === 'release-tools/config/release-platform-rag-policy.json'
      && policy.releaseTools?.configuration?.ownedByModule === true
      && policy.releaseTools?.configuration?.duplicatedAtProjectRoot === false
      && isDeepStrictEqual(policy.releaseTools?.configuration?.consumersReadSingleCopy,
        ['scripts/AtfAndroidPreflight.ps1', 'atf-tests/tools/evaluate-release-rag.mjs'])
      && isDeepStrictEqual({...policy.ragEvaluator?.testScope}, scopePolicy)
      && isDeepStrictEqual({...policy.ragEvaluator?.githubRetention}, githubRetentionPolicy)
      && isDeepStrictEqual({...policy.ragEvaluator?.evidenceFreshness}, evidenceFreshness)
      && policy.ragEvaluator?.preMavenSnapshot?.governanceRequiresReleaseInventoryForNewCandidates === true
      && policy.ragEvaluator?.onlyHumanReviewVerdict === 'READY_FOR_HUMAN_REVIEW'
      && policy.ragEvaluator?.doesNotPerformPromotionOrPublication === true
      && policy.ragEvaluator?.planSnapshot?.fileName === 'qualification-plan.json'
      && policy.ragEvaluator?.planSnapshot?.embeddedField === 'qualificationPlan.contentBase64'
      && policy.ragEvaluator?.planSnapshot?.encoding === 'base64-utf8'
      && policy.ragEvaluator?.planSnapshot?.preservesOriginalHash === true
      && policy.ragEvaluator?.planSnapshot?.citationPath === '$report.qualificationPlan.contentBase64'
      && policy.ragEvaluator?.outputMustBeOutsideInputs === true
      && policy.ragEvaluator?.publicReadmeSurface?.path === 'README.md'
      && policy.ragEvaluator?.publicReadmeSurface?.forbidRawSha256Digest === true
      && Array.isArray(policy.ragEvaluator?.requiredComponentGroupsByPlatform?.android)
      && REQUIRED_ANDROID_COMPONENT_GROUPS.every(name => policy.ragEvaluator.requiredComponentGroupsByPlatform.android.includes(name))
      && Array.isArray(policy.ragEvaluator?.introducedComponentGroupsByPlatform?.android)
      && policy.ragEvaluator.introducedComponentGroupsByPlatform.android.every(item => item
        && typeof item.group === 'string' && item.group.trim().length > 0
        && VERSION.test(item.sinceReleaseVersion ?? '')
        && !policy.ragEvaluator.requiredComponentGroupsByPlatform.android.includes(item.group))
      && new Set(policy.ragEvaluator.introducedComponentGroupsByPlatform.android.map(item => item.group)).size
        === policy.ragEvaluator.introducedComponentGroupsByPlatform.android.length
      && Array.isArray(policy.ragEvaluator?.platformGates?.androidBeforeHumanReview)
      && policy.ragEvaluator.platformGates.androidBeforeHumanReview.includes('signing')
      && Array.isArray(policy.ragEvaluator?.platformGates?.androidAfterPublication)
      && policy.ragEvaluator.platformGates.androidAfterPublication.includes('distributionDownload')
      && policy.ragEvaluator?.componentSourceBinding?.historicalReuseRequiresUnchangedSuiteInputs === true
      && policy.ragEvaluator?.componentSourceBinding?.eachExtentMustMatchExecutionReceipt === true
      && policy.ragEvaluator?.componentSourceBinding?.eachReceiptMustBindItsOriginalSourceFingerprint === true
      && policy.ragEvaluator?.componentSourceBinding?.provenanceReceipt === 'reports/component/source-provenance.json'
      && policy.ragEvaluator?.e2e?.notRunNeverMeansPass === true
      && policy.ragEvaluator?.e2e?.executionReceiptPattern === 'reports/e2e/{suite}/execution.json'
      && policy.ragEvaluator?.e2e?.receiptMustMatchManifestReleaseAndSource === true
      && policy.ragEvaluator?.e2e?.receiptMustMatchExtentHashAndOutcomes === true
      && policy.ragEvaluator?.e2e?.inlinePngCountMustMatchExtent === true
      && policy.ragEvaluator?.e2e?.inlinePngsMustDecode === true
      && policy.ragEvaluator?.e2e?.signedFlowExecutionProfileSince === signedExecutionProfileSince
      && policy.ragEvaluator?.e2e?.reportPathsUniqueAcrossScopes === true
      && policy.reportingContract?.owner === 'atf-reporting'
      && policy.reportingContract?.renderer === 'Extent'
      && policy.reportingContract?.oneCanonicalHtmlPerExecutedSuiteSelection === true
      && policy.reportingContract?.componentReportPathPattern === 'reports/component/{group}/component-report.html'
      && policy.reportingContract?.e2eReportPathPattern === 'reports/e2e/{suite}/report.html'
      && policy.reportingContract?.eachSuiteOwnsUniqueReportPath === true
      && policy.reportingContract?.everyExecutedSuiteRequiresInlinePngEvidence === true
      && policy.reportingContract?.componentAndE2eScopesRemainDistinct === true
      && policy.reportingContract?.exactJUnitIdentityAndOutcomeParity === true
      && policy.reportingContract?.junitXmlRole === 'temporary-independent-oracle'
      && policy.reportingContract?.duplicateJUnitXmlInFinalRelease === false
      && policy.reportingContract?.capturedImagesMustBeInlineBase64 === true
      && policy.reportingContract?.reportBindsQualifiedSourceSnapshot === true
      && isDeepStrictEqual({...policy.reportingContract?.schemaAdmission}, {
        qualificationSchemaField: 'qualification.schemaVersion',
        declarationField: 'qualification.reportSchema',
        requiredQualificationSchemaVersion: 3,
        canonicalValue: 'ATF_EXTENT_HTML_INLINE_BASE64_V1',
        legacyXmlValue: 'JUNIT_XML_ONLY',
        allowedUndeclaredQualificationSchemaVersions: [1, 2],
        allDeclaredReportsMustBeHtml: true,
        legacyXmlMayQualify: false
      })
      && policy.rules?.authenticatedDownloadChannels
      && typeof policy.rules.authenticatedDownloadChannels === 'object'
      && !Array.isArray(policy.rules.authenticatedDownloadChannels)
      && policy.rules.authenticatedDownloadChannels['GitHub API authenticated'] === 'HTTP_200'
      && policy.rules.authenticatedDownloadChannels['Browser MCP authenticated'] === 'COMPLETED_DOWNLOAD'
      && policy.rules?.ragMayExecuteCommands === false && policy.rules?.ragMayBuildOrSign === false
      && policy.rules?.ragMayPublish === false && policy.candidateLifecycle?.ragMayAdvanceLifecycle === false;
  recordCheck('RAG_POLICY', policyContract, policyContract
      ? 'The active policy restricts the evaluator to read-only checks and human review.' : 'The RAG policy is missing or permits an action outside the read-only contract.',
      [citation('release-tools/config/release-platform-rag-policy.json', policyDoc.sha256, '/ragEvaluator', policyDoc.lines.get('/ragEvaluator') ?? 1)]);

  const version = plan.releaseVersion;
  const versionUsesCurrentFormat = !releaseVersionAtLeast(version ?? '', policy.releaseVersioning?.sinceRelease ?? '999.999.999')
      || Boolean(currentReleasePattern?.test(version ?? ''));
  const validPlan = plan.schemaVersion === 2 && VERSION.test(version ?? '') && versionUsesCurrentFormat
      && ['LOCAL', 'TEST', 'PRODUCTION'].includes(plan.channel)
      && ['maintenanceOrRefactor', 'behaviorChange', 'structuralOrReleaseChange'].includes(plan.changeRisk)
      && Array.isArray(plan.declaredPlatforms) && plan.declaredPlatforms.length === 1 && plan.declaredPlatforms[0] === 'android'
      && Array.isArray(plan.componentGroups) && plan.componentGroups.length > 0
      && plan.componentGroups.every(name => typeof name === 'string' && name.trim().length > 0)
      && new Set(plan.componentGroups).size === plan.componentGroups.length
      && typeof plan.userFlowChanged === 'boolean'
      && plan.e2e && ['PASS', 'NOT_RUN', 'NOT_APPLICABLE'].includes(plan.e2e.status)
      && (plan.e2e.status === 'PASS'
        ? Array.isArray(plan.e2e.groups) && plan.e2e.groups.length > 0
          && plan.e2e.groups.every(name => typeof name === 'string' && name.length > 0)
          && new Set(plan.e2e.groups).size === plan.e2e.groups.length
        : typeof plan.e2e.rationale === 'string' && plan.e2e.rationale.trim().length >= 12);
  recordCheck('PLAN_SCHEMA', validPlan, validPlan ? 'The plan pins the version, platform, risk, components and E2E decision.' : 'The plan is missing, incomplete or contains an invalid enum.',
      [planCitation('/schemaVersion')]);

  const versionMatches = validPlan && manifest.release?.versionName === version
      && path.basename(candidate) === version;
  recordCheck('RELEASE_IDENTITY', versionMatches, versionMatches ? 'The plan, manifest and directory identify the same version.' : 'The candidate version differs between the plan, manifest and directory name.', evidence('/release/versionName'));

  const manifestPlatforms = manifest.release?.platforms ?? (manifest.release?.artifactKind === 'apk'
      || (manifest.release?.apkName && policy.rules?.legacyApkManifestPlatforms?.includes('android')) ? ['android'] : []);
  const selectedPlatforms = Array.isArray(plan.declaredPlatforms) ? plan.declaredPlatforms : [];
  const declaredPlatforms = Array.isArray(manifestPlatforms) ? manifestPlatforms : [];
  const platformMatches = validPlan && JSON.stringify([...declaredPlatforms].sort()) === JSON.stringify([...selectedPlatforms].sort());
  recordCheck('PLATFORM_SCOPE', platformMatches, platformMatches ? 'The declared Android platform matches the manifest.' : 'The plan and manifest declare different platforms.', evidence('/release'));

  const qualificationPass = manifest.qualification?.state === 'PASS';
  recordCheck('QUALIFICATION_STATE', qualificationPass,
      qualificationPass ? 'The manifest declares PASS for the recorded qualification.' : 'Manifest qualification is not PASS.', evidence('/qualification/state'));

  const schemaAdmission = policy.reportingContract?.schemaAdmission ?? {};
  const qualificationSchemaVersion = manifest.qualification?.schemaVersion;
  const reportSchema = manifest.qualification?.reportSchema;
  const declaredReports = [
    ...Object.entries(manifest.qualification?.auditedGroups ?? {}).map(([name, group]) => ['component', name, group]),
    ...Object.entries(manifest.qualification?.e2eGroups ?? {}).map(([name, group]) => ['e2e', name, group])
  ];
  const nonHtmlReports = declaredReports.filter(([, , group]) =>
    typeof group?.report !== 'string' || !/\.html$/i.test(group.report));
  const canonicalReportSchema = reportSchema === schemaAdmission.canonicalValue;
  const compatibleUndeclaredSchema = reportSchema === undefined
      && schemaAdmission.allowedUndeclaredQualificationSchemaVersions?.includes(qualificationSchemaVersion) === true;
  const schemaDeclarationOkay = (canonicalReportSchema || compatibleUndeclaredSchema)
      && declaredReports.length > 0 && nonHtmlReports.length === 0
      && Number.isSafeInteger(qualificationSchemaVersion) && qualificationSchemaVersion > 0;
  const schemaProblems = [];
  if (reportSchema === schemaAdmission.legacyXmlValue) {
    schemaProblems.push('LEGACY_XML_MODE_CANNOT_QUALIFY_EXTENT_HTML');
  } else if (reportSchema !== undefined && !canonicalReportSchema) {
    schemaProblems.push(`UNSUPPORTED_REPORT_SCHEMA:${String(reportSchema)}`);
  } else if (reportSchema === undefined && !compatibleUndeclaredSchema) {
    schemaProblems.push(`REPORT_SCHEMA_REQUIRED_FOR_QUALIFICATION_SCHEMA:${schemaAdmission.requiredQualificationSchemaVersion}`);
  }
  if (declaredReports.length === 0) schemaProblems.push('DECLARED_REPORTS_MISSING');
  for (const [scope, name, group] of nonHtmlReports) {
    schemaProblems.push(`NON_HTML_REPORT:${scope}/${name}:${group?.report ?? 'missing'}`);
  }
  recordCheck('REPORT_SCHEMA_ADMISSION', schemaDeclarationOkay,
      schemaDeclarationOkay
        ? canonicalReportSchema
          ? 'The declared inline-HTML Extent schema matches the qualification schema and every declared report path.'
          : 'A legacy manifest without reportSchema is accepted only for a compatible qualification schema with HTML reports.'
        : 'The reporting schema is missing, unknown, or inconsistent with the declared report paths.',
      [...evidence('/qualification/schemaVersion'), ...evidence('/qualification/reportSchema'),
        ...evidence('/qualification/auditedGroups'), ...evidence('/qualification/e2eGroups'),
        citation('release-tools/config/release-platform-rag-policy.json', policyDoc.sha256,
          '/reportingContract/schemaAdmission', policyDoc.lines.get('/reportingContract/schemaAdmission') ?? 1)],
      schemaProblems);

  const payloadEntries = manifest.integrity?.files;
  let payloadOkay = Array.isArray(payloadEntries) && payloadEntries.length > 0, payloadProblem = null;
  const declared = new Map();
  if (payloadOkay) {
    try {
      for (const item of payloadEntries) {
        const relative = safeRelative(item.path);
        if (relative === 'release-validation.json' || declared.has(relative) || !HASH.test(item.sha256 ?? '')
            || !Number.isSafeInteger(item.bytes) || item.bytes < 0) throw Error('INVALID_RECEIPT_ENTRY:' + relative);
        declared.set(relative, item);
      }
      requireFinalRecoveryPaths(version, declared.keys());
      await mapBounded([...declared], async ([relative, item]) => {
        const file = await regularFile(candidate, relative), bytes = await fs.readFile(file);
        if (bytes.length !== item.bytes || digest(bytes) !== item.sha256) throw Error('PAYLOAD_MISMATCH:' + relative);
      });
      const actual = await inventory(candidate, undefined, file => requireFinalRecoveryPaths(version, [file]));
      const expected = ['release-validation.json', ...declared.keys()].sort();
      payloadOkay = actual.length === expected.length && actual.every((name, index) => name === expected[index]);
      if (!payloadOkay) payloadProblem = summarizeListDiff(expected, actual, 'expected', 'actual');
    } catch (error) { payloadOkay = false; payloadProblem = [error.message]; }
  }
  if (!Array.isArray(payloadEntries) || payloadEntries.length === 0) payloadProblem = ['integrity.files is missing or empty.'];
  if (releaseVersionAtLeast(manifest.release?.versionName ?? '0.0.0','0.29.5')) {
    const navigation = 'reports/README.md';
    payloadProblem ??= [];
    const guide = await regularFile(candidate,navigation).then(file => fs.readFile(file)).catch(error => {
      payloadProblem.push('REPORT_STRATEGY_MISSING: ' + error.message);
      return null;
    });
    if (guide && !linksToTestingStrategy(guide.toString('utf8')))
      payloadProblem.push('REPORT_STRATEGY_LINK: ' + navigation);
    payloadOkay = payloadOkay && Boolean(guide) && !payloadProblem.length;
  }
  recordCheck('PAYLOAD_INTEGRITY', payloadOkay, payloadOkay ? 'The candidate inventory and SHA-256 match the receipt.' : 'Receipt-ul nu descrie exact payload-ul existent.', evidence('/integrity'), payloadProblem ?? []);

  let sourceOkay = false, inputDoc, inputRel = manifest.source?.inputManifest;
  const sourceProblems = [];
  try {
    inputDoc = await timing.measure('rag.source_snapshot.manifest', async () =>
      strictJson(await regularFile(candidate, inputRel), {lineDepth: 1}));
    const rows = inputDoc.value.files;
    if (!Array.isArray(rows) || rows.length === 0) sourceProblems.push('The input manifest does not contain a nonempty files array.');
    const sortedRows = [...rows].sort((left, right) => left.path < right.path ? -1 : left.path > right.path ? 1 : 0);
    const ordinalOrder = rows.every((row, index) => row.path === sortedRows[index].path);
    if (!ordinalOrder) sourceProblems.push(`The input manifest is not in ordinal order; the first mismatch is at index ${rows.findIndex((row, index) => row.path !== sortedRows[index]?.path)}.`);
    const fingerprint = digest(Buffer.from(sortedRows.map(row => `${safeRelative(row.path)}\t${row.sha256}\n`).join(''), 'utf8'));
    const sourceCommit = manifest.source?.sourceCommit;
    if (manifest.source?.fingerprintFormat !== 'SHA-256 of UTF-8 ordinal-sorted path TAB sha256 LF records') sourceProblems.push('The fingerprint format in release-validation.json is invalid.');
    if (!COMMIT.test(sourceCommit ?? '') || inputDoc.value.sourceCommit !== sourceCommit) sourceProblems.push('The source-manifest commit is missing, invalid or inconsistent between receipts.');
    if (!HASH.test(manifest.source?.workingTreeFingerprint ?? '') || fingerprint !== inputDoc.value.fingerprint
        || fingerprint !== manifest.source.workingTreeFingerprint) sourceProblems.push('The calculated fingerprint differs from the input manifest or release fingerprint.');
    const seen = new Set();
    const sourceChecks = rows.map(row => {
      let relative;
      try { relative = safeRelative(row.path); }
      catch (error) { return {problem: error.message}; }
      if (seen.has(relative)) return {problem: `Duplicate source-manifest entry: ${relative}`};
      seen.add(relative);
      if (!HASH.test(row.sha256 ?? '')) return {problem: `Invalid SHA-256 in source manifest: ${relative}`};
      return {relative, sha256: row.sha256};
    });
    const fileProblems = await timing.measure('rag.source_snapshot.file_validation', () =>
      sourceSnapshotFileProblems(source, sourceChecks), problems => problems.some(problem => problem !== undefined) ? 'BLOCKED' : 'PASS');
    for (const problem of fileProblems) if (problem !== undefined) sourceProblems.push(problem);
    const inventoryProblems = await timing.measure('rag.source_snapshot.inventory', () =>
      sourceInventoryProblems(source, componentInputMap(rows)), problems => problems.length ? 'BLOCKED' : 'PASS');
    sourceProblems.push(...inventoryProblems);
    sourceOkay = sourceProblems.length === 0;
  } catch (error) { sourceOkay = false; sourceProblems.push(`The source manifest cannot be read: ${error.message}`); }
  recordCheck('SOURCE_SNAPSHOT', sourceOkay,
      sourceOkay ? 'The commit, input manifest, fingerprint and source files match.' : 'The source snapshot cannot be reconstructed from the pinned manifest.',
      [...evidence('/source'), ...(inputDoc ? [citation(posix(path.relative(candidate, path.join(candidate, inputRel))), inputDoc.sha256, '/fingerprint', inputDoc.lines.get('/fingerprint') ?? 1)] : [])], sourceProblems);

  let testScope;
  const diffProblems = [];
  const diffEvidence = [planCitation('/scope')];
  const releaseSet = sourceOkay ? componentInputMap(inputDoc.value.files) : null;
  const selectDependencies = createAtfDependencySelection(source);
  if (releaseSet) {
    try {
      testScope = await readTestScope(project, source, version, releaseSet, policy, selectDependencies);
      diffEvidence.push(...testScope.evidence, citation(inputRel, inputDoc.sha256, '/fingerprint', inputDoc.lines.get('/fingerprint') ?? 1));
      if (!isDeepStrictEqual({...plan.scope}, testScope.scope)) diffProblems.push('The declared published-source and candidate binding differs from the calculated diff.');
      if (testScope.userFlowChanged && plan.userFlowChanged !== true) diffProblems.push('The diff changes user flows but the plan declares an unchanged flow.');
      if (testScope.userFlowChanged && plan.changeRisk === 'maintenanceOrRefactor') diffProblems.push('The declared risk does not cover the calculated flow change.');
    } catch (error) { diffProblems.push(error.message); }
  } else diffProblems.push('Calculation requires a valid source snapshot.');
  recordCheck('DIFF_SCOPE', Boolean(testScope) && diffProblems.length === 0,
      diffProblems.length ? 'The declared selection cannot be justified by the diff.' : 'Selection was recalculated from the source inventories.',
      diffEvidence, diffProblems);

  const versionTransitionApplies = releaseVersionAtLeast(version ?? '', policy.releaseVersioning?.sinceRelease ?? '999.999.999');
  const versionTransitionOkay = !versionTransitionApplies || Boolean(testScope
      && releaseIncrementAllowed(testScope.scope.baselineVersion, version, plan.changeRisk));
  recordCheck('VERSION_TRANSITION', versionTransitionOkay,
      versionTransitionOkay ? 'The version follows the risk-allowed increment from the last qualified version.'
        : 'The version violates the risk-allowed patch/minor increment or the baseline could not be reconstructed.',
      diffEvidence, versionTransitionOkay ? [] : [
        `baseline=${testScope?.scope?.baselineVersion ?? 'missing'}, candidate=${version ?? 'missing'}, risk=${plan.changeRisk ?? 'missing'}`
      ]);

  const readmePolicy = policy.ragEvaluator?.publicReadmeSurface;
  let readmeOkay = false;
  const readmeProblems = [];
  const readmeEvidence = [];
  try {
    const relative = safeRelative(readmePolicy?.path);
    if (!Array.isArray(inputDoc?.value?.files) || !inputDoc.value.files.some(row => row.path === relative)) {
      readmeProblems.push('The main README is missing from the pinned source manifest.');
    }
    const file = await regularFile(source, relative);
    const bytes = await fs.readFile(file);
    const text = bytes.toString('utf8');
    const match = /\b[0-9a-f]{64}\b/i.exec(text);
    if (match) readmeProblems.push(`The root README exposes a raw SHA-256 digest on line ${lineCount(text.slice(0, match.index))}.`);
    readmeOkay = readmeProblems.length === 0;
    readmeEvidence.push(citation(relative, digest(bytes), null, 1));
  } catch (error) {
    readmeProblems.push(`README-ul principal nu poate fi verificat: ${error.message}`);
  }
  recordCheck('MAIN_README_SURFACE', readmeOkay,
      readmeOkay ? 'The main README belongs to the snapshot and does not expose a raw APK digest.' : 'The main README is missing from the snapshot or exposes a raw APK digest.',
      readmeEvidence, readmeProblems);

  let documentationEditions = null;
  if (releaseVersionAtLeast(version, documentationEditionsPolicy.requiredFromVersion)) {
    const problems = [];
    const sources = evidence('/ragEvaluator/documentationEditions', policyDoc, 'release-tools/config/release-platform-rag-policy.json');
    try {
      if (!matchesDocumentationEditionsPolicy(policy.ragEvaluator?.documentationEditions)) {
        throw new Error('The bilingual documentation policy is missing or invalid.');
      }
      if (!sourceOkay) throw new Error('A qualified English source snapshot is required.');
      documentationEditions = verifyReviewedDocumentation(project, manifest.source.sourceCommit);
      problems.push(...documentationEditions.problems);
      sources.push(citation(documentationEditionsPolicy.reviewPath, documentationEditions.reviewSha256, null, 1));
    } catch (error) {
      problems.push(error.message);
    }
    recordCheck('DOCUMENTATION_EDITIONS', problems.length === 0,
        problems.length ? 'The published Romanian edition and the pinned English documentation require review.'
          : 'The English and Romanian inventories match their recorded review and Markdown contracts.',
        sources, problems);
  }

  const release = manifest.release ?? {};
  let apkOkay = false;
  try { apkOkay = Boolean(await readApkArtifact(candidate, release)); } catch { apkOkay = false; }
  recordCheck('APK_IDENTITY', apkOkay, apkOkay ? 'The APK, byte count and SHA-256 sidecar match.' : 'The APK or SHA-256 sidecar is missing or differs.', evidence('/release/apkSha256'));

  const certValid = HASH.test(release.certificateSha256 ?? '') && typeof release.signingCertificate === 'string'
      && release.signingCertificate.trim().length > 0;
  const channelOkay = certValid && (plan.channel !== 'PRODUCTION' || release.productionManagedKey === true);
  recordCheck('SIGNING_CHANNEL', channelOkay, channelOkay ? 'The certificate is identified and compatible with the channel profile.' : 'The channel requires an identified certificate and, for production, a managed key.', evidence('/release'));

  const platform = manifest.qualification?.platforms?.android;
  const published = /^PUBLISHED/.test(manifest.publication?.state ?? '');
  const requiredPlatformGates = [...(policy.ragEvaluator?.platformGates?.androidBeforeHumanReview ?? []),
    ...(published ? policy.ragEvaluator?.platformGates?.androidAfterPublication ?? [] : [])];
  let platformGatesOkay = Boolean(platform?.implemented === true && platform.artifactKind === 'apk' && requiredPlatformGates.length > 0);
  const platformGateEvidence = [], platformGateProblems = [];
  if (platform?.implemented !== true) platformGateProblems.push('qualification.platforms.android.implemented is not true.');
  if (platform?.artifactKind !== 'apk') platformGateProblems.push('qualification.platforms.android.artifactKind is not apk.');
  if (requiredPlatformGates.length === 0) platformGateProblems.push('The policy supplied no Android gates for this stage.');
  for (const name of requiredPlatformGates) {
    const gate = platform?.gates?.[name]; let okay = gate?.status === 'PASS' && typeof gate.receipt === 'string';
    let receiptDoc;
    if (okay) {
      try {
        const receiptFile = await regularFile(candidate, gate.receipt), bytes = await fs.readFile(receiptFile);
        const payload = declared.get(gate.receipt);
        okay = Boolean(payload && payload.sha256 === digest(bytes));
        if (name === 'androidComponents') {
          receiptDoc = await strictJson(receiptFile);
          okay = okay && stableComponentRun(receiptDoc.value)
              && receiptDoc.value.results.some(row => row.exitCode === 0);
        } else if (name === 'apkBuild') {
          const log = bytes.toString('utf8'); okay = okay && /BUILD SUCCESSFUL/.test(log) && !/BUILD FAILED/.test(log);
        } else if (name === 'apkIdentity' || name === 'signing') {
          receiptDoc = await strictJson(receiptFile);
          if (name === 'apkIdentity') {
            const identity = receiptDoc.value;
            okay = okay && (identity.result === 'PASS' || identity.status === 'PASS')
                && (identity.applicationId ?? identity.package) === release.applicationId
                && identity.versionName === release.versionName
                && identity.versionCode === release.versionCode
                && (identity.apkSha256 ?? identity.candidateApkSha256) === release.apkSha256
                && (identity.apkBytes ?? identity.installedApkBytes) === release.apkBytes;
          } else {
            const signing = receiptDoc.value;
            okay = okay && signing.result === 'PASS' && signing.certificateSha256 === release.certificateSha256
                && signing.upgradeCompatibility === 'PASS';
          }
        } else if (name === 'distributionDownload') {
          receiptDoc = await strictJson(receiptFile);
          const publication = manifest.publication ?? {};
          if (publication.accessMode === 'AUTHENTICATED' && publication.state === 'PUBLISHED') {
            const download = receiptDoc.value.authenticatedDownload ?? {};
            const repository = publication.repository ?? '';
            const expectedUrl = `https://github.com/${repository}/releases/download/v${release.versionName}/${release.apkName}`;
            okay = okay && /^[A-Za-z0-9_.-]+\/[A-Za-z0-9_.-]+$/.test(repository)
                && download.url === expectedUrl && download.authenticated === true
                && download.authMode === 'GITHUB_ACCOUNT'
                && download.bytes === release.apkBytes && download.sha256 === release.apkSha256
                && download.zipCrc === 'PASS'
                && (policy.rules.authenticatedDownloadChannels?.[download.channel] === 'HTTP_200'
                    ? download.httpStatus === 200
                    : policy.rules.authenticatedDownloadChannels?.[download.channel] === 'COMPLETED_DOWNLOAD'
                        && download.downloadCompleted === true)
                && !hasCredentialField(download);
          } else if (publication.accessMode === 'ANONYMOUS' && publication.state === 'PUBLISHED_SITE') {
            const download = receiptDoc.value.publicDownload ?? {};
            okay = okay && typeof download.url === 'string' && download.url.startsWith('https://')
                && download.httpStatus === 200 && download.pageStatus === 200 && download.checksumStatus === 200
                && download.bytes === release.apkBytes && download.sha256 === release.apkSha256
                && /anonymous HTTPS GET without cookies or authorization/i.test(download.channel ?? '');
          } else {
            okay = false;
          }
        }
      } catch { okay = false; }
    }
    if (!okay) {
      platformGatesOkay = false;
      platformGateProblems.push(`${name}: receipt missing, excluded from the payload or invalid for the gate rule.`);
    }
    const pointer = `/qualification/platforms/android/gates/${name}`;
    platformGateEvidence.push(...evidence(pointer));
    if (gate?.receipt && declared.has(gate.receipt)) platformGateEvidence.push(citation(gate.receipt, declared.get(gate.receipt).sha256,
        receiptDoc ? '/' : null, receiptDoc ? 1 : null));
  }
  recordCheck('PLATFORM_GATES', platformGatesOkay,
      platformGatesOkay ? `Required Android gates for the ${published ? "published" : "pre-publication"} stage have valid receipts and payload-bound hashes.`
        : 'A required Android gate is missing or its receipt does not prove the declared status, identity, signing, compatibility or distribution access.',
      platformGateEvidence, platformGateProblems);

  const groups = manifest.qualification?.auditedGroups ?? {}, groupResults = [];
  const selectedGroups = validPlan ? plan.componentGroups : [];
  const requiredComponentGroups = testScope?.componentGroups ?? componentGroupsRequiredForVersion(policy, 'android', version);
  let componentsOkay = requiredComponentGroups.every(name => selectedGroups.includes(name));
  const reporting = policy.reportingContract ?? {};
  const selectedReportPaths = new Set(), componentReportHashes = new Map();
  const componentProblems = requiredComponentGroups.filter(name => !selectedGroups.includes(name))
      .map(name => `Grup obligatoriu neselectat: ${name}`);
  for (const name of selectedGroups) {
    const group = groups[name];
    const expectedReport = reporting.componentReportPathPattern?.replace('{group}', name);
    const pathUnique = typeof group?.report === 'string' && !selectedReportPaths.has(group.report);
    if (typeof group?.report === 'string') selectedReportPaths.add(group.report);
    let okay = Boolean(group && group.report === expectedReport && pathUnique && Number.isSafeInteger(group.tests) && group.tests > 0
        && group.failures === 0 && group.errors === 0 && group.skipped === 0
        && typeof group.report === 'string' && typeof group.protocol === 'string' && group.protocol.includes('COMPONENT'));
    if (okay) {
      try {
        const reportBytes = await fs.readFile(await regularFile(candidate, group.report));
        const payload = declared.get(group.report);
        const html = reportBytes.toString('utf8');
        const reportHash = digest(reportBytes);
        okay = Boolean(payload && reportHash === payload.sha256
            && /<html\b/i.test(html.slice(0, 8192)) && inlinePngCount(html) > 0);
        if (okay) componentReportHashes.set(name, reportHash);
      } catch { okay = false; }
    }
    if (!okay) {
      componentsOkay = false;
      componentProblems.push(`${name}: invalid group, canonical/unique Extent path or results (expected=${expectedReport ?? "absent"}, report=${group?.report ?? "absent"}, tests=${group?.tests ?? "absent"}, failures=${group?.failures ?? "absent"}, errors=${group?.errors ?? "absent"}, skipped=${group?.skipped ?? "absent"}).`);
    }
    groupResults.push({name, status: okay ? 'PASS' : 'BLOCKED', invocations: group?.tests ?? null,
      evidence: [citation('release-validation.json', manifestDoc.sha256,
          `/qualification/auditedGroups/${name}`, manifestDoc.lines.get(`/qualification/auditedGroups/${name}`) ?? 1),
        ...(group?.report && declared.has(group.report) ? [citation(group.report, declared.get(group.report).sha256)] : [])]});
  }
  recordCheck('COMPONENT_EXTENT', componentsOkay,
      componentsOkay ? 'Required application and governance groups and additional selections have canonical Extent reports and no unqualified outcomes.'
        : 'A required component group is missing, duplicated, empty, unqualified or lacks an Extent report in the payload.',
      groupResults.flatMap(item => item.evidence), componentProblems);

  const binding = policy.ragEvaluator?.componentSourceBinding ?? {};
  const bindingProblems = [], bindingEvidence = [];
  // Component evidence cites the receipt root; duplicate detection still traverses nested JSON.
  const readBoundPayloadJson = async relative => {
    const document = await strictJson(await regularFile(candidate, relative), {lineDepth: 0});
    if (declared.get(relative)?.sha256 !== document.sha256) throw Error('RECEIPT_HASH:' + relative);
    return document;
  };
  const readPayloadJson = async relative => {
    const document = await readBoundPayloadJson(relative);
    bindingEvidence.push(citation(relative, document.sha256, '', 1));
    return document;
  };
  const originPath = (file, id) => id === undefined ? file : `reports/component/snapshots/${id}/${path.posix.basename(file)}`;
  const reusePlanPath = id => originPath(path.posix.join(path.posix.dirname(binding.runReceipt), 'component-reuse.json'), id);
  const originReceipts = new Map();
  const readOriginReceipts = id => {
    if (!originReceipts.has(id)) {
      originReceipts.set(id, (async () => {
        const planPath = reusePlanPath(id);
        const paths = [originPath(binding.runReceipt, id), originPath(binding.provenanceReceipt, id)];
        if (declared.has(planPath)) paths.push(planPath);
        const documents = [];
        try {
          await mapBounded(paths, async (relative, index) => {
            documents[index] = await readBoundPayloadJson(relative);
          });
        } finally {
          // Keep the accepted evidence prefix in receipt order even when reads finish out of order.
          for (const [index, document] of documents.entries()) {
            if (!document) break;
            bindingEvidence.push(citation(paths[index], document.sha256, '', 1));
          }
        }
        const [runDocument, provenance, reusePlan = null] = documents;
        const run = runDocument.value;
        verifyComponentReuseBinding(reusePlan, run, provenance);
        return {run, provenance};
      })());
    }
    return originReceipts.get(id);
  };
  const origins = new Map();
  const readOrigin = async id => {
    if (id !== undefined && (typeof id !== 'string' || !/^[a-z0-9][a-z0-9-]{0,79}$/.test(id)))
      throw Error('INVALID_COMPONENT_ORIGIN');
    if (!origins.has(id)) {
      const resolve = file => originPath(file, id);
      const inputRelative = resolve(binding.inputManifest);
      const inputs = await readPayloadJson(inputRelative);
      const {run, provenance} = await readOriginReceipts(id);
      const sourceCheck = run.sourceStable === false
        ? await Promise.all(sourceCheckFiles.map(file => readPayloadJson(resolve(path.posix.join(
          path.posix.dirname(binding.runReceipt), file))))) : undefined;
      const origin = verifyComponentOrigin(inputs, run, provenance, path.posix.basename(inputRelative), sourceCheck);
      if (origin.provenance.value.releaseInputManifest !== undefined || origin.run.releaseInputManifest !== undefined) {
        const releaseInputs = await readPayloadJson(resolve('reports/component/release-inputs.json'));
        origin.releaseInputs = verifyReleaseInputs(origin, releaseInputs);
        origin.releaseFingerprint = releaseInputs.sha256;
      }
      origins.set(id, origin);
    }
    return origins.get(id);
  };
  let invalidAttempt = false;
  if (selectedGroups.length) {
    try {
      // The current attempt can be valid even when it reused every component and executed none.
      if (declared.has(binding.runReceipt)) {
        await readOriginReceipts();
      } else {
        const provenance = declared.has(binding.provenanceReceipt) ? await readPayloadJson(binding.provenanceReceipt) : null;
        const plan = declared.has(reusePlanPath()) ? await readPayloadJson(reusePlanPath()) : null;
        verifyComponentReuseBinding(plan, null, provenance);
        // A legacy reuse-only dossier can cite the sealed original run directly instead of retaining a new run.
        const receipt = manifest.qualification?.platforms?.android?.gates?.androidComponents?.receipt;
        const original = /^reports\/component\/snapshots\/([a-z0-9][a-z0-9-]{0,79})\/source-component-run\.json$/.exec(receipt ?? '');
        if (!original || !declared.has(receipt)) throw Error('COMPONENT_RUN_RECEIPT_REQUIRED');
        await readOriginReceipts(original[1]);
      }
    } catch (error) {
      invalidAttempt = true;
      bindingProblems.push(`Component attempt: ${error.message}`);
    }
  }
  for (const result of groupResults) {
    const name = result.name, group = groups[name];
    try {
      if (invalidAttempt) throw Error('INVALID_COMPONENT_ATTEMPT');
      if (!releaseSet || result.status !== 'PASS') throw Error('INVALID_RELEASE_SOURCE_OR_REPORT');
      const origin = await readOrigin(group.componentEvidenceOrigin);
      const relative = binding.executionReceiptPattern.replace('{group}', name);
      const execution = await readPayloadJson(relative);
      const reportSha256 = componentReportHashes.get(name);
      verifyComponentExecution(origin, name, execution.value, group.tests, reportSha256);
      await readRecoveryArtifacts(execution.value, async artifact => {
        const relative = path.posix.join(path.posix.dirname(group.report), artifact);
        const bytes = await fs.readFile(await regularFile(candidate, relative));
        const sha256 = digest(bytes);
        if (declared.get(relative)?.sha256 !== sha256) throw Error('RECOVERY_ARTIFACT_NOT_DECLARED:' + relative);
        bindingEvidence.push(citation(relative, sha256));
        return bytes;
      }, origin, {finalRelease: requiresFinalRecoveryEvidence(version)});
      if (releaseSnapshotRequired(name, origin.sourceSet) && testScope?.catalogued === false) {
        await timing.measure('rag.component_binding.governance_catalog',
          () => verifyGovernanceReleaseSnapshot(project, origin.releaseInputs));
      }
      const scope = componentEvidenceScope(name, releaseSet, origin.sourceSet,
        {androidVersionMetadataOnly: testScope?.androidVersionMetadataOnly === true
          && (origin.sourceSet.get(androidAppBuild) === testScope.androidVersionBaselineSha256
            || matchesPublishedComponent(testScope.androidVersionComponentEvidence?.[name], origin, execution, reportSha256)),
          rulesBaselineSha256: testScope?.rulesBaselineSha256, selectDependencies});
      result.sourceEvidence = {decision: scope.decision, originalSourceFingerprint: origin.sourceFingerprint,
        reason: scope.reason, affectedGroups: scope.affectedGroups,
        changedInputCount: scope.changed.length, affectedInputs: scope.affected.slice(0, 30),
        ...(origin.readmission ? {readmission: origin.readmission} : {}),
        ...(releaseSnapshotRequired(name, origin.sourceSet) ? {
          qualificationContext: origin.qualificationContext,
          catalogObservation: testScope?.catalogued === false ? 'CURRENT_CATALOG_MATCHED'
            : 'ORIGINAL_QUALIFIED_CATALOG_ONLY',
          liveDeliveryGate: manifest.publication?.state === 'PUBLISHED' ? 'GITHUB_RETENTION' : 'NOT_PUBLISHED'
        } : {}),
        ...(origin.releaseFingerprint ? {releaseFingerprint: origin.releaseFingerprint} : {})};
      if (scope.decision === 'RUN') {
        result.status = 'BLOCKED';
        const affected = new Set(scope.affected);
        const selected = inputs => new Map([...inputs].filter(([file]) => affected.has(file)));
        bindingProblems.push(`${name}: ${summarizeMapDiff(selected(releaseSet), selected(origin.sourceSet)).join('; ')}`);
      }
    } catch (error) {
      result.status = 'BLOCKED';
      result.sourceEvidence = {decision: 'INVALID'};
      bindingProblems.push(`${name}: ${error.message}`);
    }
  }
  const componentSourceBound = groupResults.length > 0 && bindingProblems.length === 0;
  recordCheck('COMPONENT_SOURCE_BINDING', componentSourceBound,
      componentSourceBound ? 'Every Extent report is bound to its original execution and suite inputs match the APK snapshot.'
        : 'At least one suite requires a new execution or has evidence that cannot be validated.',
      [...evidence('/source'), ...bindingEvidence], bindingProblems);

  const canonical = manifest.evidenceRetention?.canonicalReport;
  const canonicalHash = declared.get(canonical)?.sha256;
  const canonicalOkay = typeof canonical === 'string' && selectedGroups.some(name => groups[name]?.report === canonical)
      && HASH.test(manifest.evidenceRetention?.canonicalReportSha256 ?? '')
      && canonicalHash === manifest.evidenceRetention.canonicalReportSha256;
  recordCheck('CANONICAL_EXTENT', canonicalOkay,
      canonicalOkay ? 'The canonical report belongs to the selected Extent groups and its hash matches.'
        : 'The canonical report is missing, unselected or has a different declared hash.',
      [...evidence('/evidenceRetention'), ...(canonicalOkay ? [citation(canonical, canonicalHash)] : [])]);

  const e2e = plan.e2e ?? {};
  const e2eBinding = policy.ragEvaluator?.e2e ?? {};
  let e2eReceiptsOkay = e2e.status !== 'PASS' || Array.isArray(e2e.groups);
  const e2eProblems = [], e2eEvidence = [];
  const e2eReportPaths = new Set();
  const e2eDecisions = [];
  let executionProfile;
  if (e2e.executionProfile !== undefined) {
    try {
      executionProfile = androidExecutionProfile(e2e.executionProfile.api, e2e.executionProfile.displayProfile,
        e2e.executionProfile.responsiveProfiles);
    } catch (error) {
      e2eReceiptsOkay = false; e2eProblems.push(error.message);
    }
  }
  const needsExecutionProfile = releaseVersionAtLeast(version, signedExecutionProfileSince);
  if (e2e.status === 'PASS' && needsExecutionProfile && !executionProfile) {
    e2eReceiptsOkay = false; e2eProblems.push('ANDROID_E2E_EXECUTION_PROFILE_REQUIRED');
  }
  if (e2e.status === 'PASS' && Array.isArray(e2e.groups)) {
    for (const name of e2e.groups) {
      try {
        if (typeof name !== 'string' || !/^[a-z0-9-]+$/.test(name)) throw Error('ANDROID_E2E_INVALID_GROUP');
        const paths = e2ePaths(name);
        if (paths.report !== reporting.e2eReportPathPattern?.replace('{suite}', name)
            || paths.executionReceipt !== e2eBinding.executionReceiptPattern?.replace('{suite}', name)
            || selectedReportPaths.has(paths.report) || e2eReportPaths.has(paths.report)) throw Error('ANDROID_E2E_REPORT_PATH');
        e2eReportPaths.add(paths.report);
        const accepted = await readE2eEvidence({
          manifest, name, declared, requireScenario: needsExecutionProfile || Boolean(executionProfile),
          expectedValidatorFingerprint: e2e.validatorRevision,
          scenario: executionProfile ? scenarioFor(name, executionProfile) : undefined,
          readDocument: async relative => strictJson(await regularFile(candidate, relative)),
          readReport: async relative => {
            const bytes = await fs.readFile(await regularFile(candidate, relative));
            return {bytes, text: bytes.toString('utf8'), sha256: digest(bytes)};
          }
        });
        e2eDecisions.push({group: name, decision: 'REUSE', ...(accepted.provenance ? {provenance: accepted.provenance} : {})});
        e2eEvidence.push(...[...accepted.documents].map(([relative, doc]) => citation(relative, doc.sha256)));
      } catch (error) {
        e2eReceiptsOkay = false;
        e2eDecisions.push({group: name, decision: 'RUN', reason: error.message});
        e2eProblems.push(`${name}: invalid E2E receipt or report (${error.message}).`);
      }
    }
  }
  const selectedE2e = e2e.status === 'PASS' && Array.isArray(e2e.groups) ? e2e.groups : [];
  const missingE2e = (testScope?.requiredE2eGroups ?? []).filter(name => !selectedE2e.includes(name));
  e2eDecisions.push(...missingE2e.map(group => ({group, decision: 'RUN', reason: 'REQUIRED_BY_DIFF'})));
  e2eProblems.push(...missingE2e.map(name => `Unselected E2E group required by the diff: ${name}`));
  const e2eOkay = e2eReceiptsOkay && missingE2e.length === 0 && (plan.userFlowChanged || testScope?.userFlowChanged
      ? e2e.status === 'PASS'
      : (e2e.status === 'PASS' || (['NOT_RUN', 'NOT_APPLICABLE'].includes(e2e.status)
        && typeof e2e.rationale === 'string' && e2e.rationale.trim().length >= 12)));
  recordCheck('E2E_SCOPE', e2eOkay,
      e2eOkay ? `E2E: ${e2e.status}; the explicit decision has Extent and receipt bindings to the APK, source, results and captures.`
        : 'A changed user flow lacks passing E2E, the E2E report is missing/mismatched or an omission lacks justification.',
      [planCitation('/e2e'), ...e2eEvidence], e2eProblems);

  if (manifest.publication?.state === 'PUBLISHED') {
    const retentionEvidence = [], retentionProblems = [];
    try {
      const catalog = await loadGithubRetentionCatalog(project);
      retentionEvidence.push(...catalog.evidence);
      const edition = expectedEdition(version, manifest);
      const expected = catalog.editions.find(row => row.tag === edition.tag);
      if (!isDeepStrictEqual(edition, expected)) retentionProblems.push('RETENTION_CANDIDATE: published candidate differs from the active catalog');
      if (!githubRetentionFile) throw Error('RETENTION_OBSERVATION_REQUIRED: provide --github-retention-file');
      const observed = await strictJson(githubRetentionFile);
      retentionEvidence.push(citation(posix(path.relative(project, githubRetentionFile)), observed.sha256, '/', 1));
      if (hasCredentialField(observed.value)) throw Error('RETENTION_OBSERVATION_CONTAINS_CREDENTIAL_FIELD');
      retentionProblems.push(...githubRetentionProblems(catalog, observed.value));
      if (retentionProblems.length === 0) {
        const publishedCommit = commitId(project, 'refs/remotes/origin/main');
        if (publishedCommit !== observed.value.mainCommit) throw Error('GITHUB_SEAL_REMOTE_COMMIT: refresh the retention observation');
        verifyPublishedGithubDossiers(project, publishedCommit, catalog.evidence);
      }
    } catch (error) { retentionProblems.push(error.message); }
    recordCheck('GITHUB_RETENTION', retentionProblems.length === 0,
        retentionProblems.length ? 'The GitHub inventory is missing, expired or inconsistent with the active catalog.' : 'The two releases, tags and downloaded assets match the active catalog.',
        retentionEvidence, retentionProblems);
  }

  const allowedVerdicts = policy.rules?.allowedAggregateStatuses;
  const allPass = checks.every(check => check.status === 'PASS') && policyContract
      && Array.isArray(allowedVerdicts) && allowedVerdicts.includes('READY_FOR_HUMAN_REVIEW');
  const report = {
    schemaVersion: 1, kind: 'ATF_RELEASE_RAG_VERDICT', evaluatedAtUtc: new Date().toISOString(),
    verdict: allPass ? 'READY_FOR_HUMAN_REVIEW' : 'BLOCKED', releaseVersion: version ?? null,
    channel: plan.channel ?? null, sourceCommit: manifest.source?.sourceCommit ?? null,
    workingTreeFingerprint: manifest.source?.workingTreeFingerprint ?? null,
    candidateManifestSha256: manifestDoc.sha256, planSha256: planDoc.sha256,
    qualificationPlan: {fileName: 'qualification-plan.json', encoding: 'base64-utf8',
      sha256: planDoc.sha256, contentBase64: planDoc.bytes.toString('base64')},
    checks, testScope: testScope ?? null, documentationEditions, componentGroups: groupResults,
    e2e: {status: e2e.status ?? 'NOT_RUN', userFlowChanged: plan.userFlowChanged ?? null,
      rationale: e2e.rationale ?? null, decisions: e2eDecisions, note: 'NOT_RUN/NOT_APPLICABLE does not become PASS; this output does not qualify application E2E flows.'},
    timing: timing.receipt('rag-evaluator'),
    lifecycleEffect: 'NONE', writesOnly: posix(path.relative(project, output)),
    limitations: ['The APK snapshot inventory is checked against the manifest. Git reads for documentation use committed objects and do not inspect the index.',
      'The verdict is an auditable recommendation for human review; it does not promote, sign or publish.']
  };
  await fs.mkdir(path.dirname(output), {recursive: true});
  const temporary = output + '.' + crypto.randomUUID() + '.tmp';
  try { await fs.writeFile(temporary, JSON.stringify(report, null, 2) + '\n', {flag: 'wx'}); await fs.rename(temporary, output); }
  finally { await fs.unlink(temporary).catch(error => { if (error.code !== 'ENOENT') throw error; }); }
  return report;
}

function parseArgs(args) {
  const values = new Map();
  for (let index = 0; index < args.length; index += 2) {
    const key = args[index], value = args[index + 1];
    if (!['--project-root', '--candidate-dir', '--source-root', '--plan-file', '--output', '--github-retention-file'].includes(key)
        || !value || values.has(key)) throw Error('Use --project-root <dir> --candidate-dir <dir> --source-root <dir> --plan-file <json> --output <external-json> [--github-retention-file <json>]');
    values.set(key, value);
  }
  for (const key of ['--project-root', '--candidate-dir', '--source-root', '--plan-file', '--output'])
    if (!values.has(key)) throw Error('Missing ' + key);
  const names = new Map([['--project-root', 'projectRoot'], ['--candidate-dir', 'candidateDir'],
    ['--source-root', 'sourceRoot'], ['--plan-file', 'planFile'], ['--output', 'outputFile'],
    ['--github-retention-file', 'githubRetentionFile']]);
  return Object.fromEntries([...values].map(([key, value]) => [names.get(key), path.resolve(value)]));
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const options = parseArgs(process.argv.slice(2));
    const report = await evaluateRelease(options);
    console.log(JSON.stringify({verdict: report.verdict, releaseVersion: report.releaseVersion, output: options.outputFile}));
    if (report.verdict !== 'READY_FOR_HUMAN_REVIEW') process.exitCode = 2;
  } catch (error) { console.error(error.message); process.exitCode = 1; }
}
