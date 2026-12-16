package com.msa.mgmobserve;
import java.util.Arrays;
public class TokenLandingTest {
 static void need(boolean c,String m){if(!c)throw new AssertionError(m);}
 static final double[][] GRID=new double[40][2];
 static {for(int i=0;i<40;i++)GRID[i]=new double[]{24+(i%10)*15,31+(i/10)*20};}
 static TokenLandingTracker.Sample frame(int token,int other,int offset){
  return TokenLandingTracker.sample(GRID,185,115,(x,y)->{
   int bg=80+(x*23+y*7)%90+offset;
   for(int t:new int[]{token,other})if(t>=0&&Math.abs(x-GRID[t][0])<5&&Math.abs(y-GRID[t][1])<7)return 0xfafafa;
   return bg<<16|bg<<8|bg;
  });
 }
 public static void main(String[] args){
  need(TokenLandingTracker.sameBoard(frame(36,-1,0),frame(36,-1,0),36),"same clear frame");
  need(!TokenLandingTracker.sameBoard(frame(36,-1,0),frame(1,-1,0),36),"stale marked token");
  TokenLandingTracker t=new TokenLandingTracker();t.seed(36,60,3,frame(36,-1,0)); 
  need(t.feed(frame(1,-1,0),57,3,false,100)==-1,"reject while moving");
  need(t.feed(frame(1,-1,0),57,3,true,240)==-1,"first sample");
  need(t.feed(frame(1,-1,0),57,3,true,380)==-1,"second sample");
  need(t.feed(frame(1,-1,0),57,3,true,520)==1,"stable landing across GO");
  t.advance(1);
  need(t.feed(frame(6,7,0),54,3,true,660)==-1&&t.feed(frame(6,7,0),54,3,true,800)==-1&&t.feed(frame(6,7,0),54,3,true,1000)==-1,"ambiguous candidates");
  t.seed(36,60,3,frame(36,-1,0));
  for(int i=0;i<4;i++)need(t.feed(frame(1,-1,60),57,3,true,100+i*160)==-1,"changed scene");
  for(int i=0;i<4;i++)need(t.feed(frame(36,-1,0),57,3,true,100+i*160)==-1,"no motion");
  System.out.println("PASS settled landing, wraparound, no-motion, camera-change and ambiguity controls");
 }
}
