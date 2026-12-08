package com.msa.mgmobserve;
import android.content.Context;import java.util.*;
final class PreparedRollStore implements AutoCloseable{
 static boolean enabled,failSave,failCommit;static int selected=1;static long epoch;
 static PreparedRolls.State state=PreparedRolls.initial(17);
 static final Map<String,PreparedRolls.State> receipts=new HashMap<>();
 PreparedRollStore(Context c){}
 static int mode(Context c){return enabled?selected:0;}
 static long modeStamp(Context c){return epoch*4+mode(c);}
 static boolean auto(Context c){return mode(c)!=0;}
 static boolean auto(Context c,boolean value){return setMode(c,value?1:0);}
 static boolean setMode(Context c,int m){if(failSave)return false;if(mode(c)!=m)epoch++;enabled=m!=0;selected=m;return true;}
 PreparedRolls.State current(){return state;}
 PreparedRolls.State linked(String id){return receipts.get(id);}
 PreparedRolls.State manual(long expected){return state=PreparedRolls.commit(state,expected);}
 PreparedRolls.State observed(String id){if(failCommit)throw new IllegalStateException("commit failed");if(!receipts.containsKey(id)){PreparedRolls.State old=state;state=PreparedRolls.commit(old,old.revision);receipts.put(id,old);}return state;}
 public void close(){}
}
