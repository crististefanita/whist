import assert from 'node:assert/strict';
import { execFile } from 'node:child_process';
import { mkdir, mkdtemp, readFile, rm, writeFile } from 'node:fs/promises';
import { tmpdir } from 'node:os';
import { join } from 'node:path';
import { test } from 'node:test';
import { fileURLToPath } from 'node:url';
import { promisify } from 'node:util';

const execute = promisify(execFile);
const script = fileURLToPath(new URL('./zero-match-summary.mjs', import.meta.url));

async function cohort(folder, first, controlled) {
    await mkdir(folder);
    for (const [modeIndex, mode] of ['ROMANIAN_WHIST', 'LONG_ROMANIAN'].entries()) {
        for (let players = 3; players <= 6; players++) {
            const cell = modeIndex * 4 + players - 3;
            for (let trial = 0; trial < 4; trial++) {
                const seed = first + 32 * cell + trial;
                const pressureSeat = !controlled ? null : ((trial ^ (trial >>> 1) ^ cell) & 1);
                const scenario = {mode, players, seed, series: trial % 2 === 0, allHard: false, pressureSeat};
                const seats = Array.from({length: players}, (_, seat) => ({
                    seat, difficulty: seat === 1 ? 'HARD' : 'NORMAL', raw: 1, finalScore: 1,
                    rank: seat + 1, eligible: 0, selectedBids: 0, selectedCards: 0, firstPhase: null
                }));
                const decisions = seats.map(() => 4);
                const nanos = seats.map(() => 100);
                const hands = [{dealDigest: String(seed)}];
                await writeFile(join(folder, `${mode}-${players}-${seed}.json`), JSON.stringify({
                    scenario, zeroEnabledFirst: (seed & 2) !== 0,
                    off: {enabled: false, hands, seats, pivots: []},
                    on: {enabled: true, hands, seats, pivots: []},
                    offSearchNanos: nanos, onSearchNanos: nanos, offDecisions: decisions, onDecisions: decisions
                }));
            }
        }
    }
}

async function pairedFixture(t, secondSeed) {
    const root = await mkdtemp(join(tmpdir(), 'whist-zero-summary-'));
    t.after(() => rm(root, {recursive: true, force: true}));
    const natural = join(root, 'natural');
    const controlled = join(root, 'controlled');
    const output = join(root, 'summary.json');
    await Promise.all([cohort(natural, 1000, false), cohort(controlled, secondSeed, true)]);
    return {output, run: () => execute(process.execPath, [script, natural, '1000', controlled, String(secondSeed), output])};
}

test('admits distinct cohorts and keeps controlled focal denominators', async t => {
    const {output, run} = await pairedFixture(t, 2000);
    await run();
    const report = JSON.parse(await readFile(output));
    assert.equal(report.natural.byLevel.NORMAL.seats, 112);
    assert.equal(report.controlled.focalByLevel.HARD.seats, 16);
    assert.equal(report.controlled.focalByLevel.HARD.nanosPerDecisionBySeat.enabled.p50, 25);
    assert.equal(report.natural.inputs.length + report.controlled.inputs.length, 64);
});

test('refuses overlapping cohorts before publishing a summary', async t => {
    const {output, run} = await pairedFixture(t, 1000);
    await assert.rejects(run, /Cohorts and warm-up seeds overlap/);
    await assert.rejects(readFile(output), {code: 'ENOENT'});
});
