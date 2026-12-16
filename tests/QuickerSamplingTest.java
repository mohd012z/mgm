import com.msa.mgmobserve.AutoDice;
class QuickerSamplingTest{
 public static void main(String[] args){
  AutoDice.Tracker t=new AutoDice.Tracker();
  var pair=AutoDiceTest.pair(2,6,60,280);
  t.feed(0,true,99,1,null,true,false);
  t.feed(125,true,99,1,null,true,false);
  t.feed(250,true,99,1,null,true,false);
  t.feed(375,true,98,1,pair,false,false);
  if(!t.awaitingFaces())throw new AssertionError("spend arms quicker period");
  if(t.feed(458,true,98,1,pair,false,true)!=null)throw new AssertionError("too early");
  if(t.feed(541,true,98,1,pair,false,true)!=null)throw new AssertionError("three samples but too early");
  var actual=t.feed(624,true,98,1,pair,false,true);
  if(actual==null||actual.a!=2||actual.b!=6||t.awaitingFaces())throw new AssertionError("confirm, then idle");
  System.out.println("PASS quicker frames do not shorten the observation window");
 }
}
