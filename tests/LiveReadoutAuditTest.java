package com.msa.mgmobserve;
import java.util.*;
public final class LiveReadoutAuditTest{
 static void check(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 public static void main(String[] args){
  var view=new LiveReadout();
  check(view.faces().isEmpty(),"start does not load historical dice");
  view.frame(20,1,1,true);view.confirm(4,5,1);
  check(view.faces().equals("4×5"),"saved live dice");
  view.frame(20,1,1,false);check(view.faces().isEmpty(),"roll cue removes prior pair at unchanged OCR balance");
  view.frame(19,1,1,false);check(view.faces().isEmpty(),"empty while new roll unknown");
  view.confirm(6,2,1);view.frame(19,1,1,false);check(view.faces().equals("6×2"),"settled dice may be seen before GO re-lights");
  view.frame(19,2,1,true);check(view.faces().isEmpty(),"unreleased multiplier checked separately");
  view.confirm(4,5,1);check(view.faces().isEmpty(),"another multiplier is rejected");
  view.confirm(4,5,2);view.frame(19,2,2,true);check(view.faces().isEmpty(),"resize starts fresh");
  view.confirm(4,5,2);view.frame(null,2,2,true);check(view.faces().isEmpty(),"unknown HUD invalidates display");
  view.confirm(4,5,2);check(view.faces().isEmpty(),"unknown context cannot confirm");
  var h=new RollHitReferences.Entry("r1",1,45,4,5);
  var cases=List.of(h,h,new RollHitReferences.Entry("r2",2,54,4,5),new RollHitReferences.Entry("r3",3,62,6,2),new RollHitReferences.Entry("",3,62,6,2));
  var hits=RollHitReferences.verified(cases,e->e.id.equals("r1"),8);
  check(hits.size()==1&&hits.get(0)==h,"only exact ordered chosen roll, still matches stored faces, no duplicate/legacy");
  check(RollHitReferences.verified(cases,e->false,8).isEmpty(),"no stale hit after correction");
  var preview=new SimulatedPreview(new Random(16){public int nextInt(int n){return 2;}});
  preview.setEnabled(true);
  check(preview.onReadyHud(true),"first all-multiplier simulation prepared");
  var dist=preview.auditSnapshot().distributions();
  check(dist.size()==11,"all eleven multipliers simulated");
  for(var bins:dist.values())check(Arrays.stream(bins).sum()==2048,"background trials complete per multiplier");
  var played=preview.afterConfirmedRoll(3,3,1,true);
  check("HIT DADU".equals(played.verdict()),"played level recorded as exact hit");
  check(preview.verdictFor(2).isEmpty()&&preview.verdictFor(1000).isEmpty(),"unplayed multiplier has no hit or miss");
  System.out.println("PASS: fresh live readout and exact, deduplicated, still-verified HIT references");
 }
}
