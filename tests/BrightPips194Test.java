package com.msa.mgmobserve;

import javax.imageio.ImageIO;
import java.io.File;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

public class BrightPips194Test {
  static void need(boolean condition,String msg){if(!condition)throw new AssertionError(msg);}
  static AutoDice.Pair read(File file)throws Exception{
    var im=ImageIO.read(file);
    float ratio=Math.min(1f,Math.min(480f/im.getWidth(),1100f/im.getHeight()));
    if(ratio<1f){
      var small=new BufferedImage(Math.round(im.getWidth()*ratio),Math.round(im.getHeight()*ratio),BufferedImage.TYPE_INT_RGB);
      Graphics2D d=small.createGraphics();d.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
      d.drawImage(im,0,0,small.getWidth(),small.getHeight(),null);d.dispose();im=small;
    }
    int w=im.getWidth(),h=im.getHeight();int[] g=new int[w*h];im.getRGB(0,0,w,h,g,0,w);
    for(int i=0;i<g.length;i++){int c=g[i];g[i]=((c>>16&255)*30+(c>>8&255)*59+(c&255)*11)/100;}
    need(AutoDice.locate(g,w,h)==null&&AutoDice.locateBrightFaces(g,w,h)==null,"V193 negative control "+file.getName());
    return BrightPipQuads.locate(g,w,h);
  }
  static boolean faces(AutoDice.Pair p,int a,int b){return p!=null&&p.a.value==a&&p.b.value==b;}
  public static void main(String[] args)throws Exception{
    LandingFreshness fresh=new LandingFreshness();
    need(!fresh.observe(188,null)&&!fresh.observe(188,188)&&!fresh.awaiting(),"no fabricated roll");
    need(fresh.observe(188,187)&&fresh.awaiting(),"valid spend hides previous tile immediately");
    need(!fresh.observe(187,189)&&fresh.awaiting(),"reward does not confirm old tile");
    fresh.anchorConfirmed();need(!fresh.awaiting(),"fresh settled tile re-enables reference");
    if(args.length==0){System.out.println("PASS four landing freshness checks");return;}
    need(faces(read(new File(args[1])),4,4),"annotated photo: two fours");
    need(read(new File(args[2]))==null,"annotated 2×1 photo not supported; no false value");
    AutoDice.Tracker t=new AutoDice.Tracker();
    t.feed(2200,true,188,1,null,true);
    t.feed(2640,true,187,1,null,false);
    for(int n=15;n<=17;n++){
      var p=read(new File(args[0],String.format("f%03d.png",n)));
      need(faces(p,6,5),"recorded top faces at frame "+n);
      var r=t.feed(2800+(n-15)*200,true,187,1,p,false,true);
      if(n<17)need(r==null,"don't commit early");
      else need(r!=null&&r.a==6&&r.b==5,"one commit after three consistent frames");
    }
    need(read(new File(args[0],"f079.png"))==null,"reward/event negative");
    need(faces(read(new File(args[0],"f024.png")),6,5),"six's two middle pips must not be mistaken for four");
    System.out.println("PASS photo 4×4; one 6×5 commit from replay/manual HUD; ambiguous 2×1 and event negative; stale tile guard");
  }
}
