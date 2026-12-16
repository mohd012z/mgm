package com.msa.mgmobserve;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Scores a pre-roll display only against the associated completed visible roll. */
final class ObservedHitRate {
 private final Map<Integer,int[]> bins=new TreeMap<>();
 private final Set<String> seen=new HashSet<>();
 private static boolean pair(int x){return x>=11&&x<=66&&x/10>=1&&x/10<=6&&x%10>=1&&x%10<=6;}
 void add(String id,int multiplier,int shown,int a,int b,boolean verified){
  if(!verified||id==null||id.isEmpty()||multiplier<=0||!pair(shown)||a<1||a>6||b<1||b>6||!seen.add(id))return;
  int[] c=bins.computeIfAbsent(multiplier,k->new int[2]);c[shown==a*10+b?0:1]++;
 }
 String render(boolean highRoller){
  StringBuilder s=new StringBuilder("\nBacaan auto · hingga 100 perbandingan tersimpan");
  int rows=0;
  for(var e:bins.entrySet()){
   if(!highRoller&&e.getKey()>100)continue;
   rows++;int hit=e.getValue()[0],miss=e.getValue()[1],n=hit+miss;
   s.append(String.format(Locale.ROOT,"\n×%d · n=%d · HIT %d (%.1f%%) · MISS %d (%.1f%%)",e.getKey(),n,hit,100.0*hit/n,miss,100.0*miss/n));
  }
  if(rows==0)s.append("\nBelum ada padanan yang layak dikira.");
  return s.toString();
 }
}
