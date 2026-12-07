import com.msa.mgmobserve.EventObserver;import java.util.*;
public class EventObserverTest{
 static int n;static void check(boolean b){if(!b)throw new AssertionError("check "+n);n++;}
 static EventObserver.Word w(String s,double x,double y){return new EventObserver.Word(s,x,y);}
 static EventObserver.State c(EventObserver.Word...w){return EventObserver.classify(Arrays.asList(w));}
 public static void main(String[] args){
  for(int m:new int[]{1,2,3,5,10,20,50,100,200,500,1000}){var s=c(w("GO",.5,.81),w("x"+m,.68,.76),w("216/40",.5,.93),w("CHANCE",.5,.22));check(s.mode==EventObserver.Mode.BOARD&&s.multiplier==m);}
  check(c(w("GO",.5,.81),w("216/40",.5,.93)).mode==EventObserver.Mode.BOARD);
  check(c(w("GO",.5,.81),w("x10",.68,.76),w("x20",.69,.77)).multiplier==null);
  check(c(w("CHANCE",.2,.60)).mode==EventObserver.Mode.UNKNOWN);
  check(c(w("BANK HEIST",.9,.2)).mode==EventObserver.Mode.UNKNOWN);
  check(c(w("BANK HEIST",.5,.15),w("CHANCE",.5,.20)).mode==EventObserver.Mode.UNKNOWN);
  String[] names={"SHUTDOWN","BANK HEIST","CHANCE","COMMUNITY CHEST","IN JAIL","COLOR WHEEL","PARTNERS","TREASURE HUNT","PEG-E","TYCOON RACERS","REWARDS"};
  EventObserver.Mode[] modes={EventObserver.Mode.SHUTDOWN,EventObserver.Mode.BANK_HEIST,EventObserver.Mode.CHANCE,EventObserver.Mode.COMMUNITY_CHEST,EventObserver.Mode.JAIL,EventObserver.Mode.WHEEL,EventObserver.Mode.PARTNERS,EventObserver.Mode.DIG,EventObserver.Mode.PEG_E,EventObserver.Mode.RACE,EventObserver.Mode.REWARD};
  for(int i=0;i<names.length;i++)check(c(w(names[i],.5,.16)).mode==modes[i]);
  var t=new EventObserver.Tracker();var board=c(w("GO",.5,.81),w("x1",.68,.76));var event=c(w("BANK HEIST",.5,.15));
  check(t.feed(1000,board).mode==EventObserver.Mode.UNKNOWN);check(t.feed(2000,board).mode==EventObserver.Mode.UNKNOWN);check(t.feed(3000,board).mode==EventObserver.Mode.BOARD);
  check(t.feed(3000,event).mode==EventObserver.Mode.BOARD);check(t.feed(4000,event).mode==EventObserver.Mode.UNKNOWN);check(t.feed(5000,event).mode==EventObserver.Mode.UNKNOWN);check(t.feed(6000,event).mode==EventObserver.Mode.BANK_HEIST);
  check(t.current(10000).mode==EventObserver.Mode.UNKNOWN);check(t.feed(10000,event).mode==EventObserver.Mode.UNKNOWN);check(t.feed(11000,EventObserver.UNKNOWN).mode==EventObserver.Mode.UNKNOWN);
  check(c(w("BANK HEIST",Double.NaN,.2)).mode==EventObserver.Mode.UNKNOWN);
  System.out.println("PASS "+n+" event classifier assertions");
 }
}
