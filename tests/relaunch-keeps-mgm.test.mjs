import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const j=n=>readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/'+n+'.java',import.meta.url),'utf8');
const s=j('CaptureService');
const tap=s.slice(s.indexOf('overlayRestart.setOnClickListener'),s.indexOf('Button trace=new Button'));
assert.match(tap,/if\(GameRelaunch\.launchTask\(this\)\)return;/);
assert.doesNotMatch(tap,/referenceAnchor|autoTracker|renderGrid|simulatedPreview|pendingReview|optionsOpen|stopSelf|gameplay\.stop|stopService/);
assert.match(j('GameRelaunch'),/MainActivity\.TARGET\.equals\(component\.getPackageName\(\)\)/);
console.log('PASS pressing restart launches only Monopoly GO; no change to any MGM panel state');
