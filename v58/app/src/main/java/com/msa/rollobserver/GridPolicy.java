package com.msa.rollobserver;
/** Pure dimension policy; independent of Android runtime. */
public final class GridPolicy {
 private GridPolicy(){}
 public static int clamp(int value,int min,int max){return Math.max(min,Math.min(max,value));}
 public static int bodyPx(int cap,int measured,int manual,boolean auto){return Math.max(1,Math.min(Math.max(1,cap),Math.max(1,auto?measured:manual)));}
}
