import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const src=n=>readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/'+n+'.java',import.meta.url),'utf8');
const s=src('CaptureService'), f=s.slice(s.indexOf('private void frame(ImageReader'),s.indexOf('private final Runnable syncLoop'));
assert.match(f,/if\(pendingReview\.supersededBy\(lastBoardBalance,st\.inventory\)\)/);
assert.match(f,/pendingReview\.skip\(\);autoTracker\.abandonPendingReview\(\);/);
assert.ok(f.indexOf('pendingReview.supersededBy')<f.indexOf('final boolean retryPending'));
assert.match(f,/readerLocal\("dice_unread_skipped",0,0,-1\)/);
console.log('PASS old unresolved roll is not committed and new spend is sent to normal tracker');
