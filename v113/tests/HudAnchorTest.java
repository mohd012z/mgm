import com.msa.mgmobserve.*;import java.util.*;
public class HudAnchorTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String t,double x,double y){return new EventObserver.Word(t,x,y);}
 public static void main(String[] args){
  // Exact counts from 24x24 sampling of the three supplied 691x1536 screenshots.
  for(int[] c:new int[][]{{385,448},{384,451},{386,455}})ok(HudAnchor.passes(c[0],c[1]));
  ok(!HudAnchor.passes(0,455));ok(!HudAnchor.passes(385,0));ok(!HudAnchor.passes(577,455));
  ok(HudAnchor.present(691,1536,(x,y)->y>1400?0x33bbff:0xff6700));
  ok(!HudAnchor.present(691,1536,(x,y)->0xff6700));
  var a=HudAnchor.resolve(true,Arrays.asList(w("x1",.68,.76),w("235/40",.5,.928)));ok(a.mode==EventObserver.Mode.BOARD&&a.multiplier==1&&a.inventory==235);
  var b=HudAnchor.resolve(true,Arrays.asList(w("x2",.68,.76),w("247/40",.5,.928)));ok(b.mode==EventObserver.Mode.BOARD&&b.multiplier==2&&b.inventory==247);
  ok(HudAnchor.resolve(false,Arrays.asList(w("x1",.68,.76),w("235/40",.5,.928))).mode==EventObserver.Mode.UNKNOWN);
  ok(HudAnchor.resolve(true,Arrays.asList(w("x1",.68,.76),w("x2",.70,.76),w("235/40",.5,.928))).mode==EventObserver.Mode.UNKNOWN);
  ok(HudAnchor.resolve(true,Arrays.asList(w("x1",.68,.76),w("235/0",.5,.928))).mode==EventObserver.Mode.UNKNOWN);
  ok(HudAnchor.resolve(true,Arrays.asList(w("x1",.2,.4),w("235/40",.5,.928))).mode==EventObserver.Mode.UNKNOWN);
  var t=new EventObserver.Tracker();t.feed(1000,a);t.feed(1500,a);ok(t.feed(2000,a).mode==EventObserver.Mode.BOARD);ok(t.feed(2500,b).multiplier==2);
  System.out.println("PASS "+n+" HUD colour, OCR fixture and multiplier transition checks");
 }
}