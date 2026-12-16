import assert from "node:assert/strict";
import { readFile, mkdir, writeFile } from "node:fs/promises";
import { join, resolve } from "node:path";
import { pathToFileURL } from "node:url";

const [site, output, fixturesPath, selection, ...extra] = process.argv.slice(2);
const scoreResume = "WEB-05-SCORE-RESUME";
const turnResume = "WEB-07-BOT-RESUME";
if (!site || !output || !fixturesPath || extra.length || (selection && ![scoreResume, turnResume].includes(selection))) {
  throw new Error("Expected site, external evidence directory, native fixtures and optional selection " + [scoreResume, turnResume].join(", "));
}
const asset = file => pathToFileURL(join(resolve(site), file)).href;
const { localTransport } = await import(asset("local-transport.mjs"));
const fixtures = JSON.parse(await readFile(fixturesPath, "utf8"));
const key = "whistlab:pages:profile:v1";
const values = new Map();
let rejectWrite = false;
let workers = 0;
globalThis.localStorage = {
  getItem: name => values.get(name) ?? null,
  setItem(name, value) {
    if (rejectWrite) throw new Error("Storage unavailable");
    values.set(name, value);
  }
};
globalThis.Worker = class {
  constructor() {
    this.engine = import(asset("whist-engine.mjs") + "?worker=" + ++workers).then(engine => {
      engine.initialize(31, 9);
      return engine;
    });
  }
  addEventListener(kind, callback) { if (kind === "message") this.reply = callback; }
  async postMessage({ id, path, values: fields, profile }) {
    const { commandLocal } = await this.engine;
    const response = commandLocal(path, JSON.stringify(fields), profile.name, profile.progress,
      profile.checkpoint, profile.rankings);
    this.reply({ data: { id, ...JSON.parse(response) } });
  }
};

const checks = [];
async function check(id, name, expected, exercise) {
  if (selection && selection !== id) return;
  values.clear();
  rejectWrite = false;
  try {
    checks.push({ id, name, expected, status: "PASS", observed: await exercise() });
  } catch (failure) {
    checks.push({ id, name, expected, status: "FAIL", observed: failure.stack });
  }
  console.log(checks.at(-1).status + " " + name);
}

function stored() { return JSON.parse(values.get(key)); }
const stateOf = browser => browser.request("/api/state");
const start = (browser, state, options = {}) => browser.request("/api/start", { revision: state.revision, mode: "ROMANIAN_WHIST", ...options });
const step = (browser, state, action) => browser.request("/api/action", { revision: state.revision, action });

function scoreFromCheckpoint(save) {
  const { handIndex, players, scores } = save;
  const totals = scores.hands[handIndex];
  const previous = scores.hands[handIndex - 1];
  assert.equal(save.phase, "SCORE", "The native fixture contains a scored hand");
  assert.equal(scores.priorHands, 0, "The native fixture retains the full score history");
  return {
    hand: handIndex + 1,
    rows: players.map((player, seat) => {
      assert.equal(player.seat, seat, "The checkpoint owns a distinct ordered seat");
      const points = totals[seat] - previous[seat];
      return [player.name, String(player.bid), String(player.tricksWon), points > 0 ? "+" + points : String(points), String(totals[seat])];
    }),
    historyPlayers: players.map(player => player.name),
    history: players.map((player, seat) => [String(player.bid), String(totals[seat])]),
  };
}

function actualScore(view) {
  const history = view.history.rows.at(-1);
  const hand = Number(history[0]);
  const record = view.history.grid.rows[hand - 1];
  assert.equal(record.status, "RECORDED", "The observed row belongs to a completed hand");
  return {
    hand,
    rows: view.score.table.rows,
    historyPlayers: view.history.grid.players,
    history: record.cells.map(({ bid, total }) => [bid, total]),
  };
}

function verifyScore(expected, actual) {
  assert.equal(actual.hand, expected.hand, "Resumed score hand");
  assert.deepEqual(actual.rows.map(row => row[0]), expected.rows.map(row => row[0]), "Resumed score seat order");
  assert.deepEqual(actual.rows, expected.rows, "Resumed score bids, tricks, points and totals");
  assert.deepEqual(actual.historyPlayers, expected.historyPlayers, "Resumed history seat order");
  assert.deepEqual(actual.history, expected.history, "Resumed history bids and totals");
}

await check("WEB-04", "Checkpoint after bidding, during play and at score",
  "Aceleași cărți, scor, istoric și identitate după un worker nou; profilul vechi se păstrează", async () => {
    values.set(key, JSON.stringify({ name: "WebProbe", progress: null }));
    let browser = localTransport();
    let state = await start(browser, await stateOf(browser));
    const matchId = JSON.parse(stored().checkpoint).matchId;
    const stages = [];
    for (const stage of ["bidding", "playing", "settled"]) {
      const before = stored();
      browser = localTransport();
      assert.equal(browser.resumeOnHome, true);
      const resumed = await stateOf(browser);
      assert.deepEqual(resumed.view, state.view);
      assert.deepEqual(resumed.profile, state.profile);
      assert.deepEqual(resumed.playback, []);
      assert.equal(resumed.profile.name, "WebProbe");
      assert.equal(JSON.parse(before.checkpoint).matchId, matchId);
      assert.equal(stored().progress, before.progress);
      stages.push(JSON.parse(before.checkpoint).phase);
      if (stage !== "settled") state = await step(browser, resumed, "auto-step");
    }
    assert.deepEqual(stages, ["BIDDING", "PLAYING", "SCORE"]);
    assert.equal(state.view.history.rows.length, 1);
    return { stages, name: state.profile.name, historyRows: state.view.history.rows.length };
  });

await check("WEB-04", "Foreign, stale or corrupted checkpoint",
  "Fila depășită primește conflict și datele deteriorate nu afectează profilul", async () => {
    const a = localTransport();
    const before = await start(a, await stateOf(a));
    const b = localTransport();
    const old = await stateOf(b);
    await step(a, before, "auto-step");
    const active = stored().checkpoint;
    await assert.rejects(step(b, old, "auto-step"), { status: 409 });
    assert.equal(stored().checkpoint, active);
    const damaged = JSON.parse(active);
    damaged.players[0].hand[0].rank = 99;
    values.set(key, JSON.stringify({ name: "Local", progress: null, checkpoint: JSON.stringify(damaged) }));
    const recovered = await stateOf(localTransport());
    assert.equal(recovered.view, null);
    assert.equal(recovered.storageIssue, "savedGameError");
    assert.equal(recovered.profile.name, "Local");
    assert.equal(stored().checkpoint, null);
    return { stale: 409, damaged: recovered.storageIssue };
  });

await check("WEB-04", "Write refusal preserves the game in the current tab",
  "Când stocarea nu mai acceptă scrieri, următoarea mutare folosește starea din memorie", async () => {
    const browser = localTransport();
    const initial = await start(browser, await stateOf(browser));
    const durable = stored().checkpoint;
    rejectWrite = true;
    const playing = await step(browser, initial, "auto-step");
    assert.equal(playing.storageIssue, "storageError");
    const settled = await step(browser, playing, "auto-step");
    assert.ok(settled.view.score);
    assert.equal(stored().checkpoint, durable);
    return { warning: settled.storageIssue, score: settled.view.score.table.rows[0] };
  });

await check(turnResume, "Resume a native checkpoint with a pending bot bid",
  "Only the pending bot bids, then control returns to the player and the checkpoint is saved", async () => {
    const { openingCheckpoint, checkpoint: settledCheckpoint } = fixtures.find(fixture => fixture.seats === 4);
    const opening = JSON.parse(openingCheckpoint);
    assert.equal(opening.players[0].bid, null);
    values.set(key, JSON.stringify({ name: opening.players[0].name, checkpoint: openingCheckpoint }));
    const first = localTransport();
    const before = await stateOf(first);
    const second = localTransport();
    const stale = await stateOf(second);
    assert.equal(before.view.seats.find(seat => seat.active).name, "Toma");
    assert.deepEqual(before.view.actions, []);
    assert.equal(stored().checkpoint, openingCheckpoint);

    const resume = (browser, state) => browser.request("/api/resume", { revision: state.revision });
    const after = await resume(first, before);
    const saved = stored().checkpoint;
    const resumed = JSON.parse(saved);
    assert.equal(resumed.players.find(player => player.name === "Toma").bid, 0);
    assert.equal(resumed.players[0].bid, null);
    assert.equal(resumed.matchId, opening.matchId);
    assert.equal(after.view.seats.find(seat => seat.active).name, "Probe");
    assert.deepEqual(after.view.actions.filter(move => move.key.startsWith("bid:")).map(move => move.key), ["bid:0", "bid:1"]);
    await assert.rejects(resume(second, stale), { status: 409 });
    const reopened = localTransport();
    const human = await stateOf(reopened);
    assert.deepEqual(await resume(reopened, human), human);
    assert.equal(stored().checkpoint, saved);

    values.set(key, JSON.stringify({ name: opening.players[0].name, checkpoint: settledCheckpoint }));
    const settled = await stateOf(reopened);
    assert.ok(settled.view.score);
    assert.deepEqual(await resume(reopened, settled), settled);
    assert.equal(stored().checkpoint, settledCheckpoint);
    return { previousActor: "Toma", pendingBid: 0, currentActor: "Probe", staleRevision: 409 };
  });

await check(scoreResume, "Named score rows after reopening the native checkpoint",
  "Exact bid, tricks, hand points and cumulative total per seat, with series markers and history preserved in RO and EN", async () => {
    assert.deepEqual(fixtures.map(fixture => fixture.seats), [3, 4, 5, 6], "One native checkpoint per supported seat count");
    const verified = [];
    for (const fixture of fixtures) {
      const save = JSON.parse(fixture.checkpoint);
      values.set(key, JSON.stringify({ name: save.players[0].name, checkpoint: fixture.checkpoint }));
      const browser = localTransport();
      const state = await stateOf(browser);
      const savedRecord = stored();
      const expected = scoreFromCheckpoint(save);
      const original = actualScore(state.view);
      verifyScore(expected, original);
      const row = state.view.history.grid.rows[save.handIndex];
      assert.equal(row.status, "RECORDED");
      assert.equal(row.cells.length, fixture.seats);
      assert.equal(row.cells[0].series, -5);
      assert.equal(row.cells[0].missed, true);
      assert.equal(row.cells[1].series, 10);
      assert.equal(row.cells[1].missed, false);
      assert.equal(state.view.history.grid.rows[save.handIndex + 1].cells[0].total, "—");
      const reopened = localTransport();
      assert.equal(reopened.resumeOnHome, true, "The saved game enables reopening");
      const resumed = await stateOf(reopened);
      const restored = actualScore(resumed.view);
      verifyScore(expected, restored);
      assert.deepEqual(resumed.playback, [], "The settled hand is not played again on reopen");
      assert.deepEqual(stored(), savedRecord, "Reading the settled hand preserves checkpoint and progress");
      const translated = await reopened.request("/api/language", { revision: resumed.revision, language: "en" });
      assert.equal(translated.view.history.grid.cardsLabel, "Cards");
      assert.notEqual(translated.view.history.grid.legend, state.view.history.grid.legend);
      assert.equal(translated.view.history.grid.rows[save.handIndex].cells[0].series, -5);
      const english = actualScore(translated.view);
      verifyScore(expected, english);

      const swapped = structuredClone(restored);
      [swapped.rows[0], swapped.rows[1]] = [swapped.rows[1], swapped.rows[0]];
      assert.throws(() => verifyScore(expected, swapped), /Resumed score seat order/);
      const wrongTotal = structuredClone(restored);
      wrongTotal.rows[0][4] = String(Number(wrongTotal.rows[0][4]) + 1);
      assert.throws(() => verifyScore(expected, wrongTotal), /Resumed score bids, tricks, points and totals/);
      const stale = { ...restored, hand: restored.hand - 1 };
      assert.throws(() => verifyScore(expected, stale), /Resumed score hand/);
      verified.push({ players: fixture.seats, expected, original, restored, english,
        series: { penalty: row.cells[0].series, bonus: row.cells[1].series },
        refused: ["wrong seat", "wrong total", "stale hand"] });
    }
    return verified;
  });

await check("WEB-05", "Local ranking from a complete game without duplicate results",
  "Profilul include varianta, locurile, dificultatea, seriile și regula de zero; topul include AI și exemple marcate", async () => {
    const browser = localTransport();
    const initial = await stateOf(browser);
    const examples = await browser.request("/api/rankings");
    assert.ok(examples.boards.find(board => board.key === examples.preferred).entries.every(entry => entry.sample && entry.ai));
    let state = await start(browser, initial, { name: "WebProbe", players: 3, difficulty: "HARD", series: 5, zero: "yes" });
    do {
      state = await step(browser, state, "auto");
      if (!state.view.actions.some(move => move.key === "next")) break;
      state = await step(browser, state, "next");
    } while (true);
    assert.ok(state.view.score);
    const rankings = await browser.request("/api/rankings");
    const board = rankings.boards.find(candidate => candidate.key === rankings.preferred);
    assert.equal(board.key, "ROMANIAN_WHIST:3:HARD:5:5:zero");
    const entries = board.entries.filter(entry => !entry.sample);
    assert.equal(entries.length, 3);
    assert.equal(entries.filter(entry => entry.ai).length, 2);
    const expected = state.view.score.table.rows.map(row => Number(row.at(-1))).sort((a, b) => b - a);
    assert.deepEqual(entries.map(entry => entry.score), expected);
    const before = stored();
    const reopened = localTransport();
    const settled = await stateOf(reopened);
    assert.deepEqual(settled.view.score, state.view.score);
    assert.deepEqual(await reopened.request("/api/rankings"), rankings);
    assert.equal(stored().rankings, before.rankings);
    assert.equal(stored().progress, before.progress);
    return { profile: board.key, entries, hands: state.view.history.rows.length };
  });

await mkdir(output, { recursive: true });
await writeFile(join(output, "browser-checks.json"), JSON.stringify(checks, null, 2));
if (checks.some(check => check.status !== "PASS")) process.exitCode = 1;
