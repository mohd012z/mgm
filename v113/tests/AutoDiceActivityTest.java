import com.msa.mgmobserve.AutoDice;
public final class AutoDiceActivityTest {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 static AutoDice.Tracker armed(AutoDice.Pair p){var t=new AutoDice.Tracker();
  t.feed(100,true,216,1,null);t.feed(260,true,216,1,null);t.feed(420,true,216,1,null);
  t.feed(580,true,215,1,p);return t;
 }
 public static void main(String[] args){
  var p=AutoDiceTest.pair(2,5,60,280);ok(p!=null,"pair fixture");
  var t=armed(p);ok(t.feed(740,true,null,1,p)==null,"incomplete HUD cannot confirm");
  ok(t.feed(900,true,215,1,p)==null,"first fresh frame");
  ok(t.feed(1060,true,215,1,p)==null,"second fresh frame");
  var got=t.feed(1220,true,215,1,p);
  ok(got!=null&&got.a==2&&got.b==5,"short HUD dropout preserves valid roll, requires 3 fresh frames");
  ok(t.feed(1380,true,215,1,p)==null,"same roll must not repeat");
  t=armed(p);t.unavailable(740,true);
  for(int i=0;i<5;i++)ok(t.feed(900+i*160,true,215,1,p)==null,"event change invalidates roll");
  t=armed(p);t.feed(2500,true,null,1,p);
  for(int i=0;i<5;i++)ok(t.feed(2600+i*160,true,215,1,p)==null,"long gap expires roll");
  t=armed(p);t.feed(740,true,215,7,p);
  for(int i=0;i<5;i++)ok(t.feed(900+i*160,true,215,1,p)==null,"invalid multiplier resets");
  System.out.println("PASS: brief HUD drop, 3 fresh frames, no duplicates, event switch, stale and invalid HUD");
 }
}
