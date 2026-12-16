import com.msa.mgmobserve.AutoDice;
public class VisibleRewardRollTest {
 private static void eq(int a,int b,String n){if(a!=b)throw new AssertionError(n+": "+a+" != "+b);}
 private static int run(boolean debit,int gain,boolean event){
  var t=new AutoDice.Tracker();var p=AutoDiceTest.pair(2,5,60,280);
  AutoDice.Observation a=t.feed(100,true,50,1,null,true);
  AutoDice.Observation b=t.feed(250,true,debit?49:50,1,p,false);
  AutoDice.Observation c=t.feed(400,true,debit?49:50,1,p,false);
  int count=(a!=null?1:0)+(b!=null?1:0)+(c!=null?1:0);
  if(event)t.unavailable(475,true);
  int after=(debit?49:50)+gain;
  for(long now:new long[]{550,700,850,1000}){
   var r=t.feed(now,true,after,1,p,true);
   if(r!=null){if(r.a!=2||r.b!=5)throw new AssertionError("unrelated pair");count++;}
  }
  return count;
 }
 public static void main(String[] args){
  eq(run(true,0,false),1,"normal debit");
  eq(run(false,5,false),0,"reward without debit");
  eq(run(true,5,true),0,"non-board interrupts confidence");
  eq(run(true,5,false),1,"known debit followed by reward during settling");
  System.out.println("PASS reward preserves one verified debit; reward-only and non-board do not record");
 }
}
