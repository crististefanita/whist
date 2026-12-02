import assert from 'node:assert/strict';
import {mkdir,writeFile} from 'node:fs/promises';
import {resolve,join} from 'node:path';
import {fileURLToPath} from 'node:url';
import {registerOfflineApp} from '../src/main/web/web-app.mjs';
import {workerFixture,scope} from './offline-fixtures.mjs';

export async function verifyOfflineDelivery() {
  const checks=[];
  async function check(id,name,preconditions,exercise){
    const assertions=[],started=performance.now();
    const recorded=value=>value===undefined?'[undefined]':value===null?'[null]':value;
    const equal=(name,observed,expected)=>{let passed=true;try{assert.deepEqual(observed,expected);}catch{passed=false;}
      assertions.push({name,expected:recorded(expected),observed:recorded(observed),passed});assert.deepEqual(observed,expected,name);};
    const rejects=async(name,action,pattern)=>{let message='No rejection';try{await action();}catch(error){message=error.message;}
      const passed=pattern.test(message);assertions.push({name,expected:String(pattern),observed:message,passed});assert.ok(passed,name);};
    let failure;
    try{await exercise(equal,rejects);}catch(error){failure=error.stack;}
    const status=failure?'FAIL':'PASS';
    checks.push({id,name,status,expected:preconditions,observed:{assertions,failure},steps:[{
      id:'VERIFY',name,keyword:'THEN',source:'ACTION',action:'Exercise the real delivery adapter with controlled network/cache boundaries',
      url:scope,status,durationMillis:Math.round(performance.now()-started),before:preconditions,
      after:{assertions,failure},assertions:assertions.length?assertions:[{name:'Exercise completes',expected:'No error',observed:failure,passed:false}]}]});
  }
  await check('OFFLINE-01','Complete cache survives network loss',{assets:2,network:'online then offline'},async equal=>{
    const f=await workerFixture();await f.event('install');await f.event('activate');f.controls.offline=true;
    equal('Readiness checks every cached byte',(await f.status()).ready,true);
    equal('Navigation serves the verified entry point',await(await f.request('./',{mode:'navigate'})).text(),f.bytes.get('index.html'));
    equal('Version query serves the same engine',await(await f.request('engine.mjs?v=123')).text(),f.bytes.get('engine.mjs'));
    equal('No network fallback is needed',f.requests.length,2);
  });
  await check('OFFLINE-02','Mixed deployment cannot replace a complete installation',{existing:'previous-build',download:'corrupt engine'},async(equal,rejects)=>{
    const f=await workerFixture();f.storage.set('card-table-web:/whist/:previous-build',new Map());f.controls.corrupt='engine.mjs';
    await rejects('Installation refuses changed bytes',()=>f.event('install'),/identity changed/);
    equal('Previous installation remains',await f.caches.keys(),['card-table-web:/whist/:previous-build']);
  });
  await check('OFFLINE-03','Quota failure removes only the incomplete new cache',{existing:'previous-build',write:'quota failure'},async(equal,rejects)=>{
    const f=await workerFixture();f.storage.set('card-table-web:/whist/:previous-build',new Map());f.controls.failPut=true;
    await rejects('Failed cache write is reported',()=>f.event('install'),/Quota/);
    equal('Previous installation remains',await f.caches.keys(),['card-table-web:/whist/:previous-build']);
  });
  await check('OFFLINE-04','Activation isolates each game project',{oldWhist:true,rentz:true},async equal=>{
    const f=await workerFixture();f.storage.set('card-table-web:/whist/:old',new Map());f.storage.set('card-table-web:/rentz/:old',new Map());
    await f.event('install');await f.event('activate');
    equal('Only obsolete Whist bytes are retired',(await f.caches.keys()).sort(),['card-table-web:/rentz/:old',f.cacheName].sort());
  });
  await check('OFFLINE-05','Private commands and other projects bypass the static cache',{requests:['POST engine','api/state','rentz/','other origin']},async equal=>{
    const f=await workerFixture();await f.event('install');
    for(const [path,options]of [['engine.mjs',{method:'POST'}],['api/state',{}],['../rentz/',{}],['https://other.test/whist/',{}]])
      equal('Request is not intercepted: '+path,await f.request(path,options),undefined);
    equal('Only static installation assets touched the network',f.requests.length,2);
  });
  await check('OFFLINE-06','Corrupt assets are repaired only with identical build bytes',{cached:'corrupt engine',network:'current then changed'},async equal=>{
    const f=await workerFixture();await f.event('install');const saved=f.storage.get(f.cacheName),url=scope+'engine.mjs';
    saved.set(url,new Response('corrupt'));equal('Corruption makes readiness false',(await f.status()).ready,false);
    equal('Current bytes repair the asset',await(await f.request('engine.mjs')).text(),f.bytes.get('engine.mjs'));
    equal('Repaired installation is complete',(await f.status()).ready,true);
    saved.set(url,new Response('corrupt'));f.controls.corrupt='engine.mjs';
    equal('New deployment cannot mix runtime versions',(await f.request('engine.mjs')).status,503);
  });
  await check('OFFLINE-07','Whole-cache eviction falls back online without inventing offline readiness',{cache:'evicted',network:'online'},async equal=>{
    const f=await workerFixture();equal('Readiness is false',(await f.status()).ready,false);
    equal('Online entry point remains available',await(await f.request('index.html')).text(),f.bytes.get('index.html'));
    equal('No partial installation is created',await f.caches.keys(),[]);
  });
  await check('OFFLINE-08','Native HTTP and unrelated pages never register a worker',{native:'http://localhost:47913/session/',foreign:'https://other.test/'},async equal=>{
    let calls=0;const navigator={serviceWorker:{register(){calls++;throw Error('Must not register');}}};
    equal('Native host stays independent',(await registerOfflineApp({moduleUrl:'http://localhost:47913/session/web-app.mjs',navigator})).status,'not-applicable');
    equal('Foreign origin is excluded',(await registerOfflineApp({moduleUrl:scope+'web-app.mjs',pageUrl:'https://other.test/',navigator})).status,'not-applicable');
    equal('Registration was never called',calls,0);
    equal('Unsupported browser stays playable',(await registerOfflineApp({moduleUrl:scope+'web-app.mjs',navigator:{}})).status,'unsupported');
  });
  function registrationFixture(response={scope,buildId:'current-build',ready:true}){
    const state={closed:0,calls:[]};let port;
    const active={postMessage(){queueMicrotask(()=>port.onmessage({data:response}));}};
    const registration={scope,active};
    return {state,registration,options:{moduleUrl:scope+'web-app.mjs',pageUrl:scope,navigator:{serviceWorker:{async register(...args){state.calls.push(args);return registration;}}},
      timeoutMs:40,channel(){port={close(){state.closed++;}};return{port1:port,port2:{close(){state.closed++;}}};}}};
  }
  await check('OFFLINE-09','Secure installation is scoped and acknowledges complete bytes',{page:scope,worker:'active'},async equal=>{
    const f=registrationFixture();equal('Readiness is returned',await registerOfflineApp(f.options),{status:'ready',buildId:'current-build',pendingUpdate:false});
    equal('Scope remains the project directory',f.state.calls[0][1],{scope,updateViaCache:'none'});
    equal('Both message ports are closed',f.state.closed,2);
  });
  await check('OFFLINE-10','Scope mismatch and invalid worker responses are rejected',{registration:'foreign scope',response:'invalid identity'},async(equal,rejects)=>{
    const f=registrationFixture();f.registration.scope='https://example.test/';
    await rejects('Broader scope is rejected',()=>registerOfflineApp(f.options),/Unexpected.*scope/);
    const bad=registrationFixture({scope,ready:'yes'});
    await rejects('Malformed readiness is rejected',()=>registerOfflineApp(bad.options),/Invalid offline application/);
    equal('Malformed response still closes ports',bad.state.closed,2);
  });
  await check('OFFLINE-11','Interrupted readiness releases resources and preserves the original error',{worker:'unresponsive then throwing'},async(equal,rejects)=>{
    const f=registrationFixture();f.registration.active.postMessage=()=>{};
    await rejects('Missing acknowledgment times out',()=>registerOfflineApp(f.options),/readiness timed out/);
    equal('Timed-out ports close',f.state.closed,2);
    const bad=registrationFixture();bad.registration.active.postMessage=()=>{throw Error('Original channel failure');};
    await rejects('Original cause remains visible',()=>registerOfflineApp(bad.options),/Original channel failure/);
    equal('Failed ports close',bad.state.closed,2);
  });
  await check('OFFLINE-12','Failed installation removes its state listener',{worker:'redundant'},async(equal,rejects)=>{
    const f=registrationFixture();delete f.registration.active;let removed=0;
    f.registration.installing={state:'redundant',addEventListener(){},removeEventListener(){removed++;}};
    await rejects('Redundant installation is rejected',()=>registerOfflineApp(f.options),/installation failed/);
    equal('Listener is released',removed,1);
  });
  await check('OFFLINE-13','Online reopening rebuilds a wholly evicted cache',{worker:'already active',cache:'evicted',network:'online then offline'},async equal=>{
    const f=await workerFixture();await f.event('install');f.storage.delete(f.cacheName);
    equal('Read-only status does not invent readiness',(await f.status()).ready,false);
    equal('Explicit preparation restores the complete cache',(await f.status('CARD_TABLE_OFFLINE_PREPARE')).ready,true);
    f.controls.offline=true;
    equal('Rebuilt cache serves the engine offline',await(await f.request('engine.mjs')).text(),f.bytes.get('engine.mjs'));
  });
  await check('OFFLINE-14','Eviction between install and activation cannot retire the previous build',{previous:'complete',current:'evicted before activation'},async(equal,rejects)=>{
    const f=await workerFixture();f.storage.set('card-table-web:/whist/:previous',new Map());
    await f.event('install');f.storage.delete(f.cacheName);
    await rejects('Activation refuses an incomplete installation',()=>f.event('activate'),/incomplete before activation/);
    equal('The previous cache remains intact',await f.caches.keys(),['card-table-web:/whist/:previous']);
  });
  return checks;
}
if(process.argv[1]&&resolve(process.argv[1])===fileURLToPath(import.meta.url)){
  const output=resolve(process.argv[2]??'');if(!process.argv[2])throw Error('External evidence directory required');
  await mkdir(output,{recursive:true});const checks=await verifyOfflineDelivery();
  await writeFile(join(output,'browser-checks.json'),JSON.stringify(checks,null,2)+'\n');
  for(const check of checks)console.log(check.status+' '+check.id+' '+check.name);
  if(checks.some(check=>check.status!=='PASS'))process.exitCode=1;
}
