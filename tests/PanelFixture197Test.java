package com.msa.mgmobserve;
public final class PanelFixture197Test {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  PanelFixture197 f=new PanelFixture197();
  check(!f.commit(2)&&f.card()==null);
  check(f.commit(1)&&f.card().equals("×1\n2 × 5\n#7 Chance\nLalu: HIT"));
  check(f.commit(2)&&f.card().equals("×1\n5 × 2\n#14 Virginia Avenue\nLalu: MISS"));
  String before=f.card();
  check(!f.commit(2)&&!f.commit(1)&&f.card().equals(before)&&f.count()==2);
  check(new PanelFixture197().count()==0);
  System.out.println("PASS 5: out-of-order, two ordered four-field cards, dupe/stale, isolated restart");
 }
}
