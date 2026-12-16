package com.msa.mgmobserve;

/** The prior tile remains an internal tracking anchor, not a current visual result after a spend. */
final class LandingFreshness {
    private boolean awaiting;
    boolean observe(int previous,Integer current){
        if(previous<0||current==null||current<0||current>=previous||awaiting)return false;
        awaiting=true;
        return true;
    }
    boolean awaiting(){return awaiting;}
    void anchorConfirmed(){awaiting=false;}
}
