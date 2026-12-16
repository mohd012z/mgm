package com.msa.mgmobserve;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.LinearGradient;
import android.graphics.Shader;
import android.graphics.Rect;
import android.media.MediaCodec;
import android.media.MediaCodecInfo;
import android.media.MediaCodecList;
import android.media.MediaFormat;
import android.media.MediaMuxer;
import android.net.Uri;
import android.os.Build;
import android.os.ParcelFileDescriptor;
import android.os.SystemClock;
import android.provider.MediaStore;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

/** Private opt-in, video-only recording of the same frames the observer already receives. */
final class GameplayRecorder {
 interface Result { void done(boolean saved, String message); }
 interface Overlay { void draw(Canvas canvas); }
 private static final String AVC=MediaFormat.MIMETYPE_VIDEO_AVC;
 private static final int FPS=8,PLANAR=MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Planar,
       SEMI=MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420SemiPlanar;
 private final Context context;
 private final Result listener;
 private final ExecutorService worker=Executors.newSingleThreadExecutor();
 private final AtomicBoolean inFlight=new AtomicBoolean(),finished=new AtomicBoolean();
 private final int w,h;
 private final Paint sampling=new Paint(Paint.FILTER_BITMAP_FLAG);
 private final Paint privacy=new Paint();
 private final Rect src,dst,letterbox;
 private final int[] rgb;
 private final byte[] yuv;
 private long first=-1,lastPts=-1,lastOffered=Long.MIN_VALUE;
 private final RecordingClock clock=new RecordingClock();
 private volatile boolean accepting=true;
 private MediaCodec codec;
 private MediaMuxer muxer;
 private Uri uri;
 private int track=-1,frames;
 private boolean semi;
 GameplayRecorder(Context c,int sourceW,int sourceH,Result listener){
  context=c.getApplicationContext();this.listener=listener;
  double scale=Math.min(1.0,Math.min(480d/sourceW,1008d/sourceH));
  w=Math.max(16,((int)(sourceW*scale)/16)*16);
  h=Math.max(16,((int)(sourceH*scale)/16)*16);
  src=new Rect(0,0,sourceW,sourceH);dst=new Rect(0,0,w,h);letterbox=new Rect();
  rgb=new int[w*h];yuv=new byte[w*h*3/2];
 }
 boolean isRecording(){return accepting&&!clock.paused();}
 boolean isPaused(){return accepting&&clock.paused();}
 boolean isOpen(){return accepting;}
 void togglePause(long now){if(accepting)clock.toggle(now);}
 void offer(Bitmap frame,int actualW,int actualH,long now,Overlay overlay){
  long mediaTime=clock.mediaTime(now);
  if(!accepting||mediaTime<0||(lastOffered!=Long.MIN_VALUE&&now-lastOffered<125)||!inFlight.compareAndSet(false,true))return;
  Bitmap small=null;
  try{
   small=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);
   Canvas canvas=new Canvas(small);canvas.drawColor(Color.BLACK);
   int x=Math.min(actualW,frame.getWidth()),y=Math.min(actualH,frame.getHeight());
   src.set(0,0,x,y);
   double ratio=Math.min((double)w/x,(double)h/y);
   int dw=(int)Math.round(x*ratio),dh=(int)Math.round(y*ratio);
   letterbox.set((w-dw)/2,(h-dh)/2,(w-dw)/2+dw,(h-dh)/2+dh);
   canvas.drawBitmap(frame,src,letterbox,sampling);
   if(overlay!=null){
    int state=canvas.save();
    try{
     canvas.clipRect(letterbox);
     canvas.translate(letterbox.left,letterbox.top);
     canvas.scale(letterbox.width()/(float)x,letterbox.height()/(float)y);
     overlay.draw(canvas);
    } finally { canvas.restoreToCount(state); }
   }
   // Draw opaque, soft tones from above the footer, never blur or blend private text into the export.
   int cutoff=letterbox.top+RecordingPrivacy.footerStart(letterbox.height());
   Bitmap raster=small;
   int[] tones=RecordingPrivacy.palette(letterbox.width(),letterbox.height(),
     (px,py)->raster.getPixel(letterbox.left+px,letterbox.top+py));
   privacy.setShader(new LinearGradient(letterbox.left,cutoff,letterbox.right,cutoff,tones,null,Shader.TileMode.CLAMP));
   canvas.drawRect(letterbox.left,cutoff,letterbox.right,letterbox.bottom,privacy);
   privacy.setShader(null);
   Bitmap next=small;
   worker.execute(()->{try{encode(next,mediaTime);}catch(Exception e){finish(false,"Rakaman gagal pada pengekod peranti");}finally{next.recycle();inFlight.set(false);}});
   lastOffered=now;
  }catch(RuntimeException e){
   if(small!=null)small.recycle();inFlight.set(false);stop();
  }
 }
 synchronized void stop(){
  if(!accepting)return;
  accepting=false;
  try{worker.execute(()->{
    try{
     if(codec==null||lastPts<0){finish(false,"Tiada video dirakam");return;}
     long deadline=SystemClock.elapsedRealtime()+1500;
     int i=-1;
     while(i<0&&SystemClock.elapsedRealtime()<deadline){drain(false);i=codec.dequeueInputBuffer(10000);}
     if(i<0)throw new IllegalStateException("Encoder busy");
     codec.queueInputBuffer(i,0,0,lastPts+125000,MediaCodec.BUFFER_FLAG_END_OF_STREAM);
     finish(drain(true)&&frames>0,"Rakaman tidak dapat disimpan");
    }catch(Exception e){finish(false,"Rakaman tidak dapat disimpan");}
   });}catch(java.util.concurrent.RejectedExecutionException ignored){}
 }
 private MediaFormat format(int color){
  MediaFormat f=MediaFormat.createVideoFormat(AVC,w,h);
  f.setInteger(MediaFormat.KEY_COLOR_FORMAT,color);
  f.setInteger(MediaFormat.KEY_BIT_RATE,1800000);
  f.setInteger(MediaFormat.KEY_FRAME_RATE,FPS);
  f.setInteger(MediaFormat.KEY_I_FRAME_INTERVAL,1);
  return f;
 }
 private void start() throws Exception{
  if(Build.VERSION.SDK_INT<29)throw new IllegalStateException("Requires Android 10");
  for(int color:new int[]{SEMI,PLANAR}){
   MediaFormat f=format(color);
   String name=new MediaCodecList(MediaCodecList.REGULAR_CODECS).findEncoderForFormat(f);
   if(name==null)continue;
   MediaCodec c=null;
   try{
    c=MediaCodec.createByCodecName(name);c.configure(f,null,null,MediaCodec.CONFIGURE_FLAG_ENCODE);
    c.start();codec=c;semi=color==SEMI;break;
   }catch(Exception e){if(c!=null)c.release();}
  }
  if(codec==null)throw new IllegalStateException("No supported AVC encoder");
  ContentResolver cr=context.getContentResolver();
  ContentValues v=new ContentValues();
  v.put(MediaStore.Video.Media.DISPLAY_NAME,"MGM_"+System.currentTimeMillis()+".mp4");
  v.put(MediaStore.Video.Media.MIME_TYPE,"video/mp4");
  v.put(MediaStore.Video.Media.RELATIVE_PATH,"Movies/MGM");
  v.put(MediaStore.Video.Media.IS_PENDING,1);
  uri=cr.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI,v);
  if(uri==null)throw new IllegalStateException("No gallery destination");
  try(ParcelFileDescriptor fd=cr.openFileDescriptor(uri,"rw")){
   if(fd==null)throw new IllegalStateException("No gallery file");
   muxer=new MediaMuxer(fd.getFileDescriptor(),MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4);
  }
 }
 private void encode(Bitmap bitmap,long now)throws Exception{
  if(finished.get())return;
  if(codec==null)start();
  drain(false);
  int i=codec.dequeueInputBuffer(10000);
  if(i<0)return;
  ByteBuffer dst=codec.getInputBuffer(i);
  if(dst==null||dst.capacity()<yuv.length)throw new IllegalStateException("Invalid encoder input");
  bitmap.getPixels(rgb,0,w,0,0,w,h);
  GameplayYuv.convert(rgb,w,h,semi,yuv);
  dst.clear();dst.put(yuv);
  if(first<0)first=now;
  long ts=Math.max(lastPts+1,(now-first)*1000);
  codec.queueInputBuffer(i,0,yuv.length,ts,0);lastPts=ts;
  drain(false);
 }
 private boolean drain(boolean eos){
  long until=SystemClock.elapsedRealtime()+3000;
  MediaCodec.BufferInfo info=new MediaCodec.BufferInfo();
  while(true){
   int out=codec.dequeueOutputBuffer(info,eos?15000:0);
   if(out==MediaCodec.INFO_OUTPUT_FORMAT_CHANGED){
    if(track>=0)throw new IllegalStateException("Duplicate output format");
    track=muxer.addTrack(codec.getOutputFormat());muxer.start();
   }else if(out>=0){
    boolean end=(info.flags&MediaCodec.BUFFER_FLAG_END_OF_STREAM)!=0;
    try{
     if(info.size>0&&(info.flags&MediaCodec.BUFFER_FLAG_CODEC_CONFIG)==0){
      ByteBuffer data=codec.getOutputBuffer(out);
      if(track<0||data==null)throw new IllegalStateException("Missing encoded data");
      muxer.writeSampleData(track,data,info);frames++;
     }
    }finally{codec.releaseOutputBuffer(out,false);}
    if(end)return true;
   }else if(out==MediaCodec.INFO_TRY_AGAIN_LATER&&!eos)return false;
   if(SystemClock.elapsedRealtime()>until)return false;
  }
 }
 private void finish(boolean save,String error){
  if(!finished.compareAndSet(false,true))return;
  accepting=false;
  if(codec!=null){try{codec.stop();}catch(Exception ignored){}try{codec.release();}catch(Exception ignored){}}
  if(muxer!=null){
   if(track>=0)try{muxer.stop();}catch(Exception e){save=false;}
   try{muxer.release();}catch(Exception e){save=false;}
  }
  if(uri!=null){
   ContentResolver cr=context.getContentResolver();
   if(save)try{ContentValues v=new ContentValues();v.put(MediaStore.Video.Media.IS_PENDING,0);save=cr.update(uri,v,null,null)>0;}catch(Exception e){save=false;}
   if(!save)try{cr.delete(uri,null,null);}catch(Exception ignored){}
  }else save=false;
  worker.shutdown();listener.done(save,save?"Video disimpan di Galeri: Movies/MGM":error);
 }
}
