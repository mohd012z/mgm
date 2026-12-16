package com.msa.mgmobserve;
import java.util.Locale;

/** Retrospective aggregate of stored screen observations. Independent fair-dice reference, not game prediction. */
public final class HistoryDistribution {
 private final long[] observed=new long[13];
 private long accepted, skipped;
 public void add(int a,int b,int reportedTotal){if(a<1||a>6||b<1||b>6||reportedTotal!=a+b){skip();return;}observed[reportedTotal]=Math.addExact(observed[reportedTotal],1);accepted=Math.addExact(accepted,1);}
 public void skip(){skipped=Math.addExact(skipped,1);}
 public long accepted(){return accepted;}
 public long skipped(){return skipped;}
 public long observed(int total){if(total<2||total>12)throw new IllegalArgumentException("Invalid total");return observed[total];}
 public double referenceExpected(int total){if(total<2||total>12)throw new IllegalArgumentException("Invalid total");int weight=6-Math.abs(7-total);return (accepted/36.0)*weight;}
 public String report(HistoryDistribution synthetic){StringBuilder s=new StringBuilder();s.append("HISTORY · observed ").append(accepted).append(" · synthetic ").append(synthetic.accepted).append("\nSkipped observation: ").append(skipped).append("; skipped synthetic: ").append(synthetic.skipped).append("\n");s.append("Total | ACTUAL | SIMULATION | fair reference (actual N)\n");for(int i=2;i<=12;i++)s.append(String.format(Locale.ROOT,"%2d   %d   %d   %.2f%n",i,observed(i),synthetic.observed(i),referenceExpected(i)));s.append("\nIndependent historical aggregates; no per-roll linkage. Reference is a mathematical baseline, not a game forecast or verified ground truth.");return s.toString();}
}
