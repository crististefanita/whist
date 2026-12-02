import test from 'node:test';
import assert from 'node:assert/strict';
import {mkdtemp,readFile,writeFile,rm,unlink} from 'node:fs/promises';
import {resolve,join} from 'node:path';
import {buildOfflineApp} from '../pages/build-offline-app.mjs';
import {makeSite} from './offline-fixtures.mjs';

if(!process.env.WHIST_TEST_WORK_ROOT)throw Error('Declare an external WHIST_TEST_WORK_ROOT');
const root=resolve(process.env.WHIST_TEST_WORK_ROOT);
await (await import('node:fs/promises')).mkdir(root,{recursive:true});
async function site(t){const directory=await mkdtemp(join(root,'unit-'));t.after(()=>rm(directory,{recursive:true,force:true}));
  await makeSite(directory);return directory;}

test('Inventory and worker are deterministic across a repeat build',async t=>{
  const directory=await site(t),first=await buildOfflineApp(directory),worker=await readFile(join(directory,'service-worker.js'));
  assert.deepEqual(await buildOfflineApp(directory),first);
  assert.deepEqual(await readFile(join(directory,'service-worker.js')),worker);
});
test('Asset and worker-template changes alter the immutable build identity',async t=>{
  const directory=await site(t),first=await buildOfflineApp(directory);
  await writeFile(join(directory,'engine-worker.mjs'),'postMessage("updated");');
  const second=await buildOfflineApp(directory);assert.notEqual(first.buildId,second.buildId);
  const template=join(directory,'template.js');
  await writeFile(template,(await readFile(new URL('../pages/offline-worker.template.js',import.meta.url),'utf8'))+'\n// Changed policy\n');
  const third=await buildOfflineApp(directory,template);assert.notEqual(second.buildId,third.buildId);
});
for(const name of ['index.html','engine-worker.mjs','icon-192.png'])test('Reject missing '+name,async t=>{
  const directory=await site(t);await unlink(join(directory,name));await assert.rejects(buildOfflineApp(directory),/Incomplete|Missing/);
});
test('Reject installation scope outside the project',async t=>{
  const directory=await site(t),file=join(directory,'manifest.webmanifest');
  const manifest=JSON.parse(await readFile(file));manifest.scope='/';await writeFile(file,JSON.stringify(manifest));
  await assert.rejects(buildOfflineApp(directory),/project directory/);
});
test('Reject wrong icon dimensions and ambiguous worker template',async t=>{
  const directory=await site(t),icon=join(directory,'icon-192.png'),bytes=await readFile(icon);
  bytes.writeUInt32BE(180,16);await writeFile(icon,bytes);await assert.rejects(buildOfflineApp(directory),/dimensions/);
  const template=join(directory,'bad-template.txt');await writeFile(template,'@@OFFLINE_MANIFEST@@ @@OFFLINE_MANIFEST@@');
  await assert.rejects(buildOfflineApp(directory,template),/One offline inventory slot/);
});
