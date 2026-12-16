package com.msa.mgmobserve;

/** Isolated test cases inspired by seeded random test contexts. Synthetic data only. */
final class OfflineReplayCheck {
 private static final int[][] FIXTURE={{2,5},{4,1},{6,6},{1,1}};
 private static final int STEPS=24;
 private OfflineReplayCheck(){}
 static final class Report {
  final long seed;
  int cases,rolls,checks;
  long fingerprint=1125899906842597L;
  String failure;
  Report(long seed){this.seed=seed;}
  boolean pass(){return failure==null;}
  String summary(){
   return (pass()?"LULUS":"GAGAL · "+failure)+"\nSeed "+seed+" · "+cases+" kes · "+rolls+" balingan maya\nCap replay: "+Long.toHexString(fingerprint);
  }
  void check(boolean ok,String name,int start,boolean hr,int step){
   checks++;
   if(!ok)throw new IllegalStateException(name+" · #"+start+" · "+(hr?"HR":"Normal")+" · langkah "+(step+1));
  }
 }
 static Report run(long seed){
  Report r=new Report(seed);
  try{
   for(int start=0;start<40;start++){
    for(boolean hr:new boolean[]{false,true}){
     long caseSeed=seed^(0x9e3779b97f4a7c15L*(start+1));
     OfflineTokenLab session=new OfflineTokenLab(caseSeed,start);
     OfflineTokenLab replay=new OfflineTokenLab(caseSeed,start);
     int current=start; long spend=0;
     int[] levels=VisibleHighRoller.panelLevels(hr);
     for(int step=0;step<STEPS;step++){
      int mult=levels[step%levels.length];
      OfflineTokenLab.Prepared p=session.preview(mult,hr), q=replay.preview(mult,hr);
      r.check(p.a==q.a&&p.b==q.b&&p.from==q.from&&p.destination==q.destination,"Replay tak sepadan",start,hr,step);
      r.check(p.a>=1&&p.a<=6&&p.b>=1&&p.b<=6&&p.from==current&&session.tile()==current&&p.multiplier==mult,"Bacaan awal salah",start,hr,step);
      if(step<FIXTURE.length)r.check(p.a==FIXTURE[step][0]&&p.b==FIXTURE[step][1],"Urutan tetap tak sepadan",start,hr,step);
      r.check(!session.commit(q),"Balingan sesi lain diterima",start,hr,step);
      current=(current+p.a+p.b)%40;
      spend+=mult;
      r.check(p.destination==current&&session.commit(p)&&replay.commit(q),"Pergerakan tak sepadan",start,hr,step);
      r.check(!session.commit(p)&&session.tile()==current&&replay.tile()==current&&session.rolls()==step+1&&session.virtualSpend()==spend,"Komit berulang atau keadaan salah",start,hr,step);
      r.fingerprint=31*r.fingerprint+(p.a*10L+p.b)*40001L+current*1001L+mult;
      r.rolls++;
     }
     r.cases++;
    }
   }
  }catch(IllegalStateException ex){r.failure=ex.getMessage();}
  return r;
 }
}
