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
 @Override public void onCreate(Bundle b){super.onCreate(b);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(24,24,24,24);TextView t=new TextView(this);t.setText("MGM Replay 6.0\nImport a reviewed completed-session JSON, grant overlay permission and start replay. No live game connection or prediction.");l.addView(t);Button i=new Button(this);i.setText("Import completed session");i.setOnClickListener(v->{Intent x=new Intent(Intent.ACTION_OPEN_DOCUMENT);x.setType("application/json");x.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(x,55);});l.addView(i);Button p=new Button(this);p.setText("Overlay permission");p.setOnClickListener(v->startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,Uri.parse("package:"+getPackageName()))));l.addView(p);Button s=new Button(this);s.setText("Start replay overlay");s.setOnClickListener(v->{if(Settings.canDrawOverlays(this))startForegroundService(new Intent(this,ObserverService.class));else Toast.makeText(this,"Grant overlay permission first",0).show();});l.addView(s);Button x=new Button(this);x.setText("Stop overlay");x.setOnClickListener(v->stopService(new Intent(this,ObserverService.class)));l.addView(x);setContentView(l);}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=55||result!=RESULT_OK||data==null||data.getData()==null)return;try(InputStream in=getContentResolver().openInputStream(data.getData());ByteArrayOutputStream buf=new ByteArrayOutputStream()){if(in==null)throw new IOException("No stream");byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(buf.size()+n>1500000)throw new IOException("File too large");buf.write(b,0,n);}byte[] bytes=buf.toByteArray();new org.json.JSONObject(new String(bytes,java.nio.charset.StandardCharsets.UTF_8));AtomicFile f=new AtomicFile(new File(getFilesDir(),"session.json"));FileOutputStream out=null;try{out=f.startWrite();out.write(bytes);f.finishWrite(out);}catch(Exception e){if(out!=null)f.failWrite(out);throw e;}stopService(new Intent(this,ObserverService.class));Toast.makeText(this,"Imported. Start overlay to validate and replay.",1).show();}catch(Exception e){Toast.makeText(this,"Import failed",1).show();}}
}
