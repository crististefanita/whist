import {readFileSync as readReportingPom} from 'node:fs';
import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import {test} from 'node:test';
import {allFlows, deriveReleaseTestScope, isOnlyAndroidVersionChange} from './release-test-scope.mjs';
import {gameCoreBuild, rulesTestInputsBaseline} from './component-evidence-scope.mjs';

const groups = ['atf-tests', 'atf-test-android', 'whist-lab-app-bidding', 'whist-lab-app-atf-card-table-ui'];
const build = 'whist-lab-app/app/build.gradle';
const bid = 'whist-lab-app/app/src/main/java/ro/whistlab/app/bidding/BidPolicy.java';
const digest = value => createHash('sha256').update(value).digest('hex');

test('launcher capability probes stay in component qualification while unknown scripts retain Android flows', () => {
  const launcher = 'scripts/AtfLauncherCapabilities.ps1';
  const old = new Map([[launcher, 'old']]);
  const current = new Map([[launcher, 'new']]);
  const known = deriveReleaseTestScope(old, current, groups);
  assert.equal(known.changes[0].rule, 'non-runtime');
  assert.deepEqual(known.requiredE2eGroups, []);
  assert.ok(known.runComponentGroups.includes('atf-tests'));

  current.set('scripts/AtfLauncherCapabilitiesExperimental.ps1', 'new');
  const unknown = deriveReleaseTestScope(old, current, groups);
  assert.deepEqual(unknown.requiredE2eGroups, [...allFlows].sort());
});

test('native distribution probe selects its component without requiring product journeys', () => {
  const probe = 'scripts/run-whist-native-distribution.ps1';
  const selected = deriveReleaseTestScope(new Map([[probe, 'before']]), new Map([[probe, 'after']]), groups);
  assert.equal(selected.changes[0].rule, 'non-runtime');
  assert.deepEqual(selected.requiredE2eGroups, []);
  assert.equal(selected.userFlowChanged, false);
  assert.ok(selected.runComponentGroups.includes('atf-tests'));
});

test('browser-only input changes preserve native journeys while shared game changes select their native consumers', () => {
  const browser = 'atf-ui-browser/src/main/java/ro/cardtable/browser/BrowserGeometry.java';
  const probe = 'atf-ui-browser/tests/responsive-game.mjs';
  const shared = 'whist-lab-app/game-core/src/main/java/ro/whistlab/core/ai/simulation/SearchWork.java';
  const candidate = new Map([[browser, 'changed'], [probe, 'changed']]);
  const webOnly = deriveReleaseTestScope(new Map(), candidate, groups);
  assert.deepEqual(webOnly.changes.map(row => row.rule), ['browser-adapter', 'browser-adapter']);
  assert.deepEqual(webOnly.requiredE2eGroups, []);
  const mixed = deriveReleaseTestScope(new Map(), new Map(candidate).set(shared, 'changed'), groups);
  assert.deepEqual(mixed.requiredE2eGroups, ['history-release-sanity', 'signed-release-achievements',
    'signed-release-auto-game', 'signed-release-bidding']);
});

test('browser reporting unit sources stay in component qualification', () => {
  const browserTest = 'atf-ui-browser/src/test/java/ro/cardtable/testing/browser/reporting/BrowserEvidenceShapeUnitTest.java';
  const before = new Map([[browserTest, 'previous']]);
  const candidate = new Map([[browserTest, 'next']]);
  const selected = deriveReleaseTestScope(before, candidate, groups);
  assert.equal(selected.kind, 'MAINTENANCE');
  assert.equal(selected.changes[0].rule, 'non-runtime');
  assert.deepEqual(selected.requiredE2eGroups, []);
  assert.ok(selected.runComponentGroups.includes('atf-tests'));
  const mixed = deriveReleaseTestScope(before, new Map(candidate).set(bid, 'changed'), groups);
  assert.deepEqual(mixed.requiredE2eGroups, ['signed-release-auto-game', 'signed-release-bidding']);
});

test('only exact managed report storage additions can narrow the attributes change', () => {
  const file = '.gitattributes', original = 'artifacts/** -text\r\n*.java text\r\n';
  const pool = 'artifacts/*/reports/compact/report-bodies.bin binary\r\n';
  const templates = 'artifacts/*/reports/compact/templates/**/*.br binary\r\n';
  const added = original.replace('*.java', pool + templates + '*.java');
  const plan = (before, text, pinned = text) => deriveReleaseTestScope(
    new Map(before === null ? [] : [[file, digest(before)]]), new Map(pinned === null ? [] : [[file, digest(pinned)]]),
    groups, false, new Map(), undefined, undefined, text);
  const selected = plan(original, added);
  assert.equal(selected.kind, 'MAINTENANCE');
  assert.equal(selected.changes[0].rule, 'report-storage-attributes');
  assert.deepEqual(selected.requiredE2eGroups, []);
  assert.ok(selected.runComponentGroups.includes('atf-tests'));
  assert.deepEqual(plan(original + pool, original + pool + templates).requiredE2eGroups, []);

  for (const result of [plan(original, null, added), plan(null, added), plan(original, null),
    plan(original, added.replace('*.java text', '*.java -text')),
    plan(original, added + 'artifacts/*/reports/compact/other.bin binary\r\n'),
    plan(original, added.replaceAll('\r\n','\n')),
    plan(original, added + '*.java -text\r\n', added)]) {
    assert.equal(result.kind, 'USER_FLOW');
    assert.deepEqual(result.requiredE2eGroups, [...allFlows].sort());
  }
});

test('Reporting test fixture packages leave native flows unchanged while application changes still select consumers', () => {
  const versions = version => ['jar', 'pom'].map(ext => ['lib/atf-reporting-1.0.0-j' + version + '.' + ext, 'bytes']);
  const before = new Map(versions(34));
  const after = new Map(versions(35));
  const selected = deriveReleaseTestScope(before, after, groups);
  assert.deepEqual(selected.requiredE2eGroups, []);
  assert.ok(selected.runComponentGroups.includes('atf-tests'));
  assert.ok(deriveReleaseTestScope(before, new Map(after).set(bid, 'changed'), groups).requiredE2eGroups.includes('signed-release-bidding'));
  const unknown = deriveReleaseTestScope(before, new Map(after).set('lib/foreign.jar', 'changed'), groups);
  assert.deepEqual(unknown.requiredE2eGroups, [...allFlows].sort());
});

test('only the exact catalog repair policy is verification-only', () => {
  const profile = 'config/atf-catalog-repair-profile.json';
  const known = deriveReleaseTestScope(new Map(), new Map([[profile, 'added']]), groups);
  assert.equal(known.changes[0].rule, 'non-runtime');
  assert.deepEqual(known.requiredE2eGroups, []);
  const unknown = deriveReleaseTestScope(new Map(), new Map([[profile.replace('.json', '-other.json'), 'added']]), groups);
  assert.deepEqual(unknown.requiredE2eGroups, [...allFlows].sort());
});

test('one catalog profile classification serves the known groups of one release scope', () => {
  const profile = 'config/atf-catalog-repair-profile.json';
  const documentation = 'atf-tests-documentation';
  const android = 'atf-test-android';
  const foreign = 'unknown-component';
  const previous = new Map([['config/atf-component-collections.json', 'catalog'], [profile, 'old']]);
  const candidate = new Map(previous).set(profile, 'new');
  const reads = [];
  const selectDependencies = (file, current, baseline) => {
    assert.equal(current, candidate);
    assert.equal(baseline, previous);
    reads.push(file);
    return {groups: [documentation], status: 'ADMITTED', reason: 'PUBLISHED_CATALOG_REVIEW_DATA'};
  };
  const derive = () => deriveReleaseTestScope(previous, candidate, [foreign, documentation, android],
    false, new Map(), selectDependencies);
  const scope = derive();
  assert.deepEqual(reads, [profile]);
  assert.deepEqual(scope.components.map(({group, decision, reason, affectedInputs}) =>
    [group, decision, reason, affectedInputs]), [
    [foreign, 'RUN', 'UNKNOWN_SUITE_FAIL_CLOSED', [profile]],
    [documentation, 'RUN', 'OWNED_OR_SHARED_INPUT_CHANGED', [profile]],
    [android, 'REUSE', 'OWNED_INPUTS_UNCHANGED', []]
  ]);
  assert.deepEqual(scope.requiredE2eGroups, []);
  assert.deepEqual(derive(), scope);
  assert.deepEqual(reads, [profile, profile]);
});

test('a change to the AI component selector requires offline proof without Android flows', () => {
  const launcher = 'scripts/AtfComponentSelection.ps1';
  const group = 'whist-lab-app-ai';
  const previous = new Map([['config/atf-component-collections.json', 'catalog'], [launcher, 'old']]);
  const selection = deriveReleaseTestScope(previous, new Map(previous).set(launcher, 'new'), [...groups, group]);
  assert.equal(selection.changes[0].rule, 'non-runtime');
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.deepEqual(selection.components.find(row => row.group === group).affectedInputs, [launcher]);
  assert.ok(selection.runComponentGroups.includes(group));
});

test('the shared Android activity retains independent AI proof and all native flows', () => {
  const activity = 'whist-lab-app/app/src/main/java/ro/whistlab/app/MainActivity.java';
  const unknown = activity.replace('MainActivity.java', 'UnknownActivity.java');
  const aiSource = 'whist-lab-app/ai-lab/src/main/java/ro/whistlab/coach/IndependentPlayer.java';
  const group = 'whist-lab-app-ai';
  const selectedGroups = [...groups, group];
  const previous = new Map([['config/atf-component-collections.json', 'catalog'], [activity, 'old']]);
  const candidate = new Map(previous).set(activity, 'changed');
  const scope = deriveReleaseTestScope(previous, candidate, selectedGroups);
  assert.equal(scope.components.find(row => row.group === group).decision, 'REUSE');
  assert.ok(scope.runComponentGroups.includes('whist-lab-app-bidding'));
  assert.deepEqual(scope.requiredE2eGroups, [...allFlows].sort());
  for (const additional of [unknown, aiSource]) {
    const changed = deriveReleaseTestScope(previous, new Map(candidate).set(additional, 'changed'), selectedGroups);
    assert.deepEqual(changed.components.find(row => row.group === group).affectedInputs, [additional]);
  }
});

test('a change to the scoring document keeps unrelated JVM and Android selections reusable', () => {
  const scoring = 'docs/game/README.md', rules = 'whist-lab-app-rules';
  const previous = new Map([['config/atf-component-collections.json', 'catalog'], [scoring, 'old']]);
  const selection = deriveReleaseTestScope(previous, new Map(previous).set(scoring, 'new'),
    [...groups, rules, 'atf-tests-documentation']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.runComponentGroups.includes(rules));
  assert.ok(selection.runComponentGroups.includes('atf-tests-documentation'));
  assert.equal(selection.components.find(row => row.group === 'whist-lab-app-bidding').decision, 'REUSE');
});

test('the bilingual workflow and proven version literals preserve Android component evidence', () => {
  const workflow = '.github/workflows/whist-documentation-editions.yml';
  const previous = new Map([[build, 'old']]);
  const candidate = new Map([[build, 'new'], [workflow, 'added']]);
  const selection = deriveReleaseTestScope(previous, candidate, groups, true);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  const unproven = deriveReleaseTestScope(previous, candidate, groups);
  assert.ok(unproven.runComponentGroups.includes('whist-lab-app-bidding'));
  assert.deepEqual(unproven.requiredE2eGroups, [...allFlows].sort());
  const mixed = deriveReleaseTestScope(previous, new Map(candidate).set(bid, 'changed'), groups, true);
  assert.deepEqual(mixed.runComponentGroups, ['atf-tests', 'whist-lab-app-bidding']);
  assert.deepEqual(mixed.requiredE2eGroups, ['signed-release-auto-game', 'signed-release-bidding']);
});

test('the library-layout workflow only affects its GitHub collection', () => {
  const workflow = '.github/workflows/library-layout.yml';
  const previous = new Map([['config/atf-component-collections.json', 'catalog'], [workflow, 'old']]);
  const selectedGroups = [...groups, 'atf-tests-github'];
  const selection = deriveReleaseTestScope(previous, new Map(previous).set(workflow, 'new'), selectedGroups);
  assert.deepEqual(selection.runComponentGroups, ['atf-tests', 'atf-tests-github']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  const unknown = deriveReleaseTestScope(previous, new Map(previous).set('.github/workflows/unknown.yml', 'new'), selectedGroups);
  assert.ok(unknown.runComponentGroups.includes('whist-lab-app-bidding'));
});

test('only the exact rules Test input relocation bypasses native replay', () => {
  const list = 'def ruleDocuments = ["README.md", "ATF_RulesRo.md", "ATF_RulesEn.md"].collect {\n'
    + '    new File(projectDir, "../../docs/game/${it}")\n}\n';
  const rulesTask = 'tasks.register("releaseRulesComponents", Test) {\n';
  const standard = 'tasks.named("test", Test) {\n    inputs.files(ruleDocuments)\n}\n';
  const runtime = 'dependencies { implementation project(":card-table-names") }\n\n';
  const old = runtime + rulesTask + '    inputs.files(new File(rootDir.parentFile, "docs/game/ATF_RulesRo.md"),\n'
    + '                 new File(rootDir.parentFile, "docs/game/ATF_RulesEn.md"))\n'
    + '    jacoco.enabled = false\n}\n\n' + list + standard;
  const changed = runtime + list + '\n' + rulesTask + '    inputs.files(ruleDocuments)\n    jacoco.enabled = false\n}\n\n' + standard;
  const plan = text => {
    const inventory = new Map([[gameCoreBuild, digest(text)]]);
    return deriveReleaseTestScope(new Map([[gameCoreBuild, digest(old)]]), inventory,
      [...groups, 'whist-lab-app-rules'], false, new Map(), undefined, rulesTestInputsBaseline(inventory, text, digest));
  };
  assert.deepEqual(plan(changed).runComponentGroups, ['atf-tests', 'whist-lab-app-rules']);
  assert.deepEqual(plan(changed).requiredE2eGroups, []);
  assert.deepEqual(plan(changed.replace(':card-table-names', ':ai-lab')).requiredE2eGroups, [...allFlows].sort());
  assert.deepEqual(plan(changed.replace('jacoco.enabled = false', 'jacoco.enabled = true')).requiredE2eGroups, [...allFlows].sort());
});

test('application collection wiring keeps raster coverage offline without invalidating independent modules', () => {
  const catalog=['atf-tests','whist-lab-app-commands','whist-lab-app-bidding','whist-lab-app-display',
    'whist-lab-app-history','whist-lab-app-achievements','whist-lab-app-card-table-core',
    'whist-lab-app-atf-card-table-ui','whist-lab-app-rules'];
  const scope=file=>deriveReleaseTestScope(new Map(),new Map([[file,'changed']]),catalog);
  const wiring=scope('whist-lab-app/gradle/app-component-collections.gradle');
  assert.deepEqual(wiring.requiredE2eGroups,[]);
  assert.deepEqual(wiring.components.filter(row=>row.decision!=='RUN').map(row=>row.group),
    ['whist-lab-app-card-table-core','whist-lab-app-atf-card-table-ui','whist-lab-app-rules']);
  const raster=scope('whist-lab-app/app/src/rasterTest/java/ro/whistlab/app/score/raster/Fixture.java');
  assert.deepEqual(raster.runComponentGroups,['atf-tests','whist-lab-app-history']);
  assert.deepEqual(raster.requiredE2eGroups,[]);
  const unknown=scope('whist-lab-app/gradle/unknown-runtime.gradle');
  assert.deepEqual(unknown.requiredE2eGroups,[...allFlows].sort());
  assert.equal(unknown.components.every(row=>row.decision==='RUN'),true);
});

test('presentation module ownership preserves core reuse and excludes unit fixtures from Android journeys', () => {
  const all=['atf-tests','atf-validation','atf-test-android','whist-lab-app-card-table-core',
    'whist-lab-app-atf-card-table-ui','whist-lab-app-bidding','whist-lab-app-display','whist-lab-app-rules'];
  const scope=file=>deriveReleaseTestScope(new Map(),new Map([[file,'changed']]),all);
  const units=scope('whist-lab-app/card-table-core/src/unitTest/java/demo/UnitTest.java');
  assert.deepEqual(units.runComponentGroups,['atf-tests','whist-lab-app-card-table-core']);
  assert.deepEqual(units.requiredE2eGroups,[]);
  const native=scope('whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/cards/CardFaceView.java');
  assert.deepEqual(native.runComponentGroups,['atf-tests','whist-lab-app-atf-card-table-ui',
    'whist-lab-app-bidding','whist-lab-app-display']);
  assert.deepEqual(native.requiredE2eGroups,['responsive-ui-sanity','signed-release-auto-game']);
  const hand='whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/hand/';
  for (const name of ['HandFan','MeasuredHandLayout']) {
    assert.deepEqual(scope(hand + name + '.java').requiredE2eGroups,native.requiredE2eGroups);
  }
  const profile=scope('whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/profile/PlayerNameLengthFilter.java');
  assert.ok(profile.requiredE2eGroups.includes('signed-release-home-profile'));
  const core=scope('whist-lab-app/card-table-core/src/main/java/ro/cardtable/ui/menu/MenuTypography.java');
  assert.ok(core.runComponentGroups.includes('whist-lab-app-card-table-core'));
  assert.ok(core.runComponentGroups.includes('whist-lab-app-atf-card-table-ui'));
  assert.ok(!core.runComponentGroups.includes('whist-lab-app-rules'),'Presentation does not alter game rules');
  const bid=scope('whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/bidding/HumanBidSelection.java');
  assert.deepEqual(bid.runComponentGroups,['atf-tests','whist-lab-app-bidding']);
  assert.deepEqual(bid.requiredE2eGroups,['signed-release-auto-game','signed-release-bidding']);
  console.log('Presentation ownership observations: '+JSON.stringify({units:units.runComponentGroups,native:native.runComponentGroups,core:core.runComponentGroups,bid:bid.runComponentGroups}));
});

test('a bidding change requires the native bidding and AutoGame selections', () => {
  const selection = deriveReleaseTestScope(new Map([[bid, 'old']]), new Map([[bid, 'new']]), groups);
  assert.equal(selection.kind, 'USER_FLOW');
  assert.deepEqual(selection.requiredE2eGroups, ['signed-release-auto-game', 'signed-release-bidding']);
  assert.deepEqual(selection.runComponentGroups, ['atf-tests', 'whist-lab-app-bidding']);
  assert.deepEqual(selection.changes[0], {
    path: bid, kind: 'MODIFIED', rule: 'bidding', e2eGroups: ['signed-release-bidding', 'signed-release-auto-game']
  });
});

test('a changed app package reruns its declared owner while unchanged suites reuse hash-bound evidence', () => {
  const all = ['atf-validation', 'atf-test-android', 'atf-tests', 'whist-lab-app-achievements',
    'whist-lab-app-atf-card-table-ui', 'whist-lab-app-bidding', 'whist-lab-app-commands',
    'whist-lab-app-display', 'whist-lab-app-history', 'whist-lab-app-rules'];
  const old = new Map([['whist-lab-app/app/src/main/java/ro/whistlab/app/navigation/GameCommand.java', 'old']]);
  const current = new Map([[[...old.keys()][0], 'new']]);
  const selection = deriveReleaseTestScope(old, current, all);
  const decisions = new Map(selection.components.map(row => [row.group, row]));
  assert.deepEqual(selection.runComponentGroups, ['atf-tests', 'whist-lab-app-commands']);
  assert.equal(decisions.get('whist-lab-app-commands').decision, 'RUN');
  assert.equal(decisions.get('whist-lab-app-commands').reason, 'OWNED_OR_SHARED_INPUT_CHANGED');
  for (const group of all.filter(name => !['atf-tests', 'whist-lab-app-commands'].includes(name))) {
    assert.equal(decisions.get(group).decision, 'REUSE', group);
    assert.deepEqual(decisions.get(group).affectedInputs, [], group);
  }
});

test('package ownership covers product, score and test sources and rejects an unmapped package conservatively', () => {
  const all = ['atf-validation', 'atf-test-android', 'atf-tests', 'whist-lab-app-achievements',
    'whist-lab-app-atf-card-table-ui', 'whist-lab-app-bidding', 'whist-lab-app-commands',
    'whist-lab-app-display', 'whist-lab-app-history', 'whist-lab-app-rules'];
  for (const [file, owner] of [
    ['whist-lab-app/app/src/main/java/ro/whistlab/app/achievements/AchievementCatalog.java', 'whist-lab-app-achievements'],
    ['whist-lab-app/app/src/test/java/ro/whistlab/app/score/ScoreHistoryTableComponentTest.java', 'whist-lab-app-history'],
    ['whist-lab-app/whist-presentation/src/main/java/ro/whistlab/app/localization/WhistUiText.java', 'whist-lab-app-display']
  ]) {
    const scope = deriveReleaseTestScope(new Map(), new Map([[file, 'changed']]), all);
    assert.deepEqual(scope.runComponentGroups, ['atf-tests', owner], file);
    assert.equal(scope.components.find(row => row.group === owner).decision, 'RUN', file);
  }
  const unknown = deriveReleaseTestScope(new Map(), new Map([[
    'whist-lab-app/app/src/main/java/ro/whistlab/app/newpackage/UnknownContract.java', 'changed'
  ]]), all);
  assert.deepEqual(unknown.runComponentGroups, all);
});

test('shared Gradle dependencies invalidate their consumers and unknown paths fail closed', () => {
  const all = ['atf-validation', 'atf-test-android', 'atf-tests', 'whist-lab-app-achievements',
    'whist-lab-app-atf-card-table-ui', 'whist-lab-app-bidding', 'whist-lab-app-commands',
    'whist-lab-app-display', 'whist-lab-app-history', 'whist-lab-app-rules'];
  const core = deriveReleaseTestScope(new Map(), new Map([[
    'whist-lab-app/game-core/src/main/java/ro/whistlab/core/session/GameSession.java', 'changed'
  ]]), all);
  assert.deepEqual(core.runComponentGroups, all.filter(group => !['atf-validation', 'atf-test-android',
    'whist-lab-app-atf-card-table-ui'].includes(group)));
  const unknown = deriveReleaseTestScope(new Map(), new Map([['new-runtime/Unknown.java', 'changed']]), all);
  assert.deepEqual(unknown.runComponentGroups, all);
  assert.ok(unknown.components.every(row => row.reason === 'UNKNOWN_INPUT_FAIL_CLOSED'));
});

test('editorial additions and removals run governance and preserve reusable evidence', () => {
  const old = new Map([['README.md', 'old']]);
  const current = new Map([['docs/testing/Guide.md', 'new']]);
  const selection = deriveReleaseTestScope(old, current, groups);
  assert.equal(selection.kind, 'DOCUMENTATION_ONLY');
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.deepEqual(selection.changes.map(row => row.kind), ['DELETED', 'ADDED']);
  assert.deepEqual(selection.components.map(row => row.decision), ['RUN', 'REUSE', 'REUSE', 'REUSE']);
});

test('Markdown guides embedded in source directories run governance without replaying product suites', () => {
  const guides = [
    'whist-lab-app/atf-card-table-ui/src/main/java/ro/cardtable/ui/score/README.md',
    'whist-lab-app/app/src/main/java/ro/whistlab/app/bidding/README.md'
  ];
  const previous = new Map(guides.map(file => [file, 'old']));
  const candidate = new Map(guides.map(file => [file, 'new']));
  const selection = deriveReleaseTestScope(previous, candidate, groups);
  assert.equal(selection.kind, 'DOCUMENTATION_ONLY');
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.changes.every(change => change.rule === 'documentation'));
  assert.ok(selection.components.filter(row => row.group !== 'atf-tests')
    .every(row => row.decision === 'REUSE'));
});

test('a qualification policy edit affects governance and leaves the game build evidence reusable', () => {
  const file = 'release-tools/config/release-platform-rag-policy.json';
  const selection = deriveReleaseTestScope(new Map([[file, 'old']]), new Map([[file, 'new']]), groups);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.deepEqual(selection.requiredE2eGroups, []);
});

test('a bilingual review record reruns governance without replaying unchanged game or device tests', () => {
  const file='config/documentation-editions.json';
  const selection=deriveReleaseTestScope(new Map([[file,'old']]),new Map([[file,'new']]),groups);
  assert.deepEqual(selection.runComponentGroups,[]);
  assert.equal(selection.components.find(row => row.group === 'atf-tests').reason,'RAG_GATE_ONLY');
  assert.deepEqual(selection.requiredE2eGroups,[]);
  const changedRuntime=deriveReleaseTestScope(new Map([[bid,'old']]),new Map([[bid,'new'],[file,'new']]),groups);
  assert.deepEqual(changedRuntime.requiredE2eGroups,['signed-release-auto-game','signed-release-bidding']);
});

test('Gradle component checkpoint and audit changes keep qualification offline', () => {
  const changes = ['whist-lab-app/gradle/component-audit.gradle',
    'whist-lab-app/test-audit/src/testFixtures/java/atf/gradle/audit/verification/GradleTaskCheckpoint.java'];
  const selection = deriveReleaseTestScope(new Map(), new Map(changes.map(file => [file, 'new'])), groups);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.changes.every(row => row.rule === 'non-runtime'));
  assert.ok(selection.runComponentGroups.includes('whist-lab-app-bidding'));
  assert.ok(selection.runComponentGroups.includes('whist-lab-app-atf-card-table-ui'));
});

test('standalone governance launchers rerun only the offline governance component', () => {
  const paths = ['scripts/AtfStandaloneJava.ps1', 'scripts/run-jvm-inventory.ps1',
    'scripts/run-documentation-governance.ps1', 'scripts/run-atf-governance.ps1', 'scripts/AtfTestChangeBatch.ps1',
    'scripts/AtfTestChangeAdmission.ps1'];
  const candidate = new Map(paths.map(file => [file, 'new']));
  const selection = deriveReleaseTestScope(new Map(), candidate, groups);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.changes.every(change => change.rule === 'non-runtime'));
});

test('qualification path and UI export helpers require offline governance without native replay', () => {
  const helpers = ['scripts/AtfComponentMaven.ps1', 'scripts/AtfMavenCache.ps1'];
  const helperScope = deriveReleaseTestScope(new Map(), new Map(helpers.map(file => [file, 'new'])), groups);
  assert.deepEqual(helperScope.runComponentGroups, ['atf-tests']);
  assert.deepEqual(helperScope.requiredE2eGroups, []);
  const paths = ['scripts/AtfLocalPaths.ps1', 'scripts/export-card-table-ui.ps1'];
  const selection = deriveReleaseTestScope(new Map(), new Map(paths.map(file => [file, 'new'])), groups);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.changes.every(change => change.rule === 'non-runtime'));
});

test('release-tools module and adapters require offline components but no game E2E', () => {
  const groups = ['atf-tests', 'atf-validation', 'atf-test-android', 'release-tools'];
  for (const file of ['release-tools/pom.xml', 'release-tools/src/main/java/atf/release/tools/RagAdvisoryGate.java',
    'release-tools/scripts/Invoke-ReleaseRag.ps1', 'release-tools/.atf-signing/README.md']) {
    const selection = deriveReleaseTestScope(new Map(), new Map([[file, 'new']]), groups);
    assert.equal(selection.kind, file.endsWith('/README.md') ? 'DOCUMENTATION_ONLY' : 'MAINTENANCE', file);
    assert.deepEqual(selection.runComponentGroups, ['atf-tests', 'release-tools'], file);
    assert.deepEqual(selection.requiredE2eGroups, [], file);
  }
});

for (const file of ['scripts/AtfComponentJvm.ps1', 'scripts/AtfSigningSourcePolicy.ps1']) {
test(`${file} requires offline components without selecting native game flows`, () => {
  const selection = deriveReleaseTestScope(new Map(), new Map([[file, 'new']]), groups);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.runComponentGroups.includes('atf-tests'));
  const runtime = deriveReleaseTestScope(new Map(), new Map([[file, 'new'], [bid, 'changed']]), groups);
  assert.deepEqual(runtime.requiredE2eGroups, ['signed-release-auto-game', 'signed-release-bidding']);
});
}


test('unclassified shared inputs and runtime assets named README retain conservative E2E', () => {
  for (const file of ['config/new-runtime.json', 'whist-lab-app/app/src/main/assets/README.md', 'docs/rules.json']) {
    const selection = deriveReleaseTestScope(new Map([[file, 'old']]), new Map(), groups);
    assert.equal(selection.userFlowChanged, true, file);
    assert.equal(selection.changes[0].kind, 'DELETED', file);
    assert.deepEqual(selection.requiredE2eGroups, [...allFlows].sort(), file);
  }
});

test('the version metadata exemption must reproduce the exact baseline build bytes', () => {
  const oldBuild = 'android {\r\n    versionCode 34\r\n    versionName "0.21.3"\r\n    targetSdk 36\r\n}\r\n';
  const currentBuild = oldBuild.replace('Code 34', 'Code 35').replace('0.21.3', '0.21.4');
  const old = new Map([[build, digest(oldBuild)], ['README.md', 'old']]);
  const release = {versionName: '0.21.3', versionCode: 34};
  const forBuild = text => new Map([[build, digest(text)], ['README.md', 'new']]);
  const current = forBuild(currentBuild);
  const exact = isOnlyAndroidVersionChange(old, current, currentBuild, release, '0.21.4', digest);
  assert.equal(exact, true);
  const selection = deriveReleaseTestScope(old, current, groups, exact);
  assert.equal(selection.kind, 'DOCUMENTATION_ONLY');
  assert.equal(selection.androidVersionMetadataOnly, true);
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.deepEqual(selection.runComponentGroups, ['atf-tests']);
  assert.equal(selection.components.find(row => row.group === 'atf-tests').decision, 'RUN');
  assert.ok(selection.components.filter(row => row.group !== 'atf-tests').every(row => row.decision === 'REUSE'));
  for (const changed of [
    currentBuild.replace('targetSdk 36', 'targetSdk 35'),
    currentBuild.replace('Code 35', 'Code 34'),
    currentBuild + '    versionCode 36\r\n'
  ]) {
    assert.equal(isOnlyAndroidVersionChange(old, forBuild(changed), changed, release, '0.21.4', digest), false);
    const unsafe = deriveReleaseTestScope(old, forBuild(changed), groups);
    assert.equal(unsafe.androidVersionMetadataOnly, false);
    assert.equal(unsafe.userFlowChanged, true);
    assert.deepEqual(unsafe.runComponentGroups, ['atf-tests', 'whist-lab-app-bidding']);
  }
});

test('bilingual help content selects its offline gate when the candidate requires it', () => {
  const help = 'whist-lab-app/game-core/src/main/java/ro/whistlab/core/rules/HowToPlay.java';
  const old = new Map([[help, 'old']]), changed = new Map([[help, 'new']]);
  const selection = deriveReleaseTestScope(old, changed, [...groups, 'whist-lab-app-rules']);
  assert.equal(selection.kind, 'MAINTENANCE');
  assert.deepEqual(selection.requiredE2eGroups, []);
  assert.ok(selection.runComponentGroups.includes('whist-lab-app-rules'));
  assert.equal(selection.changes[0].rule, 'help-content');
  assert.equal(deriveReleaseTestScope(old, changed, groups).userFlowChanged, true);
  const guide = 'docs/game/ATF_RulesRo.md';
  const editorial = deriveReleaseTestScope(new Map(), new Map([[guide, 'changed']]), ['whist-lab-app-rules']);
  assert.deepEqual(editorial.runComponentGroups, ['whist-lab-app-rules']);
});

test('a sole Reporting pin reuses renderer-neutral validation and refreshes audited consumers', () => {
  const pom = readReportingPom(new URL('../../pom.xml', import.meta.url), 'utf8');
  const version = /<atf\.reporting\.version>(1\.0\.0-j\d+)<\/atf\.reporting\.version>/.exec(pom)[1];
  const old = '1.0.0-j0';
  const hash = value => createHash('sha256').update(value).digest('hex');
  const inputs = (pin, text) => new Map([['config/atf-component-collections.json', hash(readReportingPom(new URL('../../config/atf-component-collections.json', import.meta.url)))],
    ['pom.xml', hash(text)], ['lib/atf-reporting-' + pin + '.jar', 'jar'], ['lib/atf-reporting-' + pin + '.pom', 'pom']]);
  const current = inputs(version, pom);
  const last = inputs(old, pom.replace(version, old));
  const groups = ['atf-validation', 'atf-test-android', 'whist-lab-app-ai'];
  const scope = deriveReleaseTestScope(last, current, groups);
  assert.deepEqual(scope.components.map(row => row.decision), ['REUSE', 'RUN', 'RUN']);
  assert.equal(scope.components[1].reason, 'OWNED_OR_SHARED_INPUT_CHANGED');
  assert.deepEqual(scope.requiredE2eGroups, []);
  const unrelatedPomChange = inputs(old, pom.replace(version, old) + '\n<!-- another build edit -->');
  assert.equal(deriveReleaseTestScope(unrelatedPomChange, current, groups).components[0].reason, 'UNKNOWN_INPUT_FAIL_CLOSED');
});
