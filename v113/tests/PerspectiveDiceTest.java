import com.msa.mgmobserve.*;import java.util.*;
public final class PerspectiveDiceTest {
 static final int W=360,H=720;
 static void draw(int[] g,int x,int y,int value){
  for(int j=0;j<50;j++){int sh=(int)Math.round(j*.20);for(int i=0;i<21;i++){
   double u=(i+.5)/21,v=(j+.5)/50;int col=240;
   for(int[] p:AutoDiceTest.pts[value])if(Math.hypot(u-p[0]/4.0,v-p[1]/4.0)<=.087)col=20;
   g[(y+j)*W+x+sh+i]=col;
  }}
 }
 public static void main(String[] args){
  int n=0;
  for(int a=1;a<=6;a++)for(int b=1;b<=6;b++){
   int[] g=new int[W*H];Arrays.fill(g,110);draw(g,70,280,a);draw(g,130,287,b);
   var p=AutoDice.locate(g,W,H);
   if(p==null||p.a.value!=a||p.b.value!=b)throw new AssertionError("skewed pair "+a+"+"+b);
   n++;
  }
  int[] empty=new int[W*H];Arrays.fill(empty,110);draw(empty,70,280,0);draw(empty,130,287,0);
  if(AutoDice.locate(empty,W,H)!=null)throw new AssertionError("blank faces accepted");
  System.out.println("PASS "+n+" skewed pairs and blank negative");
 }
}
