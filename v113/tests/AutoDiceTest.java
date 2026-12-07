import com.msa.mgmobserve.*;import java.util.*;
public class AutoDiceTest {
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static final int[][][] pts={ {},{{2,2}},{{1,1},{3,3}},{{1,1},{2,2},{3,3}},{{1,1},{1,3},{3,1},{3,3}},{{1,1},{1,3},{2,2},{3,1},{3,3}},{{1,1},{1,2},{1,3},{3,1},{3,2},{3,3}}};
 static void draw(int[] g,int w,int x,int y,int s,int v){for(int j=0;j<s;j++)for(int i=0;i<s;i++){int col=240;for(int[] p:pts[v]){double dx=i-s*p[0]/4.,dy=j-s*p[1]/4.;if(dx*dx+dy*dy<=s*s*.0064)col=20;}g[(y+j)*w+x+i]=col;}}
 static AutoDice.Pair pair(int a,int b,int x,int y){int[] g=new int[360*720];Arrays.fill(g,110);draw(g,360,x,y,40,a);draw(g,360,x+80,y+12,40,b);return AutoDice.locate(g,360,720);}
 public static void main(String[] args){for(int a=1;a<=6;a++)for(int b=1;b<=6;b++)for(int y:new int[]{180,280,420}){var p=pair(a,b,60,y);ok(p!=null&&p.a.value==a&&p.b.value==b);}
 ok(pair(3,4,60,580)==null);var p=pair(3,4,60,280);var moved=pair(3,4,100,300);var t=new AutoDice.Tracker();
 ok(t.feed(100,true,216,1,null)==null);ok(t.feed(260,true,216,1,null)==null);ok(t.feed(420,true,216,1,null)==null);
 ok(t.feed(580,true,215,1,p)==null);ok(t.feed(740,true,215,1,p)==null);ok(t.feed(900,true,215,1,p)!=null);
 for(int i=1;i<=5;i++)ok(t.feed(900+i*160,true,215,1,p)==null);
 ok(t.feed(1860,true,214,1,p)==null);ok(t.feed(2020,true,214,1,p)==null);ok(t.feed(2180,true,214,1,p)==null);
 ok(t.feed(2340,true,214,1,moved)==null);ok(t.feed(2500,true,214,1,moved)==null);ok(t.feed(2660,true,214,1,moved)!=null);
 ok(t.feed(2820,false,213,1,p)==null);ok(t.feed(2980,true,213,1,p)==null);ok(t.feed(3140,true,213,1,p)==null);ok(t.feed(3300,true,213,1,p)==null);
 var g=new AutoDice.Tracker();g.feed(100,true,216,1,null);g.feed(260,true,216,1,null);g.feed(420,true,216,1,null);g.unavailable(580,false);ok(g.feed(740,true,215,1,p)==null);ok(g.feed(900,true,215,1,p)==null);ok(g.feed(1060,true,215,1,p)!=null);
 g.unavailable(1200,true);ok(g.feed(1360,true,214,1,moved)==null);ok(g.feed(1520,true,214,1,moved)==null);ok(g.feed(1680,true,214,1,moved)==null);
 var s=EventObserver.classify(Arrays.asList(new EventObserver.Word("GO",.5,.81),new EventObserver.Word("x1",.68,.76),new EventObserver.Word("216/40",.5,.93)));
 ok(s.mode==EventObserver.Mode.BOARD&&s.inventory==216&&s.multiplier==1);
 System.out.println("PASS "+n+" auto dice assertions (synthetic face frames and OCR fixtures)");
 }
}
