package com.msa.mgmobserve;

import java.util.List;
import java.util.regex.*;

/** Detects a visible timer paired with the purple-rimmed blue dice icon. */
public final class VisibleHighRoller {
    private static final Pattern TIMER=Pattern.compile("(?:([0-9]{1,2})[mM]\\s*)?([0-9]{1,2})[sS]");
    interface Pixels { int at(int x,int y); }
    static final class Timer {
        final String text; final int x,y,width;
        Timer(String text,int x,int y,int width){this.text=text;this.x=x;this.y=y;this.width=width;}
    }
    public static int[] panelLevels(boolean hr){return hr?new int[]{1,2,3,5,10,20,50,100,200,500,1000}:new int[]{1,2,3,5,10,20,50,100};}
    private long last=-1;
    private int hits,misses;
    private boolean active;
    public boolean read(boolean board,boolean matched,long now){
        if(!board){reset();return false;}
        if(last>=0&&(now<=last||now-last>2200))reset();
        last=now;
        if(matched){misses=0;hits=Math.min(2,hits+1);if(hits==2)active=true;}
        else{hits=0;if(++misses>=2)active=false;}
        return active;
    }
    public void reset(){hits=misses=0;active=false;last=-1;}
    private static boolean time(String s){
        if(s==null)return false;
        Matcher m=TIMER.matcher(s.trim());
        if(!m.matches())return false;
        int min=m.group(1)==null?0:Integer.parseInt(m.group(1)), sec=Integer.parseInt(m.group(2));
        return sec<60&&min*60+sec>0;
    }
    static boolean detect(int w,int h,Pixels p,List<Timer> timers){
        for(Timer t:timers){
            if(t.x<w*.78||t.x>w*.97||t.y<h*.18||t.y>h*.95||!time(t.text)||
                    t.width<w*.025||t.width>w*.16)continue;
            // The text is narrower than its pill. Search plausible icon sizes and offsets
            // near the same timer without assuming its slot in the event column.
            for(double d:new double[]{.70,.86,1.02,1.18,1.34}){
                double r=w*.056*d;
                for(double dy:new double[]{1.2,1.4,1.6,1.8,2.0}){
                    if(icon(w,h,p,t.x,t.y-r*dy,r))return true;
                }
            }
        }
        return false;
    }
    private static boolean icon(int w,int h,Pixels p,double x,double y,double r){
        if(x-r<0||x+r>=w||y-r<0||y+r>=h)return false;
        int ring=0,blue=0,darkPip=0,lightDots=0;
        for(int i=0;i<24;i++){
            double a=i*Math.PI/12;
            int c=p.at((int)(x+.81*r*Math.cos(a)),(int)(y+.81*r*Math.sin(a)));
            int red=(c>>16)&255,g=(c>>8)&255,b=c&255;
            if(b>g+28&&red>g+7&&b>red+16)ring++;
            if(red>185&&g>165&&b>105&&red+10>=b)lightDots++;
        }
        for(int j=-4;j<=4;j++)for(int i=-4;i<=4;i++){
            if(i*i+j*j>21)continue;
            int c=p.at((int)(x+i*r*.13),(int)(y+j*r*.13));
            int red=(c>>16)&255,g=(c>>8)&255,b=c&255;
            if(b>=g-4&&g>122&&g>=red+12&&b>=red+21)blue++;
            if(red<64&&g<112&&b<150&&b>=red&&g>=red)darkPip++;
        }
        return ring>=8&&lightDots>=2&&blue>=15&&darkPip>=2;
    }
}
