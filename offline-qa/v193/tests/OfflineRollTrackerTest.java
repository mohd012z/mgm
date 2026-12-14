package com.msa.mgmobserve;
public class OfflineRollTrackerTest {
 static int n;
 static void check(boolean condition,String label){n++;if(!condition)throw new AssertionError(label);}
 static void rejects(Runnable fn){try{fn.run();throw new AssertionError("Accepted invalid row");}catch(IllegalArgumentException expected){n++;}}
 public static void main(String[] args){
  OfflineRollTracker t=new OfflineRollTracker(20,37);
  check(t.snapshot().isEmpty(),"empty");
  t.append(21,2,3,10);check(t.position()==2,"wrap 37+5");
  t.append(23,6,6,1000);check(t.position()==14,"sequence gap valid");
  check(t.snapshot().get(0).from==37,"origin retained");
  check(t.snapshot().get(1).to==14,"landing retained");
  rejects(()->t.append(23,1,1,1));rejects(()->t.append(22,1,1,1));
  rejects(()->t.append(24,0,1,1));rejects(()->t.append(24,1,7,1));rejects(()->t.append(24,1,1,4));
  check(t.position()==14&&t.snapshot().size()==2,"invalid inputs atomic");
  for(int i=24;i<64;i++)t.append(i,1,1,1);
  check(t.snapshot().size()==30,"bounded history");check(t.snapshot().get(0).sequence==34,"oldest evicted");
  check(t.position()==14,"full wraps");
  check(t.summary().contains("REKOD SINTETIK"),"source label");
  rejects(()->new OfflineRollTracker(0,40));
  var c=new RecordingClock();check(c.mediaTime(100)==100,"initial clock");c.toggle(200);check(c.mediaTime(500)==-1,"paused");c.toggle(600);check(c.mediaTime(700)==300,"resume removes pause");
  System.out.println("PASS "+n+" assertions: synthetic replay, boundaries, duplicate rejection, bounded history, recording clock");
 }
}
