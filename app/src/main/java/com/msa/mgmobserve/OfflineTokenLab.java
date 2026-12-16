package com.msa.mgmobserve;

import java.util.Random;

/** Standalone virtual board. No imported game state, account, capture, or storage. */
final class OfflineTokenLab {
    static final int BOARD_SIZE=40;
    private static final long VALID_CELLS=(1L<<BOARD_SIZE)-1;
    private static final int[][] FIXTURE={{2,5},{4,1},{6,6},{1,1}};
    private final Random random;
    private long board, revision, virtualSpend;
    private int a,b;

    OfflineTokenLab(long seed,int start){
        if(start<0||start>=BOARD_SIZE)throw new IllegalArgumentException("Invalid start tile");
        board=1L<<start;
        random=new Random(seed);
        prepareNext();
    }
    static int locateToken(long board){
        if((board&~VALID_CELLS)!=0||Long.bitCount(board)!=1)return -1;
        return Long.numberOfTrailingZeros(board);
    }
    synchronized long board(){return board;}
    synchronized int tile(){return locateToken(board);}
    synchronized long rolls(){return revision;}
    synchronized long virtualSpend(){return virtualSpend;}

    static final class Prepared {
        private final OfflineTokenLab owner;
        final long revision;
        final int from,a,b,multiplier,destination;
        final boolean fixture;
        private Prepared(OfflineTokenLab owner,long revision,int from,int a,int b,int multiplier){
            this.owner=owner;this.revision=revision;this.from=from;this.a=a;this.b=b;this.multiplier=multiplier;
            this.destination=LandingTile.advance(from,a,b,BOARD_SIZE);
            this.fixture=revision<FIXTURE.length;
        }
    }
    synchronized Prepared preview(int multiplier,boolean highRoller){
        if(!Recognition.validMultiplier(multiplier)||!highRoller&&multiplier>100)
            throw new IllegalArgumentException("Multiplier not available in this mode");
        return new Prepared(this,revision,tile(),a,b,multiplier);
    }
    synchronized boolean commit(Prepared roll){
        if(roll==null||roll.owner!=this||roll.revision!=revision||roll.from!=tile())return false;
        long nextSpend=Math.addExact(virtualSpend,roll.multiplier);
        long nextRevision=Math.addExact(revision,1);
        board=1L<<roll.destination;
        virtualSpend=nextSpend;
        revision=nextRevision;
        prepareNext();
        return true;
    }
    private void prepareNext(){
        if(revision<FIXTURE.length){
            a=FIXTURE[(int)revision][0];b=FIXTURE[(int)revision][1];
        }else{
            a=random.nextInt(6)+1;b=random.nextInt(6)+1;
        }
    }
}
