package com.msa.mgmobserve;

/** Records only elapsed time outside explicit pauses. All calls use a monotonic clock. */
final class RecordingClock {
 private long pausedAt=-1, omitted;
 synchronized boolean paused(){return pausedAt>=0;}
 synchronized void toggle(long now){
  if(paused()){omitted+=Math.max(0,now-pausedAt);pausedAt=-1;}
  else pausedAt=now;
 }
 synchronized long mediaTime(long now){return paused()?-1:now-omitted;}
}
