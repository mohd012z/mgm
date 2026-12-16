package com.msa.mgmobserve;
import java.util.function.IntBinaryOperator;

/** Read-only comparison of newly captured board pixels after a visible single roll. */
final class TokenLandingTracker {
 static final int SIDE=9,MIN_VISIBLE=10;
 static final class Sample {
  final int[][] patch=new int[40][];
 }
 static Sample sample(double[][] grid,int w,int h,IntBinaryOperator color){
  Sample result=new Sample();
  for(int i=0;i<40;i++){
   double x=grid[i][0],y=grid[i][1];
   double gap=Math.min(dist(grid[i],grid[(i+39)%40]),dist(grid[i],grid[(i+1)%40]));
   if(!Double.isFinite(gap)||gap<12||y-gap*.5<h*.16||y+gap*.3>h*.84||x-gap*.35<0||x+gap*.35>=w)continue;
   int[] pixels=new int[SIDE*SIDE];int dark=0;
   for(int u=0;u<SIDE;u++)for(int v=0;v<SIDE;v++){
    int p=color.applyAsInt((int)Math.round(x+(v-4)*gap*.079),(int)Math.round(y+(u-5)*gap*.093));
    pixels[u*SIDE+v]=p;
    if((p&0xffffff)<0x0d0d0d)dark++;
   }
   if(dark<SIDE*SIDE/3)result.patch[i]=pixels;
  }
  return result;
 }
 private static double dist(double[] a,double[] b){return Math.hypot(a[0]-b[0],a[1]-b[1]);}
 private static double delta(int[] a,int[] b){
  if(a==null||b==null)return -1;
  double hits=0;
  for(int i=0;i<a.length;i++){
   int p=a[i],q=b[i],d=Math.max(Math.abs((p>>16&255)-(q>>16&255)),Math.max(Math.abs((p>>8&255)-(q>>8&255)),Math.abs((p&255)-(q&255))));
   if(d>=33)hits++;
  }
  return hits/a.length;
 }
 static boolean sameBoard(Sample a,Sample b,int token){
  int seen=0,changed=0;
  for(int i=0;i<40;i++){double d=delta(a.patch[i],b.patch[i]);if(d>=0){seen++;if(d>.16)changed++;}}
  double tokenChange=delta(a.patch[token],b.patch[token]);
  return seen>=MIN_VISIBLE&&changed<=Math.max(2,seen/10)&&tokenChange>=0&&tokenChange<=.15;
 }
 private Sample base,prev;
 private String diagnostic="tile_no_calibration";
 String diagnostic(){return diagnostic;}
 private int from=-1,balance,multiplier,current=-1,count,foundBalance;
 private long since,last=-200,started=-1;
 boolean armed(){return base!=null;}
 int start(){return from;}
 Sample settledSample(){return started<0?base:null;}
 void reset(){base=prev=null;from=current=-1;count=0;started=-1;last=-200;}
 void seed(int tile,int balance,int multiplier,Sample frame){
  reset();
  if(tile<0||tile>=40||balance<0||!Recognition.validMultiplier(multiplier)||frame.patch[tile]==null)return;
  int visible=0;for(int[] p:frame.patch)if(p!=null)visible++;
  if(visible<MIN_VISIBLE)return;
  base=frame;from=tile;this.balance=balance;this.multiplier=multiplier;
 }
 int feed(Sample f,int inventory,int level,boolean settled,long now){
  if(base==null)return -1;
  if(now-last<120)return -1;
  last=now;
  // Tapping a multiplier is not a roll. Preserve the reference only on the
  // settled same board at the same inventory; never re-key a roll mid-flight.
  if(level!=multiplier&&inventory==balance&&started<0&&settled&&Recognition.validMultiplier(level)&&sameBoard(base,f,from)){
   multiplier=level;return -1;
  }
  if(level!=multiplier||inventory>balance||balance-inventory>multiplier){reset();diagnostic="tile_hud_changed";return -1;}
  if(inventory==balance){if(started>=0)reset();return -1;}
  if(started<0)started=now;
  if(now-started>4500){reset();diagnostic="tile_timeout";return -1;}
  if(!settled){clearCandidate();diagnostic="tile_waiting_stop";return -1;}
  int changed=0,seen=0,best=-1;double top=0,second=0;
  for(int i=0;i<40;i++){
   double d=delta(f.patch[i],base.patch[i]);if(d<0)continue;
   seen++;if(d>.16)changed++;
   int step=(i-from+40)%40;
   if(step<2||step>12)continue;
   if(d>top){second=top;top=d;best=i;}else second=Math.max(second,d);
  }
  double startDiff=delta(f.patch[from],base.patch[from]);
  if(seen<MIN_VISIBLE||changed>Math.max(3,seen/7)||startDiff<.16||best<0||top<.19||top-second<.12){
   clearCandidate();diagnostic=seen<MIN_VISIBLE||changed>Math.max(3,seen/7)?"tile_view_changed":"tile_no_unique_candidate";return -1;
  }
  // A small disturbance anywhere else is allowed, but not a moving departure/arrival.
  if(current!=best||prev==null||delta(prev.patch[best],f.patch[best])>.08||delta(prev.patch[from],f.patch[from])>.08){
   current=best;count=1;since=now;
  }else count++;
  prev=f;foundBalance=inventory;diagnostic="tile_waiting_stop";
  return count>=3&&now-since>=250?current:-1;
 }
 private void clearCandidate(){current=-1;count=0;prev=null;}
 void advance(int tile){
  if(current==tile&&prev!=null&&count>=3)seed(tile,foundBalance,multiplier,prev);
  else reset();
 }
}
