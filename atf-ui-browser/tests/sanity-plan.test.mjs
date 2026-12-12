import assert from 'node:assert/strict';
import test from 'node:test';
import {tableSanityPlan,admitSanityContract,executeSanityPlan,recordSanityAction,verifySanityFrames} from './sanity-plan.mjs';

test('both adapters share ordered roles and stop at the original driver failure',async()=>{
 const roles=[];await executeSanityPlan(tableSanityPlan,role=>roles.push(role));
 assert.deepEqual(roles,tableSanityPlan.steps);console.log(roles.join('|'));
 const failure=new Error('original driver failure'),prefix=[];
 await assert.rejects(executeSanityPlan(tableSanityPlan,role=>{prefix.push(role);throw failure;}),e=>e===failure);
 assert.deepEqual(prefix,['bidding']);
});
test('a Web action timeout records its failed role, last state and original cause',async()=>{
 const steps=[],executed=[],cause=new Error('original DevTools cause');
 const before={at:1,bid:true,cards:1},after={at:2,bid:false,cards:1};
 const timeout=new Error('Fixture was not ready in 0 ms',{cause});
 await assert.rejects(executeSanityPlan(tableSanityPlan,step=>recordSanityAction({
  step,url:'https://example.test/whist/',steps,observe:()=>executed.length?after:before,
  run:()=>{executed.push(step);throw timeout;}})),error=>error===timeout&&error.cause===cause);
 assert.deepEqual(executed,['bidding']);
 assert.equal(steps.length,1);
 assert.equal(steps[0].id,'FAIL-bidding');
 assert.equal(steps[0].status,'FAIL');
 assert.deepEqual(steps[0].before,before);
 assert.deepEqual(steps[0].after.state,after);
 assert.equal(steps[0].after.observation,'after-failure');
 assert.match(steps[0].assertions[0].observed,/Fixture was not ready.*[\s\S]*original DevTools cause/);
 assert.match(steps[0].after.cause,/original DevTools cause/);
 assert.equal(steps[0].assertions[0].passed,false);
 const fallback=[];
 let active=false;
 await assert.rejects(recordSanityAction({step:'bidding',url:'https://example.test/whist/',steps:fallback,
  observe:()=>{if(active)throw Error('observation unavailable');return before;},
  run:()=>{active=true;throw timeout;}}),error=>error===timeout);
 assert.deepEqual(fallback[0].after.state,before);
 assert.equal(fallback[0].after.observation,'last-observed');
 assert.match(fallback[0].after.diagnostic,/observation unavailable/);
});
test('semantic observations do not consume images; failure remains terminal',()=>{
 const frames=tableSanityPlan.steps.map(id=>({id,capture:tableSanityPlan.captureSteps.includes(id)?id+'.png':null}));
 assert.equal(verifySanityFrames(tableSanityPlan,frames).normalCaptures,4);
 assert.equal(verifySanityFrames(tableSanityPlan,[frames[0],{id:'notice',capture:null},{id:'failure',capture:'failed.png'}],false).failureCaptures,1);
 for(const rows of [frames.slice(1),frames.slice(0,2),[...frames,{id:'notice',capture:'extra.png'}],
   [frames[0],{id:'failure',capture:'failed.png'},{id:'failure',capture:'second.png'}]])
   assert.throws(()=>verifySanityFrames(tableSanityPlan,rows),/E2E_/);
});
test('admission rejects expanded populations and undeclared image roles',()=>{
 for(const delta of [{deals:[1,1,1]},{deals:[1,1.5]},{maximumNormalCaptures:5},{optionalSteps:['failure']},
   {captureSteps:['unknown']},{steps:['bid','bid']},{unknown:true}])
   assert.throws(()=>admitSanityContract({...tableSanityPlan,...delta}),/E2E_/);
});
