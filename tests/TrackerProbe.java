package com.msa.mgmobserve;
import java.nio.file.*;import javax.imageio.ImageIO;
public class TrackerProbe {
 public static void main(String[] args)throws Exception{
 for(String arg:args){
 var tr=new AutoDice.Tracker();boolean pending=false;int prev=-1;int commits=0;
 try(var fs=Files.list(Path.of(arg))){for(var f:fs.sorted().toList()){
 var img=ImageIO.read(f.toFile());int w=img.getWidth(),h=img.getHeight(),n=Integer.parseInt(f.getFileName().toString().substring(0,3));
 boolean first=arg.endsWith("1185877");
 int inv=first?(n<12?357:n<44?356:355):(n<11?355:n<29?354:n<63?353:n<80?352:n<103?351:350);
 if(first?(n>=61&&n<80||n>=98):n>=122){tr.unavailable((n-1)*125L,true);pending=false;prev=-1;continue;}
 boolean go=HudAnchor.readyButton(w,h,img::getRGB),quick=tr.awaitingFaces();long t=(n-1)*125L;
 if(pending&&prev>=0&&inv<prev){tr.abandonPendingReview();pending=false;} prev=inv;
 int[] g=img.getRGB(0,0,w,h,null,0,w);
 for(int j=0;j<g.length;j++){int x=j%w,y=j/w,c=g[j];g[j]=x<=185&&y>=127&&y<=396?0:((c>>16&255)*30+(c>>8&255)*59+(c&255)*11)/100;}
 var p=AutoDice.locate(g,w,h);if(p==null){p=AutoDice.locateBrightFaces(g,w,h);if(p==null)p=BrightPipQuads.locate(g,w,h);}
 var o=pending?tr.feedPending(t,inv,1,p,go,quick):tr.feed(t,true,inv,1,p,go,quick);
 if(p!=null&&tr.awaitingFaces())System.out.printf("CANDIDATE %s %d %d %dx%d GO=%s%n",arg,n,inv,p.a.value,p.b.value,go);
 if(o!=null){commits++;pending=false;System.out.printf("COMMIT %s frame=%d balance=%d %dx%d GO=%s%n",arg,n,inv,o.a,o.b,go);}
 if(!pending&&o==null&&tr.takeManualReview()!=null){pending=true;System.out.printf("REVIEW %s %d %d%n",arg,n,inv);}
 }}System.out.printf("TOTAL %s %d%n",arg,commits);
 }}
}
