package com.msa.preview;
import android.app.Activity;
import android.os.Bundle;
import android.widget.*;
public class MainActivity extends Activity {
 public void onCreate(Bundle b){super.onCreate(b);LinearLayout l=new LinearLayout(this);l.setOrientation(1);TextView t=new TextView(this);t.setText("MGM V102 — local synthetic native lab");l.addView(t);Button p=new Button(this);p.setText("Preview");l.addView(p);Button c=new Button(this);c.setText("Commit");l.addView(c);Switch s=new Switch(this);s.setText("Trace enabled");s.setChecked(true);l.addView(s);try{t.setText("Local preview: "+NativeLab.preview());p.setOnClickListener(v->t.setText("Preview: "+NativeLab.preview()));c.setOnClickListener(v->t.setText("Committed: "+NativeLab.commit()+" / traces: "+NativeLab.traces()));s.setOnCheckedChangeListener((v,on)->NativeLab.trace(on));}catch(LinkageError e){t.setText("Native library unavailable");p.setEnabled(false);c.setEnabled(false);s.setEnabled(false);}Button overlay=new Button(this);overlay.setText("Open floating dice");l.addView(overlay);overlay.setOnClickListener(v->{if(!android.provider.Settings.canDrawOverlays(this)){startActivity(new android.content.Intent(android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,android.net.Uri.parse("package:"+getPackageName())));return;}startForegroundService(new android.content.Intent(this,DiceOverlay.class));});setContentView(l);}
}
