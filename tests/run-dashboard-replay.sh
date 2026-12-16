#!/usr/bin/env bash
set -euo pipefail
cd -- "$(dirname -- "$0")/.."
out="$(mktemp -d)"
trap 'rm -rf -- "$out"' EXIT
src=app/src/main/java/com/msa/mgmobserve
classes=(AutoDice TouchingThreeDice Recognition PendingDiceReview SimulatedPreview RollGrid LandingTile MultiplierCardText SimulationAudit BoardFrameGuard TokenLandingTracker ObserveLaunchGate OfflineTokenLab BrightPipQuads LandingFreshness)
sources=()
for cls in "${classes[@]}"; do sources+=("$src/$cls.java"); done
"${JAVAC:-javac}" -encoding UTF-8 -d "$out" "${sources[@]}" tests/{BrightPips194Test,OfflineTokenLab193Test,OfflineQaOrderedPairsTest,ObserveLaunchGateTest,DashboardReplayTest,AutoRearm185Test,BoardFrameGuardTest,TokenLandingTest,FourFields183Test,NextSimulationTest}.java
java -cp "$out" com.msa.mgmobserve.DashboardReplayTest tests/dashboard-replay.tsv
for cls in BrightPips194Test OfflineTokenLab193Test OfflineQaOrderedPairsTest ObserveLaunchGateTest AutoRearm185Test BoardFrameGuardTest TokenLandingTest FourFields183Test NextSimulationTest; do
  java -cp "$out" "com.msa.mgmobserve.$cls"
done
