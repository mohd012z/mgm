package com.msa.mgmobserve;

import java.util.Random;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;

/** Independent synthetic QA only; no game state, capture, network or prediction. */
public final class NUnitInspiredQaTest {
    private static final int[] LEVELS = {1,2,3,5,10,20,50,100,200,500,1000};
    private static final int SAMPLES = 100_000;
    private static final long SEED = 194L;
    private static final class Context {
        final Random fixture;
        int assertions;
        Context(long seed) { fixture = new Random(seed); }
        void check(boolean ok, String message) {
            assertions++;
            if (!ok) throw new AssertionError(message);
        }
        void rejects(Runnable fn) {
            try { fn.run(); } catch (IllegalArgumentException expected) { assertions++; return; }
            throw new AssertionError("Invalid input accepted");
        }
        boolean event(double p) {
            if (!Double.isFinite(p) || p < 0 || p > 1) throw new IllegalArgumentException("probability");
            return p == 1 || (p != 0 && fixture.nextDouble() < p);
        }
        int octet() { return fixture.nextInt(256); }
    }
    private record Fixture(int[] pairs, int[] trace) {}
    private static Fixture runFixture(long seed, int count) {
        Context c = new Context(seed);
        OfflineRollTracker tracker = new OfflineRollTracker(0, 0);
        int[] pairs = new int[36], trace = new int[count];
        int expected = 0;
        for (int i = 1; i <= count; i++) {
            int a = c.fixture.nextInt(6) + 1, b = c.fixture.nextInt(6) + 1;
            int multiplier = LEVELS[c.fixture.nextInt(LEVELS.length)];
            tracker.append(i, a, b, multiplier);
            expected = (expected + a + b) % 40;
            c.check(tracker.position() == expected, "fixture state mismatch");
            pairs[(a-1)*6 + b-1]++;
            trace[i-1] = ((a * 7 + b) * 1001 + multiplier) * 40 + expected;
        }
        c.check(tracker.snapshot().size() == Math.min(count, 30), "history bound");
        return new Fixture(pairs, trace);
    }
    public static void main(String[] args) throws Exception {
        Context c = new Context(SEED);
        c.check(!c.event(0), "zero probability");
        c.check(c.event(1), "certain probability");
        c.rejects(() -> c.event(-0.1)); c.rejects(() -> c.event(1.1));
        c.rejects(() -> c.event(Double.NaN)); c.rejects(() -> c.event(Double.POSITIVE_INFINITY));
        boolean[] bytes = new boolean[256];
        for (int i=0; i<10_000; i++) bytes[c.octet()] = true;
        for (boolean seen : bytes) c.check(seen, "octet coverage");
        Fixture first = runFixture(SEED, SAMPLES);
        c.check(Arrays.equals(first.trace(), runFixture(SEED, SAMPLES).trace()), "seeded replay");
        c.check(!Arrays.equals(first.trace(), runFixture(SEED+1, SAMPLES).trace()), "seed negative control");
        var pool = Executors.newFixedThreadPool(2);
        try {
            Callable<Fixture> task = () -> runFixture(SEED, SAMPLES);
            var x = pool.submit(task); var y = pool.submit(task);
            c.check(Arrays.equals(first.trace(),x.get().trace()), "context isolation A");
            c.check(Arrays.equals(first.trace(),y.get().trace()), "context isolation B");
        } finally { pool.shutdownNow(); }
        c.check(Arrays.stream(first.pairs()).sum()==SAMPLES, "sample count");
        double expected = SAMPLES / 36.0, chi = 0;
        for (int n : first.pairs()) chi += (n-expected)*(n-expected)/expected;
        c.check(chi < 53.2033485, "fixed-seed pair-distribution regression");
        System.out.printf(java.util.Locale.ROOT,
            "PASS %d checks; 5 x %d synthetic state checks; pair chi-square=%.6f (df=35)%n",
            c.assertions, SAMPLES, chi);
    }
}
