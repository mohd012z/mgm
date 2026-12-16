package com.msa.mgmobserve;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public final class OfflineTokenLab193Test {
    static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    public static void main(String[] args)throws Exception {
        for(int i=0;i<40;i++){
            var board=new OfflineTokenLab(193L,i);
            need(OfflineTokenLab.locateToken(board.board())==i,"recognize tile "+i);
            var preview=board.preview(1,false);
            need(board.commit(preview)&&board.tile()==(i+7)%40,"advance from "+i);
        }
        need(OfflineTokenLab.locateToken(0)==-1,"no token");
        need(OfflineTokenLab.locateToken(3)==-1,"ambiguous two tokens");
        need(OfflineTokenLab.locateToken(1L<<40)==-1,"outside board");
        var normal=new OfflineTokenLab(193,0);
        var hr=new OfflineTokenLab(193,0);
        int[][] expected={{2,5,7},{4,1,12},{6,6,24},{1,1,26}};
        for(int i=0;i<1000;i++){
            var a=normal.preview(100,false);var b=hr.preview(1000,true);
            need(a.a==b.a&&a.b==b.b&&a.destination==b.destination,"replay divergence "+i);
            if(i<4)need(a.fixture&&a.a==expected[i][0]&&a.b==expected[i][1]&&a.destination==expected[i][2],"fixture "+i);
            else need(!a.fixture&&a.a>=1&&a.a<=6&&a.b>=1&&a.b<=6,"seed face range");
            need(!hr.commit(a),"cross-session rejected");
            need(normal.commit(a)&&hr.commit(b),"commit "+i);
            need(!normal.commit(a),"duplicate accepted");
        }
        need(normal.rolls()==1000&&normal.virtualSpend()==100000,"normal stats");
        need(hr.rolls()==1000&&hr.virtualSpend()==1000000,"HR stats");
        try{normal.preview(200,false);throw new AssertionError("normal allowed HR");}
        catch(IllegalArgumentException expectedFailure){}
        var stale=new OfflineTokenLab(1,39);
        var old=stale.preview(1,false);var other=stale.preview(2,false);
        need(stale.commit(other)&&stale.tile()==6&&!stale.commit(old),"stale next roll");
        var concurrent=new OfflineTokenLab(1,0);
        var one=concurrent.preview(1,false);
        AtomicInteger writes=new AtomicInteger();
        CountDownLatch go=new CountDownLatch(1);
        Runnable tryCommit=()->{try{go.await();if(concurrent.commit(one))writes.incrementAndGet();}catch(InterruptedException e){Thread.currentThread().interrupt();}};
        Thread x=new Thread(tryCommit),y=new Thread(tryCommit);
        x.start();y.start();go.countDown();x.join();y.join();
        need(writes.get()==1&&concurrent.rolls()==1,"concurrent duplicate");
        System.out.println("PASS 40/40 virtual tiles and transitions; 4/4 fixed rolls; 1000 matching seeded replays; normal/HR, stale, isolated and concurrent duplicate controls");
    }
}
