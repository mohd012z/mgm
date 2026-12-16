package com.msa.offlineqa;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.MediaController;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.VideoView;
import org.json.JSONArray;
import org.json.JSONObject;

/** User-selected local video and manual retrospective annotations only. */
public final class ReviewActivity extends Activity {
    private static final int PICK=42;
    private VideoView video;
    private EditText observed,truth;
    private TextView status, summary, history;
    private Button save;
    private Uri source;
    private boolean ready;
    private ReviewLedger ledger=new ReviewLedger();
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private TextView label(LinearLayout page,String value){TextView t=new TextView(this);t.setText(value);t.setTextSize(15);page.addView(t);return t;}
    @Override public void onCreate(Bundle state){
        super.onCreate(state);
        LinearLayout page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setPadding(dp(12),dp(12),dp(12),dp(12));
        ScrollView root=new ScrollView(this);root.addView(page);setContentView(root);
        label(page,"SEMAKAN RAKAMAN · OFFLINE").setTextSize(22);
        label(page,"Pilih video, jeda pada sampel, masukkan bacaan dan label sebenar secara manual. Tiada pengesanan live.");
        Button pick=new Button(this);pick.setText("Pilih rakaman tempatan");page.addView(pick);
        pick.setOnClickListener(v->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("video/*");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK);});
        video=new VideoView(this);page.addView(video,new LinearLayout.LayoutParams(-1,dp(250)));
        MediaController controller=new MediaController(this);controller.setAnchorView(video);video.setMediaController(controller);
        status=label(page,"Belum memilih rakaman.");
        observed=new EditText(this);observed.setHint("Bacaan yang dipaparkan (kosong = unknown)");observed.setSingleLine(true);page.addView(observed);
        truth=new EditText(this);truth.setHint("Label sebenar (kosong = belum disahkan)");truth.setSingleLine(true);page.addView(truth);
        save=new Button(this);save.setText("Simpan sampel selepas jeda");save.setEnabled(false);page.addView(save);save.setOnClickListener(v->saveAnnotation());
        summary=label(page,ledger.summary());history=label(page,"");
        if(state!=null&&state.getString("source")!=null)open(Uri.parse(state.getString("source")),state.getInt("position"));
    }
    private void open(Uri selected,int seek){
        source=selected;ready=false;save.setEnabled(false);ledger=new ReviewLedger();
        try{
            JSONArray rows=new JSONArray(getPreferences(MODE_PRIVATE).getString(source.toString(),"[]"));
            for(int i=0;i<rows.length();i++){JSONObject r=rows.getJSONObject(i);ledger.add(r.getLong("ms"),r.getString("observed"),r.getString("truth"));}
        }catch(Exception e){status.setText("Rekod tersimpan tidak dapat dibaca; perubahan dimatikan.");render();return;}
        render();status.setText("Memuatkan rakaman…");
        video.setOnPreparedListener(p->{ready=true;if(seek>0)video.seekTo(seek);video.pause();save.setEnabled(true);status.setText("Jeda video sebelum merekod sampel.");});
        video.setOnErrorListener((p,w,e)->{ready=false;save.setEnabled(false);status.setText("Rakaman tidak dapat dibuka.");return true;});
        video.setVideoURI(source);
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request!=PICK||result!=RESULT_OK||data==null||data.getData()==null)return;
        Uri uri=data.getData();try{getContentResolver().takePersistableUriPermission(uri,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(SecurityException ignored){}
        open(uri,0);
    }
    private void saveAnnotation(){
        if(!ready||source==null)return;
        if(video.isPlaying()){video.pause();status.setText("Video dijeda. Semak label, kemudian tekan simpan sekali lagi.");return;}
        try{
            // Stage the update first so a failed write does not modify the in-memory ledger.
            ReviewLedger next=new ReviewLedger();for(ReviewLedger.Entry e:ledger.snapshot())next.add(e.millis,e.observed,e.truth);
            next.add(video.getCurrentPosition(),observed.getText().toString(),truth.getText().toString());
            JSONArray rows=new JSONArray();for(ReviewLedger.Entry e:next.snapshot()){JSONObject r=new JSONObject();r.put("ms",e.millis);r.put("observed",e.observed);r.put("truth",e.truth);rows.put(r);}
            if(!getPreferences(MODE_PRIVATE).edit().putString(source.toString(),rows.toString()).commit())throw new IllegalStateException("Rekod tidak dapat disimpan");
            ledger=next;status.setText("Sampel disimpan secara tempatan.");observed.setText("");truth.setText("");render();
        }catch(Exception e){status.setText("Gagal menyimpan: "+e.getMessage());}
    }
    private void render(){summary.setText(ledger.summary());StringBuilder b=new StringBuilder();java.util.List<ReviewLedger.Entry> rows=ledger.snapshot();for(int i=rows.size()-1;i>=Math.max(0,rows.size()-10);i--){ReviewLedger.Entry e=rows.get(i);b.append(e.millis).append(" ms · ").append(e.status()).append("\nBacaan: ").append(e.observed.isEmpty()?"—":e.observed).append(" | Sebenar: ").append(e.truth.isEmpty()?"—":e.truth).append("\n\n");}history.setText(b.toString());}
    @Override protected void onPause(){super.onPause();if(video!=null)video.pause();}
    @Override protected void onDestroy(){if(video!=null)video.stopPlayback();super.onDestroy();}
    @Override protected void onSaveInstanceState(Bundle state){if(source!=null){state.putString("source",source.toString());state.putInt("position",video.getCurrentPosition());}super.onSaveInstanceState(state);}
}
