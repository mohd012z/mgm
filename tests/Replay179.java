package com.msa.mgmobserve;
import java.awt.*;import java.awt.image.*;import java.io.*;import javax.imageio.*;
public class Replay179 {
 public static void main(String[] args)throws Exception{
  for(int n=0;n<args.length;n++) for(Object interpolation:new Object[]{RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR,RenderingHints.VALUE_INTERPOLATION_BILINEAR}){
   BufferedImage im=ImageIO.read(new File(args[n]));
   int w=480,h=Math.round(im.getHeight()*480f/im.getWidth());BufferedImage s=new BufferedImage(w,h,BufferedImage.TYPE_INT_RGB);
   Graphics2D gfx=s.createGraphics();gfx.setRenderingHint(RenderingHints.KEY_INTERPOLATION,interpolation);gfx.drawImage(im,0,0,w,h,null);gfx.dispose();int[] g=new int[w*h];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){int p=s.getRGB(x,y);g[y*w+x]=((p>>16&255)*30+(p>>8&255)*59+(p&255)*11)/100;}
   AutoDice.Pair p=AutoDice.locate(g,w,h);AutoDice.Pair q=FourOneReview.find(g,w,h);
   if(n==0 && (p!=null && (p.a.value!=4||p.b.value!=5)||q==null||q.a.value!=4||q.b.value!=5))
    throw new AssertionError("Review must find top faces 4+5: "+desc(q));
   if(n==1 && (p!=null||q!=null))throw new AssertionError("Pre-roll board must not return dice");
   if(n==2 && (q==null||q.a.value!=1||q.b.value!=4))throw new AssertionError("Previous 1+4 changed");
   System.out.println("PASS fixture "+n+" "+interpolation+" primary="+desc(p)+" review="+desc(q));
  }
 }
 static String desc(AutoDice.Pair p){return p==null?"none":p.a.value+"+"+p.b.value+" at "+p.a.x+","+p.a.y+" & "+p.b.x+","+p.b.y;}
}
