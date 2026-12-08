import com.msa.mgmobserve.PreparedRolls;
public final class PreparedRollsTest {
 static int n;static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static void reject(Runnable r){boolean yes=false;try{r.run();}catch(RuntimeException e){yes=true;}ok(yes);}
 static boolean same(PreparedRolls.Roll a,PreparedRolls.Roll b){return a.a==b.a&&a.b==b.b&&a.position==b.position&&a.multiplier==b.multiplier;}
 public static void main(String[] args){
  PreparedRolls.State s=PreparedRolls.initial(123456);int[] levels=PreparedRolls.levels();ok(levels.length==11);levels[0]=99;ok(PreparedRolls.levels()[0]==1);
  int changed=0;for(int i=0;i<1000;i++){PreparedRolls.State old=s,restored=PreparedRolls.State.decode(s.seed,s.revision,s.encode(),s.encodeStreams());int[] positions=s.positions();s=PreparedRolls.commit(s,s.revision);ok(s.revision==old.revision+1);for(int j=0;j<11;j++){int m=PreparedRolls.levels()[j];PreparedRolls.Roll a=PreparedRolls.peek(old,m),b=PreparedRolls.peek(restored,m),c=PreparedRolls.peek(s,m);ok(same(a,b));ok(a.a>=1&&a.a<=6&&a.b>=1&&a.b<=6);ok(a.total()>=2&&a.total()<=12);ok(a.position==(positions[j]+a.total())%40);ok(s.positions()[j]==a.position);if(a.a!=c.a||a.b!=c.b)changed++;}PreparedRolls.State latest=s;reject(()->PreparedRolls.commit(latest,old.revision));}
  ok(changed>10000);PreparedRolls.State last=s;reject(()->PreparedRolls.peek(last,4));reject(()->PreparedRolls.State.decode(0,0,"1,2"));reject(()->PreparedRolls.State.decode(0,0,"0,0,0,0,0,0,0,0,0,0,40"));reject(()->PreparedRolls.commit(new PreparedRolls.State(0,Long.MAX_VALUE,new int[11]),Long.MAX_VALUE));
  int[] copy=s.positions();copy[0]=99;ok(s.positions()[0]!=99);System.out.println("PASS "+n+" prepared simulation checks");
 }
}
