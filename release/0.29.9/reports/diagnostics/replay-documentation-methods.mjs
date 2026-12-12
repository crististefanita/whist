import assert from 'node:assert/strict';
import {existsSync, readFileSync as read} from 'node:fs';
import path from 'node:path';
import {fileURLToPath, pathToFileURL} from 'node:url';

const directory = path.dirname(fileURLToPath(import.meta.url));
const [originals, project = path.resolve(directory, '../../../..'), reports = path.resolve(directory, '..')] = process.argv.slice(2);
if (!originals) throw Error('Provide the extracted component invocation archive for the baseline edition.');
const tool = name => pathToFileURL(path.resolve(project, 'atf-tests/tools', name)).href;
const {componentInputMap, digest} = await import(tool('source-input-identity.mjs'));
const {catalogRepairDecision, reviewPublishedMethods} = await import(tool('catalog-repair-profile.mjs'));
const json = file => JSON.parse(read(file));
const component = path.join(reports, 'component');
const first = path.join(reports, 'diagnostics', 'initial-documentation');
const continued = existsSync(first);
const planned = json(path.join(reports, 'diagnostics', 'reviewed-documentation-plan.json'));
const oldGroup = path.join(originals, 'atf-tests-documentation');
const checkpointBytes = read(path.join(oldGroup, 'invocation-checkpoint.json'));
const checkpoint = JSON.parse(checkpointBytes);
assert.equal(digest(checkpointBytes), planned.checkpointSha256);
const oldSource = read(path.join(originals, 'source-inputs.json'));
const oldRelease = read(path.join(originals, 'release-inputs.json'));
const newSource = read(path.join(continued ? first : component, 'source-inputs.json'));
const newRelease = read(path.join(continued ? first : component, 'release-inputs.json'));
assert.equal(digest(oldSource), checkpoint.sourceContext.sourceFingerprint);
assert.equal(digest(oldRelease), checkpoint.sourceContext.releaseFingerprint);
assert.equal(digest(newRelease), planned.publishedRotation.currentReleaseSha256);
const sources = componentInputMap(JSON.parse(newSource));
const originReview = json(path.join(continued ? first : path.join(component, 'atf-tests-documentation', 'attempts'), 'source-repair.json'));
const profileBytes = Buffer.from(originReview.profileBase64, 'base64');
assert.equal(digest(profileBytes), sources.get('config/atf-catalog-repair-profile.json'));
const profile = JSON.parse(profileBytes);
assert.deepEqual(profile.publishedRotation, planned.publishedRotation);
const impact = reviewPublishedMethods(profile.reviewedMethodInputs,
  new Map([...componentInputMap(JSON.parse(oldSource)), ...componentInputMap(JSON.parse(oldRelease))]),
  new Map([...sources, ...componentInputMap(JSON.parse(newRelease))]));
assert.deepEqual(impact, planned.methodReview);
const decisions = checkpoint.invocations.map(row => ({id: row.id, decision: catalogRepairDecision(profile.publishedRotation, row)}));
assert.deepEqual(decisions, planned.decisions);
assert.deepEqual(originReview.decisions, decisions);
console.log(JSON.stringify({status:'PASS',baseline:planned.baseline,methods:impact.length,
  reused:impact.filter(row => row.changed.length===0).length,executed:impact.filter(row => row.changed.length>0).length,
  totals:planned.totals,testBodiesLaunched:0}));
