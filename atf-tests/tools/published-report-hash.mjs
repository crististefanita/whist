import {fileURLToPath} from 'node:url';
import path from 'node:path';
import {isPublishedReportStore} from './compact-report-store.mjs';
import {commitId, gitBlob, trackedEntries} from './git-snapshot-blobs.mjs';
import {openReleaseGitPayload} from './release-git-payload.mjs';
import {publishedVersionPattern, releaseVersionPattern} from './release-version.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

export function publishedReportHash(repository, ref, prefix, report) {
  const name = safeRelative(report);
  const match = /^(?:artifacts|release)\/([^/]+)\/$/.exec(prefix);
  if (!match || !releaseVersionPattern.test(match[1]) || !name.startsWith('reports/')
      || !name.endsWith('.html')) throw Error('PUBLISHED_REPORT_PATH');
  const commit = commitId(repository, ref);
  const entries = trackedEntries(repository, commit, prefix);
  if (!isPublishedReportStore([...entries.keys()].map(file => file.slice(prefix.length)))) {
    const file = prefix + name;
    if (!entries.get(file)) throw Error('PUBLISHED_REPORT_BLOB:' + file);
    return digest(gitBlob(repository, commit, file));
  }
  if (!publishedVersionPattern.test(match[1])) throw Error('PUBLISHED_REPORT_PATH');
  const bytes = gitBlob(repository, commit, prefix + 'release-validation.json');
  const manifest = JSON.parse(bytes);
  const payload = openReleaseGitPayload(repository, commit, prefix, manifest.integrity?.files, 'PUBLISHED_REPORT');
  return digest(payload.read(name));
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    if (process.argv.length !== 6) throw Error('Use <repository> <ref> <release-prefix> <logical-report>');
    console.log(publishedReportHash(...process.argv.slice(2)));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
