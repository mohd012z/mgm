package com.msa.mgmobserve;
import android.graphics.Typeface;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.RelativeSizeSpan;
import android.text.style.StyleSpan;

/** Presentation only: preserve the four source fields byte for byte. */
final class MultiplierCardStyle {
 private MultiplierCardStyle(){}
 static CharSequence apply(String body){
  SpannableString styled=new SpannableString(body);
  int m=body.indexOf('\n'), d=m<0?-1:body.indexOf('\n',m+1), t=d<0?-1:body.indexOf('\n',d+1);
  if(m<0||d<=m+1||t<0)return styled;
  span(styled,new ForegroundColorSpan(0xffb7dcda),0,m);
  span(styled,new StyleSpan(Typeface.BOLD),m+1,d);
  span(styled,new ForegroundColorSpan(0xfff7fbff),m+1,d);
  span(styled,new RelativeSizeSpan(0.94f),d+1,t);
  int p=t+1,end=body.length();
  if(body.endsWith("HIT")||body.endsWith("MISS")){
   boolean hit=body.endsWith("HIT");
   p=end-(hit?3:4);
   span(styled,new StyleSpan(Typeface.BOLD),p,end);
   span(styled,new ForegroundColorSpan(hit?0xffa9f5cb:0xffffc2b3),p,end);
  }
  span(styled,new RelativeSizeSpan(0.94f),t+1,end);
  return styled;
 }
 private static void span(SpannableString s,Object what,int a,int b){
  if(a<b)s.setSpan(what,a,b,Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
 }
}
