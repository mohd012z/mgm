import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
const java=n=>fs.readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/'+n+'.java',import.meta.url),'utf8');
test('screen and fixture share Android card binding; fixture never touches the live observer or storage',()=>{
 assert.match(java('CaptureService'),/MultiplierCardStyle\.apply\(body\)/);
 assert.match(java('PanelFixtureDialog197'),/MultiplierCardStyle\.apply\(shown\)/);
 assert.match(java('MainActivity'),/Uji kad panel/);
 assert.doesNotMatch(java('PanelFixtureDialog197'),/CaptureService|RollStore|MediaProjection|https?:/);
});
