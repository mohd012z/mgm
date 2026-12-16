package com.msa.mgmobserve;
import java.util.*;
/** Narrow fallback: two groups of three diagonal pips on bright top faces, without needing separated dice silhouettes. */
final class TouchingThreeDice {
 private static final class Dot {
  int x,y,w,area;
  Dot(int x,int y,int w,int area){this.x=x;this.y=y;this.w=w;this.area=area;}
 }
 private static final class Face {
  Dot a,b,c;double size;
  Face(Dot a,Dot b,Dot c,double size){this.a=a;this.b=b;this.c=c;this.size=size;}
  AutoDice.Die die(){int n=(int)Math.round(size*1.35);return new AutoDice.Die(3,b.x-n/2,b.y-n/2,n,n);}
 }
 static AutoDice.Pair locate(int[] gray,int w,int h,int top,int bottom){
  if(w<240)return null;
  boolean[] seen=new boolean[gray.length];int[] q=new int[gray.length];List<Dot> dots=new ArrayList<>();
  for(int p=top*w;p<bottom*w;p++){
   if(seen[p]||gray[p]>=72)continue;
   int n=1,i=0,x0=w,x1=0,y0=h,y1=0,sx=0,sy=0;q[0]=p;seen[p]=true;
   while(i<n){
    int v=q[i++],x=v%w,y=v/w;sx+=x;sy+=y;
    x0=Math.min(x0,x);x1=Math.max(x1,x);y0=Math.min(y0,y);y1=Math.max(y1,y);
    if(x>0)n=add(gray,seen,q,n,v-1);if(x+1<w)n=add(gray,seen,q,n,v+1);
    if(y>top)n=add(gray,seen,q,n,v-w);if(y+1<bottom)n=add(gray,seen,q,n,v+w);
   }
   int width=x1-x0+1,height=y1-y0+1;
   if(n<6||n>80||width<3||height<3||width>w*.025||height>w*.025||width/(double)height<.6||width/(double)height>2.4||n<width*height*.44)continue;
   int x=Math.round(sx/(float)n),y=Math.round(sy/(float)n);
   int radius=Math.max(3,(int)Math.round(Math.max(width,height)*.72));
   if(x-radius<0||x+radius>=w||y-radius<top||y+radius>=bottom)continue;
   int bright=0;for(int j=0;j<8;j++){
    double t=j*Math.PI/4;
    if(gray[(y+(int)Math.round(radius*Math.sin(t)))*w+x+(int)Math.round(radius*Math.cos(t))]>=213)bright++;
   }
   if(bright>=5){dots.add(new Dot(x,y,width,n));if(dots.size()>55)return null;}
  }
  dots.sort(Comparator.comparingInt(d->d.x));
  List<Face> faces=new ArrayList<>();
  for(int i=0;i<dots.size();i++)for(int j=i+1;j<dots.size();j++){
   Dot a=dots.get(i),b=dots.get(j);
   int dx=b.x-a.x,dy=b.y-a.y;
   if(dx<w*.017||dx>w*.037||dy<1||dy>dx*.82)continue;
   for(int k=j+1;k<dots.size();k++){
    Dot c=dots.get(k);
    if(Math.abs((c.x-b.x)-dx)>2||Math.abs((c.y-b.y)-dy)>2)continue;
    int max=Math.max(a.area,Math.max(b.area,c.area)),min=Math.min(a.area,Math.min(b.area,c.area));
    if(min<max*.62||Math.abs(a.w-c.w)>3)continue;
    faces.add(new Face(a,b,c,Math.hypot(c.x-a.x,c.y-a.y)));if(faces.size()>12)return null;
   }
  }
  AutoDice.Pair found=null;
  for(int i=0;i<faces.size();i++)for(int j=i+1;j<faces.size();j++){
   Face a=faces.get(i),b=faces.get(j);
   if(a.c.x>=b.a.x)continue;
   double max=Math.max(a.size,b.size),dist=Math.hypot(b.b.x-a.b.x,b.b.y-a.b.y);
   if(Math.min(a.size,b.size)<max*.73||dist<max||dist>max*1.9||Math.abs(b.b.y-a.b.y)>max*.82)continue;
   if(found!=null)return null;
   found=new AutoDice.Pair(a.die(),b.die());
  }
  return found;
 }
 private static int add(int[] g,boolean[] seen,int[] q,int n,int at){
  if(!seen[at]&&g[at]<72){seen[at]=true;q[n++]=at;}return n;
 }
}
