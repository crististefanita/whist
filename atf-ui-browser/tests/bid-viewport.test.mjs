import assert from 'node:assert/strict';
import test from 'node:test';
import {centerInitialBid} from '../src/main/web/bid-viewport.mjs';

function fixture(scale = 1) {
  let scroll = 0;
  const choice = {getBoundingClientRect:()=>({left:(450-scroll)*scale,width:40*scale})};
  const strip = {isConnected:true,clientWidth:200,querySelector:()=>choice,
    getBoundingClientRect:()=>({left:0,width:200*scale}),
    get scrollLeft(){return scroll;},set scrollLeft(value){scroll=Math.max(0,Math.min(700,value));}};
  const board = {isConnected:true,querySelector:()=>strip,contains:node=>node===strip};
  return {board,strip};
}

test('the initial recommendation is centered after committed layout resets staging scroll',async()=>{
  const {board,strip}=fixture();strip.scrollLeft=125;
  assert.equal(await centerInitialBid(board,async()=>{strip.scrollLeft=0;}),true);
  assert.equal(strip.scrollLeft,370);
});
test('CSS zoom preserves the same logical scroll result',async()=>{
  for(const scale of [.75,1,1.25,2]){
    const {board,strip}=fixture(scale);await centerInitialBid(board,async()=>{});
    assert.equal(strip.scrollLeft,370);
  }
});
test('non-overflowing controls need no frame or scroll mutation',async()=>{
  let frames=0;assert.equal(await centerInitialBid({querySelector:()=>null},async()=>frames++),false);
  assert.equal(frames,0);
});
test('late frames cannot scroll detached or replaced controls',async()=>{
  for(const replace of [false,true]){
    const {board,strip}=fixture();
    await centerInitialBid(board,async()=>{if(replace)board.contains=()=>false;else board.isConnected=false;});
    assert.equal(strip.scrollLeft,0);
  }
});
test('unmeasured strips and absent selections preserve their scroll state',async()=>{
  for(const absent of [false,true]){
    const {board,strip}=fixture();strip.scrollLeft=80;
    if(absent)strip.querySelector=()=>null;else strip.clientWidth=0;
    assert.equal(await centerInitialBid(board,async()=>{}),false);assert.equal(strip.scrollLeft,80);
  }
});
test('an already centered selection remains stable and manual scrolling has no observer',async()=>{
  const {board,strip}=fixture();strip.scrollLeft=370;
  assert.equal(await centerInitialBid(board,async()=>{}),false);
  strip.scrollLeft=40;await Promise.resolve();assert.equal(strip.scrollLeft,40);
});
