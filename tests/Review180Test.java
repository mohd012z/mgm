package com.msa.mgmobserve;
import java.util.Random;
public class Review180Test {
 static void check(boolean pass,String message){if(!pass)throw new AssertionError(message);}
 public static void main(String[] args){
  SimulatedPreview p=new SimulatedPreview(new Random(){public int nextInt(int b){return 0;}});
  p.setEnabled(true);p.onReadyHud(true);
  p.afterConfirmedRoll(1,1,1,true);
  p.afterConfirmedRoll(3,4,5,true);
  check(p.verdictFor(1).equals("Tepat")&&p.verdictFor(5).equals("Tersasar"),"only score tested multiplier");
  check(p.verdictFor(3).isEmpty()&&!p.title().contains("HIT"),"no claim for unknown multiplier or title");
  PendingDiceReview r=new PendingDiceReview();r.begin(5);r.draftTile(7);r.suggest(2,4,12);
  check(r.tile()==7&&r.left()==2&&r.right()==4,"manual tile survives new automatic sample");
  r.skip();r.begin(5);r.suggest(2,4,12);check(r.tile()==12,"fresh automatic suggestion fills a new correction");
  TokenLandingTracker t=new TokenLandingTracker();t.seed(36,60,3,TokenLandingTest.frame(36,-1,0));
  t.feed(TokenLandingTest.frame(36,-1,0),60,5,true,100);
  check(t.armed(),"same board multiplier adjustment should not clear tracking");
  check(t.feed(TokenLandingTest.frame(1,-1,0),55,5,true,250)<0,"no instant commit");
  check(t.feed(TokenLandingTest.frame(1,-1,0),55,5,true,400)<0,"not enough samples");
  check(t.feed(TokenLandingTest.frame(1,-1,0),55,5,true,550)==1,"landing after changing multiplier");
  t.seed(36,60,3,TokenLandingTest.frame(36,-1,0));
  t.feed(TokenLandingTest.frame(36,-1,60),60,5,true,100);
  check(!t.armed(),"changed view cannot be rebound");
  System.out.println("PASS per-multiplier verdict, manual and fresh tile prefill, multiplier rebind and changed-view rejection");
 }
}
