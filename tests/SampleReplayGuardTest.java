import com.msa.mgmobserve.SampleReplayGuard;
import com.msa.mgmobserve.SampleReplayGuard.Checkpoint;
public final class SampleReplayGuardTest {
 static int checks;
 static void check(boolean b){checks++;if(!b)throw new AssertionError("check "+checks);}
 static void reject(Runnable r){boolean ok=false;try{r.run();}catch(RuntimeException e){ok=true;}check(ok);}
 public static void main(String[] a){
  Checkpoint c=new Checkpoint(0,0,8);int[] writes={0};
  for(int i=0;i<8;i++){Checkpoint old=c;c=SampleReplayGuard.change(c,c,8,false,n->{writes[0]++;return true;});check(c.cursor==i+1);check(c.revision==i+1);check(c.equals(SampleReplayGuard.decode(c.encode(),8)));Checkpoint saved=c;reject(()->SampleReplayGuard.change(old,saved,8,false,n->{throw new AssertionError("stale write");}));}
  check(writes[0]==8);check(SampleReplayGuard.change(c,c,8,false,n->{throw new AssertionError("end write");})==c);
  Checkpoint end=c;reject(()->SampleReplayGuard.change(end,end,8,true,n->false));check(end.cursor==8);
  c=SampleReplayGuard.change(c,c,8,true,n->true);check(c.cursor==0&&c.revision==9);Checkpoint reset=c;reject(()->SampleReplayGuard.change(new Checkpoint(0,0,8),reset,8,false,n->true));
  for(String s:new String[]{"", "1:-1", "1:9", "9223372036854775808:0", "1:0:0", "abc"})reject(()->SampleReplayGuard.decode(s,8));
  reject(()->SampleReplayGuard.change(new Checkpoint(Long.MAX_VALUE,0,8),new Checkpoint(Long.MAX_VALUE,0,8),8,false,n->true));
  for(int i=0;i<1000;i++){Checkpoint old=c;c=SampleReplayGuard.change(c,c,8,c.cursor==8,n->true);check(c.revision==old.revision+1);check(c.cursor==(old.cursor==8?0:old.cursor+1));check(c.equals(SampleReplayGuard.decode(c.encode(),8)));}
  System.out.println("PASS "+checks+" checkpoint assertions");
 }
}
