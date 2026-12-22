import { execFile } from 'node:child_process';
import { createHash, randomUUID } from 'node:crypto';
import { createReadStream } from 'node:fs';
import { lstat, open, readFile, readdir, realpath, writeFile } from 'node:fs/promises';
import { dirname, isAbsolute, join, relative, sep } from 'node:path';
import { fileURLToPath, pathToFileURL } from 'node:url';
import { sha256Of } from './checkpoint.mjs';

const stageScript = 'release-tools/scripts/Invoke-ReleaseRag.ps1';
const manifestName = 'release-validation.json';
const pilotDirectory = 'release-tools/src/test/resources/langgraph-shadow';
const pilotFiles = ['release-recovery.mjs', 'release-recovery-inputs.mjs', 'release-recovery-supervision.mjs',
  'release-recovery-supervisor.ps1', 'release-recovery-job.cs', 'checkpoint.mjs', 'package-lock.json'];

function command(executable, args, cwd) {
  return new Promise((resolve, reject) => {
    execFile(executable, args, { cwd, windowsHide: true }, (error, stdout, stderr) => {
      if (error && typeof error.code !== 'number') reject(error);
      else resolve({ exitCode: error?.code ?? 0, stdout, stderr });
    });
  });
}

async function hashFile(file) {
  const hash = createHash('sha256');
  for await (const chunk of createReadStream(file)) hash.update(chunk);
  return hash.digest('hex');
}

async function hashInventoryFile(file, buffer) {
  const handle = await open(file, 'r');
  try {
    const hash = createHash('sha256');
    let bytesRead;
    do {
      ({ bytesRead } = await handle.read(buffer, 0, buffer.length, null));
      if (bytesRead) hash.update(buffer.subarray(0, bytesRead));
    } while (bytesRead);
    return hash.digest('hex');
  } finally {
    await handle.close();
  }
}

async function assertAbsentGit(directory) {
  try {
    await lstat(join(directory, '.git'));
    throw new Error('RELEASE_RECOVERY_RUN_INSIDE_CHECKOUT');
  } catch (error) {
    if (error.code !== 'ENOENT') throw error;
  }
}

export async function assertExternalRunRoot(root) {
  for (let directory = root; ; directory = dirname(directory)) {
    await assertAbsentGit(directory);
    if (directory === dirname(directory)) return;
  }
}

function inside(parent, child) {
  const name = relative(parent, child);
  return !name || (!isAbsolute(name) && name !== '..' && !name.startsWith(`..${sep}`));
}

async function inventory(root) {
  const directories = [root];
  const files = [];
  const collect = async (directory) => {
    for (const entry of await readdir(directory, { withFileTypes: true })) {
      const file = join(directory, entry.name);
      const name = relative(root, file).split(sep).join('/');
      const publicSigningPath = /^release-tools\/\.atf-signing(?:\/(?:\.gitignore|README\.md|whist-android-test\.(?:pem|fingerprint)))?$/i;
      if (entry.name === '.git' || name.split('/').some(part => part.toLowerCase() === '.atf-signing') && !publicSigningPath.test(name)
          || /\.(?:jks|keystore|p12|pfx)$/i.test(entry.name)) {
        throw new Error('RELEASE_RECOVERY_INPUT_NOT_A_PUBLIC_SNAPSHOT');
      }
      if (entry.isDirectory()) directories.push(file);
      else if (entry.isFile()) files.push(file);
      else throw new Error('RELEASE_RECOVERY_INDIRECT_INPUT');
    }
  };
  let nextDirectory = 0;
  while (nextDirectory < directories.length) {
    const batch = directories.slice(nextDirectory, nextDirectory + 4);
    nextDirectory += batch.length;
    await Promise.all(batch.map(collect));
  }
  files.sort();
  const rows = new Array(files.length);
  let next = 0;
  const hashEntries = async () => {
    const buffer = Buffer.allocUnsafe(256 * 1024);
    while (next < files.length) {
      const index = next++;
      const file = files[index];
      rows[index] = [relative(root, file).split(sep).join('/'), await hashInventoryFile(file, buffer)];
    }
  };
  await Promise.all(Array.from({ length: Math.min(files.length, 8) }, hashEntries));
  return rows;
}

async function git(project, args) {
  const result = await command('git', ['--no-replace-objects', '-C', project, ...args], project);
  if (result.exitCode !== 0) throw new Error('RELEASE_RECOVERY_PROJECT_GIT');
  return result.stdout.trim();
}

export async function releaseRecoveryInputs(options, onPilotVerified) {
  const [root, project, candidate, source, plan, retention] = await Promise.all([
    options.root, options.project, options.candidate, options.source, options.plan, options.retention
  ].map(value => value ? realpath(value) : undefined));
  await assertExternalRunRoot(root);
  if ([project, candidate, source].some(input => inside(input, root) || inside(root, input))
      || [plan, retention].filter(Boolean).some(input => inside(root, input))) {
    throw new Error('RELEASE_RECOVERY_OUTPUT_BOUNDARY');
  }
  const projectCommit = await git(project, ['rev-parse', '--verify', 'HEAD']);
  const projectRefs = await git(project, ['for-each-ref', '--format=%(refname) %(objectname)',
    'refs/remotes/origin/main', 'refs/remotes/origin/main_RO']);
  if (await git(project, ['status', '--porcelain=v1', '--untracked-files=normal'])) {
    throw new Error('RELEASE_RECOVERY_PROJECT_DIRTY');
  }
  // The evaluator queries origin directly for the reviewed Romanian edition.
  const projectOriginSha256 = sha256Of(await git(project, ['remote', 'get-url', 'origin']));
  const pilot = await Promise.all(pilotFiles.map(async name => {
    const observed = await hashFile(fileURLToPath(new URL(name, import.meta.url)));
    if (observed !== await hashFile(join(project, pilotDirectory, name))) throw new Error('RELEASE_RECOVERY_PILOT_DIFFERS');
    return observed;
  }));
  const maven = options.maven ?? 'mvn';
  const pilotBinding = { project, candidate, source, plan, retention: retention ?? null,
    projectCommit, projectRefs, projectOriginSha256, pilot, nodeVersion: process.version, maven };
  onPilotVerified?.(root, pilotBinding);
  const planInCandidate = inside(candidate, plan);
  const [candidateFiles, sourceFiles, externalPlanSha256, retentionSha256, launcherSha256, mavenSha256] = await Promise.all([
    inventory(candidate), inventory(source), planInCandidate ? null : hashFile(plan),
    retention ? hashFile(retention) : null, hashFile(join(project, stageScript)),
    isAbsolute(maven) ? hashFile(maven) : null
  ]);
  const candidateDigests = new Map(candidateFiles);
  const manifestSha256 = candidateDigests.get(manifestName);
  const planSha256 = planInCandidate ? candidateDigests.get(relative(candidate, plan).split(sep).join('/')) : externalPlanSha256;
  if (!manifestSha256 || !planSha256) throw new Error('RELEASE_RECOVERY_INVENTORY_MEMBER');
  const candidateSha256 = sha256Of(JSON.stringify(candidateFiles));
  const sourceSha256 = sha256Of(JSON.stringify(sourceFiles));
  const binding = { ...pilotBinding, candidateSha256, sourceSha256, manifestSha256, planSha256,
    retentionSha256, launcherSha256, mavenSha256 };
  return { ...binding, root, binding, verdict: join(root, 'verdict.json') };
}

function jsonResponse(stdout) {
  const line = stdout.replace(/\u001b\[[0-9;]*m/g, '').split(/\r?\n/).reverse()
    .find(value => value.trim().startsWith('{'));
  if (!line) throw new Error('RELEASE_RECOVERY_COMMAND_RECEIPT_MISSING');
  return JSON.parse(line);
}

export async function runReleaseStage(inputs, stage) {
  const args = ['-NoProfile', '-NonInteractive', '-File', join(inputs.project, stageScript),
    '-ProjectRoot', inputs.project, '-CandidateDirectory', inputs.candidate, '-SourceDirectory', inputs.source,
    '-PlanFile', inputs.plan, '-VerdictFile', inputs.verdict, '-Maven', inputs.maven, '-Stage', stage];
  if (inputs.retention) args.push('-GithubRetentionFile', inputs.retention);
  const { exitCode, stdout, stderr } = await command('pwsh', args, inputs.root);
  const log = `${stage}-${randomUUID()}.log`;
  const logBytes = `${stdout}\n${stderr}`;
  await writeFile(join(inputs.root, log), logBytes, { flag: 'wx' });
  if (exitCode !== 0 && (stage !== 'evaluate' || exitCode !== 2)) {
    throw new Error(`RELEASE_RECOVERY_COMMAND_FAILED:${stage}:${exitCode}:${log}`);
  }
  const response = jsonResponse(stdout);
  const outcome = { exitCode, log, logSha256: sha256Of(logBytes) };
  if (stage === 'admit-evidence') {
    if (response.status !== 'PASS' || response.manifestSha256 !== inputs.manifestSha256) {
      throw new Error('RELEASE_RECOVERY_EVIDENCE_RECEIPT_MISMATCH');
    }
    return { ...outcome, manifestSha256: response.manifestSha256, filesVerified: response.filesVerified };
  }
  const bytes = await readFile(inputs.verdict);
  const report = JSON.parse(bytes);
  const verdictSha256 = sha256Of(bytes);
  if (report.candidateManifestSha256 !== inputs.manifestSha256 || report.planSha256 !== inputs.planSha256
      || report.verdict !== response.verdict || report.lifecycleEffect !== 'NONE') {
    throw new Error('RELEASE_RECOVERY_VERDICT_RECEIPT_MISMATCH');
  }
  if (stage === 'evaluate' && exitCode !== (report.verdict === 'BLOCKED' ? 2 : 0)) {
    throw new Error('RELEASE_RECOVERY_EVALUATOR_EXIT_MISMATCH');
  }
  if (stage === 'verify-verdict' && (response.status !== 'PASS' || response.verdictSha256 !== verdictSha256
      || response.humanReviewRequired !== true || response.mayPromote !== false || response.maySign !== false
      || response.mayPublish !== false)) {
    throw new Error('RELEASE_RECOVERY_JAVA_VERDICT_RECEIPT_MISMATCH');
  }
  return { ...outcome, exitCode: report.verdict === 'BLOCKED' ? 2 : 0, verdict: report.verdict, verdictSha256 };
}

export async function verifyReleaseStageReceipt(inputs, stage, outcome) {
  if (typeof outcome.log !== 'string' || !/^[a-z-]+-[a-f0-9-]{36}\.log$/.test(outcome.log)
      || await hashFile(join(inputs.root, outcome.log)) !== outcome.logSha256) {
    throw new Error('RELEASE_RECOVERY_COMMAND_LOG_CHANGED');
  }
  if (stage === 'admit-evidence') {
    if (outcome.manifestSha256 !== inputs.manifestSha256 || !Number.isSafeInteger(outcome.filesVerified)
        || outcome.filesVerified < 1) throw new Error('RELEASE_RECOVERY_EVIDENCE_RECEIPT_MISMATCH');
    return;
  }
  if (!(await lstat(inputs.verdict)).isFile()) throw new Error('RELEASE_RECOVERY_VERDICT_CHANGED');
  const bytes = await readFile(inputs.verdict);
  if (sha256Of(bytes) !== outcome.verdictSha256) throw new Error('RELEASE_RECOVERY_VERDICT_CHANGED');
  const report = JSON.parse(bytes);
  if (report.verdict !== outcome.verdict || report.candidateManifestSha256 !== inputs.manifestSha256
      || report.planSha256 !== inputs.planSha256) throw new Error('RELEASE_RECOVERY_VERDICT_RECEIPT_MISMATCH');
  if (report.verdict === 'READY_FOR_HUMAN_REVIEW' && report.checks.some(check => check.code === 'GITHUB_RETENTION')) {
    const { evidenceFreshness, observationDeadline } = await import(pathToFileURL(
      join(inputs.project, 'atf-tests/tools/release-evidence-freshness.mjs')).href);
    const observation = JSON.parse(await readFile(inputs.retention, 'utf8'));
    observationDeadline(observation.observedAtUtc, evidenceFreshness.githubRetentionMaxAgeSeconds, 'RELEASE_RECOVERY_RETENTION');
  }
}
