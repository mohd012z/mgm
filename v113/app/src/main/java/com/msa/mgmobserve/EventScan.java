package com.msa.mgmobserve;
import android.graphics.Bitmap;import android.graphics.Rect;import android.os.SystemClock;
import com.google.mlkit.vision.common.InputImage;import com.google.mlkit.vision.text.*;import com.google.mlkit.vision.text.latin.TextRecognizerOptions;import java.util.*;
final class EventScan implements AutoCloseable {
 interface Listener {void state(EventObserver.State s);}
 private final TextRecognizer ocr=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
 private final EventObserver.Tracker tracker=new EventObserver.Tracker();private boolean busy,closed;private long sampled=-1000;private int epoch;private EventObserver.State raw=EventObserver.UNKNOWN;private long rawAt=-1;private final Listener listener;
 EventScan(Listener l){listener=l;}
 EventObserver.State current(){return tracker.current(SystemClock.elapsedRealtime());}
 EventObserver.State freshBoard(){long now=SystemClock.elapsedRealtime();return rawAt>=0&&now-rawAt<=1800&&raw.mode==EventObserver.Mode.BOARD&&current().mode==EventObserver.Mode.BOARD?raw:EventObserver.UNKNOWN;}
 void reset(){epoch++;raw=EventObserver.UNKNOWN;rawAt=-1;tracker.reset();listener.state(EventObserver.UNKNOWN);}
 void frame(Bitmap frame,int width,int height){long now=SystemClock.elapsedRealtime();if(closed||busy||now-sampled<1000)return;sampled=now;
  Bitmap snapshot=null,scaled=null;try{snapshot=Bitmap.createBitmap(frame,0,0,width,height);if(snapshot==frame)snapshot=frame.copy(Bitmap.Config.ARGB_8888,false);
    float factor=Math.min(1f,1200f/Math.max(width,height));scaled=Bitmap.createScaledBitmap(snapshot,Math.max(1,Math.round(width*factor)),Math.max(1,Math.round(height*factor)),true);if(scaled!=snapshot)snapshot.recycle();
    final Bitmap input=scaled;final int generation=epoch;final long captured=now;busy=true;
    ocr.process(InputImage.fromBitmap(input,0)).addOnCompleteListener(t->{try{if(closed||generation!=epoch)return;List<EventObserver.Word> words=new ArrayList<>();if(t.isSuccessful()){for(Text.TextBlock block:t.getResult().getTextBlocks())for(Text.Line line:block.getLines()){Rect r=line.getBoundingBox();if(r!=null)words.add(new EventObserver.Word(line.getText(),r.exactCenterX()/input.getWidth(),r.exactCenterY()/input.getHeight()));}}raw=EventObserver.classify(words);rawAt=captured;listener.state(tracker.feed(captured,raw));}finally{input.recycle();busy=false;}});
  }catch(RuntimeException e){if(scaled!=null&&!scaled.isRecycled())scaled.recycle();if(snapshot!=null&&snapshot!=frame&&!snapshot.isRecycled())snapshot.recycle();busy=false;reset();}
 }
 @Override public void close(){closed=true;epoch++;ocr.close();}
}
