package com.msa.mgmobserve;
import java.util.*;
import java.util.regex.*;
/** Read-only observations of visible OCR text. No hidden outcomes or automated game actions. */
public final class ScreenDetails {
 private static final Pattern AMOUNT=Pattern.compile("^(?:\\$\\s*)?(?:[0-9]{1,3}(?:,[0-9]{3}){1,5}|[0-9]{1,15})$");
 private static final Pattern PRICE=Pattern.compile("^RM\\s*[0-9]{1,6}\\.[0-9]{2}$",Pattern.CASE_INSENSITIVE);
 private static final Pattern PROGRESS=Pattern.compile("^([0-9]{1,6})\\s*/\\s*([0-9]{1,6})$");
 private static final Pattern TIMER=Pattern.compile("(?i)^TIME LEFT\\s*:?\\s*([0-9]{1,3}H\\s*[0-9]{1,2}M|[0-9]{1,3}H|[0-9]{1,3}M)$");
 private static String norm(String s){return s==null?"":s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9 ]"," ").replaceAll("\\s+"," ").trim();}
 private static boolean in(EventObserver.Word w,double l,double t,double r,double b){return w!=null&&w.text!=null&&w.text.length()<=200&&Double.isFinite(w.x)&&Double.isFinite(w.y)&&w.x>=l&&w.x<=r&&w.y>=t&&w.y<=b;}
 private static boolean has(List<EventObserver.Word> words,String phrase,double l,double t,double r,double b){for(EventObserver.Word w:words)if(in(w,l,t,r,b)&&norm(w.text).equals(phrase))return true;return false;}
 private static Long amount(String s){if(s==null||!AMOUNT.matcher(s.trim()).matches())return null;try{return Long.parseLong(s.trim().replaceAll("[,$\\s]",""));}catch(NumberFormatException e){return null;}}
 private static String fmt(long n){return String.format(Locale.US,"%,d",n);}
 private static EventObserver.State state(EventObserver.Mode mode,String d){return new EventObserver.State(mode,null,false,d);}
 private static Map<Integer,Long> repairPrices(List<EventObserver.Word> words){
  Map<Integer,Long> prices=new TreeMap<>();Set<Integer> conflict=new HashSet<>();
  for(EventObserver.Word w:words)if(in(w,0,.855,1,.905)){Long n=amount(w.text);if(n==null)continue;int column=Math.min(4,(int)(w.x*5));Long old=prices.put(column,n);if(old!=null&&!old.equals(n))conflict.add(column);}
  for(int col:conflict)prices.remove(col);return prices;
 }
 static EventObserver.State detect(List<EventObserver.Word> words){
  List<EventObserver.State> matches=new ArrayList<>();
  boolean marvel=has(words,"MARVEL EXPRESS",.22,.08,.78,.31)||
      (has(words,"MARVEL",.22,.08,.78,.31)&&has(words,"EXPRESS",.22,.08,.78,.31));
  boolean train=false, eventMultiplierCopy=false;
  for(EventObserver.Word w:words){
   if(in(w,.08,.20,.85,.36)&&norm(w.text).startsWith("TRAIN DEPARTS"))train=true;
   if(in(w,.10,.65,.90,.83)&&norm(w.text).startsWith("GET MORE WITH THE MULTIPLIER"))eventMultiplierCopy=true;
  }
  if(marvel&&(train||eventMultiplierCopy))
   return state(EventObserver.Mode.MARVEL_EXPRESS,"Info event · dadu dijeda\nShutdown / Bank Heist: cara dapat mata");

  if(has(words,"SESSION ENDED",.12,.05,.88,.48))return state(EventObserver.Mode.SESSION_ENDED,"Session ended · observation paused");
  List<PegEVisible.Word> pegWords=new ArrayList<>();for(EventObserver.Word x:words)if(x!=null)pegWords.add(new PegEVisible.Word(x.text,x.x,x.y));String peg=PegEVisible.detect(pegWords);if(peg!=null)return state(EventObserver.Mode.PEG_E,peg);
  if(has(words,"ROLL DOUBLES",.15,.18,.85,.58)&&has(words,"ROLL",.25,.70,.75,.92))return state(EventObserver.Mode.JAIL,"Roll doubles challenge · play manually");
  if(has(words,"BANK HEIST",.28,.31,.72,.62))matches.add(state(EventObserver.Mode.BANK_HEIST,"Bank Heist screen · prize not yet readable"));
  boolean heist=has(words,"MATCH 3 TO STEAL",.20,.12,.80,.38)||has(words,"MATCH THREE TO STEAL",.20,.12,.80,.38)||(has(words,"LARGE HEIST",.25,.20,.95,.55)&&has(words,"SMALL HEIST",.25,.20,.95,.55));
  if(heist){
   matches.removeIf(x->x.mode==EventObserver.Mode.BANK_HEIST);
   // Read only explicit amounts in the prize region, not decorative dice, doors or player names.
   List<Long> rows=new ArrayList<>();for(EventObserver.Word w:words)if(in(w,.48,.245,.98,.405)){Long n=amount(w.text);if(n!=null)rows.add(n);}
   String d=rows.isEmpty()?"Prize amount unknown":"Highest readable prize: "+fmt(Collections.max(rows))+"\nReadable amount labels: "+rows.size();
   matches.add(state(EventObserver.Mode.BANK_HEIST,d+"\nOther tiers / concealed doors: unknown\nNo verified best door. Choose manually.\nMatch three revealed symbols."));
  }
  if(has(words,"SWITCH OPPONENT",.18,.87,.82,1)){
   matches.add(state(EventObserver.Mode.SHUTDOWN,"Opponent-selection screen\nVisible targets only; no target selection"));
  }
  boolean quick=has(words,"QUICKWINS",.12,.16,.88,.38)||has(words,"QUICK WINS",.12,.16,.88,.38)||has(words,"TODAY S QUICK WINS",.12,.16,.88,.38)||has(words,"TODAYS QUICK WINS",.12,.16,.88,.38);
  if(quick){
   Set<String> progress=new HashSet<>(),timers=new HashSet<>(),tasks=new HashSet<>(),locks=new HashSet<>(),days=new HashSet<>();
   for(EventObserver.Word w:words){if(!in(w,.06,.32,.94,.94))continue;String text=w.text.trim(),n=norm(text);Matcher m=PROGRESS.matcher(text),t=TIMER.matcher(text);
    if(w.y<.52&&m.matches()&&Long.parseLong(m.group(1))<=Long.parseLong(m.group(2))&&Long.parseLong(m.group(2))>0)progress.add(m.group(1)+"/"+m.group(2));
    if(t.matches())timers.add(t.group(1));
    if(w.y<.52&&TaskGuide.isTask(n))tasks.add(n);
    if(n.matches("COMPLETE QUICK WIN [12]"))locks.add(n);
    if(n.matches("DAY [1-7] OF 7"))days.add(n);
   }
   String task=tasks.size()==1?tasks.iterator().next():null;String pr=progress.size()==1?progress.iterator().next():null;
   matches.add(state(EventObserver.Mode.QUICK_WINS,(task==null?"Task unknown":task)+"\nProgress: "+(pr==null?"unknown":pr)+"\nTime left: "+(timers.size()==1?timers.iterator().next():"unknown")+"\nLocked task labels: "+locks.size()+(days.size()==1?"\n"+days.iterator().next():"")+"\n"+TaskGuide.guide(task,pr)));
  }
  boolean shop=has(words,"ROLLS",.23,.25,.77,.43);
  if(shop){
   boolean free=has(words,"FREE",.20,.13,.80,.30);Set<String> prices=new TreeSet<>();
   for(EventObserver.Word w:words)if(in(w,.04,.43,.96,.82)&&PRICE.matcher(w.text.trim()).matches())prices.add(w.text.trim().toUpperCase(Locale.ROOT));
   if(free||prices.size()>=2)matches.add(state(EventObserver.Mode.SHOP,"Free offer: "+(free?"visible":"unconfirmed")+"\nDisplayed RM prices: "+(prices.isEmpty()?"unknown":String.join(", ",prices))+"\nNo purchase or claim automation"));
  }
  if(has(words,"FRIENDS",.25,.17,.75,.35)&&has(words,"LEADERBOARD",.10,.25,.95,.55))matches.add(state(EventObserver.Mode.FRIENDS,"Friends screen · dice capture paused"));
  Set<Integer> fix=new HashSet<>();
  for(EventObserver.Word w:words)if(in(w,0,.81,1,.88)&&norm(w.text).equals("FIX"))fix.add(Math.min(4,(int)(w.x*5)));
  if(fix.size()>=3){
   Map<Integer,Long> prices=repairPrices(words);prices.keySet().retainAll(fix);
   long sum=0;List<String> items=new ArrayList<>();for(long n:prices.values()){sum+=n;items.add(fmt(n));}
   matches.add(state(EventObserver.Mode.LANDMARK_REPAIR,"Visible FIX cards: "+fix.size()+"\nCosts: "+(items.isEmpty()?"unknown":String.join(" · ",items))+"\n"+(prices.size()==5&&fix.size()==5?"Total repair cost: ":"Readable subtotal: ")+fmt(sum)));
  }
  if(fix.isEmpty()){boolean city=false;int costs=0;for(EventObserver.Word w:words){if(in(w,.05,.90,.95,.97)&&norm(w.text).matches("[A-Z ]{2,25} [0-9]{1,2} 30"))city=true;if(in(w,0,.86,1,.93)&&norm(w.text).matches("[0-9]{1,4}( [0-9]{1,2})?K"))costs++;}if(city&&costs>=3)matches.add(state(EventObserver.Mode.LANDMARK_BUILD,"Landmark build screen · dice capture paused"));}
  if(has(words,"CHANCE",.15,.30,.85,.65)&&has(words,"COLLECT",.15,.30,.90,.75))matches.add(state(EventObserver.Mode.CHANCE,"Chance reward visible · collect manually"));
  EventObserver.State sticker=StickerScreen.detect(words);
  if(sticker!=null)matches.add(sticker);
  return matches.size()==1?matches.get(0):matches.isEmpty()?null:EventObserver.UNKNOWN;
 }
}
