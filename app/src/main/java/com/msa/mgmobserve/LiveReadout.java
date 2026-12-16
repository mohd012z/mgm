package com.msa.mgmobserve;

/** Capture-session text only. Empty on a new roll or unknown board/HUD. */
final class LiveReadout {
 private int balance=-1,level=-1,epoch=-1,left,right;
 private boolean ready;
 void clear(){balance=level=epoch=-1;left=right=0;ready=false;}
 boolean frame(Integer inventory,Integer multiplier,int captureEpoch,boolean freshReady){
  int old=left*10+right;
  if(inventory==null||inventory<0||multiplier==null||!Recognition.validMultiplier(multiplier)){
   clear();return old!=0;
  }
  if(balance!=inventory||level!=multiplier||epoch!=captureEpoch||ready&&!freshReady)left=right=0;
  balance=inventory;level=multiplier;epoch=captureEpoch;ready=freshReady;
  return old!=left*10+right;
 }
 void confirm(int a,int b,int multiplier){
  if(balance<0||level!=multiplier||a<1||a>6||b<1||b>6)return;
  left=a;right=b;
 }
 boolean matchesLevel(Integer requested){return requested!=null&&level==requested;}
 String faces(){return left==0?"":left+"×"+right;}
}
