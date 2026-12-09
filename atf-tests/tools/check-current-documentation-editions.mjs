import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {isDeepStrictEqual} from 'node:util';
import {documentationEditionsPolicy, inspectDocumentationEditions} from './documentation-editions.mjs';
import {assertAncestor, commitId, gitBlob} from './git-snapshot-blobs.mjs';

export function checkCurrentDocumentationEditions(project, englishRef, romanianRef) {
  const englishCommit = commitId(project, englishRef);
  const romanianCommit = commitId(project, romanianRef);
  const readReview = commit => JSON.parse(gitBlob(project, commit, documentationEditionsPolicy.reviewPath));
  const recorded = readReview(englishCommit);
  if (recorded?.schemaVersion !== 2 || !/^[0-9a-f]{40}$/.test(recorded.romanianCommit ?? '')) {
    throw Error('A pinned Romanian documentation commit is required.');
  }
  assertAncestor(project, recorded.romanianCommit, romanianCommit);

  const pinned = inspectDocumentationEditions(project, englishCommit, recorded.romanianCommit);
  const current = recorded.romanianCommit === romanianCommit
    ? pinned : inspectDocumentationEditions(project, englishCommit, romanianCommit);
  const problems = new Set([...pinned.problems, ...current.problems]);
  if (!isDeepStrictEqual(recorded, pinned.review)) problems.add('The English review does not match the pinned pair.');
  if (current.review.romanianSha256 !== pinned.review.romanianSha256) {
    problems.add('The current Romanian documentation differs from the reviewed pair.');
  }
  if (!isDeepStrictEqual(recorded, readReview(romanianCommit))) {
    problems.add('Both current editions must contain the same review record.');
  }
  return {englishCommit, romanianCommit, reviewedRomanianCommit: recorded.romanianCommit, problems: [...problems]};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    if (process.argv.length !== 5) throw Error('Use: node check-current-documentation-editions.mjs <repo> <English ref> <Romanian ref>');
    const result = checkCurrentDocumentationEditions(...process.argv.slice(2));
    console.log(JSON.stringify(result, null, 2));
    if (result.problems.length) process.exitCode = 2;
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
