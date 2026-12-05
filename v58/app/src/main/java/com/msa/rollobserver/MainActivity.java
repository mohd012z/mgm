package com.msa.rollobserver;
import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.provider.Settings;
import android.widget.*;
import java.io.*;
import android.util.AtomicFile;
public class MainActivity extends Activity {
 private android.webkit.WebView simulation;
 private void openSimulation(String asset){
  if(simulation!=null)return;
  try(InputStream in=getAssets().open(asset);ByteArrayOutputStream out=new ByteArrayOutputStream()){
   byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);
   simulation=new android.webkit.WebView(this);android.webkit.WebSettings w=simulation.getSettings();w.setJavaScriptEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(false);w.setBlockNetworkLoads(true);w.setMixedContentMode(android.webkit.WebSettings.MIXED_CONTENT_NEVER_ALLOW);
   simulation.setWebViewClient(new android.webkit.WebViewClient(){@Override public boolean shouldOverrideUrlLoading(android.webkit.WebView v,android.webkit.WebResourceRequest r){return true;}@Override public boolean shouldOverrideUrlLoading(android.webkit.WebView v,String u){return true;}});
   setContentView(simulation);simulation.loadDataWithBaseURL("https://mgm.invalid/",out.toString("UTF-8"),"text/html","UTF-8",null);
  }catch(Exception e){closeSimulation();Toast.makeText(this,"Simulation unavailable",1).show();}
 }
 private void closeSimulation(){if(simulation!=null){simulation.stopLoading();android.view.ViewParent p=simulation.getParent();if(p instanceof android.view.ViewGroup)((android.view.ViewGroup)p).removeView(simulation);simulation.destroy();simulation=null;}}
 @Override public void onBackPressed(){if(simulation!=null){closeSimulation();recreate();}else super.onBackPressed();}
 @Override protected void onDestroy(){closeSimulation();super.onDestroy();}
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,24,24,24);TextView t=new TextView(this);t.setText("MGM Replay 6.0\nImport a reviewed completed-session JSON, grant overlay permission and start replay. No live game connection or prediction.");l.addView(t);Button lab=new Button(this);lab.setText("Open V61 Simulation Dashboard");lab.setOnClickListener(v->openSimulation("simulation_v61.html"));l.addView(lab);Button atlas=new Button(this);atlas.setText("Open V66 PakMono Event Atlas + ScriptedRolls");atlas.setOnClickListener(v->openSimulation("scripted_preview.html"));l.addView(atlas);Button i=new Button(this);i.setText("Import completed session");i.setOnClickListener(v->{Intent x=new Intent(Intent.ACTION_OPEN_DOCUMENT);x.setType("application/json");x.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(x,55);});l.addView(i);Button p=new Button(this);p.setText("Overlay permission");p.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));l.addView(p);Button s=new Button(this);s.setText("Start replay overlay");s.setOnClickListener(v->{if(Settings.canDrawOverlays(this))startForegroundService(new Intent(this,ObserverService.class));else Toast.makeText(this,"Grant overlay permission first",0).show();});l.addView(s);Button preview=new Button(this);preview.setText("Start scripted simulation overlay");preview.setOnClickListener(v->{if(Settings.canDrawOverlays(this))startForegroundService(new Intent(this,ObserverService.class).putExtra("scripted_preview",true));else Toast.makeText(this,"Grant overlay permission first",0).show();});l.addView(preview);TextView hint=new TextView(this);hint.setText("Stop the current overlay before switching modes.");l.addView(hint);Button x=new Button(this);x.setText("Stop overlay");x.setOnClickListener(v->stopService(new Intent(this,ObserverService.class)));l.addView(x);setContentView(l);}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=55||result!=RESULT_OK||data==null||data.getData()==null)return;try(InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream buf=new ByteArrayOutputStream()){if(in==null)throw new IOException("No stream");byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(buf.size()+n>1500000)throw new IOException("File too large");buf.write(b,0,n);}byte[] bytes=buf.toByteArray();new org.json.JSONObject(new String(bytes,java.nio.charset.StandardCharsets.UTF_8));AtomicFile f=new AtomicFile(new File(getFilesDir(),"session.json"));FileOutputStream out=null;try{out=f.startWrite();out.write(bytes);f.finishWrite(out);}catch(Exception e){if(out!=null)f.failWrite(out);throw e;}stopService(new Intent(this,ObserverService.class));Toast.makeText(this,"Imported. Start overlay to validate and replay.",1).show();}catch(Exception e){Toast.makeText(this,"Import failed",1).show();}}
}
