import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {parseArgs} from 'node:util';
import {within} from './release-timing.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

const manifestName = 'release-validation.json';
const indexName = 'compact-report-store.json';
const poolName = 'report-bodies.bin';
const payload = 'payload/';
const checkout = fileURLToPath(new URL('../../', import.meta.url));
const sha256 = /^[a-f0-9]{64}$/;
const bodyStart = Buffer.from('<pre class="json-code atf-observation-body" tabindex="0">');
const bodyEnd = Buffer.from('</pre>');
const utf8 = new TextDecoder('utf-8', {fatal: true, ignoreBOM: true});

function require(condition, code, name = '') {
  if (!condition) throw Error(code + (name ? ':' + name : ''));
}

function canonicalName(value) {
  const name = safeRelative(value);
  for (const part of name.split('/')) {
    require(!/[<>:"|?*\u0000-\u001f]/.test(part) && !/[. ]$/.test(part)
      && !/^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/iu.test(part),
    'COMPACT_PATH', name);
  }
  return name;
}

function samePath(left, right) {
  return path.relative(left, right) === '';
}

async function directDirectory(directory) {
  const root = path.resolve(directory);
  const stat = await fs.lstat(root);
  require(stat.isDirectory() && !stat.isSymbolicLink() && samePath(root, await fs.realpath(root)),
    'COMPACT_DIRECTORY', root);
  return root;
}

async function readDirect(root, name) {
  const file = path.join(root, canonicalName(name));
  const stat = await fs.lstat(file);
  require(stat.isFile() && !stat.isSymbolicLink() && samePath(file, await fs.realpath(file)),
    'COMPACT_FILE', name);
  return fs.readFile(file);
}

async function write(root, name, bytes) {
  const file = path.join(root, canonicalName(name));
  await fs.mkdir(path.dirname(file), {recursive: true});
  await fs.writeFile(file, bytes, {flag: 'wx'});
}

async function requireInventory(root, names) {
  const missing = new Set(names);
  async function visit(prefix) {
    const directory = await directDirectory(path.join(root, prefix));
    const entries = await fs.readdir(directory, {withFileTypes: true});
    for (const entry of entries) {
      const file = canonicalName(prefix + entry.name);
      if (entry.isDirectory()) await visit(file + '/');
      else require(entry.isFile() && !entry.isSymbolicLink() && missing.delete(file), 'COMPACT_UNEXPECTED_FILE', file);
    }
  }
  await visit('');
  require(!missing.size, 'COMPACT_MISSING_FILE', missing.values().next().value);
}

function canonicalInventory(manifest) {
  const rows = JSON.parse(utf8.decode(manifest))?.integrity?.files;
  require(Array.isArray(rows) && rows.length > 0, 'COMPACT_MANIFEST_INVENTORY');
  const files = new Map(), aliases = new Map();
  for (const row of rows) {
    const name = canonicalName(row?.path);
    require(name.toLowerCase() !== manifestName && !files.has(name)
      && Number.isSafeInteger(row?.bytes) && row.bytes >= 0 && sha256.test(row?.sha256 ?? ''),
    'COMPACT_MANIFEST_ROW', name);
    let prefix = '';
    for (const part of name.split('/')) {
      prefix += part;
      const key = prefix.normalize('NFC').toLowerCase(), prior = aliases.get(key);
      require(prior === undefined || prior === prefix, 'COMPACT_PATH_ALIAS', name);
      aliases.set(key, prefix);
      prefix += '/';
    }
    files.set(name, row);
  }
  for (const name of files.keys()) {
    for (let parent = path.posix.dirname(name); parent !== '.'; parent = path.posix.dirname(parent)) {
      require(!files.has(parent), 'COMPACT_PATH_ALIAS', name);
    }
  }
  return [...files.values()].sort((left, right) => left.path < right.path ? -1 : 1);
}

function verified(bytes, expected, code, name) {
  require(bytes.length === expected.bytes && digest(bytes) === expected.sha256, code, name);
  return bytes;
}

function isReport(name) {
  return name.startsWith('reports/') && name.endsWith('.html');
}

function editBodies(bytes, name, replacement) {
  const parts = [];
  let previous = 0;
  let index = 0;
  for (let start = bytes.indexOf(bodyStart); start !== -1; start = bytes.indexOf(bodyStart, previous)) {
    const offset = start + bodyStart.length;
    const end = bytes.indexOf(bodyEnd, offset);
    require(end !== -1, 'COMPACT_BODY_BOUNDARY', name);
    parts.push(bytes.subarray(previous, offset), replacement(bytes.subarray(offset, end), index++));
    previous = end;
  }
  parts.push(bytes.subarray(previous));
  return {bytes: Buffer.concat(parts), slots: index};
}

function isPooledBody(body) {
  // The formatter emits already-escaped plain text. Preserve any other markup as-is.
  return body.length > 0 && !body.includes(0x3c);
}

async function requireFresh(output) {
  const existing = await fs.lstat(output).catch(error => {
    if (error.code === 'ENOENT') return null;
    throw error;
  });
  require(existing === null, 'COMPACT_OUTPUT_EXISTS', output);
}

async function publish(input, output, action) {
  const source = await directDirectory(input);
  const destination = path.resolve(output);
  const parent = await directDirectory(path.dirname(destination));
  require(!within(source, destination) && !within(destination, source)
    && !within(checkout, destination) && !within(destination, checkout), 'COMPACT_OUTPUT_PERIMETER', destination);
  await requireFresh(destination);
  const stage = await directDirectory(await fs.mkdtemp(path.join(parent, '.compact-report-')));
  let published = false;
  try {
    const result = await action(source, stage);
    // No target contents can be overwritten by a second successful publication.
    await requireFresh(destination);
    await fs.rename(stage, destination);
    published = true;
    return {...result, output: destination};
  } finally {
    if (!published) await fs.rm(await directDirectory(stage), {recursive: true, force: true});
  }
}

function receipt(action, index, canonicalFiles) {
  return {
    schemaVersion: 1, kind: 'ATF_COMPACT_REPORT_' + action, status: 'PASS',
    manifestSha256: index.manifestSha256, canonicalFiles,
    reports: index.reports.length,
    references: index.reports.reduce((sum, report) => sum + report.references.filter(Boolean).length, 0),
    uniqueBodies: index.bodies.length, pooledBytes: index.pooledBytes
  };
}

async function inspectStore(root, destination) {
  const manifest = await readDirect(root, manifestName);
  const files = canonicalInventory(manifest);
  await requireInventory(root, [manifestName, indexName, poolName, ...files.map(row => payload + row.path)]);
  const indexBytes = await readDirect(root, indexName);
  const index = JSON.parse(utf8.decode(indexBytes));
  require(indexBytes.equals(Buffer.from(JSON.stringify(index, null, 2) + '\n')), 'COMPACT_INDEX_FORMAT');
  require(index?.schemaVersion === 1 && index.kind === 'ATF_COMPACT_REPORT_STORE'
    && index.manifestSha256 === digest(manifest) && Number.isSafeInteger(index.pooledBytes) && index.pooledBytes >= 0
    && sha256.test(index.poolSha256 ?? '') && Array.isArray(index.bodies) && Array.isArray(index.reports),
  'COMPACT_INDEX');
  const pool = verified(await readDirect(root, poolName), {bytes: index.pooledBytes, sha256: index.poolSha256}, 'COMPACT_POOL');
  const bodies = new Map(), used = new Set();
  let end = 0, previous = '';
  for (const body of index.bodies) {
    require(body && typeof body.sha256 === 'string' && sha256.test(body.sha256) && body.sha256 > previous
      && body.offset === end && Number.isSafeInteger(body.bytes) && body.bytes > 0 && body.bytes <= pool.length - end,
    'COMPACT_BODY_INDEX');
    const blob = pool.subarray(end, end + body.bytes);
    require(isPooledBody(blob) && digest(blob) === body.sha256, 'COMPACT_BODY_HASH', body.sha256);
    bodies.set(body.sha256, blob);
    end += body.bytes;
    previous = body.sha256;
  }
  require(end === pool.length, 'COMPACT_POOL_LAYOUT');
  const reports = files.filter(row => isReport(row.path));
  require(index.reports.length === reports.length, 'COMPACT_REPORT_INVENTORY');
  const templates = new Map();
  for (const [i, expected] of reports.entries()) {
    const report = index.reports[i];
    require(report?.path === expected.path && Array.isArray(report.references)
      && Number.isSafeInteger(report.bytes) && report.bytes >= 0 && sha256.test(report.sha256 ?? ''),
    'COMPACT_REPORT_INDEX', expected.path);
    templates.set(report.path, report);
  }
  for (const expected of files) {
    const physical = await readDirect(root, payload + expected.path);
    const template = templates.get(expected.path);
    let original = physical;
    if (template) {
      verified(physical, template, 'COMPACT_TEMPLATE_HASH', expected.path);
      const restored = editBodies(physical, expected.path, (body, position) => {
        const hash = template.references[position];
        if (hash === null) {
          require(!isPooledBody(body), 'COMPACT_INLINE_BODY', expected.path);
          return body;
        }
        const blob = bodies.get(hash);
        require(body.length === 0 && blob !== undefined, 'COMPACT_BODY_REFERENCE', expected.path);
        used.add(hash);
        return blob;
      });
      require(restored.slots === template.references.length, 'COMPACT_REFERENCE_COUNT', expected.path);
      original = restored.bytes;
    }
    verified(original, expected, 'COMPACT_CANONICAL_HASH', expected.path);
    if (destination) await write(destination, expected.path, original);
  }
  require(used.size === bodies.size, 'COMPACT_ORPHAN_BODY');
  if (destination) {
    await write(destination, manifestName, manifest);
    await requireInventory(destination, [manifestName, ...files.map(row => row.path)]);
    verified(await readDirect(destination, manifestName), {bytes: manifest.length, sha256: index.manifestSha256},
      'COMPACT_RESTORED_HASH', manifestName);
    for (const row of files) verified(await readDirect(destination, row.path), row, 'COMPACT_RESTORED_HASH', row.path);
  }
  return {index, canonicalFiles: files.length};
}

export async function packReportStore(candidate, output) {
  return publish(candidate, output, async (source, stage) => {
    const manifest = await readDirect(source, manifestName);
    const files = canonicalInventory(manifest);
    await requireInventory(source, [manifestName, ...files.map(row => row.path)]);
    const pool = new Map(), reports = [];
    for (const row of files) {
      const original = verified(await readDirect(source, row.path), row, 'COMPACT_SOURCE_HASH', row.path);
      let stored = original;
      if (isReport(row.path)) {
        const references = [];
        stored = editBodies(original, row.path, body => {
          if (!isPooledBody(body)) {
            references.push(null);
            return body;
          }
          const hash = digest(body), existing = pool.get(hash);
          if (existing) require(existing.equals(body), 'COMPACT_BODY_COLLISION');
          else pool.set(hash, Buffer.from(body));
          references.push(hash);
          return Buffer.alloc(0);
        }).bytes;
        reports.push({path: row.path, bytes: stored.length, sha256: digest(stored), references});
      }
      await write(stage, payload + row.path, stored);
    }
    let offset = 0;
    const values = [], bodies = [];
    for (const hash of [...pool.keys()].sort()) {
      const body = pool.get(hash);
      bodies.push({sha256: hash, offset, bytes: body.length});
      values.push(body);
      offset += body.length;
    }
    const pooled = Buffer.concat(values, offset);
    const index = {schemaVersion: 1, kind: 'ATF_COMPACT_REPORT_STORE', manifestSha256: digest(manifest),
      pooledBytes: pooled.length, poolSha256: digest(pooled), bodies, reports};
    await write(stage, manifestName, manifest);
    await write(stage, poolName, pooled);
    await write(stage, indexName, JSON.stringify(index, null, 2) + '\n');
    require(manifest.equals(await readDirect(source, manifestName)), 'COMPACT_SOURCE_MANIFEST_CHANGED');
    await requireInventory(source, [manifestName, ...files.map(row => row.path)]);
    await inspectStore(stage);
    return receipt('PACK', index, files.length);
  });
}

export async function restoreReportStore(store, output) {
  return publish(store, output, async (source, stage) => {
    const {index, canonicalFiles} = await inspectStore(source, stage);
    return receipt('RESTORE', index, canonicalFiles);
  });
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const [action, ...args] = process.argv.slice(2);
    require(action === 'pack' || action === 'restore', 'COMPACT_ACTION', 'pack or restore');
    const input = action === 'pack' ? 'candidate' : 'store';
    const {values, tokens} = parseArgs({args, tokens: true, options: {[input]: {type: 'string'}, output: {type: 'string'}}});
    require(tokens.length === 2 && values[input] && values.output, 'COMPACT_ARGS', '--' + input + ' <path> --output <fresh path>');
    const run = action === 'pack' ? packReportStore : restoreReportStore;
    console.log(JSON.stringify(await run(values[input], values.output)));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
