import test from 'node:test';
import assert from 'node:assert/strict';
import {mkdtemp,mkdir,writeFile,readFile,rm,symlink} from 'node:fs/promises';
import {resolve,join,sep} from 'node:path';
import {execFileSync} from 'node:child_process';
import {fingerprint,seal,verify,prepareLocalAssets} from './shared-interface.mjs';

const output=process.env.WHIST_TEST_ROOT;
if(!output)throw new Error('Declare an external WHIST_TEST_ROOT');
async function fixture(t){
 await mkdir(output,{recursive:true});const root=await mkdtemp(join(resolve(output),'bundle-'));
 t.after(async()=>{if(!root.startsWith(resolve(output)+sep))throw Error('Unsafe fixture cleanup');await rm(root,{recursive:true,force:true});});
 const checkout=join(root,'source'),site=join(root,'site');await mkdir(checkout);await mkdir(site);
 const source=join(checkout,'atf-ui-browser/src/main/web');await mkdir(source,{recursive:true});
 await writeFile(join(source,'table.mjs'),'production\n');
 execFileSync('git',['init','-q',checkout]);execFileSync('git',['-C',checkout,'add','.']);
 const tree=execFileSync('git',['-C',checkout,'write-tree'],{encoding:'utf8'}).trim();
 const ref=execFileSync('git',['-C',checkout,'-c','user.name=Fixture','-c','user.email=fixture@example.invalid','-c','commit.gpgsign=false','commit-tree',tree,'-m','Fixture'],{encoding:'utf8'}).trim();
 execFileSync('git',['-C',checkout,'update-ref','HEAD',ref]);
 for(const name of ['index.html','table.mjs','table.css','whist-engine.mjs','engine-worker.mjs','local-transport.mjs',
  'profile.mjs','records.mjs','auto-game.mjs','collection.mjs','display-frame.mjs','bid-viewport.mjs','viewport.mjs','Roboto-Regular.ttf','Roboto-Bold.ttf','card-suits.woff2','menu-footer.png'])
  await writeFile(join(site,name),name==='index.html'?'<html data-engine="whist"><meta content="connect-src \'none\'">':'fixture '+name);
 return {checkout,site,source,ref};
}

test('A sealed bundle retains all immutable asset bytes',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);assert.equal((await verify(f.checkout,f.site)).files.length,17);});
test('The native playback port is required before a bundle can be sealed',async t=>{const f=await fixture(t);await rm(join(f.site,'display-frame.mjs'));await assert.rejects(seal(f.checkout,f.site),/missing display-frame.mjs/);});
test('Empty deployment metadata is excluded explicitly before immutable asset admission',async t=>{
 const f=await fixture(t);await writeFile(join(f.site,'.nojekyll'),'');
 assert.deepEqual(await prepareLocalAssets(f.site),{excludedDeploymentMarkers:['.nojekyll']});
 assert.deepEqual(await prepareLocalAssets(f.site),{excludedDeploymentMarkers:[]});
 await seal(f.checkout,f.site);await verify(f.checkout,f.site);
});
test('Unexpected deployment metadata cannot be silently deleted',async t=>{
 const f=await fixture(t);await writeFile(join(f.site,'.nojekyll'),'unexpected');
 await assert.rejects(prepareLocalAssets(f.site),/unexpected deployment marker/);
 assert.equal(await readFile(join(f.site,'.nojekyll'),'utf8'),'unexpected');
});
test('Editorial and native-shell changes preserve the renderer fingerprint',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);await writeFile(join(f.checkout,'README.md'),'Edited guide');await mkdir(join(f.checkout,'ios'));await writeFile(join(f.checkout,'ios','Surface.swift'),'native shell');await verify(f.checkout,f.site);});
test('An owned uncommitted source change cannot reuse a committed bundle',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);const reference=await fingerprint(f.checkout,f.ref);await writeFile(join(f.source,'table.mjs'),'changed production');assert.notEqual((await fingerprint(f.checkout)).inputFingerprint,reference.inputFingerprint);await assert.rejects(verify(f.checkout,f.site),/owned production inputs changed/);});
test('Untracked production inputs are refused',async t=>{const f=await fixture(t);await writeFile(join(f.source,'new.mjs'),'new production');await assert.rejects(fingerprint(f.checkout),/untracked production input/);});
test('Changed, missing and additional assets are refused',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);await writeFile(join(f.site,'table.css'),'tampered');await assert.rejects(verify(f.checkout,f.site),/packaged bytes/);await rm(join(f.site,'table.css'));await assert.rejects(verify(f.checkout,f.site),/missing table.css/);});
test('Unlisted assets and missing manifests cannot pass admission',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);await writeFile(join(f.site,'foreign.mjs'),'foreign');await assert.rejects(verify(f.checkout,f.site),/packaged bytes/);await rm(join(f.site,'bundle-provenance.json'));await assert.rejects(verify(f.checkout,f.site),/ENOENT/);});
test('Forged fingerprints and source inventories cannot pass admission',async t=>{const f=await fixture(t);await seal(f.checkout,f.site);const path=join(f.site,'bundle-provenance.json');const manifest=JSON.parse(await readFile(path));manifest.inputs=[];await writeFile(path,JSON.stringify(manifest));await assert.rejects(verify(f.checkout,f.site),/owned production inputs/);});

test('A tracked source under an escaping directory link is refused',async t=>{const f=await fixture(t);const foreign=join(f.checkout,'..','outside');await mkdir(foreign);await writeFile(join(foreign,'table.mjs'),'production\n');await rm(f.source,{recursive:true});await symlink(foreign,f.source,'junction');await assert.rejects(fingerprint(f.checkout),/source escapes checkout/);});

test('The committed bid viewport adapter is required by native bundles',async t=>{const f=await fixture(t);await rm(join(f.site,'bid-viewport.mjs'));await assert.rejects(seal(f.checkout,f.site),/missing bid-viewport.mjs/);});

test('Manifest line endings preserve cross-platform identity while changed contents do not',async t=>{
 const f=await fixture(t),directory=join(f.checkout,'atf-ui-browser/pages/web');await mkdir(directory,{recursive:true});
 const file=join(directory,'manifest.webmanifest');await writeFile(file,'{\n"scope":"./"\n}\n');
 execFileSync('git',['-C',f.checkout,'add','.']);
 const reference=await fingerprint(f.checkout);
 await writeFile(file,'{\r\n"scope":"./"\r\n}\r\n');
 assert.deepEqual(await fingerprint(f.checkout),reference);
 await writeFile(file,'{\n"scope":"/"\n}\n');
 assert.notEqual((await fingerprint(f.checkout)).inputFingerprint,reference.inputFingerprint);
});
