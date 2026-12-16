package com.msa.mgmobserve;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Random;

public final class DashboardReplayTest {
    private static final int[][] REFERENCE = {{1, 2}, {4, 5}, {5, 4}};

    static void eq(Object expected, Object actual, String label) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError(label + ": expected " + expected + ", got " + actual);
        }
    }

    static Random repeatedPair(int a, int b) {
        return new Random(0) {
            int i;
            @Override public int nextInt(int bound) {
                eq(6, bound, "six die faces");
                return ((i++ & 1) == 0 ? a : b) - 1;
            }
        };
    }

    static void orderedFaces() {
        for (int first = 1; first <= 6; first++) {
            for (int second = 1; second <= 6; second++) {
                SimulatedPreview preview = new SimulatedPreview(repeatedPair(first, second));
                preview.setEnabled(true);
                preview.onReadyHud(true);
                for (int level : RollGrid.observedLevels()) {
                    eq(first + " × " + second, preview.diceFacesFor(level), "ordered faces ×" + level);
                }
                if (first != second) {
                    preview.afterConfirmedRoll(second, first, 1, true);
                    eq("Jumlah sama", preview.verdictFor(1), "reversed pair is not exact");
                    eq("×1\n" + first + " × " + second + "\nPetak —\nLalu: MISS",
                        preview.dashboardCard(1, 9, true, false), "pending hides previous reference");
                }
            }
        }
    }

    public static void main(String[] args) throws Exception {
        orderedFaces();
        SimulatedPreview preview = new SimulatedPreview(new Random(0) {
            int calls;
            @Override public int nextInt(int bound) {
                int i = calls++;
                return REFERENCE[i / (2 * RollGrid.observedLevels().length)][i % 2] - 1;
            }
        });
        preview.setEnabled(true);
        preview.onReadyHud(true);
        eq("×1\n1 × 2\n#2 Community Chest\nLalu: —",
           preview.dashboardCard(1, 39, false, false), "verified initial anchor");
        AutoDice.Tracker tracker = new AutoDice.Tracker();
        int commits = 0;
        for (String row : Files.readAllLines(Path.of(args[0]))) {
            if (row.startsWith("#") || row.isBlank()) continue;
            String[] f = row.split("\t");
            int a = Integer.parseInt(f[3]), b = Integer.parseInt(f[4]);
            AutoDice.Pair pair = a == 0 ? null : AutoRearm185Test.pair(a, b);
            AutoDice.Observation roll = tracker.feed(Long.parseLong(f[0]), true,
                Integer.parseInt(f[1]), 1, pair, Boolean.parseBoolean(f[2]));
            eq(f[5], roll == null ? "-" : roll.a + ":" + roll.b, "commit at " + f[0]);
            if (roll == null) continue;
            preview.afterConfirmedRoll(roll.a, roll.b, roll.multiplier, true);
            int[] checkpoints = {8, 17};
            String[] faceText = {"4 × 5", "5 × 4"};
            String[] tileText = {"#17 Community Chest", "#26 Atlantic Avenue"};
            int currentTile = checkpoints[commits];
            // Tile supplied only as synthetic ground truth, not inferred from observed dice.
            eq("×1\n" + faceText[commits] + "\nPetak —\nLalu: MISS",
                preview.dashboardCard(1, currentTile, false, true), "unconfirmed landing");
            eq("×1\n" + faceText[commits] + "\n" + tileText[commits] + "\nLalu: MISS",
                preview.dashboardCard(1, currentTile, false, false), "fresh settled anchor");
            commits++;
        }
        eq(2, commits, "exactly two commits; repeated frames do not reroll");
        System.out.println("PASS: 36 ordered pairs at 11 multipliers; 11 replay frames, 2 commits, fresh/pending tile and no duplicate");
    }
}
