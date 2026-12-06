import com.msa.ownedlab.LabEngine;
import java.util.Arrays;
public class LabEngineTest {
    static void check(boolean ok) { if (!ok) throw new AssertionError(); }
    public static void main(String[] args) {
        LabEngine e = new LabEngine(1234567);
        e.load(new int[]{6,6,5,2}); String[] p=e.preview(3);
        check(p[0].startsWith("6,6") && p[1].startsWith("5,2") && p[2].endsWith("local-rng"));
        for(int i=0;i<1000;i++) check(Arrays.equals(p,e.preview(3)) && e.iteration()==0 && e.remaining().length==4);
        e.remaining()[0]=1; check(Arrays.equals(p,e.preview(3)));
        for(int[] bad:new int[][]{{1},{7,2},{0,2}}) { try {e.load(bad); throw new AssertionError();} catch(IllegalArgumentException expected){} }
        check(Arrays.equals(p,e.preview(3)));
        check(e.roll().equals(p[0]) && e.iteration()==0); check(e.roll().equals(p[1]) && e.iteration()==0);
        check(e.roll().equals(p[2]) && e.iteration()==2);
        for(int i=0;i<1000;i++){String next=e.preview(1)[0];check(e.roll().equals(next));}
        System.out.println("PASS: 1000 stable previews, defensive copy, invalid input atomicity, script/RNG parity, 1000 RNG commits");
    }
}
