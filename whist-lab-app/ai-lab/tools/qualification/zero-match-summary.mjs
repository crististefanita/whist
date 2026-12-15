import assert from 'node:assert/strict';
import { createHash } from 'node:crypto';
import { readdir, readFile, writeFile } from 'node:fs/promises';
import { join } from 'node:path';

const modes = ['ROMANIAN_WHIST', 'LONG_ROMANIAN'];
const sizes = [3, 4, 5, 6];
const levels = ['NORMAL', 'HARD'];
const trials = 4;

const duration = values => {
    const sorted = values.toSorted((left, right) => left - right);
    const quantile = p => sorted[Math.ceil(p * sorted.length) - 1] ?? null;
    return {samples: sorted.length, p50: quantile(.50), p95: quantile(.95)};
};

function summarize(seats) {
    const total = field => seats.reduce((sum, seat) => sum + seat[field], 0);
    const count = match => seats.filter(match).length;
    const phases = {};
    for (const seat of seats) {
        const phase = seat.on.firstPhase;
        if (phase) phases[phase] = (phases[phase] ?? 0) + 1;
    }
    return {
        seats: seats.length,
        decisionsPerArm: total('decisions'),
        seatsWithOpportunity: count(seat => seat.on.eligible > 0),
        eligibleDecisions: seats.reduce((sum, seat) => sum + seat.on.eligible, 0),
        selectedBids: seats.reduce((sum, seat) => sum + seat.on.selectedBids, 0),
        selectedCards: seats.reduce((sum, seat) => sum + seat.on.selectedCards, 0),
        withinHandTargetChanges: total('targetChanges'),
        firstSelectionPhase: phases,
        exactZeroInControl: count(seat => seat.off.raw === 0),
        conversionsTo500: count(seat => seat.on.raw === 0 && seat.on.finalScore === 500),
        rankImproved: count(seat => seat.on.rank < seat.off.rank),
        rankUnchanged: count(seat => seat.on.rank === seat.off.rank),
        rankWorsened: count(seat => seat.on.rank > seat.off.rank),
        nanosPerDecisionBySeat: {
            disabled: duration(seats.map(seat => seat.offNanos / seat.decisions)),
            enabled: duration(seats.map(seat => seat.onNanos / seat.decisions)),
            pairedDelta: duration(seats.map(seat => (seat.onNanos - seat.offNanos) / seat.decisions))
        },
        multiTargetDecisionNanos: duration(seats.flatMap(seat => seat.multipleTargetNanos))
    };
}

async function cohort(folder, firstSeed, controlled) {
    assert.ok(Number.isSafeInteger(firstSeed) && firstSeed > 0, 'Use a safe positive first seed');
    const filenames = (await readdir(folder)).filter(name => name.endsWith('.json')).sort();
    assert.equal(filenames.length, modes.length * sizes.length * trials, folder);
    const inputs = [];
    const observations = [];
    for (const [modeIndex, mode] of modes.entries()) {
        for (const [sizeIndex, players] of sizes.entries()) {
            const cell = modeIndex * sizes.length + sizeIndex;
            const orders = new Map();
            const focalLevels = [];
            for (let trial = 0; trial < trials; trial++) {
                const seed = firstSeed + 32 * cell + trial;
                const filename = `${mode}-${players}-${seed}.json`;
                const bytes = await readFile(join(folder, filename));
                const pair = JSON.parse(bytes);
                const {scenario, off, on, zeroEnabledFirst} = pair;
                assert.deepEqual([scenario.mode, scenario.players, scenario.seed, scenario.series],
                    [mode, players, seed, trial % 2 === 0], filename);
                assert.equal(scenario.allHard, false, filename);
                assert.equal(Number.isInteger(scenario.pressureSeat), controlled, filename);
                assert.deepEqual([off.enabled, on.enabled, off.pivots.length], [false, true, 0], filename);
                assert.deepEqual(off.hands.map(hand => hand.dealDigest), on.hands.map(hand => hand.dealDigest), filename);
                assert.deepEqual(pair.offDecisions, pair.onDecisions, filename);
                assert.equal(off.seats.length, players, filename);
                assert.equal(on.seats.length, players, filename);
                orders.set(scenario.series, [...(orders.get(scenario.series) ?? []), zeroEnabledFirst]);
                if (controlled) focalLevels.push(on.seats[scenario.pressureSeat].difficulty);

                inputs.push({filename, seed, sha256: createHash('sha256').update(bytes).digest('hex')});
                for (const seat of on.seats) {
                    const index = seat.seat;
                    const control = off.seats[index];
                    const decisions = pair.onDecisions[index];
                    assert.ok(Number.isInteger(decisions) && decisions > 0, filename);
                    assert.ok(pair.offSearchNanos[index] > 0 && pair.onSearchNanos[index] > 0, filename);
                    assert.equal(control.difficulty, seat.difficulty, filename);
                    assert.equal(seat.finalScore, seat.raw === 0 ? 500 : seat.raw, filename);
                    let targetChanges = 0;
                    const previousTarget = new Map();
                    const multipleTargetNanos = [];
                    for (const pivot of on.pivots.filter(pivot => pivot.seat === index)) {
                        assert.ok(Number.isInteger(pivot.targetCount) && pivot.targetCount >= 0);
                        assert.ok(Number.isSafeInteger(pivot.searchNanos) && pivot.searchNanos > 0);
                        if (pivot.targetCount > 1) multipleTargetNanos.push(pivot.searchNanos);
                        if (!pivot.selected) continue;
                        assert.ok(Number.isInteger(pivot.selectedTarget) && pivot.selectedTarget >= 0
                            && pivot.selectedTarget <= pivot.cards && pivot.targetCount > 0, filename);
                        if (previousTarget.has(pivot.hand) && previousTarget.get(pivot.hand) !== pivot.selectedTarget) {
                            targetChanges++;
                        }
                        previousTarget.set(pivot.hand, pivot.selectedTarget);
                    }
                    observations.push({on: seat, off: control, decisions, targetChanges, multipleTargetNanos,
                        offNanos: pair.offSearchNanos[index], onNanos: pair.onSearchNanos[index],
                        focal: index === scenario.pressureSeat});
                }
            }
            for (const executions of orders.values()) assert.deepEqual(executions.sort(), [false, true]);
            if (controlled) assert.deepEqual(focalLevels.sort(), ['HARD', 'HARD', 'NORMAL', 'NORMAL']);
        }
    }
    const reportByLevel = predicate => Object.fromEntries(levels.map(level => [level,
        summarize(observations.filter(seat => seat.on.difficulty === level && predicate(seat)))]));
    return {firstSeed, pairs: inputs.length, inputs, byLevel: reportByLevel(() => true),
        ...(controlled && {focalByLevel: reportByLevel(seat => seat.focal)})};
}

const [natural, naturalSeed, controlled, controlledSeed, output] = process.argv.slice(2);
if (!output) throw Error('Expected natural directory/seed, controlled directory/seed and new summary path');
const [naturalReport, controlledReport] = await Promise.all([
    cohort(natural, Number(naturalSeed), false),
    cohort(controlled, Number(controlledSeed), true)
]);
const measuredSeeds = [...naturalReport.inputs, ...controlledReport.inputs].map(input => input.seed);
const warmupSeeds = [naturalReport.firstSeed - 1, controlledReport.firstSeed - 1];
assert.equal(new Set([...measuredSeeds, ...warmupSeeds]).size, measuredSeeds.length + warmupSeeds.length,
    'Cohorts and warm-up seeds overlap');
await writeFile(output, JSON.stringify({
    schema: 1,
    trialsPerScheduleAndSeatCount: trials,
    warmupSeeds,
    latencyScope: 'JVM policy search; warmup and controlled prefix excluded',
    natural: naturalReport,
    controlled: controlledReport
}, null, 2) + '\n', {flag: 'wx'});
