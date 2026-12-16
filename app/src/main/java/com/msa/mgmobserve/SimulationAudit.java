package com.msa.mgmobserve;
import java.util.Random;
import java.util.Map;
import java.util.HashMap;
import java.util.LinkedHashMap;

/** Fixed local trials: the seed is created before the confirmed observation. */
public final class SimulationAudit {
 public static final int SIZE=2048;
 public static final class Batch {
  private final long seed;
  public final int multiplier,actualLeft,actualRight,shownPair;
  Batch(long seed,int multiplier,int actualLeft,int actualRight){
   this(seed,multiplier,actualLeft,actualRight,0);
  }
  Batch(long seed,int multiplier,int actualLeft,int actualRight,int shownPair){
   this.seed=seed;this.multiplier=multiplier;this.actualLeft=actualLeft;this.actualRight=actualRight;this.shownPair=shownPair;
  }
  long frozenSeed(){return seed;}
  String verdict(){
   if(shownPair==actualLeft*10+actualRight)return "HIT DADU";
   return shownPair/10+shownPair%10==actualLeft+actualRight?"HIT JUMLAH":"MISS";
  }
  public Result score(){
   Random r=new Random(seed);int exact=0,sameTotal=0,miss=0;
   for(int i=0;i<SIZE;i++){
    int a=r.nextInt(6)+1,b=r.nextInt(6)+1;
    if(a==actualLeft&&b==actualRight)exact++;
    else if(a+b==actualLeft+actualRight)sameTotal++;
    else miss++;
   }
   return new Result(exact,sameTotal,miss);
  }
 }
 public static final class Result {
  public final int exact,sameTotal,miss;
  Result(int exact,int sameTotal,int miss){this.exact=exact;this.sameTotal=sameTotal;this.miss=miss;}
 }
 public static final class Snapshot {
  private final Map<Integer,Long> seeds;
  Snapshot(Map<Integer,Long> seeds){this.seeds=new HashMap<>(seeds);}
  public Map<Integer,int[]> distributions(){
   Map<Integer,int[]> all=new LinkedHashMap<>();
   for(int multiplier:RollGrid.observedLevels()){
    Long seed=seeds.get(multiplier);if(seed==null)continue;
    Random r=new Random(seed);int[] bins=new int[13];
    for(int i=0;i<SIZE;i++)bins[2+r.nextInt(6)+r.nextInt(6)]++;
    all.put(multiplier,bins);
   }
   return all;
  }
 }
 public static String visibleDistribution(String full,boolean hr){
  if(hr||full==null)return full;
  StringBuilder lines=new StringBuilder();
  for(String line:full.split("\n")){
   if(line.startsWith("×200:")||line.startsWith("×500:")||line.startsWith("×1000:"))continue;
   if(lines.length()>0)lines.append('\n');
   lines.append(line.replace("11 multiplier","8 multiplier"));
  }
  return lines.toString();
 }
 public static String referenceKey(int multiplier,int left,int right){
  if(!Recognition.validMultiplier(multiplier)||left<1||left>6||right<1||right>6)return null;
  return "padan_"+multiplier+"_"+left+right;
 }
 private SimulationAudit(){}
}
