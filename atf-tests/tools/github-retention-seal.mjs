import {isDeepStrictEqual} from 'node:util';
import {loadGithubRetentionCatalog} from './evaluate-release-rag.mjs';
import {commitId} from './git-snapshot-blobs.mjs';
import {verifyPublishedGithubDossiers} from './release-git-payload.mjs';

async function publishedCatalog(project) {
  const expected = await loadGithubRetentionCatalog(project);
  let publishedCommit;
  try { publishedCommit = commitId(project, 'refs/remotes/origin/main'); }
  catch { throw Error('GITHUB_SEAL_PUBLISHED_REF_REQUIRED: fetch origin/main before collection'); }
  return {...expected, publishedCommit};
}

export async function sealGithubRetentionCatalog(project) {
  const sealed = await publishedCatalog(project);
  verifyPublishedGithubDossiers(project, sealed.publishedCommit, sealed.evidence);
  return sealed;
}

export async function assertGithubRetentionSeal(project, sealed) {
  let current;
  // An unchanged commit and manifest digest identify the Git payload already verified before collection.
  try { current = await publishedCatalog(project); }
  catch (error) { throw Error('GITHUB_SEAL_CHANGED: ' + error.message); }
  if (!isDeepStrictEqual(current, sealed)) throw Error('GITHUB_SEAL_CHANGED: catalog, manifests or published commit changed');
}
