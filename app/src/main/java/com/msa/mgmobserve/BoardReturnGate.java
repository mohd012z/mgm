package com.msa.mgmobserve;

/** Session-local revalidation. This proves continuity, not recognition on a new board. */
final class BoardReturnGate {
 final double[][] grid;
 private final TokenLandingTracker.Sample baseline;
 final int tile,inventory,width,height;
 private long firstGood=-1;
 private int good;
 BoardReturnGate(double[][] grid,TokenLandingTracker.Sample baseline,int tile,int inventory,int width,int height){
  this.grid=grid;this.baseline=baseline;this.tile=tile;this.inventory=inventory;this.width=width;this.height=height;
 }
 enum Result { WAIT, ACCEPT, DISCARD }
 Result recheck(TokenLandingTracker.Sample current,int balance,int w,int h,long now,boolean ready){
  if(balance!=inventory||w!=width||h!=height)return Result.DISCARD;
  if(!ready||current==null){good=0;firstGood=-1;return Result.WAIT;}
  if(!TokenLandingTracker.sameBoard(baseline,current,tile)){good=0;firstGood=-1;return Result.WAIT;}
  if(good++==0)firstGood=now;
  return good>=3&&now-firstGood>=240?Result.ACCEPT:Result.WAIT;
 }
}
