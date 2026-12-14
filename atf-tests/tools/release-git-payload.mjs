import {gitBlob, readGitBlobs, trackedEntries, artifactCatalogPath, legacyCatalogPath} from './git-snapshot-blobs.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

const manifestName = 'release-validation.json';
const sha256 = /^[a-f0-9]{64}$/;

export function verifyReleaseGitPayload(repository, commit, releasePath, rows, code) {
  if (!Array.isArray(rows) || rows.length === 0) throw Error(code + '_DECLARATION');
  const expected = new Map();
  for (const row of rows) {
    const name = safeRelative(row?.path);
    if (name === manifestName || expected.has(name) || !sha256.test(row.sha256 ?? '')
        || !Number.isSafeInteger(row.bytes) || row.bytes < 0) throw Error(code + '_DECLARATION:' + name);
    expected.set(name, row);
  }

  const tracked = trackedEntries(repository, commit, releasePath);
  const manifestPath = releasePath + manifestName;
  if (!tracked.get(manifestPath)) throw Error(code + '_INVENTORY:' + manifestPath);
  tracked.delete(manifestPath);
  for (const [name, entry] of tracked) {
    if (!entry || !expected.has(name.slice(releasePath.length))) throw Error(code + '_INVENTORY:' + name);
  }
  for (const name of expected.keys()) {
    if (!tracked.has(releasePath + name)) throw Error(code + '_INVENTORY:' + releasePath + name);
  }
  for (const [name, bytes] of readGitBlobs(repository, tracked)) {
    const row = expected.get(name.slice(releasePath.length));
    if (bytes.length !== row.bytes || digest(bytes) !== row.sha256) throw Error(code + '_HASH:' + name);
  }
  return expected;
}

export function verifyPublishedGithubDossiers(project, commit, evidence) {
  for (const file of evidence) {
    let bytes;
    try { bytes = gitBlob(project, commit, file.path); }
    catch { throw Error('GITHUB_PAYLOAD_NOT_SEALED: ' + file.path); }
    if (digest(bytes) !== file.sha256) throw Error('GITHUB_PAYLOAD_NOT_SEALED: ' + file.path);
    if (file.path === artifactCatalogPath || file.path === legacyCatalogPath) continue;

    const releasePath = file.path.slice(0, -manifestName.length);
    const manifest = JSON.parse(bytes);
    verifyReleaseGitPayload(project, commit, releasePath, manifest.integrity?.files, 'GITHUB_GIT_PAYLOAD');
  }
}
