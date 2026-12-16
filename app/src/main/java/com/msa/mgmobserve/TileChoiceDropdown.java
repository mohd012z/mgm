package com.msa.mgmobserve;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;

/** Two tile options per row, confined to the existing correction window. */
final class TileChoiceDropdown {
    private final Context context;
    private final Button trigger;
    private final ScrollView choices;
    private int selected;
    private Runnable onChange=()->{};
    private int dp(int n){return Math.round(n*context.getResources().getDisplayMetrics().density);}
    TileChoiceDropdown(Context context,int initial){
        this.context=context;
        selected=initial>=0&&initial<40?initial:-1;
        trigger=button();
        trigger.setMinHeight(dp(44));
        trigger.setMaxLines(2);
        choices=new ScrollView(context);
        choices.setVisibility(View.GONE);
        choices.setFillViewport(true);
        LinearLayout rows=new LinearLayout(context);
        rows.setOrientation(LinearLayout.VERTICAL);
        choices.addView(rows,new ScrollView.LayoutParams(-1,-2));
        Button clear=button();
        clear.setText("— Tanpa petak");
        clear.setOnClickListener(v->choose(-1));
        rows.addView(clear,new LinearLayout.LayoutParams(-1,-2));
        for(int row=0;row<20;row++){
            LinearLayout line=new LinearLayout(context);
            line.setOrientation(LinearLayout.HORIZONTAL);
            rows.addView(line,new LinearLayout.LayoutParams(-1,-2));
            for(int col=0;col<2;col++){
                final int tile=row+col*20;
                Button option=button();
                option.setText(label(tile));
                option.setMinHeight(dp(48));
                option.setOnClickListener(v->choose(tile));
                line.addView(option,new LinearLayout.LayoutParams(0,-2,1));
            }
        }
        updateTrigger();
        trigger.setOnClickListener(v->{
            choices.setVisibility(choices.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);
            updateTrigger();
        });
    }
    private Button button(){
        Button b=new Button(context);
        b.setAllCaps(false);
        b.setTextSize(12);
        b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        b.setPadding(dp(8),dp(4),dp(6),dp(4));
        b.setMinimumWidth(0);
        return b;
    }
    private static String label(int tile){return LandingTile.referenceIcon40(tile)+" #"+tile+" "+LandingTile.referenceName40(tile);}
    private void updateTrigger(){
        boolean expanded=choices.getVisibility()==View.VISIBLE;
        trigger.setText((selected<0?"Pilih petak":label(selected))+(expanded?" ▲":" ▼"));
        trigger.setContentDescription((expanded?"Tutup senarai petak. ":"Buka senarai petak. ")+(selected<0?"Belum dipilih":label(selected)));
    }
    private void choose(int tile){
        selected=tile;
        choices.setVisibility(View.GONE);
        updateTrigger();
        onChange.run();
    }
    Button trigger(){return trigger;}
    ScrollView choices(){return choices;}
    int selected(){return selected;}
    void setOnChange(Runnable listener){onChange=listener;}
}
