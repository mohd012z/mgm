package com.msa.mgmobserve;

/** Reference movement, not visual confirmation of the final game state. */
public final class RollPosition {
 private RollPosition(){}
 public static int safeNext(int from,int a,int b){
  return from<0||from>=40||a<1||a>6||b<1||b>6?-1:LandingTile.advanceAnchor40(from,a,b);
 }
 public static int resume(int tile,int savedBalance,int balance,long savedAt,long now){
  return tile>=0&&tile<40&&savedAt>0&&now>=savedAt&&now-savedAt<=90000&&balance>=0&&balance==savedBalance?tile:-1;
 }
 public static boolean redirect(EventObserver.Mode mode){
  return mode==EventObserver.Mode.CHANCE||mode==EventObserver.Mode.JAIL||mode==EventObserver.Mode.SESSION_ENDED;
 }
}
