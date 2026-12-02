import {createHash} from 'node:crypto';
import {readFile, readdir, writeFile} from 'node:fs/promises';
import {resolve, join} from 'node:path';
import {fileURLToPath} from 'node:url';

const hash = bytes => createHash('sha256').update(bytes).digest('hex');
const generated = new Set(['service-worker.js', 'offline-assets.json', '.nojekyll']);

export async function buildOfflineApp(directory, templateFile = new URL('./offline-worker.template.js', import.meta.url)) {
  const site = resolve(directory), template = await readFile(templateFile, 'utf8');
  if (template.split('@@OFFLINE_MANIFEST@@').length !== 2) throw new Error('One offline inventory slot is required');
  const manifest = JSON.parse(await readFile(join(site, 'manifest.webmanifest'), 'utf8'));
  if (manifest.id !== './' || manifest.start_url !== './' || manifest.scope !== './' || manifest.display !== 'standalone')
    throw new Error('Offline installation must stay inside the project directory');
  const entries = (await readdir(site, {withFileTypes: true})).sort((a,b) => a.name < b.name ? -1 : a.name > b.name ? 1 : 0);
  const files = [];
  for (const entry of entries) {
    if (!entry.isFile() || entry.isSymbolicLink() || !/^[A-Za-z0-9._-]+$/.test(entry.name))
      throw new Error('Indirect or unsafe offline asset: ' + entry.name);
    if (generated.has(entry.name)) continue;
    const bytes = await readFile(join(site, entry.name));
    if (!bytes.length || bytes.length > 10_000_000) throw new Error('Invalid offline asset size: ' + entry.name);
    files.push({path: entry.name, bytes: bytes.length, sha256: hash(bytes)});
  }
  if (files.length > 256 || !['index.html', 'web-app.mjs', 'whist-engine.mjs', 'engine-worker.mjs', 'manifest.webmanifest']
      .every(path => files.some(file => file.path === path))) throw new Error('Incomplete offline interface');
  for (const size of [192, 512]) {
    const icon = manifest.icons?.find(icon => icon.sizes === `${size}x${size}` && icon.type === 'image/png');
    if (!icon || !files.some(file => file.path === icon.src)) throw new Error('Missing install icon: ' + size);
    const png = await readFile(join(site, icon.src));
    if (png.subarray(0,8).toString('hex') !== '89504e470d0a1a0a' || png.length < 24
        || png.readUInt32BE(16) !== size || png.readUInt32BE(20) !== size) throw new Error('Wrong install icon dimensions');
  }
  const payload = {schemaVersion: 1, workerSourceSha256: hash(template), files};
  const inventory = {...payload, buildId: hash(JSON.stringify(payload))};
  await writeFile(join(site, 'service-worker.js'), template.replace('@@OFFLINE_MANIFEST@@', JSON.stringify(inventory)));
  await writeFile(join(site, 'offline-assets.json'), JSON.stringify(inventory, null, 2) + '\n');
  return inventory;
}

if (process.argv[1] && fileURLToPath(import.meta.url) === resolve(process.argv[1])) {
  const inventory = await buildOfflineApp(process.argv[2] ?? '');
  console.log(JSON.stringify({buildId: inventory.buildId, files: inventory.files.length}));
}
