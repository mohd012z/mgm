import com.msa.mgmobserve.BoardHomography;
import java.nio.file.*;
import java.util.*;
public class BoardHomographyTest {
 static int checks;
 static void ok(boolean c,String m){checks++;if(!c)throw new AssertionError(m);}
 public static void main(String[] args)throws Exception {
  for(String row:Files.readAllLines(Path.of(args[0]))){
   String[] f=row.split(" ");double[] v=Arrays.stream(f).mapToDouble(Double::parseDouble).toArray();
   int n=(int)v[4];int[] ids=new int[n];double[][] points=new double[n][2];
   for(int i=0;i<n;i++){ids[i]=(int)v[5+i*4];points[i][0]=v[6+i*4];points[i][1]=v[7+i*4];}
   double[] weights=new double[n];for(int i=0;i<n;i++)weights[i]=v[8+i*4];
   for(double scale:new double[]{.5,1,2,3}){
    double[][] xy=new double[n][2];for(int i=0;i<n;i++){xy[i][0]=points[i][0]*scale+207;xy[i][1]=points[i][1]*scale-103;}
    var r=BoardHomography.audit(ids,xy,weights,new double[]{v[0]*scale+207,v[1]*scale-103},scale);
    ok(r.tile==(int)v[2]&&r.passed()==(v[3]==1),"V3 replay mismatch: "+r.tile+" "+r.reasons);
    ok(r.inliers==(int)v[5+n*4],"V3 inliers mismatch: "+r.inliers);
    var baseline=BoardHomography.audit(ids,points,weights,new double[]{v[0],v[1]},1);
    ok(r.reasons.equals(baseline.reasons),"scale/translation changed reason");
   }
  }
  try{BoardHomography.audit(new int[]{0,1,2,3,4},new double[][]{{0,0},{1,0},{2,0},{3,0},{4,0}},new double[]{1,1,1,1,1},new double[]{0,0},1);throw new AssertionError("collinear accepted");}
  catch(IllegalArgumentException expected){checks++;}
  System.out.println("PASS "+checks+" homography assertions");
 }
}
