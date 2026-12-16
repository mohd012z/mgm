package com.msa.mgmobserve;
import java.util.*;

/** Conservative review-only fallback for patterned, coplanar bright top-face pips. */
final class FourOneReview {
 private record Dot(double x,double y,int area,int bright){}
 private record Face(AutoDice.Die die,double x,double y,double span,Dot[] corners,Dot center){}
 private static boolean shares(Face a,Face b){
  for(Dot p:a.corners)for(Dot q:b.corners)if(p==q)return true;
  return false;
 }
 private static int add(int[] g,boolean[] seen,int[] q,int n,int p){if(!seen[p]&&g[p]<85){seen[p]=true;q[n++]=p;}return n;}
 static AutoDice.Pair find(int[] gray,int w,int h){
  if(w<240||w>480||h<300||h>1100||gray.length!=w*h)return null;
  int top=(int)(h*.29),bottom=(int)(h*.72);boolean[] seen=new boolean[gray.length];int[] q=new int[gray.length];
  List<Dot> dots=new ArrayList<>();
  for(int p=top*w;p<bottom*w;p++){
   if(seen[p]||gray[p]>=85)continue;
   int n=1,j=0,x0=w,x1=0,y0=h,y1=0;long sx=0,sy=0;q[0]=p;seen[p]=true;
   while(j<n){
    int v=q[j++],x=v%w,y=v/w;sx+=x;sy+=y;x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);
    if(x>0)n=add(gray,seen,q,n,v-1);if(x+1<w)n=add(gray,seen,q,n,v+1);
    if(y>top)n=add(gray,seen,q,n,v-w);if(y+1<bottom)n=add(gray,seen,q,n,v+w);
   }
   int bw=x1-x0+1,bh=y1-y0+1;
   if(bw<3||bh<3||bw>w*.023||bh>w*.023||bw/(double)bh<.75||bw/(double)bh>2.15||n<.49*bw*bh||n<7)continue;
   int cx=Math.round(sx/(float)n),cy=Math.round(sy/(float)n),r=Math.max(3,(int)Math.round(Math.max(bw,bh)*.72));
   if(cx-r<0||cx+r>=w||cy-r<top||cy+r>=bottom)continue;
   int white=0;
   for(int a=0;a<8;a++){double t=a*Math.PI/4;if(gray[(cy+(int)Math.round(r*Math.sin(t)))*w+cx+(int)Math.round(r*Math.cos(t))]>=226)white++;}
   if(white>=5){dots.add(new Dot(cx,cy,n,white));if(dots.size()>30)return null;}
  }
  AutoDice.Pair out=null;List<Face> faces=new ArrayList<>();
  // Two adjacent pip vectors and their fourth corner must form a compact parallelogram.
  for(Dot a:dots)for(Dot b:dots){
   double u=b.x-a.x,v=b.y-a.y,ab=Math.hypot(u,v);
   if(u<w*.017||ab>w*.050||Math.abs(v)>u*.55)continue;
   for(Dot c:dots){
    double x=c.x-a.x,y=c.y-a.y,ac=Math.hypot(x,y);
    if(y<w*.014||ac<ab*.56||ac>ab*1.2||Math.abs(x)>y*.8||Math.abs(u*x+v*y)>ab*ac*.64)continue;
    Dot d=null;
    for(Dot z:dots)if(Math.hypot(z.x-(b.x+c.x-a.x),z.y-(b.y+c.y-a.y))<=Math.max(2.2,w*.005)){
     if(d!=null){d=null;break;}d=z;
    }
    if(d==null||d==a||d==b||d==c)continue;
    double gx=(a.x+b.x+c.x+d.x)/4,gy=(a.y+b.y+c.y+d.y)/4;
    int min=Math.min(Math.min(a.area,b.area),Math.min(c.area,d.area));
    int max=Math.max(Math.max(a.area,b.area),Math.max(c.area,d.area));
    if(min<.55*max)continue;
    double span=Math.max(ab,ac);
    Dot center=null;int central=0;
    for(Dot z:dots)if(Math.hypot(z.x-gx,z.y-gy)<=span*.19){central++;center=z;}
    if(central>1||central==1&&(center.area<min*.65||center.area>max*1.8||center.bright<7))continue;
    if(central==0&&gray[(int)Math.round(gy)*w+(int)Math.round(gx)]<230)continue;
    int box=(int)Math.round(span*1.7);
    faces.add(new Face(new AutoDice.Die(central==0?4:5,(int)Math.round(gx)-box/2,(int)Math.round(gy)-box/2,box,box),gx,gy,span,new Dot[]{a,b,c,d},center));
    if(faces.size()>16)return null;
    if(central==1)continue;
    for(Dot e:dots){
     if(e==a||e==b||e==c||e==d||e.bright<8||e.area<min*.65||e.area>max*1.8)continue;
     double distance=Math.hypot(e.x-gx,e.y-gy);
     if(distance<span*1.30||distance>span*2.1||e.y-gy<span*.75)continue;
     boolean extra=false;
     for(Dot f:dots)if(f!=e&&f!=a&&f!=b&&f!=c&&f!=d&&Math.hypot(f.x-e.x,f.y-e.y)<span*.80)extra=true;
     if(extra)continue;
     int size=(int)Math.round(span*1.7);
     AutoDice.Die four=new AutoDice.Die(4,(int)Math.round(gx)-size/2,(int)Math.round(gy)-size/2,size,size);
     AutoDice.Die one=new AutoDice.Die(1,(int)Math.round(e.x)-size/2,(int)Math.round(e.y)-size/2,size,size);
     AutoDice.Pair found=AutoDice.order(one,four);
     if(out!=null&&!AutoDice.same(out,found))return null;out=found;
    }
   }
  }
  for(Face four:faces)for(Face five:faces){
   if(four.die.value!=4||five.die.value!=5||shares(four,five))continue;
   double span=Math.max(four.span,five.span),dist=Math.hypot(four.x-five.x,four.y-five.y);
   if(Math.min(four.span,five.span)<span*.7||dist<span*1.38||dist>span*2.50)continue;
   AutoDice.Pair found=AutoDice.order(four.die,five.die);
   if(out!=null&&!AutoDice.same(out,found))return null;
   out=found;
  }
  return out;
 }
}
