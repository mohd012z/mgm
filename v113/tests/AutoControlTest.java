import com.msa.mgmobserve.*;import java.util.*;
public class AutoControlTest{
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String t,double x,double y){return new EventObserver.Word(t,x,y);}
 static EventObserver.State c(EventObserver.Word... w){return EventObserver.classify(Arrays.asList(w));}
 public static void main(String[] args){
  var board=c(w("GO HOLD FOR AUTO",.50,.81),w("x1",.68,.76),w("229/40",.50,.93));ok(board.mode==EventObserver.Mode.BOARD);ok(board.inventory==229&&board.multiplier==1);
  ok(c(w("ROLL DOUBLES",.5,.30),w("ROLL",.5,.84)).mode==EventObserver.Mode.JAIL);
  ok(c(w("ROLL DOUBLES",.5,.30)).mode==EventObserver.Mode.UNKNOWN);
  ok(c(w("SESSION ENDED",.5,.12),w("GO",.5,.81),w("x1",.68,.76)).mode==EventObserver.Mode.SESSION_ENDED);
  ok(c(w("BANK HEIST",.5,.51)).mode==EventObserver.Mode.BANK_HEIST);
  ok(c(w("LARGE HEIST",.68,.30),w("SMALL HEIST",.68,.37),w("34,000",.70,.27)).detail.contains("34,000"));
  ok(c(w("BANK HEIST",.5,.2),w("MATCH 3 TO STEAL",.5,.23),w("34,000",.7,.27)).detail.contains("34,000"));
  ok(c(w("LARGE HEIST",.68,.30)).mode==EventObserver.Mode.UNKNOWN);
  System.out.println("PASS "+n+" video-derived OCR fixture assertions");
 }
}