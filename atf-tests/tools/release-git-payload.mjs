import {isPublishedReportStore, openPublishedReportIndex, publishedReportIndexPath,
  publishedReportPoolPath} from './compact-report-store.mjs';
import {gitBlob, readGitBlobs, trackedEntries, artifactCatalogPath, legacyCatalogPath} from './git-snapshot-blobs.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

const manifestName = 'release-validation.json';
const sha256 = /^[a-f0-9]{64}$/;

export function openReleaseGitPayload(repository, commit, releasePath, rows, code) {
  if (!Array.isArray(rows) || rows.length === 0) throw Error(code + '_DECLARATION');
  const expected = new Map();
  for (const row of rows) {
    const name = safeRelative(row?.path);
    if (name === manifestName || expected.has(name) || !sha256.test(row.sha256 ?? '')
        || !Number.isSafeInteger(row.bytes) || row.bytes < 0) throw Error(code + '_DECLARATION:' + name);
    expected.set(name, row);
  }

  const tracked = new Map([...trackedEntries(repository, commit, releasePath)]
    .map(([name, entry]) => [name.slice(releasePath.length), entry]));
  const inventoryError = name => Error(code + '_INVENTORY:' + releasePath + name);
  const entryOf = name => {
    const entry = tracked.get(name);
    if (!entry) throw inventoryError(name);
    return entry;
  };
  const readPhysical = name => readGitBlobs(repository, [[name, entryOf(name)]]).next().value[1];
  const logicalReader = (storage, physicalName, verify) => {
    function* readMany(names) {
      const entries = Array.from(names, name => {
        if (!expected.has(name)) throw Error(code + '_UNDECLARED:' + name);
        return [name, entryOf(physicalName(name))];
      });
      for (const [name, bytes] of readGitBlobs(repository, entries)) yield [name, verify(name, bytes)];
    }
    return {declared: expected, storage, readMany, read(name) {
      return readMany([name]).next().value[1];
    }};
  };
  if (!tracked.get(manifestName)) throw inventoryError(manifestName);
  if (isPublishedReportStore(tracked.keys())) {
    const store = openPublishedReportIndex(readPhysical(manifestName), readPhysical(publishedReportIndexPath),
      readPhysical(publishedReportPoolPath));
    if (expected.size !== store.declared.size) throw Error(code + '_DECLARATION');
    for (const [name, row] of store.declared) {
      const request = expected.get(name);
      if (!request || request.bytes !== row.bytes || request.sha256 !== row.sha256) {
        throw Error(code + '_DECLARATION:' + name);
      }
    }

    const physical = new Set(store.physicalPaths);
    for (const [name, entry] of tracked) {
      if (!entry || !physical.delete(name)) throw inventoryError(name);
    }
    if (physical.size) throw inventoryError(physical.values().next().value);

    const logicalByPhysical = new Map([...store.data].map(([logical, physical]) => [physical, logical]));
    const payload = [...tracked].filter(([name]) => logicalByPhysical.has(name) || store.locators.has(name));
    for (const [name, bytes] of readGitBlobs(repository, payload)) {
      if (store.locators.has(name)) store.verifyLocator(name, bytes);
      else store.restore(logicalByPhysical.get(name), bytes);
    }
    return logicalReader('COMPACT_REPORTS', name => store.data.get(name), store.restore);
  }

  tracked.delete(manifestName);
  for (const [name, entry] of tracked) {
    if (!entry || !expected.has(name)) throw inventoryError(name);
  }
  for (const name of expected.keys()) {
    if (!tracked.has(name)) throw inventoryError(name);
  }
  const verify = (name, bytes) => {
    const row = expected.get(name);
    if (bytes.length !== row.bytes || digest(bytes) !== row.sha256) throw Error(code + '_HASH:' + releasePath + name);
    return bytes;
  };
  for (const [name, bytes] of readGitBlobs(repository, tracked)) verify(name, bytes);
  return logicalReader('CANONICAL', name => name, verify);
}

export function verifyReleaseGitPayload(repository, commit, releasePath, rows, code) {
  return openReleaseGitPayload(repository, commit, releasePath, rows, code).declared;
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
