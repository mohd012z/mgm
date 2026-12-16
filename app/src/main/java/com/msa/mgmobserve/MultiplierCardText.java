package com.msa.mgmobserve;

/** Four data fields. "Lalu" checks the prior preview, never the unpublished result. */
final class MultiplierCardText {
 static String render(int multiplier,String pair,Integer tile,String verdict){
  String landing=tile==null||tile<0||tile>=40?"Petak —":"#"+tile+" "+LandingTile.referenceName40(tile);
  String result=verdict==null||verdict.isEmpty()?"—":"Tepat".equals(verdict)?"HIT":"MISS";
  return "×"+multiplier+"\n"+pair+"\n"+landing+"\nLalu: "+result;
 }
 private MultiplierCardText(){}
}
