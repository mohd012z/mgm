package com.msa.mgmobserve;
/** Optional independent simulation clock. A stable HUD spend is evidence of inventory change,
 * not a confirmed dice pair or proof that a game roll completed. No game RNG input. */
public final class HudSpendClock {
 public static final long MAX_GAP=2800, MIN_CONFIRM=250;
 private Integer baseline,candidate,mult;
 private long last=-1,first=-1;
 public void reset(){baseline=candidate=mult=null;last=first=-1;}
 private boolean valid(Integer m){if(m==null)return false;for(int i:PreparedRolls.levels())if(i==m)return true;return false;}
 public boolean feed(long time,boolean board,Integer balance,Integer multiplier){
  if(!board||balance==null||balance<0||!valid(multiplier)||time<0){reset();return false;}
  if(last>=0&&time<=last)return false;
  if(last>=0&&(time-last>MAX_GAP||!multiplier.equals(mult)))reset();
  last=time;mult=multiplier;
  if(!balance.equals(candidate)){candidate=balance;first=time;return false;}
  if(time-first<MIN_CONFIRM)return false;
  if(baseline==null){baseline=candidate;return false;}
  if(baseline.equals(candidate))return false;
  long delta=(long)baseline-candidate;baseline=candidate;
  return delta==multiplier;
 }
}
