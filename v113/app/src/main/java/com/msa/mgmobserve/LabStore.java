package com.msa.mgmobserve;
import android.content.*;import android.database.Cursor;import android.database.sqlite.*;import java.security.SecureRandom;
/** Independent synthetic-only persistent ledger. Not part of observation sync. */
final class LabStore extends SQLiteOpenHelper {
 private final SecureRandom random=new SecureRandom();
 LabStore(Context c){super(c,"synthetic_lab.db",null,1);}
 @Override public void onCreate(SQLiteDatabase d){d.execSQL("CREATE TABLE lab(seq INTEGER PRIMARY KEY AUTOINCREMENT,a INTEGER NOT NULL CHECK(a BETWEEN 1 AND 6),b INTEGER NOT NULL CHECK(b BETWEEN 1 AND 6),multiplier INTEGER NOT NULL,created_at INTEGER NOT NULL)");}
 @Override public void onUpgrade(SQLiteDatabase d,int old,int next){throw new IllegalStateException("Unsupported lab migration");}
 static final class Commit {final long seq;final RollGrid.Entry roll;final int position;Commit(long s,RollGrid.Entry r,int p){seq=s;roll=r;position=p;}}
 synchronized Commit next(int mult){RollGrid.Entry r=new RollGrid.Entry(random.nextInt(6)+1,random.nextInt(6)+1,mult);ContentValues v=new ContentValues();v.put("a",r.a);v.put("b",r.b);v.put("multiplier",mult);v.put("created_at",System.currentTimeMillis());SQLiteDatabase db=getWritableDatabase();db.beginTransaction();try{int before=(int)android.database.DatabaseUtils.longForQuery(db,"SELECT COALESCE(SUM(a+b),0)%40 FROM lab",null);int position=LandingTile.advance(before,r.a,r.b,40);long id=db.insertOrThrow("lab",null,v);db.setTransactionSuccessful();return new Commit(id,r,position);}finally{db.endTransaction();}}
 synchronized Commit latest(){try(Cursor c=getReadableDatabase().rawQuery("SELECT seq,a,b,multiplier FROM lab ORDER BY seq DESC LIMIT 1",null)){return c.moveToFirst()?new Commit(c.getLong(0),new RollGrid.Entry(c.getInt(1),c.getInt(2),c.getInt(3)),(int)android.database.DatabaseUtils.longForQuery(getReadableDatabase(),"SELECT COALESCE(SUM(a+b),0)%40 FROM lab",null)):null;}}
 synchronized HistoryDistribution historyDistribution(){HistoryDistribution result=new HistoryDistribution();try(Cursor c=getReadableDatabase().rawQuery("SELECT a,b FROM lab ORDER BY seq",null)){while(c.moveToNext())result.add(c.getInt(0),c.getInt(1),c.getInt(0)+c.getInt(1));}return result;}
 synchronized long[] summary(){try(Cursor c=getReadableDatabase().rawQuery("SELECT COUNT(*),COALESCE(SUM(multiplier),0) FROM lab",null)){if(c.moveToFirst())return new long[]{c.getLong(0),c.getLong(1)};return new long[2];}}
}