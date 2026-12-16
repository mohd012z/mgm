package com.msa.mgmobserve;
import java.util.List;
public class ObserveReleasePolicy187Test {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] a){
  var file=List.of("MGO_188_ARM64.apk");
  check(ObserveReleasePolicy.newer("mgo-v188",187,false,false,file)==188);
  check(ObserveReleasePolicy.newer("mgo-v188",188,false,false,file)==-1);
  check(ObserveReleasePolicy.newer("mgo-v188",187,true,false,file)==-1);
  check(ObserveReleasePolicy.newer("mgo-v188",187,false,true,file)==-1);
  check(ObserveReleasePolicy.newer("mgo-v188/../../download",187,false,false,file)==-1);
  check(ObserveReleasePolicy.newer("mgo-v188",187,false,false,List.of("MGO_188_X86.apk"))==-1);
  check(ObserveReleasePolicy.releasePage(188).equals("https://github.com/mohd012z/mgm/releases/tag/mgo-v188"));
  System.out.println("PASS release version filtering, draft/prerelease rejection, ARM64 asset check and canonical link");
 }
}
