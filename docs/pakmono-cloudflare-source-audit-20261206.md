# PakMono / Cloudflare RNG source reconciliation — 2026-12-06

Scope: read-only Cloudflare inspection, PakMono GitHub source inventory and uploaded V63 archive inspection. No third-party runtime access, server prediction requests, or Cloudflare changes.

## FACT / EVIDENCE

- Cloudflare lists 24 Worker scripts and 2 Pages projects. Relevant candidates: pakmono-rea-staging and pakmono-ai Pages.
- The downloaded pakmono-rea-staging source is 5019 characters; capability revision c487f738c02bf81c6687105fcfa8ff735ecd8ea6. It declares local signature, hex, strings and sha256 capabilities, and marks native radare2, decompiler and reconstruction unavailable. Routes include /api/rea/health and /api/rea/engines. Case-insensitive search found zero ScriptRolls, ScriptedRolls, CMWC, MT19937, NextRoll, GetRandomWithOffset, Xorshift, PRNG or prediction-route matches.
- PakMono Pages production branch is main; latest deployment metadata reports commit d452ea258addb28c40b3f67a15bb5a23bf1c4b25, created 2026-12-02T06:04:28.733508Z. This commit also identifies the GitHub feature/standalone-local branch. Deployment metadata alone does not establish deployed file contents.
- [PakMono main index](https://github.com/mohd012z/pakmono-ai/blob/main/index.html), blob 0328030432a4b2f79a12d42906234cf2a8ce124b, describes keyed MT19937 and a server-side seeded prediction demo. It is a frontend, not proof of the claimed implementation or stock-game parity.
- [PakMono standalone branch](https://github.com/mohd012z/pakmono-ai/tree/feature/standalone-local) contains local knowledge tooling and tests, not an identified RNG backend.
- Uploaded PakMono_V63_complete.zip: 19 entries, CRC test passed. V63 README explicitly identifies an independent simulation. Actual archive dashboard and test implement ScriptedRolls, LCG, Xorshift32, CMWC4096.
- V63/dashboard.js SHA-256 prefix a760d7889204529d; V63/engine-test.js prefix 43a8f57bd932ce5c. Executed original archive files: node --check dashboard.js exit 0; node engine-test.js exit 0, output PASS 30000 paired draws and scripted exhaustion.
- Historical ScriptedRolls text counts: V59 HTML 25, V60 HTML 25, MSA V2 HTML 9, MSA V21 HTML 4, prior PakMono HTML 4. No MT19937 text in scanned archive source files. Counts include labels and references, not necessarily definitions.

## UNKNOWN / next action

P0: Locate original backend source or an authorized standalone reference implementation; no backend source recovered from inspected Worker or PakMono GitHub tree. Do not assume MT19937 or CMWC is the stock-game algorithm.
P1: Verify independent reference outputs and compare completed-session statistics, with clear synthetic provenance.
P1: Preserve original archive hashes and separate source claims from executable verification.
No original engine or WebView code replaced. No APK build, device tests or deployment performed.
