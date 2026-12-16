import com.msa.mgmobserve.*;
import java.util.*;
import javax.imageio.ImageIO;
import java.io.File;
public class Landing174Test {
 static void check(boolean test,String m){if(!test)throw new AssertionError(m);}
 static EventObserver.Word w(String s,double x,double y){return new EventObserver.Word(s,x,y);}
 public static void main(String[] args)throws Exception{
  var badge=List.of(w("MARVEL EXPRESS",.89,.12),w("GO",.49,.83),w("x1",.69,.76),w("166/30",.50,.93));
  var modal=List.of(w("MARVEL",.49,.16),w("EXPRESS",.5,.2),w("Train departs at 575",.32,.27),w("Shutdown",.30,.63),w("BANK HEIST",.67,.63),w("Get more with the multiplier",.40,.75),w("x1",.76,.75),w("GO",.50,.83),w("166/30",.5,.93));
  check(EventObserver.classify(badge).mode==EventObserver.Mode.BOARD,"badge stays board");
  check(EventObserver.classify(modal).mode.name().equals("MARVEL_EXPRESS"),"modal precedes dimmed GO and reward examples");
  check(EventObserver.classify(List.of(w("BANK HEIST",.5,.24))).mode==EventObserver.Mode.BANK_HEIST,"actual heist unaffected");
  check(EventObserver.classify(List.of(w("CHANCE",.5,.45),w("COLLECT",.5,.62))).mode==EventObserver.Mode.CHANCE,"actual Chance unaffected");
  for (int i=0;i<args.length;i++) {
   var im=ImageIO.read(new File(args[i]));
   check(HudAnchor.readyButton(im.getWidth(),im.getHeight(),im::getRGB)==(i!=2),"real bright GO vs modal "+i);
   for(int target:new int[]{320,420,260,480}){
    int ht=(int)Math.round(im.getHeight()*target/(double)im.getWidth());
    int[] pixels=new int[target*ht];
    for(int y=0;y<ht;y++)for(int x=0;x<target;x++){
     int rgb=im.getRGB(x*im.getWidth()/target,y*im.getHeight()/ht);
     pixels[y*target+x]=(((rgb>>16)&255)*30+((rgb>>8)&255)*59+(rgb&255)*11)/100;
    }
    int read=VisibleGoTile.detect(pixels,target,ht);
    check(read==(i==0?0:i>=5?9:i>=3?3:-1),"fixture index "+i+" size "+target+" returned "+read);
   }
  }
  var t=new VisibleGoTile.Tracker();
  check(!t.feed(100,0)&&!t.feed(800,-1)&&!t.feed(1500,0)&&!t.feed(1600,0)&&t.feed(2200,0),"require distinct stable samples");
  t.reset(); check(!t.feed(3000,0)&&!t.feed(6000,0),"discard expired hit");
  t.reset(); check(!t.feed(7000,0)&&!t.feed(7800,3)&&t.feed(8600,3),"different tiles do not count as two matching reads");
  check(TileButtonStatus.afterRoll(9,3,-1,-1,false,-1).equals("Dikesan: Petak #9"),"visual #9 outranks old #3 without needing a new roll");
  check(TileButtonStatus.afterRoll(-1,3,-1,-1,false,9).equals("Terakhir dilihat: #9"),"history guarded from live");
  check(TileButtonStatus.afterRoll(-1,3,-1,-1,false,-1).equals("Terakhir disahkan: #3"),"old fallback remains distinct");
  t.reset();check(!t.feed(7000,9)&&t.feed(8000,9),"stable tile 9 detected");
  System.out.println("PASS startup tile: 7 screen samples x 4 scales; event/board and temporal gates");
 }
}
