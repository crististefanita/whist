import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {parseArgs} from 'node:util';
import {regularFile, strictJson} from './evaluate-release-rag.mjs';
import {componentInputMap, digest, safeRelative} from './source-input-identity.mjs';

const defaultReceipt = fileURLToPath(new URL(
  '../../artifacts/qualification/whist-web-acceptance/evidence/desktop-normal-contrast.json', import.meta.url));
const memberName = /^[a-z0-9][a-z0-9._-]*\.(?:json|png)$/;
const runName = /^[a-z0-9][a-z0-9_-]*$/;
const pngSignature = '89504e470d0a1a0a';

function runFile(entry, extension, invalid) {
  if (typeof entry?.file !== 'string' || !memberName.test(entry.file) || !entry.file.endsWith(extension)
      || !Number.isSafeInteger(entry.bytes) || entry.bytes <= 0) throw Error(invalid);
  return {path: entry.file, bytes: entry.bytes, sha256: entry.sha256};
}

function scenarioMember(scenario) {
  // Earlier receipts store the scenario beside the run folders. The trump receipt stores it inside the run.
  if (scenario?.path === 'scenario.json' && scenario.file === undefined && scenario.bytes === undefined) {
    return {path: scenario.path, sha256: scenario.sha256, archiveRoot: true, context: {role: 'scenario'}};
  }
  if (scenario?.file === 'scenario.json' && scenario.path === undefined) {
    return {...runFile(scenario, '.json', 'INVALID_ARCHIVE_SCENARIO'), context: {role: 'scenario'}};
  }
  throw Error('INVALID_ARCHIVE_SCENARIO');
}

function caseMembers(testCase, scoped) {
  const {captures} = testCase ?? {};
  if (!Array.isArray(captures) || !captures.length) throw Error('MISSING_ARCHIVE_CAPTURES');
  const {language, kind} = testCase;
  if (scoped && (typeof language !== 'string' || !language
      || (kind !== undefined && (typeof kind !== 'string' || !kind)))) throw Error('INVALID_ARCHIVE_CASE');
  const caseId = kind ? language + '/' + kind : language;
  const members = captures.flatMap(({phase, png, observation}) => {
    if (scoped && (typeof phase !== 'string' || !phase)) throw Error('INVALID_ARCHIVE_PHASE');
    return [['png', png, '.png'], ['observation', observation, '.json']].map(([role, entry, extension]) => ({
      ...runFile(entry, extension, 'INVALID_ARCHIVE_CAPTURE'),
      ...(scoped && {context: {case: caseId, phase, role}})
    }));
  });
  if (scoped) members.push({
    ...runFile(testCase.engine, '.json', 'INVALID_ARCHIVE_ENGINE'),
    context: {case: caseId, role: 'engine'}
  });
  return members;
}

function archiveMembers(receipt) {
  const contrast = receipt.feedback === 'WEB-16';
  const scoped = !contrast && receipt.status === 'PASS_SCOPED' && typeof receipt.criterion === 'string'
    && receipt.criterion.length > 0;
  const {archive, browser, pixelAudit, scenario} = receipt.raw ?? {};
  if ((!contrast && !scoped) || archive?.kind !== 'retained-local-workspace'
      || typeof archive.runId !== 'string' || !runName.test(archive.runId) || !Array.isArray(receipt.cases)
      || !receipt.cases.length) throw Error(scoped ? 'INVALID_WEB_ARCHIVE_RECEIPT' : 'INVALID_CONTRAST_ARCHIVE_RECEIPT');
  if (scoped && !/^[0-9a-f]{40}$/.test(receipt.sourceCommit ?? '')) throw Error('INVALID_ARCHIVE_SOURCE_COMMIT');

  const reports = [[browser, 'result.json', 'browser'], [pixelAudit, 'pixel-audit.json', 'pixelAudit']]
    .map(([report, name, role]) => {
      if (safeRelative(report?.path) !== archive.runId + '/' + name) throw Error('UNEXPECTED_RUN_REPORT:' + name);
      return {path: name, sha256: report.sha256, ...(scoped && {context: {role}})};
    });
  const members = [...reports, ...receipt.cases.flatMap(testCase => caseMembers(testCase, scoped))];
  if (scoped) members.push(scenarioMember(scenario));
  if (componentInputMap(members).size !== archive.originals) throw Error('ARCHIVE_COUNT_MISMATCH');
  return members;
}

async function verifyMember(runDirectory, member, viewport) {
  const file = member.path;
  const result = {file, ...(member.context && {context: member.context})};
  const directory = member.archiveRoot ? path.dirname(runDirectory) : runDirectory;
  let bytes;
  try {
    bytes = await fs.readFile(await regularFile(directory, file));
  } catch (error) {
    return {...result, status: 'UNAVAILABLE', reason: error.code ?? error.message};
  }

  const sha256 = digest(bytes);
  if (sha256 !== member.sha256) return {...result, status: 'HASH_MISMATCH', expectedSha256: member.sha256, sha256};
  if (member.bytes !== undefined && member.bytes !== bytes.length) {
    return {...result, status: 'SIZE_MISMATCH', expectedBytes: member.bytes, bytes: bytes.length};
  }

  let dimensions;
  if (file.endsWith('.png')) {
    if (bytes.length < 33 || bytes.subarray(0, 8).toString('hex') !== pngSignature
        || bytes.readUInt32BE(8) !== 13 || bytes.toString('ascii', 12, 16) !== 'IHDR') {
      return {...result, status: 'INVALID_PNG'};
    }
    dimensions = [bytes.readUInt32BE(16), bytes.readUInt32BE(20)];
    if (dimensions.some((value, index) => value !== viewport[index])) {
      return {...result, status: 'PNG_DIMENSIONS_MISMATCH', expectedDimensions: viewport, dimensions};
    }
  }
  return {...result, status: 'PASS', sha256, bytes: bytes.length,
    ...(member.bytes === undefined ? {} : {declaredBytes: member.bytes}), ...(dimensions && {dimensions})};
}

export async function auditWebArchive(receiptFile, archiveOverride) {
  const {value: receipt, sha256: receiptSha256} = await strictJson(receiptFile);
  const members = archiveMembers(receipt);
  const viewport = receipt.scope?.viewportPx;
  if (!Array.isArray(viewport) || viewport.length !== 2 || !viewport.every(size => Number.isSafeInteger(size) && size > 0)) {
    throw Error('INVALID_ARCHIVE_VIEWPORT');
  }
  const {root, runId} = receipt.raw.archive;
  if (archiveOverride === undefined && (typeof root !== 'string' || !path.isAbsolute(root))) {
    throw Error('ARCHIVE_ROOT_REQUIRED: pass --archive-root with the authorized run directory');
  }
  const runDirectory = await fs.realpath(archiveOverride ?? path.join(root, runId));
  const results = [];
  for (const member of members) results.push(await verifyMember(runDirectory, member, viewport));
  const accepted = results.filter(result => result.status === 'PASS');
  return {
    status: accepted.length === members.length ? 'PASS' : 'FAIL',
    receiptSha256,
    sourceCommit: receipt.sourceCommit,
    measurementStatus: receipt.status,
    archive: {runId, directory: runDirectory},
    expectedOriginals: members.length,
    verifiedOriginals: accepted.length,
    verifiedDeclaredSizes: accepted.filter(row => row.declaredBytes !== undefined).length,
    verifiedPngDimensions: accepted.filter(row => row.dimensions).length,
    results
  };
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const {values} = parseArgs({options: {receipt: {type: 'string'}, 'archive-root': {type: 'string'}}});
    const result = await auditWebArchive(path.resolve(values.receipt ?? defaultReceipt), values['archive-root']);
    process.exitCode = result.status === 'PASS' ? 0 : 1;
    console.log(JSON.stringify(result, null, 2));
  } catch (error) {
    process.exitCode = 1;
    console.log(JSON.stringify({status: 'FAIL', reason: error.message}, null, 2));
  }
}
