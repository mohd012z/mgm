import com.msa.mgmobserve.AutoDice;
import java.util.Arrays;
public class VisibleDiceOrderTest {
 static void check(int x1,int y1,int x2,int y2,String label){
  int[] p=new int[360*720]; Arrays.fill(p,110);
  AutoDiceTest.draw(p,360,x1,y1,40,2);
  AutoDiceTest.draw(p,360,x2,y2,40,5);
  AutoDice.Pair pair=AutoDice.locate(p,360,720);
  if(pair==null||pair.a.value!=2||pair.b.value!=5)throw new AssertionError(label);
  AutoDice.Tracker t=new AutoDice.Tracker();
  if(t.feed(100,true,50,1,null,true)!=null||t.feed(250,true,49,1,pair,false)!=null||t.feed(400,true,49,1,pair,false)!=null)throw new AssertionError("unsettled first roll recorded");
  var o=t.feed(550,true,49,1,pair,true);
  if(o==null||o.a+o.b!=7||t.feed(700,true,49,1,pair,true)!=null)throw new AssertionError("first confirmed roll must record once");
 }
 public static void main(String[] args){
  check(140,250,140,315,"vertical: upper must be die 1");
  check(152,250,140,315,"near vertical with upper die to the right");
  check(75,260,155,251,"horizontal: left must be die 1");
  System.out.println("PASS vertical, near-vertical, horizontal and first-roll exactly once");
 }
}
