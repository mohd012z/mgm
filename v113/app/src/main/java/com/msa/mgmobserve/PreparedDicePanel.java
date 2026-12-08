package com.msa.mgmobserve;
import android.content.Context;
import android.graphics.Color;
import android.os.SystemClock;
import android.view.Gravity;
import android.widget.*;
/** Local prepared rolls for all contexts. Values are always labeled synthetic. */
final class PreparedDicePanel extends LinearLayout {
 private final Context context;private final TextView status;private final Button next,range;private final LinearLayout grid;
 private PreparedRolls.State state;private boolean hr;private long lastTap=-1000;
 PreparedDicePanel(Context c){super(c);context=c;setOrientation(VERTICAL);
  status=new TextView(c);status.setTextColor(0xfff7e5b3);status.setTextSize(11);addView(status);
  grid=new LinearLayout(c);grid.setOrientation(VERTICAL);addView(grid);
  LinearLayout actions=new LinearLayout(c);addView(actions);
  next=new Button(c);next.setAllCaps(false);next.setTextSize(11);next.setText("Next Roll");actions.addView(next,new LayoutParams(0,-2,1));
  range=new Button(c);range.setAllCaps(false);range.setTextSize(11);range.setText("HR");actions.addView(range,new LayoutParams(-2,-2));
  range.setOnClickListener(v->{hr=!hr;render();});
  next.setOnClickListener(v->{if(state==null)return;long now=SystemClock.elapsedRealtime();if(now-lastTap<350)return;lastTap=now;try(PreparedRollStore db=new PreparedRollStore(c)){state=db.manual(state.revision);render();}catch(Exception e){reload();status.setText("SIMULATION · commit not confirmed; refresh and retry");}});
  reload();
 }
 void reload(){try(PreparedRollStore db=new PreparedRollStore(context)){PreparedRolls.State read=db.current();if(state==null||state.revision!=read.revision||state.seed!=read.seed){state=read;render();}else next.setEnabled(true);}catch(Exception e){state=null;grid.removeAllViews();next.setEnabled(false);status.setText("SIMULATION · storage unavailable");}}
 void update(PreparedRolls.State s){if(state==null||state.revision<=s.revision){state=s;render();}}
 private void render(){grid.removeAllViews();if(state==null)return;next.setEnabled(true);status.setText("SIMULATED · prepared rolls · REF40");range.setText(hr?"Normal":"HR");int[] levels=RollGrid.levels(hr);
  for(int i=0;i<levels.length;i+=4){LinearLayout row=new LinearLayout(context);grid.addView(row,new LayoutParams(-1,-2));for(int j=i;j<Math.min(i+4,levels.length);j++){PreparedRolls.Roll r=PreparedRolls.peek(state,levels[j]);TextView t=new TextView(context);t.setTextColor(Color.WHITE);t.setBackgroundColor(0xff20332e);t.setGravity(Gravity.CENTER);t.setTextSize(11);t.setText("×"+r.multiplier+"\n"+r.a+","+r.b+"\n"+r.total()+"\n"+LandingTile.reference40(r.position));LayoutParams p=new LayoutParams(0,-2,1);p.setMargins(1,1,1,1);row.addView(t,p);}}
 }
}
