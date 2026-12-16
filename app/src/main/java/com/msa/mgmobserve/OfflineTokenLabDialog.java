package com.msa.mgmobserve;

import android.app.Activity;
import android.app.AlertDialog;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

/** Display for the lab only; observers and previous saved results are not touched. */
final class OfflineTokenLabDialog {
    private static final long REPLAY_SEED=193L;
    private final Activity activity;
    private OfflineTokenLab lab=new OfflineTokenLab(REPLAY_SEED,0);
    private final TextView[] cells=new TextView[40];
    private TextView current,next,result;
    private Switch hr;
    private Spinner multipliers;
    private Button apply;
    private int[] levels;
    private OfflineTokenLab.Prepared prepared;
    private AlertDialog dialog;
    OfflineTokenLabDialog(Activity activity){this.activity=activity;}
    private int dp(int n){return Math.round(n*activity.getResources().getDisplayMetrics().density);}
    private TextView text(String value){
        TextView t=new TextView(activity);t.setText(value);t.setPadding(0,dp(4),0,dp(4));return t;
    }
    void show(){
        ScrollView scroll=new ScrollView(activity);
        LinearLayout body=new LinearLayout(activity);body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(16),dp(4),dp(16),dp(8));scroll.addView(body);
        body.addView(text("Papan maya · bukan keputusan permainan live"));
        current=text("");body.addView(current);
        for(int r=0;r<5;r++){
            LinearLayout row=new LinearLayout(activity);
            body.addView(row,new LinearLayout.LayoutParams(-1,-2));
            for(int c=0;c<8;c++){
                int i=r*8+c;
                TextView cell=text(String.valueOf(i));cell.setGravity(Gravity.CENTER);cell.setTextSize(12);
                LinearLayout.LayoutParams spacing=new LinearLayout.LayoutParams(0,dp(34),1);
                spacing.setMargins(dp(1),dp(1),dp(1),dp(1));row.addView(cell,spacing);cells[i]=cell;
            }
        }
        hr=new Switch(activity);hr.setText("High Roller (maya)");body.addView(hr);
        multipliers=new Spinner(activity);multipliers.setContentDescription("Multiplier maya");body.addView(multipliers);
        next=text("");body.addView(next);
        result=text("");body.addView(result);
        apply=new Button(activity);apply.setAllCaps(false);apply.setText("Sahkan satu balingan maya");body.addView(apply);
        Button reset=new Button(activity);reset.setAllCaps(false);reset.setText("Ulang urutan");body.addView(reset);
        refreshLevels();
        multipliers.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View v,int i,long id){render();}
            public void onNothingSelected(AdapterView<?> p){prepared=null;apply.setEnabled(false);}
        });
        hr.setOnCheckedChangeListener((b,on)->{refreshLevels();render();});
        apply.setOnClickListener(v->{
            if(!lab.commit(prepared))return;
            result.setText("Mendarat: "+label(lab.tile())+" · Balingan "+lab.rolls()+" · Kos maya "+lab.virtualSpend());
            render();
            apply.setEnabled(false);
            apply.postDelayed(()->{if(dialog!=null&&dialog.isShowing())render();},320);
        });
        reset.setOnClickListener(v->{lab=new OfflineTokenLab(REPLAY_SEED,0);result.setText("");render();});
        Button verify=new Button(activity);verify.setAllCaps(false);verify.setText("Uji replay");
        body.addView(verify);
        TextView report=text("");report.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);body.addView(report);
        verify.setOnClickListener(v->{verify.setEnabled(false);report.setText("Menguji papan maya…");
            new Thread(()->{String summary=OfflineReplayCheck.run(REPLAY_SEED).summary();
                activity.runOnUiThread(()->{if(dialog!=null&&dialog.isShowing()){report.setText(summary);verify.setEnabled(true);}});
            },"mgo-offline-replay").start();
        });
        dialog=new AlertDialog.Builder(activity).setTitle("Makmal Token Offline").setView(scroll).setPositiveButton("Tutup",null).create();
        dialog.show();render();
    }
    private void refreshLevels(){
        levels=VisibleHighRoller.panelLevels(hr.isChecked());
        String[] values=new String[levels.length];for(int i=0;i<levels.length;i++)values[i]="×"+levels[i];
        ArrayAdapter<String> adapter=new ArrayAdapter<>(activity,android.R.layout.simple_spinner_item,values);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        multipliers.setAdapter(adapter);
    }
    private static String label(int i){return "#"+i+" "+LandingTile.referenceName40(i);}
    private void render(){
        final int tile=lab.tile();
        current.setText("Token: "+label(tile));
        current.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);
        for(int i=0;i<cells.length;i++){
            boolean here=i==tile;cells[i].setText(here?"● "+i:Integer.toString(i));
            cells[i].setBackgroundColor(here?0xff17614e:0xff304456);
            cells[i].setTextColor(0xffffffff);cells[i].setContentDescription(label(i)+(here?" · token di sini":""));
        }
        int index=multipliers.getSelectedItemPosition();
        if(index<0||index>=levels.length){prepared=null;apply.setEnabled(false);next.setText("Pilih multiplier");return;}
        prepared=lab.preview(levels[index],hr.isChecked());
        next.setText("Seterusnya: "+prepared.a+" × "+prepared.b+" → "+label(prepared.destination)
            +(prepared.fixture?"\nUrutan ujian tetap":"\nSeed simulasi: "+REPLAY_SEED));
        apply.setEnabled(true);
    }
}
