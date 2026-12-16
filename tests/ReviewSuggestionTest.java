package com.msa.mgmobserve;
public class ReviewSuggestionTest {
 static void need(boolean c){if(!c)throw new AssertionError();}
 public static void main(String[] args){
  PendingDiceReview p=new PendingDiceReview();need(p.begin(3));p.suggest(1,4,1);
  need(p.left()==1&&p.right()==4&&p.tile()==1&&p.hasPending());
  p.suggest(0,0,-1);need(p.left()==0&&p.right()==0&&p.tile()==-1);
  p.suggest(0,4,1);need(p.left()==0&&p.right()==4&&p.tile()==1);
  p.draft(2,4);p.draftTile(7);p.suggest(1,4,1);need(p.left()==2&&p.right()==4&&p.tile()==7);
  need(!p.complete(2,4,5)&&p.hasPending());
  need(p.complete(2,4,3)&&!p.hasPending());
  need(p.begin(3));need(p.left()==0&&p.right()==0&&p.tile()==-1);
  System.out.println("PASS provisional suggestions, partial input, draft preservation, multiplier isolation");
 }
}
