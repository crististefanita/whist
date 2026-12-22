import { randomUUID } from 'node:crypto';
import { lstat, realpath, rename } from 'node:fs/promises';
import { join, resolve } from 'node:path';
import { pathToFileURL } from 'node:url';
import { isDeepStrictEqual } from 'node:util';
import { publishCheckpoint, readCheckpointEnvelope, readCheckpointIdentity } from './checkpoint.mjs';
import { assertExternalRunRoot, releaseRecoveryInputs, runReleaseStage, verifyReleaseStageReceipt } from './release-recovery-inputs.mjs';
import { runSupervisedWorker } from './release-recovery-supervision.mjs';

const stages = ['admit-evidence', 'evaluate', 'verify-verdict'];
const verdicts = new Map([[0, 'READY_FOR_HUMAN_REVIEW'], [2, 'BLOCKED']]);
const stageFilename = (index, stage) => `0${index + 1}-${stage}.json`;

async function exists(file) {
  return lstat(file).then(() => true, error => {
    if (error.code === 'ENOENT') return false;
    throw error;
  });
}

function validateStage(stage, outcome, evaluation) {
  if (stage === 'admit-evidence') {
    if (outcome?.exitCode !== 0) throw new Error('RELEASE_RECOVERY_EVIDENCE_REJECTED');
    return;
  }
  if (!outcome || verdicts.get(outcome.exitCode) !== outcome.verdict
      || !verdicts.has(outcome.exitCode) || !/^[a-f0-9]{64}$/.test(outcome.verdictSha256 ?? '')) {
    throw new Error('RELEASE_RECOVERY_VERDICT_RECEIPT');
  }
  if (stage === 'verify-verdict' && (outcome.exitCode !== evaluation?.exitCode
      || outcome.verdict !== evaluation.verdict || outcome.verdictSha256 !== evaluation.verdictSha256)) {
    throw new Error('RELEASE_RECOVERY_VERDICT_CHANGED');
  }
}

const importLangGraph = () => import('@langchain/langgraph');

async function runLangGraph({ pending, dispatch }, sdk) {
  const { Annotation, END, START, StateGraph } = sdk ?? await importLangGraph();
  const graph = new StateGraph(Annotation.Root({ completed: Annotation() }));
  for (const stage of pending) {
    graph.addNode(stage, async ({ completed }) => {
      await dispatch(stage);
      return { completed: completed + 1 };
    });
  }
  graph.addEdge(START, pending[0]);
  pending.forEach((stage, index) => graph.addEdge(stage, pending[index + 1] ?? END));
  const state = await graph.compile().invoke({ completed: 0 });
  if (state.completed !== pending.length) throw new Error('RELEASE_RECOVERY_GRAPH_INCOMPLETE');
}

async function runDeterministic({ pending, dispatch }) {
  for (const stage of pending) await dispatch(stage);
}

const releaseFlowKind = 'WHIST_LANGGRAPH_RELEASE_FLOW';

async function readReleasePrefix(root, runId, runSha256) {
  const receipts = [];
  const receiptBinding = stage => ({ runId, stage, previousSha256: receipts.at(-1)?.sha256 ?? runSha256 });
  const readAccepted = async (stage, file, verifiedOutcome) => {
    const { tuple: { outcome, elapsedMs }, sha256 } = await readCheckpointIdentity(file, receiptBinding(stage));
    validateStage(stage, outcome, receipts[1]?.outcome);
    if (!Number.isFinite(elapsedMs) || elapsedMs < 0) throw new Error('RELEASE_RECOVERY_STAGE_TIME');
    if (verifiedOutcome !== undefined && !isDeepStrictEqual(outcome, verifiedOutcome)) throw new Error('RELEASE_RECOVERY_SEALED_OUTCOME_DIFFERS');
    receipts.push({ stage, outcome, elapsedMs, sha256 });
  };
  for (const [index, stage] of stages.entries()) {
    const file = join(root, stageFilename(index, stage));
    if (!await exists(file)) continue;
    if (receipts.length !== index) throw new Error('RELEASE_RECOVERY_RECEIPT_GAP');
    await readAccepted(stage, file);
  }
  return { receipts, receiptBinding, readAccepted };
}

export async function shouldPrefetchResumeGraph({ root, stopAfter, publishCompletion }, pilotBinding) {
  if (publishCompletion || (stopAfter !== undefined && !stages.slice(0, -1).includes(stopAfter))) return false;
  const end = stopAfter === undefined ? stages.length : stages.indexOf(stopAfter) + 1;
  if (await exists(join(root, stageFilename(end - 1, stages[end - 1])))) return false;
  const { binding, tuple, sha256 } = await readCheckpointEnvelope(join(root, 'run.json'));
  if (binding?.kind !== releaseFlowKind || binding.root !== root || binding.coordinator !== undefined
      || !/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/.test(tuple?.runId ?? '')
      || Object.entries(pilotBinding).some(([key, value]) => !isDeepStrictEqual(binding.binding?.[key], value))) return false;
  const { receipts } = await readReleasePrefix(root, tuple.runId, sha256);
  return receipts.length < end;
}

export async function executeReleaseFlow({ root, binding, resume = false, stopAfter, publishCompletion = false,
  deterministic = false, execute,
  verifyReceipt = async () => {}, graphRunner = runLangGraph }) {
  root = await realpath(root);
  await assertExternalRunRoot(root);
  if (stopAfter !== undefined && !stages.slice(0, -1).includes(stopAfter)) throw new Error('RELEASE_RECOVERY_STOP_BOUNDARY');
  if (publishCompletion && (!resume || stopAfter !== undefined)) throw new Error('RELEASE_RECOVERY_COMPLETION_REQUIRES_REPLAY');
  const runFile = join(root, 'run.json');
  const runBinding = { kind: releaseFlowKind, root, binding };
  if (deterministic) runBinding.coordinator = 'deterministic';
  const initialized = await exists(runFile);
  if (resume && !initialized) throw new Error('RELEASE_RECOVERY_RUN_REQUIRED');
  if (!resume && initialized) throw new Error('RELEASE_RECOVERY_RUN_ALREADY_INITIALIZED');
  if (!resume) {
    if (await exists(join(root, 'verdict.json'))) throw new Error('RELEASE_RECOVERY_PREEXISTING_VERDICT');
    for (const [index, stage] of stages.entries()) {
      if (await exists(join(root, stageFilename(index, stage)))) throw new Error('RELEASE_RECOVERY_PREEXISTING_RECEIPT');
    }
    await publishCheckpoint(runFile, runBinding, { runId: randomUUID() });
  }
  const { tuple: { runId }, sha256: runSha256 } = await readCheckpointIdentity(runFile, runBinding);
  const { receipts, receiptBinding, readAccepted } = await readReleasePrefix(root, runId, runSha256);
  const reused = receipts.map(row => row.stage);
  const end = stopAfter === undefined ? stages.length : stages.indexOf(stopAfter) + 1;
  if (stopAfter && end < reused.length) throw new Error('RELEASE_RECOVERY_STOP_ALREADY_ACCEPTED');
  const pending = stages.slice(reused.length, end);
  if (publishCompletion && pending.length) throw new Error('RELEASE_RECOVERY_COMPLETION_REQUIRES_REPLAY');
  // Refuse a broken receipt chain before opening any externally referenced evidence.
  for (const { stage, outcome } of receipts) await verifyReceipt(stage, outcome);
  const dispatch = async stage => {
    const index = receipts.length;
    if (stage !== stages[index] || index >= end) throw new Error('RELEASE_RECOVERY_STAGE_ORDER');
    const verdictFile = join(root, 'verdict.json');
    if (resume && stage === 'evaluate' && await exists(verdictFile)) {
      if (!(await lstat(verdictFile)).isFile()) throw new Error('RELEASE_RECOVERY_UNOWNED_VERDICT');
      await rename(verdictFile, join(root, `unadmitted-verdict-${randomUUID()}.json`));
    }
    const started = performance.now();
    const outcome = await execute(stage);
    validateStage(stage, outcome, receipts[1]?.outcome);
    await verifyReceipt(stage, outcome);
    const file = join(root, stageFilename(index, stage));
    await publishCheckpoint(file, receiptBinding(stage), { outcome, elapsedMs: performance.now() - started });
    await readAccepted(stage, file, outcome);
  };
  const coordinate = deterministic ? runDeterministic : graphRunner;
  if (pending.length) await coordinate({ pending, dispatch });
  if (receipts.length !== end) throw new Error('RELEASE_RECOVERY_INCOMPLETE');
  const result = { status: end === stages.length ? 'COMPLETE' : 'PAUSED', runId,
    reused, executed: receipts.slice(reused.length).map(row => row.stage), receipts,
    verdict: receipts[1]?.outcome.verdict ?? null };
  if (publishCompletion) {
    const file = join(root, 'completed-replay.json');
    const completionBinding = { kind: 'WHIST_LANGGRAPH_COMPLETED_REPLAY', runId, lastReceiptSha256: receipts.at(-1).sha256 };
    if (!await exists(file)) {
      try {
        await publishCheckpoint(file, completionBinding, result);
      } catch (error) {
        if (error.code !== 'EEXIST') throw error;
      }
    }
    const { tuple } = await readCheckpointIdentity(file, completionBinding);
    if (!isDeepStrictEqual(tuple, result)) throw new Error('RELEASE_RECOVERY_COMPLETION_DIFFERS');
  }
  return result;
}

function parseArgs(args) {
  const optionNames = new Map([
    ['--run-root', 'root'], ['--project-root', 'project'], ['--candidate-dir', 'candidate'],
    ['--source-root', 'source'], ['--plan-file', 'plan'], ['--github-retention-file', 'retention'],
    ['--maven', 'maven'], ['--stop-after', 'stopAfter'], ['--resume', 'resume'],
    ['--publish-completion', 'publishCompletion'], ['--deterministic', 'deterministic']
  ]);
  const options = {};
  for (let index = 0; index < args.length; index += 1) {
    const option = optionNames.get(args[index]);
    if (!option || Object.hasOwn(options, option)) throw new Error('RELEASE_RECOVERY_ARGUMENTS');
    const value = ['resume', 'publishCompletion', 'deterministic'].includes(option) ? true : args[++index];
    if (!value || value.startsWith?.('--')) throw new Error('RELEASE_RECOVERY_ARGUMENTS');
    options[option] = value;
  }
  if (['root', 'project', 'candidate', 'source', 'plan'].some(name => !options[name])) {
    throw new Error('RELEASE_RECOVERY_ARGUMENTS');
  }
  return options;
}

async function main(args, script) {
  const carried = process.env.WHIST_RELEASE_RECOVERY_WORKER;
  if (carried === undefined) {
    const { root } = parseArgs(args);
    return runSupervisedWorker(root, script, args);
  }
  if (process.env.WHIST_RELEASE_RECOVERY_SUPERVISOR_PID !== String(process.ppid) || args.length) {
    throw new Error('RELEASE_RECOVERY_SUPERVISOR_IDENTITY');
  }
  const started = performance.now();
  const options = parseArgs(JSON.parse(carried));
  let graphPreparation;
  let graphStartup;
  const prepareGraph = () => {
    if (!graphPreparation) {
      const started = performance.now();
      graphPreparation = importLangGraph().then(sdk => ({ sdk, elapsedMs: performance.now() - started }));
      // Report import failure at dispatch, after input admission has resolved.
      graphPreparation.catch(() => {});
    }
    return graphPreparation;
  };
  const prefetch = (root, pilotBinding) => {
    if (!options.resume) {
      prepareGraph();
      return;
    }
    // A speculative import leaves authoritative input and receipt validation to the flow.
    shouldPrefetchResumeGraph({ ...options, root }, pilotBinding).then(pending => {
      if (pending) prepareGraph();
    }, () => {});
  };
  const inputs = await releaseRecoveryInputs(options, options.deterministic ? undefined : prefetch);
  const inputAdmissionMs = performance.now() - started;
  const result = await executeReleaseFlow({ ...options, root: inputs.root, binding: inputs.binding,
    execute: stage => runReleaseStage(inputs, stage),
    verifyReceipt: (stage, outcome) => verifyReleaseStageReceipt(inputs, stage, outcome),
    graphRunner: async flow => {
      const started = performance.now();
      const { sdk, elapsedMs } = await (graphPreparation ?? prepareGraph());
      graphStartup = { elapsedMs, waitMs: performance.now() - started };
      await runLangGraph(flow, sdk);
    }
  });
  const coordinator = options.deterministic ? 'deterministic' : 'langgraph';
  console.log(JSON.stringify({ ...result, coordinator, inputAdmissionMs, graphStartup, elapsedMs: performance.now() - started }));
  return result.status === 'PAUSED' ? 75 : result.receipts.at(-1).outcome.exitCode;
}

if (process.argv[1] && pathToFileURL(resolve(process.argv[1])).href === import.meta.url) {
  try {
    process.exitCode = await main(process.argv.slice(2), resolve(process.argv[1]));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
