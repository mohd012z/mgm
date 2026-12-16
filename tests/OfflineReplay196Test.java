package com.msa.mgmobserve;
public final class OfflineReplay196Test {
 public static void main(String[] args){
  OfflineReplayCheck.Report a=OfflineReplayCheck.run(193L), b=OfflineReplayCheck.run(193L), c=OfflineReplayCheck.run(194L);
  if(!a.pass()||!b.pass()||!c.pass()||a.cases!=80||a.rolls!=1920)throw new AssertionError("coverage");
  if(a.fingerprint!=b.fingerprint||a.fingerprint==c.fingerprint)throw new AssertionError("seed replay");
  if(a.checks<7000)throw new AssertionError("weak checks");
  System.out.println(a.summary());
 }
}
