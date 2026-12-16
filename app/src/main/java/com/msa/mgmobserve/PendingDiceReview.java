package com.msa.mgmobserve;

/** A dismissed dialog is not a skipped observation. Only a valid confirmation or explicit skip clears it. */
public final class PendingDiceReview {
 private int multiplier,left,right,tile=-1;
 private boolean edited,tileEdited;
 public boolean begin(int m){if(hasPending()||!Recognition.validMultiplier(m))return false;multiplier=m;return true;}
 public boolean hasPending(){return multiplier!=0;}
 public int multiplier(){return multiplier;}
 public boolean supersededBy(int previousInventory,Integer visibleInventory){
  return hasPending()&&previousInventory>=0&&visibleInventory!=null&&visibleInventory>=0&&visibleInventory<previousInventory;
 }
 public int left(){return left;}
 public int right(){return right;}
 public int tile(){return tile;}
 public void draftTile(int value){if(hasPending()&&value>=-1&&value<40){tile=value;tileEdited=true;}}
 public void suggest(int a,int b,int t){if(!hasPending()||edited)return;left=valid(a)?a:0;right=valid(b)?b:0;if(!tileEdited)tile=t>=0&&t<40?t:-1;}
 public void draft(int a,int b){if(hasPending()){edited=true;left=valid(a)?a:0;right=valid(b)?b:0;}}
 public boolean complete(int a,int b,int m){
  if(!hasPending()||m!=multiplier||!valid(a)||!valid(b))return false;
  skip();return true;
 }
 public void skip(){multiplier=left=right=0;tile=-1;edited=tileEdited=false;}
 private boolean valid(int v){return v>=1&&v<=6;}
}
