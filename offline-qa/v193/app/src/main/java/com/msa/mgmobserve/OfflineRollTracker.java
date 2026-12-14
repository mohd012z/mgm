package com.msa.mgmobserve;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Replay of committed synthetic lab rows only. No capture or game access. */
final class OfflineRollTracker {
    static final int LIMIT = 30;
    static final class Row {
        final long sequence;
        final int left, right, multiplier, from, to;
        Row(long sequence, int left, int right, int multiplier, int from) {
            this.sequence = sequence; this.left = left; this.right = right;
            this.multiplier = multiplier; this.from = from;
            this.to = (from + left + right) % 40;
        }
        String label() {
            return "#" + sequence + " · " + left + "+" + right + " · ×" + multiplier
                + " · petak " + from + " → " + to;
        }
    }
    private final ArrayDeque<Row> rows = new ArrayDeque<>();
    private long lastSequence;
    private int position;
    OfflineRollTracker(long previousSequence, int initialPosition) {
        if (previousSequence < 0 || initialPosition < 0 || initialPosition >= 40)
            throw new IllegalArgumentException("Invalid replay checkpoint");
        lastSequence = previousSequence; position = initialPosition;
    }
    synchronized void append(long sequence, int left, int right, int multiplier) {
        if (sequence <= lastSequence || left < 1 || left > 6 || right < 1 || right > 6
                || !validMultiplier(multiplier))
            throw new IllegalArgumentException("Invalid or duplicate committed row");
        Row row = new Row(sequence, left, right, multiplier, position);
        if (rows.size() == LIMIT) rows.removeFirst();
        rows.addLast(row); lastSequence = sequence; position = row.to;
    }
    private static boolean validMultiplier(int multiplier) {
        switch (multiplier) {
            case 1: case 2: case 3: case 5: case 10: case 20: case 50:
            case 100: case 200: case 500: case 1000: return true;
            default: return false;
        }
    }
    synchronized int position() { return position; }
    synchronized List<Row> snapshot() { return Collections.unmodifiableList(new ArrayList<>(rows)); }
    synchronized String summary() {
        if (rows.isEmpty()) return "Belum ada roll sintetik yang disimpan.";
        StringBuilder text = new StringBuilder("REKOD SINTETIK · petak akhir #" + position + "\n");
        for (Row row : rows) text.append('\n').append(row.label());
        return text.toString();
    }
}
