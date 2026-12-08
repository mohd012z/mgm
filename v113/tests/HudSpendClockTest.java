import com.msa.mgmobserve.HudSpendClock;
public final class HudSpendClockTest{
 static int n;static void ok(boolean v){n++;if(!v)throw new AssertionError("check "+n);}
 static void two(HudSpendClock c,long t,int b,int m,boolean expect){ok(!c.feed(t,true,b,m));ok(c.feed(t+500,true,b,m)==expect);ok(!c.feed(t+500,true,b,m));ok(!c.feed(t+750,true,b,m));}
 public static void main(String[]args){
  HudSpendClock c=new HudSpendClock();two(c,0,361,1,false);
  // Inventory values transcribed from 1183071.mp4; sampling times here are synthetic.
  for(int i=1;i<=6;i++)two(c,i*1500,361-i,1,true);
  two(c,10500,356,1,false); // reward, not a spend
  two(c,12000,353,1,false); // missed/multiple spend, no catch-up
  two(c,13500,352,1,true);
  two(c,15000,350,2,false); // multiplier switch: new baseline
  two(c,16500,348,2,true);
  ok(!c.feed(18000,false,346,2));two(c,18500,346,2,false);two(c,20000,344,2,true);
  two(c,24000,342,2,false); // gap
  ok(!c.feed(25500,true,340,2));ok(!c.feed(25500,true,340,2));ok(!c.feed(25600,true,340,2));ok(c.feed(26000,true,340,2));ok(!c.feed(26500,true,340,2));
  ok(!c.feed(27000,true,null,2));two(c,27500,338,2,false);
  ok(!c.feed(28500,true,336,4));ok(!c.feed(29000,true,338,2));ok(!c.feed(29250,true,338,2));two(c,29500,336,2,true);
  for(int m:new int[]{1,2,3,5,10,20,50,100,200,500,1000}){c.reset();two(c,0,10000,m,false);for(int i=1;i<=8;i++)two(c,i*1500,10000-i*m,m,true);}
  System.out.println("PASS "+n+" HUD spend clock checks");
 }
}
