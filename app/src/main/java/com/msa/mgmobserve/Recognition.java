package com.msa.mgmobserve;
import java.util.*;
import java.util.regex.*;
/** Pure recognition primitives; no access to external app memory. */
public final class Recognition {
 private static final Set<Integer> MULT=Collections.unmodifiableSet(new HashSet<>(Arrays.asList(1,2,3,5,10,20,50,100,200,500,1000)));
 private static final int[][] DIRECTIONS={{1,0},{-1,0},{0,1},{0,-1}};
 private static final Pattern LABEL=Pattern.compile("(?i)(?<![\\p{L}\\p{N}])(?:[x×]\\s*([0-9]{1,4})|([0-9]{1,4})\\s*[x×])(?![\\p{L}\\p{N}])");
 public static Integer multiplier(String text){if(text==null||text.length()>2048)return null; Matcher m=LABEL.matcher(text);Integer found=null;while(m.find()){int n=Integer.parseInt(m.group(1)!=null?m.group(1):m.group(2));if(!MULT.contains(n)||found!=null&&!found.equals(n))return null;found=n;}return found;}
 public static boolean validMultiplier(int x){return MULT.contains(x);}
 /** Recognizes a tight, front-facing light die crop with dark pips. Rejects uncertain geometry. */
 public static int pips(int[] gray,int w,int h){if(gray==null||w<24||h<24||w>128||h>128||gray.length!=w*h)return 0;int light=0,dark=0;for(int v:gray){if(v<0||v>255)return 0;if(v>=165)light++;if(v<=85)dark++;}if(light<gray.length*.55||dark<gray.length*.015||dark>gray.length*.35)return 0;
 boolean[] seen=new boolean[gray.length];int[] queue=new int[gray.length];List<double[]> pts=new ArrayList<>();for(int i=0;i<gray.length;i++){if(seen[i]||gray[i]>85)continue;int end=1,head=0;queue[0]=i;seen[i]=true;int minx=w,miny=h,maxx=0,maxy=0;long sx=0,sy=0;while(head<end){int p=queue[head++],x=p%w,y=p/w;sx+=x;sy+=y;minx=Math.min(minx,x);maxx=Math.max(maxx,x);miny=Math.min(miny,y);maxy=Math.max(maxy,y);for(int[] d:DIRECTIONS){int a=x+d[0],b=y+d[1];if(a>=0&&a<w&&b>=0&&b<h){int q=b*w+a;if(!seen[q]&&gray[q]<=85){seen[q]=true;queue[end++]=q;}}}}if(end<gray.length*.008)continue;double ratio=(maxx-minx+1.0)/(maxy-miny+1);if(end>gray.length*.12||minx<1||miny<1||maxx>=w-1||maxy>=h-1||ratio<.55||ratio>1.8)return 0;pts.add(new double[]{(double)sx/end/(w-1),(double)sy/end/(h-1),end});}int n=pts.size();if(n<1||n>6)return 0;double min=1e9,max=0;for(double[] p:pts){min=Math.min(min,p[2]);max=Math.max(max,p[2]);}if(max/min>2.5)return 0;
 // Match canonical face layouts under quarter-turn rotations; reject random dots.
 double[][][] patterns={ {},{{.5,.5}},{{.25,.25},{.75,.75}},{{.25,.25},{.5,.5},{.75,.75}},{{.25,.25},{.25,.75},{.75,.25},{.75,.75}},{{.25,.25},{.25,.75},{.5,.5},{.75,.25},{.75,.75}},{{.25,.25},{.25,.5},{.25,.75},{.75,.25},{.75,.5},{.75,.75}}};
 for(int rot=0;rot<4;rot++){boolean[] used=new boolean[n];boolean ok=true;for(double[] ref:patterns[n]){double x=ref[0],y=ref[1];for(int r=0;r<rot;r++){double z=x;x=1-y;y=z;}int best=-1;double dist=.15;for(int j=0;j<n;j++){double[] p=pts.get(j);double d=Math.hypot(x-p[0],y-p[1]);if(!used[j]&&d<dist){dist=d;best=j;}}if(best<0){ok=false;break;}used[best]=true;}if(ok)return n;}return 0; }
 /** Needs explicit motion before first capture; requires three motion frames to rearm. */
 public static final class Gate {private int motionCount,stable,lastA,lastB;private boolean armed;
 public boolean feed(boolean motion,int a,int b){if(motion){stable=0;if(++motionCount>=3)armed=true;return false;}motionCount=0;if(!armed||a<1||a>6||b<1||b>6){stable=0;return false;}if(a!=lastA||b!=lastB){stable=0;lastA=a;lastB=b;}if(++stable<4)return false;armed=false;stable=0;return true;}}
 public static final class Consensus {private Integer last;private int n;public Integer feed(Integer x){if(x==null){last=null;n=0;return null;}if(!x.equals(last)){last=x;n=0;}return ++n>=3?x:null;}}
}
