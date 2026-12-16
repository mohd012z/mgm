package com.msa.mgmobserve;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Build;
import android.widget.Toast;
import org.json.JSONArray;
import org.json.JSONObject;
import javax.net.ssl.HttpsURLConnection;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;

final class ObserveUpdates {
 private static final long DAY=86400000;
 private final MainActivity activity;
 private final SharedPreferences prefs;
 private boolean running;
 ObserveUpdates(MainActivity a){activity=a;prefs=a.getSharedPreferences("mgo_update_check",0);}
 void settings(){
  new AlertDialog.Builder(activity).setTitle("Semak kemas kini MGO")
   .setMessage("Semak keluaran stabil MGO di GitHub. Jika ada keluaran yang sepadan, anda boleh buka halaman keluaran. Android masih perlu mengesahkan pemasangan dan tandatangan.")
   .setNegativeButton("Tutup",null).setPositiveButton("Semak sekarang",(d,w)->check(true))
   .setNeutralButton(prefs.getBoolean("enabled",false)?"Matikan auto-semak":"Hidupkan auto-semak",(d,w)->{
    boolean on=!prefs.getBoolean("enabled",false);prefs.edit().putBoolean("enabled",on).apply();
    if(on)check(false);
   }).show();
 }
 void checkOnStart(){if(prefs.getBoolean("enabled",false))check(false);}
 private void check(boolean manual){
  long now=System.currentTimeMillis(),last=prefs.getLong("checked",0);
  if(running||(!manual&&now>=last&&now-last<DAY))return;
  running=true;prefs.edit().putLong("checked",now).apply();
  new Thread(()->{
   long version=-2;
   try{
    var p=activity.getPackageManager().getPackageInfo(activity.getPackageName(),0);
    version=fetch(Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode);
   }catch(Exception ignored){}
   final long found=version;
   activity.runOnUiThread(()->{
    running=false;
    if(activity.isFinishing()||activity.isDestroyed())return;
    if(!manual&&!prefs.getBoolean("enabled",false))return;
    if(found>0)new AlertDialog.Builder(activity).setTitle("MGO V"+found+" tersedia")
     .setMessage("Buka halaman keluaran. APK hanya boleh menggantikan binaan sedia ada jika tandatangan sepadan.")
     .setNegativeButton("Nanti",null).setPositiveButton("Lihat keluaran",(d,w)->{
      try{activity.startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(ObserveReleasePolicy.releasePage(found))));}
      catch(RuntimeException e){Toast.makeText(activity,"Pelayar tidak tersedia",Toast.LENGTH_SHORT).show();}
     }).show();
    else if(manual)Toast.makeText(activity,found==-1?"Tiada keluaran MGO baharu yang sepadan":"Semakan GitHub tidak berjaya",Toast.LENGTH_LONG).show();
   });
  },"mgo-release-check").start();
 }
 private static long fetch(long build)throws Exception{
  HttpsURLConnection c=(HttpsURLConnection)new URL(ObserveReleasePolicy.API).openConnection();
  c.setInstanceFollowRedirects(false);c.setConnectTimeout(4500);c.setReadTimeout(4500);
  c.setRequestProperty("Accept","application/vnd.github+json");
  c.setRequestProperty("User-Agent","MGO-Observer-Release-Check");
  try{
   int status=c.getResponseCode();
   if(status==404)return -1;
   if(status!=200)return -2;
   try(InputStream in=c.getInputStream();ByteArrayOutputStream b=new ByteArrayOutputStream()){
    byte[] buf=new byte[4096];int n;
    while((n=in.read(buf))!=-1){if(b.size()+n>131072)return -2;b.write(buf,0,n);}
    JSONObject r=new JSONObject(b.toString("UTF-8"));
    JSONArray all=r.optJSONArray("assets");
    ArrayList<String> assets=new ArrayList<>();
    if(all!=null)for(int i=0;i<all.length();i++){
     JSONObject asset=all.optJSONObject(i);
     if(asset!=null&&"uploaded".equals(asset.optString("state"))&&asset.optLong("size")>0)assets.add(asset.optString("name"));
    }
    return ObserveReleasePolicy.newer(r.optString("tag_name"),build,r.optBoolean("draft",true),r.optBoolean("prerelease",true),assets);
   }
  }finally{c.disconnect();}
 }
}
