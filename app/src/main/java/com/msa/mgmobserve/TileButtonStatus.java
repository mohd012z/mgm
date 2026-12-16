package com.msa.mgmobserve;

public final class TileButtonStatus {
 private TileButtonStatus(){}
 public static String text(int live,int saved,int reference){return afterRoll(live,saved,reference,-1,false);}
 public static String afterRoll(int live,int saved,int reference,int calculated,boolean waiting){
  if(waiting)return "Dadu belum disahkan · butang petak menunggu";

  if(live==0)return "Dikesan: GO (#0)";
  if(live==3)return "Dikesan: Thor’s Cabin (#3)";
  if(calculated>=0&&calculated<40)return "Anggaran petak: #"+calculated;
  if(reference>=0&&reference<40)return "Rujukan: #"+reference;
  if(saved>=0&&saved<40)return "Rekod lama: #"+saved;
  return "Petak mula belum dikesan";
 }
}
