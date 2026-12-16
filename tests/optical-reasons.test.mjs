import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const dir=new URL('../app/src/main/java/com/msa/mgmobserve/',import.meta.url);
const load=n=>readFileSync(new URL(n+'.java',dir),'utf8');
const capture=load('CaptureService'), detector=load('VisibleBoard198'), exportCode=load('ReaderLogExport'), diag=load('ReaderDiagnostics');
const worker=capture.slice(capture.indexOf(' private void readAutoBoard('),capture.indexOf(' private void resetTokenTracking('));
assert.match(worker,/boardReader\.diagnostic\(\)/);
for(const s of ['tile_optical_anchors','tile_optical_not_unique','tile_optical_wrong_view','tile_optical_stabilizing','tile_optical_confirmed']){
 assert.ok(exportCode.includes('"'+s+'"'),s+' is exportable');
 if(!/stabilizing|confirmed/.test(s))assert.ok(detector.includes(s),s+' originates in detector');
}
assert.match(diag,/kind.startsWith\("tile_"\).*put\("local_only",true\)/);
assert.match(diag,/!row.optBoolean\("local_only"\)/);
assert.doesNotMatch(worker,/saveObservedDice|persistReference|confirmObservedTile|upload\(/);
console.log('PASS: optical reasons are bounded local diagnostics, not roll or network events');
