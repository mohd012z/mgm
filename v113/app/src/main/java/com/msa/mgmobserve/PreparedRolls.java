package com.msa.mgmobserve;
import java.util.Random;
/** Independent local simulation. No game RNG, memory, network, or actual dice input. */
public final class PreparedRolls {
 private static final int[] LEVELS={1,2,3,5,10,20,50,100,200,500,1000};
 public static int[] levels(){return LEVELS.clone();}
 public static final class State {
  public final long seed,revision;
  private final int[] positions;
  public State(long seed,long revision,int[] positions){
   if(revision<0||positions==null||positions.length!=LEVELS.length)throw new IllegalArgumentException("Invalid state");
   this.seed=seed;this.revision=revision;this.positions=positions.clone();
   for(int i:this.positions)if(i<0||i>=40)throw new IllegalArgumentException("Invalid position");
  }
  public int[] positions(){return positions.clone();}
  public String encode(){StringBuilder b=new StringBuilder();for(int i:positions){if(b.length()>0)b.append(',');b.append(i);}return b.toString();}
  public static State decode(long seed,long revision,String text){
   if(text==null||!text.matches("[0-9]{1,2}(,[0-9]{1,2}){10}"))throw new IllegalArgumentException("Invalid positions");
   String[] t=text.split(",");int[] a=new int[t.length];for(int i=0;i<t.length;i++)a[i]=Integer.parseInt(t[i]);return new State(seed,revision,a);
  }
 }
 public static final class Roll {
  public final int multiplier,a,b,position;
  private Roll(int m,int a,int b,int p){multiplier=m;this.a=a;this.b=b;position=p;}
  public int total(){return a+b;}
 }
 private static long mix(long x){x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;x=(x^(x>>>27))*0x94d049bb133111ebL;return x^(x>>>31);}
 public static State initial(long seed){return new State(seed,0,new int[LEVELS.length]);}
 public static Roll peek(State s,int multiplier){
  int index=-1;for(int i=0;i<LEVELS.length;i++)if(LEVELS[i]==multiplier){index=i;break;}
  if(index<0)throw new IllegalArgumentException("Unsupported multiplier");
  Random random=new Random(mix(s.seed^mix(s.revision+0x9e3779b97f4a7c15L)^mix(multiplier)));
  int a=random.nextInt(6)+1,b=random.nextInt(6)+1;
  return new Roll(multiplier,a,b,(s.positions[index]+a+b)%40);
 }
 public static State commit(State s,long expected){
  if(s.revision!=expected)throw new IllegalStateException("Stale simulation");
  int[] positions=new int[LEVELS.length];for(int i=0;i<LEVELS.length;i++)positions[i]=peek(s,LEVELS[i]).position;
  return new State(s.seed,Math.addExact(s.revision,1),positions);
 }
 private PreparedRolls(){}
}
