package com.msa.mgmobserve;
import java.util.*;

/** Classic 1.83.1 display centers; maps user-marked points, not game internals. */
public final class BoardHomography {
 private BoardHomography(){}
 private static final double[][] BOARD={
  {-4.5, -4.5},
  {-4.5, -4.0},
  {-4.5, -3.0},
  {-4.5, -2.0},
  {-4.5, -1.0},
  {-4.5, 0.0},
  {-4.5, 1.0},
  {-4.5, 2.0},
  {-4.5, 3.0},
  {-4.5, 4.0},
  {-4.5, 4.5},
  {-4.0, 4.5},
  {-3.0, 4.5},
  {-2.0, 4.5},
  {-1.0, 4.5},
  {0.0, 4.5},
  {1.0, 4.5},
  {2.0, 4.5},
  {3.0, 4.5},
  {4.0, 4.5},
  {4.5, 4.5},
  {4.5, 4.0},
  {4.5, 3.0},
  {4.5, 2.0},
  {4.5, 1.0},
  {4.5, 0.0},
  {4.5, -1.0},
  {4.5, -2.0},
  {4.5, -3.0},
  {4.5, -4.0},
  {4.5, -4.5},
  {4.0, -4.5},
  {3.0, -4.5},
  {2.0, -4.5},
  {1.0, -4.5},
  {0.0, -4.5},
  {-1.0, -4.5},
  {-2.0, -4.5},
  {-3.0, -4.5},
  {-4.0, -4.5}
 };
 private static final double EPS=1e-9, OUTLIER=18;
 public static final class Result {
  public final int tile,inliers;
  public final String reasons;
  public final double ratio,margin,rmsePx;
  final double[][] pixels;
  Result(int tile,int inliers,List<String> reasons,double ratio,double margin,double rmsePx,double[][] grid,double scale){
   this.tile=tile;this.inliers=inliers;this.reasons=String.join(", ",reasons);
   this.ratio=ratio;this.margin=margin;this.rmsePx=rmsePx;
   pixels=new double[grid.length][2];for(int i=0;i<grid.length;i++){pixels[i][0]=grid[i][0]*scale;pixels[i][1]=grid[i][1]*scale;}
  }
  public boolean passed(){return reasons.isEmpty();}
 }
 private static double norm(double[] a,double[] b){return Math.hypot(a[0]-b[0],a[1]-b[1]);}
 private static double[][] mul(double[][] a,double[][] b){
  double[][] m=new double[3][3];
  for(int i=0;i<3;i++)for(int j=0;j<3;j++)for(int k=0;k<3;k++)m[i][j]+=a[i][k]*b[k][j];return m;
 }
 private static double[] normal(double[][] p,double[] w,int[] rows){
  double x=0,y=0,t=0,r=0;
  for(int i:rows){x+=p[i][0]*w[i];y+=p[i][1]*w[i];t+=w[i];}
  x/=t;y/=t;
  for(int i:rows)r+=Math.hypot(p[i][0]-x,p[i][1]-y)*w[i];
  if(!(r/t>EPS))throw new IllegalArgumentException("Sauh bertindih");
  return new double[]{x,y,Math.sqrt(2)*t/r};
 }
 private static void row(double[][] a,double[] r,double w){
  for(int i=0;i<9;i++)for(int j=i;j<9;j++){a[i][j]+=r[i]*r[j]*w;a[j][i]=a[i][j];}
 }
 /** Small symmetric Jacobi eigensolver, for the normalized 9x9 DLT Gram matrix. */
 private static double[] nullVector(double[][] a){
  double[][] vectors=new double[9][9];for(int i=0;i<9;i++)vectors[i][i]=1;
  for(int it=0;it<800;it++){
   int p=0,q=1;
   for(int i=0;i<9;i++)for(int j=i+1;j<9;j++)if(Math.abs(a[i][j])>Math.abs(a[p][q])){p=i;q=j;}
   if(Math.abs(a[p][q])<=1e-12)break;
   double angle=.5*Math.atan2(2*a[p][q],a[q][q]-a[p][p]);
   double c=Math.cos(angle),s=Math.sin(angle),pp=a[p][p],qq=a[q][q],pq=a[p][q];
   a[p][p]=c*c*pp-2*s*c*pq+s*s*qq;a[q][q]=s*s*pp+2*s*c*pq+c*c*qq;a[p][q]=a[q][p]=0;
   for(int k=0;k<9;k++){
    if(k!=p&&k!=q){
     double u=a[k][p],v=a[k][q];a[k][p]=a[p][k]=c*u-s*v;a[k][q]=a[q][k]=s*u+c*v;
    }
    double u=vectors[k][p],v=vectors[k][q];vectors[k][p]=c*u-s*v;vectors[k][q]=s*u+c*v;
   }
  }
  Integer[] order={0,1,2,3,4,5,6,7,8};
  Arrays.sort(order,Comparator.comparingDouble(i->a[i][i]));
  if(a[order[1]][order[1]]<Math.max(1e-11,a[order[8]][order[8]]*1e-11))throw new IllegalArgumentException("Sauh segaris atau kurang tersebar");
  double[] out=new double[9];for(int i=0;i<9;i++)out[i]=vectors[i][order[0]];return out;
 }
 private static double[][] fit(double[][] src,double[][] dst,double[] w,int[] rows){
  double[] p=normal(src,w,rows),q=normal(dst,w,rows);double[][] a=new double[9][9];
  for(int i:rows){
   double x=(src[i][0]-p[0])*p[2],y=(src[i][1]-p[1])*p[2],u=(dst[i][0]-q[0])*q[2],v=(dst[i][1]-q[1])*q[2];
   row(a,new double[]{x,y,1,0,0,0,-u*x,-u*y,-u},w[i]);
   row(a,new double[]{0,0,0,x,y,1,-v*x,-v*y,-v},w[i]);
  }
  double[] z=nullVector(a);
  double[][] h=mul(new double[][]{{1/q[2],0,q[0]},{0,1/q[2],q[1]},{0,0,1}},
    mul(new double[][]{{z[0],z[1],z[2]},{z[3],z[4],z[5]},{z[6],z[7],z[8]}},
        new double[][]{{p[2],0,-p[0]*p[2]},{0,p[2],-p[1]*p[2]},{0,0,1}}));
  double[][] g=new double[BOARD.length][2]; double sign=0;
  for(int i=0;i<g.length;i++){
   double x=BOARD[i][0],y=BOARD[i][1],d=h[2][0]*x+h[2][1]*y+h[2][2];
   if(!Double.isFinite(d)||Math.abs(d)<EPS||(sign!=0&&sign!=Math.signum(d)))throw new IllegalArgumentException("Unjuran melintasi ufuk");
   sign=Math.signum(d);
   for(int k=0;k<2;k++){g[i][k]=(h[k][0]*x+h[k][1]*y+h[k][2])/d;
    if(!Double.isFinite(g[i][k]))throw new IllegalArgumentException("Unjuran tidak sah");}
  }
  return g;
 }
 private static double[] errors(double[][] g,int[] ids,double[][] dst){
  double[] e=new double[ids.length];for(int i=0;i<e.length;i++)e[i]=norm(g[ids[i]],dst[i]);return e;
 }
 private static int[] inliers(double[] e){return java.util.stream.IntStream.range(0,e.length).filter(i->e[i]<=OUTLIER).toArray();}
 private static double max(double[] e,int[] rows){double m=0;for(int i:rows)m=Math.max(m,e[i]);return m;}
 public static Result audit(int[] ids,double[][] screen,double[] weights,double[] token,double scale) {
  int n=ids.length;
  if(n<4||n>12||screen.length!=n||weights.length!=n||!Double.isFinite(scale)||scale<.0001||scale>10000)throw new IllegalArgumentException("Perlu 4–12 sauh dan skala sah");
  double[][] src=new double[n][],dst=new double[n][];
  boolean[] seen=new boolean[BOARD.length];
  double[] target=point(token,scale);
  for(int i=0;i<n;i++){
   if(ids[i]<0||ids[i]>=BOARD.length||seen[ids[i]]||!Double.isFinite(weights[i])||weights[i]<=0||weights[i]>100)throw new IllegalArgumentException("Indeks atau pemberat sauh tidak sah");
   seen[ids[i]]=true;src[i]=BOARD[ids[i]];dst[i]=point(screen[i],scale);
   for(int j=0;j<i;j++)if(norm(dst[i],dst[j])<=EPS)throw new IllegalArgumentException("Sauh bertindih");
  }
  int[] kept=java.util.stream.IntStream.range(0,n).toArray();
  double[][] g=null;double[] e=null;
  try{g=fit(src,dst,weights,kept);e=errors(g,ids,dst);}catch(IllegalArgumentException ignored){}
  if(n>=6&&(g==null||max(e,kept)>OUTLIER)){
   int[] best=null;double bestWeight=0,bestMedian=Double.POSITIVE_INFINITY;
   for(int a=0;a<n-3;a++)for(int b=a+1;b<n-2;b++)for(int c=b+1;c<n-1;c++)for(int d=c+1;d<n;d++){
    try{
     double[] trial=errors(fit(src,dst,weights,new int[]{a,b,c,d}),ids,dst);
     int[] k=inliers(trial);
     if(k.length<Math.max(5,(int)Math.ceil(.65*n)))continue;
     double weight=0;double[] residual=new double[k.length];for(int i=0;i<k.length;i++){weight+=weights[k[i]];residual[i]=trial[k[i]];}
     Arrays.sort(residual);double median=(residual[(k.length-1)/2]+residual[k.length/2])*.5;
     if(best==null||k.length>best.length||(k.length==best.length&&(weight>bestWeight||(weight==bestWeight&&median<bestMedian)))){best=k;bestWeight=weight;bestMedian=median;}
    }catch(IllegalArgumentException ignored){}
   }
   if(best!=null)try{
    double[][] next=fit(src,dst,weights,best);double[] ne=errors(next,ids,dst);
    int[] revised=inliers(ne);
    if(revised.length>=Math.max(5,(int)Math.ceil(.65*n))&&!Arrays.equals(best,revised))try{
     double[][] ng=fit(src,dst,weights,revised);double[] ee=errors(ng,ids,dst);
     if(max(ee,revised)<=OUTLIER){next=ng;ne=ee;best=revised;}
    }catch(IllegalArgumentException ignored){}
    if(max(ne,best)<=OUTLIER){g=next;e=ne;kept=best;}
   }catch(IllegalArgumentException ignored){}
  }
  if(g==null)throw new IllegalArgumentException("Penentukuran tidak stabil");
  int first=-1,second=-1;double d1=Double.POSITIVE_INFINITY,d2=d1;
  for(int i=0;i<g.length;i++){
   double d=norm(g[i],target);
   if(d<d1){second=first;d2=d1;first=i;d1=d;}else if(d<d2){second=i;d2=d;}
  }
  double gap=Double.POSITIVE_INFINITY;
  for(int i=0;i<g.length;i++)if(i!=first)gap=Math.min(gap,norm(g[i],g[first]));
  if(second<0||gap<=EPS||!Double.isFinite(gap))throw new IllegalArgumentException("Petak bertindih");
  double near=Double.POSITIVE_INFINITY,loo=0,sq=0;int usable=0;
  for(int i:kept){
   near=Math.min(near,norm(dst[i],g[first]));sq+=e[i]*e[i];
   if(kept.length>=5)try{
    int[] sub=Arrays.stream(kept).filter(k->k!=i).toArray();
    loo=Math.max(loo,norm(fit(src,dst,weights,sub)[first],g[first])/gap);usable++;
   }catch(IllegalArgumentException ignored){}
  }
  List<String> reasons=new ArrayList<>();
  if(d1/gap>.55)reasons.add("JARAK_TOKEN");
  if((d2-d1)/gap<.25)reasons.add("MARGIN_CALON");
  if(near/gap>2)reasons.add("SAUH_TEMPATAN_JAUH");
  if(usable<3||usable<.60*kept.length)reasons.add("SAUH_LOO_TIDAK_CUKUP");
  if(loo>.5)reasons.add("UNJURAN_LOO_TIDAK_STABIL");
  if(max(e,kept)>OUTLIER)reasons.add("RALAT_FIT_TINGGI");
  return new Result(first,kept.length,reasons,d1/gap,(d2-d1)/gap,Math.sqrt(sq/kept.length)*scale,g,scale);
 }
 private static double[] point(double[] p,double s){
  if(p==null||p.length!=2||!Double.isFinite(p[0])||!Double.isFinite(p[1]))throw new IllegalArgumentException("Koordinat tidak sah");
  return new double[]{p[0]/s,p[1]/s};
 }
}
