import fs from 'node:fs/promises';
import path from 'node:path';
import {fileURLToPath} from 'node:url';
import {parseArgs} from 'node:util';
import {brotliCompressSync, brotliDecompressSync, constants} from 'node:zlib';
import {within} from './release-timing.mjs';
import {digest, safeRelative} from './source-input-identity.mjs';

const component = 'reports/component/';
const storeName = 'invocation-body-store.json';
const bodyRoot = 'invocation-bodies/';
export const invocationStorePath = component + storeName;
const sets = ['originals', 'inherited'];
const sealName = set => 'invocation-' + set + '.json';
const receiptPath = set => component + sealName(set);
const tarPath = set => component + 'invocation-' + set + '.tar.gz';
const sha256 = /^[a-f0-9]{64}$/;
const groupName = /^[a-z0-9][a-z0-9-]{0,79}$/;
const checkout = fileURLToPath(new URL('../../', import.meta.url));
const json = value => Buffer.from(JSON.stringify(value, null, 2) + '\n');
const sourceFiles = ['source-inputs.json', 'release-inputs.json', 'source-provenance.json', 'source-component-run.json'];
const groupFiles = ['component-report.html', 'execution.json', 'invocation-checkpoint.json', 'source-provenance.json'];
const brotliOptions = {params: {[constants.BROTLI_PARAM_QUALITY]: 5}};

function require(condition, reason, detail = '') {
  if (!condition) throw Error('INVOCATION_STORE_' + reason + (detail ? ':' + detail : ''));
}

function relative(value) {
  const name = safeRelative(value);
  for (const part of name.split('/')) {
    require(!/[<>:"|?*\u0000-\u001f]/.test(part) && !/[. ]$/.test(part)
      && !/^(?:con|prn|aux|nul|com[1-9¹²³]|lpt[1-9¹²³])(?:\.|$)/iu.test(part), 'PATH', name);
  }
  return name;
}

function parseCanonical(bytes, name) {
  const value = JSON.parse(bytes.toString('utf8'));
  require(bytes.equals(json(value)), 'JSON', name);
  return value;
}

async function directDirectory(directory) {
  const root = path.resolve(directory);
  const state = await fs.lstat(root);
  require(state.isDirectory() && !state.isSymbolicLink() && path.relative(root, await fs.realpath(root)) === '', 'DIRECTORY', root);
  return root;
}

async function readDirect(root, name) {
  const file = path.join(root, relative(name));
  const state = await fs.lstat(file);
  require(state.isFile() && !state.isSymbolicLink() && path.relative(file, await fs.realpath(file)) === '', 'FILE', name);
  return fs.readFile(file);
}

async function inventory(root, prefix = '') {
  const paths = [];
  for (const entry of await fs.readdir(path.join(root, prefix), {withFileTypes: true})) {
    const name = relative(prefix + entry.name);
    require(!entry.isSymbolicLink() && (entry.isFile() || entry.isDirectory()), 'FILE', name);
    if (entry.isDirectory()) paths.push(...await inventory(root, name + '/'));
    else paths.push(name);
  }
  return paths.sort();
}

async function write(root, name, bytes) {
  const file = path.join(root, relative(name));
  await fs.mkdir(path.dirname(file), {recursive: true});
  await fs.writeFile(file, bytes, {flag: 'wx'});
}

async function fresh(pathname) {
  const stat = await fs.lstat(pathname).catch(error => {
    if (error.code === 'ENOENT') return null;
    throw error;
  });
  require(!stat, 'OUTPUT_EXISTS', pathname);
}

async function publish(output, inputs, action) {
  const target = path.resolve(output);
  const parent = await directDirectory(path.dirname(target));
  require([checkout, ...inputs].every(input => !within(input, target) && !within(target, input)),
    'OUTPUT_PERIMETER', target);
  await fresh(target);
  const stage = await fs.mkdtemp(path.join(parent, '.invocation-store-'));
  let complete = false;
  try {
    const result = await action(stage);
    await fresh(target);
    await fs.rename(stage, target);
    complete = true;
    return {...result, output: target};
  } finally {
    if (!complete) await fs.rm(await directDirectory(stage), {recursive: true, force: true});
  }
}

function fileSet(files) {
  const names = new Set(), aliases = new Set();
  for (const item of files) {
    const name = relative(item);
    const alias = name.normalize('NFC').toLowerCase();
    require(!aliases.has(alias), 'INVENTORY_ALIAS', name);
    names.add(name);
    aliases.add(alias);
  }
  return names;
}

function ordinary(name) {
  return name !== 'release-validation.json' && name !== invocationStorePath
    && !name.startsWith(component + bodyRoot)
    && sets.every(set => name !== receiptPath(set) && name !== tarPath(set));
}

function readBody(bytes, body) {
  if (!body.compressed) return bytes;
  require(bytes.length < body.bytes, 'BODY_ENCODING', body.from);
  try {
    return brotliDecompressSync(bytes, {maxOutputLength: body.bytes});
  } catch {
    throw Error('INVOCATION_STORE_BODY_ENCODING:' + body.from);
  }
}

async function* readBodies(names, read) {
  for (const name of names) yield [name, await read(name)];
}

function validateSeal(seal, set, count) {
  require(seal?.schemaVersion === 1 && seal.status === 'PASS' && /^[a-f0-9]{40}$/.test(seal.sourceCommit ?? '')
    && seal.files === count && Array.isArray(seal.collections) && seal.collections.length > 0, 'SEAL', set);
  const groups = new Set();
  for (const row of seal.collections) {
    require(groupName.test(row?.group ?? '') && !groups.has(row.group)
      && Number.isSafeInteger(row.invocations) && row.invocations >= 0
      && ['checkpointSha256', 'reportSha256', 'provenanceSha256', 'sourceFingerprint', 'releaseFingerprint']
        .every(field => sha256.test(row[field] ?? '')), 'COLLECTION', set);
    groups.add(row.group);
  }
}

function memberLayout(set, rows, seal) {
  validateSeal(seal, set, rows.length);
  const members = new Map(rows.map(row => [row.path, row]));
  fileSet(rows.map(row => row.path));
  const scope = new Set();
  const required = (name, sha) => {
    require(members.get(name)?.sha256 === sha, 'MEMBER_SEAL', set + '/' + name);
    scope.add(name);
  };
  return {
    check(checkpoints) {
      for (const row of seal.collections) {
        const origin = set === 'inherited' ? row.provenanceSha256 + '/' : '';
        const group = origin + row.group + '/';
        for (const file of sourceFiles) scope.add(origin + file);
        for (const file of groupFiles) scope.add(group + file);
        required(origin + 'source-inputs.json', row.sourceFingerprint);
        required(origin + 'release-inputs.json', row.releaseFingerprint);
        required(origin + 'source-provenance.json', row.provenanceSha256);
        required(group + 'source-provenance.json', row.provenanceSha256);
        required(group + 'component-report.html', row.reportSha256);
        required(group + 'invocation-checkpoint.json', row.checkpointSha256);
        require(members.has(group + 'execution.json'), 'MEMBER_SEAL', set + '/' + group + 'execution.json');
        const checkpoint = checkpoints.get(row.checkpointSha256);
        require(checkpoint?.populationComplete === true && checkpoint.provenanceSha256 === row.provenanceSha256
          && checkpoint.sourceContext?.sourceFingerprint === row.sourceFingerprint
          && checkpoint.sourceContext?.releaseFingerprint === row.releaseFingerprint
          && Array.isArray(checkpoint.invocations) && checkpoint.invocations.length === row.invocations,
        'CHECKPOINT', set + '/' + row.group);
        const captures = new Set();
        for (const invocation of checkpoint.invocations) {
          require(typeof invocation?.id === 'string' && sha256.test(invocation.captureSha256 ?? ''),
            'CAPTURE', set + '/' + row.group);
          const capture = group + 'captures/' + digest(invocation.id) + '.json';
          require(!captures.has(capture), 'CAPTURE', set + '/' + capture);
          required(capture, invocation.captureSha256);
          captures.add(capture);
        }
      }
      require(rows.every(row => scope.has(row.path)), 'UNOWNED_MEMBER', set);
    }
  };
}

async function inspect({files, read, readMany}, onMember) {
  const names = fileSet(files);
  const pool = [...names].filter(name => name.startsWith(component + bodyRoot));
  if (!names.has(invocationStorePath)) {
    require(pool.length === 0, 'ORPHAN_BODY');
    for (const set of sets) {
      if (!names.has(receiptPath(set))) continue;
      const seal = JSON.parse((await read(receiptPath(set))).toString('utf8'));
      require(seal?.archive !== storeName, 'MISSING_INDEX', set);
    }
    return null;
  }

  require(sets.every(set => !names.has(tarPath(set))), 'DUPLICATE_ARCHIVE');
  const index = parseCanonical(await read(invocationStorePath), invocationStorePath);
  require(index?.schemaVersion === 1 && index.kind === 'ATF_INVOCATION_BODY_STORE'
    && index.sets && typeof index.sets === 'object' && !Array.isArray(index.sets)
    && Object.keys(index.sets).length > 0 && Object.keys(index.sets).every(set => sets.includes(set)), 'INDEX');
  const bodies = new Map(), layouts = [], checkpoints = new Map();
  let prevSet = '';
  for (const [set, rows] of Object.entries(index.sets)) {
    require(prevSet < set && Array.isArray(rows) && rows.length > 0 && names.has(receiptPath(set)), 'SET', set);
    prevSet = set;
    const seal = parseCanonical(await read(receiptPath(set)), receiptPath(set));
    require(seal.archive === storeName && seal.sha256 === digest(json(rows)), 'SEAL', set);
    let previous = '';
    for (const row of rows) {
      const member = relative(row?.path);
      require(member > previous && Number.isSafeInteger(row.bytes) && row.bytes >= 0
        && sha256.test(row.sha256 ?? ''), 'MEMBER', set + '/' + member);
      previous = member;
      const locator = relative(row.from);
      const bodyPath = component + bodyRoot + row.sha256;
      const compressed = locator === bodyPath + '.br';
      const stored = compressed || locator === bodyPath;
      require((stored || ordinary(locator)) && names.has(locator), 'LOCATOR', locator);
      const existing = bodies.get(row.sha256);
      if (existing) {
        require(existing.from === locator && existing.bytes === row.bytes, 'BODY_ALIAS', locator);
        existing.members.push({set, path: member});
      } else {
        bodies.set(row.sha256, {from: locator, bytes: row.bytes, stored, compressed, members: [{set, path: member}]});
      }
    }
    layouts.push(memberLayout(set, rows, seal));
  }
  require(sets.every(name => names.has(receiptPath(name)) === Object.hasOwn(index.sets, name)), 'SEAL_INVENTORY');
  const stored = [...bodies.values()].filter(body => body.stored);
  require(stored.length === pool.length && new Set(stored.map(body => body.from)).size === pool.length, 'ORPHAN_BODY');
  const entries = [...bodies];
  const locators = entries.map(([, body]) => body.from);
  const bytesByLocator = readMany ? await readMany(locators) : readBodies(locators, read);
  let reusedMembers = 0, members = 0, storedBytes = 0, position = 0;
  for await (const [locator, bytes] of bytesByLocator) {
    const entry = entries[position++];
    require(entry?.[1].from === locator && Buffer.isBuffer(bytes), 'READ_INVENTORY', locator);
    const [sha, body] = entry;
    const contents = readBody(bytes, body);
    require(contents.length === body.bytes && digest(contents) === sha, 'BODY_HASH', body.from);
    members += body.members.length;
    if (body.stored) storedBytes += bytes.length;
    else reusedMembers += body.members.length;
    if (body.members.some(row => row.path.endsWith('/invocation-checkpoint.json'))) {
      checkpoints.set(sha, JSON.parse(contents.toString('utf8')));
    }
    for (const member of body.members) if (onMember) await onMember(member, contents);
  }
  require(position === entries.length, 'READ_INVENTORY');
  for (const layout of layouts) layout.check(checkpoints);
  return {sets: Object.keys(index.sets), members, uniqueBodies: stored.length, reusedMembers, storedBytes};
}

/** Read verified logical files from the current dossier, regardless of report storage format. */
export async function verifyInvocationBodyStore({files, read, readMany}) {
  return inspect({files, read, readMany});
}

export async function packInvocationBodyStore({candidate, sources, output}) {
  const root = await directDirectory(candidate);
  const archiveSources = [];
  for (const set of sets.slice().sort()) {
    if (!sources[set]) continue;
    const directory = await directDirectory(sources[set].directory);
    const seal = path.resolve(sources[set].seal);
    require(await directDirectory(path.dirname(seal)), 'SEAL_PATH', seal);
    archiveSources.push({set, directory, seal});
  }
  require(archiveSources.length > 0, 'SOURCE_REQUIRED');
  const inputs = [root, ...archiveSources.flatMap(row => [row.directory, row.seal])];
  return publish(output, inputs, async stage => {
    const manifestBytes = await readDirect(root, 'release-validation.json');
    const manifest = JSON.parse(manifestBytes.toString('utf8'));
    const files = manifest?.integrity?.files;
    require(Array.isArray(files) && files.length > 0, 'CANDIDATE_MANIFEST');
    fileSet(files.map(row => row?.path));
    const known = new Map(), origins = {};
    for (const row of files.slice().sort((a, b) => a.path < b.path ? -1 : 1)) {
      if (!ordinary(row.path)) continue;
      require(sha256.test(row.sha256 ?? '') && Number.isSafeInteger(row.bytes) && row.bytes >= 0,
        'CANDIDATE_ROW', row.path);
      if (!known.has(row.sha256)) known.set(row.sha256, {from: row.path, bytes: row.bytes});
    }
    const emitted = new Set([invocationStorePath]);
    for (const {set, directory, seal: sealFile} of archiveSources) {
      const sealBytes = await readDirect(path.dirname(sealFile), path.basename(sealFile));
      const seal = JSON.parse(sealBytes.toString('utf8'));
      const members = [];
      const names = await inventory(directory);
      validateSeal(seal, set, names.length);
      for (const member of fileSet(names)) {
        const contents = await readDirect(directory, member);
        const sha256 = digest(contents), bytes = contents.length;
        let old = known.get(sha256);
        if (!old) {
          const compressed = brotliCompressSync(contents, brotliOptions);
          const useCompressed = compressed.length + 3 < bytes;
          const name = bodyRoot + sha256 + (useCompressed ? '.br' : '');
          const from = component + name;
          await write(stage, name, useCompressed ? compressed : contents);
          old = {from, bytes};
          known.set(sha256, old);
          emitted.add(from);
        }
        require(old.bytes === bytes, 'BODY_LENGTH', member);
        members.push({path: member, bytes, sha256, from: old.from});
      }
      origins[set] = members;
      await write(stage, sealName(set), json({schemaVersion: 1, status: 'PASS', sourceCommit: seal.sourceCommit,
        archive: storeName, sha256: digest(json(members)), files: members.length, collections: seal.collections}));
      emitted.add(receiptPath(set));
    }

    await write(stage, storeName, json({schemaVersion: 1, kind: 'ATF_INVOCATION_BODY_STORE', sets: origins}));
    const found = await inventory(stage);
    require(found.length === emitted.size && found.every(file => emitted.has(component + file)), 'OUTPUT_INVENTORY');
    const proof = await verifyInvocationBodyStore({
      files: [...files.map(row => row.path).filter(ordinary), ...emitted],
      read: file => emitted.has(file) ? readDirect(stage, file.slice(component.length)) : readDirect(root, file)
    });
    require(manifestBytes.equals(await readDirect(root, 'release-validation.json')), 'CANDIDATE_MANIFEST_CHANGED');
    return {schemaVersion: 1, kind: 'ATF_INVOCATION_STORE_PACK', status: 'PASS', ...proof};
  });
}

export async function restoreInvocationBodyStore({candidate, output}) {
  const root = await directDirectory(candidate);
  return publish(output, [root], async stage => {
    const files = await inventory(root);
    const proof = await inspect({files, read: file => readDirect(root, file)},
      (member, bytes) => write(stage, member.set + '/' + member.path, bytes));
    require(proof, 'MISSING_INDEX');
    return {schemaVersion: 1, kind: 'ATF_INVOCATION_STORE_RESTORE', status: 'PASS', ...proof};
  });
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  try {
    const [action, ...args] = process.argv.slice(2);
    require(action === 'pack' || action === 'restore', 'ACTION', 'pack or restore');
    const allOptions = action === 'pack' ? ['candidate', 'output', ...sets.flatMap(set => [set, set + '-seal'])]
      : ['candidate', 'output'];
    const {values, tokens} = parseArgs({args, tokens: true,
      options: Object.fromEntries(allOptions.map(name => [name, {type: 'string'}]))});
    require(values.candidate && values.output && tokens.length === Object.keys(values).length, 'ARGS');
    const options = {candidate: values.candidate, output: values.output};
    if (action === 'pack') {
      options.sources = {};
      for (const set of sets) {
        const directory = values[set], seal = values[set + '-seal'];
        require(Boolean(directory) === Boolean(seal), 'ARGS', set + ' and ' + set + '-seal');
        if (directory) options.sources[set] = {directory, seal};
      }
    }
    const run = action === 'pack' ? packInvocationBodyStore : restoreInvocationBodyStore;
    console.log(JSON.stringify(await run(options)));
  } catch (error) {
    console.error(error.message);
    process.exitCode = 1;
  }
}
