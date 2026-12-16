package com.msa.mgmobserve;

import java.util.Set;
import java.util.Arrays;
import java.util.HashSet;
import org.json.JSONArray;
import org.json.JSONObject;

/** Explicit copy only; render a bounded allowlist, never export raw preferences. */
final class ReaderLogExport {
    private static final int LIMIT=24;
    private static final Set<String> KINDS=new HashSet<>(Arrays.asList("confirmed","manual","manual_required","waiting_board",
      "hud_incomplete","no_pair","pair_candidate","dice_committed","dice_unread_skipped",
      "tile_committed","tile_rechecked","tile_no_calibration","tile_hud_changed","tile_no_unique_candidate",
      "tile_timeout","tile_view_changed","tile_waiting_stop",
      "tile_optical_anchors","tile_optical_not_unique","tile_optical_wrong_view",
      "tile_optical_stabilizing","tile_optical_confirmed"));
    private static final Set<String> MODES=new HashSet<>(Arrays.asList("UNKNOWN","BOARD","SHUTDOWN","BANK_HEIST","CHANCE",
      "COMMUNITY_CHEST","JAIL","WHEEL","PARTNERS","DIG","PEG_E","RACE","MARVEL_EXPRESS",
      "REWARD","QUICK_WINS","SHOP","LANDMARK_REPAIR","LANDMARK_BUILD","FRIENDS",
      "STICKER_ALBUM","STICKER_PACK","STICKER_BOOM","SESSION_ENDED"));
    private ReaderLogExport(){}
    private static int value(JSONObject r,String field,int min,int max){
        Object raw=r.opt(field);
        if(!(raw instanceof Number n))return -1;
        long v=n.longValue();
        return v>=min&&v<=max&&n.doubleValue()==v?(int)v:-1;
    }
    static String format(JSONArray entries){
        StringBuilder out=new StringBuilder();
        for(int i=Math.max(0,entries.length()-LIMIT);i<entries.length();i++){
            JSONObject row=entries.optJSONObject(i);if(row==null)continue;
            String kind=row.optString("kind");
            if(!KINDS.contains(kind))continue;
            if(out.length()==0)out.append("MGO · Log bacaan setempat");
            String mode=row.optString("mode");
            out.append('\n').append(kind).append(" · ").append(MODES.contains(mode)?mode:"—");
            int balance=value(row,"n",0,100000000);
            int multiplier=value(row,"m",1,1000);
            if(balance>=0)out.append(" · baki ").append(balance);
            if(Recognition.validMultiplier(multiplier))out.append(" · ×").append(multiplier);
            int a=value(row,"a",1,6),b=value(row,"b",1,6),tile=value(row,"tile",0,39);
            if(a>0&&b>0)out.append(" · dadu ").append(a).append(" × ").append(b);
            if(tile>=0)out.append(" · petak #").append(tile);
        }
        return out.toString();
    }
}
