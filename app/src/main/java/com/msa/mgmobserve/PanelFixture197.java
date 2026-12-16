package com.msa.mgmobserve;
/** Synthetic UI QA, never persisted or mixed with the observer. */
final class PanelFixture197 {
 private int count;
 private String card;
 int count(){return count;}
 String card(){return card;}
 boolean commit(int fixtureId){
  if(fixtureId!=count+1||fixtureId>2)return false;
  card=fixtureId==1?MultiplierCardText.render(1,"2 × 5",7,"Tepat"):
                    MultiplierCardText.render(1,"5 × 2",14,"Tidak tepat");
  count++;
  return true;
 }
}
