import assert from 'node:assert/strict';
import test from 'node:test';
import {catalogRepairClosure,catalogRepairDecision,catalogRepairProfilePath,readCatalogRepairProfile} from './catalog-repair-profile.mjs';
import {digest} from './source-input-identity.mjs';

test('catalog scope admits only signed inventory bytes and decides observers independently of the checkpoint',()=>{
  const inputs=new Map([['fixture.java','a'.repeat(64)]]);
  const suite='atf.tests.suites.components.AtfDocumentationComponentSuite';
  const owner='atf.tests.Fixture';
  const rules={[owner]:{reuse:'all',affected:['readsCatalog']}};
  const profile={schemaVersion:1,suite,closureSha256:catalogRepairClosure(inputs),rules};
  const bytes=Buffer.from(JSON.stringify(profile));
  inputs.set(catalogRepairProfilePath,digest(bytes));
  const read=readCatalogRepairProfile(bytes,inputs);
  const identity=method=>'[engine:junit-jupiter]/[class:'+owner+']/[method:'+method+'()]';
  assert.equal(catalogRepairDecision(read,{id:identity('fixture'),outcome:'PASS'}),'REUSE_PASS');
  assert.equal(catalogRepairDecision(read,{id:identity('readsCatalog'),outcome:'PASS'}),'RUN_AFFECTED');
  assert.equal(catalogRepairDecision(read,{id:identity('fixture'),outcome:'FAIL'}),'RUN_FAIL');
  assert.throws(()=>readCatalogRepairProfile(Buffer.from(JSON.stringify({...profile,rules:{}})),inputs),/PROFILE_HASH/);
  assert.throws(()=>readCatalogRepairProfile(bytes,new Map([...inputs,['fixture.java','b'.repeat(64)]])),/COMPONENT_CATALOG_REPAIR_PROFILE/);
});
