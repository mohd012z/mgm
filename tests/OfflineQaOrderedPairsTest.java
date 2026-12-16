package com.msa.mgmobserve;

import java.util.Arrays;
import java.util.Random;

/** HTML QA V3 lesson: sum histograms cannot detect a swapped or sorted pair. */
public final class OfflineQaOrderedPairsTest {
    public static void main(String[] args) {
        int[] exact = new int[13], sorted = new int[13];
        int[][] pairs = new int[6][6], sortedPairs = new int[6][6];
        for(int n=0;n<5;n++)for(int a=1;a<=6;a++)for(int b=1;b<=6;b++){
            exact[a+b]++; pairs[a-1][b-1]++;
            int low=Math.min(a,b), high=Math.max(a,b);
            sorted[low+high]++; sortedPairs[low-1][high-1]++;
        }
        if(!Arrays.equals(exact,sorted))throw new AssertionError("sorting must preserve total");
        int chiPair=0;
        for(int a=0;a<6;a++)for(int b=0;b<6;b++){
            if(pairs[a][b]!=5)throw new AssertionError("wrong reference combination");
            int err=sortedPairs[a][b]-5;
            chiPair+=err*err/5;
        }
        for(int s=2;s<=12;s++)if(exact[s]!=5*(6-Math.abs(7-s)))throw new AssertionError("wrong reference sum");
        if(chiPair!=150)throw new AssertionError("pair bias lost");
        SimulatedPreview p=new SimulatedPreview(new Random(0){@Override public int nextInt(int bound){return 0;}});
        p.setEnabled(true);p.onReadyHud(true);
        // Screenshot example: card 1 × 1 while 2 × 2 was actually visible.
        p.afterConfirmedRoll(2,2,1,true);
        if(!"Tersasar".equals(p.verdictFor(1)))throw new AssertionError("reference must not be reported as actual");
        System.out.println("PASS HTML V3 method in MGO QA: identical sums, ordered-pair chi-square 150; visible 2 × 2 is distinct from reference 1 × 1");
    }
}
