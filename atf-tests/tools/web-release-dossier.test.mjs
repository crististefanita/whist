import fs from 'node:fs';
import os from 'node:os';
import path from 'node:path';
import {createHash} from 'node:crypto';
import test from 'node:test';
import assert from 'node:assert/strict';
import {verifyWebDossier} from './web-release-dossier.mjs';
import {fileURLToPath,pathToFileURL} from 'node:url';
const hash=bytes=>createHash('sha256').update(bytes).digest('hex');

test('APK and Web indexes share the contract, audit roles and relative artifact navigation',()=>{
 const project=fileURLToPath(new URL('../../',import.meta.url));
 for(const file of ['atf-ui-browser/tests/README.md','atf-test-android/src/test/java/atf/android/e2e/display/README.md']){
  const text=fs.readFileSync(path.join(project,file),'utf8');
  for(const marker of ['table-audit-contract: TABLE-PHASE-CONTINUITY','table-audit-levels: component,e2e','table-audit-steps: GIVEN,WHEN,THEN'])assert.ok(text.includes(marker),file+' '+marker);
  const readme = pathToFileURL(path.join(project, file));
  const destinations = [...text.matchAll(/\]\(([^)]+)\)/g)].map(([, href]) => {
   assert.ok(!/^(?:[a-z][a-z0-9+.-]*:|[/\\])/i.test(href), `${file} links to a relative destination: ${href}`);
   return fileURLToPath(new URL(href, readme));
  });
  for(const target of ['docs/testing/components/ATF_TableContinuity.md','artifacts/README.md','artifacts/WEB/README.md'])assert.ok(destinations.includes(path.resolve(project,target)),file+' owns '+target);
  for(const target of destinations)assert.ok(fs.statSync(target).isFile());
 }
});
function fixture(t){
 const project=fs.mkdtempSync(path.join(os.tmpdir(),'web-dossier-'));t.after(()=>fs.rmSync(project,{recursive:true,force:true}));
 const root=path.join(project,'artifacts/WEB');fs.mkdirSync(root,{recursive:true});
 for(const name of ['component','e2e','governance','reference','diagnostics']){fs.mkdirSync(path.join(root,name));fs.writeFileSync(path.join(root,name,'README.md'),'# Synthetic fixture index');}
 const reports=[{id:'COMPONENT',category:'component',path:'component/report.html',role:'REUSED',result:'PASS',scope:'Synthetic schema fixture, not a product execution',validatorCommit:'a'.repeat(40)},
  {id:'FLOW',category:'e2e',path:'e2e/report.html',role:'PRIMARY',result:'PASS',scope:'Synthetic schema fixture, not an actual browser journey',validatorCommit:'b'.repeat(40)}];
 const index={schemaVersion:1,kind:'WHIST_WEB_TEST_DOSSIER',state:'BROWSER_QUALIFIED',publication:{url:'https://example.invalid/game/',sourceCommit:'c'.repeat(40),receipt:'e2e/published.json'},reports,integrity:[]};
 const save=()=>fs.writeFileSync(path.join(root,'index.json'),JSON.stringify(index));
 const add=(name,body)=>{const bytes=Buffer.from(body);fs.writeFileSync(path.join(root,name),bytes);const row={path:name,bytes:bytes.length,sha256:hash(bytes)},old=index.integrity.findIndex(n=>n.path===name);if(old>=0)index.integrity[old]=row;else index.integrity.push(row);save();};
 add('component/report.html','<div id="dashboard-view"></div><table class="helm-validation-table"></table>');
 add('e2e/report.html','<div id="dashboard-view"></div><table class="helm-validation-table">TABLE-STEP-1 data:image/png;base64,iVBORw0KGgo=</table>');
 const putJson=(name,value)=>add(name,JSON.stringify(value));
 const sha=name=>index.integrity.find(row=>row.path===name).sha256;
 const publication={status:'PASS',url:index.publication.url,sourceCommit:index.publication.sourceCommit,workflowRun:11};
 putJson(index.publication.receipt,publication);
 const flow=reports[1];flow.receipt='e2e/witness.json';
 const observations=[{id:'one-hand',status:'PASS',steps:[{id:'observed-exit',status:'PASS',assertions:[{expected:'complete',observed:'complete',passed:true}]}]}];
 putJson('e2e/original.json',observations);
 const execution={schemaVersion:1,kind:'WHIST_WEB_BROWSER_EXECUTION',reportId:flow.id,status:'PASS',validatorCommit:flow.validatorCommit,
  reportSha256:sha(flow.path),sourceCommit:index.publication.sourceCommit,publicationReceiptSha256:sha(index.publication.receipt),
  runtime:{browser:'Chrome',version:'130.0',platform:'Android 15',mode:'device'},observations:'e2e/original.json',observationsSha256:sha('e2e/original.json')};
 putJson(flow.receipt,execution);
 fs.writeFileSync(path.join(root,'README.md'),'# Synthetic fixture\n\n[Component](component/report.html)\n[Flow](e2e/report.html)');
 fs.writeFileSync(path.join(project,'artifacts/index.json'),JSON.stringify({webDossier:'WEB/index.json'}));
 return {project,root,index,save,add,putJson,sha,flow,publication,execution,observations};
}
test('a registered portable dossier preserves component and E2E ownership without changing Android versions',t=>{
 const f=fixture(t),actual=verifyWebDossier(f.project);assert.equal(actual.status,'PASS');assert.equal(actual.primaryE2e,1);assert.equal(actual.reports,2);
 console.log('Web dossier observations: relative links, original SHA-256, explicit provenance and exactly one illustrated primary E2E');
});
test('modified bytes and missing local report links cannot qualify',t=>{
 const f=fixture(t);fs.appendFileSync(path.join(f.root,'component/report.html'),'changed');assert.throws(()=>verifyWebDossier(f.project),/HASH/);
 f.add('component/report.html','<div id="dashboard-view"></div><table class="helm-validation-table"></table>');
 fs.writeFileSync(path.join(f.root,'README.md'),'# Broken index');assert.throws(()=>verifyWebDossier(f.project),/REPORT_LINK/);
});
test('supplemental evidence retains its role without becoming another primary flow',t=>{
 const f=fixture(t);f.index.reports[0].role='SUPPLEMENTAL';f.save();
 const observed=verifyWebDossier(f.project);assert.equal(observed.status,'PASS');assert.equal(observed.primaryE2e,1);
 f.index.reports[0].role='UNKNOWN';f.save();assert.throws(()=>verifyWebDossier(f.project),/SCOPE/);
});
test('a reference category index is optional only when no reference report is declared',t=>{
 const f=fixture(t);fs.unlinkSync(path.join(f.root,'reference/README.md'));fs.rmdirSync(path.join(f.root,'reference'));
 assert.equal(verifyWebDossier(f.project).status,'PASS');
 fs.mkdirSync(path.join(f.root,'reference'));f.add('reference/check.html','<div id="dashboard-view"></div><table class="helm-validation-table"></table>');
 f.index.reports.push({id:'REFERENCE',category:'reference',path:'reference/check.html',role:'REFERENCE',result:'PASS',scope:'Synthetic retained reference evidence',validatorCommit:'e'.repeat(40)});
 fs.appendFileSync(path.join(f.root,'README.md'),'\n[Reference](reference/check.html)');f.save();
 assert.throws(()=>verifyWebDossier(f.project),/UNREGISTERED_FILE/);
 fs.writeFileSync(path.join(f.root,'reference/README.md'),'# Reference index');assert.equal(verifyWebDossier(f.project).status,'PASS');
});
test('absolute, parent-traversing and indirect evidence paths are rejected',t=>{
 for(const name of ['C:/outside.html','../outside.html']){const f=fixture(t);f.index.integrity[0].path=name;f.save();assert.throws(()=>verifyWebDossier(f.project),/RELATIVE_PATH/);}
 const f=fixture(t),outside=path.join(f.project,'owned-original');fs.renameSync(path.join(f.root,'component'),outside);
 fs.symlinkSync(outside,path.join(f.root,'component'),'junction');assert.throws(()=>verifyWebDossier(f.project),/INDIRECT_PATH/);
});
test('component screenshots and loose PNG or XML payloads remain outside the dossier',t=>{
 const f=fixture(t);f.add('component/report.html','<div id="dashboard-view"></div><table class="helm-validation-table"></table><a data-atf-screenshot="base64">photo</a>');assert.throws(()=>verifyWebDossier(f.project),/COMPONENT_CAPTURE/);
 for(const name of ['loose.png','results.xml']){const x=fixture(t);x.add(name,'regenerable duplicate');assert.throws(()=>verifyWebDossier(x.project),/PAYLOAD_TYPE/);}
});
test('diagnostic captures require a sealed owner and keep their original hashes', t => {
  const f = fixture(t);
  const bytes = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+aXVwAAAAASUVORK5CYII=', 'base64');
  const screenshot = 'diagnostics/viewport.png';
  const receipt = 'diagnostics/viewport.json';
  f.add(screenshot, bytes);
  assert.throws(() => verifyWebDossier(f.project), /DIAGNOSTIC_CAPTURE_OWNER/);
  f.index.diagnosticCaptures = [receipt];
  f.putJson(receipt, {profiles: [{screenshots: [{file: 'viewport.png', sha256: hash(bytes)}]}]});
  assert.equal(verifyWebDossier(f.project).primaryE2e, 1);
  f.add(screenshot, Buffer.concat([bytes, Buffer.from('changed')]));
  assert.throws(() => verifyWebDossier(f.project), /DIAGNOSTIC_CAPTURE_BINDING/);
});

test('a second primary E2E, missing step audit and failed qualified flow are refused',t=>{
 const f=fixture(t);f.add('e2e/second.html',fs.readFileSync(path.join(f.root,'e2e/report.html')));f.index.reports.push({...f.index.reports[1],id:'SECOND',path:'e2e/second.html'});fs.appendFileSync(path.join(f.root,'README.md'),'\n[Second](e2e/second.html)');f.save();assert.throws(()=>verifyWebDossier(f.project),/PRIMARY_E2E/);
 const x=fixture(t);x.add('e2e/report.html','<div id="dashboard-view"></div><table class="helm-validation-table"></table>');assert.throws(()=>verifyWebDossier(x.project),/E2E_AUDIT/);
 const y=fixture(t);y.index.reports[1].result='FAIL';y.save();assert.throws(()=>verifyWebDossier(y.project),/QUALIFICATION/);
});
test('foreign proof identity, unknown files and unindexed reports cannot pass',t=>{
 const f=fixture(t);f.index.reports[0].proof='component/proof.json';f.add('component/proof.json',JSON.stringify({identity:{commit:'d'.repeat(40)},reportSha256:f.index.integrity[0].sha256}));assert.throws(()=>verifyWebDossier(f.project),/PROOF/);
 const x=fixture(t);fs.writeFileSync(path.join(x.root,'unregistered.log'),'noise');assert.throws(()=>verifyWebDossier(x.project),/UNREGISTERED_FILE/);
 const y=fixture(t);y.add('reference/extra.html','unindexed');assert.throws(()=>verifyWebDossier(y.project),/UNREGISTERED_REPORT/);
});

test('the publication lookup is mandatory and binds the commit even while the dossier is open',t=>{
 const f=fixture(t);f.index.state='OPEN';f.save();assert.equal(verifyWebDossier(f.project).state,'OPEN');
 const original=f.index.publication.receipt;delete f.index.publication.receipt;f.save();
 assert.throws(()=>verifyWebDossier(f.project),/PUBLICATION_RECEIPT/);
 f.index.publication.receipt=original;f.index.publication.sourceCommit='d'.repeat(40);f.save();
 assert.throws(()=>verifyWebDossier(f.project),/PUBLICATION_BINDING/);
});

test('browser qualification requires the sealed original execution and its runtime',t=>{
 const f=fixture(t);assert.equal(verifyWebDossier(f.project).state,'BROWSER_QUALIFIED');
 const original=f.flow.receipt;delete f.flow.receipt;f.save();
 assert.throws(()=>verifyWebDossier(f.project),/EXECUTION_RECEIPT/);
 f.flow.receipt=original;delete f.execution.runtime;f.putJson(original,f.execution);
 assert.throws(()=>verifyWebDossier(f.project),/RUNTIME/);
});

test('re-sealing a replacement publication, report or failing run does not qualify',t=>{
 const a=fixture(t);a.publication.workflowRun=12;a.putJson(a.index.publication.receipt,a.publication);
 assert.throws(()=>verifyWebDossier(a.project),/EXECUTION_BINDING/);
 const b=fixture(t);b.add(b.flow.path,fs.readFileSync(path.join(b.root,b.flow.path),'utf8')+'changed');
 assert.throws(()=>verifyWebDossier(b.project),/EXECUTION_BINDING/);
 const c=fixture(t);c.observations[0].steps[0].assertions[0].passed=false;c.putJson(c.execution.observations,c.observations);
 c.execution.observationsSha256=c.sha(c.execution.observations);c.putJson(c.flow.receipt,c.execution);
 assert.throws(()=>verifyWebDossier(c.project),/ORIGINAL_EXECUTION/);
});
