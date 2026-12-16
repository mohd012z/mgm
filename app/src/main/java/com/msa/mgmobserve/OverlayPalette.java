package com.msa.mgmobserve;

public final class OverlayPalette {
    private static final String[] NAMES={"Biru malam","Hijau","Ungu","Grafit"};
    private static final int[][] COLORS={
        {0xff142433,0xff20332e,0xff17614e}, {0xff102c26,0xff1c473c,0xff226957},
        {0xff28213b,0xff3c3054,0xff614981}, {0xff212529,0xff353a40,0xff515861}
    };
    private OverlayPalette(){}
    public static int choice(int value){return value>=0&&value<NAMES.length?value:0;}
    public static int next(int value){return (choice(value)+1)%NAMES.length;}
    public static String name(int value){return NAMES[choice(value)];}
    public static int panel(int value,boolean event){return value==0&&event?0xff302747:COLORS[choice(value)][0];}
    public static int card(int value,boolean selected){return COLORS[choice(value)][selected?2:1];}
    public static int cellHeight(int dp){return Math.max(24,Math.min(64,dp));}
}
