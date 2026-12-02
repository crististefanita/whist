/** The same case driver runs against a controlled Worker on the host and the real Worker in WKWebView. */
export async function verifyLocalGameConformance(driver, fixture) {
  const checks=[];
  const check=(name,expected,actual)=>{
    const passed=JSON.stringify(expected)===JSON.stringify(actual);
    checks.push({name,expected,actual,passed});
    if(!passed)throw new Error(name+': expected '+JSON.stringify(expected)+', observed '+JSON.stringify(actual));
  };
  const empty=()=>({name:null,progress:null,checkpoint:null,rankings:null});
  const normalizedName='Ștefan';
  driver.writeRecord(empty());
  let transport=driver.createTransport();
  const setup=await transport.request('/api/setup');
  const fields=Object.fromEntries(setup.fields.map(field=>[field.key,field.initial]));
  check('APK default player count','4',fields.players);
  check('APK default variant','OH_HELL',fields.mode);
  check('Six selectable variants',6,setup.fields.find(field=>field.key==='mode').options.length);
  let state=await transport.request('/api/state');
  state=await transport.request('/api/profile',{revision:state.revision,name:'S\u0326tefan'});
  check('Unicode profile normalization',normalizedName,state.profile.name);
  let refused=false;
  try { await transport.request('/api/profile',{revision:state.revision,name:'𐐀'.repeat(11)}); }
  catch(error) { refused=error.status===400; }
  check('Eleven non-BMP characters are refused',true,refused);
  check('Rejected profile keeps the saved name',normalizedName,driver.readRecord().name);

  for(const scenario of fixture.cases){
    driver.writeRecord({...empty(),name:fixture.humanName,checkpoint:scenario.checkpoint});
    transport=driver.createTransport();
    state=await transport.request('/api/state');
    const recommendation=state.view.actions.find(action=>action.emphasized&&action.key.startsWith('bid:'));
    check(scenario.id+' advice','bid:'+scenario.expectedBid,recommendation?.key);
    check(scenario.id+' advice does not bid',null,JSON.parse(driver.readRecord().checkpoint).players[0].bid);
    const manual=state.view.actions.find(action=>action.key.startsWith('bid:')&&action.key!==recommendation.key)??recommendation;
    state=await transport.request('/api/action',{revision:state.revision,action:manual.key});
    check(scenario.id+' manual choice wins',Number(manual.key.slice(4)),JSON.parse(driver.readRecord().checkpoint).players[0].bid);
    for(let moves=0;!state.view.score&&moves<64;moves++)
      state=await transport.request('/api/action',{revision:state.revision,action:'auto-step'});
    check(scenario.id+' hand reaches score',true,!!state.view.score);
    const record=driver.readRecord(),save=JSON.parse(record.checkpoint);
    check(scenario.id+' complete history',1,state.view.history.rows.length);
    for(const player of save.players){
      const expected=player.bid===player.tricksWon?5+player.tricksWon:-Math.abs(player.bid-player.tricksWon);
      check(scenario.id+' score seat '+player.seat,expected,player.totalScore);
    }
    transport=driver.createTransport();
    const reopened=await transport.request('/api/state');
    check(scenario.id+' restored score',state.view.score,reopened.view.score);
    check(scenario.id+' no duplicate achievement credit',record.progress,driver.readRecord().progress);
    const english=await transport.request('/api/language',{revision:reopened.revision,language:'en'});
    check(scenario.id+' English history','Cards',english.view.history.grid.cardsLabel);
  }

  driver.writeRecord({...empty(),name:fixture.humanName,checkpoint:fixture.longHandCheckpoint});
  transport=driver.createTransport();state=await transport.request('/api/state');
  check('Seventeen held cards are exposed',17,state.view.hand.length);
  check('Long-hand advice matches the Android reference','bid:'+fixture.expectedLongBid,state.view.actions.find(action=>action.emphasized&&action.key.startsWith('bid:'))?.key);
  check('Long-hand fixture exposes every large index',true,['10','J','Q','K','A'].every(rank=>state.view.hand.some(card=>card.rank===rank)));
  const longRecord=driver.readRecord();
  const restored=await driver.createTransport().request('/api/state');
  check('Seventeen-card checkpoint preserves cards',state.view.hand,restored.view.hand);
  check('Seventeen-card identity is stable',JSON.parse(longRecord.checkpoint).matchId,JSON.parse(driver.readRecord().checkpoint).matchId);

  driver.writeRecord({...empty(),name:fixture.humanName,checkpoint:fixture.finalPlayCheckpoint});
  transport=driver.createTransport();state=await transport.request('/api/state');
  state=await transport.request('/api/action',{revision:state.revision,action:'auto-step'});
  check('Final hand reaches score',true,!!state.view.score);
  check('Every completed hand is in history',fixture.completedHands,state.view.history.rows.length);
  check('Final totals match the JVM checkpoint oracle',fixture.finalTotals,JSON.parse(driver.readRecord().checkpoint).players.map(player=>player.totalScore));
  const rankings=await transport.request('/api/rankings');
  check('Human result appears in rankings',true,rankings.boards.flatMap(board=>board.entries).some(entry=>!entry.sample&&!entry.ai));
  const completed=driver.readRecord();
  check('Achievement progress is saved',true,typeof completed.progress==='string'&&completed.progress.length>0);
  transport=driver.createTransport();state=await transport.request('/api/state');
  check('Reopening does not duplicate progress',completed.progress,driver.readRecord().progress);
  check('Reopening does not duplicate rankings',completed.rankings,driver.readRecord().rankings);
  state=await transport.request('/api/action',{revision:state.revision,action:'again'});
  const replay=JSON.parse(driver.readRecord().checkpoint);
  check('Play again keeps the variant','ROMANIAN_WHIST',replay.mode);
  check('Play again creates a fresh identity',true,replay.matchId!==JSON.parse(completed.checkpoint).matchId);
  check('Play again starts the first hand',0,replay.handIndex);
  return checks;
}
