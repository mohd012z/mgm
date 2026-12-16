package com.msa.mgmobserve;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;
public class VisibleCorrectionReplayTest {
 public static void main(String[] args)throws Exception{
  BufferedImage im=ImageIO.read(new File(args[0]));
  int w=480,h=Math.round(im.getHeight()*480f/im.getWidth());int[] g=new int[w*h];
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   int p=im.getRGB(x*im.getWidth()/w,y*im.getHeight()/h);
   g[y*w+x]=((p>>16&255)*30+(p>>8&255)*59+(p&255)*11)/100;
  }
  AutoDice.Pair p=FourOneReview.find(g,w,h);
  if(p==null||p.a.value!=1||p.b.value!=4)throw new AssertionError("Screenshot correction must be left=1/right=4");
  java.util.Arrays.fill(g,160);
  if(FourOneReview.find(g,w,h)!=null)throw new AssertionError("Blank scene suggested dice");
  System.out.println("PASS screenshot top faces 1 and 4; blank control rejected");
 }
}
