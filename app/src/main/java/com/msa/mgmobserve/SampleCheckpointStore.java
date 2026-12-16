package com.msa.mgmobserve;
import android.content.Context;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
/** Own fixed-sample database. Never writes to the observation or synthetic lab journal. */
final class SampleCheckpointStore extends SQLiteOpenHelper {
 private static final int SIZE=8;
 private final int initial;
 SampleCheckpointStore(Context c,int legacy){super(c,"sample_replay_v1.db",null,1);initial=Math.max(0,Math.min(SIZE,legacy));}
 @Override public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE checkpoint(id INTEGER PRIMARY KEY CHECK(id=1),revision INTEGER NOT NULL CHECK(revision>=0),cursor INTEGER NOT NULL CHECK(cursor BETWEEN 0 AND 8))");
  db.execSQL("INSERT INTO checkpoint(id,revision,cursor) VALUES(1,0,?)",new Object[]{initial});
 }
 @Override public void onUpgrade(SQLiteDatabase db,int old,int next){throw new IllegalStateException("Unsupported sample migration");}
 private SampleReplayGuard.Checkpoint read(SQLiteDatabase db){try(Cursor c=db.rawQuery("SELECT revision,cursor FROM checkpoint WHERE id=1",null)){if(!c.moveToFirst())throw new IllegalStateException("Missing checkpoint");return new SampleReplayGuard.Checkpoint(c.getLong(0),c.getInt(1),SIZE);}}
 synchronized SampleReplayGuard.Checkpoint current(){return read(getReadableDatabase());}
 synchronized SampleReplayGuard.Checkpoint change(SampleReplayGuard.Checkpoint expected,boolean reset){
  SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{
   SampleReplayGuard.Checkpoint actual=read(db);
   SampleReplayGuard.Checkpoint result=SampleReplayGuard.change(expected,actual,SIZE,reset,n->{ContentValues v=new ContentValues();v.put("revision",n.revision);v.put("cursor",n.cursor);return db.update("checkpoint",v,"id=1 AND revision=? AND cursor=?",new String[]{Long.toString(actual.revision),Integer.toString(actual.cursor)})==1;});
   db.setTransactionSuccessful();return result;
  }finally{db.endTransaction();}
 }
}
