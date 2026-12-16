package com.msa.mgmobserve;
import java.nio.file.*;import javax.imageio.ImageIO;
public final class VisibleBoardClipReplay{
 public static void main(String[] a)throws Exception{
  var detector=new VisibleBoard198();
  var gate=new VisibleBoard198.Gate();long nanos=0,max=0;int raw=0,accepted=0,ready=0;int last=-2;
  try(var fs=Files.list(Path.of(a[0]))){
   for(var f:fs.sorted().toList()){
    int n=Integer.parseInt(f.getFileName().toString().split("\\.")[0]);
    var b=ImageIO.read(f.toFile());
    var rgb=(java.util.function.IntBinaryOperator)(x,y)->x>=126&&x<=309&&y>=67&&y<=322?0:b.getRGB(x,y);
    boolean go=HudAnchor.readyButton(b.getWidth(),b.getHeight(),rgb::applyAsInt);
    long start=System.nanoTime();int result=go?detector.find(b.getWidth(),b.getHeight(),rgb):-1;
    long dt=System.nanoTime()-start;
    if(go){ready++;nanos+=dt;max=Math.max(max,dt);}
    // Annotated visible HUD balance, not emulated device OCR.
    int balance=n<9?288:n<25?287:n<39?286:n<51?285:n<65?284:n<77?283:282;
    int landing=gate.accept(result,balance,1,1,(n-1)*250L);
    if(result>=0)raw++;
    if(landing>=0)accepted++;
    if(landing!=last||result>=0)System.out.printf("frame=%d t=%.2f go=%b raw=%d stable=%d%n",n,(n-1)*.25,go,result,landing);
    last=landing;
   }
  }
  System.out.printf("GO frames=%d, raw=%d, stable=%d; host mean=%.1fms max=%.1fms%n",ready,raw,accepted,nanos/1e6/ready,max/1e6);
 }
}
