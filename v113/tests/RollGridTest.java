import com.msa.mgmobserve.*;import java.util.*;
public class RollGridTest {
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 public static void main(String[] args){
 RollGrid g=new RollGrid();ok(g.cell(1).count==0&&g.cell(1).latest==null);
 for(int i=0;i<500;i++)g.add(new RollGrid.Entry(1,4,1));
 ok(g.size()==500&&g.cell(1).count==500);g.add(new RollGrid.Entry(6,6,100));ok(g.cell(1).count==499&&g.cell(100).latest.total()==12);ok(g.cell(1).latest.total()==5);
 ok(Arrays.equals(RollGrid.levels(false),new int[]{1,2,3,5,10,20,50,100}));ok(Arrays.equals(RollGrid.levels(true),new int[]{100,200,500,1000}));
 RollGrid.Simulation lab=new RollGrid.Simulation(new Random(){public int nextInt(int b){return 2;}});for(int i=1;i<=1000;i++){RollGrid.Entry e=lab.next(5);ok(e.a==3&&e.b==3&&lab.sequence()==i&&lab.cost()==i*5L);}
 ok(lab.grid().size()==500&&lab.grid().cell(5).count==500);ok(g.cell(5).count==0);
 try{lab.next(7);throw new AssertionError();}catch(IllegalArgumentException expected){ok(lab.sequence()==1000&&lab.cost()==5000);}
 try{new RollGrid.Entry(0,4,1);throw new AssertionError();}catch(IllegalArgumentException expected){ok(true);}
 System.out.println("PASS "+n+" bounded grid / independent commit assertions");
 }
}