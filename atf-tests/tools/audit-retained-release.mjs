import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {parseArgs} from 'node:util';
import {androidExecutionProfile, e2ePaths, scenarioFor} from './android-e2e-contract.mjs';
import {readE2eEvidence} from './android-e2e-evidence.mjs';
import {verifyNativeSourceDocument} from './android-e2e-provenance.mjs';
import {assertAncestor, catalogPrefix, commitId, gitBlob, gitCatalogPath} from './git-snapshot-blobs.mjs';
import {catalogVersions} from './github-release-retention.mjs';
import {verifyInvocationBodyStore} from './invocation-body-store.mjs';
import {openReleaseGitPayload} from './release-git-payload.mjs';
import {digest} from './source-input-identity.mjs';

export async function auditRetainedRelease({repository, reference, version, flow}) {
  const retainedCommit = commitId(repository, reference);
  const catalogPath = gitCatalogPath(repository, retainedCommit);
  const catalog = catalogVersions(JSON.parse(gitBlob(repository, retainedCommit, catalogPath)));
  const selected = version ?? catalog[0];
  if (!catalog.includes(selected)) throw Error('RETAINED_RELEASE_NOT_IN_CATALOG:' + selected);

  const root = catalogPrefix(catalogPath) + selected + '/';
  const manifestBytes = gitBlob(repository, retainedCommit, root + 'release-validation.json');
  const manifest = JSON.parse(manifestBytes);
  const release = manifest.release;
  if (release?.versionName !== selected || release.artifactKind !== 'apk' || manifest.publication?.state !== 'PUBLISHED') {
    throw Error('RETAINED_RELEASE_IDENTITY:' + selected);
  }
  const tag = 'refs/tags/v' + selected;
  const sourceCommit = commitId(repository, tag);
  if (sourceCommit !== manifest.source?.sourceCommit) throw Error('RETAINED_RELEASE_TAG:' + tag);
  assertAncestor(repository, sourceCommit, retainedCommit);

  const payload = openReleaseGitPayload(repository, retainedCommit, root, manifest.integrity?.files, 'RETAINED_RELEASE_PAYLOAD');
  const {declared} = payload;
  const apk = declared.get(release.apkRelativePath);
  if (!apk || apk.sha256 !== release.apkSha256 || apk.bytes !== release.apkBytes) throw Error('RETAINED_RELEASE_APK');
  const read = relative => {
    if (!declared.has(relative)) throw Error('RETAINED_RELEASE_UNDECLARED:' + relative);
    const bytes = payload.read(relative);
    return {bytes, sha256: digest(bytes)};
  };
  const readDocument = relative => {
    const file = read(relative);
    return {...file, value: JSON.parse(file.bytes)};
  };
  verifyNativeSourceDocument(manifest, readDocument(manifest.source.inputManifest));
  const invocationStore = await verifyInvocationBodyStore({
    files: declared.keys(), read: payload.read, readMany: payload.readMany
  });

  const e2e = manifest.qualification?.e2e;
  const groups = e2e?.status === 'PASS' ? e2e.groups : [];
  if (!Array.isArray(groups)) throw Error('RETAINED_RELEASE_E2E_GROUPS');
  const result = {status: 'PASS', scope: 'RETAINED_EVIDENCE_ONLY', version: selected, retainedCommit, sourceCommit,
    manifestSha256: digest(manifestBytes), verifiedFiles: declared.size, apk, androidFlows: groups};
  if (invocationStore) result.invocationStore = invocationStore;
  if (flow === undefined) return result;
  if (!groups.includes(flow)) throw Error('RETAINED_RELEASE_UNKNOWN_FLOW:' + flow);
  const profile = e2e.executionProfile;
  const scenario = profile
    ? scenarioFor(flow, androidExecutionProfile(profile.api, profile.displayProfile, profile.responsiveProfiles)) : undefined;
  const checked = await readE2eEvidence({manifest, name: flow, declared, readDocument, scenario,
    readReport: relative => {
      const file = read(relative);
      return {...file, text: file.bytes.toString('utf8')};
    }});
  const paths = e2ePaths(flow);
  const receipt = checked.documents.get(paths.executionReceipt).value;
  return {...result, flow: {name: flow, selector: scenario?.selection ?? null, scenario,
    executionSourceCommit: receipt.sourceCommit, verdict: receipt.status, tests: receipt.tests,
    evidence: [...checked.documents].map(([relative, file]) => ({path: root + relative, sha256: file.sha256}))}};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const {values} = parseArgs({options: {
      repo: {type: 'string', default: '.'},
      ref: {type: 'string', default: 'refs/remotes/origin/main'},
      version: {type: 'string'},
      flow: {type: 'string'}
    }});
    const result = await auditRetainedRelease({repository: values.repo, reference: values.ref, version: values.version,
      flow: values.flow});
    console.log(JSON.stringify(result, null, 2));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
