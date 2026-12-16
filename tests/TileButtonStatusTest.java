import com.msa.mgmobserve.TileButtonStatus;
public class TileButtonStatusTest{
 static void expect(String value,int live,int saved,int anchor){
  String found=TileButtonStatus.text(live,saved,anchor);
  if(!value.equals(found))throw new AssertionError("Expected "+value+" got "+found);
 }
 public static void main(String[] args){
  expect("Dikesan: Thor’s Cabin (#3)",3,0,-1);
  expect("Dikesan: GO (#0)",0,3,3);
  expect("Rekod lama: #3",-1,3,-1);
  expect("Rujukan: #7",-1,-1,7);
  expect("Petak mula belum dikesan",-1,-1,-1);
  expect("Rekod lama: #3",12,3,-1);
  System.out.println("PASS tile button priority: live, saved, reference, unknown");
 }
}
