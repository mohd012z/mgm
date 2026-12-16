package com.msa.mgmobserve;

import org.json.JSONArray;
import org.json.JSONObject;

public class ReaderLogExport195Test {
    static void need(boolean b,String name){if(!b)throw new AssertionError(name);}
    public static void main(String[] args)throws Exception{
        need(ReaderLogExport.format(new JSONArray()).isEmpty(),"empty");
        JSONArray data=new JSONArray();
        for(int i=0;i<30;i++)data.put(new JSONObject().put("kind","no_pair").put("mode","BOARD").put("n",i).put("m",1));
        data.put(new JSONObject().put("kind","dice_committed").put("mode","BOARD")
            .put("n",188).put("a",4).put("b",6).put("m",1).put("tile",0).put("token","SECRET").put("at",123456789));
        data.put(new JSONObject().put("kind","tile_no_calibration").put("mode","token SECRET").put("tile",50).put("n","189").put("m",123).put("a",8));
        data.put(new JSONObject().put("kind","rogue SECRET").put("mode","BOARD"));
        String x=ReaderLogExport.format(data);
        need(x.startsWith("MGO · Log bacaan setempat\nno_pair · BOARD · baki 9 · ×1"),"latest 24 input rows");
        need(x.contains("dice_committed · BOARD · baki 188 · ×1 · dadu 4 × 6 · petak #0"),"bounded fields and zero tile");
        need(x.endsWith("tile_no_calibration · —"),"invalid values omitted");
        need(!x.contains("SECRET")&&!x.contains("123456789")&&!x.contains("×123"),"no raw metadata or secret");
        System.out.println("PASS five local diagnostic export checks");
    }
}
