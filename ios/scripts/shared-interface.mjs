import { createHash } from 'node:crypto';
import { readFile, readdir, realpath, lstat, writeFile, unlink } from 'node:fs/promises';
import { resolve, relative, sep, isAbsolute } from 'node:path';
import { execFileSync } from 'node:child_process';
import { pathToFileURL } from 'node:url';

export const owners = [
  '.github/workflows/whist-pages.yml', 'scripts/AtfBrowserToolchain.ps1',
  'atf-ui-browser/src/main', 'atf-ui-browser/whist/src/main', 'atf-ui-browser/pages/src/main',
  'atf-ui-browser/pages/web', 'atf-ui-browser/pages/CompileWhistPage.java',
  'atf-ui-browser/pages/build-offline-app.mjs', 'atf-ui-browser/pages/offline-worker.template.js',
  'atf-ui-browser/pages/teavm-dependencies.xml', 'atf-ui-browser/Build-WhistPages.ps1',
  'atf-ui-browser/Start-WhistBrowser.ps1', 'atf-ui-browser/Start-CardTableBrowser.ps1',
  'whist-lab-app/card-table-core/src/main', 'whist-lab-app/card-table-names/src/main',
  'whist-lab-app/game-core/src/main', 'whist-lab-app/whist-presentation/src/main',
  'whist-lab-app/whist-presentation/achievement-catalog.gradle', 'config/whist-achievements.yaml',
  'whist-lab-app/app/src/main/res/drawable-nodpi/teo_dedication.png'
];
const required = ['index.html', 'table.mjs', 'table.css', 'whist-engine.mjs', 'engine-worker.mjs',
  'local-transport.mjs', 'profile.mjs', 'records.mjs', 'auto-game.mjs', 'collection.mjs', 'display-frame.mjs', 'bid-viewport.mjs',
  'viewport.mjs', 'Roboto-Regular.ttf', 'Roboto-Bold.ttf', 'card-suits.woff2', 'menu-footer.png'];
const manifestName = 'bundle-provenance.json';
export const sha256 = value => createHash('sha256').update(value).digest('hex');

/** Pages deployment metadata is not an executable asset in the local application. */
export async function prepareLocalAssets(site) {
  const directory=await realpath(site),marker=resolve(directory,'.nojekyll');
  let entry;
  try { entry=await lstat(marker); }
  catch(error) { if(error.code==='ENOENT')return {excludedDeploymentMarkers:[]};throw error; }
  if(!entry.isFile()||entry.isSymbolicLink())throw new Error('IOS-BUNDLE: indirect deployment marker');
  const bytes=await readFile(marker);
  if(bytes.length>16||bytes.toString('utf8').trim())throw new Error('IOS-BUNDLE: unexpected deployment marker content');
  await unlink(marker);
  return {excludedDeploymentMarkers:['.nojekyll']};
}

export async function fingerprint(root, ref) {
  root = await realpath(root);
  if (!ref && execFileSync('git',['ls-files','--others','--exclude-standard','-z','--',...owners],{cwd:root,encoding:'utf8'}).split('\0').some(path=>path&&!path.endsWith('.md')))
    throw new Error('IOS-BUNDLE: untracked production input');
  const paths = execFileSync('git', ref ? ['ls-tree','-rz','--name-only',ref,'--',...owners] : ['ls-files', '-z', '--', ...owners], {cwd:root, encoding:'utf8'})
    .split('\0').filter(path => path && !path.endsWith('.md')).sort();
  if (!paths.length) throw new Error('IOS-BUNDLE: no owned production inputs');
  const inputs = [];
  for (const path of paths) {
    const source = resolve(root, path);
    const location = !ref ? relative(root, await realpath(source)) : '';
    if (!ref && ((await lstat(source)).isSymbolicLink() || isAbsolute(location) || location.split(sep).some(part => part === '..')))
      throw new Error('IOS-BUNDLE: source escapes checkout: ' + path);
    const bytes = ref ? execFileSync('git',['show',ref+':'+path],{cwd:root,maxBuffer:10_000_000}) : await readFile(source);
    const content = /\.(java|mjs|js|css|html|xml|json|webmanifest|yaml|yml|gradle|ps1|properties|txt)$/.test(path)
      ? Buffer.from(bytes.toString('utf8').replace(/\r\n/g, '\n')) : bytes;
    inputs.push({path, sha256:sha256(content)});
  }
  return {inputFingerprint:sha256(inputs.map(file => file.path+'\t'+file.sha256+'\n').join('')), inputs};
}

export async function inventory(site) {
  const files = [];
  for (const entry of (await readdir(site, {withFileTypes:true})).sort((a,b) => a.name < b.name ? -1 : 1)) {
    if (entry.name === manifestName) continue;
    if (!entry.isFile() || !/^[A-Za-z0-9._-]+$/.test(entry.name) || entry.name === '..')
      throw new Error('IOS-BUNDLE: unsupported asset: '+entry.name);
    const bytes = await readFile(resolve(site,entry.name));
    if (!bytes.length || bytes.length > 8_000_000) throw new Error('IOS-BUNDLE: invalid asset size: '+entry.name);
    files.push({path:entry.name, bytes:bytes.length, sha256:sha256(bytes)});
  }
  for (const name of required) if (!files.some(file => file.path===name)) throw new Error('IOS-BUNDLE: missing '+name);
  const html = await readFile(resolve(site,'index.html'),'utf8');
  if (!html.includes('data-engine="whist"') || !html.includes("connect-src 'none'"))
    throw new Error('IOS-BUNDLE: expected the local-only Whist entry point');
  return files;
}

export async function seal(root, site, origin={kind:'local-build'}) {
  const source = await fingerprint(root);
  const manifest = {schemaVersion:1, ...source,
    sourceCommit:execFileSync('git',['rev-parse','HEAD'],{cwd:root,encoding:'utf8'}).trim(), origin,
    files:await inventory(site)};
  await writeFile(resolve(site,manifestName),JSON.stringify(manifest,null,2)+'\n');
  return manifest;
}

export async function verify(root, site) {
  const manifest=JSON.parse(await readFile(resolve(site,manifestName),'utf8'));
  if (manifest.schemaVersion!==1) throw new Error('IOS-BUNDLE: unsupported manifest');
  const source=await fingerprint(root);
  if (manifest.inputFingerprint!==source.inputFingerprint || JSON.stringify(manifest.inputs)!==JSON.stringify(source.inputs))
    throw new Error('IOS-BUNDLE: owned production inputs changed');
  if (JSON.stringify(manifest.files)!==JSON.stringify(await inventory(site)))
    throw new Error('IOS-BUNDLE: packaged bytes or inventory changed');
  return manifest;
}

if (process.argv[1] && import.meta.url === pathToFileURL(resolve(process.argv[1])).href) {
  const [command, root, site, originFile]=process.argv.slice(2);
  try {
    const result = command==='fingerprint' ? await fingerprint(root)
      : command==='fingerprint-ref' ? await fingerprint(root,site)
      : command==='owners' ? owners
      : command==='prepare-local' ? await prepareLocalAssets(root)
      : command==='seal' ? await seal(root,site,originFile?JSON.parse(await readFile(originFile,'utf8')):undefined)
      : command==='verify' ? await verify(root,site) : null;
    if (!result) throw new Error('Use fingerprint|owners|seal|verify <checkout> [site] [origin.json]');
    console.log(JSON.stringify(result));
  } catch(error) { console.error(error.message);process.exitCode=1; }
}
