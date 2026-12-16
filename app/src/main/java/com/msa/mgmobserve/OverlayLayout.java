package com.msa.mgmobserve;
/** Pure bounded settings shared by overlay and tests. */
public final class OverlayLayout {
 public static int mode(int n){return Math.max(0,Math.min(2,n));}
 public static int width(int n){return Math.max(144,Math.min(320,n));}
 public static int font(int n){return Math.max(10,Math.min(18,n));}
 public static int panelWidth(int mode,int requested,int available){return Math.max(1,Math.min(available,mode(mode)==0?48:mode(mode)==1?Math.min(180,width(requested)):width(requested)));}
 public static int clamp(int value,int screen,int size){return Math.max(0,Math.min(value,Math.max(0,screen-size)));}
 public static float fraction(int value,int screen,int size){int max=Math.max(0,screen-size);return max==0?0:clamp(value,screen,size)/(float)max;}
 public static int position(float fraction,int screen,int size){return clamp(Math.round((Float.isFinite(fraction)?Math.max(0,Math.min(1,fraction)):0)*Math.max(0,screen-size)),screen,size);}
 private OverlayLayout(){}

 public static int drag(int origin,int delta,int display,int size){
  long maximum=Math.max(0L,(long)display-size);
  return (int)Math.max(0L,Math.min(maximum,(long)origin+delta));
 }
}