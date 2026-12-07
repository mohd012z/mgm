package com.msa.mgmobserve;
/** Conservative screen-coordinate mask for MGM's own window. No other window is modified. */
public final class OverlayMask {
 public static int[] clip(int fw,int fh,int sw,int sh,int x,int y,int w,int h,int pad){
  if(fw<=0||fh<=0||fw!=sw||fh!=sh||w<=0||h<=0||pad<0)return null;
  int l=(int)Math.max(0,Math.min(fw,(long)x-pad)),t=(int)Math.max(0,Math.min(fh,(long)y-pad));
  int r=(int)Math.max(0,Math.min(fw,(long)x+w+pad)),b=(int)Math.max(0,Math.min(fh,(long)y+h+pad));
  return l<r&&t<b?new int[]{l,t,r,b}:null;
 }
 public static int[] union(int[] a,int[] b){if(a==null)return b==null?null:b.clone();if(b==null)return a.clone();return new int[]{Math.min(a[0],b[0]),Math.min(a[1],b[1]),Math.max(a[2],b[2]),Math.max(a[3],b[3])};}
 private OverlayMask(){}
}
