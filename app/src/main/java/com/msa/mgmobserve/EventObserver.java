package com.msa.mgmobserve;
import java.util.*;
import java.util.regex.*;
/** Visible screen classification only; no game process access. */
public final class EventObserver {
 public enum Mode { UNKNOWN, BOARD, SHUTDOWN, BANK_HEIST, CHANCE, COMMUNITY_CHEST, JAIL, WHEEL, PARTNERS, DIG, PEG_E, RACE, MARVEL_EXPRESS, REWARD, QUICK_WINS, SHOP, LANDMARK_REPAIR, LANDMARK_BUILD, FRIENDS, STICKER_ALBUM, STICKER_PACK, STICKER_BOOM, SESSION_ENDED }
 public static final class Word {
  public final String text; public final double x,y;
  public Word(String t,double x,double y){this.text=t;this.x=x;this.y=y;}
 }
 public static final class State {
  public final Mode mode; public final Integer multiplier; public final boolean hud,highRoller,goReady; public final String detail; public final Integer inventory;
  State(Mode m,Integer n,boolean h){this(m,n,h,"");} State(Mode m,Integer n,boolean h,String d){this(m,n,h,d,null);} State(Mode m,Integer n,boolean h,String d,Integer inv){this(m,n,h,d,inv,false,false);}
  State(Mode m,Integer n,boolean h,String d,Integer inv,boolean hr,boolean ready){mode=m;multiplier=n;hud=h;detail=d;inventory=inv;highRoller=hr;goReady=ready;}
  @Override public boolean equals(Object o){if(!(o instanceof State))return false;State s=(State)o;return mode==s.mode&&Objects.equals(multiplier,s.multiplier)&&hud==s.hud&&highRoller==s.highRoller&&goReady==s.goReady&&Objects.equals(detail,s.detail)&&Objects.equals(inventory,s.inventory);}
  @Override public int hashCode(){return Objects.hash(mode,multiplier,hud,detail,inventory,highRoller,goReady);}
 }
 public static final State UNKNOWN=new State(Mode.UNKNOWN,null,false);
 private static final Map<String,Mode> TITLES;
 static {Map<String,Mode> m=new HashMap<>();
  m.put("SHUTDOWN",Mode.SHUTDOWN);
  m.put("BANK HEIST",Mode.BANK_HEIST);
  m.put("MEGA HEIST",Mode.BANK_HEIST);
  m.put("CHANCE",Mode.CHANCE);
  m.put("COMMUNITY CHEST",Mode.COMMUNITY_CHEST);
  m.put("GO TO JAIL",Mode.JAIL);
  m.put("IN JAIL",Mode.JAIL);
  m.put("COLOR WHEEL",Mode.WHEEL);
  m.put("WHEEL BOOST",Mode.WHEEL);
  m.put("PARTNER EVENT",Mode.PARTNERS);
  m.put("PARTNERS",Mode.PARTNERS);
  m.put("TREASURE HUNT",Mode.DIG);
  m.put("DIG EVENT",Mode.DIG);
  m.put("PEG E",Mode.PEG_E);
  m.put("PEG E PRIZE DROP",Mode.PEG_E);
  m.put("TYCOON RACERS",Mode.RACE);
  m.put("RACERS",Mode.RACE);
  m.put("REWARDS",Mode.REWARD);
  m.put("REWARD",Mode.REWARD);
  TITLES=Collections.unmodifiableMap(m);}
 private static String norm(String s){return s==null?"":s.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9 ]"," ").replaceAll("\\s+"," ").trim();}
 private static boolean valid(Word w){return w!=null&&Double.isFinite(w.x)&&Double.isFinite(w.y)&&w.x>=0&&w.x<=1&&w.y>=0&&w.y<=1;}
 public static State classify(List<Word> words){
  if(words==null||words.size()>512)return UNKNOWN;
  State special=ScreenDetails.detect(words);if(special!=null)return special;
  List<Word> go=new ArrayList<>();for(Word w:words)if(valid(w)&&w.x>=.27&&w.x<=.73&&w.y>=.70&&w.y<=.89&&(norm(w.text).equals("GO")||norm(w.text).equals("GO HOLD FOR AUTO")))go.add(w);
  boolean hud=false;Integer mult=null,inventory=null;int hudMatches=0;
  for(Word g:go){Set<Integer> values=new HashSet<>(),balances=new HashSet<>();boolean inv=false;for(Word w:words){if(!valid(w))continue;
    if(w.x>g.x+.035&&w.x<g.x+.35&&w.y>g.y-.18&&w.y<g.y+.035){Integer v=Recognition.multiplier(w.text);if(v!=null)values.add(v);}
    if(Math.abs(w.x-g.x)<.23&&w.y>g.y+.035&&w.y<g.y+.22&&w.text!=null&&w.text.trim().matches("[0-9,]{1,10}\\s*/\\s*[0-9,]{1,10}")){inv=true;try{long n=Long.parseLong(w.text.split("/")[0].replace(",","").trim());if(n<=Integer.MAX_VALUE)balances.add((int)n);}catch(NumberFormatException ignored){}}
   }if(inv||!values.isEmpty()){hudMatches++;mult=values.size()==1?values.iterator().next():null;inventory=balances.size()==1?balances.iterator().next():null;}
  }
  hud=hudMatches==1;if(hud)return new State(Mode.BOARD,mult,true,"",inventory);
  if(hudMatches>1)return UNKNOWN;
  // Header-only recognition avoids treating a board tile or side promotion as an active event.
  EnumSet<Mode> candidates=EnumSet.noneOf(Mode.class);for(Word w:words)if(valid(w)&&w.x>=.28&&w.x<=.72&&w.y>=.055&&w.y<=.30){Mode m=TITLES.get(norm(w.text));if(m!=null)candidates.add(m);}
  return candidates.size()==1?new State(candidates.iterator().next(),null,false):UNKNOWN;
 }
 public static final class Tracker{
  private State stable=UNKNOWN,candidate=UNKNOWN;private int count;private long last=-1;
  public State feed(long time,State next){if(time<0||time<=last)return stable;if(last>=0&&time-last>3500)reset();last=time;if(next==null)next=UNKNOWN;
    if(next.equals(UNKNOWN)){stable=UNKNOWN;candidate=UNKNOWN;count=0;return stable;}
    if(next.mode!=candidate.mode||next.hud!=candidate.hud){candidate=next;count=1;stable=UNKNOWN;}else{candidate=next;count=Math.min(3,count+1);}
    if(count>=3)stable=candidate;return stable;}
  public State current(long time){return last<0||time-last>3500?UNKNOWN:stable;}
  public void reset(){stable=UNKNOWN;candidate=UNKNOWN;count=0;last=-1;}
 }
 /** Only explicit non-board modes replace the reference grid. */
 public static boolean showEventSummary(Mode m){return m!=null&&m!=Mode.BOARD&&m!=Mode.UNKNOWN;}
 public static String label(State s){if(!s.detail.isEmpty())return s.mode.name().replace('_',' ')+"\n"+s.detail;switch(s.mode){case BOARD:return "BOARD · "+(s.multiplier==null?"Multiplier unknown":"×"+s.multiplier)+(s.inventory==null?"":" · Dice "+s.inventory);case SHUTDOWN:return "SHUTDOWN · visible heading";case BANK_HEIST:return "HEIST · visible heading";case COMMUNITY_CHEST:return "COMMUNITY CHEST · visible heading";case PEG_E:return "PEG-E · visible heading";case UNKNOWN:return "SCANNING · event unconfirmed";default:return s.mode.name().replace('_',' ')+" · visible heading";}}
}
