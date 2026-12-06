# PakMono V63 reconciliation

Both supplied ZIP archives passed CRC checks. V63/README.md identifies V63 as independent simulation only, with no native game connection. V63/engine-test.js tests LCG, Xorshift32 and CMWC4096 deterministic paired draws and ScriptedRolls exhaustion. Its scripted fixture [7,8] represents complete roll totals, not die faces. This does not establish third-party runtime semantics.

The original research archive contains ELF, DEX, metadata and historical indexes. Names alone do not establish runtime behavior. No third-party runtime hook or future-roll extraction is included.

Use explicit synthetic source labels, bounded inputs, and separate completed-session analytics. Do not reuse the PKPRED1 deterministic CTR nonce or embedded key for new caches.
