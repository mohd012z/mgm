import com.msa.mgmobserve.PreparedRolls;import java.util.Arrays;
public final class PreviousResultTest{
 static int n;static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 public static void main(String[]args){PreparedRolls.State s=PreparedRolls.commit(PreparedRolls.initial(1234),0);ok(s.encodeStreams()!=null);
  for(int k=0;k<500;k++){PreparedRolls.State restored=PreparedRolls.State.decode(s.seed,s.revision,s.encode(),s.encodeStreams()),next=PreparedRolls.commit(s,s.revision),other=PreparedRolls.commit(restored,restored.revision);ok(next.encodeStreams().equals(other.encodeStreams()));ok(next.encode().equals(other.encode()));
   for(int j=0;j<11;j++){int[] changed=s.positions();changed[j]=(changed[j]+1)%40;PreparedRolls.State different=new PreparedRolls.State(s.seed,s.revision,changed,Arrays.stream(s.encodeStreams().split(",")).mapToLong(Long::parseLong).toArray());PreparedRolls.State d=PreparedRolls.commit(different,different.revision);String[] a=next.encodeStreams().split(","),b=d.encodeStreams().split(",");ok(!a[j].equals(b[j]));for(int i=0;i<11;i++)if(i!=j)ok(a[i].equals(b[i]));}
   s=next;
  }System.out.println("PASS "+n+" chain checks");
 }
}
