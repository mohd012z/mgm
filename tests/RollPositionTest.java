import com.msa.mgmobserve.*;
public class RollPositionTest{
 static void check(boolean x,String m){if(!x)throw new AssertionError(m);}
 public static void main(String[] args){
  int n=0;
  for(int from=0;from<40;from++)for(int a=1;a<=6;a++)for(int b=1;b<=6;b++){
   int exact=(from+a+b)%40;
   int expected=(exact==7||exact==22||exact==30||exact==36)?-1:exact;
   check(RollPosition.safeNext(from,a,b)==expected,"40-tile wrap and redirect");n++;
  }
  int from=3;
  from=RollPosition.safeNext(from,3,3);check(from==9,"first roll");
  from=RollPosition.safeNext(from,1,2);check(from==12,"next roll leaves tile 9");
  from=RollPosition.safeNext(from,2,4);check(from==18,"independent of photo and multiplier");
  check(RollPosition.resume(12,160,160,1000,1500)==12,"short same-balance restore as reference");
  check(RollPosition.resume(12,160,159,1000,1500)==-1,"changed balance forbids resume");
  check(RollPosition.resume(12,160,160,1000,122000)==-1,"expired reference forbidden");
  check(RollPosition.safeNext(-1,3,3)==-1,"missing start not guessed");
  check(RollPosition.redirect(EventObserver.Mode.CHANCE)&&RollPosition.redirect(EventObserver.Mode.JAIL)&&!RollPosition.redirect(EventObserver.Mode.BOARD),"states");
  System.out.println("PASS "+n+" starting-tile/dice cases, repeated movement, redirects, and stale history rejection");
 }
}
