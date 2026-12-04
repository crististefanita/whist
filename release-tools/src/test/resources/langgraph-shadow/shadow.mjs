import { readFile } from 'node:fs/promises';
import { pathToFileURL } from 'node:url';
import { isDeepStrictEqual } from 'node:util';
import { bindProvenance, bindReuseAttempt, publishCheckpoint, readCheckpoint, sha256Of } from './checkpoint.mjs';

const reusableDecisions = new Set(['MATCH', 'REUSE']);
const runnableDecisions = new Set(['RUN', 'INVALID']);
const groupName = /^[a-z][a-z0-9]*(?:-[a-z0-9]+)*$/;
const sha256 = /^[a-f0-9]{64}$/;
const planningNode = 'planRoutes';
const comparisonNode = 'compareRecordedReuse';

function uniqueGroups(groups, description) {
  if (!Array.isArray(groups) || groups.some(group => typeof group !== 'string' || !groupName.test(group))) {
    throw new Error(`Invalid ${description} groups.`);
  }
  if (new Set(groups).size !== groups.length) {
    throw new Error(`Duplicate ${description} groups.`);
  }
}

export function planRoutes({ plan }) {
  if (![2, 3].includes(plan?.schemaVersion) || !Array.isArray(plan.decisions) || !plan.decisions.length) {
    throw new Error('Expected a non-empty component reuse plan with schema version 2 or 3.');
  }
  uniqueGroups(plan.decisions.map(row => row?.group), 'planned');

  const expectedReuse = [];
  const plannedRuns = [];
  for (const { group, decision } of plan.decisions) {
    if (reusableDecisions.has(decision)) {
      expectedReuse.push(group);
    } else if (runnableDecisions.has(decision)) {
      plannedRuns.push(group);
    } else {
      throw new Error(`Unknown reuse decision for ${group}.`);
    }
  }
  return { expectedReuse, plannedRuns };
}

export function compareRecordedReuse({ receipt, expectedReuse }) {
  const recordedReuse = readRecordedReuse(receipt);
  const expected = new Set(expectedReuse);
  const observed = new Set(recordedReuse);
  const missingReuse = expectedReuse.filter(group => !observed.has(group));
  const unexpectedReuse = recordedReuse.filter(group => !expected.has(group));
  const samePopulation = missingReuse.length === 0 && unexpectedReuse.length === 0;
  const orderDiffers = samePopulation && expectedReuse.some((group, index) => group !== recordedReuse[index]);
  return {
    comparison: {
      status: samePopulation && !orderDiffers ? 'MATCH' : 'DIFFERENT',
      missingReuse,
      unexpectedReuse,
      orderDiffers
    }
  };
}

function readRecordedReuse(receipt) {
  if (receipt?.schemaVersion !== 2 || receipt.kind !== 'live-source-components'
    || typeof receipt.sourceFingerprint !== 'string' || !sha256.test(receipt.sourceFingerprint)
    || receipt.sourceFingerprint !== receipt.qualificationContext?.sourceSha256) {
    throw new Error('Expected a source-consistent component run receipt with schema version 2.');
  }
  uniqueGroups(receipt.reusedGroups, 'recorded');
  return receipt.reusedGroups;
}

export function admitEvidence(plan, receipt, provenance, resumable = false) {
  planRoutes({ plan: plan.data });
  readRecordedReuse(receipt.data);
  const inputs = {
    reusePlanSha256: plan.sha256,
    runReceiptSha256: receipt.sha256,
    recordedSourceFingerprint: receipt.data.sourceFingerprint
  };
  if (plan.data.schemaVersion === 3) {
    const attempt = bindReuseAttempt(plan, receipt, provenance);
    return {
      legacy: false,
      inputs: { ...inputs, componentReuseAttempt: attempt, sourceProvenanceSha256: provenance.sha256 }
    };
  }
  if (resumable) throw new Error('Checkpoint replay requires a bound component reuse plan with schema version 3.');
  if (Object.hasOwn(plan.data, 'attempt') || Object.hasOwn(receipt.data, 'componentReusePlanSha256')
      || (provenance?.data && Object.hasOwn(provenance.data, 'componentReuseAttempt'))) {
    throw new Error('A legacy plan cannot be combined with component reuse attempt evidence.');
  }
  if (provenance) bindProvenance(receipt.data, provenance);
  return { legacy: true, inputs };
}

function compileGraph({ Annotation, END, START, StateGraph }, checkpointer) {
  const state = Annotation.Root({
    plan: Annotation(),
    receipt: Annotation(),
    expectedReuse: Annotation(),
    plannedRuns: Annotation(),
    comparison: Annotation()
  });
  return new StateGraph(state)
    .addNode(planningNode, planRoutes)
    .addNode(comparisonNode, compareRecordedReuse)
    .addEdge(START, planningNode)
    .addEdge(planningNode, comparisonNode)
    .addEdge(comparisonNode, END)
    .compile({ checkpointer });
}

async function readEvidence(path, description) {
  const bytes = await readFile(path);
  try {
    return { data: JSON.parse(bytes.toString('utf8')), sha256: sha256Of(bytes) };
  } catch (error) {
    throw new Error(`Invalid JSON in ${description}.`, { cause: error });
  }
}

function observation(inputs, receipt, { expectedReuse, plannedRuns, comparison }) {
  return {
    schemaVersion: 1,
    kind: 'WHIST_LANGGRAPH_SHADOW_OBSERVATION',
    inputs,
    expectedReuse,
    plannedRuns,
    recordedReuse: receipt.reusedGroups,
    comparison
  };
}

async function pilotFingerprint() {
  const digests = await Promise.all(['shadow.mjs', 'checkpoint.mjs', 'package-lock.json'].map(async name =>
    sha256Of(await readFile(new URL(name, import.meta.url)))));
  return sha256Of(JSON.stringify(digests));
}

async function replay(sdk, mode, path, input, binding) {
  const checkpointer = new sdk.MemorySaver();
  const graph = compileGraph(sdk, checkpointer);
  const options = { configurable: { thread_id: sha256Of(JSON.stringify(binding)) }, durability: 'sync' };
  if (mode === '--pause') {
    await requireGraphStep(graph, input, { ...options, interruptBefore: [comparisonNode] }, planningNode);
    const snapshot = await graph.getState(options);
    const tuple = await checkpointer.getTuple(snapshot.config);
    requireComparisonBoundary(snapshot, tuple);
    await publishCheckpoint(path, binding, { checkpoint: tuple.checkpoint, metadata: tuple.metadata });
    return { schemaVersion: 1, kind: 'WHIST_LANGGRAPH_SHADOW_PAUSED', next: comparisonNode, inputs: binding.inputs };
  }

  const tuple = await readCheckpoint(path, binding);
  if (!tuple?.checkpoint?.channel_versions || !tuple.metadata) throw new Error('Incomplete shadow checkpoint.');
  await checkpointer.put(options, tuple.checkpoint, tuple.metadata, tuple.checkpoint.channel_versions);
  const snapshot = await graph.getState(options);
  requireComparisonBoundary(snapshot, await checkpointer.getTuple(snapshot.config));
  verifyRestoredRouting(snapshot.values, input);
  await requireGraphStep(graph, null, options, comparisonNode);
  const completed = await graph.getState(options);
  return observation(binding.inputs, input.receipt, completed.values);
}

function verifyRestoredRouting(values, input) {
  const { expectedReuse, plannedRuns } = planRoutes(input);
  if (!isDeepStrictEqual(values.plan, input.plan) || !isDeepStrictEqual(values.receipt, input.receipt)
      || !isDeepStrictEqual(values.expectedReuse, expectedReuse) || !isDeepStrictEqual(values.plannedRuns, plannedRuns)) {
    throw new Error('The saved routing state differs from the original evidence.');
  }
}

async function requireGraphStep(graph, input, options, expectedNode) {
  const executed = [];
  for await (const update of await graph.stream(input, { ...options, streamMode: 'updates' })) {
    executed.push(...Object.keys(update).filter(key => key !== '__interrupt__'));
  }
  if (executed.length !== 1 || executed[0] !== expectedNode) {
    throw new Error(`Unexpected LangGraph execution at the ${expectedNode} boundary.`);
  }
}

function requireComparisonBoundary(snapshot, tuple) {
  if (snapshot.next.length !== 1 || snapshot.next[0] !== comparisonNode || !tuple?.checkpoint
      || tuple.pendingWrites?.length || snapshot.values?.comparison) {
    throw new Error('Expected the settled checkpoint immediately before comparison.');
  }
}

async function main(args) {
  const resumable = ['--pause', '--resume'].includes(args[0]);
  if (resumable ? args.length !== 5 : ![2, 3].includes(args.length) || args[0].startsWith('--')) {
    throw new Error('Usage: node shadow.mjs [--pause|--resume <checkpoint>] <reuse plan> <run receipt> [<source provenance>]; v3 requires provenance.');
  }
  // Keep the opt-in diagnostic local even on workstations configured to trace LangChain runs.
  process.env.LANGSMITH_TRACING = 'false';
  process.env.LANGCHAIN_TRACING_V2 = 'false';

  const [planPath, receiptPath, provenancePath] = resumable ? args.slice(2) : args;
  const [plan, receipt, provenance] = await Promise.all([
    readEvidence(planPath, 'component reuse plan'),
    readEvidence(receiptPath, 'component run receipt'),
    provenancePath && readEvidence(provenancePath, 'source provenance')
  ]);
  const { legacy, inputs } = admitEvidence(plan, receipt, provenance, resumable);
  if (legacy) process.stderr.write('LangGraph shadow: unbound legacy evidence, read-only diagnostic.\n');
  const input = { plan: plan.data, receipt: receipt.data };
  const sdk = await import('@langchain/langgraph');
  let result;
  if (resumable) {
    const binding = { inputs, pilotSha256: await pilotFingerprint() };
    result = await replay(sdk, args[0], args[1], input, binding);
  } else {
    result = observation(inputs, receipt.data, await compileGraph(sdk).invoke(input));
  }
  process.stdout.write(`${JSON.stringify(result, null, 2)}\n`);
  if (result.comparison?.status === 'DIFFERENT') process.exitCode = 2;
}

if (process.argv[1] && pathToFileURL(process.argv[1]).href === import.meta.url) {
  main(process.argv.slice(2)).catch(error => {
    process.stderr.write(`LangGraph shadow: ${error.message}\n`);
    process.exitCode = 1;
  });
}
