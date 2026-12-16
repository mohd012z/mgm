package com.msa.mgmobserve;
public class RecoverRollTest {
 private static void check(boolean pass,String why){if(!pass)throw new AssertionError(why);}
 public static void main(String[] args){
  AutoDice.Tracker t=new AutoDice.Tracker();
  t.feed(0,true,57,1,null,true);
  t.feed(500,true,56,1,null,false);
  t.feed(1000,true,56,1,null,false);
  t.feed(1380,true,56,1,null,true);
  check(t.takeManualReview()==1,"settled unread pair offers correction before 4.5s");
  check(t.takeManualReview()==null,"one prompt from spend");
  t.feed(1900,true,56,2,null,true);
  check(t.takeManualReview()==null,"multiplier change is not a roll");
  var p=new PendingDiceReview();
  check(p.begin(1)&&!p.begin(2),"one pending slot");
  p.draft(5,0);
  check(p.hasPending()&&p.left()==5&&p.right()==0,"outside/back keeps draft");
  check(!p.complete(5,0,1)&&!p.complete(5,2,2),"no incomplete or wrong-multiplier commit");
  check(p.complete(5,2,1)&&!p.complete(5,2,1),"commit once");
  check(p.begin(5),"new roll allowed");p.skip();check(!p.hasPending(),"explicit skip clears");
  check(LandingTile.advanceAnchor40(38,4,3)==5 && LandingTile.advanceAnchor40(5,3,3)==11,"moves reference after confirmed dice");
  check(LandingTile.advanceAnchor40(5,1,1)==-1,"Chance invalidates reference");
  System.out.println("PASS early unread fallback, preserved draft, zero duplicate saves and updated reference tile");
 }
}
