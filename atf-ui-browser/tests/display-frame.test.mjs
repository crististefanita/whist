import assert from 'node:assert/strict';
import test from 'node:test';
import {nextDisplayFrame, cardSuitText} from '../src/main/web/display-frame.mjs';

function clock(budget) {
  const state={frame:undefined,timer:undefined,cancelled:[],cleared:[]};
  return Object.assign(state,{__whistNativeFrameBudget:budget,performance:{now:()=>250},
    requestAnimationFrame:callback=>{state.frame=callback;return 12;},
    cancelAnimationFrame:id=>state.cancelled.push(id),
    setTimeout:(callback,delay)=>{assert.equal(delay,250);state.timer=callback;return 34;},
    clearTimeout:id=>state.cleared.push(id)});
}
test('ordinary browsers keep their frame callback without a fallback timer',async()=>{
  const c=clock(),done=nextDisplayFrame(c);assert.equal(c.timer,undefined);
  c.frame(16);assert.equal(await done,16);
});
test('native frames cancel the fallback and a late timer cannot finish twice',async()=>{
  const c=clock(250),done=nextDisplayFrame(c);c.frame(16);c.timer();
  assert.equal(await done,16);assert.deepEqual(c.cleared,[34]);assert.deepEqual(c.cancelled,[12]);
});
test('a suspended native frame clock drains accepted playback once and ignores late frames',async()=>{
  const c=clock(250),done=nextDisplayFrame(c);let completed=0;done.then(()=>completed++);
  c.timer();c.frame(999);assert.equal(await done,250);assert.equal(completed,1);
  assert.deepEqual(c.cancelled,[12]);
});
test('invalid optional native budgets fail before requesting a frame',()=>{
  for(const value of [0,-1,15,1001,NaN,Infinity,'250'])assert.throws(()=>nextDisplayFrame(clock(value)),RangeError);
});
test('card-face ink uses text presentation while card identities stay untouched',()=>{
  for(const suit of ['♠','♣','♥','♦'])for(const suffix of ['','\uFE0E','\uFE0F'])
    assert.equal(cardSuitText(suit+suffix),suit+'\uFE0E');
  assert.equal(cardSuitText('—'),'—');assert.throws(()=>cardSuitText(null),TypeError);
});

test('trump preserves the existing platform presentation without changing card-face ink',()=>{
 for(const suit of ['♠','♣','♥','♦'])for(const suffix of ['','\uFE0E','\uFE0F']){assert.equal(cardSuitText(suit+suffix,'trump'),suit+'\uFE0F');assert.equal(cardSuitText(suit+suffix),suit+'\uFE0E');}
 assert.throws(()=>cardSuitText('♠','unknown'),TypeError);
});
