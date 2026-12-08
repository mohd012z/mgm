package com.msa.mgmobserve;
import android.content.Context;
/** Actual bridge with in-memory test doubles, not Android DB instrumentation. */
public class BridgeModeTest{
 static int n,logs;static void ok(boolean b){n++;if(!b)throw new AssertionError("check "+n);}
 static void reject(Runnable r){boolean rejected=false;try{r.run();}catch(IllegalStateException e){rejected=true;}ok(rejected);}
 static int drain(Context c){return LiveSimulationBridge.drain(c,()->logs++);}
 public static void main(String[] args)throws Exception{
  Context c=new Context();PreparedRollStore.enabled=true;RollStore obs=new RollStore(c);
  reject(()->LiveSimulationBridge.manual(c,0));ok(PreparedRollStore.state.revision==0);
  LiveSimulationBridge.record(c,obs,"session",1,6,6,1);ok(RollStore.queue.size()==1);ok(LiveSimulationBridge.snapshot(c).pending==1);
  ok(LiveSimulationBridge.setAuto(c,false));reject(()->LiveSimulationBridge.manual(c,0));
  LiveSimulationBridge.record(c,obs,"session",2,6,6,1);ok(RollStore.queue.size()==1);
  PreparedRollStore.failCommit=true;reject(()->drain(c));ok(PreparedRollStore.state.revision==0);ok(RollStore.queue.size()==1);ok(logs==0);PreparedRollStore.failCommit=false;
  RollStore.failAck=true;reject(()->drain(c));ok(PreparedRollStore.state.revision==1);ok(RollStore.queue.size()==1);ok(logs==1);
  RollStore.failAck=false;ok(drain(c)==1);ok(PreparedRollStore.state.revision==1);ok(RollStore.queue.isEmpty());ok(logs==1);
  ok(LiveSimulationBridge.snapshot(c).linked==null);ok(LiveSimulationBridge.manual(c,1).revision==2);reject(()->LiveSimulationBridge.manual(c,1));
  PreparedRollStore.failSave=true;ok(!LiveSimulationBridge.setAuto(c,true));ok(!LiveSimulationBridge.snapshot(c).auto);PreparedRollStore.failSave=false;
  ok(LiveSimulationBridge.setAuto(c,true));reject(()->LiveSimulationBridge.manual(c,2));
  for(int i=3;i<103;i++){LiveSimulationBridge.record(c,obs,"session",i,6,6,1);ok(drain(c)==1);ok(PreparedRollStore.state.revision==i);ok(LiveSimulationBridge.snapshot(c).linked.revision==i-1);reject(()->LiveSimulationBridge.manual(c,PreparedRollStore.state.revision));}
  ok(RollStore.queue.isEmpty());ok(PreparedRollStore.receipts.size()==101);ok(logs==101);System.out.println("PASS "+n+" strict bridge and logging checks");
 }
}
