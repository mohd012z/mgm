package com.msa.mgmobserve;
import java.util.Random;
public class FourFields183Test {
 static void need(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  SimulatedPreview p=new SimulatedPreview(new Random(){public int nextInt(int bound){return 2;}});
  p.setEnabled(true);
  need(p.diceFacesFor(1).equals("—"));
  need(p.onReadyHud(true));
  need(p.diceFacesFor(1).equals("3 × 3"));
  need(MultiplierCardText.render(1,p.diceFacesFor(1),23,"Tepat").equals("×1\n3 × 3\n#23 Indiana Avenue\nLalu: HIT"));
  need(MultiplierCardText.render(5,"2 × 4",null,"Jumlah sama").equals("×5\n2 × 4\nPetak —\nLalu: MISS"));
  need(MultiplierCardText.render(20,"—",null,"").equals("×20\n—\nPetak —\nLalu: —"));
  need(MultiplierCardText.render(100,"6 × 1",0,"Tersasar").equals("×100\n6 × 1\n#0 GO\nLalu: MISS"));
  System.out.println("PASS multiplier, ordered faces, tile number/name, and previous HIT/MISS or explicit unknown");
 }
}
