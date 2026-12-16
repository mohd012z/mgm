package com.msa.mgmobserve;
/** Keep the lower build/account footer out of MGM-created footage. */
public final class RecordingPrivacy {
 private RecordingPrivacy(){}
 public static int footerStart(int height){return height<=0?0:(int)(height*96L/100L);}

 /** Coarse tones from above the privacy area only. No private pixel contributes to the cover. */
 public static int[] palette(int width,int height,java.util.function.IntBinaryOperator pixel){
  int[] colors={0xff20242a,0xff252a31,0xff20242a};
  int cutoff=footerStart(height);
  if(width<=0||cutoff<=0||pixel==null)return colors;
  for(int band=0;band<colors.length;band++){
   int red=0,green=0,blue=0;
   for(int r=0;r<3;r++)for(int c=0;c<7;c++){
    int x=(int)((2L*(7*band+c)+1)*width/42);
    int y=Math.min(cutoff-1,(int)(height*(90L+2*r)/100));
    int value=pixel.applyAsInt(x,y);
    red+=(value>>16)&255;green+=(value>>8)&255;blue+=value&255;
   }
   colors[band]=0xff000000|((red/21)<<16)|((green/21)<<8)|(blue/21);
  }
  return colors;
 }
}
