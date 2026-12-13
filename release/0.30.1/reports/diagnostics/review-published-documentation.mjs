import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import path from 'node:path';
import {pathToFileURL} from 'node:url';

const [repo, root] = process.argv.slice(2);
const tool = file => pathToFileURL(path.resolve(repo,'atf-tests','tools',file)).href;
const {catalogRepairClosure,catalogRepairDecision,publishedSourceSeal,readPublishedRotation,reviewPublishedMethods}
  = await import(tool('catalog-repair-profile.mjs'));
const {componentInputMap,digest} = await import(tool('source-input-identity.mjs'));
const version = '0.30.0';
const old = path.join(root,'baseline-originals');
const profileFile = path.join(repo,'config/atf-catalog-repair-profile.json');
const read = file => fs.readFile(file);
const readJson = async file => JSON.parse(await read(file));
const write = (file,data) => fs.writeFile(file,JSON.stringify(data,null,2)+'\n');
const oldSource = await read(path.join(old,'source-inputs.json'));
const oldRelease = await read(path.join(old,'release-inputs.json'));
const newSource = await read(path.join(root,'reports/current-source-inputs.json'));
const newRelease = await read(path.join(root,'reports/current-release-inputs.json'));
const source = componentInputMap(JSON.parse(newSource));
const release = componentInputMap(JSON.parse(newRelease));
const before = new Map([...componentInputMap(JSON.parse(oldSource)), ...componentInputMap(JSON.parse(oldRelease))]);
const after = new Map([...source, ...release]);
const profile = await readJson(profileFile);
const review = profile.reviewedMethodInputs;
const doc = 'atf.tests.governance.documentation.';
const dependencies = {
  [doc+'DocumentationDiagramGovernanceTest']: {
    nonRootReadmeDiagramsKeepTheDocumentedVisualContract: ['docs/**','README.md','release/**']
  },
  [doc+'DocumentationPolicyGovernanceTest']: {
    theInventoryContainsAllModuleReadmesAndNoPerReleaseVerificationNotes: ['docs/**','README.md','release/**'],
    sealedReportIndexesStayOutsideOwnerProseAndLanguageRules: ['release/**'],
    feedbackPriorityRegisterUsesUniqueScoresFromHighestToLowest: ['docs/feedback/README.md'],
    capabilityEvidenceFollowsNativeTestLevelsAndCollections: ['docs/testing/ATF_TestingGuide.md','config/test-collections.json'],
    canonicalLibrarySourceNotesAreNavigationInBothLanguages: ['lib/**','config/atf-governance-policy.json']
  },
  [doc+'DocumentationReadmeStructureGovernanceTest']: {
    ownerDocumentsKeepAReadableStableShape: ['docs/**','release/**'],
    mainGameSectionUsesTheSharedBrowserActionLabel: ['README.md']
  },
  [doc+'factual.DocumentedModuleMapGovernanceTest']: {
    thePublishedApkIsFollowedByTheArchitectureMap: ['README.md'],
    rootMapMatchesTheBuildDeclarations: ['README.md','pom.xml','whist-lab-app/settings.gradle'],
    aMissingModuleAChangedScopeAndAnInvertedEdgeAreRejected: ['README.md','pom.xml','whist-lab-app/settings.gradle']
  },
  [doc+'feedback.FeedbackIndexGovernanceTest']: {
    projectFeedbackIndexHasUniqueOrderedScoresAndExistingOwnerLinks: ['docs/feedback/**']
  },
  [doc+'ownership.DocumentationOwnershipComponentTest']: {
    projectMechanismsHaveOneOwnerAndDirectReturnRoutes: ['docs/**','README.md']
  },
  [doc+'release.ReleaseArtifactLayoutGovernanceTest']: {
    registeredVersionsOwnTheirEvidenceAndHaveDiscoverableReadmes: ['README.md','release/**'],
    theMainReadmeAlwaysTargetsTheCurrentVersionLocallyThenOnGitHub: ['README.md','release/**'],
    theMainReadmeOmitsRawApkDigestWhileTheVersionManifestRetainsIt: ['README.md','release/**'],
    theGameSectionHasOnlyTheDirectApkAndTheOnlineGame: ['README.md','release/**'],
    theTestingStrategyLinksTheCatalogWithoutFixingAReleaseOrItsResults: ['docs/testing/ATF_TestingStrategy.md']
  },
  [doc+'release.ReleaseEvidenceRetentionGovernanceTest']: {
    releasePayloadDisablesGitTextConversionForEveryRegisteredFile: ['.gitattributes','release/**'],
    activeReleasesDoNotRetainExactCopiesOfImagesAlreadyEmbeddedInTheirHtml: ['release/**']
  },
  [doc+'release.ReleasePresentationGovernanceTest']: {
    currentPublisherNotesUseTheCanonicalValidatorAndRetainTheAuditLink: ['release/**'],
    everyHandoffKeepsSchematicNotesBoundToItsActualStateAndAsset: ['release/**']
  },
  [doc+'strategy.TestingStrategyGovernanceTest']: {
    everyDeclaredTestRootHasAnExplanationLinkedToTheSameStrategy: ['docs/testing/README.md','config/atf-governance-policy.json','whist-lab-app/settings.gradle'],
    oneStrategyOwnerServesAllReleasesAndGenericTestingGuides: ['docs/**','README.md','release/**']
  },
  'atf.tests.governance.source.workspace.PrimaryBranchGovernanceTest': {
    releaseGuidanceAndRepositoryDocumentsUseMainWithoutStaleBranchTargets: ['docs/**','README.md','release/**']
  }
};
for (const [owner, methods] of Object.entries(dependencies)) {
  review[owner] = {...review[owner], ...methods};
}
const checked = reviewPublishedMethods(review,before,after);
const rules = structuredClone(profile.publishedRotation.rules);
for (const row of checked) {
  const rule = rules[row.owner];
  assert(rule,row.owner);
  rule.affected = rule.affected.filter(method=>method!==row.method);
  if (row.changed.length) rule.affected.push(row.method);
  else if (rule.reuse!=='all' && !rule.reuse.includes(row.method)) rule.reuse.push(row.method);
}
const group = path.join(old,'atf-tests-documentation');
const checkpointBytes = await read(path.join(group,'invocation-checkpoint.json'));
const checkpoint = JSON.parse(checkpointBytes);
const checkpointSha256 = digest(checkpointBytes);
const reportSha256 = digest(await read(path.join(group,'component-report.html')));
assert.equal(checkpoint.sourceContext.sourceFingerprint,digest(oldSource));
assert.equal(checkpoint.sourceContext.releaseFingerprint,digest(oldRelease));
assert.equal(checkpoint.invocations.length,210);
profile.closureSha256 = catalogRepairClosure(source);
profile.publishedRotation = {
  schemaVersion:1,baselineVersion:version,previousSourceSha256:digest(oldSource),previousReleaseSha256:digest(oldRelease),
  currentSourceSeal:publishedSourceSeal(source),currentReleaseSha256:digest(newRelease),checkpointSha256,reportSha256,rules
};
const bytes = Buffer.from(JSON.stringify(profile,null,2)+'\n');
source.set('config/atf-catalog-repair-profile.json',digest(bytes));
const seal = await read(path.join(repo,'release',version,'reports/component/invocation-originals.json'));
const verified = readPublishedRotation(bytes,checkpoint,{
  sourceSet:source,releaseInputs:release,provenance:{value:{includeReleasePayload:true,releaseFingerprint:digest(newRelease)}}
},checkpointSha256,reportSha256,seal);
const decisions = checkpoint.invocations.map(row=>({id:row.id,prior:row.outcome,decision:catalogRepairDecision(verified,row)}));
const totals = Object.fromEntries([...new Set(decisions.map(row=>row.decision))].sort().map(key=>[
  key,decisions.filter(row=>row.decision===key).length
]));
assert(totals.REUSE_PASS>0 && totals.RUN_AFFECTED>0);
await fs.writeFile(profileFile,bytes);
await write(path.join(root,'reports/documentation-method-review.json'),{schemaVersion:1,baselineVersion:version,
  checkpointSha256,reportSha256,totals,methods:checked,decisions});
console.log(JSON.stringify(totals));
