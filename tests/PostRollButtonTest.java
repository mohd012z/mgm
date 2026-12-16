import com.msa.mgmobserve.*;
public class PostRollButtonTest {
 public static void main(String[] args){
  int target=LandingTile.advanceAnchor40(3,3,3);
  if(target!=9)throw new AssertionError("expected #9");
  String button=TileButtonStatus.afterRoll(-1,3,target,target,false);
  if(!TileButtonStatus.afterRoll(-1,3,3,-1,true).startsWith("Dadu belum disahkan"))throw new AssertionError("cannot mark history current while waiting");
  if(!button.equals("Kiraan selepas dadu: #9"))throw new AssertionError("older #3 must not hide new #9: "+button);
 }
}
