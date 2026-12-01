import {readFile,mkdir,writeFile} from 'node:fs/promises';
import {resolve,join} from 'node:path';
import {pathToFileURL} from 'node:url';
import {verifyLocalGameConformance} from '../../atf-ui-browser/tests/local-game-conformance.mjs';
const [site,fixtureFile,output]=process.argv.slice(2);
if(!site||!fixtureFile||!output)throw Error('Supply site, shared fixture and external output');
const values=new Map();let sequence=0;
globalThis.localStorage={getItem:key=>values.get(key)??null,setItem:(key,value)=>values.set(key,value)};
globalThis.Worker=class {
 constructor(url){this.engine=import(pathToFileURL(join(resolve(site),'whist-engine.mjs')).href+'?instance='+ ++sequence).then(engine=>{engine.initialize(31,9);return engine;});}
 addEventListener(type,listener){if(type==='message')this.listener=listener;}
 async postMessage({id,path,values,profile}){const engine=await this.engine;this.listener({data:{id,...JSON.parse(engine.commandLocal(path,JSON.stringify(values),profile.name,profile.progress,profile.checkpoint,profile.rankings))}});}
};
const {localTransport}=await import(pathToFileURL(join(resolve(site),'local-transport.mjs')));
const fixture=JSON.parse(await readFile(fixtureFile,'utf8'));
const key='whistlab:pages:profile:v1';
const checks=await verifyLocalGameConformance({createTransport:()=>localTransport(),readRecord:()=>JSON.parse(values.get(key)),writeRecord:value=>values.set(key,JSON.stringify(value))},fixture);
await mkdir(output,{recursive:true});await writeFile(join(output,'shared-game-checks.json'),JSON.stringify({id:'SHARED-WHIST-LOCAL',runtime:'controlled Node Worker; real compiled shared engine',checks},null,2));
console.log('PASS: '+checks.length+' shared local-game comparisons');
