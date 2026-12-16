import fs from 'node:fs';
import path from 'node:path';
import {createHash} from 'node:crypto';
import {pathToFileURL} from 'node:url';

const categories=['component','e2e','governance','reference','diagnostics'];
const hash=bytes=>createHash('sha256').update(bytes).digest('hex');
const requireValue=(ok,code)=>{if(!ok)throw Error('WEB_DOSSIER_'+code);};
const sha256=/^[a-f0-9]{64}$/;
const gitCommit=/^[a-f0-9]{40}$/;

function sealedJson(relative, read, files, code) {
  requireValue(typeof relative==='string' && relative.endsWith('.json') && files.has(relative),code);
  return JSON.parse(read(relative));
}

function verifyWebPublication(publication, state, read, files) {
  const proof=sealedJson(publication.receipt,read,files,'PUBLICATION_RECEIPT');
  requireValue(proof?.status==='PASS' && proof.sourceCommit===publication.sourceCommit
    && Number.isSafeInteger(proof.workflowRun) && proof.workflowRun>0,'PUBLICATION_BINDING');
  if(publication.offlineBuildId!==undefined || proof.buildId!==undefined) {
    requireValue(sha256.test(publication.offlineBuildId??'') && proof.buildId===publication.offlineBuildId,'PUBLICATION_BINDING');
  }
  if(state==='BROWSER_QUALIFIED' || proof.url!==undefined) {
    requireValue(proof.url===publication.url,'PUBLICATION_BINDING');
  }
  return files.get(publication.receipt).sha256;
}

function verifyBrowserExecution(report, publication, publicationSha256, read, files) {
  const receipt=sealedJson(report.receipt,read,files,'EXECUTION_RECEIPT');
  requireValue(receipt?.schemaVersion===1 && receipt.kind==='WHIST_WEB_BROWSER_EXECUTION'
    && receipt.reportId===report.id && receipt.status===report.result && receipt.validatorCommit===report.validatorCommit
    && receipt.reportSha256===files.get(report.path).sha256 && receipt.sourceCommit===publication.sourceCommit
    && receipt.publicationReceiptSha256===publicationSha256,'EXECUTION_BINDING');
  const runtime=receipt.runtime;
  requireValue([runtime?.browser,runtime?.version,runtime?.platform,runtime?.mode].every(value=>typeof value==='string' && value.trim()),'RUNTIME');
  const observations=sealedJson(receipt.observations,read,files,'ORIGINAL_EXECUTION');
  requireValue(receipt.observations!==report.receipt && receipt.observations!==publication.receipt
    && receipt.observationsSha256===files.get(receipt.observations).sha256
    && Array.isArray(observations) && observations.length>0
    && observations.every(row=>row?.status==='PASS' && Array.isArray(row.steps) && row.steps.length>0
      && row.steps.every(step=>step?.status==='PASS' && Array.isArray(step.assertions) && step.assertions.length>0
        && step.assertions.every(assertion=>assertion && Object.hasOwn(assertion,'expected')
          && Object.hasOwn(assertion,'observed') && assertion.passed===true))),'ORIGINAL_EXECUTION');
}

function verifyDiagnosticCaptures(receipts, read, files) {
  requireValue(Array.isArray(receipts) && new Set(receipts).size === receipts.length, 'DIAGNOSTIC_RECEIPTS');
  const owned = new Set();
  for (const receipt of receipts) {
    requireValue(typeof receipt === 'string' && receipt.startsWith('diagnostics/'), 'DIAGNOSTIC_RECEIPT');
    const {profiles} = sealedJson(receipt, read, files, 'DIAGNOSTIC_RECEIPT');
    requireValue(Array.isArray(profiles) && profiles.length > 0, 'DIAGNOSTIC_PROFILES');
    for (const {screenshots} of profiles) {
      requireValue(Array.isArray(screenshots) && screenshots.length > 0, 'DIAGNOSTIC_CAPTURES');
      for (const {file, sha256} of screenshots) {
        requireValue(typeof file === 'string' && /^[\w-]+\.png$/u.test(file), 'DIAGNOSTIC_CAPTURE_PATH');
        const capture = path.posix.join(path.posix.dirname(receipt), file);
        requireValue(!owned.has(capture) && files.get(capture)?.sha256 === sha256
          && read(capture).subarray(0, 8).toString('hex') === '89504e470d0a1a0a', 'DIAGNOSTIC_CAPTURE_BINDING');
        owned.add(capture);
      }
    }
  }
  requireValue([...files.keys()].filter(file => file.endsWith('.png')).every(file => owned.has(file)), 'DIAGNOSTIC_CAPTURE_OWNER');
}

export function verifyWebDossier(project){
 const root=path.resolve(project,'artifacts/WEB');
 const read=relative=>{
  requireValue(typeof relative==='string'&&relative&&!/[\\:%#?]/.test(relative)&&!relative.startsWith('/')&&relative.split('/').every(n=>n&&n!=='.'&&n!=='..'),'RELATIVE_PATH');
  let at=root;for(const part of relative.split('/')){at=path.join(at,part);requireValue(!fs.lstatSync(at).isSymbolicLink(),'INDIRECT_PATH');}
  requireValue(fs.statSync(at).isFile(),'REGULAR_FILE');return fs.readFileSync(at);
 };
 requireValue(!fs.lstatSync(root).isSymbolicLink()&&fs.statSync(root).isDirectory(),'ROOT');
 const index=JSON.parse(read('index.json')),catalog=JSON.parse(fs.readFileSync(path.join(project,'artifacts/index.json')));
 requireValue(catalog.webDossier==='WEB/index.json','REGISTRATION');
 requireValue(index.schemaVersion===1&&index.kind==='WHIST_WEB_TEST_DOSSIER','SCHEMA');
 requireValue(['OPEN','BROWSER_QUALIFIED'].includes(index.state),'STATE');
 requireValue(/^https:\/\//.test(index.publication?.url??'')&&gitCommit.test(index.publication?.sourceCommit??''),'PUBLICATION');
 requireValue(Array.isArray(index.reports)&&index.reports.length>0&&Array.isArray(index.integrity),'INVENTORY');
 const files=new Map();for(const row of index.integrity){
  requireValue(typeof row.path === 'string' && row.path !== 'index.json'
    && (/\.(html|json)$/.test(row.path) || /^diagnostics\/.+\.png$/.test(row.path)), 'PAYLOAD_TYPE');
  requireValue(!files.has(row.path),'DUPLICATE_FILE');const bytes=read(row.path);
  requireValue(Number.isSafeInteger(row.bytes)&&row.bytes===bytes.length&&row.sha256===hash(bytes),'HASH');files.set(row.path,row);
 }
 verifyDiagnosticCaptures(index.diagnosticCaptures ?? [], read, files);
 const publicationSha256=verifyWebPublication(index.publication,index.state,read,files);
 const ids=new Set(),reports=new Set(),guide=read('README.md').toString('utf8');const primary=[];
 for(const report of index.reports){
  requireValue(typeof report.id==='string'&&report.id&&!ids.has(report.id),'DUPLICATE_REPORT');ids.add(report.id);
  requireValue(categories.includes(report.category)&&report.path.startsWith(report.category+'/')&&report.path.endsWith('.html')&&!reports.has(report.path),'REPORT_PATH');reports.add(report.path);
  requireValue(files.has(report.path)&&guide.includes('('+report.path+')'),'REPORT_LINK');
  requireValue(['PRIMARY','REUSED','REFERENCE','REJECTED','SUPPLEMENTAL'].includes(report.role)&&['PASS','FAIL'].includes(report.result)&&typeof report.scope==='string'&&report.scope.length>15,'SCOPE');
  requireValue(gitCommit.test(report.validatorCommit??''),'PROVENANCE');
  const html=read(report.path).toString('utf8');
  requireValue(html.includes('id="dashboard-view"')&&html.includes('helm-validation-table'),'EXTENT');
  if(report.category==='component')requireValue(!/<a\b[^>]*data-atf-screenshot="base64"/.test(html),'COMPONENT_CAPTURE');
  if(report.category==='e2e'&&report.role==='PRIMARY'){
   primary.push(report);requireValue(html.includes('TABLE-STEP-')&&html.includes('data:image/png;base64,'),'E2E_AUDIT');
   requireValue(index.state!=='BROWSER_QUALIFIED'||report.result==='PASS','QUALIFICATION');
  }
  if(report.proof){const proof=JSON.parse(read(report.proof));requireValue(proof.reportSha256===files.get(report.path).sha256&&proof.identity?.commit===report.validatorCommit,'PROOF');}
 }
 requireValue(primary.length===1,'PRIMARY_E2E');
 if(index.state==='BROWSER_QUALIFIED')verifyBrowserExecution(primary[0],index.publication,publicationSha256,read,files);
 requireValue([...files.keys()].filter(n=>n.endsWith('.html')).every(n=>reports.has(n)),'UNREGISTERED_REPORT');
 const indexedCategories=categories.filter(category=>category!=='reference'
  ||index.reports.some(report=>report.category===category)||fs.existsSync(path.join(root,category,'README.md')));
 const expected=new Set(['index.json','README.md',...indexedCategories.map(n=>n+'/README.md'),...files.keys()]);
 const actual=[];const walk=prefix=>{for(const entry of fs.readdirSync(path.join(root,prefix),{withFileTypes:true})){const name=prefix+entry.name;requireValue(!entry.isSymbolicLink(),'INDIRECT_PATH');if(entry.isDirectory())walk(name+'/');else{requireValue(entry.isFile(),'REGULAR_FILE');actual.push(name);}}};walk('');
 requireValue(actual.length===expected.size&&actual.every(n=>expected.has(n)),'UNREGISTERED_FILE');
 for(const file of expected)if(file.endsWith('.md'))read(file);
 return {status:'PASS',kind:index.kind,state:index.state,sourceCommit:index.publication.sourceCommit,publicationReceiptSha256:publicationSha256,reports:index.reports.length,immutableFiles:files.size,primaryE2e:primary.length,indexSha256:hash(read('index.json'))};
}
if(process.argv[1]&&import.meta.url===pathToFileURL(path.resolve(process.argv[1])).href){
 try{console.log(JSON.stringify(verifyWebDossier(process.argv[2]??process.cwd())));}catch(error){console.error(error.message);process.exitCode=1;}
}
