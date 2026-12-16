package com.msa.offlineqa;
public final class ReviewLedgerTest {
    private static int n;
    private static void check(boolean condition){n++;if(!condition)throw new AssertionError("check "+n);}
    private static void rejects(Runnable r){try{r.run();throw new AssertionError("accepted invalid record");}catch(IllegalArgumentException e){n++;}}
    public static void main(String[] args){
        ReviewLedger m=new ReviewLedger();check(m.summary().contains("N/A"));
        m.add(10,"circle","circle");m.add(30,"triangle","circle");m.add(20,"","circle");m.add(40,"square","");
        check(m.count("CORRECT")==1);check(m.count("INCORRECT")==1);check(m.count("UNKNOWN")==1);check(m.count("UNANNOTATED")==1);
        check(m.summary().contains("50.0%"));check(m.summary().contains("66.7%"));check(m.snapshot().get(1).millis==20);check(m.snapshot().get(2).observed.equals("triangle"));
        rejects(()->m.add(10,"x","y"));rejects(()->m.add(-1,"",""));rejects(()->m.add(50,null,""));rejects(()->m.add(50,"x".repeat(161),""));check(m.snapshot().size()==4);
        try{m.snapshot().clear();throw new AssertionError();}catch(UnsupportedOperationException e){n++;}
        ReviewLedger full=new ReviewLedger();for(int i=0;i<ReviewLedger.LIMIT;i++)full.add(i,"","");rejects(()->full.add(500,"",""));check(full.snapshot().size()==ReviewLedger.LIMIT);
        System.out.println("PASS "+n+"/"+n+" review-ledger checks");
    }
}
