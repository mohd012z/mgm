package com.msa.mgmobserve;
import android.content.*;import android.content.pm.*;import android.os.Build;import org.json.JSONObject;import java.net.*;import java.io.*;import java.nio.charset.StandardCharsets;import java.util.*;
/** Only fixed compatibility codes; no raw OCR, screenshots or game data. */
final class CompatibilityDoctor {
 static final int VERSION=124;private final SharedPreferences prefs;private final long gameVersion;private long unknownSince=-1;private boolean flagged;
 CompatibilityDoctor(Context c){prefs=c.getSharedPreferences("mgm_compat",0);gameVersion=version(c);enqueue("VERSION_CHECK");}
 static long version(Context c){try{PackageInfo p=c.getPackageManager().getPackageInfo(MainActivity.TARGET,0);return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}catch(PackageManager.NameNotFoundException e){return 0;}}
 void observe(long now,boolean known){if(known){if(flagged)enqueue("SCREEN_RECOVERED");unknownSince=-1;flagged=false;}else if(unknownSince<0)unknownSince=now;else if(!flagged&&now-unknownSince>=30000){enqueue("SCREEN_UNRECOGNIZED");flagged=true;}}
 private synchronized Set<String> pending(){return new HashSet<>(prefs.getStringSet("pending",Collections.emptySet()));}
 private synchronized void enqueue(String code){String key=gameVersion+":"+code;Set<String> q=pending();if(q.size()>=32&&!q.contains(key))return;q.add(key);prefs.edit().putStringSet("pending",q).apply();}
 private synchronized void ack(String key){Set<String> q=pending();q.remove(key);prefs.edit().putStringSet("pending",q).apply();}
 void flush(String token)throws Exception{if(token==null||token.length()<32)return;Set<String> q=pending();if(q.isEmpty())return;String key=q.iterator().next();String[] parts=key.split(":",2);JSONObject j=new JSONObject().put("game_version",Long.parseLong(parts[0])).put("observer_version",VERSION).put("code",parts[1]);
 HttpURLConnection c=(HttpURLConnection)new URL("https://mgm-rolls-staging.ifxhelper.workers.dev/api/compatibility").openConnection();try{c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(5000);c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+token);try(OutputStream out=c.getOutputStream()){out.write(j.toString().getBytes(StandardCharsets.UTF_8));}if(c.getResponseCode()==200)ack(key);}finally{c.disconnect();}}
}
