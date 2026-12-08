package com.msa.mgmobserve;
import android.content.Context;import java.util.*;
final class PreparedRollStore implements AutoCloseable{
 static boolean enabled,failSave,failCommit;
 static PreparedRolls.State state=PreparedRolls.initial(17);
 static final Map<String,PreparedRolls.State> receipts=new HashMap<>();
 PreparedRollStore(Context c){}
 static boolean auto(Context c){return enabled;}
 static boolean auto(Context c,boolean value){if(failSave)return false;enabled=value;return true;}
 PreparedRolls.State current(){return state;}
 PreparedRolls.State linked(String id){return receipts.get(id);}
 PreparedRolls.State manual(long expected){return state=PreparedRolls.commit(state,expected);}
 PreparedRolls.State observed(String id){if(failCommit)throw new IllegalStateException("commit failed");if(!receipts.containsKey(id)){PreparedRolls.State old=state;state=PreparedRolls.commit(old,old.revision);receipts.put(id,old);}return state;}
 public void close(){}
}
