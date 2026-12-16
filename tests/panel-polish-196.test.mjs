import {test} from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
const source=n=>fs.readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/'+n+'.java',import.meta.url),'utf8');
test('visual polish leaves data and short-click actions unchanged',()=>{
 const s=source('CaptureService');
 assert.match(s,/t\.setText\(MultiplierCardStyle\.apply\(body\)\)/);
 assert.match(s,/setOnClickListener\(v->openDiceCorrection\(m\)\)/);
 assert.match(s,/simulatedPreview\.dashboardCard/);
 assert.match(s,/MultiplierCardText\.render/);
});
test('replay button invokes the synthetic suite inside the offline dialog',()=>{
 const d=source('OfflineTokenLabDialog');
 assert.match(d,/Uji replay/);
 assert.match(d,/OfflineReplayCheck\.run\(REPLAY_SEED\)/);
 assert.doesNotMatch(d,/CaptureService|RollStore|https?:/);
});
