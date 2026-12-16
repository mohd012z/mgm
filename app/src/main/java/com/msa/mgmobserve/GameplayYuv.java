package com.msa.mgmobserve;
final class GameplayYuv {
 private GameplayYuv(){}
 static void convert(int[] rgb,int w,int h,boolean semi,byte[] yuv){
  int length=w*h,part=length/4;
  if(w<=0||h<=0||(w&1)!=0||(h&1)!=0||rgb.length<length||yuv.length<length+2*part)throw new IllegalArgumentException();
  for(int y=0;y<h;y+=2)for(int x=0;x<w;x+=2){
   int r=0,g=0,b=0;
   for(int dy=0;dy<2;dy++)for(int dx=0;dx<2;dx++){
    int i=(y+dy)*w+x+dx,c=rgb[i],rr=(c>>>16)&255,gg=(c>>>8)&255,bb=c&255;
    yuv[i]=(byte)(((66*rr+129*gg+25*bb+128)>>8)+16);
    r+=rr;g+=gg;b+=bb;
   }
   r=(r+2)>>2;g=(g+2)>>2;b=(b+2)>>2;
   int i=y/2*(w/2)+x/2;
   yuv[length+(semi?i*2:i)]=(byte)(((-38*r-74*g+112*b+128)>>8)+128);
   yuv[length+(semi?i*2+1:part+i)]=(byte)(((112*r-94*g-18*b+128)>>8)+128);
  }
 }
}
