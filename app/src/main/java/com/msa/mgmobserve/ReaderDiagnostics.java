package com.msa.mgmobserve;

import android.content.Context;
import android.content.SharedPreferences;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Objects;
import org.json.JSONArray;
import org.json.JSONObject;

/** Bounded local, structured diagnostic trace. It has no frame, text, player ID or game secret. */
final class ReaderDiagnostics {
    static final int MAX_ROWS=48;
    static final String ENDPOINT="https://mgm-rolls-staging.ifxhelper.workers.dev/api/reader-trace";
    private final SharedPreferences local,audit;
    private final long gameVersion;
    private final int appVersion;
    private String previous="";
    private long lastWrite=-1;
    ReaderDiagnostics(Context c,long gameVersion,int appVersion){
        local=c.getSharedPreferences("mgm_reader_trace",Context.MODE_PRIVATE);
        audit=c.getSharedPreferences("mgm_sim_audit",Context.MODE_PRIVATE);
        this.gameVersion=Math.max(0,gameVersion);
        this.appVersion=appVersion;
    }
    synchronized JSONArray read(){
        try{return new JSONArray(local.getString("rows","[]"));}catch(Exception e){return new JSONArray();}
    }
    synchronized void capture(String kind,String mode,Integer balance,Integer multiplier,int a,int b,int w,int h,long now){
        capture(kind,mode,balance,multiplier,a,b,w,h,now,-1);
    }
    synchronized void capture(String kind,String mode,Integer balance,Integer multiplier,int a,int b,int w,int h,long now,int tile){
        String stamp=kind+"|"+mode+"|"+balance+"|"+multiplier+"|"+a+"|"+b+"|"+tile;
        if(stamp.equals(previous)&&now-lastWrite<2000)return;
        if(lastWrite>=0&&now-lastWrite<180&&!"confirmed".equals(kind)&&!"manual".equals(kind)&&!kind.endsWith("_committed"))return;
        try{
            JSONArray old=read(),fresh=new JSONArray();
            for(int i=Math.max(0,old.length()-MAX_ROWS+1);i<old.length();i++)fresh.put(old.getJSONObject(i));
            JSONObject row=new JSONObject().put("at",System.currentTimeMillis()).put("kind",kind).put("mode",mode)
                    .put("n",balance==null?-1:balance).put("m",multiplier==null?0:multiplier)
                    .put("a",a).put("b",b).put("w",w).put("h",h);
            if(kind.startsWith("tile_")||(kind.equals("dice_committed")||kind.equals("dice_unread_skipped")))row.put("local_only",true);
            if(tile>=0&&tile<40)row.put("tile",tile);
            fresh.put(row);local.edit().putString("rows",fresh.toString()).apply();
            lastWrite=now;previous=stamp;
        }catch(Exception ignored){}
    }
    String summary(){
        JSONArray data=read();StringBuilder out=new StringBuilder("Log setempat: ").append(data.length()).append(" catatan.");
        for(int i=Math.max(0,data.length()-12);i<data.length();i++){
            JSONObject row=data.optJSONObject(i);if(row==null)continue;
            out.append('\n').append(row.optString("kind")).append(" · ").append(row.optString("mode"))
                    .append(" · baki ").append(row.optInt("n")).append(" ×").append(row.optInt("m"));
            int a=row.optInt("a"),b=row.optInt("b");
            if(a>=1&&a<=6&&b>=1&&b<=6)out.append(" · dadu ").append(a).append("+").append(b).append("=").append(a+b);
            if(row.has("tile"))out.append(" · petak #").append(row.optInt("tile"));
        }
        return out.toString();
    }
    String encryptedDiceLog(String publicKeyId,byte[] publicSpki)throws Exception{
        JSONArray original=new JSONArray(audit.getString("history","[]")),rows=new JSONArray();
        for(int i=Math.max(0,original.length()-MAX_ROWS);i<original.length();i++){
            JSONObject r=original.optJSONObject(i);
            if(r==null)continue;
            int a=r.optInt("left"),b=r.optInt("right"),shown=r.optInt("shown"),multiplier=r.optInt("multiplier");
            if(!validFace(a)||!validFace(b)||!validFace(shown/10)||!validFace(shown%10)||!Recognition.validMultiplier(multiplier))continue;
            String verdict=shown==a*10+b?"HIT":"MISS";
            rows.put(new JSONObject().put("dice1",a).put("dice2",b).put("multiplier",multiplier).put("verdict",verdict));
        }
        if(rows.length()==0)return null;
        byte[] payload=new JSONObject().put("rows",rows).toString().getBytes(StandardCharsets.UTF_8);
        return DiceLogEnvelope.seal(payload,publicKeyId,publicSpki);
    }
    private static boolean validFace(int value){return value>=1&&value<=6;}
    String sendOnce(String token)throws Exception{
        Objects.requireNonNull(token);
        if(token.length()<32||token.length()>200||token.indexOf('\r')>=0||token.indexOf('\n')>=0)
            return "Token staging tidak sah";
        JSONArray all=read(),rows=new JSONArray();
        for(int i=0;i<all.length();i++){JSONObject row=all.optJSONObject(i);if(row!=null&&!row.optBoolean("local_only"))rows.put(row);}
        if(rows.length()==0)return "Tiada log yang serasi dengan staging";
        byte[] bytes=new JSONObject().put("game_version",gameVersion).put("observer_version",appVersion).put("rows",rows).toString().getBytes(StandardCharsets.UTF_8);
        if(bytes.length>8192)return "Log melebihi had";
        HttpURLConnection request=(HttpURLConnection)new URL(ENDPOINT).openConnection();
        try{
            request.setInstanceFollowRedirects(false);request.setConnectTimeout(5000);request.setReadTimeout(5000);
            request.setRequestMethod("POST");request.setDoOutput(true);request.setFixedLengthStreamingMode(bytes.length);
            request.setRequestProperty("Content-Type","application/json");request.setRequestProperty("Authorization","Bearer "+token);
            try(var out=request.getOutputStream()){out.write(bytes);}
            int status=request.getResponseCode();if(status!=200)return "Log belum dihantar · HTTP "+status;
            ByteArrayOutputStream body=new ByteArrayOutputStream();
            try(InputStream in=request.getInputStream()){
                byte[] buf=new byte[512];int n;
                while((n=in.read(buf))>=0){if(body.size()+n>1024)throw new IllegalStateException("Invalid acknowledgement");body.write(buf,0,n);}
            }
            JSONObject ack=new JSONObject(body.toString("UTF-8"));
            if(ack.optInt("accepted")!=rows.length()||!ack.optString("id").matches("[0-9a-f]{64}"))
                return "Penerimaan log belum disahkan";
            return "Staging terima "+rows.length()+" catatan log";
        }finally{request.disconnect();}
    }
}
