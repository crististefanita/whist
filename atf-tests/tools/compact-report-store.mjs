import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {parseArgs} from 'node:util';
import {brotliCompressSync, brotliDecompressSync, constants as zlib} from 'node:zlib';
import {within} from './release-timing.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

const manifestName = 'release-validation.json';
const indexName = 'compact-report-store.json';
const poolName = 'report-bodies.bin';
const payload = 'payload/';
const publishedRoot = 'reports/compact/';
const templateRoot = publishedRoot + 'templates/';
export const publishedReportIndexPath = publishedRoot + indexName;
export const publishedReportPoolPath = publishedRoot + poolName;
const scratchLayout = {indexPath: indexName, poolPath: poolName, kind: 'ATF_COMPACT_REPORT_STORE'};
const publishedLayout = {indexPath: publishedReportIndexPath, poolPath: publishedReportPoolPath,
  kind: 'ATF_PUBLISHED_COMPACT_REPORT_STORE', published: true};
const checkout = fileURLToPath(new URL('../../', import.meta.url));
const sha256 = /^[a-f0-9]{64}$/;
const bodyStart = Buffer.from('<pre class="json-code atf-observation-body" tabindex="0">');
const bodyEnd = Buffer.from('</pre>');
const componentRoot = 'reports/component/';
const assetTags = new Map([
  ['spark-style', '<style data-atf-inline="spark-style.css">'],
  ['font-awesome', '<style data-atf-inline="font-awesome.min.css">'],
  ['report-theme', '<style id="atf-report-theme">'],
  ['json-tree', '<script data-atf-inline="jsontree.js">'],
  ['report-behaviour', '<script id="atf-report-behaviour" type="text/javascript">'],
  ['spark-script', '<script data-atf-inline="spark-script.js">']
].map(([role, start]) => [role, {start: Buffer.from(start),
  end: Buffer.from(start.startsWith('<style') ? '</style>' : '</script>')}]));
const brotli = {params: {[zlib.BROTLI_PARAM_QUALITY]: 4}};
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

export function isPublishedReportStore(names) {
  for (const name of names) {
    const folded = name.toLowerCase();
    if (folded === publishedRoot.slice(0, -1) || folded.startsWith(publishedRoot)) return true;
  }
  return false;
}

function requirePublishedPaths(names) {
  for (const name of names) {
    const root = name.split('/', 1)[0];
    require(root.toLowerCase() !== 'reports' || (root === 'reports' && name !== root),
      'COMPACT_RESERVED_PATH', name);
    require(!isPublishedReportStore([name]), 'COMPACT_RESERVED_PATH', name);
  }
}

function hasFields(value, fields) {
  const keys = Object.keys(value);
  return keys.length === fields.length && fields.every(field => Object.hasOwn(value, field));
}

function locator(name) {
  const link = path.posix.relative(path.posix.dirname(name), publishedReportIndexPath);
  return Buffer.from([
    '<!doctype html>',
    '<html lang="en">',
    '<meta charset="utf-8">',
    '<title>Compact qualification report</title>',
    '<h1>Compact qualification report</h1>',
    '<p>Restore the edition with <code>node atf-tests/tools/compact-report-store.mjs restore-published --store &lt;edition-directory&gt; --output &lt;fresh-external-directory&gt;</code> to read the canonical report.</p>',
    '<p><a href="' + link + '">Compact report index</a></p>',
    '</html>',
    ''
  ].join('\n'));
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

function editComponentAssets(bytes, name, replacement) {
  const spans = [];
  for (const [role, {start, end}] of assetTags) {
    const opening = bytes.indexOf(start);
    if (opening === -1) continue;
    const from = opening + start.length, to = bytes.indexOf(end, from);
    require(to !== -1, 'COMPACT_ASSET_BOUNDARY', name);
    spans.push({role, from, to});
  }
  if (!spans.length) return bytes;
  spans.sort((left, right) => left.from - right.from);
  const parts = [];
  let offset = 0;
  for (const {role, from, to} of spans) {
    require(from >= offset, 'COMPACT_ASSET_BOUNDARY', name);
    parts.push(bytes.subarray(offset, from), replacement(role, bytes.subarray(from, to)));
    offset = to;
  }
  return Buffer.concat([...parts, bytes.subarray(offset)]);
}

function publishedTemplatePath(report) {
  return templateRoot + report.path + (report.encoding === 'br' ? '.br' : '');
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

function openIndex(manifest, indexBytes, pool, layout) {
  const files = canonicalInventory(manifest);
  const declared = new Map(files.map(row => [row.path, row]));
  if (layout.published) requirePublishedPaths(declared.keys());
  const index = JSON.parse(utf8.decode(indexBytes));
  const version2 = layout.published && index?.schemaVersion === 2;
  require(indexBytes.equals(Buffer.from(JSON.stringify(index, null, 2) + '\n')), 'COMPACT_INDEX_FORMAT');
  require((index?.schemaVersion === 1 || version2) && index.kind === layout.kind
    && index.manifestSha256 === digest(manifest) && Number.isSafeInteger(index.pooledBytes) && index.pooledBytes >= 0
    && sha256.test(index.poolSha256 ?? '') && Array.isArray(index.bodies) && Array.isArray(index.reports),
  'COMPACT_INDEX');
  if (layout.published) require(hasFields(index,
    ['schemaVersion', 'kind', 'manifestSha256', 'pooledBytes', 'poolSha256', 'bodies', 'reports']), 'COMPACT_INDEX_FIELDS');
  verified(pool, {bytes: index.pooledBytes, sha256: index.poolSha256}, 'COMPACT_POOL');
  const bodies = new Map(), used = new Set();
  let end = 0, previous = '';
  for (const body of index.bodies) {
    require(body && typeof body.sha256 === 'string' && sha256.test(body.sha256) && body.sha256 > previous
      && body.offset === end && Number.isSafeInteger(body.bytes) && body.bytes > 0 && body.bytes <= pool.length - end,
    'COMPACT_BODY_INDEX');
    if (layout.published) require(hasFields(body, ['sha256', 'offset', 'bytes']), 'COMPACT_BODY_INDEX');
    const blob = pool.subarray(end, end + body.bytes);
    require((version2 || isPooledBody(blob)) && digest(blob) === body.sha256, 'COMPACT_BODY_HASH', body.sha256);
    bodies.set(body.sha256, blob);
    end += body.bytes;
    previous = body.sha256;
  }
  require(end === pool.length, 'COMPACT_POOL_LAYOUT');
  const reports = files.filter(row => isReport(row.path));
  if (!layout.published) require(index.reports.length === reports.length, 'COMPACT_REPORT_INVENTORY');
  const templates = new Map();
  let priorReport = '';
  for (const [i, report] of index.reports.entries()) {
    const name = report?.path;
    require((layout.published ? declared.has(name) && isReport(name) && name > priorReport : name === reports[i].path)
      && Array.isArray(report.references)
      && Number.isSafeInteger(report.bytes) && report.bytes >= 0 && sha256.test(report.sha256 ?? ''),
    'COMPACT_REPORT_INDEX', name);
    for (const hash of report.references) {
      if (hash === null) continue;
      require(bodies.has(hash) && (!version2 || isPooledBody(bodies.get(hash))), 'COMPACT_BODY_REFERENCE', name);
      used.add(hash);
    }
    if (layout.published) {
      const fields = ['path', 'bytes', 'sha256', 'references'];
      const component = version2 && name.startsWith(componentRoot);
      if (component && report.encoding === 'br') fields.push('encoding');
      if (component && report.assets) {
        require(typeof report.assets === 'object' && !Array.isArray(report.assets)
          && Object.keys(report.assets).length > 0, 'COMPACT_ASSET_INDEX', name);
        fields.push('assets');
        for (const [role, hash] of Object.entries(report.assets)) {
          require(assetTags.has(role) && bodies.has(hash), 'COMPACT_ASSET_REFERENCE', name);
          used.add(hash);
        }
      }
      require(hasFields(report, fields) && (report.references.some(Boolean) || fields.includes('assets')),
        'COMPACT_REPORT_INDEX', name);
    }
    templates.set(report.path, report);
    priorReport = name;
  }
  require(used.size === bodies.size, 'COMPACT_ORPHAN_BODY');

  const physicalPaths = [manifestName, layout.indexPath, layout.poolPath];
  const data = new Map(), locators = new Set();
  for (const row of files) {
    let physical = payload + row.path;
    if (layout.published) {
      physical = row.path;
      if (templates.has(row.path)) {
        locators.add(physical);
        physicalPaths.push(physical);
        physical = publishedTemplatePath(templates.get(row.path));
      }
    }
    data.set(row.path, physical);
    physicalPaths.push(physical);
  }

  function restore(name, physical) {
    const expected = declared.get(name);
    require(expected, 'COMPACT_UNDECLARED_FILE', name);
    const template = templates.get(name);
    let original = physical;
    if (template) {
      verified(physical, template, 'COMPACT_TEMPLATE_HASH', name);
      const shell = version2 && template.encoding === 'br'
        ? brotliDecompressSync(physical, {maxOutputLength: expected.bytes}) : physical;
      const restored = editBodies(shell, name, (body, position) => {
        const hash = template.references[position];
        if (hash === null) {
          require(!isPooledBody(body), 'COMPACT_INLINE_BODY', name);
          return body;
        }
        const blob = bodies.get(hash);
        require(body.length === 0 && blob !== undefined, 'COMPACT_BODY_REFERENCE', name);
        return blob;
      });
      require(restored.slots === template.references.length, 'COMPACT_REFERENCE_COUNT', name);
      original = restored.bytes;
      if (version2 && template.assets) {
        const missing = new Set(Object.keys(template.assets));
        original = editComponentAssets(original, name, (role, body) => {
          if (!missing.delete(role)) return body;
          require(body.length === 0, 'COMPACT_ASSET_REFERENCE', name);
          return bodies.get(template.assets[role]);
        });
        require(!missing.size, 'COMPACT_ASSET_REFERENCE', name);
      }
    } else if (layout.published && isReport(name)) {
      editBodies(physical, name, body => {
        require(!isPooledBody(body), 'COMPACT_INLINE_BODY', name);
        return body;
      });
    }
    return verified(original, expected, 'COMPACT_CANONICAL_HASH', name);
  }

  return {index, declared, physicalPaths, data, locators, restore, verifyLocator(name, bytes) {
    require(locators.has(name) && bytes.equals(locator(name)), 'COMPACT_LOCATOR', name);
  }};
}

export function openPublishedReportIndex(manifest, index, pool) {
  return openIndex(manifest, index, pool, publishedLayout);
}

async function inspectStore(root, layout, destination) {
  const manifest = await readDirect(root, manifestName);
  const indexBytes = await readDirect(root, layout.indexPath);
  const pool = await readDirect(root, layout.poolPath);
  const reportStore = openIndex(manifest, indexBytes, pool, layout);
  const {index, declared, physicalPaths, data, locators, restore, verifyLocator} = reportStore;
  await requireInventory(root, physicalPaths);
  const read = async name => {
    require(data.has(name), 'COMPACT_UNDECLARED_FILE', name);
    return restore(name, await readDirect(root, data.get(name)));
  };
  for (const name of locators) verifyLocator(name, await readDirect(root, name));
  for (const name of declared.keys()) {
    const original = await read(name);
    if (destination) await write(destination, name, original);
  }
  if (destination) {
    await write(destination, manifestName, manifest);
    await requireInventory(destination, [manifestName, ...declared.keys()]);
    verified(await readDirect(destination, manifestName), {bytes: manifest.length, sha256: index.manifestSha256},
      'COMPACT_RESTORED_HASH', manifestName);
    for (const row of declared.values()) verified(await readDirect(destination, row.path), row, 'COMPACT_RESTORED_HASH', row.path);
  }
  return {index, canonicalFiles: declared.size, read};
}

async function pack(candidate, output, layout, expectedManifestSha256) {
  return publish(candidate, output, async (source, stage) => {
    const manifest = await readDirect(source, manifestName);
    const files = canonicalInventory(manifest);
    if (expectedManifestSha256 !== undefined) {
      require(digest(manifest) === expectedManifestSha256, 'COMPACT_SOURCE_MANIFEST_CHANGED');
    }
    if (layout.published) requirePublishedPaths(files.map(row => row.path));
    await requireInventory(source, [manifestName, ...files.map(row => row.path)]);
    const pool = new Map(), reports = [];
    function storeBody(body) {
      const hash = digest(body), existing = pool.get(hash);
      if (existing) require(existing.equals(body), 'COMPACT_BODY_COLLISION');
      else pool.set(hash, Buffer.from(body));
      return hash;
    }
    for (const row of files) {
      const original = verified(await readDirect(source, row.path), row, 'COMPACT_SOURCE_HASH', row.path);
      let stored = original;
      let physical = layout.published ? row.path : payload + row.path;
      if (isReport(row.path)) {
        const references = [], assets = {};
        const component = layout.published && row.path.startsWith(componentRoot);
        if (component) stored = editComponentAssets(stored, row.path, (role, body) => {
          if (body.length === 0) return body;
          assets[role] = storeBody(body);
          return Buffer.alloc(0);
        });
        stored = editBodies(stored, row.path, body => {
          if (!isPooledBody(body)) {
            references.push(null);
            return body;
          }
          references.push(storeBody(body));
          return Buffer.alloc(0);
        }).bytes;
        const hasAssets = Object.keys(assets).length > 0;
        if (!layout.published || references.some(Boolean) || hasAssets) {
          const compressed = component && stored.length >= 4096 ? brotliCompressSync(stored, brotli) : null;
          const encoded = compressed && compressed.length < stored.length;
          if (encoded) stored = compressed;
          const report = {path: row.path, bytes: stored.length, sha256: digest(stored), references,
            ...(hasAssets ? {assets} : {}), ...(encoded ? {encoding: 'br'} : {})};
          reports.push(report);
          if (layout.published) {
            await write(stage, row.path, locator(row.path));
            physical = publishedTemplatePath(report);
          }
        }
      }
      await write(stage, physical, stored);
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
    const schemaVersion = reports.some(report => report.assets || report.encoding) ? 2 : 1;
    const index = {schemaVersion, kind: layout.kind, manifestSha256: digest(manifest),
      pooledBytes: pooled.length, poolSha256: digest(pooled), bodies, reports};
    await write(stage, manifestName, manifest);
    await write(stage, layout.poolPath, pooled);
    await write(stage, layout.indexPath, JSON.stringify(index, null, 2) + '\n');
    require(manifest.equals(await readDirect(source, manifestName)), 'COMPACT_SOURCE_MANIFEST_CHANGED');
    await requireInventory(source, [manifestName, ...files.map(row => row.path)]);
    await inspectStore(stage, layout);
    return receipt('PACK', index, files.length);
  });
}

async function restore(store, output, layout) {
  return publish(store, output, async (source, stage) => {
    const {index, canonicalFiles} = await inspectStore(source, layout, stage);
    return receipt('RESTORE', index, canonicalFiles);
  });
}

export const packReportStore = (candidate, output) => pack(candidate, output, scratchLayout);
export const restoreReportStore = (store, output) => restore(store, output, scratchLayout);

export const packPublishedReportStore = (candidate, output, {expectedManifestSha256} = {}) =>
  pack(candidate, output, publishedLayout, expectedManifestSha256);
export const restorePublishedReportStore = (store, output) => restore(store, output, publishedLayout);

export async function verifyPublishedReportStore(directory) {
  const {index, canonicalFiles, read} = await inspectStore(await directDirectory(directory), publishedLayout);
  return {...receipt('VERIFY', index, canonicalFiles), read};
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const [action, ...args] = process.argv.slice(2);
    const actions = new Map([
      ['pack', packReportStore], ['restore', restoreReportStore],
      ['pack-published', packPublishedReportStore], ['restore-published', restorePublishedReportStore]
    ]);
    const run = actions.get(action);
    require(run, 'COMPACT_ACTION', 'pack, restore, pack-published or restore-published');
    const input = action.startsWith('pack') ? 'candidate' : 'store';
    const {values, tokens} = parseArgs({args, tokens: true, options: {[input]: {type: 'string'}, output: {type: 'string'}}});
    require(tokens.length === 2 && values[input] && values.output, 'COMPACT_ARGS', '--' + input + ' <path> --output <fresh path>');
    console.log(JSON.stringify(await run(values[input], values.output)));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
