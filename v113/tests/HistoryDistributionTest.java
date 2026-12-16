import com.msa.mgmobserve.HistoryDistribution;
public final class HistoryDistributionTest {
 private static int n;private static void check(boolean ok){n++;if(!ok)throw new AssertionError("check "+n);}
 public static void main(String[] args){HistoryDistribution h=new HistoryDistribution();check(h.accepted()==0);check(h.referenceExpected(7)==0);for(int a=1;a<=6;a++)for(int b=1;b<=6;b++)h.add(a,b,a+b);check(h.accepted()==36);for(int t=2;t<=12;t++)check(h.observed(t)==h.referenceExpected(t));h.add(0,6,6);h.add(4,5,7);h.skip();check(h.skipped()==3);check(h.accepted()==36);for(int i=0;i<100000;i++)h.add(1,1,2);check(h.accepted()==100036);check(h.observed(2)==100001);HistoryDistribution synthetic=new HistoryDistribution();synthetic.add(6,6,12);check(synthetic.accepted()==1);check(h.accepted()==100036);check(h.report(synthetic).contains("not a game forecast"));check(h.report(synthetic).contains("synthetic 1"));System.out.println("PASS "+n+" historical distribution assertions");}
}
