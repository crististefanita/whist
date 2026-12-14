import {releaseSnapshotRequired} from './atf-component-ownership.mjs';
import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {androidAppBuild, componentEvidenceScope, createAtfDependencySelection, gameCoreBuild, rulesTestInputsBaseline} from './component-evidence-scope.mjs';
import {sourceCheckFiles} from './component-source-check.mjs';
import {readRecoveryArtifacts} from './component-recovery-artifacts.mjs';
import {verifyComponentReuseBinding} from './component-reuse-binding.mjs';
import {
  componentInputMap, digest, inlinePngCount, inputFingerprint, matchesPublishedComponent, publishedComponentBindings,
  regularFile, strictJson, verifyComponentExecution, verifyComponentOrigin, verifyReleaseInputs
} from './evaluate-release-rag.mjs';
import {isOnlyAndroidVersionChange} from './release-test-scope.mjs';

const inputManifest = 'source-inputs.json';
const provenanceReceipt = 'source-provenance.json';
const runReceipt = 'source-component-run.json';
const releaseInputs = 'release-inputs.json';
const originFiles = [inputManifest, provenanceReceipt, runReceipt];
const reusePlan = 'component-reuse.json';
const groupPattern = /^[a-z0-9][a-z0-9-]{0,79}$/;
const shaPattern = /^[0-9a-f]{64}$/;

export async function prepareComponentReuse(runRoot, previousRoot, groups, options) {
  return (await publishComponentReusePlan(runRoot, previousRoot, groups, options)).decisions;
}

async function publishComponentReusePlan(runRoot, previousRoot, groups, {resume = false, sourceRoot = null, fallbackRoot = null} = {}) {
  if (!groups.length || new Set(groups).size !== groups.length || groups.some(group => !groupPattern.test(group))) {
    throw Error('INVALID_COMPONENT_GROUPS');
  }
  const target = await fs.realpath(runRoot);
  const previous = await fs.realpath(previousRoot);
  if (fallbackRoot && !resume) throw Error('COMPONENT_FALLBACK_REQUIRES_RESUME');
  const fallback = fallbackRoot && await fs.realpath(fallbackRoot);
  if (target === previous) throw Error('REUSE_SOURCE_EQUALS_DESTINATION');
  if (fallback && (fallback === target || fallback === previous)) throw Error('INVALID_COMPONENT_FALLBACK_ROOT');
  const currentInputs = await strictJson(await regularFile(target, inputManifest));
  const current = componentInputMap(currentInputs.value);
  const selectDependencies = sourceRoot ? createAtfDependencySelection(await fs.realpath(sourceRoot)) : undefined;
  const previousInputs = await strictJson(await regularFile(previous, inputManifest));
  const previousSource = componentInputMap(previousInputs.value);
  const currentRelease = await readReleaseInputs(target, '');
  const targetProvenance = await optionalEvidence(target, provenanceReceipt);
  const attempt = targetProvenance?.value?.componentReuseAttempt;
  if (resume) {
    const previousRelease = await readReleaseInputs(previous, '');
    if (previousInputs.sha256 !== currentInputs.sha256 || !currentRelease || previousRelease?.sha256 !== currentRelease.sha256) {
      throw Error('COMPONENT_RESUME_INPUTS_CHANGED');
    }
  }
  const androidVersionMetadataOnly = await verifyAndroidVersionMetadataOnly(previous, sourceRoot, previousSource, current);
  const previousPlan = await readPreviousPlan(previous, resume);
  const fallbackPlan = fallback && await readPreviousPlan(fallback, false);
  const fallbackSource = fallback && componentInputMap((await strictJsonAt(fallback, inputManifest)).value);
  const fallbackMetadataOnly = fallback && await verifyAndroidVersionMetadataOnly(fallback, sourceRoot, fallbackSource, current);
  const rulesBaselineSha256 = sourceRoot && current.has(gameCoreBuild)
    ? rulesTestInputsBaseline(current, await fs.readFile(await regularFile(await fs.realpath(sourceRoot), gameCoreBuild), 'utf8'), digest)
    : undefined;
  const stagedBaseline = await readStagedPublishedBaseline(sourceRoot, current);
  const origins = new Map();
  const published = new Map();
  const decisions = [];
  for (const group of groups) {
    let evidence;
    let active = previous, plan = previousPlan, fallbackDecision = {};
    try {
      // Checkpoint failures and on-disk partial captures take precedence over a prior release PASS.
      if (fallback && !previousPlan.attempted.has(group) && !previousPlan.origins.has(group)
          && !await hasGroupDirectory(previous, group)) {
        active = fallback;
        plan = fallbackPlan;
        fallbackDecision = {evidenceSource: 'FALLBACK'};
      }
      const previousOrigin = plan.origins.get(group);
      const key = active + '\0' + (previousOrigin ?? '');
      if (!origins.has(key)) {
        // Cache the promise too so an invalid origin is read only once.
        origins.set(key, readOrigin(active, previousOrigin, active === previous && resume));
      }
      const origin = await origins.get(key);
      if (releaseSnapshotRequired(group, current) && currentRelease?.sha256 !== origin.releaseInputs?.sha256) {
        throw Error('GOVERNANCE_RELEASE_SNAPSHOT_CHANGED');
      }
      const execution = await strictJson(await originalFile(active, group + '/execution.json'));
      const report = await fs.readFile(await originalFile(active, group + '/component-report.html'));
      const html = report.toString('utf8');
      if (!/<html\b/i.test(html.slice(0, 8192)) || inlinePngCount(html) === 0) throw Error('INVALID_EXTENT');
      const reportHash = digest(report);
      verifyComponentExecution(origin, group, execution.value, execution.value?.tests, reportHash);
      const recoveryArtifacts = await readRecoveryArtifacts(execution.value,
        async relative => fs.readFile(await regularFile(active, group + '/' + relative)), origin);
      const originBuild = origin.sourceSet.get(androidAppBuild);
      const versionOnly = Boolean(originBuild && (
        (androidVersionMetadataOnly && originBuild === previousSource.get(androidAppBuild))
        || (fallbackMetadataOnly && originBuild === fallbackSource.get(androidAppBuild))
        || originBuild === stagedBaseline?.source.get(androidAppBuild)
        || matchesPublishedComponent(stagedBaseline?.bindings[group], origin, execution, reportHash)));
      const scope = componentEvidenceScope(group, current, origin.sourceSet,
        {androidVersionMetadataOnly: versionOnly, rulesBaselineSha256, selectDependencies});
      const decision = {group, decision: scope.decision, reason: scope.reason, ...fallbackDecision,
        affectedGroups: scope.affectedGroups, changedInputs: scope.changed, affectedInputs: scope.affected,
        alwaysEvaluatedRagChecks: scope.alwaysEvaluatedRagChecks,
        ...(origin.qualificationContext ? {qualificationContext: origin.qualificationContext} : {}),
        ...(origin.readmission ? {readmission: origin.readmission} : {}),
        ...(scope.dependencyEvidence ? {dependencyEvidence: scope.dependencyEvidence} : {})};
      if (scope.decision === 'RUN') {
        decisions.push(decision);
        continue;
      }
      const previousRunHash = published.get(origin.provenance.sha256);
      if (previousRunHash && previousRunHash !== origin.runSha256) throw Error('COMPONENT_CONFLICTING_ORIGIN_RUN');
      evidence = {origin, execution, report, decision, recoveryArtifacts};
    } catch (error) {
      decisions.push({group, decision: 'INVALID', reason: error.message, ...fallbackDecision});
      continue;
    }
    const {origin, execution, report, decision, recoveryArtifacts} = evidence;
    const id = origin.provenance.sha256;
    if (!published.has(id)) {
      const originDir = path.join(target, 'snapshots', id);
      await fs.mkdir(originDir, {recursive: true});
      for (const [index, name] of origin.fileNames.entries()) {
        await fs.writeFile(path.join(originDir, name), origin.files[index].bytes, {flag: 'wx'});
      }
      if (origin.releaseInputs) await fs.writeFile(path.join(originDir, releaseInputs), origin.releaseInputs.bytes, {flag: 'wx'});
      published.set(id, origin.runSha256);
    }
    const destination = path.join(target, group);
    await fs.mkdir(destination);
    await fs.writeFile(path.join(destination, 'component-report.html'), report, {flag: 'wx'});
    await fs.writeFile(path.join(destination, 'execution.json'), execution.bytes, {flag: 'wx'});
    for (const artifact of recoveryArtifacts) {
      const file = path.join(destination, artifact.path);
      await fs.mkdir(path.dirname(file), {recursive: true});
      await fs.writeFile(file, artifact.bytes, {flag: 'wx'});
    }
    decisions.push({...decision, componentEvidenceOrigin: id, tests: execution.value.tests,
      reportSha256: execution.value.reportSha256, executionSha256: execution.sha256});
  }
  const planFile = path.join(target, reusePlan);
  const pending = planFile + '.writing';
  const receipt = attempt === undefined ? {schemaVersion: 2}
    : {schemaVersion: 3, attempt: {id: attempt, provenanceSha256: targetProvenance.sha256}};
  const planBytes = Buffer.from(JSON.stringify({...receipt,
    comparison: {baselineRelease: await findBaselineVersion(previous), androidVersionMetadataOnly,
      ...(fallback ? {fallbackRelease: await findBaselineVersion(fallback), fallbackMetadataOnly} : {})}, decisions}, null, 2) + '\n');
  await fs.writeFile(pending, planBytes, {flag: 'wx'});
  await fs.rename(pending, planFile);
  return {decisions, planSha256: digest(planBytes)};
}

async function readStagedPublishedBaseline(sourceRoot, current) {
  if (!sourceRoot) return null;
  const root = await fs.realpath(sourceRoot);
  const catalog = await optionalEvidence(root, 'artifacts/index.json');
  if (!catalog || catalog.value.schemaVersion !== 2
      || catalog.value.versions?.[0] !== catalog.value.currentVersion
      || !/^0\.\d+(?:\.\d+)?$/.test(catalog.value.currentVersion ?? '')) return null;
  const release = 'artifacts/' + catalog.value.currentVersion + '/';
  const manifest = (await optionalEvidence(root, release + 'release-validation.json'))?.value;
  const name = 'reports/apk-inputs.json';
  if (manifest?.release?.versionName !== catalog.value.currentVersion || manifest.qualification?.state !== 'PASS'
      || !['PUBLISHED', 'PUBLISHED_SITE'].includes(manifest.publication?.state)
      || manifest.source?.inputManifest !== name) return null;
  const inputs = await optionalEvidence(root, release + name);
  if (!inputs) return null;
  const entry = manifest.integrity?.files?.filter(item => item.path === name);
  if (entry?.length !== 1 || entry[0].sha256 !== inputs.sha256 || entry[0].bytes !== inputs.bytes.length
      || inputs.value.fingerprint !== manifest.source.workingTreeFingerprint
      || inputs.value.sourceCommit !== manifest.source.sourceCommit) return null;
  const source = componentInputMap(inputs.value.files);
  if (inputFingerprint(source) !== inputs.value.fingerprint) return null;
  return await verifyAndroidVersionMetadataOnly(path.join(root, release), root, source, current)
    ? {source, bindings: publishedComponentBindings(manifest)} : null;
}

async function findBaselineManifest(previousRoot) {
  let directory = previousRoot;
  for (let depth = 0; depth < 5; depth++, directory = path.dirname(directory)) {
    const candidate = path.join(directory, 'release-validation.json');
    try {
      const entry = await fs.lstat(candidate);
      if (entry.isFile() && !entry.isSymbolicLink()) return candidate;
    } catch (error) { if (error.code !== 'ENOENT') throw error; }
    if (directory === path.dirname(directory)) break;
  }
  return null;
}

async function findBaselineVersion(previousRoot) {
  const manifest = await findBaselineManifest(previousRoot);
  if (!manifest) return null;
  return (await strictJson(manifest)).value.release?.versionName ?? null;
}

async function verifyAndroidVersionMetadataOnly(previousRoot, sourceRoot, previousSource, currentSource) {
  const build = androidAppBuild;
  if (!sourceRoot || previousSource.get(build) === currentSource.get(build)) return false;
  const baselineManifest = await findBaselineManifest(previousRoot);
  if (!baselineManifest) return false;
  try {
    const baseline = (await strictJson(baselineManifest)).value;
    if (!['PUBLISHED', 'PUBLISHED_SITE'].includes(baseline.publication?.state)
        || baseline.qualification?.state !== 'PASS') return false;
    const buildText = await fs.readFile(await regularFile(await fs.realpath(sourceRoot), build), 'utf8');
    const version = [...buildText.matchAll(/^\s*versionName\s+"([^"]+)"/gm)];
    return digest(buildText) === currentSource.get(build) && version.length === 1
        && isOnlyAndroidVersionChange(previousSource, currentSource, buildText,
      baseline.release, version[0][1], digest);
  } catch { return false; }
}

async function readPreviousPlan(root, resume) {
  const [plan, provenance, run] = await Promise.all([
    optionalEvidence(root, reusePlan), optionalEvidence(root, provenanceReceipt), readRun(root, '', resume)
  ]);
  verifyComponentReuseBinding(plan, run?.value, provenance);
  const origins = new Map();
  for (const row of plan?.value.decisions ?? []) {
    if (row.componentEvidenceOrigin === undefined) continue;
    if (!groupPattern.test(row.group ?? '') || !shaPattern.test(row.componentEvidenceOrigin ?? '') || origins.has(row.group)) {
      throw Error('INVALID_PREVIOUS_REUSE_PLAN');
    }
    origins.set(row.group, row.componentEvidenceOrigin);
  }
  return {origins, attempted: new Set((run?.value.results ?? []).map(row => row.module))};
}

async function hasGroupDirectory(root, group) {
  try { await fs.lstat(path.join(root, group)); return true; }
  catch (error) { if (error.code === 'ENOENT') return false; throw error; }
}

async function optionalEvidence(root, relative) {
  try { return await strictJson(await regularFile(root, relative)); }
  catch (error) { if (error.code === 'ENOENT') return null; throw error; }
}

async function readRun(root, prefix, resume) {
  const receipt = await optionalEvidence(root, prefix + runReceipt);
  return receipt ?? (resume && prefix === '' ? optionalEvidence(root, 'component-checkpoint.json') : null);
}

async function readOrigin(root, id, resume) {
  const prefix = id === undefined ? '' : 'snapshots/' + id + '/';
  const files = await Promise.all([
    strictJsonAt(root, prefix + inputManifest), strictJsonAt(root, prefix + provenanceReceipt), readRun(root, prefix, resume)
  ]);
  const [inputs, provenance, run] = files;
  if (!run) throw Error('COMPONENT_ORIGIN_RUN_REQUIRED');
  if (id !== undefined && id !== provenance.sha256) throw Error('INVALID_PREVIOUS_ORIGIN_HASH');
  const plan = await optionalEvidence(root, prefix + reusePlan);
  verifyComponentReuseBinding(plan, run.value, provenance);
  const sourceCheck = run.value.sourceStable === false
    ? await Promise.all(sourceCheckFiles.map(file => strictJsonAt(root, prefix + file))) : undefined;
  const origin = verifyComponentOrigin(inputs, run.value, provenance, inputManifest, sourceCheck);
  const release = await readReleaseInputs(root, prefix);
  if (release || provenance.value.releaseInputManifest !== undefined || run.value.releaseInputManifest !== undefined) {
    verifyReleaseInputs(origin, release);
  }
  const boundPlan = plan?.value.schemaVersion === 3 ? [plan] : [];
  return {...origin, runSha256: run.sha256, files: [...files, ...boundPlan, ...(sourceCheck ?? [])],
    fileNames: [...originFiles, ...(boundPlan.length ? [reusePlan] : []), ...(sourceCheck ? sourceCheckFiles : [])], releaseInputs: release};
}

async function originalFile(root, relative) {
  try {
    return await regularFile(root, relative);
  } catch (error) {
    if (error.code === 'ENOENT') throw Error('COMPONENT_ORIGINAL_MISSING:' + relative, {cause: error});
    throw error;
  }
}

async function strictJsonAt(root, relative) {
  return strictJson(await regularFile(root, relative));
}

async function readReleaseInputs(root, prefix) {
  try { return await strictJson(await regularFile(root, prefix + releaseInputs)); }
  catch (error) { if (error.code === 'ENOENT') return null; throw error; }
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const [runRoot, previousRoot, ...arguments_] = process.argv.slice(2);
    let resume = false, sourceRoot = null, fallbackRoot = null;
    for (let index = 0; index < arguments_.length;) {
      if (arguments_[index] === '--resume') { resume = true; arguments_.splice(index, 1); }
      else if (arguments_[index] === '--source-root' && arguments_[index + 1]) {
        sourceRoot = arguments_[index + 1]; arguments_.splice(index, 2);
      } else if (arguments_[index] === '--fallback' && arguments_[index + 1]) {
        fallbackRoot = arguments_[index + 1]; arguments_.splice(index, 2);
      } else index++;
    }
    const {planSha256} = await publishComponentReusePlan(runRoot, previousRoot, arguments_, {resume, sourceRoot, fallbackRoot});
    console.log(planSha256);
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
