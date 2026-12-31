import {componentEvidenceScopes, changedInputs, gameCoreBuild, nonBuildDocumentation, isStandaloneGovernanceLauncher, isNativeHandLayout,
  governanceKitPackage, reportingTestPackage, libraryProvenanceInventory} from './component-evidence-scope.mjs';

import {androidFlows} from './android-e2e-contract.mjs';
import {visualChangeContract} from './visual-change-contracts.mjs';
import {digest} from './source-input-identity.mjs';

const android = 'whist-lab-app/';
const app = android + 'app/';
const appBuild = app + 'build.gradle';
export const gitAttributesPath = '.gitattributes';
const managedReportBinaryAttributes = new Set([
  'artifacts/*/reports/compact/report-bodies.bin binary',
  'artifacts/*/reports/compact/templates/**/*.br binary',
]);
const bidding = 'signed-release-bidding';
const autoGame = 'signed-release-auto-game';
const history = 'history-release-sanity';
const achievements = 'signed-release-achievements';
const profile = 'signed-release-home-profile';
const display = 'responsive-ui-sanity';
export const allFlows = Object.keys(androidFlows);

const rules = [
  ['browser-adapter', /^atf-ui-browser\/(?:src\/main\/|whist\/src\/main\/|pages\/|tests\/)/, []],
  ['bidding', /^whist-lab-app\/app\/src\/main\/java\/ro\/whistlab\/app\/bidding\//, [bidding, autoGame]],
  ['achievements', /^whist-lab-app\/app\/(?:src\/main\/(?:java\/ro\/whistlab\/app\/achievements\/|achievement-rules\/)|achievement-catalog\.gradle$)/, [achievements]],
  ['home-profile', /^whist-lab-app\/app\/src\/main\/java\/ro\/whistlab\/app\/profile\//, [profile]],
  ['history', /^whist-lab-app\/app\/src\/main\/java\/ro\/whistlab\/app\/score\//, [history]],
  ['table', /^whist-lab-app\/app\/src\/main\/java\/ro\/whistlab\/app\/(?:table|cards|animation|seat|theme|window)\//, [display, autoGame]],
  ['checkpoint', /^whist-lab-app\/app\/src\/main\/java\/ro\/whistlab\/app\/(?:persistence|lifecycle)\//, [bidding, autoGame, history, achievements]],
  ['game-core', /^whist-lab-app\/game-core\/src\/main\//, [bidding, autoGame, history, achievements]],
  ['card-table-ui', /^whist-lab-app\/atf-card-table-ui\/src\/main\//, [profile, display, autoGame, achievements]],
  ['card-table-core', /^whist-lab-app\/card-table-core\/src\/main\//, [profile, display, autoGame, history, achievements]],
  ['player-names', /^whist-lab-app\/card-table-names\/src\/main\//, [profile, display]]
];

const nonProduct = /^(?:atf-ui-browser\/src\/test\/|atf-validation\/|atf-tests\/|atf-test-android\/|release-tools\/|ios\/|whist-lab-app\/(?:ai-lab|ios-bridge|test-audit|algorithm-build)\/|whist-lab-app\/[^/]+\/src\/(?:test|unitTest|testFixtures|androidTest|rasterTest)\/|\.github\/|\.atf-signing\/)/;
const testConfiguration = /^config\/(?:report-producers\.json|native-storage-components\.json|table-sanity-plan\.json|atf-governance-policy\.json|atf-test-suites\.json|atf-catalog-repair-profile\.json|atf-component-(?:collections|dependencies|reader-seals)\.json|documentation-editions\.json|gradle-(?:app|audit)-collections\.properties|test-collections\.json)$/;
const testLaunchers = /^scripts\/(?:AtfLocalPaths\.ps1|AtfSigningSourcePolicy\.ps1|AtfFileDigest\.ps1|Get-AtfSourceInputs\.ps1|Copy-AtfSourceInputs\.ps1|AtfQualificationSnapshot\.ps1|AtfComponentJvm\.ps1|AtfTestChangeAdmission\.ps1|AtfComponentResume\.ps1|AtfComponentMaven\.ps1|AtfCompilerIdentity\.ps1|AtfComponentMavenReuse\.ps1|AtfQualificationTiming\.ps1|Measure-AtfReleaseCommand\.ps1|AtfAndroidMaven\.ps1|AtfAndroidPackageRegistration\.ps1|AtfAndroidUserReadiness\.ps1|AtfAndroidUserOwnership\.ps1|AtfDeviceLease\.ps1|Invoke-AtfAndroidDisposableUser\.ps1|check-android-release-device\.ps1|export-card-table-ui\.ps1|run-(?:atf-governance|component-suites|whist-collection|whist-native-distribution|whist-responsive-sanity|whist-signed-e2e)\.ps1)$/;

function classify(file, metadataOnly, hasRulesComponents, attributesOnly) {
  if (hasRulesComponents && file === 'whist-lab-app/game-core/src/main/java/ro/whistlab/core/rules/HowToPlay.java') {
    return {rule: 'help-content', e2eGroups: []};
  }
  if (nonBuildDocumentation(file)) return {rule: 'documentation', e2eGroups: []};
  if (file === appBuild && metadataOnly) return {rule: 'android-version-metadata', e2eGroups: []};
  if (file === gitAttributesPath && attributesOnly) return {rule: 'report-storage-attributes', e2eGroups: []};
  if (isNativeHandLayout(file)) return {rule: 'native-hand', e2eGroups: [display, autoGame]};
  for (const [rule, pattern, e2eGroups] of rules) {
    const projected = file.replace(/^whist-lab-app\/whist-presentation\//, 'whist-lab-app/app/');
    if (pattern.test(projected)) return {rule, e2eGroups};
  }
  if (file === 'pom.xml' || governanceKitPackage(file) || reportingTestPackage(file) || file === libraryProvenanceInventory
      || nonProduct.test(file) || testConfiguration.test(file) || testLaunchers.test(file)
      || file === 'scripts/AtfLauncherCapabilities.ps1' || file === 'scripts/AtfComponentSelection.ps1'
      || file === 'scripts/AtfMavenCache.ps1'
      || file === android + 'gradle/component-audit.gradle'
      || file === android + 'gradle/app-component-collections.gradle' || isStandaloneGovernanceLauncher(file)) {
    return {rule: 'non-runtime', e2eGroups: []};
  }
  return {rule: 'unclassified-or-shared-runtime', e2eGroups: allFlows};
}

function onlyManagedReportStorageAttributesAdded(previous, candidate, currentText) {
  const before = previous.get(gitAttributesPath), after = candidate.get(gitAttributesPath);
  if (!before || !after || before === after || typeof currentText !== 'string' || digest(currentText) !== after) return false;

  // Removing whole lines keeps the original bytes, including their line endings.
  const lines = currentText.split(/(?<=\n)/);
  const managed = lines.flatMap((line, index) => managedReportBinaryAttributes.has(line.replace(/\r?\n$/, '')) ? [index] : []);
  if (!managed.length || managed.length > managedReportBinaryAttributes.size) return false;
  const removals = managed.map(index => [index]);
  if (managed.length === managedReportBinaryAttributes.size) removals.push(managed);
  return removals.some(rows => digest(lines.filter((_, index) => !rows.includes(index)).join('')) === before);
}

export function deriveReleaseTestScope(previous, candidate, componentGroups, metadataOnly = false, visualSources = new Map(),
    selectDependencies, rulesBaselineSha256, attributesText) {
  const attributesOnly = onlyManagedReportStorageAttributesAdded(previous, candidate, attributesText);
  const changes = changedInputs(candidate, previous).map(file => {
    const visual = visualChangeContract(file, previous.get(file), candidate.get(file), visualSources.get(file), componentGroups);
    const selected = visual ? {rule: visual.status === 'PROVEN' ? 'visual-contract' : 'visual-contract-fallback',
      visualContract: visual, e2eGroups: visual.status === 'PROVEN' ? visual.e2eGroups : allFlows}
      : file === gameCoreBuild && rulesBaselineSha256 && previous.get(file) === rulesBaselineSha256
        ? {rule: 'release-rules-test-inputs', e2eGroups: []}
        : classify(file, metadataOnly, componentGroups.includes('whist-lab-app-rules'), attributesOnly);
    return {
      path: file,
      kind: !previous.has(file) ? 'ADDED' : !candidate.has(file) ? 'DELETED' : 'MODIFIED',
      ...selected
    };
  });
  const e2eGroups = [...new Set(changes.flatMap(row => row.e2eGroups))].sort();
  const componentScopes = componentEvidenceScopes(componentGroups, candidate, previous,
    {androidVersionMetadataOnly: metadataOnly, rulesBaselineSha256, selectDependencies});
  const components = componentScopes.map(({decision, reason, affected, affectedGroups}, index) =>
    ({group: componentGroups[index], decision, reason, affectedGroups, affectedInputs: affected}));
  return {
    kind: !changes.length ? 'UNCHANGED' : changes.some(row => row.rule === 'documentation') && changes.every(row =>
      ['documentation', 'android-version-metadata'].includes(row.rule))
      ? 'DOCUMENTATION_ONLY' : e2eGroups.length ? 'USER_FLOW' : 'MAINTENANCE',
    userFlowChanged: e2eGroups.length > 0,
    androidVersionMetadataOnly: metadataOnly,
    changes, componentGroups: [...componentGroups], components,
    runComponentGroups: components.filter(row => row.decision === 'RUN').map(row => row.group),
    requiredE2eGroups: e2eGroups
  };
}

// Reverse only the two literal version values and verify the reconstructed bytes against the baseline.
export function isOnlyAndroidVersionChange(previous, candidate, currentText, baselineRelease, version, digest) {
  const previousHash = previous.get(appBuild);
  if (!previousHash || !candidate.has(appBuild) || candidate.get(appBuild) === previousHash
      || typeof currentText !== 'string' || digest(currentText) !== candidate.get(appBuild)
      || !Number.isSafeInteger(baselineRelease.versionCode) || baselineRelease.versionCode < 1) return false;
  const names = [...currentText.matchAll(/^(\s*versionName[ \t]+")([^"\r\n]+)(")/gm)];
  const codes = [...currentText.matchAll(/^(\s*versionCode[ \t]+)(\d+)\b/gm)];
  if (names.length !== 1 || codes.length !== 1 || names[0][2] !== version
      || Number(codes[0][2]) <= baselineRelease.versionCode) return false;
  const reconstructed = currentText
    .replace(names[0][0], () => names[0][1] + baselineRelease.versionName + names[0][3])
    .replace(codes[0][0], () => codes[0][1] + baselineRelease.versionCode);
  return digest(reconstructed) === previousHash;
}
