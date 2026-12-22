import { createHash } from 'node:crypto';
import { lstat, link, mkdtemp, open, readFile, realpath, rmdir, unlink } from 'node:fs/promises';
import { basename, dirname, join, resolve } from 'node:path';
import { isDeepStrictEqual } from 'node:util';

const schemaVersion = 1;
const kind = 'WHIST_LANGGRAPH_SHADOW_CHECKPOINT';
const sha256Pattern = /^[a-f0-9]{64}$/;
const uuidPattern = /^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/;

export const sha256Of = bytes => createHash('sha256').update(bytes).digest('hex');

export function bindProvenance(receipt, provenance) {
    const observed = provenance.data;
    if (observed?.schemaVersion !== 2 || observed.kind !== 'live-source-components'
        || !sha256Pattern.test(observed.releaseFingerprint ?? '')
        || receipt.provenanceReceiptSha256 !== provenance.sha256
        || receipt.sourceFingerprint !== observed.sourceFingerprint
        || receipt.releaseFingerprint !== observed.releaseFingerprint
        || !isDeepStrictEqual(receipt.qualificationContext, observed.qualificationContext)) {
        throw new Error('The run receipt does not bind this source provenance.');
    }
}

export function bindReuseAttempt(plan, receipt, provenance) {
    const attempt = plan.data?.attempt;
    if (plan.data?.schemaVersion !== 3 || typeof attempt?.id !== 'string' || !uuidPattern.test(attempt.id)
        || typeof attempt.provenanceSha256 !== 'string' || !sha256Pattern.test(attempt.provenanceSha256)
        || !provenance || provenance.data?.componentReuseAttempt !== attempt.id) {
        throw new Error('Expected the same complete component reuse attempt in the plan and source provenance.');
    }
    bindProvenance(receipt.data, provenance);
    if (attempt.provenanceSha256 !== provenance.sha256) {
        throw new Error('The component reuse plan does not bind these source provenance bytes.');
    }
    if (receipt.data.componentReusePlanSha256 !== plan.sha256) {
        throw new Error('The run receipt does not bind these component reuse plan bytes.');
    }
    return attempt.id;
}

async function exists(path) {
    try {
        await lstat(path);
        return true;
    } catch (error) {
        if (error.code !== 'ENOENT') throw error;
        return false;
    }
}

async function checkpointPath(path) {
    const absolute = resolve(path);
    const parent = await realpath(dirname(absolute));
    for (let directory = parent; ; directory = dirname(directory)) {
        if (await exists(join(directory, '.git'))) {
            throw new Error('The shadow checkpoint must be outside any Git checkout.');
        }
        if (dirname(directory) === directory) break;
    }
    return join(parent, basename(absolute));
}

export async function publishCheckpoint(path, binding, tuple) {
    const file = await checkpointPath(path);
    const payload = JSON.stringify({ binding, tuple });
    const envelope = JSON.stringify({ schemaVersion, kind, payload, payloadSha256: sha256Of(payload) });
    const staging = await mkdtemp(join(dirname(file), '.langgraph-checkpoint-'));
    const stagedFile = join(staging, 'checkpoint.json');
    try {
        const handle = await open(stagedFile, 'wx', 0o600);
        try {
            await handle.writeFile(`${envelope}\n`, 'utf8');
            await handle.sync();
        } finally {
            await handle.close();
        }
        // A same-volume hard link publishes complete bytes and refuses to replace an existing path.
        await link(stagedFile, file);
    } finally {
        if (await exists(stagedFile)) await unlink(stagedFile);
        await rmdir(staging);
    }
}

export async function readCheckpoint(path, expectedBinding) {
    return (await readCheckpointIdentity(path, expectedBinding)).tuple;
}

export async function readCheckpointEnvelope(path) {
    const file = await checkpointPath(path);
    if (!(await lstat(file)).isFile()) throw new Error('Expected a regular shadow checkpoint file.');
    let bytes;
    let payload;
    try {
        bytes = await readFile(file);
        const envelope = JSON.parse(bytes.toString('utf8'));
        if (envelope?.schemaVersion !== schemaVersion || envelope.kind !== kind
            || typeof envelope.payload !== 'string' || sha256Of(envelope.payload) !== envelope.payloadSha256) {
            throw new Error('Unexpected shadow checkpoint schema or checksum.');
        }
        payload = JSON.parse(envelope.payload);
    } catch (error) {
        throw new Error('Invalid shadow checkpoint.', { cause: error });
    }
    return { binding: payload?.binding, tuple: payload?.tuple, sha256: sha256Of(bytes) };
}

export async function readCheckpointIdentity(path, expectedBinding) {
    const { binding, tuple, sha256 } = await readCheckpointEnvelope(path);
    if (!isDeepStrictEqual(binding, expectedBinding)) {
        throw new Error('The shadow checkpoint belongs to different inputs or pilot code.');
    }
    return { tuple, sha256 };
}
