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

function archiveMembers(receipt) {
  const {archive, browser, pixelAudit} = receipt.raw ?? {};
  if (receipt.feedback !== 'WEB-16' || archive?.kind !== 'retained-local-workspace'
      || typeof archive.runId !== 'string' || !runName.test(archive.runId) || !Array.isArray(receipt.cases)
      || !receipt.cases.length) throw Error('INVALID_CONTRAST_ARCHIVE_RECEIPT');

  const reports = [[browser, 'result.json'], [pixelAudit, 'pixel-audit.json']].map(([report, name]) => {
    if (safeRelative(report?.path) !== archive.runId + '/' + name) throw Error('UNEXPECTED_RUN_REPORT:' + name);
    return {path: name, sha256: report.sha256};
  });
  const captures = receipt.cases.flatMap(({captures}) => {
    if (!Array.isArray(captures) || !captures.length) throw Error('MISSING_ARCHIVE_CAPTURES');
    return captures.flatMap(({png, observation}) => [[png, '.png'], [observation, '.json']].map(([entry, extension]) => {
      if (!memberName.test(entry?.file ?? '') || !entry.file.endsWith(extension)
          || !Number.isSafeInteger(entry.bytes) || entry.bytes <= 0) throw Error('INVALID_ARCHIVE_CAPTURE');
      return {path: entry.file, bytes: entry.bytes, sha256: entry.sha256};
    }));
  });
  const members = [...reports, ...captures];
  if (componentInputMap(members).size !== archive.originals) throw Error('ARCHIVE_COUNT_MISMATCH');
  return members;
}

async function verifyMember(runDirectory, member, viewport) {
  const file = member.path;
  let bytes;
  try {
    bytes = await fs.readFile(await regularFile(runDirectory, file));
  } catch (error) {
    return {file, status: 'UNAVAILABLE', reason: error.code ?? error.message};
  }

  const sha256 = digest(bytes);
  if (sha256 !== member.sha256) return {file, status: 'HASH_MISMATCH', expectedSha256: member.sha256, sha256};
  if (member.bytes !== undefined && member.bytes !== bytes.length) {
    return {file, status: 'SIZE_MISMATCH', expectedBytes: member.bytes, bytes: bytes.length};
  }

  let dimensions;
  if (file.endsWith('.png')) {
    if (bytes.length < 24 || bytes.subarray(0, 8).toString('hex') !== pngSignature) return {file, status: 'INVALID_PNG'};
    dimensions = [bytes.readUInt32BE(16), bytes.readUInt32BE(20)];
    if (dimensions.some((value, index) => value !== viewport[index])) {
      return {file, status: 'PNG_DIMENSIONS_MISMATCH', expectedDimensions: viewport, dimensions};
    }
  }
  return {file, status: 'PASS', sha256, bytes: bytes.length,
    ...(member.bytes === undefined ? {} : {declaredBytes: member.bytes}), ...(dimensions && {dimensions})};
}

async function audit(receiptFile, archiveOverride) {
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

try {
  const {values} = parseArgs({options: {receipt: {type: 'string'}, 'archive-root': {type: 'string'}}});
  const result = await audit(path.resolve(values.receipt ?? defaultReceipt), values['archive-root']);
  process.exitCode = result.status === 'PASS' ? 0 : 1;
  console.log(JSON.stringify(result, null, 2));
} catch (error) {
  process.exitCode = 1;
  console.log(JSON.stringify({status: 'FAIL', reason: error.message}, null, 2));
}
