import {runFixtureProcess} from './fixture-process.mjs';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {test} from 'node:test';

test('user readiness excludes BOOTING and locked storage with a controlled deadline and one unlock request', t => {
  const root=fs.mkdtempSync(path.join(os.tmpdir(),'whist-user-ready-'));
  t.after(()=>fs.rmSync(root,{recursive:true,force:true}));
  const script=path.join(root,'cases.ps1');
  fs.writeFileSync(script,String.raw`
param([string]$Helper)
$ErrorActionPreference='Stop'
. $Helper
$rows=@()
foreach($case in @('ready','boot-unlock','boot-timeout','locked-timeout','unknown','read-error','unlock-error','late-ready','signed-late-ready','signed-stalled')) {
  $ctx=[pscustomobject]@{ticks=0;calls=[Collections.Generic.List[string]]::new();states=[Collections.Generic.Queue[string]]::new()}
  $states=switch($case){'ready'{@('RUNNING_UNLOCKED')};'boot-unlock'{@('BOOTING','RUNNING_LOCKED','RUNNING_UNLOCKING','RUNNING_UNLOCKED')};'boot-timeout'{@('BOOTING')};'unknown'{@('STOPPING')};'late-ready'{@('RUNNING_UNLOCKED')};'signed-late-ready'{@('BOOTING','RUNNING_UNLOCKED')};default{@('RUNNING_LOCKED')}}
  foreach($state in $states){$ctx.states.Enqueue($state)}
  $read={
    if($case-eq'read-error'){throw 'ORIGINAL_READ_FAILURE'}
    if($case-eq'late-ready'){$ctx.ticks=5}
    $state=if($ctx.states.Count-gt1){$ctx.states.Dequeue()}else{$ctx.states.Peek()}
    $ctx.calls.Add('read:'+$state);$state
  }
  $unlock={$ctx.calls.Add('unlock');if($case-eq'unlock-error'){throw 'ORIGINAL_UNLOCK_FAILURE'}}
  $pause={$ctx.calls.Add('pause');$ctx.ticks++}
  $now={([DateTimeOffset]'2026-01-01T00:00:00Z').AddSeconds($ctx.ticks)}
  $limit=@{Now=$now;TimeoutSeconds=5}
  if($case.StartsWith('signed-')){$limit=@{Now={throw 'The signed observation policy read the clock'};MaximumObservations=2}}
  try {$v=Wait-AtfAndroidUserReady @limit -Read $read -Unlock $unlock -Pause $pause;$rows+=@{name=$case;pass=$true;state=$v.state;calls=@($ctx.calls)}}
  catch{$rows+=@{name=$case;pass=$false;message=$_.Exception.Message;calls=@($ctx.calls)}}
}
$condition=[pscustomobject]@{observations=0;pauses=0}
Wait-AtfAndroidCondition -Observe {$condition.observations++; $condition.observations -eq 2} -MaximumObservations 2 -Failure 'UNEXPECTED_REJECTION' -Pause {$condition.pauses++}
$exhausted = try { Wait-AtfAndroidCondition -Observe {$false} -MaximumObservations 2 -Failure 'NO_CONFIRMED_TRANSITION' -Pause {} }
  catch { $_.Exception.Message }
@{rows=$rows;condition=$condition;exhausted=$exhausted}|ConvertTo-Json -Depth 4 -Compress
`);
  const {rows,condition,exhausted}=JSON.parse(runFixtureProcess('pwsh',['-NoProfile','-File',script,path.resolve('scripts/AtfAndroidUserReadiness.ps1')],
    {encoding:'utf8',windowsHide:true}));
  assert.equal(rows.length,10);
  assert.equal(rows[0].pass,true);assert.deepEqual(rows[0].calls,['read:RUNNING_UNLOCKED']);
  assert.equal(rows[1].pass,true);assert.equal(rows[1].state,'RUNNING_UNLOCKED');
  assert.deepEqual(rows[1].calls,['read:BOOTING','pause','read:RUNNING_LOCKED','unlock','pause','read:RUNNING_UNLOCKING','pause','read:RUNNING_UNLOCKED']);
  for(const row of [rows[2],rows[3],rows[7]]){assert.equal(row.pass,false);assert.match(row.message,/ANDROID_USER_BOOT_TIMEOUT/);}
  assert.equal(rows[3].calls.filter(x=>x==='unlock').length,1);
  assert.match(rows[4].message,/ANDROID_USER_STATE: STOPPING/);
  assert.equal(rows[5].message,'ORIGINAL_READ_FAILURE');assert.equal(rows[6].message,'ORIGINAL_UNLOCK_FAILURE');
  assert.equal(rows[8].pass,true);assert.equal(rows[8].state,'RUNNING_UNLOCKED');
  assert.deepEqual(rows[8].calls,['read:BOOTING','pause','read:RUNNING_UNLOCKED']);
  assert.equal(rows[9].pass,false);assert.equal(rows[9].message,'ANDROID_USER_BOOT_UNCONFIRMED after 2 observations: RUNNING_LOCKED');
  assert.deepEqual(rows[9].calls,['read:RUNNING_LOCKED','unlock','pause','read:RUNNING_LOCKED']);
  assert.deepEqual(condition,{observations:2,pauses:1});
  assert.equal(exhausted,'NO_CONFIRMED_TRANSITION');
  console.log('10 controlled Android user readiness outcomes and bounded transition observations');
});
