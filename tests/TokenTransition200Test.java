package com.msa.mgmobserve;
import java.nio.file.*;import javax.imageio.ImageIO;
public class TokenTransition200Test {
 static void check(boolean good,String msg){if(!good)throw new AssertionError(msg);}
 public static void main(String[] args)throws Exception{
  int visits=0;
  for(String d:args){
   boolean clipA=d.endsWith("/a");
   var detector=new VisibleBoard198();
   var gate=new VisibleBoard198.Gate();
   try(var files=Files.list(Path.of(d))){
    for(var f:files.filter(p->p.getFileName().toString().endsWith(".png")).sorted().toList()){
     int n=Integer.parseInt(f.getFileName().toString().substring(0,3));
     var im=ImageIO.read(f.toFile());
     var px=(java.util.function.IntBinaryOperator)(x,y)->x<183&&y>=137&&y<393?0:im.getRGB(x,y);
     boolean ready=HudAnchor.readyButton(im.getWidth(),im.getHeight(),px::applyAsInt);
     int balance=clipA?(n<7?357:n<23?356:355):(n<6?355:n<15?354:n<32?353:n<41?352:n<52?351:350);
     int raw=ready?detector.find(im.getWidth(),im.getHeight(),px):-1;
     int actual=gate.accept(raw,balance,1,1,(n-1)*250L);
     int expected=clipA&&n>=2&&n<=4?35:clipA&&n==19?39:-1;
     check(actual==expected,f.getFileName()+" actual="+actual+", expected="+expected);
     if(actual>=0){System.out.printf("%s frame %03d tile #%d%n",clipA?"1185877":"1185878",n,actual);visits++;}
    }
   }
  }
  check(visits==4,"exact four stable observations across two approved stages");
  System.out.println("PASS: 35 -> unknown during roll -> 39; no unstable or hidden board published.");
 }
}
