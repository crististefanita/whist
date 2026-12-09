import assert from 'node:assert/strict';
import {execFileSync} from 'node:child_process';
import {mkdirSync, mkdtempSync, rmSync, writeFileSync} from 'node:fs';
import {tmpdir} from 'node:os';
import {join} from 'node:path';
import test from 'node:test';
import {checkCurrentDocumentationEditions} from './check-current-documentation-editions.mjs';
import {inspectDocumentationEditions} from './documentation-editions.mjs';

test('current editions require matching reviewed prose and records on both branches', t => {
  const project = mkdtempSync(join(tmpdir(), 'whist-current-editions-'));
  t.after(() => rmSync(project, {recursive: true, force: true}));
  const git = (...args) => execFileSync('git', ['-C', project, ...args], {encoding: 'utf8', windowsHide: true}).trim();
  const write = (relative, text) => writeFileSync(join(project, relative), text);
  const commit = message => {
    git('add', '--all');
    git('-c', 'user.name=Whist fixture', '-c', 'user.email=fixture@example.invalid',
      '-c', 'commit.gpgSign=false', 'commit', '-m', message);
    return git('rev-parse', 'HEAD');
  };
  git('init', '-b', 'main_RO');
  mkdirSync(join(project, 'config'));
  write('config/atf-governance-policy.json', '{"documentationLanguage":"ro"}');
  write('README.md', '# Whist\n\n## Pe scurt\n\nRegulile jocului.\n');
  const reviewedRomanian = commit('Romanian content');
  git('switch', '-c', 'main');
  write('config/atf-governance-policy.json', '{"documentationLanguage":"en"}');
  write('README.md', '# Whist\n\n## Overview\n\nRules of the game.\n');
  const english = commit('English content');
  const record = JSON.stringify(inspectDocumentationEditions(project, english, reviewedRomanian).review);
  const file = 'config/documentation-editions.json';
  write(file, record);
  commit('Record English review');

  git('switch', 'main_RO');
  write(file, record);
  commit('Record the same Romanian review');
  assert.deepEqual(checkCurrentDocumentationEditions(project, 'main', 'main_RO').problems, []);

  git('switch', '-c', 'english-drift', 'main');
  write('README.md', '# Whist\n\n## Overview\n\nRevised rules.\n');
  commit('Change only English prose');
  assert.deepEqual(checkCurrentDocumentationEditions(project, 'english-drift', 'main_RO').problems,
    ['The English review does not match the pinned pair.']);

  git('switch', 'main_RO');
  write(file, record.replace('"documents":1', '"documents":2'));
  commit('Change only the Romanian record');
  assert.deepEqual(checkCurrentDocumentationEditions(project, 'main', 'main_RO').problems,
    ['Both current editions must contain the same review record.']);

  write(file, record);
  write('README.md', '# Whist\n\n## Pe scurt\n\nRegulile publicate ale jocului.\n');
  commit('Change Romanian prose without changing structure');
  assert.deepEqual(checkCurrentDocumentationEditions(project, 'main', 'main_RO').problems,
    ['The current Romanian documentation differs from the reviewed pair.']);
});
