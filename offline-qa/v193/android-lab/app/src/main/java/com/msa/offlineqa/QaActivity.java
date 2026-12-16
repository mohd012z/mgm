package com.msa.offlineqa;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class QaActivity extends Activity {
    private FixturePanel model;
    private TextView preview;
    private Button roll;
    private LinearLayout panel;
    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }
    private TextView label(String text, int size) {
        TextView v = new TextView(this); v.setText(text); v.setTextSize(size); v.setTextColor(Color.WHITE); return v;
    }
    private void refresh() { preview.setText(model.preview()); roll.setEnabled(model.hasNext()); }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        model = new FixturePanel(state == null ? 0 : state.getInt("fixture", 0));
        FrameLayout root = new FrameLayout(this); root.setBackgroundColor(0xff101722);
        LinearLayout page = new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL); page.setPadding(dp(20),dp(24),dp(20),dp(20));
        root.addView(page, new FrameLayout.LayoutParams(-1,-1));
        page.addView(label("MGO · OFFLINE QA",24));
        page.addView(label("Ujian paparan dan semakan rakaman tempatan.",14));
        Button review = new Button(this); review.setText("Semak rakaman offline"); page.addView(review);
        review.setOnClickListener(v -> startActivity(new android.content.Intent(this, ReviewActivity.class)));
        Button toggle = new Button(this); toggle.setText("Papar / sorok panel ujian"); page.addView(toggle);
        panel = new LinearLayout(this); panel.setOrientation(LinearLayout.VERTICAL); panel.setPadding(dp(16),dp(12),dp(16),dp(12));
        GradientDrawable bg = new GradientDrawable(); bg.setColor(0xff27354a); bg.setCornerRadius(dp(14)); panel.setBackground(bg); panel.setElevation(dp(8));
        panel.addView(label("NEXT ROLL · TEST FIXTURE",14)); preview=label("",22); panel.addView(preview);
        roll=new Button(this); roll.setText("Commit fixture"); panel.addView(roll);
        Button reset=new Button(this); reset.setText("Reset ujian"); panel.addView(reset);
        FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM); lp.setMargins(dp(16),0,dp(16),dp(20)); root.addView(panel,lp);
        if(state!=null&&!state.getBoolean("visible",true)) panel.setVisibility(View.GONE);
        toggle.setOnClickListener(v->panel.setVisibility(panel.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE));
        roll.setOnClickListener(v->{model.advance();refresh();}); reset.setOnClickListener(v->{model.reset();refresh();});
        setContentView(root);refresh();
    }
    @Override protected void onSaveInstanceState(Bundle state) { state.putInt("fixture",model.index()); state.putBoolean("visible",panel.getVisibility()==View.VISIBLE); super.onSaveInstanceState(state); }
}
