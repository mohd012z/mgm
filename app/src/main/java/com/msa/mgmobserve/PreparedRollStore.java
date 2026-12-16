package com.msa.mgmobserve;
import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import java.security.SecureRandom;
/** Own simulation ledger; atomic state and receipt updates. Never enters RollStore or sync. */
final class PreparedRollStore extends SQLiteOpenHelper {
 static final String PREF="mgm_simulation",AUTO="auto_commit",HUD="hud_clock",MODE_EPOCH="mode_epoch";
 PreparedRollStore(Context c){super(c,"prepared_rolls_v1.db",null,2);}
 @Override public void onCreate(SQLiteDatabase d){
  d.execSQL("CREATE TABLE state(id INTEGER PRIMARY KEY CHECK(id=1),seed INTEGER NOT NULL,revision INTEGER NOT NULL CHECK(revision>=0),positions TEXT NOT NULL,streams TEXT)");
  d.execSQL("CREATE TABLE receipts(event_id TEXT PRIMARY KEY,revision INTEGER NOT NULL)");
  d.execSQL("CREATE TABLE history(revision INTEGER PRIMARY KEY,positions TEXT NOT NULL,trigger TEXT NOT NULL CHECK(trigger IN ('manual','observed_trigger')),streams TEXT)");
  PreparedRolls.State s=PreparedRolls.initial(new SecureRandom().nextLong());
  d.execSQL("INSERT INTO state(id,seed,revision,positions) VALUES(1,?,?,?)",new Object[]{s.seed,s.revision,s.encode()});
 }
 @Override public void onUpgrade(SQLiteDatabase d,int old,int next){if(old==1&&next==2){d.execSQL("ALTER TABLE state ADD COLUMN streams TEXT");d.execSQL("ALTER TABLE history ADD COLUMN streams TEXT");return;}throw new IllegalStateException("Unsupported schema");}
 private PreparedRolls.State read(SQLiteDatabase d){try(Cursor c=d.rawQuery("SELECT seed,revision,positions,streams FROM state WHERE id=1",null)){if(!c.moveToFirst())throw new IllegalStateException("State missing");return PreparedRolls.State.decode(c.getLong(0),c.getLong(1),c.getString(2),c.getString(3));}}
 PreparedRolls.State current(){return read(getReadableDatabase());}
 PreparedRolls.State linked(String event){if(event==null)return null;try(Cursor c=getReadableDatabase().rawQuery("SELECT s.seed,h.revision,h.positions,h.streams FROM receipts r JOIN history h ON h.revision=r.revision JOIN state s ON s.id=1 WHERE r.event_id=?",new String[]{event})){return c.moveToFirst()?PreparedRolls.State.decode(c.getLong(0),c.getLong(1),c.getString(2),c.getString(3)):null;}}
 PreparedRolls.State manual(long expected){return advance(expected,null);}
 PreparedRolls.State observed(String id){if(id==null||!id.matches("[A-Za-z0-9_-]{1,80}"))throw new IllegalArgumentException("Invalid observation identity");return advance(-1,id);}
 private PreparedRolls.State advance(long expected,String event){
  SQLiteDatabase d=getWritableDatabase();d.beginTransaction();try{
   PreparedRolls.State current=read(d);
   if(event!=null){try(Cursor c=d.rawQuery("SELECT revision FROM receipts WHERE event_id=?",new String[]{event})){if(c.moveToFirst()){d.setTransactionSuccessful();return current;}}}
   PreparedRolls.State next=PreparedRolls.commit(current,event==null?expected:current.revision);
   ContentValues h=new ContentValues();h.put("revision",current.revision);h.put("positions",current.encode());h.put("streams",current.encodeStreams());h.put("trigger",event==null?"manual":"observed_trigger");d.insertOrThrow("history",null,h);
   if(event!=null){ContentValues v=new ContentValues();v.put("event_id",event);v.put("revision",current.revision);d.insertOrThrow("receipts",null,v);}
   ContentValues v=new ContentValues();v.put("revision",next.revision);v.put("positions",next.encode());v.put("streams",next.encodeStreams());if(d.update("state",v,"id=1 AND revision=?",new String[]{Long.toString(current.revision)})!=1)throw new IllegalStateException("State changed");
   d.execSQL("DELETE FROM history WHERE revision < ?",new Object[]{Math.max(0,next.revision-1000)});
   d.setTransactionSuccessful();return next;
  }finally{d.endTransaction();}
 }
 static int mode(Context c){SharedPreferences p=c.getSharedPreferences(PREF,0);return !p.getBoolean(AUTO,false)?0:p.getBoolean(HUD,false)?2:1;}
 static long modeStamp(Context c){return (c.getSharedPreferences(PREF,0).getLong(MODE_EPOCH,0)<<2)|mode(c);}
 static boolean auto(Context c){return mode(c)!=0;}
 static boolean auto(Context c,boolean value){return setMode(c,value?1:0);}
 static boolean setMode(Context c,int mode){if(mode<0||mode>2)throw new IllegalArgumentException("Invalid mode");SharedPreferences p=c.getSharedPreferences(PREF,0);if(mode(c)==mode)return true;long epoch=p.getLong(MODE_EPOCH,0);if(epoch<0||epoch>=(Long.MAX_VALUE>>>2))throw new IllegalStateException("Mode epoch exhausted");return p.edit().putBoolean(AUTO,mode!=0).putBoolean(HUD,mode==2).putLong(MODE_EPOCH,epoch+1).commit();}
}
