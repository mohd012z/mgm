package com.msa.mgmobserve;
public class ObservedHitRateTest {
 public static void main(String[] args){
  ObservedHitRate log=new ObservedHitRate();
  require(log.render(true).contains("Belum ada"));
  log.add("a",1,12,1,2,true);
  log.add("a",1,12,2,1,true);
  log.add("b",1,12,2,1,true);
  log.add("c",1,12,1,2,false);
  log.add("d",1,0,1,2,true);
  log.add("e",200,55,5,5,true);
  require(log.render(false).contains("×1 · n=2 · HIT 1 (50.0%) · MISS 1 (50.0%)"));
  require(!log.render(false).contains("×200"));
  require(log.render(true).contains("×200 · n=1 · HIT 1 (100.0%)"));
  System.out.println("PASS empty, ordered pair, duplicate, unverified and invalid rows, High Roller visibility");
 }
 private static void require(boolean yes){if(!yes)throw new AssertionError();}
}
