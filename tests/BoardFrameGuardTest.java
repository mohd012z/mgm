package com.msa.mgmobserve;
public class BoardFrameGuardTest {
 static int checks;
 static void eq(BoardFrameGuard.Decision wanted,long now,long sampled,int epoch,Integer balance,boolean ready,boolean redirect){
  var got=BoardFrameGuard.decide(1000,now,sampled,3,epoch,57,balance,ready,redirect);
  if(got!=wanted)throw new AssertionError(got+" != "+wanted);
  checks++;
 }
 public static void main(String[] args){
  eq(BoardFrameGuard.Decision.WAIT,1100,999,3,57,true,false);
  eq(BoardFrameGuard.Decision.WAIT,1100,1050,3,null,false,false);
  eq(BoardFrameGuard.Decision.WAIT,1100,1050,3,57,false,false);
  eq(BoardFrameGuard.Decision.ACCEPT,1100,1050,3,57,true,false);
  eq(BoardFrameGuard.Decision.DISCARD,1100,1050,3,56,true,false);
  eq(BoardFrameGuard.Decision.DISCARD,1100,1050,4,57,true,false);
  eq(BoardFrameGuard.Decision.DISCARD,1100,1050,3,57,true,true);
  eq(BoardFrameGuard.Decision.DISCARD,6001,1100,3,57,true,false);
  System.out.println("PASS "+checks+" snapshot freshness assertions");
 }
}
