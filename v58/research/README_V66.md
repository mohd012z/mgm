# MGM PakMono V66 — offline event atlas and ScriptedRolls

## Provenance / precision
- Supplied research inputs: `MGO_1.82.0_DICE_byname_offset.txt` and `MGO_1.82.0_DICE_ids_full.txt`.
- These reports provide identifiers and some historic reference RVAs; the reports themselves say 1.50.6 RVAs are **not** verified current 1.82.0 method addresses.
- This branch does **not** read another process, inject a library, intercept event traffic, modify dice outcomes, or predict the actual game's future rolls.
- The 18 Event Atlas groups are a navigational taxonomy of **reported names**, not a complete event execution graph. Their behavior is UNKNOWN until independent disassembly and verified analysis.

## Android UI
- `MainActivity` has a new **Open V66 PakMono Event Atlas + ScriptedRolls** full-screen entry and retains V61 simulation, completed session import and replay controls.
- Existing `ObserverService` is reused for **Start scripted simulation overlay**, keeping draggable/minimized/resizable offline WebView and original replay mode.
- `scripted_preview.html` contains Rolls / Events / Audit tabs, preview of eight **synthetic** roll totals, touch-only multiplier selection, local rolling history, reset, cycle, and in-memory checkpoint save/restore.
- `event-atlas-v66.json` has 18 families with explicit evidence limitations.
- The Canva UI concept is independent of the production WebView. Copy typography/layout ideas only after verifying responsive Android behavior.
- User-provided 30 PakMono raster icon artwork remains separate from the repo assets; V66 currently uses lightweight symbols, **not** the 30 original raster icons.

## Verification
- Run `node v58/tests/scripted-preview-v66.test.js` on a checked-out branch.
- Existing build workflow calls the Node test before compilation. Its `if: github.event.repository.private == false` guard stays in place for RM0/private repository.
- Android compile, emulator/device overlay, lifecycle and permission tests have **not** been completed.
- Overlay controls must be tested on device with `FLAG_NOT_FOCUSABLE`. The multiplier uses ordinary buttons rather than a keyboard-dependent select.

## Next actual work
1. Verify Android Gradle compile using a no-charge authorized environment.
2. Test touch/drag/overlay settings on Android 16 ARM64 and overlay permission denial.
3. Commit original 30-icon artwork via supported authenticated binary upload and add sprite atlas. Do not substitute images from third parties.
4. Expand the event taxonomy with full source cross-references before claiming any additional event is mapped.
5. Add persistent local checkpoint storage, observability and tests of restarts/orientation.
