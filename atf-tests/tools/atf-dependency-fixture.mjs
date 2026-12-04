import {createHash} from 'node:crypto';
import fs from 'node:fs';
import path from 'node:path';
import {analyzeAtfDependencies, buildAtfDependencyModel, atfDependencyPolicyPath, atfReaderSealsPath}
  from './atf-component-dependencies.mjs';
import {runFixtureProcess} from './fixture-process.mjs';
import {componentInputMap} from './source-input-identity.mjs';

export const dependencyDigest = value => createHash('sha256').update(value).digest('hex');

function readInventoryFile(file) {
  if (!fs.lstatSync(file).isFile()) throw Error('LIVE_DEPENDENCY_INVENTORY_FILE:' + file);
  return fs.readFileSync(file);
}

export function liveDependencyInputs(root, runRoot = process.env.WHIST_EVIDENCE_ROOT) {
  const pointer = runRoot && path.join(runRoot, 'component-workspace.json');
  if (pointer && fs.lstatSync(pointer, {throwIfNoEntry: false})) {
    const workspace = JSON.parse(readInventoryFile(pointer));
    const project = typeof workspace?.path === 'string' && path.isAbsolute(workspace.path) && path.join(workspace.path, 'project');
    if (project && fs.existsSync(project) && fs.realpathSync(project) === fs.realpathSync(root)) {
      const receipt = readInventoryFile(path.join(runRoot, 'source-provenance.json'));
      if (!receipt.equals(readInventoryFile(path.join(workspace.path, 'execution-provenance.json'))))
        throw Error('LIVE_DEPENDENCY_INVENTORY_PROVENANCE');
      const provenance = JSON.parse(receipt);
      const manifest = readInventoryFile(path.join(runRoot, 'source-inputs.json'));
      const sha256 = dependencyDigest(manifest);
      if (workspace.schemaVersion !== 2 || provenance?.schemaVersion !== 2
          || provenance.kind !== 'live-source-components' || provenance.inputManifest !== 'source-inputs.json'
          || workspace.sourceFingerprint !== sha256 || provenance.sourceFingerprint !== sha256
          || workspace.qualificationContext?.sourceSha256 !== sha256
          || provenance.qualificationContext?.sourceSha256 !== sha256) throw Error('LIVE_DEPENDENCY_INVENTORY_IDENTITY');
      const inputs = componentInputMap(JSON.parse(manifest));
      if (provenance.inputCount !== inputs.size) throw Error('LIVE_DEPENDENCY_INVENTORY_COUNT');
      return inputs;
    }
  }
  const rows = JSON.parse(runFixtureProcess('pwsh', ['-NoProfile', '-NonInteractive', '-File',
    path.join(root, 'scripts/Get-AtfSourceInputs.ps1'), '-SourceRoot', root, '-AsJson'],
  {encoding: 'utf8', timeout: 30000, maxBuffer: 4 * 1024 * 1024}));
  return componentInputMap(rows);
}

export function dependencyFixture() {
  const sources = new Map([
    ['src/first/First.java', 'package first; import shared.Helper; class First { Helper value; String tool="entry.test.mjs"; }'],
    ['src/second/Second.java', 'package second; class Second { String tool="isolated.mjs"; }'],
    ['src/shared/Helper.java', 'package shared; class Helper { Peer value; }'],
    ['src/shared/Peer.java', 'package shared; class Peer {}'],
    ['tools/entry.test.mjs', "import './middle.mjs';"],
    ['tools/middle.mjs', "import './entry.test.mjs'; execFileSync('pwsh', ['bridge.ps1']);"],
    ['tools/isolated.mjs', 'export const isolated = 1;'],
    ['scripts/bridge.ps1', 'Get-SharedValue'],
    ['scripts/helper.ps1', 'function Get-SharedValue { 1 }'],
    ['scripts/unowned.ps1', 'function Get-UnownedValue { 2 }']
  ]);
  const policy = {schemaVersion: 2, javaRoots: ['src'], scriptRoots: ['tools', 'scripts'],
    globalInputs: [atfDependencyPolicyPath], observers: [], readerSealsPath: atfReaderSealsPath};
  const collections = [{group: 'first', classes: ['first.First']}, {group: 'second', classes: ['second.Second']}];
  const inputs = () => new Map([...sources].map(([file, text]) => [file, dependencyDigest(text)]));
  const read = file => Buffer.from(sources.get(file));
  const qualify = () => {
    const model = analyzeAtfDependencies(inputs(), read, policy, collections);
    policy.topologySha256 = model.topologySha256;
    sources.set(atfDependencyPolicyPath, JSON.stringify(policy));
    sources.set(atfReaderSealsPath, JSON.stringify({schemaVersion: 1, readerSeals: model.requiredReaderSeals}));
  };
  qualify();
  const model = (rows = inputs()) => buildAtfDependencyModel(rows, read, policy, collections);
  return {sources, policy, collections, inputs, read, qualify, model};
}
