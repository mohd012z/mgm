package com.msa.mgmobserve;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import org.json.*;

/** Local outbox: no credentials, screenshots, session names or board state on disk. */
final class DiceAuditOutbox extends SQLiteOpenHelper {
 private static final String URL_STAGING="https://mgm-rolls-staging.ifxhelper.workers.dev/api/dice-audit";
 private static final int LIMIT=24,MAX=8192;
 private static final String STATUS_SQL="SELECT COUNT(CASE WHEN ack<revision THEN 1 END), COUNT(CASE WHEN ack=revision THEN 1 END) FROM dice_outbox";
 long[] statusCounts(){
  try(Cursor c=getReadableDatabase().rawQuery(STATUS_SQL,null)){
   if(!c.moveToFirst())throw new IllegalStateException("Status unavailable");
   return new long[]{c.getLong(0),c.getLong(1)};
  }
 }
 DiceAuditOutbox(Context c){super(c,"mgo_dice_audit_outbox.db",null,1);}
 @Override public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE dice_outbox(id TEXT PRIMARY KEY NOT NULL, revision INTEGER NOT NULL, ack INTEGER NOT NULL, a INTEGER NOT NULL, b INTEGER NOT NULL, m INTEGER NOT NULL, verdict TEXT NOT NULL)");
 }
 @Override public void onUpgrade(SQLiteDatabase db,int old,int next){throw new IllegalStateException("Unknown outbox version");}
 void put(String rollId,int a,int b,int m,Integer shown,boolean existingOnly){
  if(a<1||a>6||b<1||b>6||!Recognition.validMultiplier(m))return;
  String id=DiceCloudProtocol.id(rollId),status=DiceCloudProtocol.verdict(a,b,shown);
  SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
  try(Cursor c=db.rawQuery("SELECT a,b,m,verdict FROM dice_outbox WHERE id=?",new String[]{id})){
   boolean found=c.moveToFirst();
   if(found){
    if(c.getInt(0)!=a||c.getInt(1)!=b||c.getInt(2)!=m||!status.equals(c.getString(3)))
     db.execSQL("UPDATE dice_outbox SET a=?,b=?,m=?,verdict=?,revision=revision+1 WHERE id=? AND revision<2147483647",new Object[]{a,b,m,status,id});
   }else if(!existingOnly){
    db.execSQL("INSERT INTO dice_outbox(id,revision,ack,a,b,m,verdict) VALUES(?,1,0,?,?,?,?)",new Object[]{id,a,b,m,status});
   }
   db.setTransactionSuccessful();
  }finally{db.endTransaction();}
 }
 static final class Outcome {
  final String label;final long retryMs;
  Outcome(String label,long retryMs){this.label=label;this.retryMs=retryMs;}
 }
 Outcome push(String token)throws Exception{
  Map<String,Integer> sent=new LinkedHashMap<>();JSONArray rows=new JSONArray();
  try(Cursor c=getReadableDatabase().rawQuery("SELECT id,revision,a,b,m,verdict FROM dice_outbox WHERE ack<revision ORDER BY rowid LIMIT "+LIMIT,null)){
   while(c.moveToNext()){
    String id=c.getString(0);int revision=c.getInt(1);
    sent.put(id,revision);
    rows.put(new JSONObject().put("id",id).put("revision",revision).put("dice1",c.getInt(2))
     .put("dice2",c.getInt(3)).put("multiplier",c.getInt(4)).put("verdict",c.getString(5)));
   }
  }
  if(sent.isEmpty())return new Outcome("Log dadu · tiada rekod tertunda",30000);
  if(token==null||token.length()<32||token.length()>200||token.indexOf('\r')>=0||token.indexOf('\n')>=0)
   return new Outcome("Log dadu · sambung semula token",Long.MAX_VALUE);
  byte[] json=new JSONObject().put("rows",rows).toString().getBytes(StandardCharsets.UTF_8);
  if(json.length>MAX)throw new IOException("Log payload too large");
  HttpURLConnection c=(HttpURLConnection)new URL(URL_STAGING).openConnection();
  try{
   c.setInstanceFollowRedirects(false);c.setConnectTimeout(7000);c.setReadTimeout(7000);c.setRequestMethod("POST");
   c.setDoOutput(true);c.setFixedLengthStreamingMode(json.length);
   c.setRequestProperty("Content-Type","application/json");c.setRequestProperty("Authorization","Bearer "+token);
   try(OutputStream out=c.getOutputStream()){out.write(json);}
   int code=c.getResponseCode();
   if(code==401||code==403)return new Outcome("Log dadu · token ditolak; rekod kekal",Long.MAX_VALUE);
   if(code==404||code==405)return new Outcome("Log dadu · laluan staging belum tersedia; rekod kekal",Long.MAX_VALUE);
   if(code==429)return new Outcome("Log dadu · had permintaan; rekod kekal",retryAfterMillis(c.getHeaderField("Retry-After")));
   if(code!=200)return new Outcome("Log dadu · HTTP "+code+"; rekod kekal",code>=500?120000:Long.MAX_VALUE);
   Map<String,Integer> confirmed=new HashMap<>();
   JSONObject body;
   try(InputStream in=c.getInputStream();ByteArrayOutputStream data=new ByteArrayOutputStream()){
    byte[] buf=new byte[1024];
    for(int n;(n=in.read(buf))!=-1;){if(data.size()+n>MAX)throw new IOException("Oversize acknowledgement");data.write(buf,0,n);}
    body=new JSONObject(data.toString("UTF-8"));
   }
   JSONArray ack=body.getJSONArray("accepted");
   if(ack.length()!=sent.size())throw new IOException("Incomplete acknowledgement");
   for(int i=0;i<ack.length();i++){
    JSONObject r=ack.getJSONObject(i);String id=r.getString("id");Object rev=r.opt("revision");
    if(!(rev instanceof Number n)||n.doubleValue()!=n.intValue()||confirmed.put(id,n.intValue())!=null)
     throw new IOException("Invalid acknowledgement");
   }
   if(!DiceCloudProtocol.accepted(sent,confirmed))throw new IOException("Unexpected acknowledgement");
   SQLiteDatabase db=getWritableDatabase();db.beginTransaction();
   try{
    for(var row:confirmed.entrySet())db.execSQL("UPDATE dice_outbox SET ack=? WHERE id=? AND revision=? AND ack<?",
      new Object[]{row.getValue(),row.getKey(),row.getValue(),row.getValue()});
    db.setTransactionSuccessful();
   }finally{db.endTransaction();}
   return new Outcome("Log dadu · "+confirmed.size()+" disahkan oleh staging",30000);
  }finally{c.disconnect();}
 }
 private static long retryAfterMillis(String header){
  if(header!=null)try{return Math.max(120000,Math.multiplyExact(Long.parseLong(header),1000));}catch(ArithmeticException|NumberFormatException ignored){
   java.text.SimpleDateFormat fmt=new java.text.SimpleDateFormat("EEE, dd MMM yyyy HH:mm:ss zzz",Locale.US);
   fmt.setLenient(false);
   try{return Math.max(120000,fmt.parse(header).getTime()-System.currentTimeMillis());}catch(java.text.ParseException invalid){return Long.MAX_VALUE;}
  }
  return 120000;
 }
}
