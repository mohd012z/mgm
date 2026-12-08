package com.msa.mgmobserve;
import android.content.Context;
import java.util.List;
/** Own observation identities trigger independent simulation, not game RNG. */
final class LiveSimulationBridge {
 static final int MAX_DRAIN=4;
 static synchronized boolean setAuto(Context c,boolean enabled){return PreparedRollStore.auto(c,enabled);}
 static synchronized void record(Context c,RollStore store,String session,int seq,int a,int b,Integer m)throws Exception{store.add(session,seq,a,b,m,PreparedRollStore.auto(c));}
 static synchronized PreparedRolls.State manual(Context c,long expected){
  try(RollStore obs=new RollStore(c);PreparedRollStore sim=new PreparedRollStore(c)){
   if(PreparedRollStore.auto(c)||obs.pendingSimulationCount()!=0)throw new IllegalStateException("AUTO or pending queue");return sim.manual(expected);
  }}
 private static synchronized boolean deliverOne(Context c,Runnable onCommit){
  try(RollStore obs=new RollStore(c);PreparedRollStore sim=new PreparedRollStore(c)){
   List<String> ids=obs.pendingSimulationIds(1);if(ids.isEmpty())return false;String id=ids.get(0);
   long before=sim.current().revision;PreparedRolls.State next=sim.observed(id);
   if(next.revision>before&&onCommit!=null){try{onCommit.run();}catch(RuntimeException ignored){}}
   obs.ackSimulation(id);return true;
  }}
 static int drain(Context c){return drain(c,null);}
 static int drain(Context c,Runnable onCommit){int n=0;while(n<MAX_DRAIN&&!Thread.currentThread().isInterrupted()&&deliverOne(c,onCommit))n++;return n;}
 static final class Snapshot {
  final PreparedRolls.State prepared,linked;final LiveDiceLabel actual;final long pending;final boolean auto;
  Snapshot(PreparedRolls.State p,PreparedRolls.State l,LiveDiceLabel a,long q,boolean enabled){prepared=p;linked=l;actual=a;pending=q;auto=enabled;}
 }
 static synchronized Snapshot snapshot(Context c){try(RollStore obs=new RollStore(c);PreparedRollStore sim=new PreparedRollStore(c)){PreparedRolls.State p=sim.current();LiveDiceLabel last=obs.latestVisible();return new Snapshot(p,last==null?null:sim.linked(last.id),last,obs.pendingSimulationCount(),PreparedRollStore.auto(c));}}
 private LiveSimulationBridge(){}
}
