import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {componentInputMap, digest, inputFingerprint} from './source-input-identity.mjs';

const hash = /^[a-f0-9]{64}$/;
const commit = /^[a-f0-9]{40}$/;
const validatorInput = file => /^atf-tests\/tools\/[^/]+\.mjs$/.test(file);
const editorial = file => /^docs\/.+\.md$/.test(file) || /(?:^|\/)README(?:\.[\w-]+)?\.md$/.test(file)
  || file === 'config/documentation-editions.json';
const scenarioInput = file => /^(?:atf-test-android|scripts)\//.test(file);
const autoGameScenario = 'atf-test-android/src/test/java/atf/android/e2e/release/autogame/AutoGameReleaseScenario.java';
const select = (inputs, predicate) => new Map([...inputs].filter(([file]) => predicate(file)));
const runtimeInput = file => !editorial(file) && !validatorInput(file) && !scenarioInput(file);
const browserOnly = file => file.startsWith('atf-ui-browser/');
const verificationOnly = file => /^atf-(?:tests|validation)\/src\/test\//.test(file)
  || /^atf-tests\/src\/main\/java\/atf\/tests\/documentation\/.+\.java$/.test(file)
  || /^release-tools\/(?:scripts\/[A-Za-z0-9-]+\.ps1|src\/test\/)/.test(file)
  || ['config/atf-catalog-repair-profile.json', 'config/atf-component-collections.json', 'config/atf-component-dependencies.json', 'config/atf-component-reader-seals.json'].includes(file);

export function admitWebOnlyRuntimeChanges(originalFiles, currentFiles) {
  const original = select(componentInputMap(originalFiles), runtimeInput);
  const current = select(componentInputMap(currentFiles), runtimeInput);
  const changed = [...new Set([...original.keys(), ...current.keys()])]
    .filter(file => original.get(file) !== current.get(file)).sort();
  if (!changed.length || changed.some(file => !browserOnly(file))) throw Error('ANDROID_E2E_RUNTIME_CHANGED');
  const originalAndroid = select(original, file => !browserOnly(file));
  const currentAndroid = select(current, file => !browserOnly(file));
  if (!originalAndroid.size || !currentAndroid.size) throw Error('ANDROID_E2E_RUNTIME_CHANGED');
  const androidBefore = inputFingerprint(originalAndroid);
  const androidAfter = inputFingerprint(currentAndroid);
  if (androidBefore !== androidAfter) throw Error('ANDROID_E2E_RUNTIME_CHANGED');
  return {kind: 'UNCHANGED_ANDROID_RUNTIME_WITH_WEB_ONLY_INPUTS', changedInputs: changed,
    androidRuntimeFingerprint: androidAfter};
}

// This admission is evaluated only after the installed APK, original receipt and
// unchanged native scenario identity have been bound. Never rewrite their source.
export function admitVerificationRuntimeChanges(originalFiles, currentFiles) {
  const original = select(componentInputMap(originalFiles), runtimeInput);
  const current = select(componentInputMap(currentFiles), runtimeInput);
  const changed = [...new Set([...original.keys(), ...current.keys()])]
    .filter(file => original.get(file) !== current.get(file)).sort();
  if (changed.every(browserOnly)) return admitWebOnlyRuntimeChanges(originalFiles, currentFiles);
  if (!changed.length || changed.some(file => !browserOnly(file) && !verificationOnly(file)))
    throw Error('ANDROID_E2E_RUNTIME_CHANGED');
  const buildInput = file => !browserOnly(file) && !verificationOnly(file);
  const before = select(original, buildInput), after = select(current, buildInput);
  if (!before.size || !after.size || inputFingerprint(before) !== inputFingerprint(after))
    throw Error('ANDROID_E2E_RUNTIME_CHANGED');
  return {kind: 'UNCHANGED_ANDROID_BUILD_WITH_VERIFICATION_ONLY_INPUTS', changedInputs: changed,
    androidRuntimeFingerprint: inputFingerprint(after)};
}
const revision = inputs => ({fingerprint: inputFingerprint(inputs),
  files: [...inputs].sort(([a], [b]) => a < b ? -1 : a > b ? 1 : 0).map(([file, sha256]) => ({path: file, sha256}))});

export const e2eSourcePath = group => 'reports/e2e/' + group + '/source-provenance.json';
export function e2eSourceSnapshotPath(fingerprint) {
  if (!hash.test(fingerprint ?? '')) throw Error('ANDROID_E2E_EXECUTION_SOURCE_CHANGED');
  return 'reports/e2e/sources/' + fingerprint + '/source-inputs.json';
}

export function nativeSourceIdentity(files) {
  const inputs = componentInputMap(files);
  const validators = select(inputs, validatorInput);
  const scenarios = select(inputs, file => !editorial(file) && scenarioInput(file));
  const runtime = select(inputs, file => !editorial(file) && !validatorInput(file) && !scenarioInput(file));
  if (!runtime.size || !scenarios.size || !validators.size) throw Error('ANDROID_E2E_SOURCE_PARTITIONS_REQUIRED');
  return {runtimeFingerprint: inputFingerprint(runtime), scenarioFingerprint: inputFingerprint(scenarios),
    snapshotValidatorFingerprint: inputFingerprint(validators)};
}

function admitOwnedScenarioChange(before, after, flow) {
  const original = select(componentInputMap(before), file => !editorial(file) && scenarioInput(file));
  const current = select(componentInputMap(after), file => !editorial(file) && scenarioInput(file));
  const changes = [...new Set([...original.keys(), ...current.keys()])]
    .filter(file => original.get(file) !== current.get(file));
  if (!flow || flow === 'signed-release-auto-game' || changes.length !== 1 || changes[0] !== autoGameScenario
      || !original.has(autoGameScenario) || !current.has(autoGameScenario)) {
    throw Error('ANDROID_E2E_SCENARIO_INPUTS_CHANGED');
  }
  return {kind: 'UNCHANGED_FLOW_WITH_AUTOGAME_SCENARIO_UPDATE', changedInputs: changes,
    affectedFlow: 'signed-release-auto-game', unchangedFlow: flow};
}

export function verifyNativeSourceDocument(manifest, document) {
  const value = document.value;
  const entry = manifest.integrity?.files?.filter(row => row.path === manifest.source?.inputManifest);
  if (entry?.length !== 1 || entry[0].sha256 !== document.sha256 || entry[0].bytes !== document.bytes.length
      || !commit.test(value.sourceCommit ?? '') || value.sourceCommit !== manifest.source?.sourceCommit
      || value.fingerprint !== manifest.source?.workingTreeFingerprint
      || inputFingerprint(componentInputMap(value.files)) !== value.fingerprint)
    throw Error('ANDROID_E2E_SOURCE_PROVENANCE');
  return value;
}

/** Content-address the running validator independently of the APK's source snapshot. */
export async function measureNativeValidator(directory = path.dirname(fileURLToPath(import.meta.url))) {
  const inputs = new Map();
  for (const entry of await fs.readdir(directory, {withFileTypes: true})) {
    if (!entry.name.endsWith('.mjs')) continue;
    if (!entry.isFile()) throw Error('ANDROID_E2E_VALIDATOR_INDIRECT');
    const file = path.join(directory, entry.name);
    if (await fs.realpath(file) !== path.resolve(file)) throw Error('ANDROID_E2E_VALIDATOR_INDIRECT');
    inputs.set('atf-tests/tools/' + entry.name, digest(await fs.readFile(file)));
  }
  if (!inputs.size) throw Error('ANDROID_E2E_VALIDATOR_EMPTY');
  return {kind: 'running-native-validator', ...revision(inputs)};
}

export async function verifyNativeValidator(expected) {
  const validator = await measureNativeValidator();
  if (expected !== undefined && (!hash.test(expected) || expected !== validator.fingerprint))
    throw Error('ANDROID_E2E_VALIDATOR_REVISION_CHANGED');
  return validator;
}

export function captureNativeSource(manifest, sourceDocument, receipt, receiptSha256) {
  const source = verifyNativeSourceDocument(manifest, sourceDocument);
  if (receipt.sourceCommit !== source.sourceCommit || receipt.sourceFingerprint !== source.fingerprint)
    throw Error('ANDROID_E2E_EXECUTION_SOURCE_CHANGED');
  return {schemaVersion: 1, kind: 'android-e2e-execution-source',
    releaseVersion: receipt.releaseVersion, installedApkSha256: receipt.installedApkSha256,
    executionReceiptSha256: receiptSha256, reportSha256: receipt.reportSha256,
    sourceCommit: source.sourceCommit, sourceFingerprint: source.fingerprint,
    sourceInputManifest: e2eSourceSnapshotPath(source.fingerprint), sourceInputManifestSha256: sourceDocument.sha256,
    ...nativeSourceIdentity(source.files)};
}

export async function admitNativeSource({manifest, receipt, receiptSha256, origin, originalSource, currentSource,
  expectedFlow, expectedValidatorFingerprint}) {
  const source = verifyNativeSourceDocument(manifest, currentSource);
  if (origin.schemaVersion !== 1 || origin.kind !== 'android-e2e-execution-source'
      || origin.releaseVersion !== manifest.release?.versionName || origin.releaseVersion !== receipt.releaseVersion
      || origin.installedApkSha256 !== manifest.release?.apkSha256 || origin.installedApkSha256 !== receipt.installedApkSha256
      || origin.executionReceiptSha256 !== receiptSha256 || origin.reportSha256 !== receipt.reportSha256
      || !commit.test(origin.sourceCommit ?? '') || origin.sourceCommit !== receipt.sourceCommit
      || origin.sourceFingerprint !== receipt.sourceFingerprint
      || origin.sourceInputManifest !== e2eSourceSnapshotPath(origin.sourceFingerprint)
      || originalSource.sha256 !== origin.sourceInputManifestSha256
      || originalSource.value.sourceCommit !== origin.sourceCommit || originalSource.value.fingerprint !== origin.sourceFingerprint
      || inputFingerprint(componentInputMap(originalSource.value.files)) !== origin.sourceFingerprint)
    throw Error('ANDROID_E2E_EXECUTION_SOURCE_CHANGED');
  const original = nativeSourceIdentity(originalSource.value.files), current = nativeSourceIdentity(source.files);
  if (Object.entries(original).some(([key, value]) => origin[key] !== value))
    throw Error('ANDROID_E2E_EXECUTION_VALIDATOR_PROVENANCE');
  const runtimeAdmission = original.runtimeFingerprint === current.runtimeFingerprint ? undefined
    : admitVerificationRuntimeChanges(originalSource.value.files, source.files);
  const scenarioAdmission = original.scenarioFingerprint === current.scenarioFingerprint ? undefined
    : admitOwnedScenarioChange(originalSource.value.files, source.files, receipt.flow === expectedFlow ? expectedFlow : null);
  const validator = await verifyNativeValidator(expectedValidatorFingerprint);
  return {executionSourceCommit: origin.sourceCommit, executionSourceFingerprint: origin.sourceFingerprint,
    candidateSourceCommit: source.sourceCommit, candidateSourceFingerprint: source.fingerprint,
    runtimeFingerprint: current.runtimeFingerprint, scenarioFingerprint: current.scenarioFingerprint,
    executionSnapshotValidatorFingerprint: original.snapshotValidatorFingerprint,
    ...(runtimeAdmission ? {runtimeAdmission} : {}), ...(scenarioAdmission ? {scenarioAdmission} : {}), validator};
}
