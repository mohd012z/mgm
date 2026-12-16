import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const code=readFileSync('app/src/main/java/com/msa/mgmobserve/CaptureService.java','utf8');
assert.ok(code.includes('appendObservedRates(journal)'),'show real comparisons separately');
assert.ok(code.includes('.put("automatic",automatic)'),'keep optical reads separate from manual inputs');
assert.ok(code.includes('new ObservedHitRate()'),'compute local rates from persisted rows');
