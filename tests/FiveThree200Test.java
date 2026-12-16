package com.msa.mgmobserve;
import java.nio.file.*;import javax.imageio.ImageIO;
public final class FiveThree200Test {
 static AutoDice.Pair read(Path f)throws Exception{
  var b=ImageIO.read(f.toFile());int w=b.getWidth(),h=b.getHeight(),g[]=b.getRGB(0,0,w,h,null,0,w);
  for(int i=0;i<g.length;i++){int x=i%w,y=i/w,c=g[i];g[i]=x<=185&&y>=127&&y<=396?0:((c>>16&255)*30+(c>>8&255)*59+(c&255)*11)/100;}
  return BrightPipQuads.locate(g,w,h);
 }
 public static void main(String[] a)throws Exception{
  Path d=Path.of(a[0]);int passed=0;
  for(int n:new int[]{54,56,58,60,90}){
   var p=read(d.resolve("1185877").resolve(String.format("%03d.png",n)));
   if(p!=null&&p.a.value==5&&p.b.value==3)passed++;
   System.out.printf("%d: %s%n",n,p==null?"none":p.a.value+"x"+p.b.value);
  }
  if(passed<4)throw new AssertionError("need 4 visible 5x3 frames; got "+passed);
  for(int n:new int[]{49,50,65,69,74,107,116,125}){
   if(read(d.resolve("1185877").resolve(String.format("%03d.png",n)))!=null)
    throw new AssertionError("popup/event false positive frame "+n);
  }
 }
}
