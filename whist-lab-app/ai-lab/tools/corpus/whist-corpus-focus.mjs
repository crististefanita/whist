import fs from 'node:fs/promises';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {fileURLToPath} from 'node:url';
import {lessons, readActiveGame, traceHash} from './whist-active-corpus.mjs';
import {validateGame} from './whist-corpus.mjs';
import {publishDirectory, writeFreshFile} from '../qualification/atomic-directory.mjs';
import {inspectDevelopmentLots} from '../qualification/whist-evaluation-registry.mjs';

const policyFile = fileURLToPath(new URL('../../../../config/whist-evaluation-policy.json', import.meta.url));
const sha256 = bytes => createHash('sha256').update(bytes).digest('hex');

function requireThat(condition, message) {
    if (!condition) throw new Error(message);
}

async function physicalFile(file) {
    const stat = await fs.lstat(file);
    requireThat(stat.isFile() && !stat.isSymbolicLink(), 'Focus input must be a physical file');
    return fs.readFile(file);
}

function readCriteria(bytes) {
    const input = JSON.parse(bytes);
    requireThat(input?.schemaVersion === 1 && Array.isArray(input.criteria) && input.criteria.length > 0,
        'Focus requires one or more declared lesson criteria');
    const coverage = new Map();
    for (const criterion of input.criteria) {
        requireThat(typeof criterion?.lesson === 'string' && criterion.lesson.trim() === criterion.lesson &&
            criterion.lesson.length > 0 && !coverage.has(criterion.lesson) &&
            Number.isSafeInteger(criterion.minimumGames) && criterion.minimumGames > 0,
        'Focus criteria require distinct lesson tokens and positive integer minimumGames');
        coverage.set(criterion.lesson, {minimumGames: criterion.minimumGames, witnesses: new Map(), traces: new Set()});
    }
    return coverage;
}

async function readParent(folder, expectedSha256, coverage, admission) {
    const bytes = await physicalFile(path.join(folder, 'manifest.json'));
    requireThat(typeof expectedSha256 === 'string' && sha256(bytes) === expectedSha256,
        'Focus parent manifest hash mismatch');
    const manifest = JSON.parse(bytes);
    requireThat(manifest?.schemaVersion === 1 && manifest.partition === 'development' &&
        Array.isArray(manifest.games) && manifest.games.length === manifest.activeGames && manifest.games.length > 0,
    'Focus requires a nonempty development active manifest');
    const gamesDirectory = path.join(folder, 'games');
    requireThat(await fs.realpath(gamesDirectory) === gamesDirectory, 'Focus games directory redirects outside the parent');
    const entries = new Map();
    for (const entry of manifest.games) {
        requireThat(typeof entry?.id === 'string' && /^[a-zA-Z0-9_.-]+$/.test(entry.id) && !entries.has(entry.id),
            'Focus parent contains an unsafe or duplicate game identity');
        entries.set(entry.id, entry);
    }

    const games = [];
    for (const id of [...entries.keys()].sort()) {
        const entry = entries.get(id);
        requireThat(typeof entry.seed === 'string' && /^-?\d+$/.test(entry.seed) &&
            Number.isInteger(entry.players) && entry.players >= 3 && entry.players <= 6,
        'Focus parent must seal game seed and player count; rebuild the active manifest with the curator');
        if (entry.players !== 4) continue;
        const seed = Number(entry.seed);
        if (!Number.isSafeInteger(seed) || seed < 0 || seed >= 2147483647 || !admission.accepts(seed)) continue;
        const file = path.join(gamesDirectory, id + '.json');
        const stat = await fs.lstat(file);
        requireThat(stat.isFile() && !stat.isSymbolicLink(), 'Focus game must be a physical file');
        const {game} = await readActiveGame(folder, manifest, entry);
        requireThat(game.seed === entry.seed && game.rules?.players === entry.players,
            'Focus game differs from its sealed admission metadata');
        validateGame(game);
        const actualTrace = traceHash(game);
        requireThat(entry.traceHash === actualTrace, 'Focus parent game trace hash mismatch');
        games.push({entry, seed, lessons: lessons(game).filter(token => coverage.has(token))});
    }
    return {manifest, games};
}

function newWitness(criterion, entry, seed) {
    return !criterion.witnesses.has(seed) && !criterion.traces.has(entry.traceHash);
}

function selectGames(games, coverage) {
    const selected = [];
    for (const {entry, seed, lessons: tokens} of games) {
        if (!tokens.some(token => {
            const criterion = coverage.get(token);
            return criterion.witnesses.size < criterion.minimumGames && newWitness(criterion, entry, seed);
        })) continue;
        selected.push(entry);
        for (const token of tokens) {
            const criterion = coverage.get(token);
            if (newWitness(criterion, entry, seed)) {
                criterion.witnesses.set(seed, entry.id);
                criterion.traces.add(entry.traceHash);
            }
        }
    }

    const report = [...coverage].map(([lesson, {minimumGames, witnesses}]) => ({
        lesson, minimumGames, distinctSeeds: witnesses.size, gameIds: [...witnesses.values()],
    }));
    const missing = report.filter(row => row.distinctSeeds < row.minimumGames);
    requireThat(missing.length === 0, 'Focus coverage unmet: ' + missing.map(row =>
        `${row.lesson} ${row.distinctSeeds}/${row.minimumGames}`).join(', '));
    return {selected, report};
}

/** Derive a development-only selection from an independently named and sealed active corpus. */
export async function publishCorpusFocus(input, parentManifestSha256, criteriaFile, output, registryRoot) {
    const folder = await fs.realpath(input);
    if (registryRoot === undefined) {
        const policy = JSON.parse(await physicalFile(policyFile));
        requireThat(policy?.schemaVersion === 1, 'Invalid installation-wide evaluation registry policy');
        registryRoot = policy.registryRoot;
    }
    requireThat(typeof registryRoot === 'string' && path.isAbsolute(registryRoot),
        'Invalid installation-wide evaluation registry path');
    const criteria = await physicalFile(criteriaFile);
    const coverage = readCriteria(criteria);
    const admission = await inspectDevelopmentLots(registryRoot);
    const {manifest, games} = await readParent(folder, parentManifestSha256, coverage, admission);
    const {selected, report} = selectGames(games, coverage);

    return publishDirectory(output, async (staging, io) => {
        await io.mkdir(path.join(staging, 'games'));
        const published = [];
        for (const entry of selected) {
            const {game, bytes} = await readActiveGame(folder, manifest, entry);
            await writeFreshFile(path.join(staging, entry.file), bytes, io);
            const {id, file, sha256, traceHash, players} = entry;
            published.push({id, file, sha256, traceHash, players, seed: game.seed, bytes: bytes.length});
        }
        const result = {
            schemaVersion: 1, kind: 'WHIST_CORPUS_FOCUS', partition: 'development',
            parentManifestSha256, criteriaSha256: sha256(criteria),
            registryNamespace: admission.namespace, registrySha256: admission.registrySha256,
            sourceGames: manifest.activeGames, activeGames: published.length,
            activeBytes: published.reduce((total, entry) => total + entry.bytes, 0),
            coverage: report, games: published,
        };
        await writeFreshFile(path.join(staging, 'manifest.json'), JSON.stringify(result, null, 2) + '\n', io);
        requireThat(sha256(await physicalFile(path.join(folder, 'manifest.json'))) === parentManifestSha256,
            'Focus parent manifest changed during publication');
        return result;
    }, {forbiddenRoots: [folder, registryRoot, criteriaFile, policyFile]});
}
