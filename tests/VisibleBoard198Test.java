package com.msa.mgmobserve;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import javax.imageio.ImageIO;
public final class VisibleBoard198Test {
 static void expect(boolean ok,String what){if(!ok)throw new AssertionError(what);}
 static int find(Path p) throws Exception{
  BufferedImage b=ImageIO.read(p.toFile());return new VisibleBoard198().find(b.getWidth(),b.getHeight(),b::getRGB);
 }
 public static void main(String[] args) throws Exception{
  Path f=Path.of(args[0]);
  for(String[] row:new String[][]{{"0.35","25"},{"14.6","15"},{"21.9","32"},{"18.7","-1"},{"3.9","-1"}}){
   int got=find(f.resolve("t"+row[0]+".png"));
   System.out.println("t="+row[0]+" tile="+got+" expected="+row[1]);
   expect(got==Integer.parseInt(row[1]),"visible board fixture t="+row[0]);
  }
  VisibleBoard198.Gate g=new VisibleBoard198.Gate();
  expect(g.accept(25,288,1,1,0)==-1,"one frame insufficient");
  expect(g.accept(25,288,1,1,100)==-1,"rushed frames insufficient");
  expect(g.accept(25,288,1,1,550)==25,"stable opening tile");
  expect(g.accept(32,287,1,1,825)==-1,"no stale tile across spend");
  expect(g.accept(32,287,1,1,950)==-1,"rushed frames after spend");
  expect(g.accept(32,287,1,1,1375)==32,"settled new tile");
  expect(g.accept(-1,287,1,1,1650)==-1,"occluded board");
  expect(g.accept(32,287,1,1,1925)==-1,"must reconfirm");
  expect(g.accept(32,287,1,2,2200)==-1,"epoch reset");
  expect(g.accept(32,287,1,2,3200)==-1,"timestamps not consecutive");
  System.out.println("PASS: temporal confirmation, spend, occlusion, epoch, frame gap");
 }
}
