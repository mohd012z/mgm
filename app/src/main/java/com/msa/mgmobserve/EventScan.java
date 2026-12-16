package com.msa.mgmobserve;
import android.graphics.Bitmap;import android.graphics.Rect;import android.os.SystemClock;
import com.google.mlkit.vision.common.InputImage;import com.google.mlkit.vision.text.*;import com.google.mlkit.vision.text.latin.TextRecognizerOptions;import java.util.*;
final class EventScan implements AutoCloseable {
 interface Listener {void state(EventObserver.State s);}
 private final TextRecognizer ocr=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
 private final VisibleHighRoller highRoller=new VisibleHighRoller();
 private final EventObserver.Tracker tracker=new EventObserver.Tracker();private boolean busy,closed;private long sampled=-1000;private int epoch;private EventObserver.State raw=EventObserver.UNKNOWN;private long rawAt=-1;private final Listener listener;
 EventScan(Listener l){listener=l;}
 EventObserver.State current(){return tracker.current(SystemClock.elapsedRealtime());}
 EventObserver.State freshBoard(){long now=SystemClock.elapsedRealtime();return rawAt>=0&&now-rawAt<=1800&&raw.mode==EventObserver.Mode.BOARD&&current().mode==EventObserver.Mode.BOARD?raw:EventObserver.UNKNOWN;}
 long freshBoardTimestamp(){return freshBoard().mode==EventObserver.Mode.BOARD?rawAt:-1;}
 boolean hasNonBoardEvidence(){long now=SystemClock.elapsedRealtime();return rawAt>=0&&now-rawAt<=1800&&raw.mode!=EventObserver.Mode.UNKNOWN&&raw.mode!=EventObserver.Mode.BOARD;}
 void reset(){epoch++;raw=EventObserver.UNKNOWN;rawAt=-1;tracker.reset();highRoller.reset();listener.state(EventObserver.UNKNOWN);}
 private List<EventObserver.Word> words(Text result,double x,double y,double w,double h,int iw,int ih){List<EventObserver.Word> out=new ArrayList<>();for(Text.TextBlock block:result.getTextBlocks())for(Text.Line line:block.getLines()){Rect r=line.getBoundingBox();if(r!=null)out.add(new EventObserver.Word(line.getText(),x+w*r.exactCenterX()/iw,y+h*r.exactCenterY()/ih));}return out;}
 private boolean complete(EventObserver.State s){return s.mode==EventObserver.Mode.BOARD&&s.multiplier!=null&&s.inventory!=null;}
 private boolean visibleHighRoller(Bitmap b,Text result){
  List<VisibleHighRoller.Timer> timers=new ArrayList<>();
  for(Text.TextBlock block:result.getTextBlocks())for(Text.Line line:block.getLines()){
   Rect r=line.getBoundingBox();
   if(r!=null)timers.add(new VisibleHighRoller.Timer(line.getText(),r.centerX(),r.centerY(),r.width()));
  }
  return VisibleHighRoller.detect(b.getWidth(),b.getHeight(),b::getPixel,timers);
 }
 private void publish(long captured,int generation,EventObserver.State s,boolean cue,boolean brightGo){if(!closed&&generation==epoch){
  boolean hr=highRoller.read(s.mode==EventObserver.Mode.BOARD,cue,captured);
  boolean ready=s.mode==EventObserver.Mode.BOARD&&s.multiplier!=null&&s.inventory!=null&&s.inventory>=s.multiplier&&brightGo;
  raw=hr||ready?new EventObserver.State(s.mode,s.multiplier,s.hud,s.detail,s.inventory,hr,ready):s;rawAt=captured;listener.state(tracker.feed(captured,raw));}}
 private Bitmap scaled(Bitmap original,int max){float f=Math.min(1f,max/(float)Math.max(original.getWidth(),original.getHeight()));Bitmap b=Bitmap.createScaledBitmap(original,Math.max(1,Math.round(original.getWidth()*f)),Math.max(1,Math.round(original.getHeight()*f)),true);if(b!=original)original.recycle();return b;}
 private void recycle(Bitmap b){if(b!=null&&!b.isRecycled())b.recycle();}
 void frame(Bitmap frame,int width,int height){long now=SystemClock.elapsedRealtime();if(closed||busy||now-sampled<500)return;sampled=now;
  Bitmap whole=null,crop=null;try{
   boolean visual=HudAnchor.present(width,height,frame::getPixel);
   final boolean brightGo=HudAnchor.readyButton(width,height,frame::getPixel);
   int l=(int)(width*.24),t=(int)(height*.70),r=(int)(width*.83),b=(int)(height*.97);
   if(visual)crop=scaled(Bitmap.createBitmap(frame,l,t,r-l,b-t),1200);
   whole=Bitmap.createBitmap(frame,0,0,width,height);if(whole==frame)whole=frame.copy(Bitmap.Config.ARGB_8888,false);whole=scaled(whole,1600);
   final Bitmap input=whole,hud=crop;final int generation=epoch;final long captured=now;busy=true;
   ocr.process(InputImage.fromBitmap(input,0)).addOnCompleteListener(task->{
    boolean handed=false;
    try{
     if(closed||generation!=epoch)return;
     List<EventObserver.Word> all=task.isSuccessful()?words(task.getResult(),0,0,1,1,input.getWidth(),input.getHeight()):Collections.emptyList();
     boolean cue=task.isSuccessful()&&visibleHighRoller(input,task.getResult());
     EventObserver.State normal=EventObserver.classify(all);
     EventObserver.State special=ScreenDetails.detect(all);
     if(special!=null||normal.mode!=EventObserver.Mode.UNKNOWN&&normal.mode!=EventObserver.Mode.BOARD||complete(normal)||hud==null){publish(captured,generation,normal,cue,brightGo);return;}
     EventObserver.State anchored=HudAnchor.resolve(visual,all);if(complete(anchored)){publish(captured,generation,anchored,cue,brightGo);return;}
     ocr.process(InputImage.fromBitmap(hud,0)).addOnCompleteListener(ht->{try{
       if(closed||generation!=epoch)return;
       List<EventObserver.Word> labels=ht.isSuccessful()?words(ht.getResult(),l/(double)width,t/(double)height,(r-l)/(double)width,(b-t)/(double)height,hud.getWidth(),hud.getHeight()):Collections.emptyList();
       EventObserver.State s=HudAnchor.resolve(visual,labels);publish(captured,generation,complete(s)?s:normal,cue,brightGo);
      }finally{recycle(hud);busy=false;}});
     handed=true;
    }catch(RuntimeException ex){publish(captured,generation,EventObserver.UNKNOWN,false,false);}
    finally{recycle(input);if(!handed){recycle(hud);busy=false;}}
   });
  }catch(RuntimeException ex){recycle(whole);recycle(crop);busy=false;reset();}
 }
 @Override public void close(){closed=true;epoch++;ocr.close();}
}
