import {atfGroups, atfOwnershipCompatible, atfOwnershipPath, hasAtfCollections} from './atf-component-ownership.mjs';
import {atfDependencySelection} from './atf-component-dependencies.mjs';
export {atfDependencyPolicyPath, createAtfDependencySelection} from './atf-component-dependencies.mjs';
export {atfOwnershipPath};
import {readFileSync} from 'node:fs';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {digest} from './source-input-identity.mjs';

export const nonBuildDocumentation = file => file === 'README.md'
    || (/^(?:docs\/|lib\/README\.)/.test(file) && file.endsWith('.md'))
    || (file.endsWith('.md') && /(?:^|\/)src\//.test(file)
        && !/(?:^|\/)src\/[^/]+\/(?:assets|res|resources)\//.test(file))
    || (!/(?:^|\/)src\//.test(file) && file.endsWith('/README.md'));

export function changedInputs(candidate, previous) {
  const paths = new Set([...candidate.keys(), ...previous.keys()]);
  return [...paths].filter(file => candidate.get(file) !== previous.get(file)).sort();
}

const standaloneGovernanceLaunchers = new Set([
  'scripts/AtfStandaloneJava.ps1',
  'scripts/AtfTestChangeBatch.ps1',
  'scripts/run-atf-governance.ps1',
  'scripts/run-documentation-governance.ps1',
  'scripts/run-jvm-inventory.ps1'
]);
export const isStandaloneGovernanceLauncher = file => standaloneGovernanceLaunchers.has(file);
export const androidAppBuild = 'whist-lab-app/app/build.gradle';
export const gameCoreBuild = 'whist-lab-app/game-core/build.gradle';
const androidAppActivity = 'whist-lab-app/app/src/main/java/ro/whistlab/app/MainActivity.java';

// Reverse only the reviewed relocation of an existing document list and its Test input binding.
export function rulesTestInputsBaseline(candidate, text, digest) {
  if (typeof text !== 'string' || digest(text) !== candidate.get(gameCoreBuild)) return;
  const newline = text.includes('\r\n') ? '\r\n' : '\n';
  const documentList = [
    'def ruleDocuments = ["README.md", "ATF_RulesRo.md", "ATF_RulesEn.md"].collect {',
    '    new File(projectDir, "../../docs/game/${it}")', '}'
  ].join(newline);
  const task = 'tasks.register("releaseRulesComponents", Test) {';
  const test = ['tasks.named("test", Test) {', '    inputs.files(ruleDocuments)'].join(newline);
  const current = [documentList, '', task].join(newline);
  const at = text.indexOf(current);
  const taskEnd = text.indexOf(newline + '}', at + current.length);
  const input = '    inputs.files(ruleDocuments)' + newline + '    jacoco.enabled = false';
  const block = text.slice(at, taskEnd);
  if (at < 0 || taskEnd < 0 || !block.includes(input) || text.split(current).length !== 2
      || text.split(test).length !== 2) return;
  const oldInput = [
    '    inputs.files(new File(rootDir.parentFile, "docs/game/ATF_RulesRo.md"),',
    '                 new File(rootDir.parentFile, "docs/game/ATF_RulesEn.md"))',
    '    jacoco.enabled = false'
  ].join(newline);
  const restored = text.slice(0, at) + block.replace(current, task).replace(input, oldInput)
    + text.slice(taskEnd).replace(test, documentList + newline + test);
  return digest(restored);
}

const projectRoot = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '../..');
export const governanceKitPackage = file => /^lib\/atf-governance-kit-1\.0\.0-g\d+\.(?:jar|pom)$/u.test(file);
export const reportingTestPackage = file => /^lib\/atf-reporting-1\.0\.0-j\d+\.(?:jar|pom)$/u.test(file);
export const libraryProvenanceInventory = 'lib/library-provenance.json';

export function governanceKitPinOnly(candidate, previous) {
  const oldPom = previous.get('pom.xml');
  if (!oldPom || oldPom === candidate.get('pom.xml')) return false;
  const pin = inputs => [...inputs.keys()].filter(file => governanceKitPackage(file) && file.endsWith('.jar'));
  const before = pin(previous);
  const after = pin(candidate);
  if (before.length !== 1 || after.length !== 1 || before[0] === after[0]) return false;
  const version = file => file.slice('lib/atf-governance-kit-'.length, -'.jar'.length);
  const token = value => `<atf.governancekit.version>${version(value)}</atf.governancekit.version>`;
  const current = readFileSync(path.join(projectRoot, 'pom.xml'), 'utf8');
  return digest(current) === candidate.get('pom.xml') && current.split(token(after[0])).length === 2
    && digest(current.replace(token(after[0]), token(before[0]))) === oldPom;
}
function reportingPinOnly(candidate, previous) {
  const pin = inputs => [...inputs.keys()].filter(file => reportingTestPackage(file) && file.endsWith(".jar"));
  const before = pin(previous), after = pin(candidate);
  if (before.length !== 1 || after.length !== 1 || before[0] === after[0]
      || !previous.has(before[0].replace(/\.jar$/, ".pom")) || !candidate.has(after[0].replace(/\.jar$/, ".pom"))) return false;
  const token = file => "<atf.reporting.version>" + file.slice("lib/atf-reporting-".length, -4) + "</atf.reporting.version>";
  const current = readFileSync(path.join(projectRoot, "pom.xml"), "utf8");
  return digest(current) === candidate.get("pom.xml") && current.split(token(after[0])).length === 2
    && digest(current.replace(token(after[0]), token(before[0]))) === previous.get("pom.xml");
}

const collectionOwners = readFileSync(path.join(projectRoot, 'config/gradle-app-collections.properties'), 'utf8')
  .split(/\r?\n/).map(line => line.trim()).filter(line => line && !line.startsWith('#'))
  .map(line => line.split('=', 2));
if (collectionOwners.some(([owner, group]) => !owner || !group)
    || new Set(collectionOwners.map(([owner]) => owner)).size !== collectionOwners.length) {
  throw Error('INVALID_GRADLE_APP_COLLECTION_OWNERSHIP');
}
const gradleAppPackages = new Map(collectionOwners.map(([owner, group]) => [owner, `whist-lab-app-${group}`]));

const appGroups = [...new Set(gradleAppPackages.values())];
const gradleGroups = [...appGroups, 'whist-lab-app-atf-card-table-ui', 'whist-lab-app-card-table-core', 'whist-lab-app-rules', 'whist-lab-app-ai'];
const mavenGroups = ['atf-validation', 'atf-test-android', 'release-tools', 'atf-tests'];
const allGroups = [...mavenGroups, ...gradleGroups];
const modernGroups = [...new Set([...allGroups, ...atfGroups])];
const ruleDocument = file => /^docs\/game\/(?:README|ATF_Rules(?:Ro|En))\.md$/.test(file);
const libraryLayoutWorkflow = '.github/workflows/library-layout.yml';
const governanceWorkflow = file => file === libraryLayoutWorkflow
    || file === '.github/workflows/whist-components.yml'
    || file === '.github/workflows/whist-documentation-editions.yml';
const frameworkOnly = file => nonBuildDocumentation(file)
    || file.startsWith('atf-tests/') || file.startsWith('docs/') || file.startsWith('artifacts/')
    || file.startsWith('atf-ui-browser/') || governanceWorkflow(file)
    || file === 'config/documentation-editions.json'
    || file.startsWith('release-tools/config/release-platform-rag-policy.')
    || file.startsWith('config/atf-governance-policy.') || file.startsWith('config/atf-test-suites.')
    || file.startsWith('config/test-collections.') || file.startsWith('scripts/')
    || file.startsWith('.atf-signing/') || file.startsWith('release-tools/');

function appPackageOwner(file, sourceSet) {
  const prefix = new RegExp(`^whist-lab-app/(?:app|whist-presentation)/src/${sourceSet}/java/ro/whistlab/app/`).exec(file);
  if (!prefix) return null;
  const packageRoot = file.slice(prefix[0].length).split('/')[0];
  return gradleAppPackages.get(packageRoot) ?? null;
}

export const isNativeHandLayout = file => /^whist-lab-app\/atf-card-table-ui\/src\/main\/java\/ro\/cardtable\/ui\/(?:hand\/(?:HandFan|MeasuredHandLayout)|cards\/CardFaceView)\.java$/.test(file);

function affectedGroups(file) {
  // This inventory is checked by every RAG evaluation. A change to the inventory
  // must not invalidate the independent Maven framework suite by itself.
  if (file === 'config/documentation-editions.json') return [];
  if (file.startsWith('release-tools/')) return ['release-tools', 'atf-tests'];
  if (ruleDocument(file)) return ['whist-lab-app-rules', 'atf-tests'];
  if (file.startsWith('.github/')) return governanceWorkflow(file) ? ['atf-tests'] : allGroups;
  if (frameworkOnly(file)) return ['atf-tests'];

  if (file.startsWith('atf-validation/')) return ['atf-validation', 'atf-tests'];
  if (file.startsWith('atf-test-android/')) return ['atf-test-android', 'atf-tests'];
  if (file.startsWith('atf-tests/')) return ['atf-tests'];

  if (file === 'pom.xml' || file.startsWith('.mvn/')) return [...new Set([...mavenGroups, ...atfGroups])];
  if (file.endsWith('/pom.xml') || file.startsWith('lib/')) return allGroups;

  if (file === 'config/gradle-app-collections.properties') return [...appGroups, 'atf-tests'];
  if (file === 'whist-lab-app/gradle/app-component-collections.gradle') return [...appGroups, 'atf-tests'];
  if (file === 'config/gradle-audit-collections.properties' || /^config\/gradle-[^/]+\.properties$/.test(file)
      || file.startsWith('whist-lab-app/gradle/') || file.startsWith('whist-lab-app/gradle/wrapper/')
      || ['whist-lab-app/build.gradle', 'whist-lab-app/settings.gradle', 'whist-lab-app/gradle.properties'].includes(file)
      || file.startsWith('whist-lab-app/test-audit/')) return [...gradleGroups, 'atf-tests'];

  // The shared Android launcher has no input edge into the independent AI JVM artifact.
  if (file === androidAppActivity) return allGroups.filter(group => group !== 'whist-lab-app-ai');
  if (/^whist-lab-app\/(?:app|whist-presentation)\/src\/main\/java\/ro\/whistlab\/app\//.test(file)) {
    const owner = appPackageOwner(file, 'main');
    return owner ? [owner, 'atf-tests'] : allGroups;
  }
  if (file.startsWith('whist-lab-app/app/src/test/java/ro/whistlab/app/')) {
    const owner = appPackageOwner(file, 'test');
    return owner ? [owner, 'atf-tests'] : allGroups;
  }
  if (file.startsWith('whist-lab-app/app/src/rasterTest/')) return ['whist-lab-app-history', 'atf-tests'];
  if (file.startsWith('whist-lab-app/app/')) return [...appGroups, 'atf-tests'];
  if (file.startsWith('whist-lab-app/whist-presentation/src/main/achievement-rules/')
      || file === 'whist-lab-app/whist-presentation/achievement-catalog.gradle')
    return ['whist-lab-app-achievements', 'atf-tests'];
  if (file.startsWith('whist-lab-app/whist-presentation/')) return [...appGroups, 'atf-tests'];
  if (/^whist-lab-app\/card-table-core\/src\/(?:test|unitTest)\//.test(file))
    return ['whist-lab-app-card-table-core', 'atf-tests'];
  if (file.startsWith('whist-lab-app/card-table-core/'))
    return [...appGroups, 'whist-lab-app-atf-card-table-ui', 'whist-lab-app-card-table-core', 'atf-tests'];

  // Core, names and the shared presentation library are dependencies of the app collections.
  if (file.startsWith('whist-lab-app/game-core/src/main/java/ro/whistlab/core/rules/HowToPlay.java'))
    return ['whist-lab-app-rules', 'atf-tests'];
  if (file.startsWith('whist-lab-app/game-core/') || file.startsWith('whist-lab-app/card-table-names/'))
    return [...appGroups, 'whist-lab-app-rules', 'atf-tests'];
  if (isNativeHandLayout(file))
    return ['whist-lab-app-bidding', 'whist-lab-app-display', 'whist-lab-app-atf-card-table-ui', 'atf-tests'];
  if (file.startsWith('whist-lab-app/atf-card-table-ui/'))
    return [...appGroups, 'whist-lab-app-atf-card-table-ui', 'atf-tests'];
  if (file.startsWith('whist-lab-app/ai-lab/')) return ['whist-lab-app-rules', 'atf-tests'];
  if (file.startsWith('whist-lab-app/algorithm-build/') || file.startsWith('whist-lab-app/ios-bridge/'))
    return ['atf-tests'];
  if (file.startsWith('whist-lab-app/')) return [...gradleGroups, 'atf-tests'];

  if (/^config\/whist-[^/]+\.(?:json|ya?ml)$/.test(file)) return [...gradleGroups, 'atf-tests'];
  if (file.startsWith('config/')) return ['atf-tests'];

  // New or unclassified paths fail closed: establish ownership before reusing old evidence.
  return allGroups;
}

function ownsIndependentScore(file) {
  return /^(?:whist-lab-app\/(?:ai-lab|algorithm-build|test-audit|gradle)\/|lib\/atf-(?:reporting|test-kit)-)/.test(file)
    || /^(?:whist-lab-app\/(?:gradlew(?:\.bat)?|(?:build|settings)\.gradle|gradle\.properties)|config\/gradle-audit-collections\.properties|scripts\/(?:AtfComponentSelection|run-component-suites)\.ps1)$/.test(file)
    || file === 'pom.xml';
}

export function componentEvidenceScope(group, releaseInputs, executionInputs, options) {
  return componentEvidenceScopes([group], releaseInputs, executionInputs, options)[0];
}

export function componentEvidenceScopes(groups, releaseInputs, executionInputs,
    {androidVersionMetadataOnly = false, rulesBaselineSha256, selectDependencies = atfDependencySelection} = {}) {
  const changed = changedInputs(releaseInputs, executionInputs);
  const modern = hasAtfCollections(releaseInputs);
  const knownGroups = modern ? modernGroups : allGroups;
  const isUnknown = group => changed.length > 0 && !knownGroups.includes(group);
  const unknown = () => ({decision: 'RUN', reason: 'UNKNOWN_SUITE_FAIL_CLOSED', changed: [...changed],
    affected: [...changed], affectedGroups: [...allGroups]});
  if (groups.every(isUnknown)) return groups.map(unknown);

  const compatible = atfOwnershipCompatible(releaseInputs, executionInputs);
  const reportingOnly = modern && compatible && changed.some(reportingTestPackage) && reportingPinOnly(releaseInputs, executionInputs);
  const classified = changed.map(file => {
    if (file === atfOwnershipPath && compatible) return {file, groups: []};
    // This workflow invokes the pinned library-layout action independently of the app build.
    if (modern && compatible && file === libraryLayoutWorkflow) return {file, groups: ['atf-tests-github']};
    // The audited Gradle test fixture and Maven reporting consumers load the selected pair.
    if (reportingOnly && (file === "pom.xml" || reportingTestPackage(file))) {
      return {file, groups: [...atfGroups, "atf-test-android", ...gradleGroups], testOnly: true};
    }
    if (modern && compatible && (governanceKitPackage(file)
        || file === 'pom.xml' && governanceKitPinOnly(releaseInputs, executionInputs))) {
      return {file, groups: [...atfGroups], testOnly: true};
    }
    if (modern && compatible && file === libraryProvenanceInventory) return {file, groups: ['atf-tests', 'atf-tests-documentation']};
    let groups = file === gameCoreBuild && rulesBaselineSha256 && executionInputs.get(file) === rulesBaselineSha256
      ? ['whist-lab-app-rules', 'atf-tests'] : affectedGroups(file);
    if (modern) {
      // Markdown and dossier bytes have no launcher/runtime dependency. Other code
      // dependencies remain conservative until a narrower edge is qualified.
      if (nonBuildDocumentation(file)) groups = ruleDocument(file)
        ? ['atf-tests-documentation', 'whist-lab-app-rules'] : ['atf-tests-documentation'];
      else if (groups.includes('atf-tests') && file !== 'pom.xml') {
        const dependency = selectDependencies(file, releaseInputs, executionInputs);
        groups = [...new Set([...groups.filter(group => group !== 'atf-tests'), ...dependency.groups])];
        if (!compatible) groups = [...new Set([...groups, ...atfGroups])];
        return {file, groups, dependency};
      }
      if (/^lib\/README\./.test(file)) groups = [...new Set([...groups, 'atf-tests'])];
      if (!compatible) groups = [...new Set([...groups, ...atfGroups])];
    } else if (!compatible) groups = [...new Set([...groups, 'atf-tests'])];
    return {file, groups};
  });
  if (modern) {
    for (const row of classified) {
      if (!row.testOnly && !nonBuildDocumentation(row.file) && ownsIndependentScore(row.file) && !row.groups.includes('whist-lab-app-ai')) {
        row.groups = [...row.groups, 'whist-lab-app-ai'];
      }
    }
  }
  const alwaysEvaluatedRagChecks = [...new Set(classified
    .filter(row => row.file === 'config/documentation-editions.json')
    .map(() => 'DOCUMENTATION_EDITIONS'))].sort();
  const owningChanges = androidVersionMetadataOnly ? classified.filter(row => row.file !== androidAppBuild) : classified;
  const unclassified = new Set(owningChanges.filter(row => knownGroups.every(group => row.groups.includes(group)))
    .map(row => row.file));
  const allAffectedGroups = [...new Set(owningChanges.flatMap(row => row.groups))].sort();
  const dependencies = classified.filter(row => row.dependency);
  return groups.map(group => {
    if (isUnknown(group)) return unknown();
    const affected = owningChanges.filter(row => row.groups.includes(group)).map(row => row.file);
    const decision = affected.length ? 'RUN' : changed.length ? 'REUSE' : 'MATCH';
    const reason = affected.length
        ? affected.some(file => unclassified.has(file)) ? 'UNKNOWN_INPUT_FAIL_CLOSED' : 'OWNED_OR_SHARED_INPUT_CHANGED'
        : alwaysEvaluatedRagChecks.length ? 'RAG_GATE_ONLY'
          : changed.length ? 'OWNED_INPUTS_UNCHANGED' : 'IDENTICAL_INPUTS';
    return {decision, reason, changed: [...changed], affected, affectedGroups: [...allAffectedGroups],
      alwaysEvaluatedRagChecks: [...alwaysEvaluatedRagChecks],
      ...(dependencies.length ? {dependencyEvidence: dependencies.map(row => ({path: row.file, ...row.dependency}))} : {})};
  });
}
