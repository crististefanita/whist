import assert from 'node:assert/strict';
import {createHash} from 'node:crypto';
import fs from 'node:fs/promises';
import os from 'node:os';
import path from 'node:path';
import {test} from 'node:test';
import {curate, lessons, loadActiveGame, traceHash} from './whist-active-corpus.mjs';
import {publishCorpusFocus} from './whist-corpus-focus.mjs';
import {initializeRegistry, reserveEvaluation} from '../qualification/whist-evaluation-registry.mjs';
import {createLegalGame} from '../testing/legal-game-fixture.mjs';

const sha = bytes => createHash('sha256').update(bytes).digest('hex');
const digest = 'a'.repeat(64);
const writeJson = (file, value) => fs.writeFile(file, JSON.stringify(value, null, 2) + '\n');
const readJson = async file => JSON.parse(await fs.readFile(file));

function commonLesson(games) {
    const shared = lessons(games[0]).find(token => games.every(game => lessons(game).includes(token)));
    assert.ok(shared, 'Constructed games must have a shared diagnostic category');
    return shared;
}

async function setup(t, history = []) {
    const root = await fs.mkdtemp(path.join(os.tmpdir(), 'whist-focus-'));
    t.after(() => fs.rm(root, {recursive: true, force: true}));
    const parent = path.join(root, 'parent');
    const registry = path.join(root, 'registry');
    const criteria = path.join(root, 'criteria.json');
    const output = path.join(root, 'focus');
    const reserve = (firstSeed, seeds, phase = 'development') => reserveEvaluation(registry, {
        candidate: 'focus-fixture', phase, firstSeed, seeds, protocolSha256: digest,
        freezeSha256: digest, sourceHashes: {'fixture.mjs': digest},
    });
    await initializeRegistry(registry, {reviewedBy: 'Focus component fixture', exposures: history});
    return {root, parent, registry, criteria, output, reserve};
}

async function makeParent(parent, games, partition = 'development') {
    await fs.mkdir(path.join(parent, 'games'), {recursive: true});
    const entries = [];
    for (const game of games) {
        const file = 'games/' + game.id + '.json';
        const bytes = JSON.stringify(game) + '\n';
        await fs.writeFile(path.join(parent, file), bytes);
        entries.push({id: game.id, file, sha256: sha(bytes), traceHash: traceHash(game),
            seed: game.seed, players: game.rules.players});
    }
    const manifest = path.join(parent, 'manifest.json');
    await writeJson(manifest, {schemaVersion: 1, partition, activeGames: games.length, games: entries});
    return sha(await fs.readFile(manifest));
}

const setCriterion = (fixture, lesson, minimumGames = 1) => writeJson(fixture.criteria,
    {schemaVersion: 1, criteria: [{lesson, minimumGames}]});
const run = (fixture, pin, output = fixture.output) =>
    publishCorpusFocus(fixture.parent, pin, fixture.criteria, output, fixture.registry);

test('focus consumes a curator manifest and publishes a deterministic hash-bound subset', async t => {
    const fixture = await setup(t);
    const games = [11, 12, 13].map(seed => createLegalGame({seed}));
    await fixture.reserve(11, 3);
    const archive = path.join(fixture.root, 'archive');
    const development = path.join(archive, 'games', 'development');
    await fs.mkdir(development, {recursive: true});
    for (const game of games) await writeJson(path.join(development, game.id + '.json'), game);
    await curate(archive, fixture.parent, {protectedIds: games.map(game => game.id)});
    const parentFile = path.join(fixture.parent, 'manifest.json');
    const parentBytes = await fs.readFile(parentFile);
    const registryFile = path.join(fixture.registry, 'registry.json');
    const registryBytes = await fs.readFile(registryFile);
    const lesson = commonLesson(games);
    await setCriterion(fixture, lesson, 2);
    const result = await run(fixture, sha(parentBytes));
    assert.deepEqual(result.coverage, [{lesson, minimumGames: 2, distinctSeeds: 2,
        gameIds: [games[0].id, games[1].id]}]);
    assert.equal(result.parentManifestSha256, sha(parentBytes));
    assert.equal(result.criteriaSha256, sha(await fs.readFile(fixture.criteria)));
    assert.equal(result.registrySha256, JSON.parse(registryBytes).sha256);
    assert.equal(result.activeGames, 2);
    assert.equal(result.sourceGames, 3);
    for (const game of result.games) {
        const bytes = await fs.readFile(path.join(fixture.output, game.file));
        assert.deepEqual(bytes, await fs.readFile(path.join(fixture.parent, game.file)));
        assert.equal(sha(bytes), game.sha256);
        assert.equal((await loadActiveGame(fixture.output, result, game)).id, game.id);
    }
    const second = path.join(fixture.root, 'second');
    await run(fixture, sha(parentBytes), second);
    assert.deepEqual(await fs.readFile(path.join(fixture.output, 'manifest.json')),
        await fs.readFile(path.join(second, 'manifest.json')));
    assert.deepEqual(await fs.readFile(parentFile), parentBytes);
    assert.deepEqual(await fs.readFile(registryFile), registryBytes);
    await assert.rejects(run(fixture, sha(parentBytes)), /EEXIST/);
    await assert.rejects(run(fixture, sha(parentBytes), path.join(fixture.parent, 'nested')), /immutable inputs/);
});

test('focus rejects stale parent and changed game bytes without publishing', async t => {
    const fixture = await setup(t);
    const game = createLegalGame({seed: 21});
    await fixture.reserve(21, 1);
    const pin = await makeParent(fixture.parent, [game]);
    await setCriterion(fixture, commonLesson([game]));
    await assert.rejects(run(fixture, digest), /parent manifest hash mismatch/);
    const entry = path.join(fixture.parent, 'games', game.id + '.json');
    await fs.appendFile(entry, ' ');
    await assert.rejects(run(fixture, pin), /Active game hash mismatch/);
    await assert.rejects(fs.stat(fixture.output), {code: 'ENOENT'});
});

test('focus does not count a replay of a deal seed or an aliased trace as another witness', async t => {
    const fixture = await setup(t);
    const game = createLegalGame({seed: 31});
    const alias = {...game, id: 'trace-alias', seed: '32'};
    const replay = {...createLegalGame({seed: 33}), id: 'another-policy-trace', seed: '31'};
    await fixture.reserve(31, 2);
    await setCriterion(fixture, commonLesson([game, replay]), 2);
    await assert.rejects(run(fixture, await makeParent(fixture.parent, [game, alias])), /Focus coverage unmet: .* 1\/2/);
    await assert.rejects(run(fixture, await makeParent(fixture.parent, [game, replay])), /Focus coverage unmet: .* 1\/2/);
    await assert.rejects(fs.stat(fixture.output), {code: 'ENOENT'});
});

test('focus can use a trace alias with a different supported diagnostic role', async t => {
    const fixture = await setup(t);
    const game = createLegalGame({seed: 31});
    const ordinary = {...game, id: 'a-ordinary', players: game.players.map(player => ({...player, controller: 'regular'}))};
    const alias = {...game, id: 'z-role-alias', players: game.players.map(player => ({...player, controller: 'Expert'}))};
    await fixture.reserve(31, 1);
    const pin = await makeParent(fixture.parent, [ordinary, alias]);
    const target = 'expert/2/auction/0/overbook/exact';
    const other = 'other/2/auction/0/overbook/exact';
    await writeJson(fixture.criteria, {schemaVersion: 1, criteria: [other, target].map(lesson => ({lesson, minimumGames: 1}))});
    const result = await run(fixture, pin);
    assert.deepEqual(result.games.map(game => game.id), [ordinary.id, alias.id]);
    assert.deepEqual(result.coverage.map(row => row.gameIds), [[ordinary.id], [alias.id]]);
});

test('focus refuses heldout manifests and development labels on reserved evaluation seeds', async t => {
    const fixture = await setup(t);
    const game = createLegalGame({seed: 41});
    await fixture.reserve(41, 1, 'heldout');
    const heldoutPin = await makeParent(fixture.parent, [game], 'heldout');
    await setCriterion(fixture, commonLesson([game]));
    await assert.rejects(run(fixture, heldoutPin), /development active manifest/);
    const developmentPin = await makeParent(fixture.parent, [game]);
    await fs.unlink(path.join(fixture.parent, 'games', game.id + '.json'));
    await assert.rejects(run(fixture, developmentPin), /reserved evaluation lot/);
    await assert.rejects(fs.stat(fixture.output), {code: 'ENOENT'});
});

test('focus refuses historical exposure and never creates development reservations', async t => {
    const fixture = await setup(t, [{firstSeed: 51, seeds: 1, evidenceSha256: digest}]);
    const historical = createLegalGame({seed: 51});
    const undeclared = createLegalGame({seed: 52});
    const registryFile = path.join(fixture.registry, 'registry.json');
    const registry = await fs.readFile(registryFile);
    await setCriterion(fixture, commonLesson([historical, undeclared]));
    await assert.rejects(run(fixture, await makeParent(fixture.parent, [historical])), /historical exposure/);
    await assert.rejects(run(fixture, await makeParent(fixture.parent, [undeclared])), /Focus coverage unmet/);
    await assert.rejects(fs.stat(fixture.output), {code: 'ENOENT'});
    assert.deepEqual(await fs.readFile(registryFile), registry);
});

test('focus requires matching sealed seed and player metadata alongside game hashes', async t => {
    const fixture = await setup(t);
    const game = createLegalGame({seed: 61});
    await fixture.reserve(61, 2);
    await makeParent(fixture.parent, [game]);
    await setCriterion(fixture, commonLesson([game]));
    const pathToManifest = path.join(fixture.parent, 'manifest.json');
    const manifest = await readJson(pathToManifest);
    delete manifest.games[0].seed;
    await writeJson(pathToManifest, manifest);
    await assert.rejects(run(fixture, sha(await fs.readFile(pathToManifest))), /must seal game seed and player count/);
    manifest.games[0].seed = '62';
    await writeJson(pathToManifest, manifest);
    await assert.rejects(run(fixture, sha(await fs.readFile(pathToManifest))), /differs from its sealed admission metadata/);
    await assert.rejects(fs.stat(fixture.output), {code: 'ENOENT'});
});
