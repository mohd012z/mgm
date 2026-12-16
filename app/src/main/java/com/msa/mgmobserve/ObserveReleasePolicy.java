package com.msa.mgmobserve;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Only stable MGO-tagged releases with a matching, explicitly named ARM64 APK. */
final class ObserveReleasePolicy {
 static final String REPO="https://github.com/mohd012z/mgm";
 static final String API="https://api.github.com/repos/mohd012z/mgm/releases/latest";
 private static final Pattern TAG=Pattern.compile("mgo-v([1-9][0-9]{0,7})");
 static long newer(String tag,long installed,boolean draft,boolean prerelease,Iterable<String> readyAssets){
  if(tag==null||draft||prerelease||installed<0||readyAssets==null)return -1;
  Matcher m=TAG.matcher(tag);
  if(!m.matches())return -1;
  long release=Long.parseLong(m.group(1));
  if(release<=installed)return -1;
  String apk=String.format(Locale.ROOT,"MGO_%d_ARM64.apk",release);
  for(String item:readyAssets)if(apk.equals(item))return release;
  return -1;
 }
 static String releasePage(long v){return v>0&&v<100000000?REPO+"/releases/tag/mgo-v"+v:null;}
 private ObserveReleasePolicy(){}
}
