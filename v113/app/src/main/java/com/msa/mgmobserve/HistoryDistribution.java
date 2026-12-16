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
 /** Empirical frequency of a completed historical total, not a conditional future outcome. */
 public double empiricalProbability(int total){long n=observed(total);return accepted==0?Double.NaN:n/(double)accepted;}
 public double fairReferenceProbability(int total){if(total<2||total>12)throw new IllegalArgumentException("Invalid total");return (6-Math.abs(7-total))/36.0;}
 public double[] wilson95(int total){double p=empiricalProbability(total);if(Double.isNaN(p))return new double[]{Double.NaN,Double.NaN};double z=1.95996398454,z2=z*z,n=accepted,den=1+z2/n,mid=(p+z2/(2*n))/den,half=z*Math.sqrt((p*(1-p)+z2/(4*n))/n)/den;return new double[]{Math.max(0,mid-half),Math.min(1,mid+half)};}
 private static String pct(double p){return Double.isNaN(p)?"N/A":String.format(Locale.ROOT,"%.2f%%",100*p);}
 public String report(HistoryDistribution synthetic){StringBuilder s=new StringBuilder();s.append("HISTORY · observed ").append(accepted).append(" · synthetic ").append(synthetic.accepted).append("\nSkipped observation: ").append(skipped).append("; skipped synthetic: ").append(synthetic.skipped).append("\n");for(int i=2;i<=12;i++){double p=empiricalProbability(i),q=synthetic.empiricalProbability(i);double[] ci=wilson95(i);s.append("Total ").append(i).append("\nACTUAL ").append(observed(i)).append(" / ").append(pct(p)).append(" · CI95 ").append(pct(ci[0])).append("–").append(pct(ci[1])).append("\nSIMULATION ").append(synthetic.observed(i)).append(" / ").append(pct(q)).append(" · FAIR ").append(pct(fairReferenceProbability(i))).append("\n\n");}s.append("Historical empirical frequencies from saved observations only. Sampling bias and misclassifications can affect estimates. Independent synthetic history and fair mathematical reference are not predictions of future game results.");return s.toString();}
}
