package com.msa.mgmobserve;
import android.app.Activity;
import android.app.AlertDialog;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

final class PanelFixtureDialog197 {
 static void show(Activity a){
  LinearLayout box=new LinearLayout(a);
  box.setOrientation(LinearLayout.VERTICAL);
  int p=Math.round(16*a.getResources().getDisplayMetrics().density);
  box.setPadding(p,p,p,p);
  TextView status=new TextView(a);
  status.setText("Data ujian sahaja. Tak masuk rekod permainan.");
  box.addView(status);
  TextView card=new TextView(a);
  card.setTextSize(12);card.setGravity(Gravity.CENTER);
  card.setTextColor(0xfff7e5b3);card.setBackgroundColor(OverlayPalette.card(0,true));
  card.setPadding(p,p,p,p);box.addView(card);
  card.setText("Belum ada keputusan ujian");
  PanelFixture197 test=new PanelFixture197();
  String[] expect={"×1\n2 × 5\n#7 Chance\nLalu: HIT","×1\n5 × 2\n#14 Virginia Avenue\nLalu: MISS"};
  Button next=new Button(a);next.setAllCaps(false);next.setText("Jalankan 3 langkah");box.addView(next);
  next.setOnClickListener(v->{
   PanelFixture197 run=test.count()==0?test:new PanelFixture197();
   boolean ok=true;
   for(int i=0;i<expect.length;i++){
    ok=run.commit(i+1)&&ok;
    String shown=run.card();
    if(shown==null){ok=false;break;}
    card.setText(MultiplierCardStyle.apply(shown));
    ok=expect[i].contentEquals(card.getText())&&ok;
   }
   ok=!run.commit(2)&&run.count()==2&&expect[1].contentEquals(card.getText())&&ok;
   status.setText(ok?"LULUS: 2 kad sepadan, 1 balingan pendua ditolak.":"GAGAL: Kandungan kad atau komit tak sepadan.");
  });
  new AlertDialog.Builder(a).setTitle("Uji kad panel · Offline").setView(box).setPositiveButton("Tutup",null).show();
 }
}
