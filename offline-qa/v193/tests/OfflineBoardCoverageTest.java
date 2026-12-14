package com.msa.mgmobserve;

/** Synthetic fixtures only. No external game, capture, or network input. */
public final class OfflineBoardCoverageTest {
    public static void main(String[] args) {
        int checks = 0;
        int[] levels = {1,2,3,5,10,20,50,100,200,500,1000};
        for (int start = 0; start < 40; start++) {
            for (int a = 1; a <= 6; a++) for (int b = 1; b <= 6; b++) {
                for (int m : levels) {
                    OfflineRollTracker t = new OfflineRollTracker(0, start);
                    t.append(1, a, b, m);
                    OfflineRollTracker.Row r = t.snapshot().get(0);
                    if (r.from != start || r.to != (start+a+b)%40 || t.position()!=r.to || r.multiplier!=m)
                        throw new AssertionError("Synthetic board transition mismatch");
                    checks++;
                    try { t.append(1, a, b, m); throw new AssertionError("Duplicate accepted"); }
                    catch (IllegalArgumentException expected) { checks++; }
                    if (t.snapshot().size()!=1 || t.position()!=r.to) throw new AssertionError("Duplicate mutated state");
                    checks++;
                }
            }
        }
        System.out.println("PASS " + checks + " checks across 40 synthetic tiles, 36 pairs, 11 multipliers");
    }
}
