package com.msa.mgmobserve;
public class RecordPause181Test {
 static void need(boolean pass,String text){if(!pass)throw new AssertionError(text);}
 public static void main(String[] args){
  RecordingClock c=new RecordingClock();
  need(c.mediaTime(1000)==1000,"recording");
  c.toggle(1125);need(c.mediaTime(8000)==-1,"paused frame rejected");
  c.toggle(10125);need(c.mediaTime(10125)==1125,"pause removed from output");
  c.toggle(10250);need(c.mediaTime(11000)==-1,"second pause");
  c.toggle(11250);need(c.mediaTime(11375)==1375,"second pause also removed");
  var a=TokenLandingTest.frame(28,-1,0);
  var b=TokenLandingTest.frame(29,-1,0);
  BoardReturnGate g=new BoardReturnGate(TokenLandingTest.GRID,a,28,186,185,115);
  for(int i=0;i<5;i++)need(g.recheck(b,186,185,115,100+i*130,true)==BoardReturnGate.Result.WAIT,"reject moved token");
  need(g.recheck(a,186,185,115,800,true)==BoardReturnGate.Result.WAIT,"first fresh frame");
  need(g.recheck(a,186,185,115,930,true)==BoardReturnGate.Result.WAIT,"second fresh frame");
  need(g.recheck(a,186,185,115,1060,true)==BoardReturnGate.Result.ACCEPT,"third settled frame");
  need(g.recheck(a,185,185,115,1190,true)==BoardReturnGate.Result.DISCARD,"same image different balance");
  need(g.recheck(a,186,200,115,1320,true)==BoardReturnGate.Result.DISCARD,"new viewport");
  System.out.println("PASS pause/resume timestamps, no frames while paused, fresh known-board return, stale token / balance / viewport rejected");
 }
}
