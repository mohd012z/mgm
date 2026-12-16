import com.msa.mgmobserve.*;
import java.io.File;
import javax.imageio.ImageIO;
public class PostRollPhotoTest{
 public static void main(String[] args)throws Exception{
  for(int k=0;k<args.length;k++){
   var im=ImageIO.read(new File(args[k]));
   int w=480,h=(int)Math.round(im.getHeight()*w/(double)im.getWidth());
   int[] p=new int[w*h];
   for(int y=0;y<h;y++)for(int x=0;x<w;x++){int c=im.getRGB(x*im.getWidth()/w,y*im.getHeight()/h);p[y*w+x]=(((c>>16)&255)*30+((c>>8)&255)*59+(c&255)*11)/100;}
   var pair=AutoDice.locate(p,w,h);
   if(k==0&&(pair==null||pair.a.value!=3||pair.b.value!=3))throw new AssertionError("photo 3+3: "+(pair==null?"no pair":pair.a.value+"+"+pair.b.value));
   if(k>0&&pair!=null)throw new AssertionError("No dice expected in parked board #"+k);
  }
  System.out.println("PASS real 3+3 and five screens without settled dice");
 }
}
