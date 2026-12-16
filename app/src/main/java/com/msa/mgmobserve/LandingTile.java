package com.msa.mgmobserve;
import java.util.*;
/** Local landing annotations; never infer an actual board tile from dice alone. */
public final class LandingTile {
 public static final String[] CATEGORIES={"GO","Property","Railroad","Chance","Community Chest","Jail / Visiting","Free Parking","Go to Jail","Tax","Utility","Other visible tile"};
 public static boolean valid(String s){return s!=null&&Arrays.asList(CATEGORIES).contains(s);}
 public static int advance(int current,int a,int b,int size){if(size<2||size>100||current<0||current>=size||a<1||a>6||b<1||b>6)throw new IllegalArgumentException("Invalid simulated board move");return (current+a+b)%size;}
 public static String reference40(int i){if(i<0||i>=40)throw new IllegalArgumentException("Invalid reference index");switch(i){case 0:return "GO";case 10:return "Jail / Visiting";case 20:return "Free Parking";case 30:return "Go to Jail";case 5:case 15:case 25:case 35:return "Railroad";case 7:case 22:case 36:return "Chance";case 2:case 17:case 33:return "Community Chest";case 4:case 38:return "Tax";case 12:case 28:return "Utility";default:return "Property";}}
 /** Numbered 0–39 reference supplied by the user, not a live board detector. */
 private static final String[] REFERENCE_NAMES={
  "GO","Mediterranean Avenue","Community Chest","Baltic Avenue","Income Tax",
  "Reading Railroad","Oriental Avenue","Chance","Vermont Avenue","Connecticut Avenue",
  "Just Visiting / Jail","St. Charles Place","Electric Company","States Avenue","Virginia Avenue",
  "Pennsylvania Railroad","St. James Place","Community Chest","Tennessee Avenue","New York Avenue",
  "Free Parking","Kentucky Avenue","Chance","Indiana Avenue","Illinois Avenue",
  "B&O Railroad","Atlantic Avenue","Ventnor Avenue","Water Works","Marvin Gardens",
  "Go to Jail","Pacific Avenue","North Carolina Avenue","Community Chest","Pennsylvania Avenue",
  "Short Line","Chance","Park Place","Luxury Tax","Boardwalk"
 };
 public static String referenceName40(int i){
  if(i<0||i>=REFERENCE_NAMES.length)throw new IllegalArgumentException("Invalid reference index");
  return REFERENCE_NAMES[i];
 }
 /** Advances the selected reference position; redirects/events require a new manual anchor. */
 public static int advanceAnchor40(int anchor,int left,int right){
  if(anchor<0)return -1;
  int next=advance(anchor,left,right,40);
  switch(next){case 7:case 22:case 30:case 36:return -1;default:return next;}
 }
 public static String referenceIcon40(int i){
  switch(reference40(i)){
   case "GO":return "🏁";
   case "Railroad":return "🚆";
   case "Chance":return "❓";
   case "Community Chest":return "📦";
   case "Free Parking":return "🅿";
   case "Jail / Visiting":case "Go to Jail":return "🚔";
   case "Tax":return "🧾";
   case "Utility":return i==12?"⚡":"🚰";
   default:return "🏠";
  }
 }
 public static String referenceRoute40(int start,int total,int target){
  if(start<0||start>=40||total<2||total>12||target!=(start+total)%40)throw new IllegalArgumentException("Invalid reference route");
  return "#"+start+" + "+total+" → #"+target+"\n"+referenceName40(target);
 }
 private LandingTile(){}
}