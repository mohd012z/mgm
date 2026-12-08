package com.msa.mgmobserve;
import java.util.Objects;
import java.util.function.Predicate;
/** Independent fixed-fixture replay checkpoint. No game or network access. */
public final class SampleReplayGuard {
 public static final class Checkpoint {
  public final long revision; public final int cursor;
  public Checkpoint(long revision,int cursor,int size){if(revision<0||size<1||size>10000||cursor<0||cursor>size)throw new IllegalArgumentException("Invalid checkpoint");this.revision=revision;this.cursor=cursor;}
  public String encode(){return revision+":"+cursor;}
  @Override public boolean equals(Object o){if(!(o instanceof Checkpoint))return false;Checkpoint c=(Checkpoint)o;return revision==c.revision&&cursor==c.cursor;}
  @Override public int hashCode(){return Objects.hash(revision,cursor);}
 }
 public static Checkpoint decode(String encoded,int size){if(encoded==null||!encoded.matches("[0-9]{1,19}:[0-9]{1,5}"))throw new IllegalArgumentException("Invalid checkpoint encoding");String[] p=encoded.split(":");return new Checkpoint(Long.parseLong(p[0]),Integer.parseInt(p[1]),size);}
 public static Checkpoint change(Checkpoint expected,Checkpoint actual,int size,boolean reset,Predicate<Checkpoint> persist){Objects.requireNonNull(expected);Objects.requireNonNull(actual);Objects.requireNonNull(persist);new Checkpoint(actual.revision,actual.cursor,size);if(!expected.equals(actual))throw new IllegalStateException("Stale replay checkpoint");if(!reset&&actual.cursor==size)return actual;Checkpoint next=new Checkpoint(Math.addExact(actual.revision,1),reset?0:actual.cursor+1,size);if(!persist.test(next))throw new IllegalStateException("Checkpoint not saved");return next;}
 private SampleReplayGuard(){}
}
