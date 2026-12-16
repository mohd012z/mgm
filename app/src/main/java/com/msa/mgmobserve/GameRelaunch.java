package com.msa.mgmobserve;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;

/** Restarts only the visible Android launcher task, not the process or stored data. */
final class GameRelaunch {
 private GameRelaunch(){}
 static boolean launchTask(Context context){
  try{
   Intent launch=context.getPackageManager().getLaunchIntentForPackage(MainActivity.TARGET);
   ComponentName component=launch==null?null:launch.getComponent();
   if(component==null||!MainActivity.TARGET.equals(component.getPackageName()))return false;
   context.startActivity(Intent.makeRestartActivityTask(component));
   return true;
  }catch(ActivityNotFoundException|SecurityException e){return false;}
 }
}
