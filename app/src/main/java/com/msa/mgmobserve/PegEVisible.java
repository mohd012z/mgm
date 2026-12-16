package com.msa.mgmobserve;
import java.util.*;import java.util.regex.*;
/** Conservative visible event classifier; no concealed outcomes. */
public final class PegEVisible {
 public static final class Word {public final String text;public final double x,y;public Word(String t,double x,double y){text=t;this.x=x;this.y=y;}}
 private static final Pattern REWARD=Pattern.compile("(?i)^REWARD\\s+([0-9]{1,6})\\s*/\\s*([0-9]{1,6})$"),MULT=Pattern.compile("(?i)^[X×]\\s*([0-9]{1,4})$"),NUM=Pattern.compile("^[0-9]{1,7}$");
 public static String detect(List<Word> words){if(words==null||words.size()>512)return null;Set<String> progress=new HashSet<>();Set<Integer> multipliers=new HashSet<>(),tokens=new HashSet<>();Map<Integer,Integer> slots=new TreeMap<>();
  for(Word w:words){if(w==null||w.text==null||w.text.length()>80||!Double.isFinite(w.x)||!Double.isFinite(w.y)||w.x<0||w.x>1||w.y<0||w.y>1)continue;String t=w.text.trim();Matcher r=REWARD.matcher(t),m=MULT.matcher(t);
   if(w.x>=.25&&w.x<=.75&&w.y>=.80&&w.y<=.89&&r.matches()){int a=Integer.parseInt(r.group(1)),b=Integer.parseInt(r.group(2));if(b>0&&a<=b)progress.add(a+"/"+b);}
   if(w.x>=.58&&w.x<=.80&&w.y>=.25&&w.y<=.35&&m.matches()){int v=Integer.parseInt(m.group(1));if(v>0&&v<=1000)multipliers.add(v);}
   if(w.x>=.40&&w.x<=.56&&w.y>=.28&&w.y<=.35&&NUM.matcher(t).matches())tokens.add(Integer.parseInt(t));
   if(w.y>=.715&&w.y<=.775&&NUM.matcher(t).matches()){int k=(int)Math.round((w.x-.135)/.12);if(k>=0&&k<7&&Math.abs(w.x-(.135+k*.12))<=.043){int v=Integer.parseInt(t);Integer prev=slots.putIfAbsent(k,v);if(prev!=null&&prev!=v)return null;}}
  }
  if(progress.size()!=1||multipliers.size()!=1||tokens.size()!=1||slots.size()<5)return null;List<String> values=new ArrayList<>();for(int k=0;k<7;k++)values.add(slots.containsKey(k)?String.valueOf(slots.get(k)):"?");
  return "Visible Peg-E layout · ×"+multipliers.iterator().next()+" · tokens "+tokens.iterator().next()+"\nReward "+progress.iterator().next()+"\nSlots: "+String.join(" / ",values)+"\nDice capture paused";
 }
 private PegEVisible(){}
}
