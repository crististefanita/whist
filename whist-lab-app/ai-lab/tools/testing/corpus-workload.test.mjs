import assert from 'node:assert/strict';
import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {execFile, spawn} from 'node:child_process';
import {setTimeout as delay} from 'node:timers/promises';
import {promisify} from 'node:util';
import {curate, traceHash} from '../corpus/whist-active-corpus.mjs';
import {validateGame} from '../corpus/whist-corpus.mjs';
import {createLegalGame} from './legal-game-fixture.mjs';
import {scratch, hash, exists, noPrivateState} from './publication-fixtures.mjs';
import test from 'node:test';

const profileBytes = await fs.readFile(new URL('../qualification/corpus-workload-profile.json', import.meta.url));
const profile = JSON.parse(profileBytes);
const mib = 1024 * 1024;
const heapOption = `--max-old-space-size=${profile.heapMiB}`;
const observationPrefix = 'Declared corpus workload observations: ';

test('declared distinct corpus workload qualifies complete publication and same-workload recovery', async t => {
    if (!process.execArgv.includes(heapOption)) {
        const env = {...process.env};
        delete env.NODE_TEST_CONTEXT;
        const {stdout} = await promisify(execFile)(process.execPath, [heapOption, '--test', '--test-reporter=spec',
            fileURLToPath(import.meta.url)], {env});
        const observations = stdout.split(/\r?\n/).filter(line => line.startsWith(observationPrefix));
        assert.equal(observations.length, 1, stdout);
        console.log(observations[0]);
        return;
    }
    const root = await scratch(t), archive = path.join(root, 'archive');
    const directory = path.join(archive, 'games', 'development'), output = path.join(root, 'active');
    const heldout = path.join(archive, 'games', 'heldout', 'DO_NOT_READ.json');
    await fs.mkdir(directory, {recursive: true}); await fs.mkdir(path.dirname(heldout), {recursive: true});
    await fs.writeFile(heldout, 'invalid heldout sentinel');
    const sources = [], traces = new Set(), seats = new Set(), bonusRules = new Set();
    for (let index = 0; index < profile.games; index++) {
        const players = profile.seats[index % profile.seats.length];
        const seriesBonus = profile.seriesBonuses[Math.floor(index / profile.seats.length) % profile.seriesBonuses.length];
        const game = createLegalGame({players, seed: profile.firstSeed + index, seriesBonus});
        validateGame(game); traces.add(traceHash(game)); seats.add(players); bonusRules.add(seriesBonus);
        const bytes = Buffer.from(JSON.stringify(game)), file = path.join(directory, game.id + '.json');
        await fs.writeFile(file, bytes, {flag: 'wx'}); sources.push({file, sha256: hash(bytes), bytes: bytes.length});
    }
    const archiveBytes = sources.reduce((total, entry) => total + entry.bytes, 0);
    assert.equal(traces.size, profile.games, 'Renamed duplicates cannot satisfy the distinct workload');
    assert.deepEqual([...seats].sort((a, b) => a - b), profile.seats);
    assert.deepEqual([...bonusRules].sort((a, b) => a - b), profile.seriesBonuses);
    assert.ok(archiveBytes <= profile.maxArchiveBytes);

    const phases = {fileWriteAndSyncMs: 0, promotionMs: 0};
    const measuredIo = {...fs,
        async open(file, ...args) {
            const handle = await fs.open(file, ...args);
            return {async writeFile(bytes) {
                const start = performance.now(); try { return await handle.writeFile(bytes); }
                finally { phases.fileWriteAndSyncMs += performance.now() - start; }
            }, async sync() {
                const start = performance.now(); try { return await handle.sync(); }
                finally { phases.fileWriteAndSyncMs += performance.now() - start; }
            }, close: () => handle.close(), stat: () => handle.stat()};
        },
        async rename(...args) {
            const start = performance.now(); try { return await fs.rename(...args); }
            finally { phases.promotionMs += performance.now() - start; }
        }
    };
    const start = performance.now();
    const original = await curate(archive, output, {maxGames: profile.maxActiveGames}, {io: measuredIo});
    const curationMs = performance.now() - start;
    await verifyPublication(output, original, sources);
    assert.ok(curationMs <= profile.maxCurationMilliseconds, `Curation ${curationMs} ms exceeds the declared budget`);
    const originalHashes = await directoryHashes(output);
    const marker = path.join(root, 'ready.json'), retryOutput = path.join(root, 'recovered');
    const childScript = fileURLToPath(new URL('../qualification/active-corpus-hard-stop-child.mjs', import.meta.url));
    const child = spawn(process.execPath, [heapOption, childScript, archive, retryOutput, marker, String(profile.maxActiveGames)],
        {stdio: ['ignore', 'pipe', 'pipe']});
    let diagnostic = ''; child.stdout.on('data', chunk => { diagnostic += chunk; }); child.stderr.on('data', chunk => { diagnostic += chunk; });
    const closed = new Promise((resolve, reject) => { child.once('close', (code, signal) => resolve({code, signal})); child.once('error', reject); });
    try {
        const observation = await waitForMarker(marker, child, profile.maxRecoveryMilliseconds, () => diagnostic);
        const claim = await fs.lstat(observation.claimPath), stage = await fs.lstat(observation.stage);
        assert.equal(observation.pid, child.pid); assert.equal(observation.output, retryOutput);
        assert.equal(observation.maxGames, profile.maxActiveGames);
        assert.equal(JSON.parse(observation.claimContent).destination, retryOutput);
        assert.equal(stage.isSymbolicLink(), false); assert.equal(path.dirname(await fs.realpath(observation.stage)), await fs.realpath(root));
        assert.equal(path.basename(observation.stage).startsWith('.recovered.pending-'), true);
        assert.equal(await exists(retryOutput), false);
        await assert.rejects(curate(archive, retryOutput, {maxGames: profile.maxActiveGames}), /PUBLICATION_BUSY/);
        assert.equal(child.kill('SIGKILL'), true, diagnostic);
        const stopped = await Promise.race([closed, delay(5000).then(() => null)]);
        assert.ok(stopped, 'Recovery requires an observed stopped writer'); assert.notEqual(stopped.code, 0);
        await verifySources(sources);
        await assertClaim(observation, claim);
        const currentStage = await fs.lstat(observation.stage);
        assert.equal(currentStage.dev, stage.dev); assert.equal(currentStage.ino, stage.ino);
        await fs.rm(observation.stage, {recursive: true, force: false});
        await assertClaim(observation, claim); await fs.unlink(observation.claimPath);
        const recoveryStart = performance.now();
        const recovered = await curate(archive, retryOutput, {maxGames: profile.maxActiveGames});
        const recoveryMs = performance.now() - recoveryStart;
        await verifyPublication(retryOutput, recovered, sources);
        assert.ok(recoveryMs <= profile.maxRecoveryMilliseconds, `Recovery ${recoveryMs} ms exceeds its budget`);
        assert.deepEqual(recovered.games.map(row => [row.id, row.sha256]), original.games.map(row => [row.id, row.sha256]));
        assert.deepEqual(await directoryHashes(output), originalHashes, 'The independently qualified first publication is unchanged');
        assert.equal(await fs.readFile(heldout, 'utf8'), 'invalid heldout sentinel');
        await noPrivateState(root, 'active'); await noPrivateState(root, 'recovered');
        const peakRss = Math.max(process.resourceUsage().maxRSS * 1024, observation.processPeakRssBytes);
        assert.ok(peakRss > 0 && peakRss <= profile.maxProcessRssMiB * mib, 'Both process lifetimes fit the declared RSS budget');
        console.log(observationPrefix + JSON.stringify({profile: profile.id, profileSha256: hash(profileBytes),
            sourceGames: sources.length, uniqueTraces: traces.size, sourceBytes: archiveBytes, seats: [...seats], seriesBonuses: [...bonusRules],
            activeGames: original.activeGames, activeBytes: original.activeBytes, inventoryRows: original.sourceGames,
            curationMs, recoveryMs, ...phases,
            readValidationSelectionAndOtherMs: Math.max(0, curationMs - phases.fileWriteAndSyncMs - phases.promotionMs),
            processPeakRssBytes: peakRss, maxProcessRssBytes: profile.maxProcessRssMiB * mib, heapBudgetBytes: profile.heapMiB * mib,
            curationBudgetMs: profile.maxCurationMilliseconds, recoveryBudgetMs: profile.maxRecoveryMilliseconds,
            sourceHashesPreserved: true, heldoutUntouched: true, originalPublicationPreserved: true,
            exactClaimRecovery: true, recoveredSelectionIdentical: true}));
    } finally {
        if (child.exitCode === null && child.signalCode === null) { child.kill(); await Promise.race([closed, delay(5000)]); }
    }
});

async function assertClaim(observation, original) {
    const current = await fs.lstat(observation.claimPath);
    assert.equal(current.isSymbolicLink(), false); assert.equal(current.dev, original.dev); assert.equal(current.ino, original.ino);
    assert.equal(await fs.readFile(observation.claimPath, 'utf8'), observation.claimContent);
}

async function verifySources(sources) {
    for (const entry of sources) assert.equal(hash(await fs.readFile(entry.file)), entry.sha256);
}

async function verifyPublication(output, manifest, sources) {
    const inventory = JSON.parse(await fs.readFile(path.join(output, 'archive-inventory.json')));
    assert.equal(manifest.sourceGames, profile.games); assert.equal(manifest.uniqueTraces, profile.games);
    assert.equal(inventory.length, profile.games); assert.equal(manifest.sourceBytes, sources.reduce((n, row) => n + row.bytes, 0));
    assert.deepEqual(inventory.map(row => path.basename(row.file)).sort(), sources.map(row => path.basename(row.file)).sort(),
        'The full source population appears exactly once, without an omitted or duplicated inventory row');
    assert.equal(manifest.games.length, manifest.activeGames);
    assert.equal(new Set(manifest.games.map(row => row.id)).size, manifest.activeGames);
    assert.ok(manifest.activeGames > 0 && manifest.activeGames <= profile.maxActiveGames);
    const original = new Map(sources.map(row => [path.basename(row.file), row]));
    for (const row of inventory) assert.equal(row.sha256, original.get(path.basename(row.file))?.sha256);
    for (const row of manifest.games) assert.equal(hash(await fs.readFile(path.join(output, row.file))), row.sha256);
    assert.deepEqual(JSON.parse(await fs.readFile(path.join(output, 'manifest.json'))), manifest);
    await verifySources(sources);
}

async function directoryHashes(root) {
    const result = [];
    for (const name of (await fs.readdir(root)).sort()) {
        const file = path.join(root, name), stat = await fs.lstat(file);
        if (stat.isDirectory()) for (const [nested, digest] of await directoryHashes(file)) result.push([name + '/' + nested, digest]);
        else result.push([name, hash(await fs.readFile(file))]);
    }
    return result;
}

async function waitForMarker(marker, child, timeout, diagnostic) {
    const until = performance.now() + timeout;
    while (performance.now() < until) {
        if (await exists(marker)) return JSON.parse(await fs.readFile(marker));
        if (child.exitCode !== null || child.signalCode !== null) throw Error('Curator exited before the interruption barrier: ' + diagnostic());
        await delay(25);
    }
    throw Error('Curator did not reach its declared interruption barrier: ' + diagnostic());
}
