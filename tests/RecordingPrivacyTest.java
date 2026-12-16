import com.msa.mgmobserve.RecordingPrivacy;
public class RecordingPrivacyTest {
 static void ok(boolean b,String note){if(!b)throw new AssertionError(note);}
 public static void main(String[] args){
  // Screenshot calibration: the build/ID sits in the last 3% of the captured portrait.
  for(int h:new int[]{240,480,1008,2048,3200}){
   int top=RecordingPrivacy.footerStart(h);
   ok(top<=Math.floor(h*.974),"cover version and ID");
   ok(top>Math.floor(h*.950),"keep controls and progress above the strip");
   ok(top<h,"visible cover");
  }
  ok(RecordingPrivacy.footerStart(0)==0,"zero");
  ok(RecordingPrivacy.footerStart(1)==0,"one");
  int h=1008,w=448,cut=RecordingPrivacy.footerStart(h);
  int[] normal=RecordingPrivacy.palette(w,h,(x,y)->{
   ok(x>=0&&x<w&&y>=0&&y<cut,"never sample source ID strip");
   return x<w/3?0xffdddddd:x<2*w/3?0xffeeeeee:0xfffafafa;
  });
  ok(normal.length==3,"three broad background tones");
  ok((normal[0]&0xff000000)==0xff000000&&(normal[2]&0xff000000)==0xff000000,"cover fully opaque");
  ok((normal[0]&255)<(normal[2]&255),"gradient follows broad safe background color");
  int[] tiny=RecordingPrivacy.palette(1,1,(x,y)->{throw new AssertionError("one-pixel frame is private");});
  ok((tiny[0]>>>24)==255,"tiny fallback is opaque");
  System.out.println("PASS portrait footer mask range, keeps controls above it");
 }
}
