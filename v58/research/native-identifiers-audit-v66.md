# V66 native event identifier cross-check (2026-12-05)

## Inputs checked
- User-supplied `global-metadata.dat` (32,832,932 bytes), `libil2cpp.so` (140,328,040 bytes) and `classes4mys.dex` (304,760 bytes).
- This is a **raw ASCII substring presence** check only, not IL2CPP method disassembly, invocation tracing, native hooking or runtime result verification.
- All 48 selected ASCII search terms had at least one raw match in supplied binary files. Almost all relevant names occur in `global-metadata.dat`, not the DEX.
- The original `MGO_1.82.0_DICE_ids_full.txt` contains 2,039 lines, 1,114 of which match a **broad** event/board/roll/category word filter. These are not 1,114 verified event types.

## Selected independently repeated substring counts
| ASCII term | global-metadata.dat | libil2cpp.so | classes4mys.dex |
|---|---:|---:|---:|
| ScriptedRolls | 36 | 0 | 0 |
| ScriptedRandom | 1 | 0 | 0 |
| PseudoRandom | 4 | 0 | 0 |
| RandomState | 19 | 0 | 0 |
| GetRandomWithOffset | 1 | 0 | 0 |
| DICE_ROLL_CONTEXT | 1 | 0 | 0 |
| CHANCE_GENERATION_CONTEXT | 1 | 0 | 0 |
| ChanceCardLogic | 1 | 0 | 0 |
| ChanceCard | 65 | 0 | 0 |
| CommunityChest | 276 | 0 | 0 |
| BoardRaid | 146 | 0 | 0 |
| BoardShieldSwap | 1 | 0 | 0 |
| EscapeJail | 32 | 0 | 0 |
| RentDue | 157 | 0 | 0 |
| CoopEventLogic | 1 | 0 | 0 |
| WheelSpin | 13 | 0 | 0 |
| LootGenerator | 51 | 0 | 0 |
| MINIGAME_RACE_CONTEXT | 1 | 0 | 0 |
| RollIntegrity | 4 | 0 | 0 |
| RollMismatch | 1 | 0 | 0 |
| SpinRandomStates | 4 | 0 | 0 |

## Interpretation
- A nonzero raw string count supports **name presence**, not its method signature, location or implementation.
- Substrings may overlap other strings and should not be interpreted as a count of actual classes, methods or live events.
- Absent strings in `libil2cpp.so` or DEX do not rule out compiled code; many C# names are stored in metadata.
- Previous inventory references to 1.50.6 RVAs are *historical*, not verified method addresses for the supplied 1.82.0 binary.
- The UI exposes **18 navigational categories** selected from the research evidence, not every possible game event.
- No actual event probabilities, future rolls, rewards, current scripts or runtime state were recovered.

## Independent verification
Run the ASCII count routine against the original uploads, e.g. Python `data.count(term.encode('ascii'))`. The full 48-term table and raw hash report are distributed separately as `MGM_V66_Event_Binary_Audit.json` in the conversation artifacts; the binary itself is not committed.
