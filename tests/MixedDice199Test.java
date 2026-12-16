package com.msa.mgmobserve;
import java.nio.file.*;import javax.imageio.ImageIO;
public final class MixedDice199Test {
 static AutoDice.Pair read(Path f)throws Exception{
  var b=ImageIO.read(f.toFile());int w=b.getWidth(),h=b.getHeight(),g[]=b.getRGB(0,0,w,h,null,0,w);
  for(int i=0;i<g.length;i++){int x=i%w,y=i/w,c=g[i];g[i]=x<=185&&y>=127&&y<=396?0:((c>>16&255)*30+(c>>8&255)*59+(c&255)*11)/100;}
  return BrightPipQuads.locate(g,w,h);
 }
 static void must(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] a)throws Exception{
  Path path=Path.of(a[0]);int pass=0;
  for(int n:new int[]{17,40,60,80,100}){
   var pair=read(path.resolve("1185875").resolve(String.format("%03d.png",n)));
   if(pair!=null&&pair.a.value==4&&pair.b.value==3)pass++;
   System.out.printf("4x3 at frame %d: %s%n",n,pair==null?"none":pair.a.value+"x"+pair.b.value);
  }
  must(pass>=4,"visible 4x3 must survive scrolling and stopped camera");
  must(read(path.resolve("1185874/121.png"))==null,"animated full-screen event isn't a dice pair");
  var doubles=read(path.resolve("1185874/045.png"));
  must(doubles!=null&&doubles.a.value==4&&doubles.b.value==4,"legacy doubles");
 }
}
