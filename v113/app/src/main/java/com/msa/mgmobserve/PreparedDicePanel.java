package com.msa.mgmobserve;
import android.content.Context;import android.graphics.Color;import android.os.SystemClock;import android.view.Gravity;import android.widget.*;
final class PreparedDicePanel extends LinearLayout {
 private final Context context;private final TextView status,live;private final Button next,mode;private final LinearLayout grid;
 private LiveSimulationBridge.Snapshot snapshot;private long lastTap=-1000;
 PreparedDicePanel(Context c){super(c);context=c;setOrientation(VERTICAL);
  status=new TextView(c);status.setTextColor(0xfff7e5b3);status.setTextSize(11);addView(status);
  live=new TextView(c);live.setTextColor(0xffe5f2f0);live.setTextSize(11);addView(live);
  grid=new LinearLayout(c);grid.setOrientation(VERTICAL);addView(grid);
  LinearLayout actions=new LinearLayout(c);addView(actions);
  next=new Button(c);next.setAllCaps(false);next.setTextSize(11);next.setText("Next simulation");actions.addView(next,new LayoutParams(0,-2,1));
  mode=new Button(c);mode.setAllCaps(false);mode.setTextSize(10);mode.setText("AUTO OFF");actions.addView(mode,new LayoutParams(-2,-2));
  mode.setOnClickListener(v->{if(snapshot==null)return;int target=snapshot.mode==0?1:snapshot.mode==1&&snapshot.pending==0?2:0;changeMode(target);});mode.setOnLongClickListener(v->{changeMode(0);return true;});
  next.setOnClickListener(v->{if(snapshot==null||snapshot.auto||snapshot.pending!=0)return;long now=SystemClock.elapsedRealtime();if(now-lastTap<350)return;lastTap=now;try{LiveSimulationBridge.manual(c,snapshot.prepared.revision);reload();}catch(Exception e){reload();status.setText("Commit not confirmed; queue or revision changed");}});reload();
 }
 private void changeMode(int target){try{boolean saved=LiveSimulationBridge.setMode(context,target);reload();if(!saved)status.setText("Finish pending events before changing mode");}catch(Exception e){reload();status.setText("Mode change failed");}}
 void awaitConfirmedRoll(int a,int b,int multiplier){snapshot=null;grid.removeAllViews();status.setText("NEXT ROLL · SIMULATION · preparing");live.setText("LAST OBSERVED ×"+multiplier+" · "+a+","+b+" = "+(a+b));next.setEnabled(false);}
 private static boolean waiting(LiveSimulationBridge.Snapshot s){return s!=null&&s.mode==1&&s.pending>0;}
 void reload(){try{LiveSimulationBridge.Snapshot fresh=LiveSimulationBridge.snapshot(context);boolean changed=snapshot==null||snapshot.prepared.revision!=fresh.prepared.revision||snapshot.prepared.seed!=fresh.prepared.seed||waiting(snapshot)!=waiting(fresh);snapshot=fresh;if(changed)renderGrid();status.setText(waiting(fresh)?"NEXT ROLL · SIMULATION · preparing":"NEXT ROLL · SIMULATION · ALL MULTIPLIERS");live.setText((fresh.actual==null?"No confirmed visible dice":fresh.actual.actual())+"\n"+(fresh.mode==2?"HUD spend clock · estimated events":fresh.mode==1?"Confirmed dice clock":"Manual simulation")+" · pending "+fresh.pending);mode.setEnabled(true);mode.setText(fresh.mode==2?"AUTO HUD":fresh.mode==1?"AUTO DICE":"AUTO OFF");next.setEnabled(!fresh.auto&&fresh.pending==0);}catch(Exception e){snapshot=null;grid.removeAllViews();next.setEnabled(false);mode.setEnabled(false);status.setText("SIMULATION · storage unavailable");live.setText("Last observation unavailable");}}
 void update(PreparedRolls.State ignored){reload();}
 private void renderGrid(){grid.removeAllViews();if(snapshot==null||waiting(snapshot))return;int[] levels=PreparedRolls.levels();
  for(int i=0;i<levels.length;i+=4){LinearLayout row=new LinearLayout(context);grid.addView(row,new LayoutParams(-1,-2));for(int j=i;j<Math.min(i+4,levels.length);j++){PreparedRolls.Roll x=PreparedRolls.peek(snapshot.prepared,levels[j]);TextView t=new TextView(context);t.setTextColor(Color.WHITE);t.setBackgroundColor(0xff20332e);t.setGravity(Gravity.CENTER);t.setTextSize(11);t.setText("×"+x.multiplier+"\n"+x.a+","+x.b+"\n"+x.total()+"\n"+LandingTile.reference40(x.position));LayoutParams q=new LayoutParams(0,-2,1);q.setMargins(1,1,1,1);row.addView(t,q);}}
 }
}
