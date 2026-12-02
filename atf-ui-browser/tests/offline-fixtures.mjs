import {createHash, webcrypto} from 'node:crypto';
import {readFile, mkdir, writeFile} from 'node:fs/promises';
import {join} from 'node:path';
import vm from 'node:vm';

export const digest = bytes => createHash('sha256').update(bytes).digest('hex');
export const scope = 'https://example.test/whist/';

export async function makeSite(directory) {
  await mkdir(directory, {recursive:true});
  const manifest = {id:'./', start_url:'./', scope:'./', display:'standalone', icons:[192,512].map(size =>
    ({src:`icon-${size}.png`, sizes:`${size}x${size}`, type:'image/png'}))};
  for (const [name,text] of Object.entries({'index.html':'<html>Whist</html>', 'web-app.mjs':'export {};',
    'whist-engine.mjs':'export {};', 'engine-worker.mjs':'postMessage("ready");',
    'manifest.webmanifest':JSON.stringify(manifest)})) await writeFile(join(directory,name),text);
  // Only header dimensions are relevant to the packaging contract; these are not visual fixtures.
  for (const size of [192,512]) {
    const header=Buffer.alloc(24); Buffer.from('89504e470d0a1a0a','hex').copy(header);
    header.writeUInt32BE(size,16); header.writeUInt32BE(size,20);
    await writeFile(join(directory,`icon-${size}.png`),header);
  }
}

export async function workerFixture() {
  const bytes = new Map([['index.html','<html>Whist</html>'],['engine.mjs','export const version=1;']]);
  const files=[...bytes].map(([path,value])=>({path, bytes:Buffer.byteLength(value), sha256:digest(value)}));
  const inventory={buildId:'current-build', files};
  const template=await readFile(new URL('../pages/offline-worker.template.js',import.meta.url),'utf8');
  const handlers=new Map(), storage=new Map(), requests=[], intercepted=[];
  const controls={offline:false, corrupt:null, failPut:false};
  const cacheName='card-table-web:/whist/:current-build';
  const caches={
    async has(key){return storage.has(key);}, async keys(){return [...storage.keys()];},
    async delete(key){return storage.delete(key);},
    async open(key){
      if(!storage.has(key))storage.set(key,new Map()); const saved=storage.get(key);
      return {async put(url,response){if(controls.failPut)throw Error('Quota exceeded');saved.set(String(url),response.clone());},
        async match(url){return saved.get(String(url))?.clone();}};
    }
  };
  const fetch=async request=>{
    const url=new URL(typeof request==='string'?request:request.url); requests.push(url.href);
    if(controls.offline)throw Error('Network unavailable');
    const path=url.pathname.slice('/whist/'.length), value=bytes.get(path);
    return value===undefined?new Response('Not found',{status:404}):
      new Response(controls.corrupt===path?'unexpected version':value);
  };
  vm.runInNewContext(template.replace('@@OFFLINE_MANIFEST@@',JSON.stringify(inventory)),
    {self:{registration:{scope},addEventListener:(name,fn)=>handlers.set(name,fn)},
      caches, fetch, Request,Response,URL,crypto:webcrypto,Uint8Array,Map});
  const event=async(name,extra={})=>{
    let pending;
    handlers.get(name)({...extra,waitUntil:value=>{pending=value;},respondWith:value=>{pending=value;intercepted.push(name);}});
    return await pending;
  };
  const request=async(path,options={})=>event('fetch',{request:{url:new URL(path,scope).href,method:'GET',mode:'cors',...options}});
  return {bytes,storage,requests,controls,cacheName,caches,event,request,intercepted,
    async status(type='CARD_TABLE_OFFLINE_STATUS'){let result;await event('message',{data:{type},
      ports:[{postMessage:value=>{result=JSON.parse(JSON.stringify(value));}}]});return result;}};
}
