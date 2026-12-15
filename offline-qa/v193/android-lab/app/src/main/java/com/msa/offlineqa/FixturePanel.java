package com.msa.offlineqa;

/** Fixed UI test fixtures. No external data, game state, or RNG inference. */
public final class FixturePanel {
    private static final int[][] ROWS = {{2,5},{1,1},{6,6},{3,4}};
    private int index;
    public FixturePanel(int index) {
        if (index < 0 || index > ROWS.length) throw new IllegalArgumentException("fixture index");
        this.index = index;
    }
    public int index() { return index; }
    public boolean hasNext() { return index < ROWS.length; }
    public String preview() {
        if (!hasNext()) return "SELESAI — tiada fixture lagi";
        int[] r = ROWS[index];
        return "UJIAN SINTETIK #" + (index + 1) + "\n" + r[0] + " + " + r[1] + " = " + (r[0] + r[1]);
    }
    public void advance() { if (hasNext()) index++; }
    public void reset() { index = 0; }
}
