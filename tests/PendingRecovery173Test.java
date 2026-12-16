package com.msa.mgmobserve;
public class PendingRecovery173Test {
 static void check(boolean b,String m){if(!b)throw new AssertionError(m);}
 static AutoDice.Tracker pending(){
  var tracker=new AutoDice.Tracker();
  tracker.feed(0,true,161,1,null,true);
  tracker.feed(500,true,160,1,null,false);
  tracker.feed(1300,true,160,1,null,true);
  check(tracker.takeManualReview()==1,"early review is offered once");
  return tracker;
 }
 public static void main(String[] args)throws Exception{
  var api=AutoDice.Tracker.class.getMethod("feedPending",long.class,Integer.class,Integer.class,AutoDice.Pair.class,boolean.class,boolean.class);
  var p=new AutoDice.Pair(new AutoDice.Die(3,100,200,40,40),new AutoDice.Die(3,150,190,40,40));
  var t=pending();
  check(api.invoke(t,1400L,160,1,p,true,true)==null,"one frame is not enough");
  check(api.invoke(t,1520L,160,1,p,true,true)==null,"two frames are not enough");
  var o=(AutoDice.Observation)api.invoke(t,1640L,160,1,p,true,true);
  check(o!=null&&o.a==3&&o.b==3,"same-spend late visible 3+3 commits");
  check(api.invoke(t,1800L,160,1,p,true,true)==null,"no duplicate");
  t=pending();check(api.invoke(t,1400L,159,1,p,true,true)==null,"different roll cannot fill earlier gap");
  check(api.invoke(t,1640L,160,1,p,true,true)==null,"a different roll invalidates retry");
  t=pending();check(api.invoke(t,5100L,160,1,p,true,true)==null,"old capture cannot backfill");
  System.out.println("PASS late same-spend 3+3 auto review, no double-save, no newer or expired roll reuse");
 }
}
