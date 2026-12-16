package com.msa.mgmobserve;
import java.nio.file.Files;
import java.nio.file.Path;
public final class SealDice187Fixture {
 public static void main(String[] a)throws Exception{
  byte[] data="{\"rows\":[{\"dice1\":3,\"dice2\":4,\"multiplier\":1,\"verdict\":\"HIT\"}]}".getBytes(java.nio.charset.StandardCharsets.UTF_8);
  System.out.println(DiceLogEnvelope.seal(data,"staging-test",Files.readAllBytes(Path.of(a[0]))));
 }
}
