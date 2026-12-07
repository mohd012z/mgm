import com.msa.mgmobserve.*;import java.util.*;
public class OverlayMaskTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static void eq(int[] a,int...b){ok(Arrays.equals(a,b));}
 public static void main(String[] args){
 eq(OverlayMask.clip(1440,3200,1440,3200,100,200,400,500,6),94,194,506,706);
 eq(OverlayMask.clip(1440,3200,1440,3200,-5,-10,48,48,6),0,0,49,44);
 eq(OverlayMask.clip(1440,3200,1440,3200,1400,3150,48,80,6),1394,3144,1440,3200);
 ok(OverlayMask.clip(720,1600,1440,3200,0,0,48,48,6)==null);
 ok(OverlayMask.clip(1440,3200,1440,3200,1500,0,48,48,6)==null);
 ok(OverlayMask.clip(1440,3200,1440,3200,0,0,0,48,6)==null);
 ok(OverlayMask.clip(1440,3200,1440,3200,0,0,48,48,-1)==null);
 eq(OverlayMask.union(new int[]{0,0,40,40},new int[]{50,50,90,90}),0,0,90,90);
 eq(OverlayMask.union(null,new int[]{1,2,3,4}),1,2,3,4);
 ok(OverlayMask.union(null,null)==null);
 System.out.println("PASS "+n+" own-overlay masking geometry checks");
 }
}