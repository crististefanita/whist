import assert from 'node:assert/strict';
import {mkdir,writeFile} from 'node:fs/promises';
import {resolve,join} from 'node:path';
import {withBrowser,until} from './fixtures.mjs';

const [executable,directory,address='https://crististefanita.github.io/whist/']=process.argv.slice(2);
if(!executable||!directory)throw Error('Browser executable and external evidence directory required');
const output=resolve(directory),profile=join(output,'browser-profile');
await mkdir(output,{recursive:true});
const steps=[],images=[];let saved,score,browserVersion;
async function exercise(body){
  return withBrowser(executable,profile,async({send,evaluate,version})=>{
    browserVersion=version;await send('Page.enable');await send('Network.enable');
    await send('Emulation.setDeviceMetricsOverride',{width:414,height:896,mobile:true,deviceScaleFactor:1});
    const snapshot=()=>evaluate(`({url:location.href,online:navigator.onLine,offline:document.documentElement.dataset.offlineState,
      profile:[...document.querySelectorAll('.whist-home button')].find(b=>b.textContent.startsWith('Numele tău:'))?.textContent,
      score:[...document.querySelectorAll('.whist-score tbody tr')].map(r=>r.innerText),
      controlled:!!navigator.serviceWorker?.controller,storage:(()=>{try{return localStorage.getItem('whistlab:pages:profile:v1');}catch{return null;}})()})`);
    const click=text=>evaluate(`[...document.querySelectorAll('#table button,dialog button')].find(b=>b.textContent===${JSON.stringify(text)}).click()`);
    async function step(id,name,action){
      const before=await snapshot(),assertions=[],started=performance.now();
      const equal=(name,observed,expected)=>{let passed=true;try{assert.deepEqual(observed,expected);}catch{passed=false;}
        assertions.push({name,expected,observed,passed});assert.deepEqual(observed,expected,name);};
      let error;
      try{await action(equal);}catch(failure){error=failure;}
      const after=await snapshot();
      steps.push({id,name,keyword:steps.length?'THEN':'GIVEN',action:name,url:address,source:'ACTION',
        durationMillis:Math.round(performance.now()-started),before,after,assertions,status:error?'FAIL':'PASS'});
      if(error)throw error;
    }
    const capture=async(file,title)=>{
      const image=await send('Page.captureScreenshot',{format:'png'});await writeFile(join(output,file),Buffer.from(image.data,'base64'));
      images.push({file,title});
    };
    await body({send,evaluate,snapshot,click,step,capture});
  });
}
let failure;
try{
  await exercise(async({send,evaluate,snapshot,click,step,capture})=>{
    await step('ONLINE','Load the public site and prepare the complete offline runtime',async equal=>{
      const navigation=await send('Page.navigate',{url:address});equal('Navigation has no network error',navigation.errorText??'', '');
      await until(()=>evaluate(`document.documentElement.dataset.offlineState==='ready'&&!!document.querySelector('.whist-home')`),30000);
      equal('Every static asset was admitted',(await snapshot()).offline,'ready');
    });
    await step('PROFILE','Save a local profile through the visible profile form',async equal=>{
      await evaluate(`[...document.querySelectorAll('.whist-home button')].find(b=>b.textContent.startsWith('Numele tău:')).click()`);
      await evaluate(`(()=>{const form=document.querySelector('.profile-form');form.elements.name.value='TeoOffline';form.requestSubmit();})()`);
      await until(()=>evaluate(`!document.querySelector('.profile-form')?.closest('dialog').open`));
      equal('Saved profile appears in the menu',(await snapshot()).profile,'Numele tău: TeoOffline');
    });
    await step('PLAY','Play one four-player Romanian hand through AutoGame',async equal=>{
      await click('Joc nou');await evaluate(`(()=>{const form=document.querySelector('.setup form');form.elements.mode.value='ROMANIAN_WHIST';form.elements.players.value='4';form.dispatchEvent(new Event('change',{bubbles:true}));form.requestSubmit();})()`);
      await until(()=>evaluate(`!!document.querySelector('.board[data-layout=ready]')`));
      equal('Romanian table is mounted',await evaluate(`document.querySelector('.whist-title-row h1').textContent`),'Whist · Românesc');
      await capture('01-bidding.png','Online · one-card Romanian bidding table');
      await evaluate(`document.querySelector('.whist-auto input').click()`);
      await until(()=>evaluate(`!!document.querySelector('.whist-score')`),30000);
      await evaluate(`(()=>{const dialog=document.querySelector('dialog[open]');if(dialog)[...dialog.querySelectorAll('button')].find(b=>b.textContent==='Închide')?.click();})()`);
      score=(await snapshot()).score;equal('All four players have a scored row',score.length,4);
      equal('Next hand is available',await evaluate(`[...document.querySelectorAll('#table button')].some(b=>b.textContent==='Mâna următoare')`),true);
      await capture('02-score.png','Online · first hand scored');
      await click('Meniu principal');saved=JSON.parse((await snapshot()).storage);
      equal('A checkpoint was persisted',typeof saved.checkpoint,'string');
    });
    await step('RECOVER','Evict only this game cache and rebuild it on an online reload',async equal=>{
      const deleted=await evaluate(`(async()=>{const keys=(await caches.keys()).filter(key=>key.startsWith('card-table-web:/whist/:'));for(const key of keys)await caches.delete(key);return keys.length;})()`);
      equal('One verified game cache was deliberately evicted',deleted,1);
      await send('Page.reload',{ignoreCache:true});
      await until(()=>evaluate(`document.documentElement.dataset.offlineState==='ready'&&!!document.querySelector('.whist-home')`),30000);
      equal('Online reopening prepares offline play again',(await snapshot()).offline,'ready');
      equal('Asset-cache eviction preserves profile and checkpoint',JSON.parse((await snapshot()).storage),saved);
    });
    await send('Network.emulateNetworkConditions',{offline:true,latency:0,downloadThroughput:0,uploadThroughput:0});
    await send('Page.navigate',{url:'about:blank'});
    await until(()=>evaluate(`location.href==='about:blank'`));
    await step('REOPEN','Close the game document and reopen it with the network disabled',async equal=>{
      const navigation=await send('Page.navigate',{url:address});equal('Cached navigation succeeds',navigation.errorText??'','');
      await until(()=>evaluate(`!!document.querySelector('.whist-home')&&document.documentElement.dataset.offlineState==='ready'`),30000);
      const actual=await snapshot();equal('Browser is offline',actual.online,false);equal('The verified worker controls this document',actual.controlled,true);
      equal('The local profile survives document replacement',actual.profile,'Numele tău: TeoOffline');
      equal('Profile and checkpoint bytes are preserved',JSON.parse(actual.storage),saved);
    });
    await step('RESUME','Resume the scored hand offline without duplicate progress',async equal=>{
      await click('Reia partida');await until(()=>evaluate(`!!document.querySelector('.whist-score')`));
      const actual=await snapshot();equal('The same score is restored',actual.score,score);
      equal('Reopening does not credit the result twice',JSON.parse(actual.storage).progress,saved.progress);
      await capture('03-offline-restored.png','Offline · saved profile and score restored in a fresh document');
    });
  });
}catch(error){failure=error.stack;}
const result={id:'PWA-PUBLIC-OFFLINE-JOURNEY',name:'Public Whist: one scored hand, cache recovery and offline page reopening',
  status:failure?'FAIL':'PASS',expected:{viewport:[414,896],hands:1,profile:'TeoOffline',offlineDocumentReopen:true},
  observed:{browserVersion,failure},steps,images};
await writeFile(join(output,'browser-ui-checks.json'),JSON.stringify([result],null,2)+'\n');
console.log(JSON.stringify({status:result.status,steps:steps.length,assertions:steps.reduce((n,s)=>n+s.assertions.length,0),failure}));
if(failure)process.exitCode=1;
