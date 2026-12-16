package com.msa.mgmobserve;
import java.util.*;
/** Conservative visible dice candidate detector with a perspective fallback. No game process access. */
public final class AutoDice {
 public static final class Die {public final int value,x,y,w,h;Die(int v,int x,int y,int w,int h){value=v;this.x=x;this.y=y;this.w=w;this.h=h;}}
 public static final class Pair {public final Die a,b;final boolean brightFace;Pair(Die a,Die b){this(a,b,false);}Pair(Die a,Die b,boolean brightFace){this.a=a;this.b=b;this.brightFace=brightFace;}}
 private static int add(int[] g,boolean[] seen,int[] q,int n,int p,int threshold){if(!seen[p]&&g[p]>=threshold){seen[p]=true;q[n++]=p;}return n;}
 // Normalize a conservative bright-face quadrilateral; reject degenerate silhouettes.
 private static int[] rectify(int[] g,int w,int h,int[] xy,int bw,int bh){
  double[] x=new double[4],y=new double[4];
  for(int i=0;i<4;i++){x[i]=xy[i]%w;y[i]=xy[i]/w;}
  double area=0;
  for(int i=0;i<4;i++){
   int j=(i+1)&3,k=(i+2)&3;
   double ax=x[j]-x[i],ay=y[j]-y[i],bx=x[k]-x[j],by=y[k]-y[j];
   if(ax*by-ay*bx<16||Math.hypot(ax,ay)<Math.min(bw,bh)*.30)return null;
   area+=x[i]*y[j]-x[j]*y[i];
  }
  if(area<.82*bw*bh)return null;
  double dx1=x[1]-x[2],dx2=x[3]-x[2],dx3=x[0]-x[1]+x[2]-x[3];
  double dy1=y[1]-y[2],dy2=y[3]-y[2],dy3=y[0]-y[1]+y[2]-y[3];
  double den=dx1*dy2-dx2*dy1;if(Math.abs(den)<16)return null;
  double u=(dx3*dy2-dx2*dy3)/den,v=(dx1*dy3-dx3*dy1)/den;
  if(Math.min(Math.min(1+u,1+v),1+u+v)<.45||Math.max(Math.max(1+u,1+v),1+u+v)>2.2)return null;
  double a=x[1]-x[0]+u*x[1],b=x[3]-x[0]+v*x[3],d=y[1]-y[0]+u*y[1],e=y[3]-y[0]+v*y[3];
  int[] face=new int[4096];
  for(int j=0;j<64;j++)for(int i=0;i<64;i++){
   double p=(i+.5)/64,q=(j+.5)/64,z=1+u*p+v*q;
   int sx=(int)Math.round((a*p+b*q+x[0])/z),sy=(int)Math.round((d*p+e*q+y[0])/z);
   if(sx<0||sx>=w||sy<0||sy>=h)return null;face[j*64+i]=g[sy*w+sx];
  }
  return face;
 }
 public static Pair locate(int[] g,int w,int h){return locateAt(g,w,h,180);}
 static Pair locateBrightFaces(int[] g,int w,int h){
  if(!validFrame(g,w,h))return null;
  Pair accepted=null;int agrees=0;
  boolean[] seen=new boolean[g.length];int[] queue=new int[g.length];
  // A brighter cutoff separates white top faces from the board and shaded sides.
  // Require agreement at two cutoffs; conflicting values or geometry are unknown.
  for(int cutoff:new int[]{228,231,234,237,240}){
   Arrays.fill(seen,false);
   Pair next=locateAt(g,w,h,cutoff,seen,queue);
   if(next==null)continue;
   if(accepted!=null&&!same(accepted,next))return null;
   accepted=next;agrees++;
  }
  return agrees<2?null:new Pair(accepted.a,accepted.b,true);
 }
 static boolean sameFaces(Pair a,Pair b){return a!=null&&b!=null&&a.a.value==b.a.value&&a.b.value==b.b.value;}
 static boolean stableAtView(Pair a,Pair b){
  if(same(a,b))return true;
  if(!sameFaces(a,b)||!a.brightFace||!b.brightFace)return false;
  // Camera pan translates both rectangles equally. Do not equate rotation, scale, or independent motion.
  double ax=b.a.x-a.a.x,ay=b.a.y-a.a.y,bx=b.b.x-a.b.x,by=b.b.y-a.b.y;
  int span=Math.max(a.a.w,a.b.w);
  return Math.hypot(ax,ay)<=span*1.25 && Math.hypot(ax-bx,ay-by)<=Math.max(2,span*.10)
   && Math.abs(a.a.w-b.a.w)<=3&&Math.abs(a.b.w-b.b.w)<=3
   && Math.abs(a.a.h-b.a.h)<=3&&Math.abs(a.b.h-b.b.h)<=3;
 }
 private static boolean validFrame(int[] g,int w,int h){
  return g!=null&&w>=64&&h>=64&&w<=480&&h<=1100&&g.length==w*h;
 }
 private static Pair locateAt(int[] g,int w,int h,int threshold){
  return !validFrame(g,w,h)?null:locateAt(g,w,h,threshold,new boolean[g.length],new int[g.length]);
 }
 private static Pair locateAt(int[] g,int w,int h,int threshold,boolean[] seen,int[] q){
  // Broad board viewport, never a fixed dice box; excludes GO, WINS, inventory and top HUD.
  int top=(int)(h*.22),bottom=(int)(h*.755);
  int min=Math.max(18,(int)(w*.035)),max=(int)(w*.24),checked=0;List<Die> found=new ArrayList<>();
  for(int start=top*w;start<bottom*w;start++){
   if(seen[start]||g[start]<threshold)continue;int[] corners={start,start,start,start};int minSum=Integer.MAX_VALUE,maxSum=Integer.MIN_VALUE,minDiff=Integer.MAX_VALUE,maxDiff=Integer.MIN_VALUE;int n=1,k=0,x0=w,y0=h,x1=0,y1=0;seen[start]=true;q[0]=start;
   while(k<n){int v=q[k++],x=v%w,y=v/w;x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);
    int sum=x+y,diff=x-y;
    if(sum<minSum){minSum=sum;corners[0]=v;}if(diff>maxDiff){maxDiff=diff;corners[1]=v;}
    if(sum>maxSum){maxSum=sum;corners[2]=v;}if(diff<minDiff){minDiff=diff;corners[3]=v;}
    if(x>0)n=add(g,seen,q,n,v-1,threshold);if(x+1<w)n=add(g,seen,q,n,v+1,threshold);if(y>top)n=add(g,seen,q,n,v-w,threshold);if(y+1<bottom)n=add(g,seen,q,n,v+w,threshold);}
   int bw=x1-x0+1,bh=y1-y0+1;if(bw<min||bh<min||bw>max||bh>max||bw/(double)bh<.52||bw/(double)bh>1.92||n<.40*bw*bh||x0==0||x1==w-1||y0==top||y1==bottom-1)continue;
   if(++checked>64)return null;
   int pip=0;
   if(bw/(double)bh>=.8&&bw/(double)bh<=1.25&&n>=.60*bw*bh){
    int[] face=new int[4096];for(int j=0;j<64;j++)for(int i=0;i<64;i++)face[j*64+i]=g[(y0+(int)((j+.5)*bh/64))*w+x0+(int)((i+.5)*bw/64)];
    pip=Recognition.pips(face,64,64);
   }
   if(pip==0){int[] face=rectify(g,w,h,corners,bw,bh);if(face!=null)pip=Recognition.pips(face,64,64);}
   if(pip>0){found.add(new Die(pip,x0,y0,bw,bh));if(found.size()>2)return null;}
  }
  if(found.isEmpty()&&threshold==180)return TouchingThreeDice.locate(g,w,h,top,bottom);
  if(found.size()!=2)return null;Die a=found.get(0),b=found.get(1);double size=Math.max(a.w,b.w);
  double dx=b.x+b.w*.5-a.x-a.w*.5,dy=b.y+b.h*.5-a.y-a.h*.5,distance=Math.hypot(dx,dy);
  if(distance<Math.max(2,size*.10)||Math.min(a.w,b.w)/size<.70||distance>size*5)return null;
  return order(a,b);
 }
 static Pair order(Die a,Die b){
  double size=Math.max(a.w,b.w),dx=b.x+b.w*.5-a.x-a.w*.5,dy=b.y+b.h*.5-a.y-a.h*.5;
  // Nearby x centres mean stacked dice: order top to bottom, otherwise left to right.
  boolean stacked=Math.abs(dx)<=Math.max(size*.20,Math.abs(dy)*.52);
  return (stacked?dy:dx)>0?new Pair(a,b):new Pair(b,a);
 }
 static boolean near(Die a,Die b){return a.value==b.value&&Math.abs(a.x-b.x)<=Math.max(2,a.w*.08)&&Math.abs(a.y-b.y)<=Math.max(2,a.h*.08)&&Math.abs(a.w-b.w)<=Math.max(2,a.w*.10)&&Math.abs(a.h-b.h)<=Math.max(2,a.h*.10);}
 static boolean same(Pair a,Pair b){return a!=null&&b!=null&&near(a.a,b.a)&&near(a.b,b.b);}
 public static final class Observation {public final int a,b,multiplier;Observation(Pair p,int m){a=p.a.value;b=p.b.value;multiplier=m;}}
 /** Requires independently visible inventory spend, a changed/new pair, and three settled frames. */
 public static final class Tracker {
  private Integer balance,mult,manualReview;private Pair prior,stablePair,stablePrevious,baseline;private long last=-1,armedAt=-1,changedAt=-1,stableSince=-1;private int stable,empty;private boolean sawRolling,reviewOffered;
  public void reset(){balance=mult=manualReview=null;prior=stablePair=stablePrevious=baseline=null;last=armedAt=changedAt=stableSince=-1;stable=empty=0;sawRolling=reviewOffered=false;}
  public void unavailable(long now,boolean confirmedEvent){if(confirmedEvent||last<0||now-last>1800)reset();else{stable=0;stablePair=null;}}
  // Forget only the unread roll window. Keep the last visible HUD baseline
  // so a fresh single spend can arm the usual detector without being lost.
  public void abandonPendingReview(){
   armedAt=changedAt=stableSince=-1;stable=empty=0;stablePair=null;
   baseline=prior;manualReview=null;sawRolling=reviewOffered=false;
  }
  public boolean awaitingFaces(){return armedAt>=0;}
  public Integer takeManualReview(){Integer value=manualReview;manualReview=null;return value;}
  public Observation feedPending(long now,Integer inventory,Integer multiplier,Pair pair,boolean goReady,boolean quicker){
   if(!reviewOffered||armedAt<0)return null;
   if(inventory==null||multiplier==null){unavailable(now,false);return null;}
   if(!inventory.equals(balance)||!multiplier.equals(mult)||now-armedAt>4500){abandonPendingReview();return null;}
   return feed(now,true,inventory,multiplier,same(baseline,pair)?null:pair,goReady,quicker);
  }
  public Observation feed(long now,boolean board,Integer inventory,Integer multiplier,Pair pair){
   return feed(now,board,inventory,multiplier,pair,false);
  }
  public Observation feed(long now,boolean board,Integer inventory,Integer multiplier,Pair pair,boolean goReady){
   return feed(now,board,inventory,multiplier,pair,goReady,false);
  }
  public Observation feed(long now,boolean board,Integer inventory,Integer multiplier,Pair pair,boolean goReady,boolean quickerSampling){
   if(!board||(inventory!=null&&inventory<0)||(multiplier!=null&&!Recognition.validMultiplier(multiplier))){reset();return null;}
   // A brief incomplete board OCR frame cannot confirm a roll, but does not erase a recent spend.
   if(inventory==null||multiplier==null){unavailable(now,false);return null;}
   if(last>=0&&now<=last)return null;if(last>=0&&now-last>1800)reset();last=now;
   if(balance==null){balance=inventory;mult=multiplier;baseline=pair;prior=pair;return null;}
   if(!multiplier.equals(mult)){reset();balance=inventory;mult=multiplier;baseline=pair;prior=pair;last=now;return null;}
   if(!inventory.equals(balance)){
    long spend=(long)balance-inventory;balance=inventory;
    // A visible reward can overlap settling. It cannot start a roll or renew its deadline.
    if(!(spend<0&&armedAt>=0&&now-armedAt<=4500)){
     manualReview=null;reviewOffered=false;armedAt=spend==multiplier?now:-1;sawRolling=armedAt>=0&&!goReady;
     stable=0;stablePair=null;if(armedAt<0){baseline=pair;changedAt=-1;}
    }
   }
   if(armedAt>=0&&!goReady)sawRolling=true;
   if(armedAt>=0&&now-armedAt>4500){
    if(!reviewOffered)manualReview=multiplier;
    armedAt=changedAt=-1;baseline=pair;sawRolling=false;
   }else if(armedAt>=0&&!reviewOffered&&pair==null&&sawRolling&&goReady&&now-armedAt>=750){
    manualReview=multiplier;reviewOffered=true;
   }
   if(pair==null){if(++empty>=2){prior=null;stable=0;stablePair=null;}return null;}
   if(empty>=2||prior!=null&&!stableAtView(prior,pair)||armedAt>=0&&changedAt<0&&baseline==null&&prior==null){changedAt=now;stable=0;}empty=0;prior=pair;
   if(stable==0||!stableAtView(stablePrevious,pair)){stable=1;stablePair=pair;stableSince=now;}else if(pair.brightFace||same(stablePair,pair))stable=Math.min(stable+1,3);else{stable=1;stablePair=pair;stableSince=now;}
   stablePrevious=pair;
   if(armedAt<0||changedAt<0||Math.abs(changedAt-armedAt)>4500||stable<3||(quickerSampling&&now-stableSince<240))return null;
   // Never reuse the identical static baseline unless a disappearance/movement was actually seen.
   if(pair.brightFace&&sameFaces(baseline,pair))return null;
   if(same(baseline,pair)&&changedAt<armedAt-1000)return null;
   Observation out=new Observation(pair,multiplier);armedAt=changedAt=-1;baseline=pair;stable=0;reviewOffered=false;manualReview=null;return out;
  }
 }
}
