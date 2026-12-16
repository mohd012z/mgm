package com.msa.mgmobserve;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Recognizes 4–6 pips on a bright top face even when a white logo touches its outline. */
final class BrightPipQuads {
    private record Dot(double x,double y,int area,int light) {}
    private record Hit(double x,double y,double span,AutoDice.Die die) {}
    private static final int TOP_LIGHT=218;
    private static double distance(Dot a,Dot b){return Math.hypot(a.x-b.x,a.y-b.y);}
    private static int grow(int[] g,boolean[] seen,int[] q,int n,int i) {
        if(!seen[i]&&g[i]<82){seen[i]=true;q[n++]=i;}return n;
    }
    static AutoDice.Pair locate(int[] grey,int w,int h){
        if(w<240||w>480||h<300||h>1100||grey.length!=w*h)return null;
        int top=(int)(h*.26),bottom=(int)(h*.75);
        List<Dot> dots=new ArrayList<>();
        boolean[] seen=new boolean[grey.length];int[] q=new int[grey.length];
        for(int i=top*w;i<bottom*w;i++){
            if(seen[i]||grey[i]>=82)continue;
            int n=1,j=0,x0=w,y0=h,x1=0,y1=0,sx=0,sy=0;
            q[0]=i;seen[i]=true;
            while(j<n){
                int p=q[j++],x=p%w,y=p/w;
                x0=Math.min(x0,x);y0=Math.min(y0,y);x1=Math.max(x1,x);y1=Math.max(y1,y);sx+=x;sy+=y;
                if(x>0)n=grow(grey,seen,q,n,p-1);
                if(x<w-1)n=grow(grey,seen,q,n,p+1);
                if(y>top)n=grow(grey,seen,q,n,p-w);
                if(y<bottom-1)n=grow(grey,seen,q,n,p+w);
            }
            int bw=x1-x0+1,bh=y1-y0+1;
            if(n<5||bw<2||bh<2||bw>w*.024||bh>w*.024||bw/(double)bh<.55||bw/(double)bh>2.45||n<.44*bw*bh)continue;
            double cx=(double)sx/n,cy=(double)sy/n;
            int radius=Math.max(3,(int)Math.ceil(Math.max(bw,bh)*.75)),light=0;
            for(int k=0;k<12;k++){
                double a=k*Math.PI/6;
                if(sample(grey,w,h,cx+radius*Math.cos(a),cy+radius*Math.sin(a))>=TOP_LIGHT)light++;
            }
            if(light>=5){dots.add(new Dot(cx,cy,n,light));if(dots.size()>82)return null;}
        }
        dots.sort(Comparator.comparingDouble(Dot::x));
        List<Hit> hits=new ArrayList<>();
        for(Dot a:dots)if(a.light>=7)for(Dot b:dots){
            if(b.light<7)continue;
            final double ux=b.x-a.x,uy=b.y-a.y,ab=distance(a,b);
            if(ux<w*.013||ab>w*.074||Math.abs(uy)>ux*.85)continue;
            for(Dot c:dots){
                if(c.light<7)continue;
                final double vx=c.x-a.x,vy=c.y-a.y,ac=distance(a,c);
                if(vy<w*.012||ac<.55*ab||ac>1.48*ab||Math.abs(vx)>1.05*vy)continue;
                if(Math.abs(ux*vx+uy*vy)>ab*ac*.72)continue;
                Dot d=null;double best=Math.max(2.5,Math.max(ab,ac)*.18);
                for(Dot z:dots){
                    if(z==a||z==b||z==c||z.light<7)continue;
                    double residual=Math.hypot(z.x-b.x-c.x+a.x,z.y-b.y-c.y+a.y);
                    if(residual<best){d=z;best=residual;}
                }
                if(d==null)continue;
                int min=Math.min(Math.min(a.area,b.area),Math.min(c.area,d.area)),max=Math.max(Math.max(a.area,b.area),Math.max(c.area,d.area));
                if(min<max*.48)continue;
                double det=ux*vy-uy*vx;
                if(det<24)continue;
                int mid=0,left=0,right=0,upper=0,lower=0,odd=0;
                for(Dot z:dots){
                    if(z==a||z==b||z==c||z==d)continue;
                    double x=z.x-a.x,y=z.y-a.y;
                    double u=(x*vy-y*vx)/det,v=(ux*y-uy*x)/det;
                    if(u<-.16||u>1.16||v<-.16||v>1.16)continue;
                    if(z.area<min*.55||z.area>max*1.7){if(z.light>=7)odd++;continue;}
                    if(close(u,.5)&&close(v,.5))mid++;
                    else if(close(u,0)&&close(v,.5))left++;
                    else if(close(u,1)&&close(v,.5))right++;
                    else if(close(u,.5)&&close(v,0))upper++;
                    else if(close(u,.5)&&close(v,1))lower++;
                    else if(z.light>=7)odd++;
                }
                if(odd>0||mid>1||left>1||right>1||upper>1||lower>1)continue;
                int additional=mid+left+right+upper+lower;
                if(!(additional==0||mid==1&&additional==1||left==1&&right==1&&additional==2||upper==1&&lower==1&&additional==2))continue;
                // A sub-rectangle of six pips must not be mistaken for a four-pip face.
                boolean neighbor=false;
                for(Dot z:dots){
                    if(z==a||z==b||z==c||z==d||z.area<min*.65||z.area>max*1.6)continue;
                    double x=z.x-a.x,y=z.y-a.y,u=(x*vy-y*vx)/det,v=(ux*y-uy*x)/det;
                    if((close(u,0)||close(u,1))&&(close(v,-1)||close(v,2))
                      ||(close(v,0)||close(v,1))&&(close(u,-1)||close(u,2)))neighbor=true;
                }
                if(additional==0&&neighbor)continue;
                int light=0;
                for(double u:new double[]{.25,.75})for(double v:new double[]{.25,.75})
                    if(sample(grey,w,h,a.x+u*ux+v*vx,a.y+u*uy+v*vy)>=TOP_LIGHT)light++;
                if(light!=4)continue;
                double cx=(a.x+b.x+c.x+d.x)*.25,cy=(a.y+b.y+c.y+d.y)*.25;
                double span=Math.max(ab,ac);int size=(int)Math.round(span*1.6);
                AutoDice.Die die=new AutoDice.Die(4+additional,(int)Math.round(cx-size*.5),(int)Math.round(cy-size*.5),size,size);
                boolean duplicate=false;
                for(Hit seenHit:hits){
                    if(Math.hypot(seenHit.x-cx,seenHit.y-cy)<span*.45){
                        if(seenHit.die.value!=die.value)return null;
                        duplicate=true;break;
                    }
                }
                if(!duplicate)hits.add(new Hit(cx,cy,span,die));
            }
        }
        if(hits.size()==1&&(hits.get(0).die.value==4||hits.get(0).die.value==5)){Hit three=diagonalThree(dots,hits.get(0),grey,w,h);if(three!=null)hits.add(three);}
        if(hits.size()!=2)return null;
        Hit a=hits.get(0),b=hits.get(1);
        double span=Math.max(a.span,b.span),dist=Math.hypot(a.x-b.x,a.y-b.y);
        if(Math.min(a.span,b.span)<span*.65||dist<span*.80||dist>span*5.4)return null;
        AutoDice.Pair ordered=AutoDice.order(a.die,b.die);
        return new AutoDice.Pair(ordered.a,ordered.b,true);
    }
    /** A top-face diagonal of three must have two empty bright corners and nearby confirmed cube. */
    private static Hit diagonalThree(List<Dot> dots,Hit reference,int[] g,int w,int h){
        Hit answer=null;
        for(Dot a:dots)for(Dot c:dots){
            int low=Math.min(a.light,c.light),high=Math.max(a.light,c.light);
            // Strong support is required except at the shaded outer corner of a
            // geometrically verified mixed 5/3 pair. Both empty corners still must be white.
            if(low<8&&(reference.die.value!=5||low<5||high<10))continue;
            double dx=c.x-a.x,dy=c.y-a.y,span=Math.hypot(dx,dy);
            if(dx<=0||Math.abs(dy)<dx*.27||Math.abs(dy)>dx*.85||
               span<reference.span*.90||span>reference.span*1.75)continue;
            double mx=(a.x+c.x)*.5,my=(a.y+c.y)*.5;
            double toOther=Math.hypot(mx-reference.x,my-reference.y);
            if(toOther<reference.span*1.4||toOther>reference.span*5.2)continue;
            Dot b=null;
            for(Dot q:dots)if(q!=a&&q!=c&&q.light>=(reference.die.value==5?10:8)&&Math.hypot(q.x-mx,q.y-my)<span*.13){
                if(b!=null){b=null;break;} b=q;
            }
            if(b==null||Math.min(a.area,Math.min(b.area,c.area))<Math.max(a.area,Math.max(b.area,c.area))*.65)continue;
            // Perspective compresses the vertical diagonal. In both directions the
            // corner must be visibly white, not another pip or the shaded side.
            int light=0, pale=0, full=0;
            for(int side:new int[]{-1,1}){
                double px=mx-side*dy*.40,py=my+side*dx*.40;
                int white=0, paleSide=0;
                for(int ox=-1;ox<=1;ox++)for(int oy=-1;oy<=1;oy++){
                    int s=sample(g,w,h,px+ox,py+oy);
                    if(s>=TOP_LIGHT)light++;
                    if(s>=212)paleSide++;
                    if(s>=230)white++;
                }
                if(paleSide>=8)pale++;
                if(white>=8)full++;
            }
            if(reference.die.value==5?(pale!=2||full<1):light<17)continue;
            boolean extra=false;
            for(Dot q:dots)if(q!=a&&q!=b&&q!=c&&q.light>=7){
                double vx=q.x-mx,vy=q.y-my,along=(dx*vx+dy*vy)/span,across=(dx*vy-dy*vx)/span;
                if(Math.abs(along)<span*.60&&Math.abs(across)<span*.47){extra=true;break;}
            }
            if(extra)continue;
            if(answer!=null&&Math.hypot(answer.x-mx,answer.y-my)>span*.22)return null;
            int size=(int)Math.round(reference.span*1.6);
            answer=new Hit(mx,my,reference.span,new AutoDice.Die(3,(int)Math.round(mx-size*.5),(int)Math.round(my-size*.5),size,size));
        }
        return answer;
    }
    private static boolean close(double a,double b){return Math.abs(a-b)<.23;}
    private static int sample(int[] g,int w,int h,double x,double y){
        int i=(int)Math.round(x),j=(int)Math.round(y);
        return i<0||j<0||i>=w||j>=h?0:g[j*w+i];
    }
}
