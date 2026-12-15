package com.msa.offlineqa;
public class FixturePanelTest {
    static int n;
    static void check(boolean b) { n++; if(!b) throw new AssertionError("check " + n); }
    public static void main(String[] args) {
        FixturePanel m=new FixturePanel(0);
        check(m.preview().contains("2 + 5 = 7")); check(m.index()==0); check(m.hasNext());
        m.advance(); check(m.preview().contains("1 + 1 = 2"));
        FixturePanel restored=new FixturePanel(m.index()); check(restored.preview().equals(m.preview()));
        m.advance(); check(m.preview().contains("6 + 6 = 12"));
        m.advance(); check(m.preview().contains("3 + 4 = 7"));
        m.advance(); check(!m.hasNext()); check(m.preview().contains("SELESAI"));
        m.advance(); check(m.index()==4); m.reset(); check(m.index()==0); check(m.hasNext());
        try { new FixturePanel(-1); throw new AssertionError(); } catch (IllegalArgumentException expected) { n++; }
        try { new FixturePanel(5); throw new AssertionError(); } catch (IllegalArgumentException expected) { n++; }
        check(restored.index()==1); System.out.println("PASS " + n + "/" + n + " fixed-fixture model checks");
    }
}
