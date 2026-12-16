package com.msa.mgmobserve;
import java.util.*;
import java.util.regex.*;
/** Visible HUD evidence, never a guess about game state. */
public final class HudAnchor {
 public interface Pixels {int rgb(int x,int y);}
 public static final int SAMPLES=576;
 public static boolean passes(int orange,int cyan){return orange>=202&&orange<=SAMPLES&&cyan>=260&&cyan<=SAMPLES;}
 public static boolean present(int w,int h,Pixels p){if(w<64||h<128||p==null)return false;return passes(count(w,h,p,.32,.77,.61,.89,false),count(w,h,p,.36,.922,.64,.936,true));}
 /** Bright orange GO, distinct from the dark rolling state seen on the same HUD. */
 public static boolean readyButton(int w,int h,Pixels p){
  if(w<64||h<128||p==null)return false;
  int hits=0;
  for(int y=0;y<20;y++)for(int x=0;x<24;x++){
   int c=p.rgb((int)(w*(.33+(x+.5)*.32/24)),(int)(h*(.78+(y+.5)*.10/20)));
   int r=(c>>>16)&255,g=(c>>>8)&255,b=c&255;
   if(r>=220&&r-g>=60&&g-b>=40)hits++;
  }
  return hits>=145;
 }
 private static int count(int w,int h,Pixels p,double l,double t,double r,double b,boolean cyan){int n=0;for(int j=0;j<24;j++)for(int i=0;i<24;i++){int v=p.rgb((int)(w*(l+(i+.5)*(r-l)/24)),(int)(h*(t+(j+.5)*(b-t)/24)));int red=(v>>16)&255,g=(v>>8)&255,blue=v&255;if(cyan?blue>=155&&g>=130&&g-red>=55&&blue-red>=65:red>=145&&red-g>=35&&g-blue>=25)n++;}return n;}
 private static final Pattern BAL=Pattern.compile("^([0-9]{1,3}(?:,[0-9]{3}){1,3}|[0-9]{1,10})\\s*/\\s*([0-9]{1,6})$");
 public static EventObserver.State resolve(boolean visual,List<EventObserver.Word> words){
  if(!visual||words==null||words.size()>512)return EventObserver.UNKNOWN;
  Set<Integer> mult=new HashSet<>(),balance=new HashSet<>();
  for(EventObserver.Word w:words){if(w==null||w.text==null||w.text.length()>100||!Double.isFinite(w.x)||!Double.isFinite(w.y))continue;
   if(w.x>=.60&&w.x<=.78&&w.y>=.72&&w.y<=.81){Integer m=Recognition.multiplier(w.text);if(m!=null)mult.add(m);}
   if(w.x>=.30&&w.x<=.70&&w.y>=.90&&w.y<=.96){Matcher a=BAL.matcher(w.text.trim());if(a.matches())try{long n=Long.parseLong(a.group(1).replace(",",""));int limit=Integer.parseInt(a.group(2));if(n<=Integer.MAX_VALUE&&limit>0)balance.add((int)n);}catch(NumberFormatException ignored){}}
  }
  return mult.size()==1&&balance.size()==1?new EventObserver.State(EventObserver.Mode.BOARD,mult.iterator().next(),true,"",balance.iterator().next()):EventObserver.UNKNOWN;
 }
 private HudAnchor(){}
}
