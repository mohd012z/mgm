# MGM V5.9 synthetic verification harness

This separate research module generates completed synthetic sessions compatible with the V5.8 replay schema. It has no Android/game-process interface, memory hooks, runtime address resolver, network, live capture, or future-roll output. Its RNG is an original xorshift test fixture, not a reconstruction of the game's RNG. The model reports retrospective walk-forward accuracy and log loss against an independent fair-dice baseline, after a 70% warmup. It updates only after scoring each held-out observation. Synthetic data cannot be used to claim actual gameplay accuracy.

Run `node v58/research/test_synthetic_harness.cjs` from the repository root. To create a replay fixture locally: `node -e 'console.log(JSON.stringify(require("./v58/research/synthetic_harness.cjs").syntheticSession(12345,128)))' > fixture.json`. Import the completed fixture in the existing offline V5.8 launcher.

The supplied by-name/offset research notes distinguish older reference RVAs from target-build identifiers. These are not executable address verification. No offsets or injection instructions are included. V5.8 Android build and physical overlay testing remain pending. No CI or deployment triggered.
