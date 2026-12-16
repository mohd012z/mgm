import assert from 'node:assert/strict';
import {readFileSync} from 'node:fs';
const s=readFileSync(new URL('../app/src/main/java/com/msa/mgmobserve/CaptureService.java',import.meta.url),'utf8');
assert.match(s,/chooseReferenceTile\.setText\(TileButtonStatus\.afterRoll\(-1,lastConfirmedTile,checkSavedReference\?-1:referenceAnchor,calculatedAfterRoll,pendingReview\.hasPending\(\)\)\)/,'existing button must display current or clearly labelled stored tile');
assert.doesNotMatch(s,/liveTokenSummary/,'no duplicate token row');
assert.match(s,/chooseReferenceTile\.setOnClickListener\(v->showReferencePicker\(\)\)/,'keep existing chooser');
assert.match(s,/private void renderLastDice\(\)\{\s*renderTileButton\(\)/,'refresh the button on visual and history changes');
console.log('PASS visible and saved tile states use existing button; picker kept');
