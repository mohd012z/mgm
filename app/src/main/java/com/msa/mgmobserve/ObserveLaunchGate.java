package com.msa.mgmobserve;

/** One foreground launch after a matching, recent capture-ready reply. */
final class ObserveLaunchGate {
    private static final long TIMEOUT_MS = 8000;
    private int id;
    private boolean pending, ready;
    private long started;
    int begin(long now) {
        pending = true;
        ready = false;
        started = now;
        return ++id;
    }
    boolean reply(int request, boolean success) {
        if (!pending || id != request) return false;
        if (!success) cancel();
        else ready = true;
        return true;
    }
    boolean take(long now, boolean focused, boolean captureReady) {
        if (pending && (now < started || now - started > TIMEOUT_MS)) cancel();
        if (!pending || !ready || !focused || !captureReady) return false;
        cancel();
        return true;
    }
    void cancel() { pending = false; ready = false; }
}
