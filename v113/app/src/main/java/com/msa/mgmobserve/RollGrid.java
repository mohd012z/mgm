package com.msa.mgmobserve;
import java.util.*;
/** Bounded summary of confirmed observations or a separately instantiated synthetic session. */
public final class RollGrid {
 public static final int LIMIT=500;
 private static final int[] OBSERVED_LEVELS={1,2,3,5,10,20,50,100,200,500,1000};
 public static int[] observedLevels(){return OBSERVED_LEVELS.clone();}
 public static int[] levels(boolean hr){return hr?new int[]{100,200,500,1000}:new int[]{1,2,3,5,10,20,50,100};}
 public static final class Entry {
  public final int a,b,multiplier;
  public Entry(int a,int b,int m){if(a<1||a>6||b<1||b>6||!Recognition.validMultiplier(m))throw new IllegalArgumentException("Invalid roll");this.a=a;this.b=b;multiplier=m;}
  public int total(){return a+b;}
 }
 public static final class Cell {public final int count;public final Entry latest;Cell(int n,Entry e){count=n;latest=e;}}
 private final ArrayDeque<Entry> rows=new ArrayDeque<>();
 public void add(Entry e){Objects.requireNonNull(e);if(rows.size()==LIMIT)rows.removeFirst();rows.addLast(e);}
 public int size(){return rows.size();}
 public Cell cell(int multiplier){int count=0;Entry latest=null;for(Entry e:rows)if(e.multiplier==multiplier){count++;latest=e;}return new Cell(count,latest);}
 public static final class Simulation {
  private final Random random;private final RollGrid grid=new RollGrid();private long sequence,cost;
  public Simulation(Random r){random=Objects.requireNonNull(r);}
  public Entry next(int multiplier){if(!Recognition.validMultiplier(multiplier))throw new IllegalArgumentException("Invalid multiplier");long n=Math.addExact(sequence,1),c=Math.addExact(cost,multiplier);Entry e=new Entry(random.nextInt(6)+1,random.nextInt(6)+1,multiplier);grid.add(e);sequence=n;cost=c;return e;}
  public long sequence(){return sequence;}public long cost(){return cost;}public RollGrid grid(){return grid;}
 }
}
