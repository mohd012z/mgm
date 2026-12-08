package com.msa.mgmobserve;
import java.util.Random;
/** Independent local simulation. No game RNG, memory, network, or actual dice input. */
public final class PreparedRolls {
 private static final int[] LEVELS={1,2,3,5,10,20,50,100,200,500,1000};
 public static int[] levels(){return LEVELS.clone();}
 public static final class State {
  public final long seed,revision;
  private final int[] positions; private final long[] streams;
  public State(long seed,long revision,int[] positions){this(seed,revision,positions,null);}
  public State(long seed,long revision,int[] positions,long[] streams){
   if(revision<0||positions==null||positions.length!=LEVELS.length||streams!=null&&streams.length!=LEVELS.length)throw new IllegalArgumentException("Invalid state");
   this.seed=seed;this.revision=revision;this.positions=positions.clone();this.streams=streams==null?null:streams.clone();
   for(int i:this.positions)if(i<0||i>=40)throw new IllegalArgumentException("Invalid position");
  }
  public int[] positions(){return positions.clone();}
  public String encode(){StringBuilder b=new StringBuilder();for(int i:positions){if(b.length()>0)b.append(',');b.append(i);}return b.toString();}
  public String encodeStreams(){if(streams==null)return null;StringBuilder b=new StringBuilder();for(long i:streams){if(b.length()>0)b.append(',');b.append(i);}return b.toString();}
  public static State decode(long seed,long revision,String text){return decode(seed,revision,text,null);}
  public static State decode(long seed,long revision,String text,String encodedStreams){
   if(text==null||!text.matches("[0-9]{1,2}(,[0-9]{1,2}){10}"))throw new IllegalArgumentException("Invalid positions");
   String[] t=text.split(",");int[] a=new int[t.length];for(int i=0;i<t.length;i++)a[i]=Integer.parseInt(t[i]);long[] ss=null;if(encodedStreams!=null){if(!encodedStreams.matches("-?[0-9]{1,19}(,-?[0-9]{1,19}){10}"))throw new IllegalArgumentException("Invalid stream encoding");String[] t2=encodedStreams.split(",");ss=new long[LEVELS.length];for(int i=0;i<ss.length;i++)ss[i]=Long.parseLong(t2[i]);}
   return new State(seed,revision,a,ss);
  }
 }
 public static final class Roll {
  public final int multiplier,a,b,position;
  private Roll(int m,int a,int b,int p){multiplier=m;this.a=a;this.b=b;position=p;}
  public int total(){return a+b;}
 }
 private static long mix(long x){x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;x=(x^(x>>>27))*0x94d049bb133111ebL;return x^(x>>>31);}
 private static long stream(State s,int i){return s.streams==null?mix(s.seed^mix(LEVELS[i])):s.streams[i];}
 public static State initial(long seed){return new State(seed,0,new int[LEVELS.length]);}
 public static Roll peek(State s,int multiplier){
  int index=-1;for(int i=0;i<LEVELS.length;i++)if(LEVELS[i]==multiplier){index=i;break;}
  if(index<0)throw new IllegalArgumentException("Unsupported multiplier");
  Random random=new Random(s.streams==null?mix(s.seed^mix(s.revision+0x9e3779b97f4a7c15L)^mix(multiplier)):mix(stream(s,index)^0x444943455f4c4142L));
  int a=random.nextInt(6)+1,b=random.nextInt(6)+1;
  return new Roll(multiplier,a,b,(s.positions[index]+a+b)%40);
 }
 public static State commit(State s,long expected){
  if(s.revision!=expected)throw new IllegalStateException("Stale simulation");
  long revision=Math.addExact(s.revision,1);int[] positions=new int[LEVELS.length];long[] streams=new long[LEVELS.length];
  for(int i=0;i<LEVELS.length;i++){Roll previous=peek(s,LEVELS[i]);positions[i]=previous.position;
   long packed=((long)previous.multiplier<<16)|((long)previous.a<<12)|((long)previous.b<<8)|previous.position;
   streams[i]=mix(stream(s,i)^mix(packed)^mix(revision)^0x434f4d4d49545f31L);}
  return new State(s.seed,revision,positions,streams);
 }
 private PreparedRolls(){}
}
