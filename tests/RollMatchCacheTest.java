import com.msa.mgmobserve.*;
public class RollMatchCacheTest{
 static void check(boolean yes,String m){if(!yes)throw new AssertionError(m);}
 public static void main(String[] args){
  RollMatchCache c=new RollMatchCache();
  check(c.count(3,4,5)==0,"empty");
  c.addConfirmed(3,4,5,9);c.addConfirmed(3,4,5,12);
  c.addConfirmed(4,3,5,9);c.addConfirmed(3,4,1,9);c.addConfirmed(3,4,5,-1);
  check(c.count(3,4,5)==2,"exact ordered pair and multiplier; no unconfirmed count");
  check(c.countAtTile(3,4,5,9)==1,"same recorded tile only");
  check(c.countAtTile(3,4,5,14)==0,"never guess tile");
  RollMatchCache bounded=new RollMatchCache();
  for(int i=0;i<300;i++)bounded.addConfirmed(5,5,1,9);
  check(bounded.count(5,5,1)==256,"bounded");
  System.out.println("PASS historical matching: ordered dice, multiplier, confirmed tile, and bounded rows");
 }
}
