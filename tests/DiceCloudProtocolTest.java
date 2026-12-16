package com.msa.mgmobserve;
import java.util.Map;
public final class DiceCloudProtocolTest{
 static void need(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  String a=DiceCloudProtocol.id("roll-1"),b=DiceCloudProtocol.id("roll-2");
  need(a.matches("[0-9a-f]{64}")&&!a.equals(b)&&a.equals(DiceCloudProtocol.id("roll-1")));
  need(DiceCloudProtocol.verdict(4,5,45).equals("HIT"));
  need(DiceCloudProtocol.verdict(4,5,54).equals("MISS"));
  need(DiceCloudProtocol.verdict(4,5,null).equals("UNTESTED"));
  var batch=Map.of(a,1,b,2);
  need(DiceCloudProtocol.accepted(batch,Map.of(b,2,a,1)));
  need(!DiceCloudProtocol.accepted(batch,Map.of(b,1,a,1)));
  need(!DiceCloudProtocol.accepted(batch,Map.of(a,1)));
  need(!DiceCloudProtocol.accepted(Map.of(a,0),Map.of(a,0)));
  System.out.println("PASS hash aliases, exact ordered HIT, unknown, stale and incomplete acknowledgement");
 }
}
