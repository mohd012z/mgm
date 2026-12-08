package com.msa.mgmobserve;
import android.content.Context;import java.util.*;
final class RollStore implements AutoCloseable{
 static final List<String> queue=new ArrayList<>();static LiveDiceLabel last;static boolean failAck;
 RollStore(Context c){}
 void add(String session,int seq,int a,int b,Integer m,boolean auto){last=new LiveDiceLabel(session+"-"+seq,a,b,m);if(auto)queue.add(last.id);}
 boolean addHudTrigger(String id){if(queue.contains(id))return false;queue.add(id);return true;}
 long pendingSimulationCount(){return queue.size();}
 List<String> pendingSimulationIds(int limit){return new ArrayList<>(queue.subList(0,Math.min(queue.size(),limit)));}
 void ackSimulation(String id){if(failAck)throw new IllegalStateException("ack failed");queue.remove(id);}
 LiveDiceLabel latestVisible(){return last;}
 public void close(){}
}
