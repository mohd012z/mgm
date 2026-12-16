package com.msa.mgmobserve;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import org.json.*;import java.util.*;import java.text.*;
final class RollStore extends SQLiteOpenHelper {
 RollStore(Context c){super(c,"observations.db",null,5);}public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE records(id TEXT PRIMARY KEY,payload TEXT NOT NULL,pending INTEGER NOT NULL DEFAULT 1)");createLandings(d);createSimulationOutbox(d);createHudOutbox(d);createCorrections(d);}private void createLandings(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS landings(roll_id TEXT PRIMARY KEY,tile TEXT NOT NULL,source TEXT NOT NULL CHECK(source=\'user_confirmed\'))");}public void onUpgrade(SQLiteDatabase d,int old,int next){
  if(next!=5||old<1||old>4)throw new IllegalStateException("Unsupported schema change");
  if(old==1)createLandings(d);
  if(old<=2)createSimulationOutbox(d);
  if(old<=3)createHudOutbox(d);
  createCorrections(d);
 }
 private void createCorrections(SQLiteDatabase d){
  d.execSQL("CREATE TABLE IF NOT EXISTS roll_corrections(roll_id TEXT PRIMARY KEY NOT NULL REFERENCES records(id),left_face INTEGER NOT NULL CHECK(left_face BETWEEN 1 AND 6),right_face INTEGER NOT NULL CHECK(right_face BETWEEN 1 AND 6),tile_index INTEGER NOT NULL CHECK(tile_index BETWEEN 0 AND 39))");
 }
 private void putCorrection(SQLiteDatabase d,String id,int a,int b,int tile){
  ContentValues v=new ContentValues();v.put("roll_id",id);v.put("left_face",a);v.put("right_face",b);v.put("tile_index",tile);
  if(d.insertWithOnConflict("roll_corrections",null,v,SQLiteDatabase.CONFLICT_REPLACE)<0)throw new IllegalStateException("Correction write failed");
 }
 static final class Review {
  final String id;final int a,b,tile;
  Review(String id,int a,int b,int tile){this.id=id;this.a=a;this.b=b;this.tile=tile;}
 }
 // Recheck a historic comparison against the still-current observed faces.
 synchronized boolean matchesObservedPair(String id,int multiplier,int a,int b){
  String q="SELECT r.payload,o.left_face,o.right_face FROM records r LEFT JOIN roll_corrections o ON o.roll_id=r.id WHERE r.id=?";
  if(id==null)return false;
  try(Cursor c=getReadableDatabase().rawQuery(q,new String[]{id})){
   if(!c.moveToFirst())return false;
   JSONObject row=new JSONObject(c.getString(0));
   return "screen_observation".equals(row.optString("source"))&&id.equals(row.optString("id"))&&
    row.optInt("multiplier",-1)==multiplier&&
    (c.isNull(1)?row.optInt("d1",-1):c.getInt(1))==a&&
    (c.isNull(2)?row.optInt("d2",-1):c.getInt(2))==b;
  }catch(RuntimeException|JSONException e){return false;}
 }
 synchronized Review latestForMultiplier(int multiplier){
  try(Cursor c=getReadableDatabase().rawQuery("SELECT r.id,r.payload,o.left_face,o.right_face,o.tile_index FROM records r LEFT JOIN roll_corrections o ON o.roll_id=r.id ORDER BY r.rowid DESC LIMIT 500",null)){
   while(c.moveToNext())try{
    JSONObject x=new JSONObject(c.getString(1));
    if(!"screen_observation".equals(x.getString("source"))||x.isNull("multiplier")||x.getInt("multiplier")!=multiplier)continue;
    return new Review(c.getString(0),c.isNull(2)?x.getInt("d1"):c.getInt(2),c.isNull(3)?x.getInt("d2"):c.getInt(3),c.isNull(4)?-1:c.getInt(4));
   }catch(JSONException ignored){}
  }return null;
 }
 // Persist an independently checked visual landing on the same local record.
 synchronized boolean confirmObservedTile(String id,int a,int b,int tile){
  if(id==null||a<1||a>6||b<1||b>6||tile<0||tile>=40)return false;
  final LiveDiceLabel last=latestVisible();
  if(last==null||!id.equals(last.id)||last.a!=a||last.b!=b)return false;
  ContentValues v=new ContentValues();v.put("roll_id",id);v.put("left_face",a);v.put("right_face",b);v.put("tile_index",tile);
  return getWritableDatabase().insertWithOnConflict("roll_corrections",null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1;
 }
 synchronized void correctLatest(String id,int multiplier,int a,int b,int tile)throws Exception{
  if(id==null||!Recognition.validMultiplier(multiplier)||a<1||a>6||b<1||b>6||tile<0||tile>=40)throw new IllegalArgumentException("Invalid correction");
  Review newest=latestForMultiplier(multiplier);
  if(newest==null||!id.equals(newest.id))throw new IllegalStateException("A newer roll exists");
  SQLiteDatabase d=getWritableDatabase();d.beginTransaction();
  try(Cursor c=d.rawQuery("SELECT payload,pending FROM records WHERE id=?",new String[]{id})){
   if(!c.moveToFirst())throw new IllegalStateException("Roll unavailable");
   putCorrection(d,id,a,b,tile);
   if(c.getInt(1)==1){
    JSONObject data=new JSONObject(c.getString(0));data.put("d1",a).put("d2",b).put("total",a+b);
    ContentValues update=new ContentValues();update.put("payload",data.toString());
    d.update("records",update,"id=? AND pending=1",new String[]{id});
   }
   d.setTransactionSuccessful();
  }finally{d.endTransaction();}
 }

 synchronized void add(String session,int seq,int a,int b,Integer m)throws Exception{add(session,seq,a,b,m,false);}
 synchronized void add(String session,int seq,int a,int b,Integer m,boolean auto)throws Exception{add(session,seq,a,b,m,auto,null);}
 synchronized void add(String session,int seq,int a,int b,Integer m,boolean auto,Integer tile)throws Exception{if(tile!=null&&(tile<0||tile>=40))throw new IllegalArgumentException("Invalid tile");if(auto&&m==null)throw new IllegalArgumentException("Auto requires multiplier");if(session==null||!session.matches("[a-zA-Z0-9_-]{1,60}")||seq<1||a<1||a>6||b<1||b>6||m!=null&&!Recognition.validMultiplier(m))throw new IllegalArgumentException("Invalid observation");String id=session+"-"+seq;SimpleDateFormat f=new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",Locale.US);f.setTimeZone(TimeZone.getTimeZone("UTC"));JSONObject r=new JSONObject().put("id",id).put("session",session).put("seq",seq).put("source","screen_observation").put("d1",a).put("d2",b).put("total",a+b).put("multiplier",m==null?JSONObject.NULL:m).put("confidence",JSONObject.NULL).put("time",f.format(new Date()));ContentValues v=new ContentValues();v.put("id",id);v.put("payload",r.toString());SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{d.insertOrThrow("records",null,v);if(tile!=null)putCorrection(d,id,a,b,tile);if(auto){ContentValues q=new ContentValues();q.put("event_id",id);d.insertOrThrow("simulation_outbox",null,q);}d.setTransactionSuccessful();}finally{d.endTransaction();}}
 private void createSimulationOutbox(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS simulation_outbox(event_id TEXT PRIMARY KEY NOT NULL REFERENCES records(id))");}
 private void createHudOutbox(SQLiteDatabase d){d.execSQL("CREATE TABLE IF NOT EXISTS simulation_hud_outbox(event_id TEXT PRIMARY KEY NOT NULL CHECK(event_id LIKE 'hud_%'))");}
 synchronized boolean addHudTrigger(String id){if(id==null||!id.matches("hud_[A-Za-z0-9_-]{1,75}"))throw new IllegalArgumentException("Invalid HUD identity");ContentValues v=new ContentValues();v.put("event_id",id);return getWritableDatabase().insertWithOnConflict("simulation_hud_outbox",null,v,SQLiteDatabase.CONFLICT_IGNORE)!=-1;}
 synchronized List<String> pendingSimulationIds(int limit){if(limit<1||limit>16)throw new IllegalArgumentException("Invalid limit");List<String> out=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT event_id FROM (SELECT event_id,0 AS kind,rowid AS ord FROM simulation_outbox UNION ALL SELECT event_id,1 AS kind,rowid AS ord FROM simulation_hud_outbox) ORDER BY kind,ord LIMIT "+limit,null)){while(c.moveToNext())out.add(c.getString(0));}return out;}
 synchronized long pendingSimulationCount(){return android.database.DatabaseUtils.longForQuery(getReadableDatabase(),"SELECT (SELECT COUNT(*) FROM simulation_outbox)+(SELECT COUNT(*) FROM simulation_hud_outbox)",null);}
 synchronized void ackSimulation(String id){getWritableDatabase().delete(id.startsWith("hud_")?"simulation_hud_outbox":"simulation_outbox","event_id=?",new String[]{id});}
 synchronized LiveDiceLabel latestVisible(){try(Cursor c=getReadableDatabase().rawQuery("SELECT r.id,r.payload,o.left_face,o.right_face FROM records r LEFT JOIN roll_corrections o ON o.roll_id=r.id ORDER BY r.rowid DESC LIMIT 1",null)){if(!c.moveToFirst())return null;try{JSONObject x=new JSONObject(c.getString(1));if(!"screen_observation".equals(x.getString("source"))||!c.getString(0).equals(x.getString("id"))||x.isNull("multiplier")||x.getInt("total")!=x.getInt("d1")+x.getInt("d2"))return null;return new LiveDiceLabel(c.getString(0),c.isNull(2)?x.getInt("d1"):c.getInt(2),c.isNull(3)?x.getInt("d2"):c.getInt(3),x.getInt("multiplier"));}catch(Exception e){return null;}}}
 synchronized RollMatchCache cacheMatchesBefore(String currentId){
  RollMatchCache cache=new RollMatchCache();
  if(currentId==null)return cache;
  String query="SELECT r.payload,o.left_face,o.right_face,o.tile_index FROM records r INNER JOIN roll_corrections o ON o.roll_id=r.id WHERE r.rowid < (SELECT rowid FROM records WHERE id=?) ORDER BY r.rowid DESC LIMIT "+RollMatchCache.LIMIT;
  try(Cursor c=getReadableDatabase().rawQuery(query,new String[]{currentId})){
   while(c.moveToNext())try{
    JSONObject r=new JSONObject(c.getString(0));
    if("screen_observation".equals(r.optString("source"))&&!r.isNull("multiplier"))
     cache.addConfirmed(c.getInt(1),c.getInt(2),r.getInt("multiplier"),c.getInt(3));
   }catch(JSONException ignored){}
  }
  return cache;
 }
 synchronized int confirmedTileIndex(String id){
  if(id==null)return -1;
  try(Cursor c=getReadableDatabase().rawQuery("SELECT tile_index FROM roll_corrections WHERE roll_id=?",new String[]{id})){
   return c.moveToFirst()?c.getInt(0):-1;
  }
 }
 synchronized String latestRollId(){try(Cursor c=getReadableDatabase().rawQuery("SELECT id FROM records ORDER BY rowid DESC LIMIT 1",null)){return c.moveToFirst()?c.getString(0):null;}}
 synchronized String landing(String id){if(id==null)return null;try(Cursor c=getReadableDatabase().rawQuery("SELECT tile FROM landings WHERE roll_id=?",new String[]{id})){return c.moveToFirst()?c.getString(0):null;}}
 synchronized void markLanding(String id,String tile){if(id==null||!LandingTile.valid(tile))throw new IllegalArgumentException("Invalid tile");SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{if(android.database.DatabaseUtils.longForQuery(db,"SELECT COUNT(*) FROM records WHERE id=?",new String[]{id})!=1)throw new IllegalArgumentException("Unknown roll");ContentValues v=new ContentValues();v.put("roll_id",id);v.put("tile",tile);v.put("source","user_confirmed");if(db.insertWithOnConflict("landings",null,v,SQLiteDatabase.CONFLICT_REPLACE)<0)throw new IllegalStateException("Landing write failed");db.setTransactionSuccessful();}finally{db.endTransaction();}}
 synchronized void releaseThreshold(){SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{long n=android.database.DatabaseUtils.longForQuery(d,"SELECT COUNT(*) FROM records WHERE pending=1",null);if(n>=10000)d.execSQL("UPDATE records SET pending=2 WHERE rowid IN (SELECT rowid FROM records WHERE pending=1 ORDER BY rowid LIMIT 10000)");d.setTransactionSuccessful();}finally{d.endTransaction();}}
 synchronized RollGrid recentGrid(){RollGrid grid=new RollGrid();ArrayList<RollGrid.Entry> latest=new ArrayList<>();try(Cursor c=getReadableDatabase().rawQuery("SELECT r.payload,o.left_face,o.right_face FROM records r LEFT JOIN roll_corrections o ON o.roll_id=r.id ORDER BY r.rowid DESC LIMIT 500",null)){while(c.moveToNext()){try{JSONObject r=new JSONObject(c.getString(0));if(!"screen_observation".equals(r.optString("source"))||r.isNull("multiplier"))continue;int a=r.getInt("d1"),b=r.getInt("d2");if(r.getInt("total")!=a+b)continue;latest.add(new RollGrid.Entry(c.isNull(1)?a:c.getInt(1),c.isNull(2)?b:c.getInt(2),r.getInt("multiplier")));}catch(Exception ignored){}}}Collections.reverse(latest);for(RollGrid.Entry e:latest)grid.add(e);return grid;}
 synchronized long[] counts(){long[] n=new long[3];try(Cursor c=getReadableDatabase().rawQuery("SELECT pending,COUNT(*) FROM records GROUP BY pending",null)){while(c.moveToNext()){int k=c.getInt(0);if(k>=0&&k<3)n[k]=c.getLong(1);}}return n;}
 synchronized long waiting(){return android.database.DatabaseUtils.longForQuery(getReadableDatabase(),"SELECT COUNT(*) FROM records WHERE pending=1",null);}
 synchronized long ready(){return android.database.DatabaseUtils.longForQuery(getReadableDatabase(),"SELECT COUNT(*) FROM records WHERE pending=2",null);}
 synchronized JSONArray batch()throws Exception{JSONArray a=new JSONArray();try(Cursor c=getReadableDatabase().rawQuery("SELECT payload FROM records WHERE pending=2 ORDER BY rowid LIMIT 20",null)){while(c.moveToNext())a.put(new JSONObject(c.getString(0)));}return a;}
 synchronized void ack(JSONArray a,Set<String> sent)throws Exception{SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{ContentValues v=new ContentValues();v.put("pending",0);for(int i=0;i<a.length();i++){String id=a.getString(i);if(sent.contains(id))db.update("records",v,"id=?",new String[]{id});}db.setTransactionSuccessful();}finally{db.endTransaction();}}
}
