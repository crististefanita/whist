import {readFileSync} from 'node:fs';
import {createHash} from 'node:crypto';
import {fileURLToPath} from 'node:url';

export const atfOwnershipPath = 'config/atf-component-collections.json';
const bytes = readFileSync(fileURLToPath(new URL('../../config/atf-component-collections.json', import.meta.url)));
const catalog = JSON.parse(bytes);
const lf = bytes.toString('utf8').replaceAll('\r\n', '\n');
const checkoutHashes = new Set([lf, lf.replaceAll('\n', '\r\n')]
  .map(text => createHash('sha256').update(text).digest('hex')));
if (catalog.schemaVersion !== 1 || !Array.isArray(catalog.collections) || !catalog.collections.length
    || catalog.collections.some(row => row.module !== 'atf-tests' || !/^atf-tests(?:-[a-z]+)?$/.test(row.group)
      || !row.suite || !Array.isArray(row.classes) || !row.classes.length)
    || new Set(catalog.collections.map(row => row.group)).size !== catalog.collections.length
    || new Set(catalog.collections.flatMap(row => row.classes)).size !== catalog.collections.flatMap(row => row.classes).length
    || catalog.collections.filter(row => row.releaseSnapshot).map(row => row.group).join() !== 'atf-tests-documentation') {
  throw Error('INVALID_ATF_COMPONENT_OWNERSHIP');
}
export const atfCollections = catalog.collections;
export const atfGroups = atfCollections.map(row => row.group);
export const hasAtfCollections = inputs => inputs.has(atfOwnershipPath);
export const atfComponentGroups = inputs => hasAtfCollections(inputs) ? [...atfGroups] : ['atf-tests'];
export const releaseSnapshotRequired = (group, inputs) => hasAtfCollections(inputs)
    ? atfCollections.some(row => row.group === group && row.releaseSnapshot) : group === 'atf-tests';

export function atfOwnershipCompatible(candidate, previous) {
  const candidateHash = candidate.get(atfOwnershipPath), previousHash = previous.get(atfOwnershipPath);
  // Recognize only the two Git checkout forms of these exact catalog bytes.
  // Source and receipt admission still compare the original file hashes.
  return candidateHash === undefined && previousHash === undefined
    || checkoutHashes.has(candidateHash) && checkoutHashes.has(previousHash);
}
