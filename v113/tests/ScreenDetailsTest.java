import com.msa.mgmobserve.EventObserver;import java.util.*;
public class ScreenDetailsTest {
 static int n;static void ok(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String t,double x,double y){return new EventObserver.Word(t,x,y);}
 static EventObserver.State c(EventObserver.Word... w){return EventObserver.classify(Arrays.asList(w));}
 public static void main(String[] args){
  List<EventObserver.Word> repair=new ArrayList<>();String[] costs={"4,000","3,680","4,160","3,840","5,120"};for(int i=0;i<5;i++){repair.add(w("FIX",.1+i*.2,.85));repair.add(w(costs[i],.1+i*.2,.88));}
  var s=EventObserver.classify(repair);ok(s.mode==EventObserver.Mode.LANDMARK_REPAIR);ok(s.detail.contains("20,800"));ok(s.detail.contains("Total repair cost"));
  repair.remove(repair.size()-1);s=EventObserver.classify(repair);ok(s.detail.contains("Readable subtotal"));ok(!s.detail.contains("Total repair cost"));ok(s.detail.contains("15,680"));
  s=c(w("QUICK WINS",.5,.29),w("Time left: 22h 57m",.5,.405),w("Roll 1 time",.34,.435),w("0/1",.5,.46),w("Complete Quick Win #1",.5,.54),w("Complete Quick Win #2",.5,.62),w("Day 1 of 7",.5,.875));
  ok(s.mode==EventObserver.Mode.QUICK_WINS);ok(s.detail.contains("0/1"));ok(s.detail.contains("22h 57m"));ok(s.detail.contains("Locked task labels: 2"));ok(s.detail.contains("DAY 1 OF 7"));
  s=c(w("ROLLS",.5,.36),w("FREE!",.5,.24),w("RM 9.90",.2,.53),w("RM 22.90",.5,.53),w("RM 49.90",.8,.53),w("RM 99.90",.2,.75),w("RM 229.90",.5,.75),w("RM 499.90",.8,.75));
  ok(s.mode==EventObserver.Mode.SHOP);ok(s.detail.contains("Free offer: visible"));ok(s.detail.contains("RM 499.90"));
  s=c(w("SWITCH OPPONENT",.5,.95));ok(s.mode==EventObserver.Mode.SHUTDOWN);
  s=c(w("MATCH 3 TO STEAL:",.5,.23),w("26,000",.72,.276),w("26,000",.72,.33),w("999,999",.7,.78));ok(s.mode==EventObserver.Mode.BANK_HEIST);ok(s.detail.contains("26,000"));ok(!s.detail.contains("999,999"));ok(s.detail.contains("concealed doors: unknown"));
  s=c(w("MATCH 3 TO STEAL:",.5,.23));ok(s.detail.contains("Prize amount unknown"));
  ok(c(w("FREE!",.5,.24)).mode==EventObserver.Mode.UNKNOWN);
  ok(c(w("FIX",.1,.85),w("FIX",.1,.85),w("FIX",.1,.85)).mode==EventObserver.Mode.UNKNOWN);
  ok(c(w("SWITCH OPPONENT",.5,.95),w("MATCH 3 TO STEAL",.5,.23)).mode==EventObserver.Mode.UNKNOWN);
  ok(c(w("GO",.5,.81),w("x1",.68,.76),w("QUICK WINS",.5,.29)).mode==EventObserver.Mode.QUICK_WINS);
  var tr=new EventObserver.Tracker();var heist=c(w("MATCH 3 TO STEAL",.5,.23),w("26,000",.72,.27));
  ok(tr.feed(1000,heist).mode==EventObserver.Mode.UNKNOWN);ok(tr.feed(2000,heist).mode==EventObserver.Mode.UNKNOWN);ok(tr.feed(3000,heist).mode==EventObserver.Mode.BANK_HEIST);
  ok(tr.feed(4000,c()).mode==EventObserver.Mode.UNKNOWN);
  System.out.println("PASS "+n+" screenshot-transcribed event assertions (not pixel OCR tests)");
 }
}
