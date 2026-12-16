package com.msa.mgmobserve;

import java.util.HashMap;
import java.util.Map;

/** In-memory index of previously confirmed local rows. No next-roll or current-position inference. */
public final class RollMatchCache {
 public static final int LIMIT=256;
 private static final class Entry {int count;final int[] tiles=new int[40];}
 private final Map<Integer,Entry> data=new HashMap<>();
 private int accepted;
 private static int key(int a,int b,int multiplier){
  if(a<1||a>6||b<1||b>6||!Recognition.validMultiplier(multiplier))return -1;
  return multiplier*100+a*10+b;
 }
 public void addConfirmed(int a,int b,int multiplier,int tile){
  int key=key(a,b,multiplier);
  if(key<0||tile<0||tile>=40||accepted>=LIMIT)return;
  Entry e=data.get(key);if(e==null){e=new Entry();data.put(key,e);}
  accepted++;e.count++;e.tiles[tile]++;
 }
 public int count(int a,int b,int multiplier){
  Entry e=data.get(key(a,b,multiplier));return e==null?0:e.count;
 }
 public int countAtTile(int a,int b,int multiplier,int tile){
  Entry e=data.get(key(a,b,multiplier));return e==null||tile<0||tile>=40?0:e.tiles[tile];
 }
}
