import fs from 'node:fs/promises';
import path from 'node:path';
import crypto from 'node:crypto';
import {validateGame} from './whist-corpus.mjs';
import {publishDirectory,writeFreshFile} from '../qualification/atomic-directory.mjs';
const hash=bytes=>crypto.createHash('sha256').update(bytes).digest('hex');
function check(ok,message){if(!ok)throw new Error(message);}
export function traceHash(game){
 return hash(JSON.stringify([game.rules,game.hands.map(h=>[h.size,h.dealer,h.trump,h.turnedCard,h.deal,h.bids,h.tricks,h.scores]),game.finalScores]));
}
function role(controller){
 if(['point_greedy','point_covers','safe_greedy','safe_covers'].includes(controller))return 'independent';
 return /independent/i.test(controller)?'independent':/expert/i.test(controller)?'expert':'other';
}
export function lessons(game){
 check(game.partition==='development','Active learning accepts development only');
 const tokens=new Set();
 for(const hand of game.hands){
  if(hand.size<2||hand.size>8)continue;
  const bidSum=hand.bids.reduce((s,b)=>s+b.bid,0);
  for(const score of hand.scores){
   const seat=score.seat,r=role(game.players[seat].controller),delta=score.won-score.bid;
   const outcome=delta===0?'exact':delta<0?'under':'over';
   const shape=hand.deal[seat].cards.reduce((counts,c)=>(counts['SHCD'.indexOf(c.at(-1))]++,counts),[0,0,0,0]);
   const trump=hand.trump==='NT'?'NT':shape['SHCD'.indexOf(hand.trump)]===0?'void':shape['SHCD'.indexOf(hand.trump)]===1?'one':'many';
   const bid=score.bid===0?'zero':score.bid===hand.size?'all':score.bid===1?'one':'middle';
   const order=hand.bids.findIndex(b=>b.seat===seat);
   tokens.add([r,hand.size,outcome,bid,trump].join('/'));
   tokens.add([r,hand.size,'auction',order,bidSum<hand.size?'underbook':'overbook',outcome].join('/'));
   if(Math.abs(delta)>=2)tokens.add([r,hand.size,'large-error',outcome].join('/'));
   if(score.series!==0)tokens.add([r,hand.size,'series',Math.sign(score.series),outcome].join('/'));
   if(shape.filter(n=>n===0).length>=2)tokens.add([r,hand.size,'two-voids',outcome].join('/'));
  }
 }
 return [...tokens].sort();
}
function uniqueTraceCandidates(entries,protectedIds){
 const byId=new Map(entries.map(entry=>[entry.id,entry]));
 for(const id of protectedIds)check(byId.has(id),'Missing protected regression origin '+id);
 const protectedSet=new Set(protectedIds),groups=new Map();
 for(const entry of entries){const group=groups.get(entry.traceHash)??[];group.push(entry);groups.set(entry.traceHash,group);}
 return [...groups.values()].map(group=>{
  group.sort((left,right)=>left.id.localeCompare(right.id));
  return {...group[0],aliases:group.map(entry=>entry.id),protected:group.some(entry=>protectedSet.has(entry.id))};
 }).sort((left,right)=>left.traceHash.localeCompare(right.traceHash));
}
function lessonFrequencies(candidates){
 const frequency=new Map();
 for(const candidate of candidates)for(const token of candidate.lessons)
  frequency.set(token,(frequency.get(token)??0)+1);
 return frequency;
}
function addCandidate(candidate,remaining,selected,covered){
 remaining.delete(candidate);
 selected.push({...candidate,newLessons:candidate.lessons.filter(token=>!covered.has(token))});
 for(const token of candidate.lessons)covered.add(token);
}
function mostValuableCandidate(remaining,covered,frequency){
 let best=null,value=0;
 for(const candidate of remaining){
  const score=candidate.lessons.reduce((sum,token)=>sum+(covered.has(token)?0:1/Math.sqrt(frequency.get(token))),0);
  if(score>value+1e-12){value=score;best=candidate;}
 }
 return best;
}
function lessonCounts(candidates){
 const counts=new Map();
 for(const candidate of candidates)for(const token of candidate.lessons)counts.set(token,(counts.get(token)??0)+1);
 return counts;
}
function bestCoverageExchange(selected,candidates,counts){
 const chosen=new Set(selected.map(candidate=>candidate.traceHash));
 const prospects=candidates.filter(candidate=>!chosen.has(candidate.traceHash)).map(entry=>({
  entry,tokens:new Set(entry.lessons),added:entry.lessons.filter(token=>!counts.has(token)).length
 })).filter(prospect=>prospect.added>0);
 let best=null,gain=0;
 for(let index=0;index<selected.length;index++)if(!selected[index].protected){
  const lost=selected[index].lessons.filter(token=>counts.get(token)===1);
  for(const prospect of prospects){
   const delta=prospect.added-lost.filter(token=>!prospect.tokens.has(token)).length;
   if(delta>gain){gain=delta;best={index,entry:prospect.entry};}
  }
 }
 return best;
}
function replaceCandidate(selected,counts,exchange){
 for(const token of selected[exchange.index].lessons){
  const count=counts.get(token)-1;if(count)counts.set(token,count);else counts.delete(token);
 }
 for(const token of exchange.entry.lessons)counts.set(token,(counts.get(token)??0)+1);
 selected[exchange.index]=exchange.entry;
}
function attributeFirstCoverage(selected){
 const covered=new Set();
 const attributed=[];
 for(const candidate of selected){
  attributed.push({...candidate,newLessons:candidate.lessons.filter(token=>!covered.has(token))});
  for(const token of candidate.lessons)covered.add(token);
 }
 return {selected:attributed,covered};
}
/** Rarity cover followed by bounded one-for-one exchanges. No change to protected origins or cap. */
export function selectGames(entries,{maxGames=100,protectedIds=[]}={}){
 check(Number.isSafeInteger(maxGames)&&maxGames>0,'Positive integral maxGames required');
 const candidates=uniqueTraceCandidates(entries,protectedIds),frequency=lessonFrequencies(candidates);
 const remaining=new Set(candidates),covered=new Set(),selected=[];
 for(const candidate of candidates)if(candidate.protected)addCandidate(candidate,remaining,selected,covered);
 check(selected.length<=maxGames,'Protected games exceed active limit');
 while(selected.length<maxGames){
  const candidate=mostValuableCandidate(remaining,covered,frequency);
  if(!candidate)break;
  addCandidate(candidate,remaining,selected,covered);
 }
 const optimized=selected.map(candidate=>({...candidate})),counts=lessonCounts(optimized);
 let exchangeImprovements=0;
 while(counts.size<frequency.size){
  const exchange=bestCoverageExchange(optimized,candidates,counts);
  if(!exchange)break;
  replaceCandidate(optimized,counts,exchange);exchangeImprovements++;
 }
 const result=attributeFirstCoverage(optimized);
 return {selected:result.selected,exchangeImprovements,uniqueTraces:candidates.length,lessonCount:frequency.size,
  coveredLessons:result.covered.size,missingLessons:[...frequency.keys()].filter(token=>!result.covered.has(token)).sort()};
}
export async function curate(archive,output,options={},publication={}){
 const began=performance.now();archive=path.resolve(archive);output=path.resolve(output);
 check(output!==archive&&!output.startsWith(archive+path.sep),'Active corpus must be separate from immutable archive');
 return publishDirectory(output,async(staging,io)=>{
 await io.mkdir(path.join(staging,'games'));
 const directory=path.join(archive,'games','development'),entries=[];
 for(const name of (await fs.readdir(directory)).filter(n=>n.endsWith('.json')).sort()){
  const bytes=await fs.readFile(path.join(directory,name)),g=JSON.parse(bytes);
  check(g.partition==='development','Partition mismatch '+name);check(name===g.id+'.json','Filename identity mismatch');
  validateGame(g);
  entries.push({id:g.id,file:'games/development/'+name,sha256:hash(bytes),bytes:bytes.length,seed:g.seed,
   players:g.rules.players,traceHash:traceHash(g),lessons:lessons(g)});
  if(entries.length%250===0)console.log('Validated development archive: '+entries.length);
 }
 const selection=selectGames(entries,options),active=[];
 for(const e of selection.selected){
  const bytes=await fs.readFile(path.join(archive,e.file));check(hash(bytes)===e.sha256,'Archive changed during curation '+e.id);
  const file='games/'+e.id+'.json';await writeFreshFile(path.join(staging,file),bytes,io);
  active.push({...e,file,archiveFile:e.file});
 }
 const selectedHashes=new Set(active.map(e=>e.traceHash));
 const manifest={schemaVersion:1,partition:'development',purpose:'Small teaching set of observed outcomes; not optimal-action labels or evaluation evidence.',archive,archiveMutation:'NONE: redundant records stay in archival storage; ordinary learning reads this explicit active manifest only.',maxGames:options.maxGames??100,sourceGames:entries.length,sourceBytes:entries.reduce((n,e)=>n+e.bytes,0),activeGames:active.length,activeBytes:active.reduce((n,e)=>n+e.bytes,0),uniqueTraces:selection.uniqueTraces,lessonCount:selection.lessonCount,coveredLessons:selection.coveredLessons,missingLessons:selection.missingLessons,exchangeImprovements:selection.exchangeImprovements,heldout:'Never read or copied by curator',protectedIds:[...(options.protectedIds??[])],selection:'Protected regression origins, deterministic rarity-weighted set cover, then strictly improving one-for-one exchanges over2..8-card lessons. Protected traces and the cap never change; remaining gaps are disclosed.',elapsedMilliseconds:performance.now()-began,games:active};
 const inventory=entries.map(e=>({id:e.id,file:e.file,sha256:e.sha256,traceHash:e.traceHash,disposition:active.some(a=>a.id===e.id)?'ACTIVE_COPY':selectedHashes.has(e.traceHash)?'ARCHIVE_DUPLICATE':'ARCHIVE_REDUNDANT_OR_CAP',reason:selectedHashes.has(e.traceHash)?'Exact trace represented in active set':'No additional selected lesson within declared cap'}));
 await writeFreshFile(path.join(staging,'archive-inventory.json'),JSON.stringify(inventory,null,2)+'\n',io);
 await writeFreshFile(path.join(staging,'manifest.json'),JSON.stringify(manifest,null,2)+'\n',io);
 return manifest;
 },{...publication,forbiddenRoots:[archive]});
}
export async function readActiveGame(folder,manifest,entry){
 check(manifest.schemaVersion===1&&manifest.partition==='development','Development active manifest required');
 check(manifest.games.length===manifest.activeGames,'Active inventory count mismatch');
 check(manifest.games.some(e=>e.id===entry.id&&e.sha256===entry.sha256&&e.file===entry.file),'Game absent from active manifest');
 check(entry.file==='games/'+entry.id+'.json'&&/^[a-zA-Z0-9_.-]+$/.test(entry.id),'Unsafe active game path');
 const bytes=await fs.readFile(path.join(folder,entry.file));check(hash(bytes)===entry.sha256,'Active game hash mismatch');
 const game=JSON.parse(bytes);check(game.id===entry.id&&game.partition==='development','Active identity/partition mismatch');return {game,bytes};
}
export async function loadActiveGame(folder,manifest,entry){
 const {game}=await readActiveGame(folder,manifest,entry);validateGame(game);return game;
}
export async function resolveActivePointer(pointerFile){
 const pointer=JSON.parse(await fs.readFile(pointerFile));check(pointer.schemaVersion===1&&pointer.partition==='development','Development active pointer required');
 check(typeof pointer.folder==='string'&&path.isAbsolute(pointer.folder),'Absolute active folder required');
 const bytes=await fs.readFile(path.join(pointer.folder,'manifest.json'));check(hash(bytes)===pointer.manifestSha256,'Active manifest hash mismatch');
 const manifest=JSON.parse(bytes);check(manifest.partition==='development','Heldout cannot be an active learning pointer');return {folder:pointer.folder,manifest};
}
if(process.argv[1]?.replaceAll('\\','/').endsWith('/whist-active-corpus.mjs')){
 try{const [command,archive,output,limit,protectedFile]=process.argv.slice(2);if(command==='curate'&&archive&&output){const protectedIds=protectedFile?JSON.parse(await fs.readFile(protectedFile)):[];check(Array.isArray(protectedIds)&&protectedIds.every(x=>typeof x==='string'),'Protected IDs must be a JSON string array');const m=await curate(archive,output,{maxGames:Number(limit??100),protectedIds});console.log(JSON.stringify({...m,games:undefined},null,2));}
 else if((command==='verify'&&archive)||command==='verify-current'){const config=command==='verify-current'?JSON.parse(await fs.readFile(archive??new URL('../../../../config/learning-corpus.json', import.meta.url))):null;const resolved=config?await resolveActivePointer(config.activePointer):{folder:archive,manifest:JSON.parse(await fs.readFile(path.join(archive,'manifest.json')))};const m=resolved.manifest;for(const e of m.games)await loadActiveGame(resolved.folder,m,e);console.log(JSON.stringify({status:'PASS',activeGames:m.activeGames,activeBytes:m.activeBytes,lessons:m.coveredLessons,missing:m.missingLessons.length}));}
 else throw new Error('Usage: whist-active-corpus.mjs curate <archive> <fresh-active> [maxGames] [protected-ids.json] | verify <active>');}catch(e){console.error(e.stack);process.exitCode=1;}
}
