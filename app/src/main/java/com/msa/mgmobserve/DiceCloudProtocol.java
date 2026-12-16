package com.msa.mgmobserve;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Map;
final class DiceCloudProtocol {
 static String id(String rollId){
  if(rollId==null||!rollId.matches("[A-Za-z0-9_-]{1,75}"))throw new IllegalArgumentException("roll identity");
  try{
   byte[] b=MessageDigest.getInstance("SHA-256").digest(("MGO-dice-audit/1:"+rollId).getBytes(StandardCharsets.UTF_8));
   char[] hex="0123456789abcdef".toCharArray(),s=new char[64];
   for(int i=0;i<b.length;i++){s[2*i]=hex[(b[i]&255)>>>4];s[2*i+1]=hex[b[i]&15];}
   return new String(s);
  }catch(NoSuchAlgorithmException e){throw new IllegalStateException(e);}
 }
 static boolean accepted(Map<String,Integer> sent,Map<String,Integer> ack){
  if(sent==null||sent.isEmpty()||sent.size()>24||ack==null||!sent.equals(ack))return false;
  for(var r:sent.entrySet())if(r.getKey()==null||!r.getKey().matches("[0-9a-f]{64}")||r.getValue()==null||r.getValue()<1)return false;
  return true;
 }
 static String verdict(int a,int b,Integer shown){
  return shown==null?"UNTESTED":shown==10*a+b?"HIT":"MISS";
 }
 private DiceCloudProtocol(){}
}
