import com.msa.mgmobserve.*;import java.util.*;
public class OverlayLayoutTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String t,double x,double y){return new EventObserver.Word(t,x,y);}
 public static void main(String[] args){
 for(int s:new int[]{48,100,320,480,1440})for(int mode=-1;mode<=3;mode++){int a=OverlayLayout.panelWidth(mode,240,s);ok(a>0&&a<=s);}
 ok(OverlayLayout.width(0)==144);ok(OverlayLayout.width(999)==320);ok(OverlayLayout.font(0)==10);ok(OverlayLayout.font(99)==18);ok(OverlayLayout.mode(-1)==0);ok(OverlayLayout.mode(8)==2);
 ok(OverlayLayout.position(.5f,500,100)==200);ok(OverlayLayout.position(Float.NaN,500,100)==0);ok(OverlayLayout.position(2,500,100)==400);ok(OverlayLayout.position(.5f,50,100)==0);ok(OverlayLayout.fraction(200,500,100)==.5f);
 ok(EventObserver.classify(Arrays.asList(w("FRIENDS",.5,.28),w("LEADERBOARD",.7,.35))).mode==EventObserver.Mode.FRIENDS);
 ok(EventObserver.classify(Arrays.asList(w("CHANCE",.5,.46),w("COLLECT",.7,.50))).mode==EventObserver.Mode.CHANCE);
 ok(EventObserver.classify(Arrays.asList(w("LONDON 10/30",.5,.94),w("24K",.1,.89),w("22.4K",.3,.89),w("24.8K",.5,.89))).mode==EventObserver.Mode.LANDMARK_BUILD);
 System.out.println("PASS "+n+" overlay geometry and video-transcribed screen checks");}
}