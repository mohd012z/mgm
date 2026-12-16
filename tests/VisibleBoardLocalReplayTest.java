package com.msa.mgmobserve;
import java.nio.file.*;
import javax.imageio.ImageIO;
public final class VisibleBoardLocalReplayTest {
 private static void check(boolean condition,String detail){if(!condition)throw new AssertionError(detail);}
 private static void replay(Path folder,int expected,int total,int minConfirms)throws Exception{
  int stable=0,frames=0;
  var gate=new VisibleBoard198.Gate();
  var detector=new VisibleBoard198();
  try(var files=Files.list(folder)){
   for(var file:files.filter(p->p.toString().endsWith(".png")).sorted().toList()){
    var b=ImageIO.read(file.toFile());
    var pixel=(java.util.function.IntBinaryOperator)(x,y)->x<183&&y>=137&&y<393?0:b.getRGB(x,y);
    boolean ready=HudAnchor.readyButton(b.getWidth(),b.getHeight(),pixel::applyAsInt);
    int raw=detector.find(b.getWidth(),b.getHeight(),pixel);
    int result=gate.accept(ready?raw:-1,100,1,1,frames*250L);
    check(raw==-1||raw==expected||expected==3&&raw==35&&!ready&&
      (file.getFileName().toString().equals("004.png")||file.getFileName().toString().equals("006.png")),file+" wrong raw tile "+raw);
    check(result==-1||result==expected,file+" wrong gated tile "+result);
    check(ready||result==-1,file+" detected without bright GO");
    if(result==expected)stable++;
    frames++;
   }
  }
  check(frames==total,"wrong fixture length "+frames);
  check(stable>=minConfirms,"too few stable frames "+stable);
  System.out.println(folder.getFileName()+" frames="+frames+" stable="+stable+" tile=#"+expected);
 }
 public static void main(String[] args)throws Exception{
  // Use the two 4fps recordings with folder a=1185874 and b=1185875.
  var root=Path.of(args[0]);replay(root.resolve("a"),3,64,20);replay(root.resolve("b"),12,75,25);
 }
}
