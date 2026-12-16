package com.msa.mgmobserve;

import java.util.List;
import java.util.Locale;

/** Visible title + corroborating text only. A board icon alone is not an event screen. */
final class StickerScreen {
 private StickerScreen(){}
 private static String normal(String s){return s==null?"":s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9 ]"," ").replaceAll("\\s+"," ").trim();}
 private static boolean cue(List<EventObserver.Word> words,double lo,double hi,String... labels){
  for(EventObserver.Word w:words){
   if(w==null||w.text==null||w.text.length()>120||w.x<.12||w.x>.88||w.y<lo||w.y>hi||!Double.isFinite(w.x)||!Double.isFinite(w.y))continue;
   String text=normal(w.text);
   for(String label:labels)if(text.equals(label))return true;
  }
  return false;
 }
 static EventObserver.State detect(List<EventObserver.Word> w){
  if(w==null||w.size()>512)return null;
  boolean booth=cue(w,.14,.53,"STICKER BOOM")&&cue(w,.31,.79,"EXTRA STICKERS","MORE STICKERS","GET MORE STICKERS","STICKER PACKS");
  boolean pack=cue(w,.16,.66,"STICKER PACK","STICKER PACK REWARD","NEW STICKERS")&&cue(w,.36,.88,"TAP TO OPEN","COLLECT","GOT IT","NEW STICKER");
  boolean album=cue(w,.08,.44,"STICKER ALBUM","ALBUM","PRESTIGE ALBUM")&&cue(w,.24,.83,"STICKERS FOR REWARDS","STICKERS COLLECTED","ALBUM PROGRESS","STICKER SETS");
  if((booth?1:0)+(pack?1:0)+(album?1:0)!=1)return null;
  if(booth)return new EventObserver.State(EventObserver.Mode.STICKER_BOOM,null,false,"Boost stiker dipaparkan · bukan balingan");
  if(pack)return new EventObserver.State(EventObserver.Mode.STICKER_PACK,null,false,"Pek stiker dipaparkan · buka secara manual");
  return new EventObserver.State(EventObserver.Mode.STICKER_ALBUM,null,false,"Album stiker dibuka · bacaan dadu dijeda");
 }
}
