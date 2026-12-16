package com.msa.mgmobserve;
import android.content.Context;
import android.content.pm.*;
import android.os.Build;

public final class GameInstallation186Test {
 static void need(boolean ok){if(!ok)throw new AssertionError();}
 static final class FakePM extends PackageManager {
  int calls,mode;
  public PackageInfo getPackageInfo(String id,int flags)throws NameNotFoundException{
   calls++;need("com.scopely.monopolygo".equals(id)&&flags==0);
   if(mode==1)throw new NameNotFoundException();
   if(mode==3)throw new SecurityException();
   PackageInfo p=new PackageInfo();
   p.versionCode=185;p.longVersionCode=4294967481L;
   if(mode!=4){p.applicationInfo=new ApplicationInfo();p.applicationInfo.enabled=mode!=2;}
   return p;
  }
 }
 public static void main(String[] args){
  FakePM pm=new FakePM();Context c=new Context(){public PackageManager getPackageManager(){return pm;}};
  var present=GameInstallation.check(c);need(present.canObserve()&&present.build==4294967481L&&present.label().contains("dikesan"));
  pm.mode=1;var missing=GameInstallation.check(c);need(missing.status==GameInstallation.Status.NOT_FOUND&&!missing.canObserve());
  pm.mode=2;var disabled=GameInstallation.check(c);need(disabled.status==GameInstallation.Status.DISABLED&&!disabled.canObserve());
  pm.mode=3;var blocked=GameInstallation.check(c);need(blocked.status==GameInstallation.Status.UNKNOWN&&!blocked.canObserve());
  pm.mode=4;need(GameInstallation.check(c).status==GameInstallation.Status.UNKNOWN);
  Build.VERSION.SDK_INT=27;pm.mode=0;need(GameInstallation.check(c).build==185);
  need(pm.calls==6);
  System.out.println("PASS installed, absent, disabled, denied lookup, missing ApplicationInfo and legacy version; one package per check");
 }
}
