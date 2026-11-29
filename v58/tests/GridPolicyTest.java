import com.msa.rollobserver.GridPolicy;
public final class GridPolicyTest {
 static int n;
 static void eq(int actual,int expected){if(actual!=expected)throw new AssertionError(actual+" != "+expected);n++;}
 public static void main(String[] args){
 eq(GridPolicy.clamp(120,180,320),180);eq(GridPolicy.clamp(400,180,320),320);eq(GridPolicy.clamp(220,180,320),220);
 eq(GridPolicy.clamp(0,55,100),55);eq(GridPolicy.clamp(101,55,100),100);eq(GridPolicy.clamp(75,55,100),75);
 eq(GridPolicy.bodyPx(500,121,178,true),121);eq(GridPolicy.bodyPx(500,164,178,true),164);eq(GridPolicy.bodyPx(500,121,178,true),121);
 eq(GridPolicy.bodyPx(500,164,70,false),70);eq(GridPolicy.bodyPx(500,121,270,false),270);eq(GridPolicy.bodyPx(90,164,178,true),90);eq(GridPolicy.bodyPx(0,164,178,true),1);eq(GridPolicy.bodyPx(90,164,178,false),90);
 System.out.println(n+" dimension-policy checks passed");}
}
