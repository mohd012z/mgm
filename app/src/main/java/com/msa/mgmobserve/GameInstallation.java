package com.msa.mgmobserve;

import android.content.Context;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;

/** Reads only the package declared in AndroidManifest.xml, in the current profile. */
final class GameInstallation {
 static final String PACKAGE="com.scopely.monopolygo";
 enum Status { PRESENT, DISABLED, NOT_FOUND, UNKNOWN }
 final Status status;
 final long build;
 private GameInstallation(Status status,long build){this.status=status;this.build=build;}
 boolean canObserve(){return status==Status.PRESENT;}
 String label(){
  switch(status){
   case PRESENT:return "Monopoly GO dikesan · binaan "+build;
   case DISABLED:return "Monopoly GO dipasang tetapi dinyahdayakan";
   case NOT_FOUND:return "Monopoly GO tidak dikesan dalam profil Android ini";
   default:return "Status pemasangan Monopoly GO tidak dapat disemak";
  }
 }
 static GameInstallation check(Context context){
  try{
   PackageInfo p=context.getPackageManager().getPackageInfo(PACKAGE,0);
   if(p==null||p.applicationInfo==null)return new GameInstallation(Status.UNKNOWN,0);
   long v=Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;
   return new GameInstallation(p.applicationInfo.enabled?Status.PRESENT:Status.DISABLED,v);
  }catch(PackageManager.NameNotFoundException e){
   return new GameInstallation(Status.NOT_FOUND,0);
  }catch(RuntimeException e){
   return new GameInstallation(Status.UNKNOWN,0);
  }
 }
}
