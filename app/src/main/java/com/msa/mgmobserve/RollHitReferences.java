package com.msa.mgmobserve;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.function.Predicate;

/** Local reference list; it does not supply values, weighting or seeds to the simulator. */
final class RollHitReferences {
 static final class Entry {
  final String id;final int multiplier,shown,a,b;
  Entry(String id,int multiplier,int shown,int a,int b){this.id=id;this.multiplier=multiplier;this.shown=shown;this.a=a;this.b=b;}
  boolean exact(){
   return id!=null&&id.matches("[A-Za-z0-9_-]{1,75}")&&Recognition.validMultiplier(multiplier)&&
     a>=1&&a<=6&&b>=1&&b<=6&&shown==10*a+b;
  }
 }
 static List<Entry> verified(List<Entry> entries,Predicate<Entry> stillObserved,int limit){
  var out=new ArrayList<Entry>();var seen=new HashSet<String>();
  if(limit<1)return out;
  for(Entry e:entries){
   if(e!=null&&e.exact()&&!seen.contains(e.id)&&stillObserved.test(e)){
    seen.add(e.id);out.add(e);if(out.size()>=Math.min(16,limit))break;
   }
  }
  return out;
 }
 private RollHitReferences(){}
}
