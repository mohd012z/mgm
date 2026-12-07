package com.msa.mgmobserve;
import java.util.regex.*;
/** Guidance for visible tasks, not automated input or hidden-state inference. */
public final class TaskGuide {
 private static final Pattern TASK=Pattern.compile("^(?:ROLL [0-9]{1,6} TIMES?|(?:UPGRADE|BUILD) [0-9]{1,6} LANDMARKS?|(?:COLLECT|EARN) [0-9]{1,6} (?:STICKERS?|SHIELDS?|DICE|CASH|MONEY)|(?:COMPLETE|PERFORM) [0-9]{1,6} (?:SHUTDOWNS?|BANK HEISTS?)|(?:PASS|LAND ON) GO [0-9]{1,6} TIMES?)$");
 private static final Pattern PROGRESS=Pattern.compile("^([0-9]{1,6})/([0-9]{1,6})$");
 public static boolean isTask(String text){return text!=null&&TASK.matcher(text).matches();}
 public static String guide(String task,String progress){
  if(!isTask(task))return "Action: read the visible task manually";
  if(progress==null)return "Action: confirm visible progress";
  Matcher m=PROGRESS.matcher(progress);if(!m.matches())return "Action: confirm visible progress";
  long a=Long.parseLong(m.group(1)),b=Long.parseLong(m.group(2));
  if(b<1||a>b)return "Action: confirm visible progress";
  if(a==b)return "Task progress complete; check claim availability";
  long left=b-a;String verb=task.startsWith("ROLL ")?"Roll":task.startsWith("UPGRADE ")?"Upgrade":task.startsWith("BUILD ")?"Build":task.startsWith("COLLECT ")?"Collect":task.startsWith("EARN ")?"Earn":"Complete";
  return "Remaining: "+left+" task units · "+verb+" manually";
 }
 private TaskGuide(){}
}
