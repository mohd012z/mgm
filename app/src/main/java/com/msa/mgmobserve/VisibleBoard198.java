package com.msa.mgmobserve;

import java.util.Base64;
import java.util.function.IntBinaryOperator;

/** Read-only Classic viewport recognizer. No game state, fixtures or prior tile as input. */
final class VisibleBoard198 {
 private static final int W=112,H=252;
 private static final double[][] REF={{14,206},{-49,151},{18,97},{85,149}};
 private final int[] rgb=new int[W*H*3];
 private final int[] sums=new int[(W+1)*(H+1)*3],squares=new int[(W+1)*(H+1)];
 private final Hit[] corner=new Hit[4];
 private static final class Hit {
  final double x,y,score;
  Hit(double x,double y,double score){this.x=x;this.y=y;this.score=score;}
 }
 private static final class Template {
  final int w,h; final float[] centered; final double[] avg=new double[3]; final double energy;
  Template(int rx,int ry,String data){
   w=rx*2+1;h=ry*2+1;
   byte[] b=Base64.getDecoder().decode(data);
   centered=new float[b.length];int n=w*h;
   for(int i=0;i<b.length;i++)avg[i%3]+=(b[i]&255)/(double)n;
   double e=0;for(int i=0;i<b.length;i++){float p=(float)((b[i]&255)-avg[i%3]);centered[i]=p;e+=p*p;}energy=e;
  }
 }
 // Corner glyph and silver-token feature vectors; not screen positions.
 private static final Template[] MARKS={
  new Template(5,3,"zuHFxNa+eox1kKCLgJB7fo55hpSBfox6fYt5y9zGzeHH0eDEc3xvPUc5Vl5SXmhauci0LDApUl1QOj06hI19zOLB0uHFb3ZqhIt/i5KHkpqMtMGuTE5Hzt/Jc31who+BzeDDzOHDam9kjJGGk5eNMTkrr7moUFBK0d3KbHhti5aKz9/FvYh4a25jP0Q5R0w/PkY2rLekMjMsREtDMDg7kpyS0d7ItXFjs2hnytzC0OPGz+LGzeLHzt/Hzt7Ezt7C0N/H0ODHy+LDtY19tFNOwtW00eLDzuHEzt/Ezt/Ezt/E0ODGydvD"),
  new Template(4,4,"kqON0OHFqpx23oQg9pIc+JUc9pcf25Mlr6qHy9S4polP4Ycx6pQ+45Q54ZM32Y0s1o4tzIUuuIQ/9ZMuqpSFeXFyjYOD0s3J5ODh6+jpwKF4gEYUyoAlrJ2bd3p8hIKHlJOU1NXV+Pf50a97ajgNwnkdnZGNZmltnJyfoJ+hnZ+guLi4wZxx3YMi7IsfurOpi4ySraytn56ftbS1xsfGv5Jwr5ZuyYUty7eqvbSu5NzUxbux49zU5uHYuZxy0N3AuKuSz4cw9ZMl9ZQd9JUe85Ab7JcivpJRYG9bztzGvr+cxoU195Ii+JIe4JYut6BwzNWz"),
  new Template(4,4,"zuHIZXRfaHNfmo98eHxucnZqdINu0OHJz+TEzOPEp7Ght4Fa4G8mznpApqWRxNW6z+LGzuPEvtCvq4554G8c4m0k5G4dw4FXssKoz+DEzeLEtcCuxHI83m8d4W8f4G8g2nMtqbGf0OLFzuLHp7KtlX5qu3pNy3Y5wYFIsY1rsLin0OLEzuLHwM+4aktNcUJOa15gektTbmZeusawz9/FzuHG0OG919zFgot8d3Rkhox3zNvE0eDHz9/FzuHGyeLFyuLGlKSQh5eDgZB4zd7FzeDFxNe9rsKnr8mryOLD0OPEzuHCz+HGzt/Gt8uwtsqvvdG2"),
  new Template(5,4,"zODHzuLJzOLIr8OrrrmorLasqLarzuLIz+LHzN/Gtsm5vc60z+DGzeHGzuDHuse35ejky87OqbOcvNK0zOPEy+HGl6ePx9m+zuLHz+DHwc+5u76wh4mLTIavD26mj7epzePHpraegJePO26LoaOfuLy3m5yVmZeUGF+LBm64XpKl0eHHhpaDpr6qMWyX7uXo+/379vbyd4CGEWGVCViTT4OW0uHHeYx0zOLHfIuJ0tXZr7S2g4yUH2WRCF2TBmuxQoKb0uHHzeHHzeLGzuHGw861uMevyN7GxdPBhqmpZqCtjaqp0eHItMiwzODFz+DG0ODG0ODEz+HFz+DHz+DGzeLGzuHEzOLHuMyzq76lzuDHzuHGz+DEz+DFzuHGzuHGzeLFxNq+h52O"),
  new Template(4,3,"0eLIzNzHqbetx9XIz97Jsr+/1N/w1uD01+H2z+LFzdrIk52gqLCvwM6/wc7Lztvh0Nzo1OD3z+HFsb21goqXkJejoKm3r7i2zuGU0N3dz9zsqLephZCPcHiIoqu7lZuooKe52e+E1u56yuDSjZqYdYCEmZ+wcHiKa3N9e4GQsby44fZz3/Zvws/TqriEXGNjp6+/ipKhgoeWtcDQ0t2v5/xk2uZ25vdQrbpMV1xPjI+arq7AjYycoJuj1t+r"),
  new Template(4,4,"OXg+AnIpAnMpCWoeP6NbZ6aFu9/FytTErrulBm4pAnQoD4IyUbt2ut6/9fjvqLKzoqauxc7FA2skHpFGbMuI4O7Qu8C5v8fMoaiygoWRt768L6BXi9Kh7vng7vLfrrDAjI2eycnXjI2bk5aWst+09/3qztfLuMDCjJOogH6RioWWtbjEqamm+P7qt7+ujJOXys7gk5ali46dwMLRi4SP0c/Kz97JzdrIpaq0rqy/u7jFsa61dnN3trKu/v3rtsq0p7SjbHJwZmJmamdki4d+1NHI/vzx09G9cKLHucu4prahzdbF+Prr/f7v/f7u0NHAmZuK"),
  new Template(4,4,"ztbl2+P219/yztbpipKjw8vbsbzEx9bItMWs2+P42uL5yNDjqbDDc3qKjJSimqWsxtXIzeDH2OD32eL2lpytgYaVur3KfH+LkZ2nraaly9/I1+L32uXvfYGQam17f4GOtLXBh4SSi3V7usm11eTux8y8lZmegIKLtLO/kY+bVVpijoxx19Nsoqenz86Qbm91fXyFZmVvWlhkdHR/0Mud39ZpjZemmpuPZmRZdXRmam1oiYqRraiT29WG3tlM7vPpn6m3i5mUxrp+zdO6zNWr4d5W4dpL4dlM/P39+fz8u8DBs7a4zcOD2NyX1+CR3Nhd4tpQ"),
  new Template(4,4,"pcSXz9/M0N/Ky9jGrLmmnIhstXJEtHFGtXFNubKQytbKvsnFvMXRrLXA3+TSrZV1uG9Ot21Hucausb20p6+2n6q1gYmWz9LK3eTKxbCZq3ROrsOwi5qWiJKdZ3F/l6Cukpakqqu17u7lz9Kv5fLiyNbLa3V+oKi2aXB/k5imjI6atbWz+vvk+f7k8frlfISAeX+Iqay6cXR/hoiTrK62en9z9/ne+fzk6O7ien18Wl1jjI6TgYKJjY+YzdTInKKNyM689vvs+Prqw8W3jY6EcnRtdXt0ztrC7PTht7ytg4Z27O7X+f3j9/zk7fbgvM68xN6/"),
  new Template(4,4,"4+Pf/P7q/v/rx8fMtb/FytzHx9u/zeLFzuPJw8W64+XW9vrvoqW2pa69x9Pay9nO0eLD3ObOra2oycnLr6+9k5SofoOVgYyZmaWhyde88Pfi5+XaqqWsmpinu7jJjYqbr7bFc3mF4ejh4+nZ7+vbr6mqdHF5k5CbvsDNhH+M2tva+f7s8Pbl/vrx9/Pwsq+0paGqeXN9uriw/v/t/f/s/f/t2dnSnZuZZWNlh4WHz83E/v7l/v/o/P/p/f7rtb2vj5eV0tbM+/7w///r/f/n/f/s/f/turipx9e4vcq57fXk+v/s/v/o/v/p+PnnpaaVrKyc"),

 };
 private static final Template CHANCE7 = new Template(4,4,"yN3AvdS3qcGizuLEzeHEu822laON0N/GssGks8eqtsywy+XEv9S1zMWQv822o7Gce4pxvsy0x9W/0ePJvcGa3HQY1pRC0XklwpJbs8WnmKCG0N/L0eLJytGrvbiWy+HButGq8ngGub+kz+LDydS8zaVu0ZdTz5tT3Kpj1Ik13HoUw9K3zODDxKl53HQfxsmo0NCvvLiVvraSydjEx9i9qrugzY9CuMKq1N3D0eDE0OHF0OHFv86zssOrjJ2Fx6t50t/G0d7Ez+DDzuHEssWoucywz+HIzd7FzOLPzt/Hz9/Fyd3Cqr+kyN3BzOHFzOHDzOHC");
 private static final Template[] LOCAL={
  new Template(4,4,"dXt0ztrCwdO0zeLDzOPFzeLFjp6GlKOLd4hwvM68xN6/zeTDz+XHzebJzOTGydvCdohvjqCIwNK7hKOom6eTwcq8usW2ob2tyNu9xeLAxNu+j6+1YbDIiqW0maq3gq60MKnXea7IxdS6yOHEwc2xVKvMdq7KlrHHrs7dNKTIK6zXjKS7xNzEy+PGt8K6nLvAUKrOZKS2prmnmMavr8WzoLafyePJzOLKzNzKvs66u8yxzN/FvNS+qsCtssawl6+cyd/IzuDMz9/Lzt/Etcettcq2y9/NzuHMgpaTiZ+Lx9rBz+DIp7ufv9W4zODJzuHLzuLJ"),
  new Template(4,4,"18J9vb2tq76xwdXGzuDIzt/Fv9C3cYBnpbKbtMO4sb21x9vCz+TIxde9zd7Et8ivlaWLipV/tMey0ODKrc6odnBIa31pcoFxa4Rsi6WIwtK6zt/I0eDLgoVWT2FjdoGTjJambod+pcSXz9/MqbeizNnFmJuQZ4x9g5Cdfo6HVm5WubKQytbKr72plqOPssStpJZ3b3x0S14/dp9tucausb20qrutucq7Z3dgkaKJytjDzNzEzODIrsOwi5qWfo+HlaeZxNbAl6iSz93G0N/It8ix5fLiyNbLrLzCh5mRh5mLwdTDydjCw9C49frh+f7k8frl"),
  new Template(4,4,"obWeZXlgssOqzt/Hzd3Iz9/I3OrO5fHYtb2vjqKJvtK5zt/Fzd7Fzt7Jzt7I0eDF0uHFx9e4zOLGzOHFzeHCzuDDzt7IucmzkqGIydi+fY51zOLFzOLFzeHCzt/DoLCabn5oo7SckKCGqbyjpqyIzN/CzOHGyd3ClqiTjJyHdYVuv9G4sc2z75Qirptixtm9xNi9d4l2iZqFyNjEvMy5fFd395If9pAZx5NCoq+UpK+gz97MqrOvxEaO0zaO1aNj1aNiyY9K2Yk5pbmWppGfyzuK2TmR1TqR3Nva5uXkvru18ZMp7JEisGZk1jmN2DmOt0eI"),
  new Template(4,4,"0OT5y+Le0dR83tRZ0MyhytnVzuLIzODDzOHDz9nK2dNn6NlL3d5hr6VtqH6AwdXSzePNz+HE3NdjuL5qqIRhcmBpZHaFnaSD38xsxNG5zeHUoLKmda7LaIWhanN8eISKu7qc2dl2485Oy8ya2dKOxdDCjIiJg4uUop2W1Nl15N1M49lN39RJur+h4Mp9y9HMzc2d4dVU49ZR5NhL49lK0MVGr7uztcCs2b553Nqa2N+B3t1T4dhNxr09emwqytzBsr61tru1zL2S4NOM3dqe2txxtLVVxsaPyNbBz93KuMq0sLurxreh2Ml23Nqr2tiy3b97"),
 };
 private static final Template[] EAST={
  new Template(4,4,"go16laeKy+HKz+HCzeHGwNS7l6SkoKitdnZ8m7GVx6+A23UW4nAJyIE4yNe3x9zArcCrusm6yMGa4XkTwb6dwsun3n8lzbqQ0OHFz+DGucm2tq6I5X0Zxs20z+HG2os9zb+U0OHF0OLGz+LIxeC9w5tdwZRPzOLG2IQvtLac0ODF0OLHzuPGyNrAzeHLzeLI0eDLy45F1IQys5VnyuPDzePHrsCnu865zeDKzt/KztW4vat9vbGN6HEGwbqUzODGucy1r8OrzeHJzOLGyuPGxdi7uqR5ydi6zeLGy+HDxNq/p72iy+DEy+LHzOLFyN+/jaWQ"),
  new Template(4,4,"r72pzOHHzePHy+HHqr6sw9W90OHIzuPFzuPFh5N/0d/IzOXBuciylq2us8awt8m1zuLIzuLH0N3Hw9jBlre7K6zeSaLJuc24wtTArMCmzODFzeDEuMC2OKvZZrPQeKq6l7WpzN/My9/Fqb6izeHEx9O7cpSozNPXYKe8TajLrsGvzeHGzuLJy+PFqrimmJqhbqa+krzMhbjEwdW9zOLEzuPGwdq9mK2wY6zNW6nMjba6u82+zuLIy+PGrMWpsMWrucy1tsqxwdO6zuLDzOPByePEm7WdeY+FzODHu824sMOrzuDGz+PGyN7EjKOPgJeMq73B"),
  new Template(4,3,"d3RPvbhAz9iQprS/r7/BfYONf4aOuMeyscKt29JF6vVO5PFjlZmanKCstLjEkZejw9S/zuDI6PpQ5P9UtMKjoqe1j5OhkIycl5ywo7WmzeHJ4v5VyNZ+pqy9goiVdnuKsbbIfXqJyNfXvc/C2eplt7m9rrK/naS4ub7SgYSShIaP1+We0d3VzOOoe3aGhYCHh4OPZmFvoKdT5PNj6PxW3fZooKitdnZ8i496prFX2e9T6PlU6fxO5vtk4vWd"),
  new Template(4,3,"BnhIGZK5HJzZKJvMj7rG6ufXoqeym6Ktpr+eAm0kFn6APZvQxdzX7+/vyNHcmqCvhYeVwcjLD3NrUaSz4urV9vn1/v39zMrLwsrTi4qWnJ2ehLbA8vPh2uPQvsTAsKyugnyBhoWRqbG4rbCw9//l1t7Ffox/wszSmJynkpSgvrzQgoOJ29zZ2uXM4+nS1NbCtrayqayzn6Krc3N1qaue/P3sxNa9xdO7+/vkyMeybW1qhoaC0dDD/Pzs8vHh"),
  new Template(4,3,"jp2HjZuGprGdzNnByOW/usqyscis5O/Z9v3seIdzmamUkqxcw756srVpha9lutew0+HG9v7zobeeh5Ip0o4dx4MjzYgjw4gel4hA1N+61OTHmr9/zY0apW8e2pwp1ZYx2pgeysaktdCqz+TLpr+eo4sn9MxM5dZq2Jow1o0ZZIYoz9y5tMaswcjLuKlos7tC0tlkmJkjXoAvsMSdk6OLa31lnJ2ev8m1zOK9uNCquc6sxtq8prmihZmEx9/K"),
 };
 private void raster(int width,int height,IntBinaryOperator read){
  for(int y=0;y<H;y++)for(int x=0;x<W;x++){
   int r=0,g=0,b=0;
   for(int j=0;j<4;j++)for(int i=0;i<4;i++){
    int v=read.applyAsInt(((x*4+i)*width)/(W*4),((y*4+j)*height)/(H*4));
    r+=v>>16&255;g+=v>>8&255;b+=v&255;
   }
   r=(r+8)/16;g=(g+8)/16;b=(b+8)/16;
   int p=(y*W+x)*3;rgb[p]=r;rgb[p+1]=g;rgb[p+2]=b;
   int j=(y+1)*(W+1)+x+1,k=W+1;
   for(int c=0;c<3;c++){int s=j*3+c;sums[s]=rgb[p+c]+sums[s-3]+sums[s-k*3]-sums[s-(k+1)*3];}
   squares[j]=r*r+g*g+b*b+squares[j-1]+squares[j-k]-squares[j-k-1];
  }
 }
 private Hit locate(Template t,double threshold,double[][] grid){
  return locate(t,threshold,grid,Double.NaN,Double.NaN);
 }
 private Hit locate(Template t,double threshold,double[][] grid,double targetX,double targetY){
  int k=W+1,a=t.w*t.h;double best=threshold,other=threshold-.15;
  double[] rows=new double[W*H];int bx=-1,by=-1;
  for(int cy=40;cy<218;cy++)for(int cx=t.w/2;cx<W-t.w/2;cx++){
   if(Double.isFinite(targetX)&&Math.hypot(cx-targetX,cy-targetY)>9)continue;
   int x=cx-t.w/2,y=cy-t.h/2;
   if(grid!=null&&nearest(grid,cx+1,cy+1.8)<0)continue;
   int p=y*k+x,q=p+t.w,v=p+t.h*k,z=v+t.w;
   int rs=sums[z*3]-sums[v*3]-sums[q*3]+sums[p*3];
   int gs=sums[z*3+1]-sums[v*3+1]-sums[q*3+1]+sums[p*3+1];
   int bs=sums[z*3+2]-sums[v*3+2]-sums[q*3+2]+sums[p*3+2];
   double mean=(Math.abs((double)rs/a-t.avg[0])+Math.abs((double)gs/a-t.avg[1])+Math.abs((double)bs/a-t.avg[2]))*.0028/3;
   if(mean>.20)continue;
   double e=squares[z]-squares[v]-squares[q]+squares[p]-((double)rs*rs+(double)gs*gs+(double)bs*bs)/a;
   if(e<500)continue;
   double dot=0;int n=0;
   for(int j=0;j<t.h;j++){
    int pos=((y+j)*W+x)*3;
    for(int i=0;i<t.w*3;i++)dot+=t.centered[n++]*rgb[pos+i];
   }
   double score=dot/Math.sqrt(e*t.energy)-mean;
   rows[cy*W+cx]=score;
   if(score>best){best=score;bx=cx;by=cy;}
  }
  if(bx<0)return null;
  for(int i=0;i<rows.length;i++)if(Math.abs(i%W-bx)>5||Math.abs(i/W-by)>5)other=Math.max(other,rows[i]);
  return best-other>=.085?new Hit(bx,by,best):null;
 }
 private static int nearest(double[][] grid,double x,double y){
  double first=1000,second=1000;int best=-1;
  for(int i=0;i<40;i++)if(grid[i]!=null){
   double[] p=grid[i];double d=Math.hypot(p[0]-x,p[1]-y);
   if(d<first){second=first;first=d;best=i;}else if(d<second)second=d;
  }
  if(best<0)return -1;
  double[] p=grid[best];double gap=Math.max(6,p[2]);
  return first<=gap*.68&&second-first>=gap*.15?best:-1;
 }
 private int localTile(){
  Hit go=corner[0],free=corner[2];if(go==null||free==null)return -1;
  Hit chance=locate(CHANCE7,.68,null,go.x-45,go.y-38);
  if(chance==null)return -1;
  double jx=go.x+(chance.x-go.x)/(6.5/9),jy=go.y+(chance.y-go.y)/(6.5/9);
  if(Math.hypot(free.x-jx-67,free.y-jy+54)>13)return -1;
  int result=-1;
  for(int route=0;route<2;route++){
   Hit a=route==0?locate(LOCAL[0],.76,null,go.x-16,go.y-11):locate(LOCAL[2],.76,null,jx+6,jy-5);
   Hit b=route==0?locate(LOCAL[1],.76,null,go.x-30,go.y-21):locate(LOCAL[3],.76,null,jx+31,jy-28);
   if(a==null||b==null)continue;
   double dx=b.x-a.x,dy=b.y-a.y;
   if(route==0?(dx> -10||dx< -18||dy> -6||dy< -14):(dx<21||dx>31||dy< -27||dy> -16))continue;
   double f=route==0?.5:.25;
   double x=a.x+dx*f,y=a.y+dy*f;
   Hit ship=locate(MARKS[7+route],.80,null,x,y-1);
   if(ship==null||Math.hypot(ship.x-x,ship.y+1-y)>3.5)continue;
   if(result>=0)return -1; // Two qualifying tokens are ambiguous.
   result=route==0?3:12;
  }
  return result;
 }
 private int eastTile(){
  Hit go=corner[0];
  if(go==null)return -1;
  Hit chance=locate(EAST[0],.76,null,go.x+29,go.y-23);
  Hit chest=locate(EAST[1],.76,null,go.x+49,go.y-38);
  if(chance==null)return -1;
  int solution=-1;
  Hit tax=locate(EAST[4],.76,null,go.x+15,go.y-12);
  if(tax!=null){
   double sx=(chance.x-tax.x)/2,sy=(chance.y-tax.y)/2;
   if(sx>=5.4&&sx<=8.2&&sy>=-6.6&&sy<=-3.4&&Math.hypot(tax.x-go.x-sx*2.25,tax.y-go.y-sy*2.25)<=5){
    double x=tax.x-sx,y=tax.y-sy;
    Hit found=locate(EAST[3],.82,null,x,y-1.65);
    if(found!=null&&Math.hypot(found.x-x,found.y+1.65-y)<=2.65)solution=39;
   }
  }
  if(chest==null)return solution;
  double dx=(chest.x-chance.x)/3,dy=(chest.y-chance.y)/3;
  if(dx<5.4||dx>8.2||dy> -3.4||dy< -6.6||
     Math.hypot(chance.x-go.x-dx*4.25,chance.y-go.y-dy*4.25)>5)return solution;
  for(int tile:new int[]{35,39}){
   double x=chance.x+(36-tile)*dx,y=chance.y+(36-tile)*dy;
   Template template=tile==35?EAST[2]:EAST[3];
   Hit ship=locate(template,.78,null,x,y-1.65);
   if(ship==null||Math.hypot(ship.x-x,ship.y+1.65-y)>2.65)continue;
   if(solution>=0&&solution!=tile)return -1;
   solution=tile;
  }
  return solution;
 }
 private double[][] project(){
  int n=0;
  for(int i=0;i<4;i++)if(corner[i]!=null){
   n++;
   for(int j=0;j<i;j++)if(corner[j]!=null&&Math.hypot(
       corner[i].x-corner[j].x-REF[i][0]+REF[j][0],
       corner[i].y-corner[j].y-REF[i][1]+REF[j][1])>13)return null;
  }
  if(n<3)return null;
  double[][] grid=new double[40][];
  for(int i=0;i<4;i++){
   Hit a=corner[i],b=corner[(i+1)%4];if(a==null||b==null)continue;
   double gap=Math.hypot(a.x-b.x,a.y-b.y)/9;
   for(int j=0;j<=10;j++){
    double f=j==0?0:j==10?1:(j-.5)/9;
    grid[(i*10+j)%40]=new double[]{a.x+(b.x-a.x)*f,a.y+(b.y-a.y)*f,gap};
   }
  }
  return grid;
 }
 private String reason="tile_optical_wrong_view";
 String diagnostic(){return reason;}
 int find(int width,int height,IntBinaryOperator read){
  reason="tile_optical_wrong_view";
  if(width<160||height<300||Math.abs((double)width/height-(double)W/H)>.035)return -1;
  raster(width,height,read);
  reason="tile_optical_anchors";
  for(int i=0;i<4;i++)corner[i]=locate(MARKS[i],i==1?.66:.70,null);
  int count=0;
  for(Hit h:corner)if(h!=null)count++;
  if(count<3){
   if(corner[0]!=null)reason="tile_optical_not_unique";
   int local=count==2?localTile():-1,east=eastTile();
   return local>=0&&east>=0&&local!=east?-1:local>=0?local:east;
  }
  double[][] g=project();if(g==null)return -1;
  reason="tile_optical_not_unique";
  int best=-1;double score=0;
  for(int i=4;i<7;i++){
   Hit h=locate(MARKS[i],.755,g);if(h==null)continue;
   int tile=nearest(g,h.x+1,h.y+1.8);if(tile<0)continue;
   if(best>=0&&best!=tile)return -1;
   if(h.score>score){best=tile;score=h.score;}
  }
  return best;
 }
 static final class Gate {
  private int tile=-1,balance=-1,level=-1,epoch=-1,count;
  private long start,last;
  void clear(){tile=-1;count=0;}
  int accept(int found,int inventory,int multiplier,int captureEpoch,long now){
   if(found<0||found>=40||inventory<0||multiplier<=0){clear();return -1;}
   if(found!=tile||inventory!=balance||multiplier!=level||captureEpoch!=epoch||now<=last||now-last>650){
    tile=found;balance=inventory;level=multiplier;epoch=captureEpoch;count=0;start=now;
   }
   count++;last=now;
   return count>=2&&now-start>=220?tile:-1;
  }
 }
}
