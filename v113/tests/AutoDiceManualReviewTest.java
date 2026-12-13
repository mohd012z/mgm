import com.msa.mgmobserve.AutoDice;
public final class AutoDiceManualReviewTest {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] args){
  var t=new AutoDice.Tracker();t.feed(100,true,216,1,null);
  for(int i=1;i<=30;i++){t.feed(100+160*i,true,215,1,null);
   if(i<30)ok(t.takeManualReview()==null,"early or unwarranted popup");
  }
  ok(Integer.valueOf(1).equals(t.takeManualReview()),"unreadable roll prompts");
  ok(t.takeManualReview()==null,"once per roll");
  t.reset();t.feed(100,true,216,1,null);
  for(int i=1;i<=31;i++)t.feed(100+160*i,true,216,1,null);
  ok(t.takeManualReview()==null,"same inventory does not prompt");
  t.reset();t.feed(100,true,216,1,null);t.feed(260,true,215,1,null);
  for(int i=2;i<=33;i++)t.feed(100+160*i,false,215,1,null);
  ok(t.takeManualReview()==null,"off board does not prompt");
  t.reset();t.feed(100,true,216,1,null);
  var pair=AutoDiceTest.pair(2,5,60,280);
  t.feed(260,true,216,1,null);t.feed(420,true,216,1,null);
  t.feed(580,true,215,1,pair);t.feed(740,true,215,1,pair);
  var observed=t.feed(900,true,215,1,pair);
  ok(observed!=null&&observed.a==2&&observed.b==5,"dice mapped left to right");
  for(int i=1;i<=31;i++)t.feed(900+160*i,true,215,1,pair);
  ok(t.takeManualReview()==null,"no popup after auto confirmation");
  System.out.println("PASS: timeout once, no false prompt, left-right order, preserve auto detection");
 }
}
