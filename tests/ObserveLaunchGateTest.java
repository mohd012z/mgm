package com.msa.mgmobserve;
public final class ObserveLaunchGateTest {
    static void check(boolean value, String why) {
        if (!value) throw new AssertionError(why);
    }
    public static void main(String[] args) {
        ObserveLaunchGate g = new ObserveLaunchGate();
        int id = g.begin(100);
        check(!g.take(101,true,true),"no launch before acknowledgement");
        check(!g.reply(id-1,true),"ignore stale reply");
        check(g.reply(id,true),"accept matching reply");
        check(!g.take(110,false,true),"wait for window focus");
        check(!g.take(111,true,false),"don't open after capture stopped");
        check(g.take(112,true,true),"launch on ready and focused activity");
        check(!g.take(113,true,true)&&!g.reply(id,true),"exactly once");
        id=g.begin(200);
        check(g.reply(id,false)&&!g.take(210,true,true),"start failure never launches");
        id=g.begin(300);
        g.cancel();
        check(!g.reply(id,true)&&!g.take(310,true,true),"background departure cancels");
        id=g.begin(400);
        g.reply(id,true);
        check(!g.take(8401,true,true),"late reply cannot launch");
        System.out.println("PASS 10 launch gate checks: readiness, focus, cancellation, failure, expiry and duplicates");
    }
}
