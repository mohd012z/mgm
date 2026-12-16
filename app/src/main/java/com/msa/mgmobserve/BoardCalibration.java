package com.msa.mgmobserve;

import android.content.Context;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;

/** Secure, one-frame manual calibration. The frame is never persisted or uploaded. */
final class BoardCalibration extends LinearLayout {
 private final TreeMap<Integer,double[]> marks=new TreeMap<>();
 private final ImagePicker picker;
 private final TextView hint;
 private final Spinner selector;
 private final Button accept,run;
 private int tile=-1,revision;
 private BoardHomography.Result solved;
 private boolean active=true,tokenMode;
 private double[] token;

 BoardCalibration(Context c,Bitmap frame,Executor worker,Runnable close,BiConsumer<BoardHomography.Result,Bitmap> choose) {
  super(c);setOrientation(VERTICAL);setBackgroundColor(0xff10212c);
  hint=new TextView(c);hint.setTextColor(Color.WHITE);hint.setPadding(12,8,12,6);addView(hint);
  selector=new Spinner(c);
  String[] names=new String[40];
  for(int i=0;i<40;i++)names[i]="#"+i+" · "+LandingTile.reference40(i);
  ArrayAdapter<String> data=new ArrayAdapter<>(c,android.R.layout.simple_spinner_item,names);
  data.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);selector.setAdapter(data);addView(selector);
  LinearLayout top=new LinearLayout(c);addView(top);
  Button mode=new Button(c);mode.setAllCaps(false);mode.setText("Tanda token");
  top.addView(mode,new LinearLayout.LayoutParams(0,-2,1));
  Button undo=new Button(c);undo.setAllCaps(false);undo.setText("Padam sauh ini");
  top.addView(undo,new LinearLayout.LayoutParams(0,-2,1));
  picker=new ImagePicker(c,frame);addView(picker,new LinearLayout.LayoutParams(-1,0,1));
  LinearLayout bottom=new LinearLayout(c);addView(bottom);
  run=new Button(c);run.setAllCaps(false);run.setText("Semak");bottom.addView(run,new LinearLayout.LayoutParams(0,-2,1));
  accept=new Button(c);accept.setAllCaps(false);accept.setText("Guna petak");bottom.addView(accept,new LinearLayout.LayoutParams(0,-2,1));
  Button cancel=new Button(c);cancel.setAllCaps(false);cancel.setText("Tutup");bottom.addView(cancel,new LinearLayout.LayoutParams(0,-2,1));
  cancel.setOnClickListener(v->close.run());
  mode.setOnClickListener(v->{tokenMode=!tokenMode;mode.setText(tokenMode?"Tanda sauh":"Tanda token");selector.setEnabled(!tokenMode);refresh();});
  undo.setOnClickListener(v->{if(tokenMode)token=null;else marks.remove(selector.getSelectedItemPosition());changed();});
  accept.setOnClickListener(v->{if(active&&tile>=0)choose.accept(solved,frame);});
  final double scale=frame.getWidth()/922.0; // known full-frame width reference, not the UI preview width
  run.setOnClickListener(v->{
   if(marks.size()<5||token==null)return;
   int[] ids=new int[marks.size()];double[][] xy=new double[marks.size()][];
   double[] weights=new double[marks.size()];Arrays.fill(weights,1);
   int j=0;for(var entry:marks.entrySet()){ids[j]=entry.getKey();xy[j++]=entry.getValue();}
   double[] spot=token;int gen=++revision;tile=-1;accept.setEnabled(false);run.setEnabled(false);hint.setText("Semak unjuran…");
   try{worker.execute(()->{
    BoardHomography.Result found=null;String problem="";
    try{found=BoardHomography.audit(ids,xy,weights,spot,scale);}catch(IllegalArgumentException e){problem=e.getMessage();}
    final BoardHomography.Result r=found;final String error=problem;
    post(()->{
     if(!active||gen!=revision)return;
     refresh();
     if(r==null){hint.setText("Belum pasti: "+error);return;}
     if(r.passed()){tile=r.tile;solved=r;accept.setEnabled(true);}
     hint.setText((r.passed()?"Cadangan daripada bingkai":"Belum pasti")+" #"+r.tile+
       String.format(Locale.ROOT," · %d sauh · RMS %.1f px",r.inliers,r.rmsePx)+
       (r.passed()?"":"\n"+r.reasons));
    });
   });}catch(java.util.concurrent.RejectedExecutionException e){refresh();hint.setText("Semakan sibuk. Cuba lagi.");}
  });
  refresh();
 }
 private void changed(){revision++;tile=-1;picker.invalidate();refresh();}
 private void refresh(){
  hint.setText("Papan Classic · "+marks.size()+" sauh (minimum 5)\n"+
   (tokenMode?"Tekan tapak token, bukan bahagian atasnya.":"Pilih nombor petak dan tekan pusatnya. Agihkan sauh di sekeliling papan."));
  run.setEnabled(marks.size()>=5&&token!=null);accept.setEnabled(tile>=0);
 }
 void release(){active=false;revision++;picker.bitmap.recycle();}
 private final class ImagePicker extends View {
  final Bitmap bitmap;final RectF area=new RectF();final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG);
  ImagePicker(Context c,Bitmap b){super(c);bitmap=b;setContentDescription("Bingkai papan untuk penandaan manual");setClickable(true);}
  @Override protected void onSizeChanged(int w,int h,int ow,int oh){
   float s=Math.min(w/(float)bitmap.getWidth(),h/(float)bitmap.getHeight());
   float iw=bitmap.getWidth()*s,ih=bitmap.getHeight()*s;
   area.set((w-iw)/2,(h-ih)/2,(w+iw)/2,(h+ih)/2);
  }
  @Override protected void onDraw(Canvas c){
   if(bitmap.isRecycled())return;
   c.drawBitmap(bitmap,null,area,paint);paint.setTextSize(22);
   for(var e:marks.entrySet())dot(c,e.getValue(),0xff7cffcb,"#"+e.getKey());
   if(token!=null)dot(c,token,0xffffda58,"Token");
  }
  private void dot(Canvas c,double[] p,int color,String text){
   float x=area.left+(float)(p[0]*area.width()/bitmap.getWidth()),y=area.top+(float)(p[1]*area.height()/bitmap.getHeight());
   paint.setColor(Color.BLACK);c.drawCircle(x,y,8,paint);paint.setColor(color);c.drawCircle(x,y,5,paint);c.drawText(text,x+9,y-4,paint);
  }
  @Override public boolean onTouchEvent(android.view.MotionEvent e){
   if(e.getActionMasked()==MotionEvent.ACTION_DOWN)return true;
   if(e.getActionMasked()==MotionEvent.ACTION_UP&&active&&area.contains(e.getX(),e.getY())){
    double[] p={(e.getX()-area.left)*bitmap.getWidth()/area.width(),(e.getY()-area.top)*bitmap.getHeight()/area.height()};
    int i=selector.getSelectedItemPosition();
    if(tokenMode)token=p;
    else if(marks.containsKey(i)||marks.size()<12)marks.put(i,p);
    else{hint.setText("Maksimum 12 sauh.");return true;}
    performClick();changed();
   }
   return true;
  }
  @Override public boolean performClick(){return super.performClick();}
 }
}
