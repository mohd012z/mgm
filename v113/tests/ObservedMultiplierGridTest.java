import com.msa.mgmobserve.RollGrid;import java.util.*;
public final class ObservedMultiplierGridTest {
 static void ok(boolean b,String s){if(!b)throw new AssertionError(s);}
 public static void main(String[] arg){
  int[] all={1,2,3,5,10,20,50,100,200,500,1000};
  ok(Arrays.equals(all,RollGrid.observedLevels()),"all supported levels exactly once");
  var grid=new RollGrid();
  for(int m:all)ok(grid.cell(m).latest==null,"no fabricated initial roll");
  grid.add(new RollGrid.Entry(2,5,100));grid.add(new RollGrid.Entry(6,3,5));
  for(int m:all){var cell=grid.cell(m);
    if(m==100)ok(cell.count==1&&cell.latest.a==2&&cell.latest.b==5,"same order and observed x100");
    else if(m==5)ok(cell.count==1&&cell.latest.total()==9,"observed x5");
    else ok(cell.count==0&&cell.latest==null,"unobserved multiplier remains empty");
  }
  grid.add(new RollGrid.Entry(1,4,100));
  ok(grid.cell(100).count==2&&grid.cell(100).latest.total()==5,"latest x100 only");
  ok(grid.cell(5).latest.total()==9,"x5 unchanged");
  RollGrid.observedLevels()[0]=99;ok(RollGrid.observedLevels()[0]==1,"immutable levels");
  System.out.println("PASS: 11 multipliers, actual values in original order, empty unobserved buckets, latest per multiplier");
 }
}
