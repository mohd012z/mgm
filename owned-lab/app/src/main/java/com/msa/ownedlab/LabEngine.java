package com.msa.ownedlab;
import java.util.Arrays;
public final class LabEngine {
    private long state, iteration;
    private int[] queue = new int[0];
    public LabEngine(long seed) { state = seed == 0 ? 0x9E3779B97F4A7C15L : seed; }
    public synchronized void load(int[] faces) {
        if (faces == null || faces.length > 2000 || faces.length % 2 != 0) throw new IllegalArgumentException("Complete pairs required");
        int[] copy = faces.clone();
        for (int f : copy) if (f < 1 || f > 6) throw new IllegalArgumentException("Faces must be 1–6");
        queue = copy;
    }
    private static long step(long s) { s ^= s << 13; s ^= s >>> 7; s ^= s << 17; return s; }
    private static int face(long s) { return 1 + (int) Long.remainderUnsigned(s, 6); }
    public synchronized long iteration() { return iteration; }
    public synchronized int[] remaining() { return queue.clone(); }
    public synchronized String[] preview(int n) {
        if (n < 0 || n > 1000) throw new IllegalArgumentException("Preview count 0–1000");
        long copy = state;
        String[] out = new String[n];
        for (int i = 0; i < n; i++) {
            int a,b; boolean scripted = i < queue.length / 2;
            if (scripted) { a = queue[2*i]; b = queue[2*i+1]; }
            else { copy = step(copy); a = face(copy); copy = step(copy); b = face(copy); }
            out[i] = a + "," + b + " | total=" + (a+b) + " | " + (scripted ? "local-script" : "local-rng");
        }
        return out;
    }
    public synchronized String roll() {
        String result = preview(1)[0];
        if (queue.length >= 2) queue = Arrays.copyOfRange(queue, 2, queue.length);
        else { long nextIteration = Math.addExact(iteration, 2); state = step(step(state)); iteration = nextIteration; }
        return result;
    }
}
