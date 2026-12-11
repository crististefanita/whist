import assert from 'node:assert/strict';
import test from 'node:test';
import {linksToTestingStrategy} from './release-report-navigation.mjs';

test('release report indexes need a real navigation link to the shared strategy', () => {
  const link='[Shared strategy](../../../docs/testing/README.md)';
  assert.equal(linksToTestingStrategy('# Reports\n\n- '+link),true);
  assert.equal(linksToTestingStrategy('- [Audit](component/README.md) · '+link),true);
  for (const text of ['# Reports only','```markdown\n'+link+'\n```','~~~~\n'+link+'\n~~~~',
    '`'+link+'`','    '+link,'<!--\n'+link+'\n-->','!'+link,'\\'+link,
    '[Foreign](../../docs/testing/README.md)']) assert.equal(linksToTestingStrategy(text),false,text);
});
