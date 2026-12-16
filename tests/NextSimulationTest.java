package com.msa.mgmobserve;
import java.util.Random;
public class NextSimulationTest {
 static final class CountRandom extends Random {
  int calls;public int nextInt(int bound){return (calls++/22)%bound;}
 }
 static void check(boolean passed){if(!passed)throw new AssertionError();}
 public static void main(String[] args){
  CountRandom rng=new CountRandom();SimulatedPreview p=new SimulatedPreview(rng);
  p.setEnabled(true);
  check(!p.onReadyHud(false)&&rng.calls==0);
  check(p.onReadyHud(true)&&p.hasSamples()&&rng.calls==22&&p.lineFor(1).equals("1+1"));
  check(!p.onReadyHud(true)&&rng.calls==22);
  check(p.afterConfirmedRoll(0,5,1,true)==null&&rng.calls==22);
  check(p.afterConfirmedRoll(4,5,1,true)!=null&&rng.calls==44&&p.lineFor(1).equals("2+2"));
  check(p.afterConfirmedRoll(4,5,1,true)!=null&&rng.calls==66&&p.lineFor(1).equals("3+3"));
  check(p.referenceTile(1,-1)==null&&p.referenceTile(1,37)==3);
  System.out.println("PASS ready board grid, invalid dice rejection, two independent fresh commits even with same faces, unknown tile is not invented");
 }
}
