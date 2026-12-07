import com.msa.mgmobserve.*;
public class LandingTileTest {
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 public static void main(String[] args){
  for(int i=0;i<40;i++)for(int a=1;a<=6;a++)for(int b=1;b<=6;b++)ok(LandingTile.advance(i,a,b,40)==(i+a+b)%40);
  for(int i=0;i<40;i++)ok(LandingTile.valid(LandingTile.reference40(i)));
  ok(LandingTile.advance(38,1,1,40)==0);ok(LandingTile.advance(0,6,6,40)==12);ok(LandingTile.advance(12,6,6,40)==24);
  ok(!LandingTile.valid("UNKNOWN"));ok(!LandingTile.valid(null));ok(LandingTile.reference40(35).equals("Railroad"));ok(LandingTile.reference40(36).equals("Chance"));
  try{LandingTile.advance(40,1,1,40);throw new AssertionError();}catch(IllegalArgumentException expected){ok(true);}
  System.out.println("PASS "+n+" reference board and annotation validation assertions (synthetic board only)");
 }
}