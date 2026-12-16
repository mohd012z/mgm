package com.msa.mgmobserve;

import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.SecureRandom;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.MGF1ParameterSpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.OAEPParameterSpec;
import javax.crypto.spec.PSource;
import javax.crypto.spec.SecretKeySpec;

/** One-direction envelope for an explicitly configured, authenticated dice-log receiver. */
final class DiceLogEnvelope {
 static final int MAX_PLAINTEXT=8192;
 private static final SecureRandom RNG=new SecureRandom();
 static String seal(byte[] log,String keyId,byte[] publicSpki)throws Exception{
  if(log==null||log.length<1||log.length>MAX_PLAINTEXT||keyId==null||!keyId.matches("[a-zA-Z0-9_-]{1,32}"))
   throw new IllegalArgumentException("Illegal log or key identifier");
  PublicKey pub=KeyFactory.getInstance("RSA").generatePublic(new X509EncodedKeySpec(publicSpki));
  int bits=((RSAPublicKey)pub).getModulus().bitLength();
  if(bits<2048||bits>4096)throw new IllegalArgumentException("Unexpected RSA size");
  byte[] ephemeral=new byte[32],iv=new byte[12];RNG.nextBytes(ephemeral);RNG.nextBytes(iv);
  try{
   Cipher aes=Cipher.getInstance("AES/GCM/NoPadding");
   aes.init(Cipher.ENCRYPT_MODE,new SecretKeySpec(ephemeral,"AES"),new GCMParameterSpec(128,iv));
   aes.updateAAD(("mgo-dice-log-v1:"+keyId).getBytes(StandardCharsets.UTF_8));
   Cipher rsa=Cipher.getInstance("RSA/ECB/OAEPWithSHA-256AndMGF1Padding");
   rsa.init(Cipher.ENCRYPT_MODE,pub,new OAEPParameterSpec("SHA-256","MGF1",MGF1ParameterSpec.SHA256,PSource.PSpecified.DEFAULT));
   return "{\"v\":1,\"kid\":\""+keyId+"\",\"key\":\""+b64(rsa.doFinal(ephemeral))+"\",\"iv\":\""+
    b64(iv)+"\",\"ct\":\""+b64(aes.doFinal(log))+"\"}";
  }finally{java.util.Arrays.fill(ephemeral,(byte)0);}
 }
 private static String b64(byte[] data){return Base64.getUrlEncoder().withoutPadding().encodeToString(data);}
 private DiceLogEnvelope(){}
}
