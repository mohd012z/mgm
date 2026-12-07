import com.msa.mgmobserve.*;import java.util.*;
public class TaskGuideTest{
 static int n;static void ok(boolean x){if(!x)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String t,double x,double y){return new EventObserver.Word(t,x,y);}
 static EventObserver.State quick(String timer,String progress){return EventObserver.classify(Arrays.asList(w("QUICK WINS",.5,.29),w("Roll 1 time",.34,.435),w(progress,.5,.46),w("Time left: "+timer,.5,.405)));}
 public static void main(String[] args){
  ok(TaskGuide.isTask("ROLL 1 TIME"));ok(TaskGuide.isTask("UPGRADE 2 LANDMARKS"));ok(TaskGuide.isTask("COLLECT 3 STICKERS"));ok(TaskGuide.isTask("COMPLETE 1 BANK HEIST"));ok(!TaskGuide.isTask("ROLL -1 TIME"));ok(!TaskGuide.isTask(null));
  ok(TaskGuide.guide("ROLL 1 TIME","0/1").contains("Remaining: 1"));ok(TaskGuide.guide("ROLL 1 TIME","1/1").contains("complete"));ok(TaskGuide.guide("ROLL 1 TIME","2/1").contains("confirm"));ok(TaskGuide.guide("ROLL 1 TIME","0/0").contains("confirm"));ok(TaskGuide.guide("ROLL 1 TIME",null).contains("confirm"));
  var t=new EventObserver.Tracker();ok(t.feed(1000,quick("22h 57m","0/1")).mode==EventObserver.Mode.UNKNOWN);ok(t.feed(2000,quick("22h 56m","0/1")).mode==EventObserver.Mode.UNKNOWN);ok(t.feed(3000,quick("22h 55m","0/1")).mode==EventObserver.Mode.QUICK_WINS);ok(t.feed(4000,quick("22h 55m","1/1")).detail.contains("complete"));
  var s=EventObserver.classify(Arrays.asList(w("MATCH 3 TO STEAL",.5,.23),w("26,000",.72,.27)));ok(s.mode==EventObserver.Mode.BANK_HEIST);ok(s.detail.contains("No verified best door"));ok(s.detail.contains("26,000"));ok(t.feed(5000,s).mode==EventObserver.Mode.UNKNOWN);
  System.out.println("PASS "+n+" task guide and dynamic dashboard assertions");
 }
}
