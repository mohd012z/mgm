package com.msa.mgmobserve;
public final class AutoRearm185Test {
 static AutoDice.Pair pair(int a,int b){
  return new AutoDice.Pair(new AutoDice.Die(a,100,220,32,32),new AutoDice.Die(b,150,220,32,32));
 }
 static void check(boolean b,String label){if(!b)throw new AssertionError(label);}
 public static void main(String[] args){
  AutoDice.Tracker tracker=new AutoDice.Tracker();
  AutoDice.Pair previous=pair(1,2), current=pair(3,4);
  tracker.feed(100,true,60,1,previous,true);
  tracker.feed(300,true,59,1,null,false);
  tracker.feed(1200,true,59,1,null,true);
  check(tracker.takeManualReview()==1,"first unclear roll should await review");
  PendingDiceReview review=new PendingDiceReview();review.begin(1);
  check(!review.supersededBy(59,59)&&!review.supersededBy(59,60)&&!review.supersededBy(59,null),"no fake spend");
  check(review.supersededBy(59,58),"fresh spend ends stale review");
  review.skip();tracker.abandonPendingReview();
  check(!review.hasPending(),"old roll unrecorded");
  check(tracker.feed(1400,true,58,1,null,false)==null,"opening frames not saved");
  check(tracker.feed(1550,true,58,1,current,true)==null,"first stable view");
  check(tracker.feed(1700,true,58,1,current,true)==null,"second stable view");
  AutoDice.Observation found=tracker.feed(1850,true,58,1,current,true);
  check(found!=null&&found.a==3&&found.b==4&&found.multiplier==1,"new roll saved independently");
  check(tracker.feed(2000,true,58,1,current,true)==null,"duplicate rejected");
  System.out.println("PASS one unread roll does not block a new roll; no backfill, guessed result or duplicate");
 }
}
