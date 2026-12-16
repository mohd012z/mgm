package com.msa.mgmobserve;
import javax.imageio.ImageIO;
import java.io.File;
import java.util.Arrays;
public class VisibleDiceVideo192 {
 static void need(boolean ok,String why){if(!ok)throw new AssertionError(why);}
 static int[] gray(java.awt.image.BufferedImage im){
  int w=im.getWidth(),h=im.getHeight();int[] g=new int[w*h];im.getRGB(0,0,w,h,g,0,w);
  for(int j=0;j<g.length;j++){int c=g[j];g[j]=((c>>16&255)*30+(c>>8&255)*59+(c&255)*11)/100;}
  return g;
 }
 public static void main(String[] args)throws Exception{
  File[] files=new File(args[0]).listFiles((d,n)->n.matches("f[0-9]{3}\\.png"));
  need(files!=null&&files.length==133,"Expected original 133 frames exported at 5 FPS");
  Arrays.sort(files);
  int n=0,old=0,positive=0,negative=0;AutoDice.Pair[] window=new AutoDice.Pair[3];
  for(File f:files){var im=ImageIO.read(f);int w=im.getWidth(),h=im.getHeight();
   int[] g=gray(im);var prior=AutoDice.locate(g,w,h);if(prior!=null)old++;
   var pair=prior!=null?prior:AutoDice.locateBrightFaces(g,w,h);
   n++;
   if(n>=46&&n<=48){
    need(pair!=null&&pair.a.value==3&&pair.b.value==5&&pair.brightFace,"top faces 3 × 5 at frame "+n);
    window[n-46]=pair;positive++;
   }
   // A full-screen animated event, not a visible pair.
   if(n>=51&&n<=54){need(pair==null,"event must not produce dice: "+n);negative++;}
  }
  AutoDice.Tracker t=new AutoDice.Tracker();
  t.feed(100,true,156,1,null,true);
  t.feed(300,true,155,1,null,false);
  for(int i=0;i<3;i++){
   var o=t.feed(1000+200*i,true,155,1,window[i],false,true);
   if(i<2)need(o==null,"not settled yet");
   else need(o!=null&&o.a==3&&o.b==5,"one new roll supported by moving-camera consensus");
  }
  need(t.feed(1600,true,155,1,window[2],true,true)==null,"no duplicate at unchanged balance");
  var stale=new AutoDice.Tracker();
  stale.feed(100,true,156,1,window[0],true);
  stale.feed(300,true,155,1,null,false);
  for(int i=0;i<3;i++)need(stale.feed(500+200*i,true,155,1,window[i],false,true)==null,"do not reuse identical old faces");
  System.out.printf("PASS %d frames, old locator %d pairs; %d annotated 3x5 frames, %d event negatives; tracker replay uses supplied HUD, not OCR%n",n,old,positive,negative);
 }
}
