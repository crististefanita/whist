import assert from 'node:assert/strict';
import test from 'node:test';
import {tableContinuity} from './table-continuity.mjs';
const rectangle=[10,20,50,70],card=(face,x=10)=>({face,lifting:false,rectangle:[x,20,50,70]});
const sample=()=>({hand:'Hand 1',regions:{header:rectangle,'.board':rectangle,'.hand':rectangle},seats:[{rectangle}],handFaces:[card('A♠'),card('K♥',40)],played:[]});

function phaseTrace(players){
 const seatFrames=Array.from({length:players},(_,index)=>({
  player:`Player ${index+1}`,
  rectangle:[20+index*13,80+(index%2)*12,70,54]
 }));
 const regions={header:[0,0,280,90],'.board':[35,180,210,180],'.hand':[0,430,280,120]};
 const create=(phase,handFaces,played=[])=>({
  hand:'Hand 1',phase,regions:structuredClone(regions),
  seats:structuredClone(seatFrames),handFaces,played
 });
 const initial=[card('A♠',10),card('K♥',40)];
 const recentered=[card('K♥',25)];
 return [
  create('bidding',initial),
  create('ai-action',initial),
  create('human-turn',initial),
  create('human-card-deposited',recentered,[{key:'0/A♠',rectangle:[115,230,50,70]}]),
  create('trick-collected',recentered)
 ];
}

function assertNoUnexpectedFrameMotion(trace){
 const result=tableContinuity(trace);
 if(result.maxFrameDelta!==0)throw new Error(`Frame geometry changed by ${result.maxFrameDelta} layout units`);
 return result;
}

test('an accepted card removal may recenter the remaining fan only at its deposited-face boundary',()=>{
 const a=sample(),b=sample(),c=sample(),d=sample();
 b.handFaces=[card('K♥',40)];c.handFaces=[card('K♥',25)];c.played=[{key:'0/A♠',rectangle}];d.handFaces=[card('K♥',25)];
 assert.deepEqual(tableContinuity([a,b,c,d]),{maxFrameDelta:0,maxPlacedDelta:0,maxHandDelta:0,acceptedRemovals:1});
 console.log('Table continuity oracle observations: explicit removal boundary permits recentering while AI drift remains measurable');
});
test('ordinary AI changes cannot hide one unit of hand, frame or deposited-card drift',()=>{
 for(const role of ['hand','frame','played']){
  const a=sample(),b=sample();a.played=[{key:'1/Q♦',rectangle}];b.played=[{key:'1/Q♦',rectangle:[...rectangle]}];
  if(role==='hand')b.handFaces[0].rectangle[0]++;if(role==='frame')b.seats=[{rectangle:[11,20,50,70]}];if(role==='played')b.played[0].rectangle[0]++;
  const result=tableContinuity([a,b]);assert.equal(result[role==='hand'?'maxHandDelta':role==='frame'?'maxFrameDelta':'maxPlacedDelta'],1);
 }
});
test('player frames stay fixed across bidding, AI handoff, human play and collection for three to six seats',()=>{
 const players=[3,4,5,6],phases=['bidding','ai-action','human-turn','human-card-deposited','trick-collected'];
 const observations=players.map(count=>{
  const trace=phaseTrace(count),result=assertNoUnexpectedFrameMotion(trace);
  assert.equal(result.maxPlacedDelta,0,`${count} seats: a settled deposited face keeps its location`);
  assert.equal(result.maxHandDelta,0,`${count} seats: the remaining fan is stable after the confirmed card removal`);
  assert.equal(result.acceptedRemovals,1,`${count} seats: only the deposited human card authorizes recentering`);
  const mutated=structuredClone(trace);
  mutated[1].seats[count-1].rectangle[0]++;
  assert.throws(()=>assertNoUnexpectedFrameMotion(mutated),/Frame geometry changed by 1 layout units/,
   `${count} seats: one-unit phase drift must fail the acceptance oracle`);
  return {players:count,phases,stableFrames:result.maxFrameDelta,stableDepositedFaces:result.maxPlacedDelta,
   stableRemainingHand:result.maxHandDelta,acceptedHumanRemovals:result.acceptedRemovals,oneUnitDriftRejected:true};
 });
 console.log('Table phase stability observations: '+JSON.stringify(observations));
 assert.equal(observations.length,4);
});
test('empty, malformed and unconfirmed-removal traces cannot pass silently',()=>{
 assert.throws(()=>tableContinuity([]),TypeError);const a=sample(),b=sample();b.handFaces=[card('K♥',25)];
 assert.throws(()=>tableContinuity([a,b]),/lacks its deposited/);b.handFaces=sample().handFaces;b.seats=[{rectangle:[null,20,50,70]}];assert.throws(()=>tableContinuity([a,b]),/finite rectangle/);
});
