package com.msa.preview;
public final class NativeLab {
 static { System.loadLibrary("mgm_native"); }
 public static native int[] nextEight();
 public static native int preview();
 public static native int commit();
 public static native void trace(boolean enabled);
 public static native long traces();
}
