package com.msa.mgmobserve;

/** A marked tile is usable only on a new, settled board sample at the same dice balance. */
final class BoardFrameGuard {
 enum Decision { WAIT, ACCEPT, DISCARD }
 static Decision decide(long queuedAt,long now,long sampledAt,int expectedEpoch,int epoch,
                         int boardBalance,Integer newBalance,boolean settled,boolean knownRedirect){
  if(epoch!=expectedEpoch||knownRedirect||now<queuedAt||now-queuedAt>5000)return Decision.DISCARD;
  if(sampledAt<=queuedAt||newBalance==null)return Decision.WAIT;
  if(newBalance!=boardBalance)return Decision.DISCARD;
  return settled?Decision.ACCEPT:Decision.WAIT;
 }
}
