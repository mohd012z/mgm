package com.msa.mgmobserve;
public final class LiveDiceLabel {
 public final String id;public final int a,b,multiplier;
 public LiveDiceLabel(String id,int a,int b,int m){if(id==null||!id.matches("[A-Za-z0-9_-]{1,80}")||a<1||a>6||b<1||b>6||!valid(m))throw new IllegalArgumentException("Invalid observation");this.id=id;this.a=a;this.b=b;multiplier=m;}
 private static boolean valid(int m){for(int x:PreparedRolls.levels())if(x==m)return true;return false;}
 public String actual(){return "LAST OBSERVED ×"+multiplier+" · "+a+","+b+" = "+(a+b);}
 public String linked(PreparedRolls.State previous){if(previous==null)return "No retained linked simulation";PreparedRolls.Roll r=PreparedRolls.peek(previous,multiplier);return "LINKED SIM ×"+multiplier+" · "+r.a+","+r.b+" = "+r.total();}
}
