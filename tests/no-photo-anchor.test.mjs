import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const s=readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/CaptureService.java',import.meta.url),'utf8');
assert.doesNotMatch(s,/VisibleGoTile|observedTokenTile=tile|last_seen_token_tile/,'tile updates must never depend on a photo template');
assert.match(s,/RollPosition\.safeNext\(referenceAnchor,a,b\)/,'advance any valid anchor using only the completed roll');
assert.match(s,/RollPosition\.resume\(/,'saved anchor must pass continuity checks before reuse');
assert.match(s,/RollPosition\.redirect\(st\.mode\)/,'redirects invalidate stale reference');
console.log('PASS no photo-based tile lookup; roll, continuity and redirect wired');
